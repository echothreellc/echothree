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
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.ArrayList;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class EditorTest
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
    public void editorMutationsPreserveOmittedFieldsAndClearOptionalValues(String identifier)
            throws Exception {
        login();

        var editorName = "TEST_EDITOR_" + UUID.randomUUID().toString().substring(0, 8);
        var editedEditorName = editorName + "_EDITED";
        var createMutation = """
                mutation {
                    createEditor(input: { editorName: "%s", hasDimensions: "true", minimumHeight: "5", minimumWidth: "10",
                        maximumHeight: "80", maximumWidth: "120", defaultHeight: "20", defaultWidth: "60",
                        isDefault: "false", sortOrder: "20", description: "Initial description" }) {
                        id
                        commandResult { hasErrors hasExecutionErrors }
                    }
                }
                """.formatted(editorName);
        var created = executeUsingPost(createMutation);
        assertThat(getBoolean(created, "data.createEditor.commandResult.hasErrors")).isFalse();

        var currentEditorName = editorName;
        var editorId = getString(created, "data.createEditor.id");
        var identifyById = identifier.equals("id");
        var editorSelector = identifyById ? "id: \"%s\"".formatted(editorId) : "originalEditorName: \"%s\"".formatted(editorName);

        try {
            var duplicate = executeUsingPost(createMutation);
            assertThat(getBoolean(duplicate, "data.createEditor.commandResult.hasExecutionErrors")).isTrue();

            var rejected = executeUsingPost("""
                    mutation {
                        editEditor(input: { %s, sortOrder: null }) {
                            commandResult { hasValidationErrors }
                        }
                    }
                    """.formatted(editorSelector));
            assertThat(getBoolean(rejected, "data.editEditor.commandResult.hasValidationErrors")).isTrue();

            var edited = executeUsingPost("""
                    mutation {
                        editEditor(input: { %s, editorName: "%s" }) {
                            id
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(editorSelector, editedEditorName));
            assertThat(getBoolean(edited, "data.editEditor.commandResult.hasErrors")).isFalse();
            currentEditorName = editedEditorName;
            assertThat(editorId).isNotBlank();
            assertThat(getString(edited, "data.editEditor.id")).isEqualTo(editorId);

            var read = executeUsingPost("""
                    query {
                        editor(id: "%s") {
                            editorName hasDimensions minimumHeight minimumWidth maximumHeight maximumWidth defaultHeight defaultWidth
                            isDefault sortOrder description
                        }
                    }
                    """.formatted(editorId));
            assertThat(getString(read, "data.editor.editorName")).isEqualTo(editedEditorName);
            assertThat(getBoolean(read, "data.editor.hasDimensions")).isTrue();
            assertThat(getInteger(read, "data.editor.minimumHeight")).isEqualTo(5);
            assertThat(getInteger(read, "data.editor.minimumWidth")).isEqualTo(10);
            assertThat(getInteger(read, "data.editor.maximumHeight")).isEqualTo(80);
            assertThat(getInteger(read, "data.editor.maximumWidth")).isEqualTo(120);
            assertThat(getInteger(read, "data.editor.defaultHeight")).isEqualTo(20);
            assertThat(getInteger(read, "data.editor.defaultWidth")).isEqualTo(60);
            assertThat(getBoolean(read, "data.editor.isDefault")).isFalse();
            assertThat(getInteger(read, "data.editor.sortOrder")).isEqualTo(20);
            assertThat(getString(read, "data.editor.description")).isEqualTo("Initial description");

            var cleared = executeUsingPost("""
                    mutation {
                        editEditor(input: { originalEditorName: "%s", defaultWidth: null, description: null }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(editedEditorName));
            assertThat(getBoolean(cleared, "data.editEditor.commandResult.hasErrors")).isFalse();

            var description = executeUsingPost("""
                    query {
                        editor(editorName: "%1$s") { defaultWidth defaultHeight }
                        editorDescription(editorName: "%1$s", languageIsoName: "en") { description }
                    }
                    """.formatted(editedEditorName));
            assertThat(description).doesNotContainKey("errors");
            assertThat(getMap(description, "data.editorDescription")).isNull();
            assertThat(getObject(description, "data.editor.defaultWidth")).isNull();
            assertThat(getInteger(description, "data.editor.defaultHeight")).isEqualTo(20);
        } finally {
            var deleteSelector = identifyById ? editorSelector : "editorName: \"%s\"".formatted(currentEditorName);
            var deleted = executeUsingPost("""
                    mutation {
                        deleteEditor(input: { %s }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(deleteSelector));
            assertThat(getBoolean(deleted, "data.deleteEditor.commandResult.hasErrors")).isFalse();
        }

        var deletedEditor = executeUsingPost("""
                query {
                    editor(editorName: "%s") { editorName }
                }
                """.formatted(editedEditorName));
        assertThat(deletedEditor).doesNotContainKey("errors");
        assertThat(getMap(deletedEditor, "data.editor")).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"EntityRef", "Uuid"})
    public void editorCommandsEditAndDeleteByUniversalIdentifier(String identifier)
            throws Exception {
        login();

        var editorName = "TEST_EDITOR_SPEC_" + UUID.randomUUID().toString().substring(0, 8);
        var created = executeUsingPost("""
                mutation {
                    createEditor(input: { editorName: "%s", hasDimensions: "false", isDefault: "false", sortOrder: "20" }) {
                        id commandResult { hasErrors }
                    }
                }
                """.formatted(editorName));
        assertThat(getBoolean(created, "data.createEditor.commandResult.hasErrors")).isFalse();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var getForm = coreService.getGetEditorForm();
        getForm.setEditorName(editorName);
        try {
            var found = coreService.getEditor(userVisitPK, getForm);
            assertThat(found.hasErrors()).isFalse();
            var editor = found.getExecutionResult().getResult().getEditor();
            var identifierValue = identifier.equals("EntityRef") ? editor.getEntityInstance().getEntityRef() : getString(created, "data.createEditor.id");
            assertThat(identifierValue).isNotBlank();

            var spec = coreService.getEditorUniversalSpec();
            spec.set(identifier, identifierValue);
            var editForm = coreService.getEditEditorForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            var locked = coreService.editEditor(userVisitPK, editForm);
            assertThat(locked.hasErrors()).isFalse();
            var result = locked.getExecutionResult().getResult();
            assertThat(result.getEditor().getEditorName()).isEqualTo(editorName);

            var edit = result.getEdit();
            edit.setSortOrder("25");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(coreService.editEditor(userVisitPK, editForm).hasErrors()).isFalse();

            var updated = coreService.getEditor(userVisitPK, getForm);
            assertThat(updated.hasErrors()).isFalse();
            assertThat(updated.getExecutionResult().getResult().getEditor().getSortOrder()).isEqualTo(25);

            var deleteForm = coreService.getDeleteEditorForm();
            deleteForm.set(identifier, identifierValue);
            assertThat(coreService.deleteEditor(userVisitPK, deleteForm).hasErrors()).isFalse();
            assertThat(coreService.getEditor(userVisitPK, getForm).containsExecutionError(ExecutionErrors.UnknownEditorName.name())).isTrue();
        } finally {
            var cleanupForm = coreService.getDeleteEditorForm();
            cleanupForm.setEditorName(editorName);
            coreService.deleteEditor(userVisitPK, cleanupForm);
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @Test
    public void editorQueriesWithoutAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                query {
                    editor(editorName: "TINYMCE") { editorName }
                    editors { totalCount edges { node { editorName } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.editor")).isNull();
        assertThat(getLong(body, "data.editors.totalCount")).isZero();
        assertThat(getList(body, "data.editors.edges")).isEmpty();
    }

    @Test
    public void editorRequiresExactlyOneIdentifier()
            throws Exception {
        login();

        var byName = executeUsingPost("""
                query {
                    editor(editorName: "TINYMCE") { editorName id isDefault sortOrder description }
                }
                """);
        assertThat(byName).doesNotContainKey("errors");
        assertThat(getString(byName, "data.editor.editorName")).isEqualTo("TINYMCE");
        assertThat(getBoolean(byName, "data.editor.isDefault")).isTrue();
        assertThat(getInteger(byName, "data.editor.sortOrder")).isEqualTo(1);
        assertThat(getString(byName, "data.editor.description")).isEqualTo("TinyMCE");
        var editorId = getString(byName, "data.editor.id");

        var reads = executeUsingPost("""
                query {
                    byId: editor(id: "%1$s") { editorName }
                    both: editor(editorName: "TINYMCE", id: "%1$s") { editorName }
                    neither: editor { editorName }
                    invalidId: editor(id: "invalid") { editorName }
                }
                """.formatted(editorId));

        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.editorName")).isEqualTo("TINYMCE");
        assertThat(getMap(reads, "data.both")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.invalidId")).isNull();
    }

    @Test
    public void editorsReturnsTheSameTotalAcrossPages()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    all: editors { totalCount edges { node { editorName } } }
                    page: editors(first: 1) {
                        totalCount
                        edges { cursor node { editorName } }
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
        assertThat(getString(firstPageEdges.getFirst(), "node.editorName"))
                .isEqualTo(getString(allEdges.getFirst(), "node.editorName"));

        var remaining = executeUsingPost("""
                query {
                    editors(after: "%s") { totalCount edges { node { editorName } } }
                }
                """.formatted(getString(firstPageEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.editors.totalCount")).isEqualTo(totalCount);
        assertThat(getList(remaining, "data.editors.edges")).hasSize(Math.toIntExact(totalCount - 1));
    }

    @Test
    public void editorDescriptionMutationsReplaceTheDescriptionAndPreserveItsOwner()
            throws Exception {
        login();

        var editorName = "TEST_EDITOR_DESC_" + UUID.randomUUID().toString().substring(0, 8);
        var createdEditor = executeUsingPost("""
                mutation {
                    createEditor(input: { editorName: "%s", hasDimensions: "false", isDefault: "false", sortOrder: "20" }) {
                        id
                        commandResult { hasErrors }
                    }
                }
                """.formatted(editorName));
        assertThat(getBoolean(createdEditor, "data.createEditor.commandResult.hasErrors")).isFalse();

        try {
            var editorId = getString(createdEditor, "data.createEditor.id");
            var createMutation = """
                    mutation {
                        createEditorDescription(input: { editorName: "%s", languageIsoName: "fr", description: "Original" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(editorName);
            var created = executeUsingPost(createMutation);
            assertThat(getBoolean(created, "data.createEditorDescription.commandResult.hasErrors")).isFalse();

            var duplicate = executeUsingPost(createMutation);
            var duplicateErrors = getList(duplicate, "data.createEditorDescription.commandResult.executionErrors");
            assertThat(duplicateErrors).hasSize(1);
            assertThat(getString(duplicateErrors.getFirst(), "key")).isEqualTo("DuplicateEditorDescription");

            var edits = executeUsingPost("""
                    mutation {
                        rejected: editEditorDescription(input: { editorName: "%1$s", languageIsoName: "fr", description: "" }) {
                            commandResult { hasValidationErrors }
                        }
                        updated: editEditorDescription(input: { editorName: "%1$s", languageIsoName: "fr", description: "Updated" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(editorName));
            assertThat(getBoolean(edits, "data.rejected.commandResult.hasValidationErrors")).isTrue();
            assertThat(getBoolean(edits, "data.updated.commandResult.hasErrors")).isFalse();

            var updated = executeUsingPost("""
                    query {
                        editorDescription(editorName: "%s", languageIsoName: "fr") {
                            description
                            editor {
                                id
                                editorDescriptions { totalCount }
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
                    """.formatted(editorName));
            assertThat(updated).doesNotContainKey("errors");
            assertThat(getString(updated, "data.editorDescription.description")).isEqualTo("Updated");
            assertThat(getString(updated, "data.editorDescription.editor.id")).isEqualTo(editorId);
            assertThat(getLong(updated, "data.editorDescription.editor.editorDescriptions.totalCount")).isEqualTo(1);

            Long createdDescriptionId = null;
            Long updatedDescriptionId = null;
            for(var event : getList(updated, "data.editorDescription.editor.entityInstance.events.edges")) {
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
                        deleteEditorDescription(input: { editorName: "%s", languageIsoName: "fr" }) {
                            commandResult { hasErrors executionErrors { key } }
                        }
                    }
                    """.formatted(editorName);
            var deleted = executeUsingPost(deleteMutation);
            assertThat(getBoolean(deleted, "data.deleteEditorDescription.commandResult.hasErrors")).isFalse();

            var missing = executeUsingPost(deleteMutation);
            var missingErrors = getList(missing, "data.deleteEditorDescription.commandResult.executionErrors");
            assertThat(missingErrors).hasSize(1);
            assertThat(getString(missingErrors.getFirst(), "key")).isEqualTo("UnknownEditorDescription");
        } finally {
            var deletedEditor = executeUsingPost("""
                    mutation {
                        deleteEditor(input: { editorName: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(editorName));
            assertThat(getBoolean(deletedEditor, "data.deleteEditor.commandResult.hasErrors")).isFalse();
        }
    }

    @Test
    public void editorDescriptionReadsUseExactLanguageAndExposeTheirEditor()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    exact: editorDescription(editorName: "TINYMCE", languageIsoName: "en") {
                        editor { editorName }
                        language { languageIsoName }
                        description
                    }
                    missing: editorDescription(editorName: "TINYMCE", languageIsoName: "de") { description }
                    editor(editorName: "TINYMCE") {
                        editorDescription { language { languageIsoName } description }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.exact.editor.editorName")).isEqualTo("TINYMCE");
        assertThat(getString(body, "data.exact.language.languageIsoName")).isEqualTo("en");
        assertThat(getString(body, "data.exact.description")).isEqualTo("TinyMCE");
        assertThat(getMap(body, "data.missing")).isNull();
        assertThat(getString(body, "data.editor.editorDescription.language.languageIsoName")).isEqualTo("en");
        assertThat(getString(body, "data.editor.editorDescription.description")).isEqualTo("TinyMCE");
    }

    @Test
    public void editorDescriptionListsRequireOneFilterAndKeepTheirTotalAcrossPages()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    byEditor: editorDescriptions(editorName: "TINYMCE", first: 1) {
                        totalCount
                        edges { cursor node { language { languageIsoName } } }
                    }
                    byLanguage: editorDescriptions(languageIsoName: "en") {
                        totalCount
                        edges { node { editor { editorName } language { languageIsoName } } }
                    }
                    both: editorDescriptions(editorName: "TINYMCE", languageIsoName: "en") { totalCount }
                    neither: editorDescriptions { totalCount }
                    editor(editorName: "TINYMCE") {
                        editorDescriptions(first: 1) { totalCount edges { node { language { languageIsoName } } } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        var editorTotal = getLong(body, "data.byEditor.totalCount");
        var editorEdges = getList(body, "data.byEditor.edges");
        assertThat(editorTotal).isPositive();
        assertThat(editorEdges).hasSize(1);
        assertThat(getString(editorEdges.getFirst(), "node.language.languageIsoName")).isEqualTo("en");
        assertThat(getLong(body, "data.editor.editorDescriptions.totalCount")).isEqualTo(editorTotal);
        assertThat(getList(body, "data.editor.editorDescriptions.edges")).hasSize(1);

        var languageTotal = getLong(body, "data.byLanguage.totalCount");
        var languageEdges = getList(body, "data.byLanguage.edges");
        assertThat(languageTotal).isPositive();
        assertThat(languageEdges).hasSize(Math.toIntExact(languageTotal));
        var editorNames = new ArrayList<String>(languageEdges.size());
        for(var edge : languageEdges) {
            editorNames.add(getString(edge, "node.editor.editorName"));
            assertThat(getString(edge, "node.language.languageIsoName")).isEqualTo("en");
        }
        assertThat(editorNames).contains("TINYMCE");
        assertThat(getLong(body, "data.both.totalCount")).isZero();
        assertThat(getLong(body, "data.neither.totalCount")).isZero();

        var remaining = executeUsingPost("""
                query {
                    editorDescriptions(editorName: "TINYMCE", after: "%s") {
                        totalCount
                        edges { node { language { languageIsoName } } }
                    }
                }
                """.formatted(getString(editorEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.editorDescriptions.totalCount")).isEqualTo(editorTotal);
        assertThat(getList(remaining, "data.editorDescriptions.edges")).hasSize(Math.toIntExact(editorTotal - 1));
    }

    @Test
    public void editorDescriptionQueriesWithoutAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                query {
                    editorDescription(editorName: "TINYMCE", languageIsoName: "en") { description }
                    editorDescriptions(editorName: "TINYMCE") { totalCount edges { node { description } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.editorDescription")).isNull();
        assertThat(getLong(body, "data.editorDescriptions.totalCount")).isZero();
        assertThat(getList(body, "data.editorDescriptions.edges")).isEmpty();
    }

}
