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

package com.echothree.control.user.test.core.graphql;

import com.echothree.control.user.authentication.common.AuthenticationUtil;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.common.transfer.ComponentStageTransfer;
import com.echothree.model.data.core.common.ComponentStageConstants;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ComponentStageTest
        extends GraphQlTestCase {

    private Map<String, Object> query(boolean readOnly, String query)
            throws Exception {
        return readOnly ? executeUsingGet(query) : executeUsingPost(query);
    }

    private void login()
            throws Exception {
        var response = executeUsingPost("""
                mutation {
                    employeeLogin(input: {
                        username: "test e"
                        password: "password"
                        companyName: "TEST_COMPANY"
                    }) {
                        commandResult { hasErrors }
                    }
                }
                """);

        assertThat(getBoolean(response, "data.employeeLogin.commandResult.hasErrors")).isFalse();
    }

    @Test
    public void coreAcceptsExactlyOneStageSelector()
            throws Exception {
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var userVisit = authentication.getDataLoaderUserVisit();

        try {
            var form = core.getGetComponentStageForm();
            form.setComponentStageName("DEVELOPMENT");
            var byName = core.getComponentStage(userVisit, form);
            assertThat(byName.hasErrors()).isFalse();
            var componentStage = byName.getResult().getComponentStage();
            var entityInstance = componentStage.getEntityInstance();
            assertThat(componentStage.getDescription()).isEqualTo("Development");
            assertThat(componentStage.getRelativeAge()).isEqualTo(1);
            assertThat(entityInstance.getUuid()).isNotBlank();
            assertThat(entityInstance.getEntityRef()).isNotBlank();

            form.setComponentStageName(null);
            form.setUuid(entityInstance.getUuid());
            var byUuid = core.getComponentStage(userVisit, form);
            assertThat(byUuid.hasErrors()).isFalse();
            assertThat(byUuid.getResult().getComponentStage().getEntityInstance().getEntityRef()).isEqualTo(entityInstance.getEntityRef());
            form.setEntityRef(entityInstance.getEntityRef());
            assertThat(core.getComponentStage(userVisit, form).containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            form.setUuid(null);
            var byEntityRef = core.getComponentStage(userVisit, form);
            assertThat(byEntityRef.hasErrors()).isFalse();
            assertThat(byEntityRef.getResult().getComponentStage().getEntityInstance().getUuid()).isEqualTo(entityInstance.getUuid());

            var vendorForm = core.getGetComponentVendorForm();
            vendorForm.setComponentVendorName("ECHO_THREE");
            var vendor = core.getComponentVendor(userVisit, vendorForm);
            assertThat(vendor.hasErrors()).isFalse();
            form.setEntityRef(vendor.getResult().getComponentVendor().getEntityInstance().getEntityRef());
            assertThat(core.getComponentStage(userVisit, form).containsExecutionError(ExecutionErrors.InvalidEntityType.name())).isTrue();
            form.setEntityRef("malformed");
            assertThat(core.getComponentStage(userVisit, form).hasErrors()).isTrue();
            form.setEntityRef(null);
            form.setUuid("malformed");
            assertThat(core.getComponentStage(userVisit, form).hasErrors()).isTrue();
            form.setUuid(UUID.randomUUID().toString());
            assertThat(core.getComponentStage(userVisit, form).containsExecutionError(ExecutionErrors.UnknownUuid.name())).isTrue();

            form.setUuid(null);
            assertThat(core.getComponentStage(userVisit, form).containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            form.setComponentStageName("MISSING2559");
            assertThat(core.getComponentStage(userVisit, form).containsExecutionError(ExecutionErrors.UnknownComponentStageName.name())).isTrue();
        } finally {
            authentication.invalidateUserVisit(userVisit);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void anonymousStageReadsReturnNullAndEmptyConnection(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    componentStage(componentStageName: "DEVELOPMENT") {
                        id
                        entityInstance { uuid }
                    }
                    componentStages {
                        totalCount
                        edges { node { id } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.componentStage")).isNull();
        assertThat(getLong(body, "data.componentStages.totalCount")).isZero();
        assertThat(getList(body, "data.componentStages.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void stageQueriesValidateSelectorsAndMatchCorePagination(boolean readOnly)
            throws Exception {
        login();
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var userVisit = authentication.getDataLoaderUserVisit();

        try {
            var form = core.getGetComponentStagesForm();
            var full = core.getComponentStages(userVisit, form);
            assertThat(full.hasErrors()).isFalse();
            var stages = full.getResult().getComponentStages();
            assertThat(stages).isSortedAccordingTo(Comparator.comparing(ComponentStageTransfer::getRelativeAge)
                    .thenComparing(ComponentStageTransfer::getComponentStageName));
            assertThat(stages).hasSizeGreaterThan(1);

            var first = query(readOnly, """
                    query {
                        componentStage(componentStageName: "DEVELOPMENT") {
                            componentStageName
                            description
                            relativeAge
                            id
                            entityInstance {
                                uuid
                                entityType { entityTypeName }
                            }
                        }
                        componentVendor(componentVendorName: "ECHO_THREE") { id }
                        componentStages(first: 1) {
                            totalCount
                            edges { cursor node { id componentStageName } }
                        }
                    }
                    """);

            assertThat(first).doesNotContainKey("errors");
            assertThat(getString(first, "data.componentStage.description")).isEqualTo("Development");
            assertThat(getInteger(first, "data.componentStage.relativeAge")).isEqualTo(1);
            var componentStageId = getString(first, "data.componentStage.id");
            assertThat(getString(first, "data.componentStage.entityInstance.uuid")).isEqualTo(componentStageId);
            assertThat(getString(first, "data.componentStage.entityInstance.entityType.entityTypeName")).isEqualTo("ComponentStage");
            assertThat(getLong(first, "data.componentStages.totalCount")).isEqualTo(stages.size());
            var firstEdges = getList(first, "data.componentStages.edges");
            assertThat(firstEdges).hasSize(1);
            assertThat(getString(firstEdges.getFirst(), "node.id")).isEqualTo(stages.getFirst().getEntityInstance().getUuid());

            form.setLimits(Map.of(ComponentStageConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
            var limited = core.getComponentStages(userVisit, form);
            assertThat(limited.hasErrors()).isFalse();
            assertThat(limited.getResult().getComponentStageCount()).isEqualTo(stages.size());
            assertThat(limited.getResult().getComponentStages()).hasSize(1);
            var next = query(readOnly, """
                    query {
                        byId: componentStage(id: "%1$s") { id componentStageName }
                        conflicting: componentStage(componentStageName: "DEVELOPMENT", id: "%1$s") { id }
                        invalidId: componentStage(id: "malformed") { id }
                        wrongType: componentStage(id: "%2$s") { id }
                        missing: componentStage(componentStageName: "MISSING2559") { id }
                        noSelector: componentStage { id }
                        componentStages(first: 1, after: "%3$s") {
                            totalCount
                            edges { cursor node { id componentStageName } }
                        }
                    }
                    """.formatted(componentStageId, getString(first, "data.componentVendor.id"), getString(firstEdges.getFirst(), "cursor")));

            assertThat(next).doesNotContainKey("errors");
            assertThat(getString(next, "data.byId.id")).isEqualTo(componentStageId);
            assertThat(getString(next, "data.byId.componentStageName")).isEqualTo("DEVELOPMENT");
            for(var selector : new String[] {"conflicting", "invalidId", "wrongType", "missing", "noSelector"}) {
                assertThat(getMap(next, "data." + selector)).isNull();
            }
            assertThat(getLong(next, "data.componentStages.totalCount")).isEqualTo(stages.size());
            var nextEdges = getList(next, "data.componentStages.edges");
            assertThat(nextEdges).hasSize(1);
            assertThat(getString(nextEdges.getFirst(), "node.id"))
                    .isEqualTo(limited.getResult().getComponentStages().getFirst().getEntityInstance().getUuid());

            var all = query(readOnly, """
                    query {
                        componentStages {
                            totalCount
                            edges { cursor node { id } }
                        }
                    }
                    """);
            var allEdges = getList(all, "data.componentStages.edges");
            assertThat(allEdges).hasSize(stages.size());
            form.setLimits(Map.of(ComponentStageConstants.ENTITY_TYPE_NAME, new Limit("1", Integer.toString(stages.size()))));
            var empty = core.getComponentStages(userVisit, form);
            assertThat(empty.hasErrors()).isFalse();
            assertThat(empty.getResult().getComponentStageCount()).isEqualTo(stages.size());
            assertThat(empty.getResult().getComponentStages()).isEmpty();

            var afterLast = query(readOnly, """
                    query {
                        componentStages(first: 1, after: "%s") {
                            totalCount
                            edges { node { id } }
                        }
                    }
                    """.formatted(getString(allEdges.getLast(), "cursor")));
            assertThat(afterLast).doesNotContainKey("errors");
            assertThat(getLong(afterLast, "data.componentStages.totalCount")).isEqualTo(stages.size());
            assertThat(getList(afterLast, "data.componentStages.edges")).isEmpty();
        } finally {
            authentication.invalidateUserVisit(userVisit);
        }
    }

}
