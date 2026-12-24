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
import com.echothree.control.user.core.common.CoreService;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.core.common.spec.ComponentStageUniversalSpec;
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

public class ComponentStageMutationTest
        extends GraphQlTestCase {

    private static String testName() {
        return "TEST_STAGE_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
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
                """.formatted(mutation, arguments, clientMutationId, mutation.equals("deleteComponentStage") ? "" : "id"));

        assertThat(response).doesNotContainKey("errors");
        var payload = getMap(response, "data." + mutation);
        assertThat(getString(payload, "clientMutationId")).isEqualTo(clientMutationId);
        return payload;
    }

    private Map<String, Object> readComponentStage(String arguments) throws Exception {
        var response = executeUsingGet("""
                query { componentStage(%s) { id componentStageName description relativeAge } }
                """.formatted(arguments));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.componentStage");
    }

    private static String byName(String componentStageName) {
        return "componentStageName: \"%s\"".formatted(componentStageName);
    }

    @Test
    public void componentMutationsAreWritableOnly() {
        var schemas = GraphQlSchemaUtils.getInstance();
        assertThat(schemas.getReadOnlySchema().getMutationType()).isNull();
        assertThat(schemas.getSchema().getMutationType().getFieldDefinitions())
                .extracting(field -> field.getName())
                .contains("createComponentStage", "editComponentStage", "deleteComponentStage");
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
                "createComponentStage", byName(testName()) + ", description: \"Denied\", relativeAge: \"70\"",
                "editComponentStage", "originalComponentStageName: \"%s\", description: \"Denied\"".formatted(testName()),
                "deleteComponentStage", byName(testName())).entrySet()) {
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

        var componentStageName = testName();
        var renamedComponentStageName = testName();
        var createInput = byName(componentStageName) + ", description: \"Initial description\", relativeAge: \"70\"";
        var created = mutate("createComponentStage", createInput);
        assertThat(getBoolean(created, "commandResult.hasErrors")).isFalse();
        var id = getString(created, "id");
        assertThat(id).isNotBlank();
        var idInput = "id: \"%s\"".formatted(id);
        var editSelector = byId ? idInput : "originalComponentStageName: \"%s\"".formatted(componentStageName);
        var deleted = false;
        try {
            assertThat(getBoolean(mutate("createComponentStage", byName(testName()) + ", description: \"Invalid\", relativeAge: \"-1\""),
                    "commandResult.hasValidationErrors")).isTrue();
            assertThat(getList(mutate("deleteComponentStage", byName(testName())), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.UnknownComponentStageName.name());
            assertThat(getList(mutate("createComponentStage", createInput), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.DuplicateComponentStageName.name());
            assertThat(getList(mutate("editComponentStage", editSelector + ", componentStageName: \"DEVELOPMENT\""), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.DuplicateComponentStageName.name());
            assertThat(getBoolean(mutate("editComponentStage", editSelector + ", description: null"),
                    "commandResult.hasValidationErrors")).isTrue();

            var edited = mutate("editComponentStage", editSelector + ", componentStageName: \"%s\", relativeAge: \"71\"".formatted(renamedComponentStageName));
            assertThat(getBoolean(edited, "commandResult.hasErrors")).isFalse();
            assertThat(getString(edited, "id")).isEqualTo(id);
            assertThat(readComponentStage(byName(componentStageName))).isNull();
            var updated = readComponentStage(idInput);
            assertThat(updated).containsEntry("componentStageName", renamedComponentStageName)
                    .containsEntry("description", "Initial description");
            assertThat(getInteger(updated, "relativeAge")).isEqualTo(71);

            var removed = mutate("deleteComponentStage", byId ? idInput : byName(renamedComponentStageName));
            assertThat(getBoolean(removed, "commandResult.hasErrors")).isFalse();
            deleted = true;
            assertThat(readComponentStage(idInput)).isNull();
            assertThat(readComponentStage(byName(renamedComponentStageName))).isNull();
            assertThat(readComponentStage(byName("DEVELOPMENT"))).isNotNull();
        } finally {
            if(!deleted) {
                assertThat(getBoolean(mutate("deleteComponentStage", idInput), "commandResult.hasErrors")).isFalse();
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "uuid", "entityRef"})
    public void coreEditAndDeleteUseAllSelectors(String selector) throws Exception {
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var visit = authentication.getDataLoaderUserVisit();
        var componentStageName = testName();
        var created = false;
        var deleted = false;

        try {
            createStage(core, visit, componentStageName);
            created = true;
            var read = core.getGetComponentStageForm();
            read.setComponentStageName(componentStageName);
            var entity = core.getComponentStage(visit, read).getResult().getComponentStage().getEntityInstance();

            var spec = core.getComponentStageUniversalSpec();
            setSelector(spec, selector, componentStageName, entity.getUuid(), entity.getEntityRef());
            var editForm = core.getEditComponentStageForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            var locked = core.editComponentStage(visit, editForm);
            assertThat(locked.hasErrors()).isFalse();
            assertThat(locked.getResult().getEdit().getRelativeAge()).isEqualTo("70");

            editForm.setEditMode(EditMode.ABANDON);
            assertThat(core.editComponentStage(visit, editForm).hasErrors()).isFalse();

            editForm.setEditMode(EditMode.LOCK);
            locked = core.editComponentStage(visit, editForm);
            assertThat(locked.hasErrors()).isFalse();
            var edit = locked.getResult().getEdit();
            edit.setDescription("Updated");
            edit.setRelativeAge("71");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(core.editComponentStage(visit, editForm).hasErrors()).isFalse();

            var updated = core.getComponentStage(visit, read).getResult().getComponentStage();
            assertThat(updated.getDescription()).isEqualTo("Updated");
            assertThat(updated.getRelativeAge()).isEqualTo(71);
            assertThat(updated.getEntityInstance().getUuid()).isEqualTo(entity.getUuid());

            var delete = core.getDeleteComponentStageForm();
            setSelector(delete, selector, componentStageName, entity.getUuid(), entity.getEntityRef());
            assertThat(core.deleteComponentStage(visit, delete).hasErrors()).isFalse();
            deleted = true;
            assertThat(core.getComponentStage(visit, read).containsExecutionError(ExecutionErrors.UnknownComponentStageName.name())).isTrue();
            assertThat(core.deleteComponentStage(visit, delete).hasErrors()).isTrue();
        } finally {
            try {
                if(created && !deleted) {
                    deleteStage(core, visit, componentStageName);
                }
            } finally {
                authentication.invalidateUserVisit(visit);
            }
        }
    }

    @Test
    public void stageDeleteCascadesToVersionsAcrossComponents() throws Exception {
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var visit = authentication.getDataLoaderUserVisit();
        var componentStageName = testName();
        var unrelatedStageName = testName();
        var componentVendorName = testName();
        var vendorCreated = false;
        var stageCreated = false;
        var unrelatedStageCreated = false;

        try {
            createStage(core, visit, componentStageName);
            stageCreated = true;
            createStage(core, visit, unrelatedStageName);
            unrelatedStageCreated = true;

            var vendor = core.getCreateComponentVendorForm();
            vendor.setComponentVendorName(componentVendorName);
            vendor.setDescription("Stage cascade test");
            assertThat(core.createComponentVendor(visit, vendor).hasErrors()).isFalse();
            vendorCreated = true;

            createComponentWithVersion(core, visit, componentVendorName, "FIRST", componentStageName);
            createComponentWithVersion(core, visit, componentVendorName, "SECOND", componentStageName);
            createComponentWithVersion(core, visit, componentVendorName, "UNRELATED", unrelatedStageName);

            deleteStage(core, visit, componentStageName);
            stageCreated = false;

            var versions = core.getGetComponentVersionsForm();
            var versionResult = core.getComponentVersions(visit, versions);
            assertThat(versionResult.hasErrors()).isFalse();
            assertThat(versionResult.getResult().getComponentVersions())
                    .filteredOn(version -> version.getComponent().getComponentVendor().getComponentVendorName().equals(componentVendorName))
                    .extracting(version -> version.getComponent().getComponentName()).containsExactly("UNRELATED");

            for(var componentName : new String[]{"FIRST", "SECOND", "UNRELATED"}) {
                var component = core.getGetComponentForm();
                component.setComponentVendorName(componentVendorName);
                component.setComponentName(componentName);
                assertThat(core.getComponent(visit, component).hasErrors()).isFalse();
            }

            var seedStage = core.getGetComponentStageForm();
            seedStage.setComponentStageName("DEVELOPMENT");
            assertThat(core.getComponentStage(visit, seedStage).hasErrors()).isFalse();
        } finally {
            try {
                if(vendorCreated) {
                    var delete = core.getDeleteComponentVendorForm();
                    delete.setComponentVendorName(componentVendorName);
                    assertThat(core.deleteComponentVendor(visit, delete).hasErrors()).isFalse();
                }
                if(stageCreated) {
                    deleteStage(core, visit, componentStageName);
                }
                if(unrelatedStageCreated) {
                    deleteStage(core, visit, unrelatedStageName);
                }
            } finally {
                authentication.invalidateUserVisit(visit);
            }
        }
    }

    private static void setSelector(ComponentStageUniversalSpec spec, String selector, String componentStageName,
            String uuid, String entityRef) {
        switch(selector) {
            case "name" -> spec.setComponentStageName(componentStageName);
            case "uuid" -> spec.setUuid(uuid);
            case "entityRef" -> spec.setEntityRef(entityRef);
            default -> throw new IllegalArgumentException(selector);
        }
    }

    private static void createStage(CoreService core, UserVisitPK visit, String componentStageName) {
        var create = core.getCreateComponentStageForm();
        create.setComponentStageName(componentStageName);
        create.setDescription("Stage mutation test");
        create.setRelativeAge("70");
        assertThat(core.createComponentStage(visit, create).hasErrors()).isFalse();
    }

    private static void deleteStage(CoreService core, UserVisitPK visit, String componentStageName) {
        var delete = core.getDeleteComponentStageForm();
        delete.setComponentStageName(componentStageName);
        assertThat(core.deleteComponentStage(visit, delete).hasErrors()).isFalse();
    }

    private static void createComponentWithVersion(CoreService core, UserVisitPK visit, String componentVendorName,
            String componentName, String componentStageName) {
        var component = core.getCreateComponentForm();
        component.setComponentVendorName(componentVendorName);
        component.setComponentName(componentName);
        component.setDescription("Stage cascade test");
        assertThat(core.createComponent(visit, component).hasErrors()).isFalse();

        var version = core.getCreateComponentVersionForm();
        version.setComponentVendorName(componentVendorName);
        version.setComponentName(componentName);
        version.setComponentStageName(componentStageName);
        version.setMajorRevision("1");
        version.setMinorRevision("0");
        version.setBuildNumber("1");
        assertThat(core.createComponentVersion(visit, version).hasErrors()).isFalse();
    }

}
