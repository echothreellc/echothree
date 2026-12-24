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
import com.echothree.control.user.core.common.form.CreateComponentVersionForm;
import com.echothree.control.user.core.common.form.DeleteComponentVersionForm;
import com.echothree.control.user.core.common.spec.ComponentSpec;
import com.echothree.control.user.graphql.server.schema.util.GraphQlSchemaUtils;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLNonNull;
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ComponentVersionMutationTest
        extends GraphQlTestCase {

    private static String testName() {
        return "TEST_VERSION_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    private static String byComponent(String componentName) {
        return "componentVendorName: \"ECHO_THREE\", componentName: \"%s\"".formatted(componentName);
    }

    private static String versionFields(String componentStageName, String buildNumber) {
        return ", majorRevision: \"1\", minorRevision: \"0\", componentStageName: \"%s\", buildNumber: \"%s\""
                .formatted(componentStageName, buildNumber);
    }

    private Map<String, Object> mutate(String mutation, String arguments) throws Exception {
        var clientMutationId = UUID.randomUUID().toString();
        var response = executeUsingPost("""
                mutation {
                    %s(input: { %s, clientMutationId: "%s" }) {
                        clientMutationId
                        commandResult {
                            hasErrors
                            hasSecurityMessages
                            hasValidationErrors
                            executionErrors { key }
                        }
                    }
                }
                """.formatted(mutation, arguments, clientMutationId));

        assertThat(response).doesNotContainKey("errors");
        var payload = getMap(response, "data." + mutation);
        assertThat(getString(payload, "clientMutationId")).isEqualTo(clientMutationId);
        return payload;
    }

    private Map<String, Object> readVersion(String componentName) throws Exception {
        var response = executeUsingGet("""
                query {
                    componentVersion(%s) {
                        majorRevision
                        minorRevision
                        buildNumber
                        componentStage { componentStageName }
                    }
                }
                """.formatted(byComponent(componentName)));

        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.componentVersion");
    }

    private void assertVersion(String componentName, String componentStageName, int buildNumber) throws Exception {
        var version = readVersion(componentName);

        assertThat(getInteger(version, "majorRevision")).isEqualTo(1);
        assertThat(getInteger(version, "minorRevision")).isZero();
        assertThat(getInteger(version, "buildNumber")).isEqualTo(buildNumber);
        assertThat(getString(version, "componentStage.componentStageName")).isEqualTo(componentStageName);
    }

    @Test
    public void schemaUsesTheParentKeyWithoutVersionIdentifiers() {
        var schemas = GraphQlSchemaUtils.getInstance();

        assertThat(schemas.getReadOnlySchema().getMutationType()).isNull();

        for(var name : new String[]{"createComponentVersion", "editComponentVersion", "deleteComponentVersion"}) {
            var mutation = schemas.getSchema().getMutationType().getFieldDefinition(name);
            var input = (GraphQLInputObjectType) GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
            var output = (GraphQLObjectType) GraphQLTypeUtil.unwrapAll(mutation.getType());

            assertThat(input.getFieldDefinition("componentVendorName").getType()).isInstanceOf(GraphQLNonNull.class);
            assertThat(input.getFieldDefinition("componentName").getType()).isInstanceOf(GraphQLNonNull.class);
            assertThat(input.getFieldDefinitions()).extracting(field -> field.getName()).doesNotContain("id", "uuid", "entityRef");
            assertThat(output.getFieldDefinitions()).extracting(field -> field.getName())
                    .contains("commandResult", "clientMutationId").doesNotContain("id", "uuid", "entityRef");
        }

        for(var spec : List.of(CreateComponentVersionForm.class, ComponentSpec.class, DeleteComponentVersionForm.class)) {
            assertThat(spec.getMethods()).extracting(Method::getName)
                    .doesNotContain("getId", "setId", "getUuid", "setUuid", "getEntityRef", "setEntityRef");
        }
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

        var key = byComponent(testName());

        for(var entry : Map.of("createComponentVersion", key + versionFields("DEVELOPMENT", "1"),
                "editComponentVersion", key + ", buildNumber: \"2\"", "deleteComponentVersion", key).entrySet()) {
            assertThat(getBoolean(mutate(entry.getKey(), entry.getValue()), "commandResult.hasSecurityMessages")).as(entry.getKey()).isTrue();
        }
    }

    @Test
    public void relayVersionCanReturnToAnEarlierBuild() throws Exception {
        var login = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(login, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var visit = authentication.getDataLoaderUserVisit();
        var componentName = testName();
        var key = byComponent(componentName);
        var original = key + versionFields("DEVELOPMENT", "-1");

        try {
            createComponent(core, visit, componentName);
            assertThat(getList(mutate("createComponentVersion", key + versionFields("MISSING2558", "-1")), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.UnknownComponentStageName.name());
            assertThat(getBoolean(mutate("createComponentVersion", original), "commandResult.hasErrors")).isFalse();
            assertVersion(componentName, "DEVELOPMENT", -1);

            assertThat(getList(mutate("createComponentVersion", original), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.DuplicateComponentVersion.name());
            assertThat(getBoolean(mutate("editComponentVersion", key + ", majorRevision: \"-1\""),
                    "commandResult.hasValidationErrors")).isTrue();
            assertThat(getList(mutate("editComponentVersion", key + ", componentStageName: \"MISSING2558\""), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.UnknownComponentStageName.name());
            assertVersion(componentName, "DEVELOPMENT", -1);

            assertThat(getBoolean(mutate("editComponentVersion", key + ", componentStageName: \"BETA\", buildNumber: \"2\""),
                    "commandResult.hasErrors")).isFalse();
            assertVersion(componentName, "BETA", 2);

            assertThat(getBoolean(mutate("editComponentVersion", original), "commandResult.hasErrors")).isFalse();
            assertVersion(componentName, "DEVELOPMENT", -1);

            assertThat(getBoolean(mutate("deleteComponentVersion", key), "commandResult.hasErrors")).isFalse();
            assertThat(readVersion(componentName)).isNull();
            assertThat(getList(mutate("deleteComponentVersion", key), "commandResult.executionErrors"))
                    .extracting(error -> error.get("key")).contains(ExecutionErrors.UnknownComponentVersion.name());
            assertThat(readVersion("CoreService")).isNotNull();
        } finally {
            cleanupComponent(core, visit, componentName);
        }
    }

    @Test
    public void coreLocksUpdatesAbandonsAndRetiresByComponentKey() throws Exception {
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var visit = authentication.getDataLoaderUserVisit();
        var componentName = testName();

        try {
            createComponent(core, visit, componentName);
            assertThat(core.createComponentVersion(visit, versionForm(core, componentName)).hasErrors()).isFalse();

            var spec = core.getComponentSpec();
            spec.setComponentName(componentName);
            var form = core.getEditComponentVersionForm();
            form.setSpec(spec);
            form.setEditMode(EditMode.LOCK);

            assertThat(core.editComponentVersion(visit, form).hasValidationErrors()).isTrue();
            spec.setComponentName(null);
            spec.setComponentVendorName("ECHO_THREE");
            assertThat(core.editComponentVersion(visit, form).hasValidationErrors()).isTrue();

            spec.setComponentName(componentName);
            var locked = core.editComponentVersion(visit, form);
            assertThat(locked.hasErrors()).isFalse();
            assertThat(locked.getResult().getEdit().getBuildNumber()).isEqualTo("1");

            form.setEditMode(EditMode.ABANDON);
            assertThat(core.editComponentVersion(visit, form).hasErrors()).isFalse();

            form.setEditMode(EditMode.LOCK);
            locked = core.editComponentVersion(visit, form);
            assertThat(locked.hasErrors()).isFalse();
            var edit = locked.getResult().getEdit();
            edit.setBuildNumber("2");
            form.setEdit(edit);
            form.setEditMode(EditMode.UPDATE);
            assertThat(core.editComponentVersion(visit, form).hasErrors()).isFalse();

            var read = core.getGetComponentVersionForm();
            read.setComponentVendorName("ECHO_THREE");
            read.setComponentName(componentName);
            assertThat(core.getComponentVersion(visit, read).getResult().getComponentVersion().getBuildNumber()).isEqualTo(2);

            var delete = core.getDeleteComponentVersionForm();
            delete.setComponentName(componentName);
            assertThat(core.deleteComponentVersion(visit, delete).hasValidationErrors()).isTrue();
            delete.setComponentName(null);
            delete.setComponentVendorName("ECHO_THREE");
            assertThat(core.deleteComponentVersion(visit, delete).hasValidationErrors()).isTrue();
            delete.setComponentName(componentName);
            assertThat(core.deleteComponentVersion(visit, delete).hasErrors()).isFalse();
            assertThat(core.getComponentVersion(visit, read).containsExecutionError(ExecutionErrors.UnknownComponentVersion.name())).isTrue();

            var component = core.getGetComponentForm();
            component.setComponentVendorName("ECHO_THREE");
            component.setComponentName(componentName);
            assertThat(core.getComponent(visit, component).hasErrors()).isFalse();
        } finally {
            cleanupComponent(core, visit, componentName);
        }
    }

    @Test
    public void concurrentCreatesAllowOnlyOneActiveVersion() throws Exception {
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var visit = authentication.getDataLoaderUserVisit();
        var secondVisit = authentication.getDataLoaderUserVisit();
        var componentName = testName();

        try(var executor = Executors.newFixedThreadPool(2)) {
            createComponent(core, visit, componentName);
            var start = new CountDownLatch(1);
            var firstForm = versionForm(core, componentName);
            var secondForm = versionForm(core, componentName);

            var first = executor.submit(() -> {
                start.await();
                return core.createComponentVersion(visit, firstForm);
            });
            var second = executor.submit(() -> {
                start.await();
                return core.createComponentVersion(secondVisit, secondForm);
            });
            start.countDown();

            var results = List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
            assertThat(results).filteredOn(result -> !result.hasErrors()).hasSize(1);
            assertThat(results).filteredOn(result -> result.containsExecutionError(ExecutionErrors.DuplicateComponentVersion.name())).hasSize(1);
        } finally {
            try {
                cleanupComponent(core, visit, componentName);
            } finally {
                authentication.invalidateUserVisit(secondVisit);
            }
        }
    }

    private static void createComponent(CoreService core, UserVisitPK visit, String componentName) {
        var create = core.getCreateComponentForm();
        create.setComponentVendorName("ECHO_THREE");
        create.setComponentName(componentName);
        create.setDescription("Component Version mutation test");
        assertThat(core.createComponent(visit, create).hasErrors()).isFalse();
    }

    private static CreateComponentVersionForm versionForm(CoreService core, String componentName) {
        var create = core.getCreateComponentVersionForm();
        create.setComponentVendorName("ECHO_THREE");
        create.setComponentName(componentName);
        create.setComponentStageName("DEVELOPMENT");
        create.setMajorRevision("1");
        create.setMinorRevision("0");
        create.setBuildNumber("1");
        return create;
    }

    private static void cleanupComponent(CoreService core, UserVisitPK visit, String componentName) throws Exception {
        try {
            var delete = core.getDeleteComponentForm();
            delete.setComponentVendorName("ECHO_THREE");
            delete.setComponentName(componentName);
            var result = core.deleteComponent(visit, delete);
            assertThat(!result.hasErrors() || result.containsExecutionError(ExecutionErrors.UnknownComponentName.name())).isTrue();
        } finally {
            AuthenticationUtil.getHome().invalidateUserVisit(visit);
        }
    }

}
