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
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.Map;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class EntityTypeTest
        extends GraphQlTestCase {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void entityTypeMutationsCreateEditAndDeleteByNameOrId(boolean identifyById)
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var componentVendorName = ComponentVendors.ECHO_THREE.name();
        var entityTypeName = "TestEntityType" + UUID.randomUUID().toString().substring(0, 8);
        var componentVendorSelector = "componentVendorName: \"%s\"".formatted(componentVendorName);
        if(identifyById) {
            var vendorQuery = executeUsingPost("""
                    query { componentVendor(%s) { id } }
                    """.formatted(componentVendorSelector));
            var componentVendorId = getString(vendorQuery, "data.componentVendor.id");
            assertThat(componentVendorId).isNotBlank();
            componentVendorSelector = "id: \"%s\"".formatted(componentVendorId);
        }

        var created = executeUsingPost("""
                mutation {
                    createEntityType(input: { %s, entityTypeName: "%s",
                            keepAllHistory: "false", isExtensible: "true", sortOrder: "20" }) {
                        id
                        commandResult { hasErrors }
                    }
                }
                """.formatted(componentVendorSelector, entityTypeName));
        assertThat(getBoolean(created, "data.createEntityType.commandResult.hasErrors")).isFalse();

        var nameSelector = """
                componentVendorName: "%s", entityTypeName: "%s"
                """.formatted(componentVendorName, entityTypeName);
        var deleted = false;
        try {
            var entityTypeId = getString(created, "data.createEntityType.id");
            assertThat(entityTypeId).isNotBlank();
            var idSelector = "id: \"%s\"".formatted(entityTypeId);
            var editNameSelector = """
                    componentVendorName: "%s", originalEntityTypeName: "%s"
                    """.formatted(componentVendorName, entityTypeName);

            if(identifyById) {
                var rejected = executeUsingPost("""
                        mutation {
                            editEntityType(input: { %s, %s, sortOrder: "30" }) { commandResult { hasErrors } }
                            deleteEntityType(input: { %s, %s }) { commandResult { hasErrors } }
                        }
                        """.formatted(idSelector, editNameSelector, idSelector, nameSelector));
                assertThat(getBoolean(rejected, "data.editEntityType.commandResult.hasErrors")).isTrue();
                assertThat(getBoolean(rejected, "data.deleteEntityType.commandResult.hasErrors")).isTrue();
            }

            var edited = executeUsingPost("""
                    mutation {
                        editEntityType(input: { %s, sortOrder: "25" }) {
                            id
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(identifyById ? idSelector : editNameSelector));
            assertThat(getBoolean(edited, "data.editEntityType.commandResult.hasErrors")).isFalse();
            assertThat(getString(edited, "data.editEntityType.id")).isEqualTo(entityTypeId);

            var updated = executeUsingPost("""
                    query { entityType(%s) { id sortOrder } }
                    """.formatted(nameSelector));
            assertThat(getString(updated, "data.entityType.id")).isEqualTo(entityTypeId);
            assertThat(getInteger(updated, "data.entityType.sortOrder")).isEqualTo(25);

            deleteEntityType(identifyById ? idSelector : nameSelector);
            deleted = true;

            var removed = executeUsingPost("""
                    query { entityType(%s) { id } }
                    """.formatted(nameSelector));
            assertThat(getMap(removed, "data.entityType")).isNull();
        } finally {
            if(!deleted) {
                deleteEntityType(nameSelector);
            }
        }
    }

    @Test
    public void translationsSupportGuidancePaginationAndLanguageFallback()
            throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);
        var entityTypeName = "TestEntityType" + UUID.randomUUID().toString().substring(0, 8);
        var selector = """
                componentVendorName: "ECHO_THREE", entityTypeName: "%s"
                """.formatted(entityTypeName).strip();
        var editSelector = """
                componentVendorName: "ECHO_THREE", originalEntityTypeName: "%s"
                """.formatted(entityTypeName).strip();
        var frenchSelector = selector + ", languageIsoName: \"fr\"";
        assertMutationSucceeds("setUserVisitPreferredLanguage", "languageIsoName: \"en\"");
        assertMutationSucceeds("createEntityType", selector + """
                , keepAllHistory: "false", isExtensible: "true", sortOrder: "20", description: "English description",
                guidanceMimeTypeName: "text/plain", guidance: "Original guidance"
                """);
        try {
            assertThat(getString(getEntityTypeTranslations(selector), "data.entityType.entityTypeTranslation.guidance"))
                    .isEqualTo("Original guidance");
            assertMutationSucceeds("editEntityType", editSelector + ", guidance: \"Updated guidance\"");
            assertMutationSucceeds("editEntityType", editSelector + ", sortOrder: \"21\"");
            assertMutationSucceeds("setUserVisitPreferredLanguage", "languageIsoName: \"fr\"");
            var fallback = getEntityTypeTranslations(selector);
            assertThat(getString(fallback, "data.entityType.description")).isEqualTo("English description");
            assertThat(getString(fallback, "data.entityType.entityTypeTranslation.guidance")).isEqualTo("Updated guidance");
            assertThat(getString(fallback, "data.entityType.entityTypeTranslation.guidanceMimeType.mimeTypeName")).isEqualTo("text/plain");
            assertThat(getString(fallback, "data.entityType.entityTypeTranslation.language.languageIsoName")).isEqualTo("en");

            var invalid = executeUsingPost("""
                    mutation {
                        createEntityTypeTranslation(input: { %s, description: "Français", guidance: "Conseils" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(frenchSelector));
            assertThat(getBoolean(invalid, "data.createEntityTypeTranslation.commandResult.hasErrors")).isTrue();

            assertMutationSucceeds("createEntityTypeTranslation", frenchSelector + """
                    , description: "Français", guidance: "Conseils", guidanceMimeTypeName: "text/plain"
                    """);
            var localized = getEntityTypeTranslations(selector);
            assertThat(getString(localized, "data.entityType.description")).isEqualTo("Français");
            assertThat(getString(localized, "data.entityType.entityTypeTranslation.language.languageIsoName")).isEqualTo("fr");
            assertThat(getLong(localized, "data.entityType.entityTypeTranslations.totalCount")).isEqualTo(2L);
            assertThat(getList(localized, "data.entityType.entityTypeTranslations.edges")).hasSize(1);
            assertThat(getLong(localized, "data.entityTypeTranslations.totalCount")).isEqualTo(2L);
            assertThat(getList(localized, "data.entityTypeTranslations.edges")).hasSize(1);

            assertMutationSucceeds("editEntityTypeTranslation", frenchSelector + ", description: \"Description française\"");
            var exact = executeUsingPost("""
                    query {
                        entityTypeTranslation(%s) {
                            entityType { entityTypeName }
                            language { languageIsoName }
                            description
                            guidance
                            guidanceMimeType { mimeTypeName }
                        }
                    }
                    """.formatted(frenchSelector));
            assertThat(getString(exact, "data.entityTypeTranslation.entityType.entityTypeName")).isEqualTo(entityTypeName);
            assertThat(getString(exact, "data.entityTypeTranslation.language.languageIsoName")).isEqualTo("fr");
            assertThat(getString(exact, "data.entityTypeTranslation.description")).isEqualTo("Description française");
            assertThat(getString(exact, "data.entityTypeTranslation.guidance")).isEqualTo("Conseils");
            assertThat(getString(exact, "data.entityTypeTranslation.guidanceMimeType.mimeTypeName")).isEqualTo("text/plain");

            assertMutationSucceeds("deleteEntityTypeTranslation", frenchSelector);
            var deleted = getEntityTypeTranslations(selector);
            assertThat(getString(deleted, "data.entityType.description")).isEqualTo("English description");
            assertThat(getString(deleted, "data.entityType.entityTypeTranslation.language.languageIsoName")).isEqualTo("en");
            assertThat(getLong(deleted, "data.entityTypeTranslations.totalCount")).isEqualTo(1L);

            assertMutationSucceeds("deleteEntityTypeTranslation", selector + ", languageIsoName: \"en\"");
            var noTranslation = getEntityTypeTranslations(selector);
            assertThat(getString(noTranslation, "data.entityType.description")).isEqualTo(entityTypeName);
            assertThat(getObject(noTranslation, "data.entityType.entityTypeTranslation")).isNull();
        } finally {
            deleteEntityType(selector);
        }
    }

    private Map<String, Object> getEntityTypeTranslations(String selector)
            throws Exception {
        return executeUsingPost("""
                query {
                    entityType(%s) {
                        description
                        entityTypeTranslation {
                            language { languageIsoName }
                            guidance
                            guidanceMimeType { mimeTypeName }
                        }
                        entityTypeTranslations(first: 1) { totalCount edges { node { description } } }
                    }
                    entityTypeTranslations(%s, first: 1) { totalCount edges { node { description } } }
                }
                """.formatted(selector, selector));
    }

    private void assertMutationSucceeds(String name, String input)
            throws Exception {
        var result = executeUsingPost("""
                mutation {
                    %s(input: { %s }) { commandResult { hasErrors } }
                }
                """.formatted(name, input));
        assertThat(getBoolean(result, "data." + name + ".commandResult.hasErrors")).isFalse();
    }

    private void deleteEntityType(String selector)
            throws Exception {
        var deleted = executeUsingPost("""
                mutation {
                    deleteEntityType(input: { %s }) { commandResult { hasErrors } }
                }
                """.formatted(selector));
        assertThat(getBoolean(deleted, "data.deleteEntityType.commandResult.hasErrors")).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"EntityRef", "Uuid"})
    public void entityTypeCommandsCreateEditAndDeleteByUniversalIdentifier(String identifier)
            throws Exception {
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var componentVendorName = ComponentVendors.ECHO_THREE.name();
        var entityTypeName = "TestEntityType" + UUID.randomUUID().toString().substring(0, 8);
        var created = false;

        try {
            var getVendorForm = coreService.getGetComponentVendorForm();
            getVendorForm.setComponentVendorName(componentVendorName);
            var vendorLookup = coreService.getComponentVendor(userVisitPK, getVendorForm);
            assertThat(vendorLookup.hasErrors()).isFalse();
            var componentVendor = vendorLookup.getExecutionResult().getResult().getComponentVendor();
            var componentVendorRef = componentVendor.getEntityInstance().getEntityRef();
            var selectByUuid = identifier.equals("Uuid");
            var componentVendorIdentifier = selectByUuid ? generateUuid(coreService, userVisitPK, componentVendorRef) : componentVendorRef;
            assertThat(componentVendorIdentifier).isNotBlank();

            var createForm = coreService.getCreateEntityTypeForm();
            createForm.set(identifier, componentVendorIdentifier);
            createForm.setEntityTypeName(entityTypeName);
            createForm.setKeepAllHistory("false");
            createForm.setIsExtensible("true");
            createForm.setSortOrder("20");
            var creation = coreService.createEntityType(userVisitPK, createForm);
            assertThat(creation.hasErrors()).isFalse();
            created = true;

            var creationResult = creation.getExecutionResult().getResult();
            assertThat(creationResult.getComponentVendorName()).isEqualTo(componentVendorName);
            assertThat(creationResult.getEntityTypeName()).isEqualTo(entityTypeName);
            var duplicate = coreService.createEntityType(userVisitPK, createForm);
            assertThat(duplicate.containsExecutionError(ExecutionErrors.DuplicateEntityTypeName.name())).isTrue();
            createForm.setComponentVendorName(componentVendorName);
            var mixedIdentifiers = coreService.createEntityType(userVisitPK, createForm);
            assertThat(mixedIdentifiers.containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            var entityRef = creationResult.getEntityRef();
            var identifierValue = selectByUuid ? generateUuid(coreService, userVisitPK, entityRef) : entityRef;
            assertThat(identifierValue).isNotBlank();

            var getForm = coreService.getGetEntityTypeForm();
            getForm.setComponentVendorName(componentVendorName);
            getForm.setEntityTypeName(entityTypeName);

            var spec = coreService.getEntityTypeUniversalSpec();
            spec.set(identifier, identifierValue);
            var editForm = coreService.getEditEntityTypeForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            var locked = coreService.editEntityType(userVisitPK, editForm);
            assertThat(locked.hasErrors()).isFalse();
            var result = locked.getExecutionResult().getResult();
            assertThat(result.getEntityType().getEntityTypeName()).isEqualTo(entityTypeName);

            var edit = result.getEdit();
            edit.setSortOrder("25");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(coreService.editEntityType(userVisitPK, editForm).hasErrors()).isFalse();

            var updated = coreService.getEntityType(userVisitPK, getForm);
            assertThat(updated.hasErrors()).isFalse();
            assertThat(updated.getExecutionResult().getResult().getEntityType().getSortOrder()).isEqualTo(25);

            var deleteForm = coreService.getDeleteEntityTypeForm();
            deleteForm.set(identifier, identifierValue);
            assertThat(coreService.deleteEntityType(userVisitPK, deleteForm).hasErrors()).isFalse();
            created = false;
            assertThat(coreService.getEntityType(userVisitPK, getForm).containsExecutionError(ExecutionErrors.UnknownEntityTypeName.name())).isTrue();
        } finally {
            try {
                if(created) {
                    var cleanupForm = coreService.getDeleteEntityTypeForm();
                    cleanupForm.setComponentVendorName(componentVendorName);
                    cleanupForm.setEntityTypeName(entityTypeName);
                    coreService.deleteEntityType(userVisitPK, cleanupForm);
                }
            } finally {
                authenticationService.invalidateUserVisit(userVisitPK);
            }
        }
    }

    private String generateUuid(CoreService coreService, UserVisitPK userVisitPK, String entityRef) {
        var uuidForm = coreService.getGenerateUuidForm();
        uuidForm.setEntityRef(entityRef);
        var generated = coreService.generateUuid(userVisitPK, uuidForm);
        assertThat(generated.hasErrors()).isFalse();
        return generated.getExecutionResult().getResult().getUuid();
    }

    @Test
    public void entityTypesQueryNoAuth()
            throws Exception {
        var entityTypesBody = executeUsingPost("""
                query {
                    entityTypes(componentVendorName: "%s") {
                        edges {
                            node {
                                entityTypeName
                            }
                        }
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE));

        assertThat(getList(entityTypesBody, "data.entityTypes.edges")).size().isEqualTo(0);
    }

    @Test
    public void entityTypeQueryNoAuth()
            throws Exception {
        var entityTypeBody = executeUsingPost("""
                query {
                    entityType(componentVendorName: "%s", entityTypeName: "%s") {
                        entityTypeName
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE, EntityTypes.GlAccount));

        assertThat(getMap(entityTypeBody, "data.entityType")).isNull();
    }

    @Test
    public void entityTypesQuery()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entityTypesBody = executeUsingPost("""
                query {
                    entityTypes(componentVendorName: "%s") {
                        edges {
                            node {
                                entityTypeName
                            }
                        }
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE));

        assertThat(getList(entityTypesBody, "data.entityTypes.edges")).size().isGreaterThan(0);
    }

    @Test
    public void entityTypeQueryUsingNames()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entityTypeBody = executeUsingPost("""
                query {
                    entityType(componentVendorName: "%s", entityTypeName: "%s") {
                        entityTypeName
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE, EntityTypes.GlAccount));

        assertThat(getString(entityTypeBody, "data.entityType.entityTypeName")).isEqualTo(EntityTypes.GlAccount.toString());
    }

    @Test
    public void entityTypeQueryUsingOnlyComponentVendorName()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entityTypeBody = executeUsingPost("""
                query {
                    entityType(componentVendorName: "%s") {
                        entityTypeName
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE));

        assertThat(getMap(entityTypeBody, "data.entityType")).isNull();
    }

    @Test
    public void entityTypeQueryUsingOnlyEntityTypeName()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entityTypeBody = executeUsingPost("""
                query {
                    entityType(entityTypeName: "%s") {
                        entityTypeName
                    }
                }
                """.formatted(EntityTypes.GlAccount));

        assertThat(getMap(entityTypeBody, "data.entityType")).isNull();
    }

    @Test
    public void entityTypeQueryUsingId()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entityTypeBodyUsingNames = executeUsingPost("""
                query {
                    entityType(componentVendorName: "%s", entityTypeName: "%s") {
                        id
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE, EntityTypes.GlAccount));

        var id = getString(entityTypeBodyUsingNames, "data.entityType.id");

        assertThat(id).isNotNull();

        var entityTypeBodyUsingId = executeUsingPost("""
                query { entityType(id: "%s") {
                    componentVendor {
                        componentVendorName
                    }
                    entityTypeName
                    }
                }
                """.formatted(id));

        assertThat(getString(entityTypeBodyUsingId, "data.entityType.componentVendor.componentVendorName")).isEqualTo(ComponentVendors.ECHO_THREE.toString());
        assertThat(getString(entityTypeBodyUsingId, "data.entityType.entityTypeName")).isEqualTo(EntityTypes.GlAccount.toString());
    }

    @Test
    public void entityTypeQueryUsingNonexistentId()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entityTypeBody = executeUsingPost("""
                query {
                    entityType(id: "non-existent") {
                        componentVendor {
                            componentVendorName
                        }
                        entityTypeName
                    }
                }
                """);

        var entityType = getMap(entityTypeBody, "data.entityType");

        assertThat(entityType).isNull();
    }

}
