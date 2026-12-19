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
import com.echothree.model.data.core.common.ComponentVersionConstants;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ComponentVersionTest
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
    public void coreLooksUpVersionsByTheCompleteComponentKey()
            throws Exception {
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var form = coreService.getGetComponentVersionForm();
            form.setComponentVendorName("ECHO_THREE");
            form.setComponentName("CoreService");
            var byName = coreService.getComponentVersion(userVisitPK, form);
            assertThat(byName.hasErrors()).isFalse();
            var componentVersion = byName.getResult().getComponentVersion();
            assertThat(componentVersion.getMajorRevision()).isEqualTo(1);
            assertThat(componentVersion.getMinorRevision()).isZero();
            assertThat(componentVersion.getComponentStage().getComponentStageName()).isEqualTo("DEVELOPMENT");
            assertThat(componentVersion.getComponent().getComponentName()).isEqualTo("CoreService");
            assertThat(componentVersion.getEntityInstance()).isNull();

            form.setComponentVendorName(null);
            assertThat(coreService.getComponentVersion(userVisitPK, form).hasValidationErrors()).isTrue();
            form.setComponentVendorName("ECHO_THREE");
            form.setComponentName("MISSING2557");
            assertThat(coreService.getComponentVersion(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.UnknownComponentName.name())).isTrue();
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @Test
    public void coreCreateDistinguishesUnknownComponentsFromDuplicateVersions()
            throws Exception {
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var form = coreService.getCreateComponentVersionForm();
            form.setComponentVendorName("MISSING2557");
            form.setComponentName("CoreService");
            form.setMajorRevision("1");
            form.setMinorRevision("0");
            form.setComponentStageName("DEVELOPMENT");
            form.setBuildNumber("1");

            assertThat(coreService.createComponentVersion(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.UnknownComponentVendorName.name())).isTrue();

            form.setComponentVendorName("ECHO_THREE");
            form.setComponentName("MISSING2557");
            assertThat(coreService.createComponentVersion(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.UnknownComponentName.name())).isTrue();

            form.setComponentName("CoreService");
            assertThat(coreService.createComponentVersion(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.DuplicateComponentVersion.name())).isTrue();
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void anonymousVersionReadsReturnNullAndEmptyConnection(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    componentVersion(componentVendorName: "ECHO_THREE", componentName: "CoreService") { majorRevision }
                    componentVersions { totalCount edges { node { majorRevision } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.componentVersion")).isNull();
        assertThat(getLong(body, "data.componentVersions.totalCount")).isZero();
        assertThat(getList(body, "data.componentVersions.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void componentAndRootResolveTheSameCurrentVersion(boolean readOnly)
            throws Exception {
        login();
        var body = query(readOnly, """
                query {
                    componentVersion(componentVendorName: "ECHO_THREE", componentName: "CoreService") {
                        ...Version
                    }
                    component(componentVendorName: "ECHO_THREE", componentName: "CoreService") {
                        componentVersion { ...Version }
                    }
                }
                fragment Version on ComponentVersion {
                    majorRevision
                    minorRevision
                    buildNumber
                    componentStage { componentStageName }
                    component { componentName }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        var version = getMap(body, "data.componentVersion");
        assertThat(version).isEqualTo(getMap(body, "data.component.componentVersion"));
        assertThat(getString(version, "component.componentName")).isEqualTo("CoreService");
        assertThat(getString(version, "componentStage.componentStageName")).isEqualTo("DEVELOPMENT");
        assertThat(getInteger(version, "majorRevision")).isEqualTo(1);
        assertThat(getInteger(version, "minorRevision")).isZero();
        assertThat(getInteger(version, "buildNumber")).isEqualTo(1);

        var versionType = query(readOnly, """
                query {
                    __type(name: "ComponentVersion") { fields { name } }
                }
                """);
        assertThat(versionType).doesNotContainKey("errors");
        assertThat(getList(versionType, "data.__type.fields")).extracting(field -> field.get("name"))
                .containsExactlyInAnyOrder("majorRevision", "minorRevision", "buildNumber", "componentStage", "component");

        var queryType = query(readOnly, """
                query {
                    __schema { queryType { fields { name args { name } } } }
                }
                """);
        assertThat(queryType).doesNotContainKey("errors");
        var versionField = getList(queryType, "data.__schema.queryType.fields").stream()
                .filter(field -> field.get("name").equals("componentVersion"))
                .findFirst().orElseThrow();
        assertThat(getList(versionField, "args")).extracting(argument -> argument.get("name"))
                .containsExactlyInAnyOrder("componentVendorName", "componentName");

        var missing = query(readOnly, """
                query {
                    componentVersion(componentVendorName: "ECHO_THREE", componentName: "MISSING2557") { majorRevision }
                }
                """);
        assertThat(missing).doesNotContainKey("errors");
        assertThat(getMap(missing, "data.componentVersion")).isNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void stageConnectionsAndCoreListsUseTheSamePages(boolean readOnly)
            throws Exception {
        login();
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            for(var componentStageName : new String[] {"DEVELOPMENT", "ALPHA"}) {
                var fullPage = query(readOnly, """
                        query {
                            root: componentVersions(componentStageName: "%1$s") { ...Page }
                            stage: componentStage(componentStageName: "%1$s") {
                                componentVersions { ...Page }
                            }
                        }
                        fragment Page on ComponentVersionConnection {
                            totalCount
                            edges { cursor node { component { componentName } componentStage { componentStageName } } }
                        }
                        """.formatted(componentStageName));

                assertThat(fullPage).doesNotContainKey("errors");
                assertThat(getMap(fullPage, "data.root")).isEqualTo(getMap(fullPage, "data.stage.componentVersions"));
                var totalCount = getInteger(fullPage, "data.root.totalCount");
                var edges = getList(fullPage, "data.root.edges");
                assertThat(edges).hasSize(totalCount);
                for(var edge : edges) {
                    assertThat(getString(edge, "node.componentStage.componentStageName")).isEqualTo(componentStageName);
                }

                var form = coreService.getGetComponentVersionsForm();
                form.setComponentStageName(componentStageName);
                form.setLimits(Map.of(ComponentVersionConstants.ENTITY_TYPE_NAME, new Limit("1")));
                var first = coreService.getComponentVersions(userVisitPK, form);
                assertThat(first.hasErrors()).isFalse();
                var result = first.getResult();
                assertThat(result.getComponentStage().getComponentStageName()).isEqualTo(componentStageName);
                assertThat(result.getComponentVersionCount()).isEqualTo(totalCount);
                assertThat(result.getComponentVersions()).hasSize(Math.min(totalCount, 1));
                if(totalCount > 0) {
                    assertThat(result.getComponentVersions().getFirst().getComponent().getComponentName())
                            .isEqualTo(getString(edges.getFirst(), "node.component.componentName"));
                    var lastCursor = getString(edges.getLast(), "cursor");
                    var afterLast = query(readOnly, """
                            query {
                                root: componentVersions(componentStageName: "%1$s", after: "%2$s") { ...Page }
                                stage: componentStage(componentStageName: "%1$s") {
                                    componentVersions(after: "%2$s") { ...Page }
                                }
                            }
                            fragment Page on ComponentVersionConnection {
                                totalCount
                                edges { node { component { componentName } } }
                            }
                            """.formatted(componentStageName, lastCursor));
                    assertThat(afterLast).doesNotContainKey("errors");
                    assertThat(getMap(afterLast, "data.root")).isEqualTo(getMap(afterLast, "data.stage.componentVersions"));
                    assertThat(getLong(afterLast, "data.root.totalCount")).isEqualTo(totalCount);
                    assertThat(getList(afterLast, "data.root.edges")).isEmpty();
                }
                form.setLimits(Map.of(ComponentVersionConstants.ENTITY_TYPE_NAME, new Limit("1", Integer.toString(totalCount))));
                var empty = coreService.getComponentVersions(userVisitPK, form);
                assertThat(empty.hasErrors()).isFalse();
                assertThat(empty.getResult().getComponentStage().getComponentStageName()).isEqualTo(componentStageName);
                assertThat(empty.getResult().getComponentVersionCount()).isEqualTo(totalCount);
                assertThat(empty.getResult().getComponentVersions()).isEmpty();
            }
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

}
