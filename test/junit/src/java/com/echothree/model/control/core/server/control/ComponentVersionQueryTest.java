// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
// --------------------------------------------------------------------------------

package com.echothree.model.control.core.server.control;

import com.echothree.model.data.core.common.pk.ComponentPK;
import com.echothree.model.data.core.common.pk.ComponentStageDetailPK;
import com.echothree.model.data.core.common.pk.ComponentStagePK;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.model.data.core.server.factory.ComponentVersionFactory;
import com.echothree.model.data.core.server.value.ComponentStageValue;
import com.echothree.model.data.core.server.value.ComponentValue;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.persistence.BaseEntity;
import com.echothree.util.server.persistence.BaseFactory;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import com.echothree.util.server.persistence.valuecache.NullValueCacheImpl;
import com.echothree.util.server.persistence.valuecache.ValueCacheProvider;
import com.echothree.util.server.persistence.valuecache.ValueCacheProviderImpl;
import java.util.List;
import java.util.Locale;
import org.jooq.DSLContext;
import org.jooq.ResultQuery;
import org.jooq.SQLDialect;
import org.jooq.Select;
import org.jooq.conf.ParamType;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;
import org.jooq.tools.jdbc.MockConnection;
import org.jooq.tools.jdbc.MockResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import static org.junit.jupiter.api.Assertions.*;

@ResourceLock("ValueCacheProvider")
public class ComponentVersionQueryTest {

    private static class CaptureFactory extends ComponentVersionFactory {
        ResultQuery<?> query;

        @Override
        public ComponentVersion getEntityFromQuery(EntityPermission entityPermission, ResultQuery<?> query) {
            this.query = query;
            return null;
        }

        @Override
        public List<ComponentVersion> getEntitiesFromQuery(EntityPermission entityPermission, ResultQuery<?> query) {
            assertEquals(EntityPermission.READ_ONLY, entityPermission);
            this.query = query;
            return List.of();
        }
    }

    private static class QuerySession extends Session {
        final DSLContext context;

        QuerySession(DSLContext context) {
            this.context = context;
        }

        @Override
        public DSLContext getDslContext() {
            return context;
        }

        @Override
        public Select<?> applyLimit(Select<?> query, Class<? extends BaseFactory<? extends BasePK, ? extends BaseEntity>> factory) {
            assertEquals(ComponentVersionFactory.class, factory);
            return query.$limit(DSL.val(2L)).$offset(DSL.val(1L));
        }
    }

    private static class QueryControl extends ComponentControl {
        @SuppressWarnings("UnnecessaryAssignment") // Supply CDI dependencies without a container.
        QueryControl(Session querySession, CaptureFactory factory) {
            session = querySession;
            componentVersionFactory = factory;
        }
    }

    private QuerySession session(DSLContext context) throws ReflectiveOperationException {
        var holder = Class.forName(ValueCacheProviderImpl.class.getName() + "$ValueCacheProviderHolder");
        var field = holder.getDeclaredField("instance");
        field.setAccessible(true);
        var original = field.get(null);
        try {
            field.set(null, (ValueCacheProvider)NullValueCacheImpl::new);
            return new QuerySession(context);
        } finally {
            field.set(null, original);
        }
    }

    private String normalize(String sql) {
        return sql.replace("`", "").toLowerCase(Locale.ROOT);
    }

    @Test
    public void componentLookupOnlyReadsTheCurrentVersion() throws ReflectiveOperationException {
        var factory = new CaptureFactory();
        var control = new QueryControl(session(DSL.using(SQLDialect.MYSQL)), factory);
        var component = new Component(new ComponentValue(new ComponentPK(17L), null, null), EntityPermission.READ_ONLY);

        control.getComponentVersion(component);
        var byComponent = normalize(factory.query.getSQL(ParamType.INLINED));
        assertTrue(byComponent.contains("cvrs_cpnt_componentid = 17"), byComponent);
        assertTrue(byComponent.contains("cvrs_thrutime = " + Session.MAX_TIME), byComponent);
        assertFalse(byComponent.contains("for update"), byComponent);

        control.getComponentVersionForUpdate(component);
        var forUpdate = normalize(factory.query.getSQL(ParamType.INLINED));
        assertTrue(forUpdate.contains("cvrs_cpnt_componentid = 17"), forUpdate);
        assertTrue(forUpdate.contains("cvrs_thrutime = " + Session.MAX_TIME), forUpdate);
        assertTrue(forUpdate.contains("for update"), forUpdate);
    }

    @Test
    public void countAndListExcludeExpiredRowsWithOrWithoutAStageFilter() throws ReflectiveOperationException {
        var countSql = new String[1];
        var mockConnection = new MockConnection(context -> {
            countSql[0] = normalize(context.sql());
            assertEquals(Session.MAX_TIME, context.bindings()[0]);
            var countField = DSL.field("count", SQLDataType.BIGINT);
            var result = DSL.using(SQLDialect.MYSQL).newResult(countField);
            result.add(DSL.using(SQLDialect.MYSQL).newRecord(countField).values(5L));
            return new MockResult[] { new MockResult(1, result) };
        });
        var stageDetailPK = new ComponentStageDetailPK(41L);
        var stage = new ComponentStage(new ComponentStageValue(new ComponentStagePK(41L), stageDetailPK, stageDetailPK),
                EntityPermission.READ_ONLY);
        var factory = new CaptureFactory();
        var control = new QueryControl(session(DSL.using(mockConnection, SQLDialect.MYSQL)), factory);

        for(var componentStage : new ComponentStage[] {null, stage}) {
            assertEquals(5L, control.countComponentVersions(componentStage));
            control.getComponentVersions(componentStage);

            var listSql = normalize(factory.query.getSQL(ParamType.INLINED));
            assertTrue(countSql[0].contains("cvrs_thrutime = ?"), countSql[0]);
            assertEquals(componentStage != null, countSql[0].contains("cvrs_cstg_componentstageid = ?"), countSql[0]);
            assertFalse(countSql[0].contains("limit"), countSql[0]);
            assertTrue(listSql.contains("cvrs_thrutime = " + Session.MAX_TIME), listSql);
            assertEquals(componentStage != null, listSql.contains("cvrs_cstg_componentstageid = 41"), listSql);
            assertTrue(listSql.indexOf("cvndd_componentvendorname", listSql.indexOf("order by"))
                    < listSql.indexOf("cpntd_componentname", listSql.indexOf("order by")), listSql);
            assertTrue(listSql.contains("limit 2 offset 1"), listSql);
        }
    }

}
