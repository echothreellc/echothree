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
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ServerTest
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

    private Map<String, Object> query(boolean readOnly, String query)
            throws Exception {
        return readOnly ? executeUsingGet(query) : executeUsingPost(query);
    }

    private String createServer(UserVisitPK userVisitPK)
            throws Exception {
        var coreService = CoreUtil.getHome();
        var serverName = "test-" + UUID.randomUUID().toString().substring(0, 12) + ".example.com";
        var createForm = coreService.getCreateServerForm();
        createForm.setServerName(serverName);
        createForm.setIsDefault("false");
        createForm.setSortOrder("20");
        assertThat(coreService.createServer(userVisitPK, createForm).hasErrors()).isFalse();

        return serverName;
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serverQueriesWithoutAuthorization(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    server(serverName: "localhost") { serverName }
                    servers { totalCount edges { node { serverName } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.server")).isNull();
        assertThat(getLong(body, "data.servers.totalCount")).isZero();
        assertThat(getList(body, "data.servers.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serverRequiresExactlyOneIdentifier(boolean readOnly)
            throws Exception {
        login();

        var byName = query(readOnly, """
                query {
                    server(serverName: "localhost") { serverName id isDefault sortOrder description }
                }
                """);
        assertThat(byName).doesNotContainKey("errors");
        assertThat(getString(byName, "data.server.serverName")).isEqualTo("localhost");
        assertThat(getBoolean(byName, "data.server.isDefault")).isFalse();
        assertThat(getInteger(byName, "data.server.sortOrder")).isEqualTo(1);
        assertThat(getString(byName, "data.server.description")).isEqualTo("localhost");
        var serverId = getString(byName, "data.server.id");

        var reads = query(readOnly, """
                query {
                    byId: server(id: "%1$s") { serverName }
                    both: server(serverName: "localhost", id: "%1$s") { serverName }
                    missing: server(serverName: "missing-623.invalid") { serverName }
                    invalidName: server(serverName: "bad host!") { serverName }
                    neither: server { serverName }
                    invalidId: server(id: "invalid") { serverName }
                }
                """.formatted(serverId));

        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.serverName")).isEqualTo("localhost");
        assertThat(getMap(reads, "data.both")).isNull();
        assertThat(getMap(reads, "data.missing")).isNull();
        assertThat(getMap(reads, "data.invalidName")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.invalidId")).isNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serversReturnTheSameTotalAcrossPages(boolean readOnly)
            throws Exception {
        login();

        var body = query(readOnly, """
                query {
                    all: servers { totalCount edges { node { serverName } } }
                    page: servers(first: 1) {
                        totalCount
                        edges { cursor node { serverName } }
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
        assertThat(getString(firstPageEdges.getFirst(), "node.serverName"))
                .isEqualTo(getString(allEdges.getFirst(), "node.serverName"));

        var remaining = query(readOnly, """
                query {
                    servers(after: "%s") { totalCount edges { node { serverName } } }
                }
                """.formatted(getString(firstPageEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.servers.totalCount")).isEqualTo(totalCount);
        assertThat(getList(remaining, "data.servers.edges")).hasSize(Math.toIntExact(totalCount - 1));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serverDescriptionQueriesWithoutAuthorization(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    serverDescription(serverName: "localhost", languageIsoName: "en") { description }
                    serverDescriptions(serverName: "localhost") { totalCount edges { node { description } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.serverDescription")).isNull();
        assertThat(getLong(body, "data.serverDescriptions.totalCount")).isZero();
        assertThat(getList(body, "data.serverDescriptions.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serverDescriptionsUseExactLanguagesAndPaginate(boolean readOnly)
            throws Exception {
        login();
        setPreferredLanguage("en");

        var coreService = CoreUtil.getHome();
        var userVisitPK = AuthenticationUtil.getHome().getDataLoaderUserVisit();
        var serverName = createServer(userVisitPK);

        try {
            var empty = query(readOnly, """
                    query {
                        server(serverName: "%1$s") { description serverDescription { description } }
                        serverDescriptions(serverName: "%1$s") { totalCount edges { node { description } } }
                    }
                    """.formatted(serverName));
            assertThat(empty).doesNotContainKey("errors");
            assertThat(getString(empty, "data.server.description")).isEqualTo(serverName);
            assertThat(getMap(empty, "data.server.serverDescription")).isNull();
            assertThat(getLong(empty, "data.serverDescriptions.totalCount")).isZero();
            assertThat(getList(empty, "data.serverDescriptions.edges")).isEmpty();

            for(var languageIsoName : List.of("en", "fr")) {
                var descriptionForm = coreService.getCreateServerDescriptionForm();
                descriptionForm.setServerName(serverName);
                descriptionForm.setLanguageIsoName(languageIsoName);
                descriptionForm.setDescription("Test " + languageIsoName);
                assertThat(coreService.createServerDescription(userVisitPK, descriptionForm).hasErrors()).isFalse();
            }

            var exactForm = coreService.getGetServerDescriptionForm();
            exactForm.setServerName(serverName);
            exactForm.setLanguageIsoName("fr");
            var exact = coreService.getServerDescription(userVisitPK, exactForm);
            assertThat(exact.hasErrors()).isFalse();
            assertThat(exact.getExecutionResult().getResult().getServerDescription().getDescription()).isEqualTo("Test fr");

            var listForm = coreService.getGetServerDescriptionsForm();
            listForm.setServerName(serverName);
            var list = coreService.getServerDescriptions(userVisitPK, listForm);
            assertThat(list.hasErrors()).isFalse();
            var result = list.getExecutionResult().getResult();
            assertThat(result.getServer().getServerName()).isEqualTo(serverName);
            assertThat(result.getServerDescriptions()).hasSize(2);

            var body = query(readOnly, """
                    query {
                        exact: serverDescription(serverName: "%1$s", languageIsoName: "fr") {
                            description language { languageIsoName } server { serverName }
                        }
                        missing: serverDescription(serverName: "%1$s", languageIsoName: "de") { description }
                        server(serverName: "%1$s") {
                            description serverDescription { description }
                            serverDescriptions(first: 1) { totalCount edges { cursor node { description } } }
                        }
                        byServer: serverDescriptions(serverName: "%1$s", first: 1) {
                            totalCount edges { cursor node { description } }
                        }
                        byLanguage: serverDescriptions(languageIsoName: "fr") {
                            totalCount edges { node { server { serverName } } }
                        }
                        both: serverDescriptions(serverName: "%1$s", languageIsoName: "en") { totalCount }
                        neither: serverDescriptions { totalCount }
                    }
                    """.formatted(serverName));

            assertThat(body).doesNotContainKey("errors");
            assertThat(getString(body, "data.exact.server.serverName")).isEqualTo(serverName);
            assertThat(getString(body, "data.exact.language.languageIsoName")).isEqualTo("fr");
            assertThat(getString(body, "data.exact.description")).isEqualTo("Test fr");
            assertThat(getMap(body, "data.missing")).isNull();
            assertThat(getString(body, "data.server.description")).isEqualTo("Test en");
            assertThat(getString(body, "data.server.serverDescription.description")).isEqualTo("Test en");
            assertThat(getLong(body, "data.server.serverDescriptions.totalCount")).isEqualTo(2);
            assertThat(getLong(body, "data.byServer.totalCount")).isEqualTo(2);
            var firstPage = getList(body, "data.byServer.edges");
            assertThat(firstPage).hasSize(1);
            assertThat(getList(body, "data.server.serverDescriptions.edges")).isEqualTo(firstPage);
            var languageEdges = getList(body, "data.byLanguage.edges");
            assertThat(languageEdges).hasSize(getInteger(body, "data.byLanguage.totalCount"));
            var serverNames = new ArrayList<String>(languageEdges.size());
            for(var edge : languageEdges) {
                serverNames.add(getString(edge, "node.server.serverName"));
            }
            assertThat(serverNames).contains(serverName);
            assertThat(getLong(body, "data.both.totalCount")).isZero();
            assertThat(getLong(body, "data.neither.totalCount")).isZero();

            var remaining = query(readOnly, """
                    query {
                        serverDescriptions(serverName: "%s", after: "%s") {
                            totalCount edges { node { description } }
                        }
                    }
                    """.formatted(serverName, getString(firstPage.getFirst(), "cursor")));
            assertThat(remaining).doesNotContainKey("errors");
            assertThat(getLong(remaining, "data.serverDescriptions.totalCount")).isEqualTo(2);
            var secondPage = getList(remaining, "data.serverDescriptions.edges");
            assertThat(secondPage).hasSize(1);
            assertThat(List.of(getString(firstPage.getFirst(), "node.description"),
                    getString(secondPage.getFirst(), "node.description"))).containsExactlyInAnyOrder("Test en", "Test fr");
        } finally {
            var deleteForm = coreService.getDeleteServerForm();
            deleteForm.setServerName(serverName);
            try {
                assertThat(coreService.deleteServer(userVisitPK, deleteForm).hasErrors()).isFalse();
            } finally {
                AuthenticationUtil.getHome().invalidateUserVisit(userVisitPK);
            }
        }
    }

    @Test
    public void setDefaultServerRequiresOneUniversalIdentifier()
            throws Exception {
        login();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var servers = coreService.getServers(userVisitPK, coreService.getGetServersForm());
            assertThat(servers.hasErrors()).isFalse();
            var defaultServer = servers.getExecutionResult().getResult().getServers().stream()
                    .filter(server -> server.getIsDefault())
                    .findFirst().orElseThrow();
            var serverName = defaultServer.getServerName();
            var entityRef = defaultServer.getEntityInstance().getEntityRef();
            var serverId = getString(executeUsingPost("""
                    query { server(serverName: "%s") { id } }
                    """.formatted(serverName)), "data.server.id");
            assertThat(serverId).isNotBlank();

            var form = coreService.getSetDefaultServerForm();
            assertThat(coreService.setDefaultServer(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            form.setServerName(serverName);
            form.setUuid(serverId);
            assertThat(coreService.setDefaultServer(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            var identifiers = Map.of("ServerName", serverName, "EntityRef", entityRef, "Uuid", serverId);
            for(var identifier : identifiers.entrySet()) {
                var setDefaultForm = coreService.getSetDefaultServerForm();
                setDefaultForm.set(identifier.getKey(), identifier.getValue());
                assertThat(coreService.setDefaultServer(userVisitPK, setDefaultForm).hasErrors())
                        .as(identifier.getKey()).isFalse();
            }
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ServerName", "EntityRef", "Uuid"})
    public void editAndDeleteServerByUniversalIdentifier(String identifier)
            throws Exception {
        login();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var serverName = createServer(userVisitPK);
        var getForm = coreService.getGetServerForm();
        getForm.setServerName(serverName);
        var deleted = false;

        try {
            var found = coreService.getServer(userVisitPK, getForm);
            assertThat(found.hasErrors()).isFalse();
            var server = found.getExecutionResult().getResult().getServer();
            var identifierValue = switch(identifier) {
                case "ServerName" -> serverName;
                case "EntityRef" -> server.getEntityInstance().getEntityRef();
                case "Uuid" -> getString(executeUsingPost("""
                        query { server(serverName: "%s") { id } }
                        """.formatted(serverName)), "data.server.id");
                default -> throw new IllegalArgumentException(identifier);
            };
            assertThat(identifierValue).isNotBlank();

            var spec = coreService.getServerUniversalSpec();
            spec.set(identifier, identifierValue);
            var editForm = coreService.getEditServerForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            assertThat(coreService.editServer(userVisitPK, editForm).hasErrors()).isFalse();
            editForm.setEditMode(EditMode.ABANDON);
            assertThat(coreService.editServer(userVisitPK, editForm).hasErrors()).isFalse();

            editForm.setEditMode(EditMode.LOCK);
            var locked = coreService.editServer(userVisitPK, editForm);
            assertThat(locked.hasErrors()).isFalse();
            var result = locked.getExecutionResult().getResult();
            assertThat(result.getServer().getServerName()).isEqualTo(serverName);
            var edit = result.getEdit();
            edit.setSortOrder("25");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(coreService.editServer(userVisitPK, editForm).hasErrors()).isFalse();

            var updated = coreService.getServer(userVisitPK, getForm);
            assertThat(updated.hasErrors()).isFalse();
            assertThat(updated.getExecutionResult().getResult().getServer().getSortOrder()).isEqualTo(25);

            var deleteForm = coreService.getDeleteServerForm();
            deleteForm.set(identifier, identifierValue);
            assertThat(coreService.deleteServer(userVisitPK, deleteForm).hasErrors()).isFalse();
            deleted = true;
            assertThat(coreService.getServer(userVisitPK, getForm).containsExecutionError(ExecutionErrors.UnknownServerName.name())).isTrue();
        } finally {
            if(!deleted) {
                var cleanupForm = coreService.getDeleteServerForm();
                cleanupForm.setServerName(serverName);
                coreService.deleteServer(userVisitPK, cleanupForm);
            }
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

}
