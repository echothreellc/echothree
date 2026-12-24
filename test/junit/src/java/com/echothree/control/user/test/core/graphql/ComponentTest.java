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

package com.echothree.control.user.test.core.graphql;

import com.echothree.control.user.authentication.common.AuthenticationUtil;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.common.transfer.ComponentTransfer;
import com.echothree.model.data.core.common.ComponentConstants;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ComponentTest
        extends GraphQlTestCase {

    private Map<String, Object> query(boolean readOnly, String query)
            throws Exception {
        return readOnly ? executeUsingGet(query) : executeUsingPost(query);
    }

    private void login()
            throws Exception {
        var response = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);

        assertThat(getBoolean(response, "data.employeeLogin.commandResult.hasErrors")).isFalse();
    }

    @Test
    public void coreFindsComponentByEachSelectorAndRejectsInvalidSelectors()
            throws Exception {
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var form = coreService.getGetComponentForm();
            form.setComponentVendorName("ECHO_THREE");
            form.setComponentName("CoreService");
            var naturalKeyResponse = coreService.getComponent(userVisitPK, form);
            assertThat(naturalKeyResponse.hasErrors()).isFalse();
            var component = naturalKeyResponse.getExecutionResult().getResult().getComponent();
            var entityInstance = component.getEntityInstance();
            assertThat(component.getDescription()).isEqualTo("Core Service");
            assertThat(entityInstance.getUuid()).isNotBlank();
            assertThat(entityInstance.getEntityRef()).isNotBlank();

            form = coreService.getGetComponentForm();
            form.setUuid(entityInstance.getUuid());
            var uuidResponse = coreService.getComponent(userVisitPK, form);
            assertThat(uuidResponse.hasErrors()).isFalse();
            assertThat(uuidResponse.getExecutionResult().getResult().getComponent().getEntityInstance().getEntityRef())
                    .isEqualTo(entityInstance.getEntityRef());

            form.setEntityRef(entityInstance.getEntityRef());
            assertThat(coreService.getComponent(userVisitPK, form).containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            form.setUuid(null);
            var entityRefResponse = coreService.getComponent(userVisitPK, form);
            assertThat(entityRefResponse.hasErrors()).isFalse();
            assertThat(entityRefResponse.getExecutionResult().getResult().getComponent().getEntityInstance().getUuid())
                    .isEqualTo(entityInstance.getUuid());

            var vendorForm = coreService.getGetComponentVendorForm();
            vendorForm.setComponentVendorName("ECHO_THREE");
            var vendorResponse = coreService.getComponentVendor(userVisitPK, vendorForm);
            assertThat(vendorResponse.hasErrors()).isFalse();
            form.setEntityRef(vendorResponse.getExecutionResult().getResult().getComponentVendor().getEntityInstance().getEntityRef());
            assertThat(coreService.getComponent(userVisitPK, form).containsExecutionError(ExecutionErrors.InvalidEntityType.name())).isTrue();

            form.setEntityRef("malformed");
            assertThat(coreService.getComponent(userVisitPK, form).hasErrors()).isTrue();
            form.setEntityRef(null);
            form.setUuid("malformed");
            assertThat(coreService.getComponent(userVisitPK, form).hasErrors()).isTrue();
            form.setUuid(UUID.randomUUID().toString());
            assertThat(coreService.getComponent(userVisitPK, form).containsExecutionError(ExecutionErrors.UnknownUuid.name())).isTrue();
            form.setUuid(null);
            form.setComponentName("MISSING2555");
            assertThat(coreService.getComponent(userVisitPK, form).containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            form.setComponentVendorName("ECHO_THREE");
            assertThat(coreService.getComponent(userVisitPK, form).containsExecutionError(ExecutionErrors.UnknownComponentName.name())).isTrue();
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @Test
    public void coreLimitedListRetainsVendorAndUnpagedCount()
            throws Exception {
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var form = coreService.getGetComponentsForm();
            form.setComponentVendorName("ECHO_THREE");
            var fullResponse = coreService.getComponents(userVisitPK, form);
            assertThat(fullResponse.hasErrors()).isFalse();
            var components = fullResponse.getExecutionResult().getResult().getComponents();
            assertThat(components).extracting(ComponentTransfer::getComponentName).isSorted().hasSizeGreaterThan(1);

            form.setLimits(Map.of(ComponentConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
            var limitedResponse = coreService.getComponents(userVisitPK, form);
            assertThat(limitedResponse.hasErrors()).isFalse();
            var limitedResult = limitedResponse.getExecutionResult().getResult();
            assertThat(limitedResult.getComponentCount()).isEqualTo(components.size());
            assertThat(limitedResult.getComponentVendor().getComponentVendorName()).isEqualTo("ECHO_THREE");
            assertThat(limitedResult.getComponents()).extracting(ComponentTransfer::getComponentName)
                    .containsExactly(components.get(1).getComponentName());

            form.setLimits(Map.of(ComponentConstants.ENTITY_TYPE_NAME, new Limit("1", Integer.toString(components.size()))));
            var emptyResponse = coreService.getComponents(userVisitPK, form);
            assertThat(emptyResponse.hasErrors()).isFalse();
            var emptyResult = emptyResponse.getExecutionResult().getResult();
            assertThat(emptyResult.getComponentCount()).isEqualTo(components.size());
            assertThat(emptyResult.getComponentVendor().getComponentVendorName()).isEqualTo("ECHO_THREE");
            assertThat(emptyResult.getComponents()).isEmpty();
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void anonymousComponentQueriesReturnNullAndEmptyConnection(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    component(componentVendorName: "ECHO_THREE", componentName: "CoreService") { id }
                    components { totalCount edges { node { id } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.component")).isNull();
        assertThat(getLong(body, "data.components.totalCount")).isZero();
        assertThat(getList(body, "data.components.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void componentQueriesValidateSelectorsAndMatchVendorPagination(boolean readOnly)
            throws Exception {
        login();
        var body = query(readOnly, """
                query {
                    component(componentVendorName: "ECHO_THREE", componentName: "CoreService") {
                        id componentName description componentVendor { id componentVendorName }
                    }
                    root: components(componentVendorName: "ECHO_THREE", first: 1) { ...Page }
                    vendor: componentVendor(componentVendorName: "ECHO_THREE") { components(first: 1) { ...Page } }
                    missingVendor: components(componentVendorName: "MISSING2555") { ...Page }
                }
                fragment Page on ComponentConnection {
                    totalCount edges { cursor node { id componentName } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.component.description")).isEqualTo("Core Service");
        assertThat(getString(body, "data.component.componentVendor.componentVendorName")).isEqualTo("ECHO_THREE");
        var totalCount = getLong(body, "data.root.totalCount");
        assertThat(totalCount).isGreaterThan(1);
        var firstPage = getList(body, "data.root.edges");
        assertThat(firstPage).hasSize(1);
        assertThat(getMap(body, "data.vendor.components")).isEqualTo(getMap(body, "data.root"));
        assertThat(getLong(body, "data.missingVendor.totalCount")).isZero();
        assertThat(getList(body, "data.missingVendor.edges")).isEmpty();

        var componentId = getString(body, "data.component.id");
        var vendorId = getString(body, "data.component.componentVendor.id");
        var cursor = getString(firstPage.getFirst(), "cursor");
        var next = query(readOnly, """
                query {
                    byId: component(id: "%1$s") { id componentName }
                    conflicting: component(id: "%1$s", componentVendorName: "ECHO_THREE", componentName: "CoreService") { id }
                    incomplete: component(componentName: "CoreService") { id }
                    missing: component(componentVendorName: "ECHO_THREE", componentName: "MISSING2555") { id }
                    wrongType: component(id: "%2$s") { id }
                    invalidId: component(id: "invalid") { id }
                    root: components(componentVendorName: "ECHO_THREE", after: "%3$s") { ...Page }
                    vendor: componentVendor(componentVendorName: "ECHO_THREE") { components(after: "%3$s") { ...Page } }
                }
                fragment Page on ComponentConnection {
                    totalCount edges { cursor node { id componentName } }
                }
                """.formatted(componentId, vendorId, cursor));

        assertThat(next).doesNotContainKey("errors");
        assertThat(getString(next, "data.byId.id")).isEqualTo(componentId);
        assertThat(getString(next, "data.byId.componentName")).isEqualTo("CoreService");
        for(var selector : new String[] {"conflicting", "incomplete", "missing", "wrongType", "invalidId"}) {
            assertThat(getMap(next, "data." + selector)).isNull();
        }
        assertThat(getLong(next, "data.root.totalCount")).isEqualTo(totalCount);
        assertThat(getList(next, "data.root.edges")).hasSize(Math.toIntExact(totalCount - 1));
        assertThat(getMap(next, "data.vendor.components")).isEqualTo(getMap(next, "data.root"));
    }

}
