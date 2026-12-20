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
import com.echothree.control.user.core.common.CoreService;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.core.common.spec.ComponentUniversalSpec;
import com.echothree.control.user.graphql.server.schema.util.GraphQlSchemaUtils;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ComponentMutationTest
        extends GraphQlTestCase {

    private static String testName() {
        return "TEST_COMPONENT_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    private Map<String, Object> mutate(String mutation, String arguments) throws Exception {
        var clientMutationId = UUID.randomUUID().toString();
        var response = executeUsingPost("""
                mutation {
                    %s(input: { %s, clientMutationId: "%s" }) {
                        clientMutationId
                        %s
                        commandResult {
                            hasErrors
                            hasSecurityMessages
                            hasValidationErrors
                            executionErrors { key }
                        }
                    }
                }
                """.formatted(mutation, arguments, clientMutationId, mutation.equals("deleteComponent") ? "" : "id"));

        assertThat(response).doesNotContainKey("errors");
        var payload = getMap(response, "data." + mutation);
        assertThat(getString(payload, "clientMutationId")).isEqualTo(clientMutationId);
        return payload;
    }

    private Map<String, Object> readComponent(String arguments) throws Exception {
        var response = executeUsingGet("""
                query { component(%s) { id componentName description } }
                """.formatted(arguments));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.component");
    }

    private static String byName(String componentName) {
        return "componentVendorName: \"ECHO_THREE\", componentName: \"%s\"".formatted(componentName);
    }

    @Test
    public void componentMutationsAreWritableOnly() {
        var schemas = GraphQlSchemaUtils.getInstance();
        assertThat(schemas.getReadOnlySchema().getMutationType()).isNull();
        assertThat(schemas.getSchema().getMutationType().getFieldDefinitions())
                .extracting(field -> field.getName())
                .contains("createComponent", "editComponent", "deleteComponent");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void deniesAnonymousAndCustomerMutations(boolean customer) throws Exception {
        if(customer) {
            var login = executeUsingPost("""
                    mutation {
                        customerLogin(input: { username: "TestC@echothree.com", password: "password" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """);
            assertThat(getBoolean(login, "data.customerLogin.commandResult.hasErrors")).isFalse();
        }

        for(var entry : Map.of(
                "createComponent", byName(testName()) + ", description: \"Denied\"",
                "editComponent", "componentVendorName: \"ECHO_THREE\", originalComponentName: \"CoreService\", description: \"Denied\"",
                "deleteComponent", byName("CoreService")).entrySet()) {
            var result = mutate(entry.getKey(), entry.getValue());
            assertThat(getBoolean(result, "commandResult.hasSecurityMessages")).as(entry.getKey()).isTrue();
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void graphQlEditAndDeleteUseTheOriginalSelectorAndStableId(boolean byId) throws Exception {
        var login = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(login, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var componentName = testName();
        var renamedComponentName = testName();
        var createInput = byName(componentName) + ", description: \"Initial description\"";
        var created = mutate("createComponent", createInput);
        assertThat(getBoolean(created, "commandResult.hasErrors")).isFalse();
        var id = getString(created, "id");
        assertThat(id).isNotBlank();
        var idInput = "id: \"%s\"".formatted(id);
        var editSelector = byId ? idInput : "componentVendorName: \"ECHO_THREE\", originalComponentName: \"%s\"".formatted(componentName);
        var deleted = false;

        try {
            assertThat(getList(mutate("createComponent", createInput), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.DuplicateComponentName.name());
            assertThat(getList(mutate("editComponent", editSelector + ", componentName: \"CoreService\""), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.DuplicateComponentName.name());
            assertThat(getBoolean(mutate("editComponent", editSelector + ", description: null"),
                    "commandResult.hasValidationErrors")).isTrue();

            var edited = mutate("editComponent", editSelector + ", componentName: \"%s\"".formatted(renamedComponentName));
            assertThat(getBoolean(edited, "commandResult.hasErrors")).isFalse();
            assertThat(getString(edited, "id")).isEqualTo(id);
            assertThat(readComponent(byName(componentName))).isNull();
            assertThat(readComponent(idInput)).containsEntry("componentName", renamedComponentName)
                    .containsEntry("description", "Initial description");

            var removed = mutate("deleteComponent", byId ? idInput : byName(renamedComponentName));
            assertThat(getBoolean(removed, "commandResult.hasErrors")).isFalse();
            deleted = true;
            assertThat(readComponent(idInput)).isNull();
            assertThat(readComponent(byName(renamedComponentName))).isNull();
            assertThat(readComponent(byName("CoreService"))).isNotNull();
        } finally {
            if(!deleted) {
                assertThat(getBoolean(mutate("deleteComponent", idInput), "commandResult.hasErrors")).isFalse();
            }
        }
    }

    @Test
    public void coreUsesAllComponentSelectorsAndCascadesDeletes() throws Exception {
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var visit = authentication.getDataLoaderUserVisit();
        var componentVendorName = testName();
        var unrelatedVendorName = testName();
        var vendorDeleted = false;

        try {
            createVendor(core, visit, componentVendorName);
            createVendor(core, visit, unrelatedVendorName);
            createComponentWithVersion(core, visit, unrelatedVendorName, "DIRECT");
            for(var selector : new String[]{"name", "uuid", "entityRef"}) {
                var componentName = "DIRECT";
                createComponentWithVersion(core, visit, componentVendorName, componentName);
                var read = core.getGetComponentForm();
                read.setComponentVendorName(componentVendorName);
                read.setComponentName(componentName);
                var entity = core.getComponent(visit, read).getResult().getComponent().getEntityInstance();

                var editForm = core.getEditComponentForm();
                var spec = core.getComponentUniversalSpec();
                setSelector(spec, selector, componentVendorName, componentName, entity.getUuid(), entity.getEntityRef());
                editForm.setSpec(spec);
                editForm.setEditMode(EditMode.LOCK);
                var locked = core.editComponent(visit, editForm);
                assertThat(locked.hasErrors()).isFalse();
                assertThat(locked.getResult().getEdit().getDescription()).isEqualTo("Initial");
                editForm.setEditMode(EditMode.ABANDON);
                assertThat(core.editComponent(visit, editForm).hasErrors()).isFalse();
                editForm.setEditMode(EditMode.LOCK);
                locked = core.editComponent(visit, editForm);
                assertThat(locked.hasErrors()).isFalse();
                var edit = locked.getResult().getEdit();
                edit.setDescription("Updated");
                editForm.setEdit(edit);
                editForm.setEditMode(EditMode.UPDATE);
                assertThat(core.editComponent(visit, editForm).hasErrors()).isFalse();
                assertThat(core.getComponent(visit, read).getResult().getComponent().getDescription()).isEqualTo("Updated");

                var delete = core.getDeleteComponentForm();
                setSelector(delete, selector, componentVendorName, componentName, entity.getUuid(), entity.getEntityRef());
                assertThat(core.deleteComponent(visit, delete).hasErrors()).isFalse();
                assertThat(core.getComponent(visit, read).containsExecutionError(ExecutionErrors.UnknownComponentName.name())).isTrue();
                assertThat(core.deleteComponent(visit, delete).hasErrors()).isTrue();
            }

            createComponentWithVersion(core, visit, componentVendorName, "FIRST");
            createComponentWithVersion(core, visit, componentVendorName, "SECOND");
            deleteVendor(core, visit, componentVendorName);
            vendorDeleted = true;
            var list = core.getGetComponentVersionsForm();
            list.setComponentStageName("DEVELOPMENT");
            var versions = core.getComponentVersions(visit, list).getResult().getComponentVersions();
            assertThat(versions).noneMatch(version ->
                    version.getComponent().getComponentVendor().getComponentVendorName().equals(componentVendorName));
            assertThat(versions).anyMatch(version ->
                    version.getComponent().getComponentVendor().getComponentVendorName().equals(unrelatedVendorName));
            var stage = core.getGetComponentStageForm();
            stage.setComponentStageName("DEVELOPMENT");
            assertThat(core.getComponentStage(visit, stage).hasErrors()).isFalse();
        } finally {
            try {
                if(!vendorDeleted) {
                    deleteVendor(core, visit, componentVendorName);
                }
                deleteVendor(core, visit, unrelatedVendorName);
            } finally {
                authentication.invalidateUserVisit(visit);
            }
        }
    }

    private static void setSelector(ComponentUniversalSpec spec, String selector, String componentVendorName, String componentName,
            String uuid, String entityRef) {
        switch(selector) {
            case "name" -> {
                spec.setComponentVendorName(componentVendorName);
                spec.setComponentName(componentName);
            }
            case "uuid" -> spec.setUuid(uuid);
            case "entityRef" -> spec.setEntityRef(entityRef);
            default -> throw new IllegalArgumentException(selector);
        }
    }

    private static void createVendor(CoreService core, UserVisitPK visit, String componentVendorName) {
        var form = core.getCreateComponentVendorForm();
        form.setComponentVendorName(componentVendorName);
        form.setDescription("Component mutation test vendor");
        assertThat(core.createComponentVendor(visit, form).hasErrors()).isFalse();
    }

    private static void deleteVendor(CoreService core, UserVisitPK visit, String componentVendorName) {
        var form = core.getDeleteComponentVendorForm();
        form.setComponentVendorName(componentVendorName);
        assertThat(core.deleteComponentVendor(visit, form).hasErrors()).isFalse();
    }

    private static void createComponentWithVersion(CoreService core, UserVisitPK visit, String componentVendorName, String componentName) {
        var form = core.getCreateComponentForm();
        form.setComponentVendorName(componentVendorName);
        form.setComponentName(componentName);
        form.setDescription("Initial");
        assertThat(core.createComponent(visit, form).hasErrors()).isFalse();

        var version = core.getCreateComponentVersionForm();
        version.setComponentVendorName(componentVendorName);
        version.setComponentName(componentName);
        version.setComponentStageName("DEVELOPMENT");
        version.setMajorRevision("1");
        version.setMinorRevision("0");
        version.setBuildNumber("1");
        assertThat(core.createComponentVersion(visit, version).hasErrors()).isFalse();
    }

}
