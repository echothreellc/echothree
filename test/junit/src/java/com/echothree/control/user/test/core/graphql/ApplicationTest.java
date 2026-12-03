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
import com.echothree.control.user.authentication.common.form.AuthenticationFormFactory;
import com.echothree.control.user.authentication.common.result.GetUserVisitResult;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.party.common.PartyUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.common.CoreOptions;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationTest
        extends GraphQlTestCase {

    private void login()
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
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "id"})
    public void applicationMutationsPreserveOmittedFieldsAndAllowClearingDescription(String identifier)
            throws Exception {
        login();

        var applicationName = "TEST_APP_" + UUID.randomUUID().toString().substring(0, 8);
        var editedApplicationName = applicationName + "_EDITED";
        var createMutation = """
                mutation {
                    createApplication(input: { applicationName: "%s", isDefault: "false", sortOrder: "20", description: "Initial description" }) {
                        id
                        commandResult { hasErrors hasExecutionErrors }
                    }
                }
                """.formatted(applicationName);
        var created = executeUsingPost(createMutation);
        assertThat(getBoolean(created, "data.createApplication.commandResult.hasErrors")).isFalse();

        var currentApplicationName = applicationName;
        var applicationId = getString(created, "data.createApplication.id");
        var identifyById = identifier.equals("id");
        var applicationSelector = identifyById ? "id: \"%s\"".formatted(applicationId) : "originalApplicationName: \"%s\"".formatted(applicationName);

        try {
            var duplicate = executeUsingPost(createMutation);
            assertThat(getBoolean(duplicate, "data.createApplication.commandResult.hasExecutionErrors")).isTrue();

            var rejected = executeUsingPost("""
                    mutation {
                        editApplication(input: { %s, sortOrder: null }) {
                            commandResult { hasValidationErrors }
                        }
                    }
                    """.formatted(applicationSelector));
            assertThat(getBoolean(rejected, "data.editApplication.commandResult.hasValidationErrors")).isTrue();

            var edited = executeUsingPost("""
                    mutation {
                        editApplication(input: { %s, applicationName: "%s" }) {
                            id
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationSelector, editedApplicationName));
            assertThat(getBoolean(edited, "data.editApplication.commandResult.hasErrors")).isFalse();
            currentApplicationName = editedApplicationName;
            assertThat(applicationId).isNotBlank();
            assertThat(getString(edited, "data.editApplication.id")).isEqualTo(applicationId);

            var read = executeUsingPost("""
                    query {
                        application(id: "%s") { applicationName isDefault sortOrder description }
                    }
                    """.formatted(applicationId));
            assertThat(getString(read, "data.application.applicationName")).isEqualTo(editedApplicationName);
            assertThat(getBoolean(read, "data.application.isDefault")).isFalse();
            assertThat(getInteger(read, "data.application.sortOrder")).isEqualTo(20);
            assertThat(getString(read, "data.application.description")).isEqualTo("Initial description");

            var cleared = executeUsingPost("""
                    mutation {
                        editApplication(input: { originalApplicationName: "%s", description: null }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(editedApplicationName));
            assertThat(getBoolean(cleared, "data.editApplication.commandResult.hasErrors")).isFalse();

            var description = executeUsingPost("""
                    query {
                        applicationDescription(applicationName: "%s", languageIsoName: "en") { description }
                    }
                    """.formatted(editedApplicationName));
            assertThat(description).doesNotContainKey("errors");
            assertThat(getMap(description, "data.applicationDescription")).isNull();
        } finally {
            var deleteSelector = identifyById ? applicationSelector : "applicationName: \"%s\"".formatted(currentApplicationName);
            var deleted = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { %s }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(deleteSelector));
            assertThat(getBoolean(deleted, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }

        var deletedApplication = executeUsingPost("""
                query {
                    application(applicationName: "%s") { applicationName }
                }
                """.formatted(editedApplicationName));
        assertThat(deletedApplication).doesNotContainKey("errors");
        assertThat(getMap(deletedApplication, "data.application")).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"EntityRef", "Uuid"})
    public void applicationCommandsEditAndDeleteByUniversalIdentifier(String identifier)
            throws Exception {
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var applicationName = "TEST_APP_SPEC_" + UUID.randomUUID().toString().substring(0, 8);

        try {
            var createForm = coreService.getCreateApplicationForm();
            createForm.setApplicationName(applicationName);
            createForm.setIsDefault("false");
            createForm.setSortOrder("20");
            var created = coreService.createApplication(userVisitPK, createForm);
            assertThat(created.hasErrors()).isFalse();

            var getForm = coreService.getGetApplicationForm();
            getForm.setApplicationName(applicationName);
            getForm.setOptions(Set.of(CoreOptions.ApplicationIncludeUuid));
            var deleteForm = coreService.getDeleteApplicationForm();
            try {
                var found = coreService.getApplication(userVisitPK, getForm);
                assertThat(found.hasErrors()).isFalse();
                var entityInstance = found.getExecutionResult().getResult().getApplication().getEntityInstance();
                var identifierValue = identifier.equals("EntityRef") ? entityInstance.getEntityRef() : entityInstance.getUuid();
                assertThat(identifierValue).isNotBlank();

                var spec = coreService.getApplicationUniversalSpec();
                spec.set(identifier, identifierValue);
                var editForm = coreService.getEditApplicationForm();
                editForm.setSpec(spec);
                editForm.setEditMode(EditMode.LOCK);
                var locked = coreService.editApplication(userVisitPK, editForm);
                assertThat(locked.hasErrors()).isFalse();
                var result = locked.getExecutionResult().getResult();
                assertThat(result.getApplication().getApplicationName()).isEqualTo(applicationName);

                var edit = result.getEdit();
                edit.setSortOrder("25");
                editForm.setEdit(edit);
                editForm.setEditMode(EditMode.UPDATE);
                assertThat(coreService.editApplication(userVisitPK, editForm).hasErrors()).isFalse();

                var updated = coreService.getApplication(userVisitPK, getForm);
                assertThat(updated.hasErrors()).isFalse();
                assertThat(updated.getExecutionResult().getResult().getApplication().getSortOrder()).isEqualTo(25);

                deleteForm.set(identifier, identifierValue);
                assertThat(coreService.deleteApplication(userVisitPK, deleteForm).hasErrors()).isFalse();
                assertThat(coreService.getApplication(userVisitPK, getForm)
                        .containsExecutionError(ExecutionErrors.UnknownApplicationName.name())).isTrue();
            } finally {
                deleteForm.set(identifier, null);
                deleteForm.setApplicationName(applicationName);
                coreService.deleteApplication(userVisitPK, deleteForm);
            }
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @Test
    public void applicationEditorMutationsPreserveFieldsAndMaintainTheDefaultEditor()
            throws Exception {
        login();

        var applicationName = "TEST_APP_EDITOR_" + UUID.randomUUID().toString().substring(0, 8);
        var createdApplication = executeUsingPost("""
                mutation {
                    createApplication(input: { applicationName: "%s", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(createdApplication, "data.createApplication.commandResult.hasErrors")).isFalse();

        try {
            var created = executeUsingPost("""
                    mutation {
                        first: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TINYMCE", isDefault: "false", sortOrder: "10" }) {
                            commandResult { hasErrors }
                        }
                        second: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TEXT_AREA", isDefault: "false", sortOrder: "20" }) {
                            id commandResult { hasErrors }
                        }
                        duplicate: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TEXT_AREA", isDefault: "false", sortOrder: "30" }) {
                            commandResult { executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(created, "data.first.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.second.commandResult.hasErrors")).isFalse();
            var applicationEditorId = getString(created, "data.second.id");
            assertThat(applicationEditorId).isNotBlank();
            var duplicateErrors = getList(created, "data.duplicate.commandResult.executionErrors");
            assertThat(duplicateErrors).hasSize(1);
            assertThat(getString(duplicateErrors.getFirst(), "key")).isEqualTo("DuplicateApplicationEditor");

            var readEditors = """
                    query {
                        first: applicationEditor(applicationName: "%1$s", editorName: "TINYMCE") { isDefault sortOrder }
                        second: applicationEditor(applicationName: "%1$s", editorName: "TEXT_AREA") { isDefault sortOrder }
                        main: applicationEditor(applicationName: "main", editorName: "TINYMCE") { isDefault }
                    }
                    """.formatted(applicationName);
            var initialEditors = executeUsingPost(readEditors);
            assertThat(getBoolean(initialEditors, "data.first.isDefault")).isTrue();
            assertThat(getBoolean(initialEditors, "data.second.isDefault")).isFalse();

            var edited = executeUsingPost("""
                    mutation {
                        rejected: editApplicationEditor(input: { applicationName: "%1$s", editorName: "TEXT_AREA", sortOrder: null }) {
                            commandResult { hasValidationErrors }
                        }
                        mixed: editApplicationEditor(input: { applicationName: "%1$s", editorName: "TEXT_AREA", id: "%2$s", sortOrder: "50" }) {
                            commandResult { executionErrors { key } }
                        }
                        reordered: editApplicationEditor(input: { id: "%2$s", sortOrder: "40" }) {
                            id commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName, applicationEditorId));
            assertThat(getBoolean(edited, "data.rejected.commandResult.hasValidationErrors")).isTrue();
            var mixedErrors = getList(edited, "data.mixed.commandResult.executionErrors");
            assertThat(mixedErrors).hasSize(1);
            assertThat(getString(mixedErrors.getFirst(), "key")).isEqualTo("InvalidParameterCount");
            assertThat(getBoolean(edited, "data.reordered.commandResult.hasErrors")).isFalse();
            assertThat(getString(edited, "data.reordered.id")).isEqualTo(applicationEditorId);

            var reorderedEditors = executeUsingPost(readEditors);
            assertThat(getBoolean(reorderedEditors, "data.first.isDefault")).isTrue();
            assertThat(getBoolean(reorderedEditors, "data.second.isDefault")).isFalse();
            assertThat(getInteger(reorderedEditors, "data.second.sortOrder")).isEqualTo(40);

            var switched = executeUsingPost("""
                    mutation {
                        editApplicationEditor(input: { applicationName: "%s", editorName: "TEXT_AREA", isDefault: "true" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(switched, "data.editApplicationEditor.commandResult.hasErrors")).isFalse();

            var switchedEditors = executeUsingPost(readEditors);
            assertThat(getBoolean(switchedEditors, "data.first.isDefault")).isFalse();
            assertThat(getBoolean(switchedEditors, "data.second.isDefault")).isTrue();
            assertThat(getBoolean(switchedEditors, "data.main.isDefault")).isTrue();
            assertThat(getInteger(switchedEditors, "data.second.sortOrder")).isEqualTo(40);

            var createdUses = executeUsingPost("""
                    mutation {
                        linked: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "LINKED_USE",
                                defaultEditorName: "TEXT_AREA", isDefault: "true", sortOrder: "10" }) { commandResult { hasErrors } }
                        linkedOther: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "LINKED_OTHER",
                                defaultEditorName: "TEXT_AREA", isDefault: "false", sortOrder: "20" }) { commandResult { hasErrors } }
                        other: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "OTHER_USE",
                                isDefault: "false", sortOrder: "30" }) { commandResult { hasErrors } }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(createdUses, "data.linked.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(createdUses, "data.linkedOther.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(createdUses, "data.other.commandResult.hasErrors")).isFalse();

            var deleteMutation = """
                    mutation {
                        deleteApplicationEditor(input: { applicationName: "%s", editorName: "TEXT_AREA" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName);
            var deleted = executeUsingPost("""
                    mutation {
                        incomplete: deleteApplicationEditor(input: { editorName: "TEXT_AREA" }) {
                            commandResult { executionErrors { key } }
                        }
                        byId: deleteApplicationEditor(input: { id: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationEditorId));
            var incompleteErrors = getList(deleted, "data.incomplete.commandResult.executionErrors");
            assertThat(incompleteErrors).hasSize(1);
            assertThat(getString(incompleteErrors.getFirst(), "key")).isEqualTo("InvalidParameterCount");
            assertThat(getBoolean(deleted, "data.byId.commandResult.hasErrors")).isFalse();

            var remainingEditors = executeUsingPost(readEditors);
            assertThat(getBoolean(remainingEditors, "data.first.isDefault")).isTrue();
            assertThat(getMap(remainingEditors, "data.second")).isNull();

            var remainingUses = executeUsingPost("""
                    query {
                        linked: applicationEditorUse(applicationName: "%1$s", applicationEditorUseName: "LINKED_USE") { id }
                        linkedOther: applicationEditorUse(applicationName: "%1$s", applicationEditorUseName: "LINKED_OTHER") { id }
                        other: applicationEditorUse(applicationName: "%1$s", applicationEditorUseName: "OTHER_USE") { isDefault }
                    }
                    """.formatted(applicationName));
            assertThat(getMap(remainingUses, "data.linked")).isNull();
            assertThat(getMap(remainingUses, "data.linkedOther")).isNull();
            assertThat(getBoolean(remainingUses, "data.other.isDefault")).isTrue();

            var missing = executeUsingPost(deleteMutation);
            var missingErrors = getList(missing, "data.deleteApplicationEditor.commandResult.executionErrors");
            assertThat(missingErrors).hasSize(1);
            assertThat(getString(missingErrors.getFirst(), "key")).isEqualTo("UnknownApplicationEditor");
        } finally {
            var deletedApplication = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deletedApplication, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void deletingApplicationCascadesToLinkedAndUnlinkedEditorUses()
            throws Exception {
        login();

        var applicationName = "TEST_APP_" + UUID.randomUUID().toString().substring(0, 8);
        var deleteApplication = """
                mutation {
                    deleteApplication(input: { applicationName: "%s" }) { commandResult { hasErrors } }
                }
                """.formatted(applicationName);
        var created = executeUsingPost("""
                mutation {
                    application: createApplication(input: { applicationName: "%1$s", isDefault: "false", sortOrder: "20" }) {
                        id commandResult { hasErrors }
                    }
                    editor: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TINYMCE", isDefault: "true", sortOrder: "10" }) {
                        id commandResult { hasErrors }
                    }
                    linked: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "LINKED_USE",
                            defaultEditorName: "TINYMCE", isDefault: "true", sortOrder: "10" }) { id commandResult { hasErrors } }
                    other: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "OTHER_USE",
                            isDefault: "false", sortOrder: "20" }) { id commandResult { hasErrors } }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(created, "data.application.commandResult.hasErrors")).isFalse();

        var applicationDeleted = false;
        try {
            assertThat(getBoolean(created, "data.editor.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.linked.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.other.commandResult.hasErrors")).isFalse();

            var deleted = executeUsingPost(deleteApplication);
            assertThat(getBoolean(deleted, "data.deleteApplication.commandResult.hasErrors")).isFalse();
            applicationDeleted = true;

            var remaining = executeUsingPost("""
                    query {
                        application(id: "%s") { id }
                        editor: applicationEditor(id: "%s") { id }
                        linked: applicationEditorUse(id: "%s") { id }
                        other: applicationEditorUse(id: "%s") { id }
                    }
                    """.formatted(getString(created, "data.application.id"), getString(created, "data.editor.id"),
                    getString(created, "data.linked.id"), getString(created, "data.other.id")));
            assertThat(remaining).doesNotContainKey("errors");
            assertThat(getMap(remaining, "data")).containsEntry("application", null).containsEntry("editor", null)
                    .containsEntry("linked", null).containsEntry("other", null);
        } finally {
            if(!applicationDeleted) {
                executeUsingPost("""
                        mutation {
                            deleteApplicationEditorUse(input: { applicationName: "%s", applicationEditorUseName: "OTHER_USE" }) {
                                commandResult { hasErrors }
                            }
                        }
                        """.formatted(applicationName));
                var deleted = executeUsingPost(deleteApplication);
                assertThat(getBoolean(deleted, "data.deleteApplication.commandResult.hasErrors")).isFalse();
            }
        }
    }

    @Test
    public void applicationQueriesWithoutAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                query {
                    application(applicationName: "main") { applicationName }
                    applications { totalCount edges { node { applicationName } } }
                    applicationEditor(applicationName: "main", editorName: "TINYMCE") { isDefault }
                    applicationEditors(applicationName: "main") { totalCount edges { node { isDefault } } }
                    applicationEditorUse(applicationName: "main", applicationEditorUseName: "CompanyContactMechanismComment") { isDefault }
                    applicationEditorUses(applicationName: "main") { totalCount }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.application")).isNull();
        assertThat(getLong(body, "data.applications.totalCount")).isZero();
        assertThat(getList(body, "data.applications.edges")).isEmpty();
        assertThat(getMap(body, "data.applicationEditor")).isNull();
        assertThat(getLong(body, "data.applicationEditors.totalCount")).isZero();
        assertThat(getList(body, "data.applicationEditors.edges")).isEmpty();
        assertThat(getMap(body, "data.applicationEditorUse")).isNull();
        assertThat(getLong(body, "data.applicationEditorUses.totalCount")).isZero();
    }

    @Test
    public void applicationEditorUseMutationsSupportUniversalIdentifiersAndDefaults()
            throws Exception {
        login();

        var applicationName = "TEST_APP_USE_" + UUID.randomUUID().toString().substring(0, 8);
        var createdApplication = executeUsingPost("""
                mutation {
                    createApplication(input: { applicationName: "%s", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(createdApplication, "data.createApplication.commandResult.hasErrors")).isFalse();

        try {
            var createdUses = executeUsingPost("""
                    mutation {
                        editor: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TINYMCE", isDefault: "false", sortOrder: "20" }) {
                            commandResult { hasErrors }
                        }
                        first: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE",
                                defaultEditorName: "TINYMCE", defaultHeight: "20", defaultWidth: "60",
                                isDefault: "false", sortOrder: "20", description: "Test use" }) {
                            id commandResult { hasErrors }
                        }
                        second: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "OTHER_USE",
                                isDefault: "false", sortOrder: "30" }) {
                            id commandResult { hasErrors }
                        }
                        duplicate: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE",
                                isDefault: "false", sortOrder: "40" }) {
                            commandResult { executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(createdUses, "data.editor.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(createdUses, "data.first.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(createdUses, "data.second.commandResult.hasErrors")).isFalse();
            assertThat(getString(getList(createdUses, "data.duplicate.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo("DuplicateApplicationEditorUseName");
            var id = getString(createdUses, "data.first.id");
            var secondId = getString(createdUses, "data.second.id");
            assertThat(id).isNotBlank();
            assertThat(secondId).isNotBlank();

            var named = executeUsingPost("""
                    query {
                        applicationEditorUse(applicationName: "%s", applicationEditorUseName: "TEST_USE") {
                            id defaultHeight defaultWidth isDefault description
                            defaultApplicationEditor { editor { editorName } }
                            entityInstance { entityRef }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getString(named, "data.applicationEditorUse.id")).isEqualTo(id);
            assertThat(getString(named, "data.applicationEditorUse.defaultApplicationEditor.editor.editorName")).isEqualTo("TINYMCE");
            assertThat(getInteger(named, "data.applicationEditorUse.defaultHeight")).isEqualTo(20);
            assertThat(getInteger(named, "data.applicationEditorUse.defaultWidth")).isEqualTo(60);
            assertThat(getBoolean(named, "data.applicationEditorUse.isDefault")).isTrue();
            assertThat(getString(named, "data.applicationEditorUse.description")).isEqualTo("Test use");

            var coreService = CoreUtil.getHome();
            var authenticationService = AuthenticationUtil.getHome();
            var userVisitPK = authenticationService.getDataLoaderUserVisit();

            try {
                var getForm = coreService.getGetApplicationEditorUseForm();
                getForm.setEntityRef(getString(named, "data.applicationEditorUse.entityInstance.entityRef"));
                var found = coreService.getApplicationEditorUse(userVisitPK, getForm);
                assertThat(found.hasErrors()).isFalse();
                assertThat(found.getExecutionResult().getResult().getApplicationEditorUse().getApplicationEditorUseName()).isEqualTo("TEST_USE");
            } finally {
                authenticationService.invalidateUserVisit(userVisitPK);
            }

            var edited = executeUsingPost("""
                    mutation {
                        mixed: editApplicationEditorUse(input: { applicationName: "%1$s", originalApplicationEditorUseName: "TEST_USE", id: "%2$s" }) {
                            commandResult { executionErrors { key } }
                        }
                        unknownEditor: editApplicationEditorUse(input: { id: "%2$s", defaultEditorName: "TEST_UNREGISTERED_EDITOR" }) {
                            commandResult { executionErrors { key } }
                        }
                        renamed: editApplicationEditorUse(input: { id: "%2$s", applicationEditorUseName: "RENAMED_USE" }) {
                            id commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName, id));
            assertThat(getString(getList(edited, "data.mixed.commandResult.executionErrors").getFirst(), "key")).isEqualTo("InvalidParameterCount");
            assertThat(getString(getList(edited, "data.unknownEditor.commandResult.executionErrors").getFirst(), "key")).isEqualTo("UnknownDefaultEditorName");
            assertThat(getBoolean(edited, "data.renamed.commandResult.hasErrors")).isFalse();
            assertThat(getString(edited, "data.renamed.id")).isEqualTo(id);

            var read = executeUsingPost("""
                    query {
                        byId: applicationEditorUse(id: "%1$s") { applicationEditorUseName defaultWidth application { applicationName } }
                        partial: applicationEditorUse(applicationName: "%2$s") { id }
                        mixed: applicationEditorUse(applicationEditorUseName: "RENAMED_USE", id: "%1$s") { id }
                    }
                    """.formatted(id, applicationName));
            assertThat(read).doesNotContainKey("errors");
            assertThat(getString(read, "data.byId.applicationEditorUseName")).isEqualTo("RENAMED_USE");
            assertThat(getString(read, "data.byId.application.applicationName")).isEqualTo(applicationName);
            assertThat(getInteger(read, "data.byId.defaultWidth")).isEqualTo(60);
            assertThat(getMap(read, "data.partial")).isNull();
            assertThat(getMap(read, "data.mixed")).isNull();

            var setDefault = executeUsingPost("""
                    mutation {
                        editApplicationEditorUse(input: { applicationName: "%s", originalApplicationEditorUseName: "OTHER_USE", isDefault: "true" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(setDefault, "data.editApplicationEditorUse.commandResult.hasErrors")).isFalse();

            var defaults = executeUsingPost("""
                    query {
                        first: applicationEditorUse(id: "%s") { isDefault }
                        second: applicationEditorUse(id: "%s") { isDefault }
                    }
                    """.formatted(id, secondId));
            assertThat(getBoolean(defaults, "data.first.isDefault")).isFalse();
            assertThat(getBoolean(defaults, "data.second.isDefault")).isTrue();

            var deleted = executeUsingPost("""
                    mutation {
                        incomplete: deleteApplicationEditorUse(input: { applicationEditorUseName: "RENAMED_USE" }) {
                            commandResult { executionErrors { key } }
                        }
                        byId: deleteApplicationEditorUse(input: { id: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(secondId));
            assertThat(getString(getList(deleted, "data.incomplete.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo("InvalidParameterCount");
            assertThat(getBoolean(deleted, "data.byId.commandResult.hasErrors")).isFalse();

            var remaining = executeUsingPost("""
                    query {
                        first: applicationEditorUse(id: "%s") { isDefault }
                        second: applicationEditorUse(id: "%s") { id }
                    }
                    """.formatted(id, secondId));
            assertThat(getBoolean(remaining, "data.first.isDefault")).isTrue();
            assertThat(getMap(remaining, "data.second")).isNull();
        } finally {
            var deletedApplication = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deletedApplication, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void applicationEditorUsesCanBeReadByApplicationOrDefaultEditor()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    exact: applicationEditorUse(applicationName: "main", applicationEditorUseName: "CompanyContactMechanismComment") {
                        application { applicationName }
                        defaultApplicationEditor { editor { editorName } }
                        applicationEditorUseName defaultHeight defaultWidth isDefault sortOrder description
                    }
                    byApplication: applicationEditorUses(applicationName: "main", first: 1) {
                        totalCount edges { cursor node { applicationEditorUseName } }
                    }
                    byDefaultEditor: applicationEditorUses(applicationName: "main", defaultEditorName: "TINYMCE", first: 1) {
                        totalCount edges { cursor node { applicationEditorUseName } }
                    }
                    byTextArea: applicationEditorUses(applicationName: "main", defaultEditorName: "TEXT_AREA") { totalCount }
                    application(applicationName: "main") {
                        applicationEditorUses(first: 1) { totalCount edges { cursor node { applicationEditorUseName } } }
                    }
                    applicationEditor(applicationName: "main", editorName: "TINYMCE") {
                        applicationEditorUses(first: 1) { totalCount edges { cursor node { applicationEditorUseName } } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.exact.application.applicationName")).isEqualTo("main");
        assertThat(getString(body, "data.exact.defaultApplicationEditor.editor.editorName")).isEqualTo("TINYMCE");
        assertThat(getString(body, "data.exact.applicationEditorUseName")).isEqualTo("CompanyContactMechanismComment");
        assertThat(getInteger(body, "data.exact.defaultHeight")).isEqualTo(20);
        assertThat(getInteger(body, "data.exact.defaultWidth")).isEqualTo(60);
        assertThat(getBoolean(body, "data.exact.isDefault")).isTrue();
        assertThat(getInteger(body, "data.exact.sortOrder")).isEqualTo(1);
        assertThat(getString(body, "data.exact.description")).isEqualTo("Company Contact Mechanism Comment");

        var applicationTotal = getLong(body, "data.byApplication.totalCount");
        var editorTotal = getLong(body, "data.byDefaultEditor.totalCount");
        var applicationEdges = getList(body, "data.byApplication.edges");
        var editorEdges = getList(body, "data.byDefaultEditor.edges");
        assertThat(applicationTotal).isGreaterThan(1);
        assertThat(editorTotal).isPositive().isLessThanOrEqualTo(applicationTotal);
        assertThat(getLong(body, "data.byTextArea.totalCount")).isZero();
        assertThat(applicationEdges).hasSize(1);
        assertThat(editorEdges).hasSize(1);
        assertThat(getLong(body, "data.application.applicationEditorUses.totalCount")).isEqualTo(applicationTotal);
        assertThat(getList(body, "data.application.applicationEditorUses.edges")).isEqualTo(applicationEdges);
        assertThat(getLong(body, "data.applicationEditor.applicationEditorUses.totalCount")).isEqualTo(editorTotal);
        assertThat(getList(body, "data.applicationEditor.applicationEditorUses.edges")).isEqualTo(editorEdges);

        var remaining = executeUsingPost("""
                query {
                    byApplication: applicationEditorUses(applicationName: "main", after: "%s") {
                        totalCount edges { node { applicationEditorUseName } }
                    }
                    byDefaultEditor: applicationEditorUses(applicationName: "main", defaultEditorName: "TINYMCE", after: "%s") {
                        totalCount edges { node { defaultApplicationEditor { editor { editorName } } } }
                    }
                }
                """.formatted(getString(applicationEdges.getFirst(), "cursor"), getString(editorEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.byApplication.totalCount")).isEqualTo(applicationTotal);
        assertThat(getList(remaining, "data.byApplication.edges")).hasSize(Math.toIntExact(applicationTotal - 1));
        assertThat(getLong(remaining, "data.byDefaultEditor.totalCount")).isEqualTo(editorTotal);
        var remainingEditorEdges = getList(remaining, "data.byDefaultEditor.edges");
        assertThat(remainingEditorEdges).hasSize(Math.toIntExact(editorTotal - 1));
        for(var edge : remainingEditorEdges) {
            assertThat(getString(edge, "node.defaultApplicationEditor.editor.editorName")).isEqualTo("TINYMCE");
        }
    }

    @Test
    public void applicationEditorRequiresEitherTheNamePairOrTheId()
            throws Exception {
        login();

        var named = executeUsingPost("""
                query {
                    applicationEditor(applicationName: "main", editorName: "TINYMCE") {
                        id
                        editor { id }
                    }
                }
                """);
        assertThat(named).doesNotContainKey("errors");
        var applicationEditorId = getString(named, "data.applicationEditor.id");
        var editorId = getString(named, "data.applicationEditor.editor.id");

        var reads = executeUsingPost("""
                query {
                    byId: applicationEditor(id: "%1$s") { id application { applicationName } editor { editorName } }
                    mixed: applicationEditor(applicationName: "main", editorName: "TINYMCE", id: "%1$s") { id }
                    partialMixed: applicationEditor(editorName: "TINYMCE", id: "%1$s") { id }
                    partial: applicationEditor(applicationName: "main") { id }
                    neither: applicationEditor { id }
                    wrongEntity: applicationEditor(id: "%2$s") { id }
                }
                """.formatted(applicationEditorId, editorId));
        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.id")).isEqualTo(applicationEditorId);
        assertThat(getString(reads, "data.byId.application.applicationName")).isEqualTo("main");
        assertThat(getString(reads, "data.byId.editor.editorName")).isEqualTo("TINYMCE");
        assertThat(getMap(reads, "data.mixed")).isNull();
        assertThat(getMap(reads, "data.partialMixed")).isNull();
        assertThat(getMap(reads, "data.partial")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.wrongEntity")).isNull();
    }

    @Test
    public void applicationEditorsCanBeReadByApplicationOrEditor()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    exact: applicationEditor(applicationName: "main", editorName: "TINYMCE") {
                        application { applicationName }
                        editor { editorName hasDimensions }
                        isDefault
                        sortOrder
                    }
                    byApplication: applicationEditors(applicationName: "main", first: 1) {
                        totalCount
                        edges { cursor node { editor { editorName } } }
                    }
                    byEditor: applicationEditors(editorName: "TINYMCE", first: 1) {
                        totalCount
                        edges { cursor node { editor { editorName } } }
                    }
                    both: applicationEditors(applicationName: "main", editorName: "TINYMCE") { totalCount }
                    neither: applicationEditors { totalCount }
                    application(applicationName: "main") {
                        applicationEditors(first: 1) { totalCount edges { node { editor { editorName } } } }
                    }
                    editor(editorName: "TINYMCE") {
                        applicationEditors(first: 1) { totalCount edges { cursor node { editor { editorName } } } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.exact.application.applicationName")).isEqualTo("main");
        assertThat(getString(body, "data.exact.editor.editorName")).isEqualTo("TINYMCE");
        assertThat(getBoolean(body, "data.exact.editor.hasDimensions")).isTrue();
        assertThat(getBoolean(body, "data.exact.isDefault")).isTrue();
        assertThat(getInteger(body, "data.exact.sortOrder")).isEqualTo(1);

        var applicationTotal = getLong(body, "data.byApplication.totalCount");
        var editorTotal = getLong(body, "data.byEditor.totalCount");
        var applicationEdges = getList(body, "data.byApplication.edges");
        var editorEdges = getList(body, "data.byEditor.edges");
        assertThat(applicationTotal).isGreaterThanOrEqualTo(2);
        assertThat(editorTotal).isPositive();
        assertThat(applicationEdges).hasSize(1);
        assertThat(editorEdges).hasSize(1);
        assertThat(getString(editorEdges.getFirst(), "node.editor.editorName")).isEqualTo("TINYMCE");
        assertThat(getLong(body, "data.application.applicationEditors.totalCount")).isEqualTo(applicationTotal);
        var nestedEdges = getList(body, "data.application.applicationEditors.edges");
        assertThat(nestedEdges).hasSize(1);
        assertThat(getString(nestedEdges.getFirst(), "node.editor.editorName"))
                .isEqualTo(getString(applicationEdges.getFirst(), "node.editor.editorName"));
        assertThat(getLong(body, "data.editor.applicationEditors.totalCount")).isEqualTo(editorTotal);
        var nestedEditorEdges = getList(body, "data.editor.applicationEditors.edges");
        assertThat(nestedEditorEdges).isEqualTo(editorEdges);
        assertThat(getLong(body, "data.both.totalCount")).isZero();
        assertThat(getLong(body, "data.neither.totalCount")).isZero();

        var remaining = executeUsingPost("""
                query {
                    byApplication: applicationEditors(applicationName: "main", after: "%1$s") {
                        totalCount edges { node { editor { editorName } } }
                    }
                    byEditor: applicationEditors(editorName: "TINYMCE", after: "%2$s") {
                        totalCount edges { node { editor { editorName } } }
                    }
                    editor(editorName: "TINYMCE") {
                        applicationEditors(after: "%2$s") { totalCount edges { node { editor { editorName } } } }
                    }
                }
                """.formatted(getString(applicationEdges.getFirst(), "cursor"), getString(editorEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.byApplication.totalCount")).isEqualTo(applicationTotal);
        assertThat(getList(remaining, "data.byApplication.edges")).hasSize(Math.toIntExact(applicationTotal - 1));
        assertThat(getLong(remaining, "data.byEditor.totalCount")).isEqualTo(editorTotal);
        assertThat(getList(remaining, "data.byEditor.edges")).hasSize(Math.toIntExact(editorTotal - 1));
        assertThat(getLong(remaining, "data.editor.applicationEditors.totalCount")).isEqualTo(editorTotal);
        assertThat(getList(remaining, "data.editor.applicationEditors.edges")).isEqualTo(getList(remaining, "data.byEditor.edges"));
    }

    @Test
    public void applicationRequiresExactlyOneIdentifier()
            throws Exception {
        login();

        var byName = executeUsingPost("""
                query {
                    application(applicationName: "main") { applicationName id isDefault sortOrder description }
                }
                """);
        assertThat(byName).doesNotContainKey("errors");
        assertThat(getString(byName, "data.application.applicationName")).isEqualTo("main");
        assertThat(getBoolean(byName, "data.application.isDefault")).isTrue();
        assertThat(getInteger(byName, "data.application.sortOrder")).isEqualTo(1);
        assertThat(getString(byName, "data.application.description")).isEqualTo("main");
        var applicationId = getString(byName, "data.application.id");

        var reads = executeUsingPost("""
                query {
                    byId: application(id: "%1$s") { applicationName }
                    both: application(applicationName: "main", id: "%1$s") { applicationName }
                    neither: application { applicationName }
                    invalidId: application(id: "invalid") { applicationName }
                }
                """.formatted(applicationId));

        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.applicationName")).isEqualTo("main");
        assertThat(getMap(reads, "data.both")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.invalidId")).isNull();
    }

    @Test
    public void applicationsReturnsTheSameTotalAcrossPages()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    all: applications { totalCount edges { node { applicationName } } }
                    page: applications(first: 1) {
                        totalCount
                        edges { cursor node { applicationName } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        var totalCount = getLong(body, "data.all.totalCount");
        var allEdges = getList(body, "data.all.edges");
        var firstPageEdges = getList(body, "data.page.edges");
        assertThat(totalCount).isPositive();
        assertThat(allEdges).hasSize(Math.toIntExact(totalCount));
        assertThat(getLong(body, "data.page.totalCount")).isEqualTo(totalCount);
        assertThat(firstPageEdges).hasSize(1);
        assertThat(getString(firstPageEdges.getFirst(), "node.applicationName"))
                .isEqualTo(getString(allEdges.getFirst(), "node.applicationName"));

        var remaining = executeUsingPost("""
                query {
                    applications(after: "%s") { totalCount edges { node { applicationName } } }
                }
                """.formatted(getString(firstPageEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.applications.totalCount")).isEqualTo(totalCount);
        assertThat(getList(remaining, "data.applications.edges")).hasSize(Math.toIntExact(totalCount - 1));
    }

    @Test
    public void applicationDescriptionMutationsReplaceTheDescriptionAndPreserveItsOwner()
            throws Exception {
        login();

        var applicationName = "TEST_APP_DESC_" + UUID.randomUUID().toString().substring(0, 8);
        var createdApplication = executeUsingPost("""
                mutation {
                    createApplication(input: { applicationName: "%s", isDefault: "false", sortOrder: "20" }) {
                        id
                        commandResult { hasErrors }
                    }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(createdApplication, "data.createApplication.commandResult.hasErrors")).isFalse();

        try {
            var applicationId = getString(createdApplication, "data.createApplication.id");
            var createMutation = """
                    mutation {
                        createApplicationDescription(input: { applicationName: "%s", languageIsoName: "fr", description: "Original" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName);
            var created = executeUsingPost(createMutation);
            assertThat(getBoolean(created, "data.createApplicationDescription.commandResult.hasErrors")).isFalse();

            var duplicate = executeUsingPost(createMutation);
            var duplicateErrors = getList(duplicate, "data.createApplicationDescription.commandResult.executionErrors");
            assertThat(duplicateErrors).hasSize(1);
            assertThat(getString(duplicateErrors.getFirst(), "key")).isEqualTo("DuplicateApplicationDescription");

            var edits = executeUsingPost("""
                    mutation {
                        rejected: editApplicationDescription(input: { applicationName: "%1$s", languageIsoName: "fr", description: "" }) {
                            commandResult { hasValidationErrors }
                        }
                        updated: editApplicationDescription(input: { applicationName: "%1$s", languageIsoName: "fr", description: "Updated" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(edits, "data.rejected.commandResult.hasValidationErrors")).isTrue();
            assertThat(getBoolean(edits, "data.updated.commandResult.hasErrors")).isFalse();

            var updated = executeUsingPost("""
                    query {
                        applicationDescription(applicationName: "%s", languageIsoName: "fr") {
                            description
                            application {
                                id
                                applicationDescriptions { totalCount }
                                entityInstance {
                                    events {
                                        edges {
                                            node {
                                                relatedEventType { eventTypeName }
                                                relatedEntityInstance { entityUniqueId }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(updated).doesNotContainKey("errors");
            assertThat(getString(updated, "data.applicationDescription.description")).isEqualTo("Updated");
            assertThat(getString(updated, "data.applicationDescription.application.id")).isEqualTo(applicationId);
            assertThat(getLong(updated, "data.applicationDescription.application.applicationDescriptions.totalCount")).isEqualTo(1);

            Long createdDescriptionId = null;
            Long updatedDescriptionId = null;
            for(var event : getList(updated, "data.applicationDescription.application.entityInstance.events.edges")) {
                if(getMap(event, "node.relatedEventType") != null) {
                    switch(getString(event, "node.relatedEventType.eventTypeName")) {
                        case "CREATE" -> createdDescriptionId = getLong(event, "node.relatedEntityInstance.entityUniqueId");
                        case "MODIFY" -> updatedDescriptionId = getLong(event, "node.relatedEntityInstance.entityUniqueId");
                    }
                }
            }
            assertThat(createdDescriptionId).isNotNull();
            assertThat(updatedDescriptionId).isNotNull().isNotEqualTo(createdDescriptionId);

            var deleteMutation = """
                    mutation {
                        deleteApplicationDescription(input: { applicationName: "%s", languageIsoName: "fr" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName);
            var deleted = executeUsingPost(deleteMutation);
            assertThat(getBoolean(deleted, "data.deleteApplicationDescription.commandResult.hasErrors")).isFalse();

            var missing = executeUsingPost(deleteMutation);
            var missingErrors = getList(missing, "data.deleteApplicationDescription.commandResult.executionErrors");
            assertThat(missingErrors).hasSize(1);
            assertThat(getString(missingErrors.getFirst(), "key")).isEqualTo("UnknownApplicationDescription");
        } finally {
            var deletedApplication = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deletedApplication, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void applicationEditorUseDescriptionMutationsReplaceTheDescriptionAndPreserveItsOwner()
            throws Exception {
        login();

        var applicationName = "TEST_APP_DESC_" + UUID.randomUUID().toString().substring(0, 8);
        var createdOwner = executeUsingPost("""
                mutation {
                    createApplication(input: { applicationName: "%1$s", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                    createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE",
                            isDefault: "false", sortOrder: "20" }) {
                        id commandResult { hasErrors }
                    }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(createdOwner, "data.createApplication.commandResult.hasErrors")).isFalse();

        try {
            assertThat(getBoolean(createdOwner, "data.createApplicationEditorUse.commandResult.hasErrors")).isFalse();
            var applicationEditorUseId = getString(createdOwner, "data.createApplicationEditorUse.id");
            var createMutation = """
                    mutation {
                        createApplicationEditorUseDescription(input: { applicationName: "%s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr", description: "Original" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName);
            var created = executeUsingPost(createMutation);
            assertThat(getBoolean(created, "data.createApplicationEditorUseDescription.commandResult.hasErrors")).isFalse();

            var duplicate = executeUsingPost(createMutation);
            var duplicateErrors = getList(duplicate, "data.createApplicationEditorUseDescription.commandResult.executionErrors");
            assertThat(duplicateErrors).hasSize(1);
            assertThat(getString(duplicateErrors.getFirst(), "key")).isEqualTo("DuplicateApplicationEditorUseDescription");

            var edits = executeUsingPost("""
                    mutation {
                        rejected: editApplicationEditorUseDescription(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr", description: "" }) {
                            commandResult { hasValidationErrors }
                        }
                        updated: editApplicationEditorUseDescription(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr", description: "Updated" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(edits, "data.rejected.commandResult.hasValidationErrors")).isTrue();
            assertThat(getBoolean(edits, "data.updated.commandResult.hasErrors")).isFalse();

            var updated = executeUsingPost("""
                    query {
                        applicationEditorUseDescription(applicationName: "%s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr") {
                            description
                            applicationEditorUse {
                                id
                                applicationEditorUseDescriptions { totalCount }
                                entityInstance {
                                    events {
                                        edges {
                                            node {
                                                relatedEventType { eventTypeName }
                                                relatedEntityInstance { entityUniqueId }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(updated).doesNotContainKey("errors");
            assertThat(getString(updated, "data.applicationEditorUseDescription.description")).isEqualTo("Updated");
            assertThat(getString(updated, "data.applicationEditorUseDescription.applicationEditorUse.id")).isEqualTo(applicationEditorUseId);
            assertThat(getLong(updated, "data.applicationEditorUseDescription.applicationEditorUse.applicationEditorUseDescriptions.totalCount")).isEqualTo(1);

            Long createdDescriptionId = null;
            Long updatedDescriptionId = null;
            for(var event : getList(updated, "data.applicationEditorUseDescription.applicationEditorUse.entityInstance.events.edges")) {
                if(getMap(event, "node.relatedEventType") != null) {
                    switch(getString(event, "node.relatedEventType.eventTypeName")) {
                        case "CREATE" -> createdDescriptionId = getLong(event, "node.relatedEntityInstance.entityUniqueId");
                        case "MODIFY" -> updatedDescriptionId = getLong(event, "node.relatedEntityInstance.entityUniqueId");
                    }
                }
            }
            assertThat(createdDescriptionId).isNotNull();
            assertThat(updatedDescriptionId).isNotNull().isNotEqualTo(createdDescriptionId);

            var deleteMutation = """
                    mutation {
                        deleteApplicationEditorUseDescription(input: { applicationName: "%s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(applicationName);
            var deleted = executeUsingPost(deleteMutation);
            assertThat(getBoolean(deleted, "data.deleteApplicationEditorUseDescription.commandResult.hasErrors")).isFalse();

            var removed = executeUsingPost("""
                    query {
                        applicationEditorUse(id: "%s") { applicationEditorUseDescriptions { totalCount } }
                    }
                    """.formatted(applicationEditorUseId));
            assertThat(getLong(removed, "data.applicationEditorUse.applicationEditorUseDescriptions.totalCount")).isZero();

            var missing = executeUsingPost(deleteMutation);
            var missingErrors = getList(missing, "data.deleteApplicationEditorUseDescription.commandResult.executionErrors");
            assertThat(missingErrors).hasSize(1);
            assertThat(getString(missingErrors.getFirst(), "key")).isEqualTo("UnknownApplicationEditorUseDescription");
        } finally {
            var deletedApplication = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deletedApplication, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void applicationDescriptionReadsUseExactLanguageAndExposeTheirApplication()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    exact: applicationDescription(applicationName: "main", languageIsoName: "en") {
                        application { applicationName }
                        language { languageIsoName }
                        description
                    }
                    missing: applicationDescription(applicationName: "main", languageIsoName: "de") { description }
                    application(applicationName: "main") {
                        applicationDescription { language { languageIsoName } description }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.exact.application.applicationName")).isEqualTo("main");
        assertThat(getString(body, "data.exact.language.languageIsoName")).isEqualTo("en");
        assertThat(getString(body, "data.exact.description")).isEqualTo("main");
        assertThat(getMap(body, "data.missing")).isNull();
        assertThat(getString(body, "data.application.applicationDescription.language.languageIsoName")).isEqualTo("en");
        assertThat(getString(body, "data.application.applicationDescription.description")).isEqualTo("main");
    }

    @Test
    public void applicationDescriptionListsRequireOneFilterAndKeepTheirTotalAcrossPages()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    byApplication: applicationDescriptions(applicationName: "main", first: 1) {
                        totalCount
                        edges { cursor node { language { languageIsoName } } }
                    }
                    byLanguage: applicationDescriptions(languageIsoName: "en") {
                        totalCount
                        edges { node { application { applicationName } language { languageIsoName } } }
                    }
                    both: applicationDescriptions(applicationName: "main", languageIsoName: "en") { totalCount }
                    neither: applicationDescriptions { totalCount }
                    application(applicationName: "main") {
                        applicationDescriptions(first: 1) { totalCount edges { node { language { languageIsoName } } } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        var applicationTotal = getLong(body, "data.byApplication.totalCount");
        var applicationEdges = getList(body, "data.byApplication.edges");
        assertThat(applicationTotal).isPositive();
        assertThat(applicationEdges).hasSize(1);
        assertThat(getString(applicationEdges.getFirst(), "node.language.languageIsoName")).isEqualTo("en");
        assertThat(getLong(body, "data.application.applicationDescriptions.totalCount")).isEqualTo(applicationTotal);
        assertThat(getList(body, "data.application.applicationDescriptions.edges")).hasSize(1);

        var languageTotal = getLong(body, "data.byLanguage.totalCount");
        var languageEdges = getList(body, "data.byLanguage.edges");
        assertThat(languageTotal).isPositive();
        assertThat(languageEdges).hasSize(Math.toIntExact(languageTotal));
        var applicationNames = new ArrayList<String>(languageEdges.size());
        for(var edge : languageEdges) {
            applicationNames.add(getString(edge, "node.application.applicationName"));
            assertThat(getString(edge, "node.language.languageIsoName")).isEqualTo("en");
        }
        assertThat(applicationNames).contains("main");
        assertThat(getLong(body, "data.both.totalCount")).isZero();
        assertThat(getLong(body, "data.neither.totalCount")).isZero();

        var remaining = executeUsingPost("""
                query {
                    applicationDescriptions(applicationName: "main", after: "%s") {
                        totalCount
                        edges { node { language { languageIsoName } } }
                    }
                }
                """.formatted(getString(applicationEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.applicationDescriptions.totalCount")).isEqualTo(applicationTotal);
        assertThat(getList(remaining, "data.applicationDescriptions.edges")).hasSize(Math.toIntExact(applicationTotal - 1));
    }

    @Test
    public void applicationEditorUseDescriptionsCanBeReadByOwnerOrLanguage()
            throws Exception {
        login();

        var preferredLanguage = executeUsingPost("""
                mutation {
                    setUserVisitPreferredLanguage(input: { languageIsoName: "en" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(preferredLanguage, "data.setUserVisitPreferredLanguage.commandResult.hasErrors")).isFalse();

        var applicationName = "TEST_APP_" + UUID.randomUUID().toString().substring(0, 8);
        var created = executeUsingPost("""
                mutation {
                    createApplication(input: { applicationName: "%1$s", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                    createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE",
                            isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(created, "data.createApplication.commandResult.hasErrors")).isFalse();

        try {
            assertThat(getBoolean(created, "data.createApplicationEditorUse.commandResult.hasErrors")).isFalse();
            var coreService = CoreUtil.getHome();
            var authenticationService = AuthenticationUtil.getHome();
            var userVisitPK = authenticationService.getDataLoaderUserVisit();

            try {
                var createForm = coreService.getCreateApplicationEditorUseDescriptionForm();
                createForm.setApplicationName(applicationName);
                createForm.setApplicationEditorUseName("TEST_USE");
                createForm.setLanguageIsoName("en");
                createForm.setDescription("Test use");
                assertThat(coreService.createApplicationEditorUseDescription(userVisitPK, createForm).hasErrors()).isFalse();

                createForm.setLanguageIsoName("fr");
                createForm.setDescription("Description française");
                assertThat(coreService.createApplicationEditorUseDescription(userVisitPK, createForm).hasErrors()).isFalse();

                var listForm = coreService.getGetApplicationEditorUseDescriptionsForm();
                listForm.setApplicationName(applicationName);
                listForm.setApplicationEditorUseName("TEST_USE");
                var byOwner = coreService.getApplicationEditorUseDescriptions(userVisitPK, listForm);
                assertThat(byOwner.hasErrors()).isFalse();
                assertThat(byOwner.getExecutionResult().getResult().getApplicationEditorUse().getApplicationEditorUseName()).isEqualTo("TEST_USE");
                assertThat(byOwner.getExecutionResult().getResult().getApplicationEditorUseDescriptions()).hasSize(2);

                listForm = coreService.getGetApplicationEditorUseDescriptionsForm();
                listForm.setLanguageIsoName("fr");
                var byLanguage = coreService.getApplicationEditorUseDescriptions(userVisitPK, listForm);
                assertThat(byLanguage.hasErrors()).isFalse();
                assertThat(byLanguage.getExecutionResult().getResult().getLanguage().getLanguageIsoName()).isEqualTo("fr");
            } finally {
                authenticationService.invalidateUserVisit(userVisitPK);
            }

            var read = executeUsingPost("""
                    query {
                        exact: applicationEditorUseDescription(applicationName: "%1$s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr") {
                            description language { languageIsoName }
                            applicationEditorUse { applicationEditorUseName application { applicationName } }
                        }
                        missing: applicationEditorUseDescription(applicationName: "%1$s", applicationEditorUseName: "TEST_USE", languageIsoName: "de") {
                            description
                        }
                        byOwner: applicationEditorUseDescriptions(applicationName: "%1$s", applicationEditorUseName: "TEST_USE", first: 1) {
                            totalCount edges { cursor node { language { languageIsoName } } }
                        }
                        byLanguage: applicationEditorUseDescriptions(languageIsoName: "fr") {
                            totalCount edges { node { description language { languageIsoName } } }
                        }
                        partial: applicationEditorUseDescriptions(applicationName: "%1$s") { totalCount }
                        mixed: applicationEditorUseDescriptions(applicationName: "%1$s", applicationEditorUseName: "TEST_USE", languageIsoName: "fr") {
                            totalCount
                        }
                        applicationEditorUse(applicationName: "%1$s", applicationEditorUseName: "TEST_USE") {
                            applicationEditorUseDescription { description }
                            applicationEditorUseDescriptions { totalCount edges { node { language { languageIsoName } } } }
                        }
                    }
                    """.formatted(applicationName));

            assertThat(read).doesNotContainKey("errors");
            assertThat(getString(read, "data.exact.description")).isEqualTo("Description française");
            assertThat(getString(read, "data.exact.language.languageIsoName")).isEqualTo("fr");
            assertThat(getString(read, "data.exact.applicationEditorUse.applicationEditorUseName")).isEqualTo("TEST_USE");
            assertThat(getString(read, "data.exact.applicationEditorUse.application.applicationName")).isEqualTo(applicationName);
            assertThat(getMap(read, "data.missing")).isNull();
            assertThat(getLong(read, "data.byOwner.totalCount")).isEqualTo(2);
            var ownerEdges = getList(read, "data.byOwner.edges");
            assertThat(ownerEdges).hasSize(1);
            assertThat(getString(ownerEdges.getFirst(), "node.language.languageIsoName")).isEqualTo("en");
            var languageEdges = getList(read, "data.byLanguage.edges");
            assertThat(languageEdges).hasSize(Math.toIntExact(getLong(read, "data.byLanguage.totalCount")));
            assertThat(languageEdges).anySatisfy(edge -> assertThat(getString(edge, "node.description")).isEqualTo("Description française"));
            assertThat(languageEdges).allSatisfy(edge -> assertThat(getString(edge, "node.language.languageIsoName")).isEqualTo("fr"));
            assertThat(getLong(read, "data.partial.totalCount")).isZero();
            assertThat(getLong(read, "data.mixed.totalCount")).isZero();
            assertThat(getString(read, "data.applicationEditorUse.applicationEditorUseDescription.description")).isEqualTo("Test use");
            assertThat(getLong(read, "data.applicationEditorUse.applicationEditorUseDescriptions.totalCount")).isEqualTo(2);

            var remaining = executeUsingPost("""
                    query {
                        applicationEditorUseDescriptions(applicationName: "%s", applicationEditorUseName: "TEST_USE", after: "%s") {
                            totalCount edges { node { language { languageIsoName } } }
                        }
                    }
                    """.formatted(applicationName, getString(ownerEdges.getFirst(), "cursor")));
            assertThat(remaining).doesNotContainKey("errors");
            assertThat(getLong(remaining, "data.applicationEditorUseDescriptions.totalCount")).isEqualTo(2);
            var remainingEdges = getList(remaining, "data.applicationEditorUseDescriptions.edges");
            assertThat(remainingEdges).hasSize(1);
            assertThat(getString(remainingEdges.getFirst(), "node.language.languageIsoName")).isEqualTo("fr");
        } finally {
            var deleted = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) { commandResult { hasErrors } }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deleted, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void partyApplicationEditorUsesCanBeReadByNameOrIdAndListedByOwner()
            throws Exception {
        login();

        var employee = executeUsingPost("query { employee { partyName } }");
        var partyName = getString(employee, "data.employee.partyName");
        assertThat(partyName).isNotBlank();

        var applicationName = "TEST_APP_" + UUID.randomUUID().toString().substring(0, 8);
        var created = executeUsingPost("""
                mutation {
                    application: createApplication(input: { applicationName: "%1$s", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                    editor: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TINYMCE", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                    first: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "FIRST_USE",
                            isDefault: "false", sortOrder: "20" }) { id commandResult { hasErrors } }
                    second: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "SECOND_USE",
                            isDefault: "false", sortOrder: "30" }) { commandResult { hasErrors } }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(created, "data.application.commandResult.hasErrors")).isFalse();

        try {
            assertThat(getBoolean(created, "data.editor.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.first.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.second.commandResult.hasErrors")).isFalse();
            var wrongId = getString(created, "data.first.id");
            var preferences = executeUsingPost("""
                    mutation {
                        wrongEditor: createPartyApplicationEditorUse(input: { partyName: "%1$s", applicationName: "%2$s",
                                applicationEditorUseName: "FIRST_USE", editorName: "TEXT_AREA" }) {
                            id commandResult { executionErrors { key } }
                        }
                        first: createPartyApplicationEditorUse(input: { applicationName: "%2$s",
                                applicationEditorUseName: "FIRST_USE", editorName: "TINYMCE", preferredHeight: "240" }) {
                            id commandResult { hasErrors }
                        }
                        second: createPartyApplicationEditorUse(input: { partyName: "%1$s", applicationName: "%2$s",
                                applicationEditorUseName: "SECOND_USE", editorName: "TINYMCE", preferredWidth: "82" }) {
                            id commandResult { hasErrors }
                        }
                        duplicate: createPartyApplicationEditorUse(input: { applicationName: "%2$s",
                                applicationEditorUseName: "FIRST_USE" }) {
                            id commandResult { executionErrors { key } }
                        }
                    }
                    """.formatted(partyName, applicationName));
            assertThat(preferences).doesNotContainKey("errors");
            assertThat(getBoolean(preferences, "data.first.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(preferences, "data.second.commandResult.hasErrors")).isFalse();
            var id = getString(preferences, "data.first.id");
            assertThat(id).isNotBlank();
            assertThat(getString(preferences, "data.second.id")).isNotBlank().isNotEqualTo(id);
            assertThat(getString(preferences, "data.wrongEditor.id")).isNull();
            assertThat(getString(getList(preferences, "data.wrongEditor.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.UnknownApplicationEditor.name());
            assertThat(getString(preferences, "data.duplicate.id")).isNull();
            assertThat(getString(getList(preferences, "data.duplicate.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.DuplicatePartyApplicationEditorUse.name());

            var named = executeUsingPost("""
                    query {
                        exact: partyApplicationEditorUse(partyName: "%1$s", applicationName: "%2$s", applicationEditorUseName: "FIRST_USE") {
                            id preferredHeight preferredWidth
                            entityInstance { entityRef }
                            party { partyName }
                            applicationEditorUse { applicationEditorUseName }
                            applicationEditor { editor { editorName defaultWidth } }
                        }
                        byParty: partyApplicationEditorUses(partyName: "%1$s", first: 1) {
                            totalCount edges { cursor }
                        }
                        currentParty: partyApplicationEditorUses { totalCount }
                        byUse: partyApplicationEditorUses(applicationName: "%2$s", applicationEditorUseName: "FIRST_USE") {
                            totalCount edges { node { id } }
                        }
                        byEditor: partyApplicationEditorUses(applicationName: "%2$s", editorName: "TINYMCE", first: 1) {
                            totalCount edges { cursor node { id } }
                        }
                        partial: partyApplicationEditorUses(editorName: "TINYMCE") { totalCount }
                        mixed: partyApplicationEditorUses(partyName: "%1$s", applicationName: "%2$s", editorName: "TINYMCE") { totalCount }
                        party(partyName: "%1$s") { partyApplicationEditorUses { totalCount } }
                        applicationEditorUse(applicationName: "%2$s", applicationEditorUseName: "FIRST_USE") {
                            partyApplicationEditorUses { totalCount }
                        }
                        applicationEditor(applicationName: "%2$s", editorName: "TINYMCE") {
                            partyApplicationEditorUses { totalCount }
                        }
                    }
                    """.formatted(partyName, applicationName));
            assertThat(named).doesNotContainKey("errors");
            assertThat(getString(named, "data.exact.id")).isEqualTo(id);
            assertThat(getInteger(named, "data.exact.preferredHeight")).isEqualTo(240);
            assertThat(getInteger(named, "data.exact.preferredWidth"))
                    .isEqualTo(getInteger(named, "data.exact.applicationEditor.editor.defaultWidth"));
            assertThat(getString(named, "data.exact.party.partyName")).isEqualTo(partyName);
            assertThat(getString(named, "data.exact.applicationEditorUse.applicationEditorUseName")).isEqualTo("FIRST_USE");
            assertThat(getString(named, "data.exact.applicationEditor.editor.editorName")).isEqualTo("TINYMCE");
            var authenticationService = AuthenticationUtil.getHome();
            var userVisitPK = authenticationService.getDataLoaderUserVisit();
            var partyService = PartyUtil.getHome();

            try {
                var getForm = partyService.getGetPartyApplicationEditorUseForm();
                getForm.setEntityRef(getString(named, "data.exact.entityInstance.entityRef"));
                var found = partyService.getPartyApplicationEditorUse(userVisitPK, getForm);
                assertThat(found.hasErrors()).isFalse();
                assertThat(found.getExecutionResult().getResult().getPartyApplicationEditorUse().getPreferredHeight()).isEqualTo(240);
                assertThat(found.getExecutionResult().getResult().getPartyApplicationEditorUse().getPreferredWidth()).isNull();
            } finally {
                authenticationService.invalidateUserVisit(userVisitPK);
            }

            var partyTotal = getLong(named, "data.byParty.totalCount");
            assertThat(partyTotal).isGreaterThanOrEqualTo(2);
            assertThat(getList(named, "data.byParty.edges")).hasSize(1);
            assertThat(getLong(named, "data.currentParty.totalCount")).isEqualTo(partyTotal);
            assertThat(getLong(named, "data.party.partyApplicationEditorUses.totalCount")).isEqualTo(partyTotal);
            assertThat(getLong(named, "data.byUse.totalCount")).isEqualTo(1);
            assertThat(getString(getList(named, "data.byUse.edges").getFirst(), "node.id")).isEqualTo(id);
            assertThat(getLong(named, "data.applicationEditorUse.partyApplicationEditorUses.totalCount")).isEqualTo(1);
            assertThat(getLong(named, "data.byEditor.totalCount")).isEqualTo(2);
            var editorEdges = getList(named, "data.byEditor.edges");
            assertThat(editorEdges).hasSize(1);
            assertThat(getString(editorEdges.getFirst(), "node.id")).isEqualTo(id);
            assertThat(getLong(named, "data.applicationEditor.partyApplicationEditorUses.totalCount")).isEqualTo(2);
            assertThat(getLong(named, "data.partial.totalCount")).isZero();
            assertThat(getLong(named, "data.mixed.totalCount")).isZero();

            var read = executeUsingPost("""
                    query {
                        byId: partyApplicationEditorUse(id: "%1$s") { id preferredHeight preferredWidth }
                        mixed: partyApplicationEditorUse(id: "%1$s", partyName: "%2$s") { id }
                        wrongType: partyApplicationEditorUse(id: "%3$s") { id }
                        missingParty: partyApplicationEditorUse(applicationName: "%4$s", applicationEditorUseName: "FIRST_USE") { id }
                        blankParty: partyApplicationEditorUse(partyName: " ", applicationName: "%4$s", applicationEditorUseName: "FIRST_USE") { id }
                        remaining: partyApplicationEditorUses(applicationName: "%4$s", editorName: "TINYMCE", after: "%5$s") {
                            totalCount edges { node { id preferredWidth applicationEditorUse { applicationEditorUseName } } }
                        }
                    }
                    """.formatted(id, partyName, wrongId, applicationName, getString(editorEdges.getFirst(), "cursor")));
            assertThat(read).doesNotContainKey("errors");
            assertThat(getString(read, "data.byId.id")).isEqualTo(id);
            assertThat(getInteger(read, "data.byId.preferredHeight")).isEqualTo(240);
            assertThat(getInteger(read, "data.byId.preferredWidth")).isEqualTo(getInteger(named, "data.exact.preferredWidth"));
            assertThat(getMap(read, "data.mixed")).isNull();
            assertThat(getMap(read, "data.wrongType")).isNull();
            assertThat(getMap(read, "data.missingParty")).isNull();
            assertThat(getMap(read, "data.blankParty")).isNull();
            assertThat(getLong(read, "data.remaining.totalCount")).isEqualTo(2);
            var remaining = getList(read, "data.remaining.edges");
            assertThat(remaining).hasSize(1);
            assertThat(getString(remaining.getFirst(), "node.id")).isEqualTo(getString(preferences, "data.second.id"));
            assertThat(getInteger(remaining.getFirst(), "node.preferredWidth")).isEqualTo(82);
            assertThat(getString(remaining.getFirst(), "node.applicationEditorUse.applicationEditorUseName")).isEqualTo("SECOND_USE");

            var changes = executeUsingPost("""
                    mutation {
                        mixed: editPartyApplicationEditorUse(input: { id: "%1$s", partyName: "%2$s" }) {
                            commandResult { executionErrors { key } }
                        }
                        wrongEditor: editPartyApplicationEditorUse(input: { id: "%1$s", editorName: "TEXT_AREA" }) {
                            commandResult { executionErrors { key } }
                        }
                        named: editPartyApplicationEditorUse(input: { partyName: "%2$s", applicationName: "%3$s",
                                applicationEditorUseName: "FIRST_USE", preferredWidth: "81" }) { id commandResult { hasErrors } }
                    }
                    """.formatted(id, partyName, applicationName));
            assertThat(changes).doesNotContainKey("errors");
            assertThat(getString(getList(changes, "data.mixed.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.InvalidParameterCount.name());
            assertThat(getString(getList(changes, "data.wrongEditor.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.UnknownApplicationEditor.name());
            assertThat(getBoolean(changes, "data.named.commandResult.hasErrors")).isFalse();
            assertThat(getString(changes, "data.named.id")).isEqualTo(id);

            var readPreference = """
                    query {
                        partyApplicationEditorUse(id: "%s") {
                            preferredHeight preferredWidth applicationEditor { editor { editorName defaultHeight } }
                        }
                    }
                    """.formatted(id);
            var edited = executeUsingPost(readPreference);
            assertThat(getInteger(edited, "data.partyApplicationEditorUse.preferredHeight")).isEqualTo(240);
            assertThat(getInteger(edited, "data.partyApplicationEditorUse.preferredWidth")).isEqualTo(81);
            assertThat(getString(edited, "data.partyApplicationEditorUse.applicationEditor.editor.editorName")).isEqualTo("TINYMCE");

            var cleared = executeUsingPost("""
                    mutation {
                        editPartyApplicationEditorUse(input: { id: "%s", preferredHeight: null }) { id commandResult { hasErrors } }
                    }
                    """.formatted(id));
            assertThat(getBoolean(cleared, "data.editPartyApplicationEditorUse.commandResult.hasErrors")).isFalse();
            assertThat(getString(cleared, "data.editPartyApplicationEditorUse.id")).isEqualTo(id);
            var inherited = executeUsingPost(readPreference);
            assertThat(getInteger(inherited, "data.partyApplicationEditorUse.preferredHeight"))
                    .isEqualTo(getInteger(inherited, "data.partyApplicationEditorUse.applicationEditor.editor.defaultHeight"));
            assertThat(getInteger(inherited, "data.partyApplicationEditorUse.preferredWidth")).isEqualTo(81);

            var deletedPreferences = executeUsingPost("""
                    mutation {
                        mixed: deletePartyApplicationEditorUse(input: { id: "%1$s", applicationName: "%3$s" }) {
                            commandResult { executionErrors { key } }
                        }
                        byId: deletePartyApplicationEditorUse(input: { id: "%1$s" }) { commandResult { hasErrors } }
                        byName: deletePartyApplicationEditorUse(input: { partyName: "%2$s", applicationName: "%3$s",
                                applicationEditorUseName: "SECOND_USE" }) { commandResult { hasErrors } }
                        missing: editPartyApplicationEditorUse(input: { partyName: "%2$s", applicationName: "%3$s",
                                applicationEditorUseName: "FIRST_USE" }) { commandResult { executionErrors { key } } }
                    }
                    """.formatted(id, partyName, applicationName));
            assertThat(deletedPreferences).doesNotContainKey("errors");
            assertThat(getString(getList(deletedPreferences, "data.mixed.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.InvalidParameterCount.name());
            assertThat(getBoolean(deletedPreferences, "data.byId.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(deletedPreferences, "data.byName.commandResult.hasErrors")).isFalse();
            assertThat(getString(getList(deletedPreferences, "data.missing.commandResult.executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.UnknownPartyApplicationEditorUse.name());
            var removed = executeUsingPost(readPreference);
            assertThat(getMap(removed, "data.partyApplicationEditorUse")).isNull();
        } finally {
            var deleted = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) { commandResult { hasErrors } }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deleted, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void partyApplicationEditorUseFillsDefaultsOnlyForItsOwner()
            throws Exception {
        login();

        var parties = executeUsingPost("""
                query {
                    employee { partyName }
                    company(companyName: "TEST_COMPANY") { partyName }
                }
                """);
        var partyName = getString(parties, "data.employee.partyName");
        var companyPartyName = getString(parties, "data.company.partyName");
        assertThat(companyPartyName).isNotBlank().isNotEqualTo(partyName);

        var applicationName = "TEST_APP_" + UUID.randomUUID().toString().substring(0, 8);
        var created = executeUsingPost("""
                mutation {
                    application: createApplication(input: { applicationName: "%1$s", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                    defaultEditor: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TINYMCE", isDefault: "true", sortOrder: "10" }) {
                        commandResult { hasErrors }
                    }
                    useEditor: createApplicationEditor(input: { applicationName: "%1$s", editorName: "TEXT_AREA", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                    editorUse: createApplicationEditorUse(input: { applicationName: "%1$s", applicationEditorUseName: "TEST_USE",
                            defaultEditorName: "TEXT_AREA", defaultHeight: "25", isDefault: "false", sortOrder: "20" }) {
                        commandResult { hasErrors }
                    }
                }
                """.formatted(applicationName));
        assertThat(getBoolean(created, "data.application.commandResult.hasErrors")).isFalse();

        try {
            assertThat(getBoolean(created, "data.defaultEditor.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.useEditor.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(created, "data.editorUse.commandResult.hasErrors")).isFalse();

            var read = """
                    query {
                        applicationEditorUse(applicationName: "%s", applicationEditorUseName: "TEST_USE") {
                            defaultHeight defaultWidth
                            partyApplicationEditorUses {
                                totalCount
                                edges { node { party { partyName } preferredHeight preferredWidth applicationEditor { editor { editorName defaultWidth } } } }
                            }
                        }
                    }
                    """.formatted(applicationName);
            var absent = executeUsingGet(read);
            assertThat(absent).doesNotContainKey("errors");
            assertThat(getLong(absent, "data.applicationEditorUse.partyApplicationEditorUses.totalCount")).isZero();

            var authenticationService = AuthenticationUtil.getHome();
            var partyService = PartyUtil.getHome();
            var companyPreference = executeUsingPost("""
                    mutation {
                        createPartyApplicationEditorUse(input: { partyName: "%s", applicationName: "%s", applicationEditorUseName: "TEST_USE" }) {
                            id commandResult { hasErrors }
                        }
                    }
                    """.formatted(companyPartyName, applicationName));
            assertThat(getBoolean(companyPreference, "data.createPartyApplicationEditorUse.commandResult.hasErrors")).isFalse();
            assertThat(getString(companyPreference, "data.createPartyApplicationEditorUse.id")).isNotBlank();

            var visit = authenticationService.getUserVisit(AuthenticationFormFactory.getGetUserVisitForm());
            assertThat(visit.hasErrors()).isFalse();
            var employeeVisit = visit.getResult(GetUserVisitResult.class).getUserVisitPK();

            try {
                var loginForm = AuthenticationFormFactory.getEmployeeLoginForm();
                loginForm.setUsername("test e");
                loginForm.setPassword("password");
                loginForm.setCompanyName("TEST_COMPANY");
                assertThat(authenticationService.employeeLogin(employeeVisit, loginForm).hasErrors()).isFalse();

                var getForm = partyService.getGetPartyApplicationEditorUseForm();
                getForm.setApplicationName(applicationName);
                getForm.setApplicationEditorUseName("TEST_USE");
                var serviceResult = partyService.getPartyApplicationEditorUse(employeeVisit, getForm);
                assertThat(serviceResult.hasErrors()).isFalse();
                var preference = serviceResult.getExecutionResult().getResult().getPartyApplicationEditorUse();
                assertThat(preference.getApplicationEditor().getEditor().getEditorName()).isEqualTo("TEXT_AREA");
                assertThat(preference.getPreferredHeight()).isEqualTo(25);

                var spec = partyService.getPartyApplicationEditorUseUniversalSpec();
                spec.setApplicationName(applicationName);
                spec.setApplicationEditorUseName("TEST_USE");
                var editForm = partyService.getEditPartyApplicationEditorUseForm();
                editForm.setSpec(spec);
                editForm.setEditMode(EditMode.LOCK);
                assertThat(partyService.editPartyApplicationEditorUse(employeeVisit, editForm).hasErrors()).isFalse();
                editForm.setEditMode(EditMode.ABANDON);
                assertThat(partyService.editPartyApplicationEditorUse(employeeVisit, editForm).hasErrors()).isFalse();

                var inherited = executeUsingGet(read);
                assertThat(inherited).doesNotContainKey("errors");
                assertThat(getInteger(inherited, "data.applicationEditorUse.defaultHeight")).isEqualTo(25);
                assertThat(getMap(inherited, "data.applicationEditorUse")).containsEntry("defaultWidth", null);
                var edges = getList(inherited, "data.applicationEditorUse.partyApplicationEditorUses.edges");
                assertThat(edges).hasSize(2);
                for(var edge : edges) {
                    if(partyName.equals(getString(edge, "node.party.partyName"))) {
                        assertThat(getString(edge, "node.applicationEditor.editor.editorName")).isEqualTo("TEXT_AREA");
                        assertThat(getInteger(edge, "node.preferredHeight")).isEqualTo(25);
                        assertThat(getInteger(edge, "node.preferredWidth")).isEqualTo(getInteger(edge, "node.applicationEditor.editor.defaultWidth"));
                    } else {
                        assertThat(getString(edge, "node.party.partyName")).isEqualTo(companyPartyName);
                        assertThat(getMap(edge, "node")).containsEntry("applicationEditor", null)
                                .containsEntry("preferredHeight", null).containsEntry("preferredWidth", null);
                    }
                }

                getForm.setPartyName(partyName);
                var stored = partyService.getPartyApplicationEditorUse(employeeVisit, getForm);
                assertThat(stored.hasErrors()).isFalse();
                var storedPreference = stored.getExecutionResult().getResult().getPartyApplicationEditorUse();
                assertThat(storedPreference.getApplicationEditor()).isNull();
                assertThat(storedPreference.getPreferredHeight()).isNull();
                assertThat(storedPreference.getPreferredWidth()).isNull();

                var deleteEditor = """
                        mutation {
                            deleteApplicationEditor(input: { applicationName: "%s", editorName: "%s" }) { commandResult { hasErrors } }
                        }
                        """;
                var clearedUseEditor = executeUsingPost("""
                        mutation {
                            editApplicationEditorUse(input: { applicationName: "%s", originalApplicationEditorUseName: "TEST_USE", defaultEditorName: null }) {
                                commandResult { hasErrors }
                            }
                        }
                        """.formatted(applicationName));
                assertThat(getBoolean(clearedUseEditor, "data.editApplicationEditorUse.commandResult.hasErrors")).isFalse();
                var deletedUseEditor = executeUsingPost(deleteEditor.formatted(applicationName, "TEXT_AREA"));
                assertThat(getBoolean(deletedUseEditor, "data.deleteApplicationEditor.commandResult.hasErrors")).isFalse();
                var ownerRead = """
                        query {
                            partyApplicationEditorUse(partyName: "%s", applicationName: "%s", applicationEditorUseName: "TEST_USE") {
                                preferredHeight preferredWidth applicationEditor { editor { editorName } }
                            }
                        }
                        """.formatted(partyName, applicationName);
                var applicationDefault = executeUsingGet(ownerRead);
                assertThat(applicationDefault).doesNotContainKey("errors");
                assertThat(getString(applicationDefault, "data.partyApplicationEditorUse.applicationEditor.editor.editorName")).isEqualTo("TINYMCE");

                var deletedAppEditor = executeUsingPost(deleteEditor.formatted(applicationName, "TINYMCE"));
                assertThat(getBoolean(deletedAppEditor, "data.deleteApplicationEditor.commandResult.hasErrors")).isFalse();

                var missingEditor = executeUsingGet(ownerRead);
                assertThat(getMap(missingEditor, "data.partyApplicationEditorUse")).containsEntry("applicationEditor", null)
                        .containsEntry("preferredWidth", null);
                assertThat(getString(getList(missingEditor, "errors").getFirst(), "message")).isEqualTo(ExecutionErrors.UnknownDefaultApplicationEditor.name());

                getForm.setPartyName(null);
                var serviceError = partyService.getPartyApplicationEditorUse(employeeVisit, getForm);
                assertThat(serviceError.containsExecutionError(ExecutionErrors.UnknownDefaultApplicationEditor.name())).isTrue();
            } finally {
                authenticationService.invalidateUserVisit(employeeVisit);
            }
        } finally {
            executeUsingPost("""
                    mutation {
                        deleteApplicationEditorUse(input: { applicationName: "%s", applicationEditorUseName: "TEST_USE" }) { commandResult { hasErrors } }
                    }
                    """.formatted(applicationName));
            var deleted = executeUsingPost("""
                    mutation {
                        deleteApplication(input: { applicationName: "%s" }) { commandResult { hasErrors } }
                    }
                    """.formatted(applicationName));
            assertThat(getBoolean(deleted, "data.deleteApplication.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void partyApplicationEditorUseMutationsRequireAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                mutation {
                    createPartyApplicationEditorUse(input: { applicationName: "main", applicationEditorUseName: "DESCRIPTION" }) {
                        id commandResult { hasSecurityMessages }
                    }
                    editPartyApplicationEditorUse(input: { id: "00000000-0000-0000-0000-000000000000" }) {
                        id commandResult { hasSecurityMessages }
                    }
                    deletePartyApplicationEditorUse(input: { id: "00000000-0000-0000-0000-000000000000" }) {
                        commandResult { hasSecurityMessages }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.createPartyApplicationEditorUse.id")).isNull();
        assertThat(getBoolean(body, "data.createPartyApplicationEditorUse.commandResult.hasSecurityMessages")).isTrue();
        assertThat(getBoolean(body, "data.editPartyApplicationEditorUse.commandResult.hasSecurityMessages")).isTrue();
        assertThat(getBoolean(body, "data.deletePartyApplicationEditorUse.commandResult.hasSecurityMessages")).isTrue();
    }

    @Test
    public void partyApplicationEditorUseQueriesRequireAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                query {
                    partyApplicationEditorUse(id: "00000000-0000-0000-0000-000000000000") { id }
                    partyApplicationEditorUses { totalCount edges { node { id } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.partyApplicationEditorUse")).isNull();
        assertThat(getLong(body, "data.partyApplicationEditorUses.totalCount")).isZero();
        assertThat(getList(body, "data.partyApplicationEditorUses.edges")).isEmpty();
    }

    @Test
    public void descriptionQueriesWithoutAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                query {
                    applicationDescription(applicationName: "main", languageIsoName: "en") { description }
                    applicationDescriptions(applicationName: "main") { totalCount edges { node { description } } }
                    applicationEditorUseDescription(applicationName: "main", applicationEditorUseName: "DESCRIPTION", languageIsoName: "en") {
                        description
                    }
                    applicationEditorUseDescriptions(languageIsoName: "en") { totalCount edges { node { description } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.applicationDescription")).isNull();
        assertThat(getLong(body, "data.applicationDescriptions.totalCount")).isZero();
        assertThat(getList(body, "data.applicationDescriptions.edges")).isEmpty();
        assertThat(getMap(body, "data.applicationEditorUseDescription")).isNull();
        assertThat(getLong(body, "data.applicationEditorUseDescriptions.totalCount")).isZero();
        assertThat(getList(body, "data.applicationEditorUseDescriptions.edges")).isEmpty();
    }

}
