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
import com.echothree.model.data.core.common.ApplicationViewConstants;
import com.echothree.model.data.core.common.ApplicationViewDescriptionConstants;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationViewTest
        extends GraphQlTestCase {

    @Test
    public void viewsAreApplicationScopedAndAddressableByNamesUuidAndEntityRef() throws Exception {
        var applicationName = "TEST_VIEW_" + UUID.randomUUID().toString().substring(0, 8);
        var otherApplicationName = applicationName + "_OTHER";

        var denied = createView(applicationName, "OVERVIEW", "true");
        assertThat(getBoolean(denied, "data.createApplicationView.commandResult.hasSecurityMessages")).isTrue();
        var unreadable = executeUsingGet("query { applicationViews(applicationName: \"ontology-explorer\") { edges { node { id } } } }");
        assertThat(getList(unreadable, "data.applicationViews.edges")).isEmpty();
        login();

        try {
            assertSucceeded("createApplication", "applicationName: \"%s\", isDefault: \"false\", sortOrder: \"1\"".formatted(applicationName));
            assertSucceeded("createApplication", "applicationName: \"%s\", isDefault: \"false\", sortOrder: \"2\"".formatted(otherApplicationName));

            var created = createView(applicationName, "OVERVIEW", "true");
            assertThat(getBoolean(created, "data.createApplicationView.commandResult.hasErrors")).isFalse();
            assertThat(getString(created, "data.createApplicationView.clientMutationId")).isEqualTo("create-view");
            assertThat(getBoolean(createView(applicationName, "OVERVIEW", "false"), "data.createApplicationView.commandResult.hasExecutionErrors")).isTrue();
            assertThat(getBoolean(createView(applicationName, "INVALID", "invalid"), "data.createApplicationView.commandResult.hasValidationErrors")).isTrue();
            assertThat(getBoolean(createView(applicationName, "DETAIL", "false"), "data.createApplicationView.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(createView(otherApplicationName, "OVERVIEW", "false"), "data.createApplicationView.commandResult.hasErrors")).isFalse();

            var views = executeUsingGet("""
                    query {
                        applicationViews(applicationName: "%1$s", first: 1) {
                            totalCount edges { node { applicationViewName } }
                        }
                        application(applicationName: "%1$s") {
                            applicationViews(first: 1) { totalCount edges { node { applicationViewName } } }
                        }
                        other: applicationView(applicationName: "%2$s", applicationViewName: "OVERVIEW") { requiresContext }
                        detail: applicationView(applicationName: "%1$s", applicationViewName: "DETAIL") { id }
                        view: applicationView(applicationName: "%1$s", applicationViewName: "OVERVIEW") {
                            id requiresContext application { applicationName }
                        }
                    }
                    """.formatted(applicationName, otherApplicationName));
            assertThat(views).doesNotContainKey("errors");
            for(var path : new String[] {"data.applicationViews", "data.application.applicationViews"}) {
                assertThat(getLong(views, path + ".totalCount")).isEqualTo(2);
                var edges = getList(views, path + ".edges");
                assertThat(edges).hasSize(1);
                assertThat(getString(edges.getFirst(), "node.applicationViewName")).isEqualTo("DETAIL");
            }
            assertThat(getBoolean(views, "data.other.requiresContext")).isFalse();
            assertThat(getBoolean(views, "data.view.requiresContext")).isTrue();
            assertThat(getString(views, "data.view.application.applicationName")).isEqualTo(applicationName);
            var id = getString(views, "data.view.id");
            assertThat(id).isNotBlank();

            var conflict = mutate("editApplicationView", "id: \"%s\", applicationViewName: \"DETAIL\"".formatted(id));
            assertThat(getBoolean(conflict, "data.editApplicationView.commandResult.hasExecutionErrors")).isTrue();
            assertSucceeded("editApplicationView", "id: \"%s\", applicationViewName: \"RENAMED\", requiresContext: \"false\"".formatted(id));

            var renamed = executeUsingGet("""
                    query {
                        byId: applicationView(id: "%s") { applicationViewName requiresContext }
                        oldName: applicationView(applicationName: "%s", applicationViewName: "OVERVIEW") { id }
                    }
                    """.formatted(id, applicationName));
            assertThat(getString(renamed, "data.byId.applicationViewName")).isEqualTo("RENAMED");
            assertThat(getBoolean(renamed, "data.byId.requiresContext")).isFalse();
            assertThat(getObject(renamed, "data.oldName")).isNull();

            var authenticationService = AuthenticationUtil.getHome();
            var userVisit = authenticationService.getDataLoaderUserVisit();
            try {
                var core = CoreUtil.getHome();
                verifyUniversalSpecs(core, userVisit, applicationName, id);
                verifyDescriptions(core, userVisit, applicationName, id);

                var delete = core.getDeleteApplicationViewForm();
                delete.setUuid(id);
                assertThat(core.deleteApplicationView(userVisit, delete).hasErrors()).isFalse();

                var get = core.getGetApplicationViewForm();
                get.setApplicationName(otherApplicationName);
                get.setApplicationViewName("OVERVIEW");
                var otherView = core.getApplicationView(userVisit, get).getResult().getApplicationView();
                delete.setUuid(null);
                delete.setEntityRef(otherView.getEntityInstance().getEntityRef());
                assertThat(core.deleteApplicationView(userVisit, delete).hasErrors()).isFalse();
                assertThat(core.getApplicationView(userVisit, get).containsExecutionError(ExecutionErrors.UnknownApplicationViewName.name())).isTrue();
            } finally {
                authenticationService.invalidateUserVisit(userVisit);
            }

            assertThat(getObject(getViewById(id), "data.applicationView")).isNull();
            assertSucceeded("deleteApplication", "applicationName: \"%s\"".formatted(applicationName));
            var detailId = getString(views, "data.detail.id");
            assertThat(detailId).isNotBlank();
            var deletedApplication = getViewById(detailId);
            assertThat(getObject(deletedApplication, "data.applicationView")).isNull();
        } finally {
            mutate("deleteApplication", "applicationName: \"%s\"".formatted(applicationName));
            mutate("deleteApplication", "applicationName: \"%s\"".formatted(otherApplicationName));
        }
    }

    @Test
    public void ontologyExplorerSeedProvidesThreeLocalizedViews() throws Exception {
        login();
        var result = executeUsingGet("""
                query {
                    main: application(applicationName: "main") { isDefault }
                    application(applicationName: "ontology-explorer") {
                        isDefault
                        applicationViews { totalCount edges { node { applicationViewName requiresContext description } } }
                    }
                }
                """);
        assertThat(result).doesNotContainKey("errors");
        assertThat(getBoolean(result, "data.main.isDefault")).isTrue();
        assertThat(getBoolean(result, "data.application.isDefault")).isFalse();
        var edges = getList(result, "data.application.applicationViews.edges");
        assertThat(edges).hasSizeGreaterThanOrEqualTo(3);
        assertThat(edges).extracting(edge -> edge.get("node")).contains(
                Map.of("applicationViewName", "EXPLORE", "requiresContext", false, "description", "Explore"),
                Map.of("applicationViewName", "NEIGHBORHOOD", "requiresContext", true, "description", "Neighborhood"),
                Map.of("applicationViewName", "VENDOR_OVERVIEW", "requiresContext", true, "description", "Vendor Overview"));
    }

    private void verifyUniversalSpecs(CoreService core, UserVisitPK userVisit, String applicationName, String id) {
        var get = core.getGetApplicationViewForm();
        get.setUuid(id);
        var byId = core.getApplicationView(userVisit, get);
        assertThat(byId.hasErrors()).isFalse();
        var entityRef = byId.getResult().getApplicationView().getEntityInstance().getEntityRef();
        assertThat(entityRef).isNotBlank();

        get.setEntityRef(entityRef);
        assertThat(core.getApplicationView(userVisit, get).containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
        get.setUuid(null);
        assertThat(core.getApplicationView(userVisit, get).getResult().getApplicationView().getApplicationViewName()).isEqualTo("RENAMED");

        var spec = core.getApplicationViewUniversalSpec();
        spec.setEntityRef(entityRef);
        var editForm = core.getEditApplicationViewForm();
        editForm.setSpec(spec);
        editForm.setEditMode(EditMode.LOCK);
        var locked = core.editApplicationView(userVisit, editForm);
        assertThat(locked.hasErrors()).isFalse();
        var edit = locked.getResult().getEdit();
        edit.setRequiresContext("true");
        editForm.setEdit(edit);
        editForm.setEditMode(EditMode.UPDATE);
        assertThat(core.editApplicationView(userVisit, editForm).hasErrors()).isFalse();
        assertThat(core.getApplicationView(userVisit, get).getResult().getApplicationView().getRequiresContext()).isTrue();

        var list = core.getGetApplicationViewsForm();
        list.setApplicationName(applicationName);
        list.setLimits(Map.of(ApplicationViewConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
        var listed = core.getApplicationViews(userVisit, list);
        assertThat(listed.hasErrors()).isFalse();
        assertThat(listed.getResult().getApplication().getApplicationName()).isEqualTo(applicationName);
        assertThat(listed.getResult().getApplicationViewCount()).isEqualTo(2);
        assertThat(listed.getResult().getApplicationViews()).singleElement()
                .satisfies(view -> assertThat(view.getApplicationViewName()).isEqualTo("RENAMED"));
    }

    private void verifyDescriptions(CoreService core, UserVisitPK userVisit, String applicationName, String id) throws Exception {
        assertThat(getString(getLocalizedView(id), "data.applicationView.description")).isEqualTo("RENAMED");

        var create = core.getCreateApplicationViewDescriptionForm();
        create.setApplicationName(applicationName);
        create.setApplicationViewName("RENAMED");
        create.setLanguageIsoName("en");
        create.setDescription("Overview");
        assertThat(core.createApplicationViewDescription(userVisit, create).hasErrors()).isFalse();
        assertThat(core.createApplicationViewDescription(userVisit, create)
                .containsExecutionError(ExecutionErrors.DuplicateApplicationViewDescription.name())).isTrue();
        create.setLanguageIsoName("fr");
        create.setDescription("Vue");
        assertThat(core.createApplicationViewDescription(userVisit, create).hasErrors()).isFalse();

        var list = core.getGetApplicationViewDescriptionsForm();
        list.setApplicationName(applicationName);
        list.setApplicationViewName("RENAMED");
        list.setLimits(Map.of(ApplicationViewDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
        var listed = core.getApplicationViewDescriptions(userVisit, list);
        assertThat(listed.hasErrors()).isFalse();
        assertThat(listed.getResult().getApplicationViewDescriptionCount()).isEqualTo(2);
        assertThat(listed.getResult().getApplicationViewDescriptions()).hasSize(1);

        var get = core.getGetApplicationViewDescriptionForm();
        get.setApplicationName(applicationName);
        get.setApplicationViewName("RENAMED");
        get.setLanguageIsoName("fr");
        assertThat(core.getApplicationViewDescription(userVisit, get).getResult().getApplicationViewDescription().getDescription()).isEqualTo("Vue");

        var spec = core.getApplicationViewDescriptionSpec();
        spec.setApplicationName(applicationName);
        spec.setApplicationViewName("RENAMED");
        spec.setLanguageIsoName("fr");
        var editForm = core.getEditApplicationViewDescriptionForm();
        editForm.setSpec(spec);
        editForm.setEditMode(EditMode.LOCK);
        var locked = core.editApplicationViewDescription(userVisit, editForm);
        assertThat(locked.hasErrors()).isFalse();
        var edit = locked.getResult().getEdit();
        edit.setDescription("Vue d'ensemble");
        editForm.setEdit(edit);
        editForm.setEditMode(EditMode.UPDATE);
        assertThat(core.editApplicationViewDescription(userVisit, editForm).hasErrors()).isFalse();

        assertSucceeded("setUserVisitPreferredLanguage", "languageIsoName: \"fr\"");
        var french = getLocalizedView(id);
        assertThat(getString(french, "data.applicationView.description")).isEqualTo("Vue d'ensemble");
        assertThat(getString(french, "data.applicationView.applicationViewDescription.description")).isEqualTo("Vue d'ensemble");
        assertThat(getLong(french, "data.applicationView.applicationViewDescriptions.totalCount")).isEqualTo(2);
        assertThat(getList(french, "data.applicationView.applicationViewDescriptions.edges")).hasSize(1);

        var delete = core.getDeleteApplicationViewDescriptionForm();
        delete.setApplicationName(applicationName);
        delete.setApplicationViewName("RENAMED");
        delete.setLanguageIsoName("fr");
        assertThat(core.deleteApplicationViewDescription(userVisit, delete).hasErrors()).isFalse();
        assertThat(core.getApplicationViewDescription(userVisit, get).containsExecutionError(ExecutionErrors.UnknownApplicationViewDescription.name())).isTrue();

        var fallback = getLocalizedView(id);
        assertThat(getString(fallback, "data.applicationView.description")).isEqualTo("Overview");
        assertThat(getString(fallback, "data.applicationView.applicationViewDescription.description")).isEqualTo("Overview");
    }

    private Map<String, Object> getViewById(String id) throws Exception {
        return executeUsingGet("query { applicationView(id: \"%s\") { id } }".formatted(id));
    }

    private Map<String, Object> getLocalizedView(String id) throws Exception {
        return executeUsingGet("""
                query {
                    applicationView(id: "%s") {
                        description
                        applicationViewDescription { description }
                        applicationViewDescriptions(first: 1) { totalCount edges { node { description } } }
                    }
                }
                """.formatted(id));
    }

    private Map<String, Object> createView(String applicationName, String applicationViewName, String requiresContext) throws Exception {
        return mutate("createApplicationView", """
                applicationName: "%s", applicationViewName: "%s", requiresContext: "%s", clientMutationId: "create-view"
                """.formatted(applicationName, applicationViewName, requiresContext));
    }

    private void assertSucceeded(String command, String arguments) throws Exception {
        var result = mutate(command, arguments);
        assertThat(result).doesNotContainKey("errors");
        assertThat(getBoolean(result, "data." + command + ".commandResult.hasErrors")).isFalse();
    }

    private Map<String, Object> mutate(String command, String arguments) throws Exception {
        return executeUsingPost("""
                mutation {
                    %s(input: { %s }) {
                        clientMutationId
                        commandResult { hasErrors hasSecurityMessages hasExecutionErrors hasValidationErrors }
                    }
                }
                """.formatted(command, arguments));
    }

    private void login() throws Exception {
        assertSucceeded("employeeLogin", "username: \"test e\", password: \"password\", companyName: \"TEST_COMPANY\"");
    }

}
