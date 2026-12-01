// --------------------------------------------------------------------------------
// Copyright 2002-2026 Echo Three, LLC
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

package com.echothree.model.control.party.server.control;

import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.data.core.common.pk.ApplicationPK;
import com.echothree.model.data.core.common.pk.EntityInstancePK;
import com.echothree.model.data.core.server.entity.Event;
import com.echothree.model.data.party.common.pk.PartyEntityInstancePositionPK;
import com.echothree.model.data.party.common.pk.PartyPK;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import com.echothree.model.data.party.server.factory.PartyEntityInstancePositionFactory;
import com.echothree.model.data.party.server.value.PartyEntityInstancePositionValue;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import com.echothree.util.server.persistence.valuecache.NullValueCacheImpl;
import com.echothree.util.server.persistence.valuecache.ValueCacheProvider;
import com.echothree.util.server.persistence.valuecache.ValueCacheProviderImpl;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@ResourceLock("ValueCacheProvider")
public class PartyEntityInstancePositionControlTest {

    @Test
    public void unchangedPositionsKeepTheirVersionAndEditsUseTheSessionTime() throws Exception {
        var control = new UpdateControl();
        var value = control.getPartyEntityInstancePositionValue(control.activePosition);
        value.setX(3L);
        value.setY(4L);
        value.setZ(5L);
        control.updatePartyEntityInstancePositionFromValue(value, control.partyPK);
        assertEquals(List.of(), control.operations);
        assertNull(control.successor);

        value.setX(Long.MIN_VALUE);
        value.setZ(Long.MAX_VALUE);
        control.updatePartyEntityInstancePositionFromValue(value, control.partyPK);

        assertEquals(List.of("close", "create", "event"), control.operations);
        assertEquals(1000L, control.activePosition.getThruTime());
        assertEquals(1000L, control.successor.getFromTime());
        assertEquals(Session.MAX_TIME, control.successor.getThruTime());
        assertEquals(Long.MIN_VALUE, control.successor.getX());
        assertEquals(4L, control.successor.getY());
        assertEquals(Long.MAX_VALUE, control.successor.getZ());
    }

    private static Session createSession() throws ReflectiveOperationException {
        var holder = Class.forName(ValueCacheProviderImpl.class.getName() + "$ValueCacheProviderHolder");
        var field = holder.getDeclaredField("instance");
        field.setAccessible(true);
        var original = field.get(null);

        try {
            field.set(null, (ValueCacheProvider)NullValueCacheImpl::new);
            return new Session() {
                @Override
                public long getStartTime() {
                    return 1000L;
                }
            };
        } finally {
            field.set(null, original);
        }
    }

    @SuppressWarnings("UnnecessaryAssignment")
    private static class UpdateControl extends PartyEntityInstancePositionControl {

        final PartyPK partyPK = new PartyPK(1L);
        final ApplicationPK applicationPK = new ApplicationPK(2L);
        final EntityInstancePK entityInstancePK = new EntityInstancePK(3L);
        final PartyEntityInstancePositionPK positionPK = new PartyEntityInstancePositionPK(4L);
        final PartyEntityInstancePositionPK successorPK = new PartyEntityInstancePositionPK(5L);
        final List<String> operations = new ArrayList<>();
        final PartyEntityInstancePosition activePosition;
        PartyEntityInstancePosition successor;

        UpdateControl() throws ReflectiveOperationException {
            session = createSession();
            activePosition = new PartyEntityInstancePosition(new PartyEntityInstancePositionValue(positionPK, partyPK,
                    applicationPK, entityInstancePK, 3L, 4L, 5L, 0L, Session.MAX_TIME), EntityPermission.READ_WRITE) {
                @Override
                public void store() {
                    assertEquals(1000L, getThruTime());
                    operations.add("close");
                }
            };
            partyEntityInstancePositionFactory = new PartyEntityInstancePositionFactory() {
                @Override
                public PartyEntityInstancePosition getEntityFromPK(final EntityPermission permission,
                        final PartyEntityInstancePositionPK selectedPK) {
                    assertEquals(EntityPermission.READ_WRITE, permission);
                    assertEquals(positionPK, selectedPK);
                    return activePosition;
                }

                @Override
                public PartyEntityInstancePosition create(final PartyPK selectedPartyPK, final ApplicationPK selectedApplicationPK,
                        final EntityInstancePK selectedEntityInstancePK, final Long x, final Long y, final Long z,
                        final Long fromTime, final Long thruTime) {
                    assertEquals(partyPK, selectedPartyPK);
                    assertEquals(applicationPK, selectedApplicationPK);
                    assertEquals(entityInstancePK, selectedEntityInstancePK);
                    operations.add("create");
                    successor = new PartyEntityInstancePosition(new PartyEntityInstancePositionValue(successorPK, selectedPartyPK,
                            selectedApplicationPK, selectedEntityInstancePK, x, y, z, fromTime, thruTime), EntityPermission.READ_WRITE);
                    return successor;
                }
            };
        }

        @Override
        protected Event sendEvent(final BasePK basePK, final EventTypes eventType, final BasePK relatedBasePK,
                final EventTypes relatedEventType, final BasePK createdByBasePK) {
            assertEquals(partyPK, basePK);
            assertEquals(EventTypes.MODIFY, eventType);
            assertEquals(successorPK, relatedBasePK);
            assertEquals(EventTypes.MODIFY, relatedEventType);
            assertEquals(partyPK, createdByBasePK);
            operations.add("event");
            return null;
        }

    }

}
