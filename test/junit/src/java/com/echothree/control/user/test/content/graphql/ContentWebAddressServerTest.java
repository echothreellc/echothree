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

package com.echothree.control.user.test.content.graphql;

import com.echothree.control.user.authentication.common.AuthenticationUtil;
import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.data.content.common.ContentWebAddressServerConstants;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ContentWebAddressServerTest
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

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void publicAddressDoesNotGrantMappingAccess(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    contentWebAddress(contentWebAddressName: "localhost") {
                        contentWebAddressName
                        contentWebAddressServers { totalCount edges { node { server { serverName } } } }
                    }
                    contentWebAddressServer(contentWebAddressName: "localhost", serverName: "localhost") {
                        server { serverName }
                    }
                    byServer: contentWebAddressServers(serverName: "localhost") { totalCount }
                    contentWebAddressServers(contentWebAddressName: "localhost") {
                        totalCount edges { node { server { serverName } } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.contentWebAddress.contentWebAddressName")).isEqualTo("localhost");
        assertThat(getMap(body, "data.contentWebAddressServer")).isNull();
        assertThat(getLong(body, "data.byServer.totalCount")).isZero();
        assertThat(getLong(body, "data.contentWebAddressServers.totalCount")).isZero();
        assertThat(getList(body, "data.contentWebAddressServers.edges")).isEmpty();
        assertThat(getMap(body, "data.contentWebAddress.contentWebAddressServers"))
                .isEqualTo(getMap(body, "data.contentWebAddressServers"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void mappingRequiresBothHostnames(boolean readOnly)
            throws Exception {
        login();

        var body = query(readOnly, """
                query {
                    exact: contentWebAddressServer(contentWebAddressName: "localhost", serverName: "localhost") {
                        contentWebAddress { contentWebAddressName }
                        server { serverName }
                    }
                    unknownAddress: contentWebAddressServer(contentWebAddressName: "missing.invalid", serverName: "localhost") {
                        server { serverName }
                    }
                    unknownServer: contentWebAddressServer(contentWebAddressName: "localhost", serverName: "missing.invalid") {
                        server { serverName }
                    }
                    missing: contentWebAddressServer(contentWebAddressName: "localhost", serverName: "127.0.0.1") {
                        server { serverName }
                    }
                    invalid: contentWebAddressServer(contentWebAddressName: "bad host", serverName: "localhost") {
                        server { serverName }
                    }
                    neither: contentWebAddressServers { totalCount }
                    both: contentWebAddressServers(contentWebAddressName: "localhost", serverName: "localhost") { totalCount }
                    unknownServerList: contentWebAddressServers(serverName: "missing.invalid") { totalCount }
                    unknownList: contentWebAddressServers(contentWebAddressName: "missing.invalid") { totalCount }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getString(body, "data.exact.contentWebAddress.contentWebAddressName")).isEqualTo("localhost");
        assertThat(getString(body, "data.exact.server.serverName")).isEqualTo("localhost");
        for(var field : List.of("unknownAddress", "unknownServer", "missing", "invalid")) {
            assertThat(getMap(body, "data." + field)).as(field).isNull();
        }
        for(var field : List.of("neither", "both", "unknownServerList", "unknownList")) {
            assertThat(getLong(body, "data." + field + ".totalCount")).as(field).isZero();
        }
        assertThat(query(readOnly, """
                query { contentWebAddressServer(contentWebAddressName: "localhost") { server { serverName } } }
                """)).containsKey("errors");
        assertThat(query(readOnly, """
                query { contentWebAddressServer(contentWebAddressName: "localhost", serverName: "localhost") { id } }
                """)).containsKey("errors");
    }

    private void createAddress(UserVisitPK userVisitPK, String contentWebAddressName)
            throws Exception {
        var contentService = ContentUtil.getHome();
        var form = contentService.getCreateContentWebAddressForm();
        form.setContentWebAddressName(contentWebAddressName);
        form.setContentCollectionName("ExampleContentCollection");
        assertThat(contentService.createContentWebAddress(userVisitPK, form).hasErrors()).isFalse();
    }

    private void deleteAddress(UserVisitPK userVisitPK, String contentWebAddressName)
            throws Exception {
        var contentService = ContentUtil.getHome();
        var form = contentService.getDeleteContentWebAddressForm();
        form.setContentWebAddressName(contentWebAddressName);
        assertThat(contentService.deleteContentWebAddress(userVisitPK, form).hasErrors()).isFalse();
    }

    private void createMapping(UserVisitPK userVisitPK, String contentWebAddressName, String serverName)
            throws Exception {
        var contentService = ContentUtil.getHome();
        var form = contentService.getCreateContentWebAddressServerForm();
        form.setContentWebAddressName(contentWebAddressName);
        form.setServerName(serverName);
        assertThat(contentService.createContentWebAddressServer(userVisitPK, form).hasErrors()).isFalse();
    }

    private Map<String, Object> page(boolean readOnly, String contentWebAddressName, String cursor)
            throws Exception {
        var after = cursor == null ? "" : ", after: \"%s\"".formatted(cursor);
        var body = query(readOnly, """
                query {
                    root: contentWebAddressServers(contentWebAddressName: "%1$s", first: 1%2$s) {
                        totalCount edges { cursor node { server { serverName } contentWebAddress { contentWebAddressName } } }
                    }
                    address: contentWebAddress(contentWebAddressName: "%1$s") {
                        nested: contentWebAddressServers(first: 1%2$s) {
                            totalCount edges { cursor node { server { serverName } contentWebAddress { contentWebAddressName } } }
                        }
                        contentWebAddressCorsPolicies { totalCount }
                    }
                }
                """.formatted(contentWebAddressName, after));
        assertThat(body).doesNotContainKey("errors");
        assertThat(getLong(body, "data.address.contentWebAddressCorsPolicies.totalCount")).isZero();
        var root = getMap(body, "data.root");
        assertThat(getMap(body, "data.address.nested")).isEqualTo(root);
        for(var edge : getList(root, "edges")) {
            assertThat(getString(edge, "node.contentWebAddress.contentWebAddressName")).isEqualTo(contentWebAddressName);
        }

        return root;
    }

    private Map<String, Object> serverPage(boolean readOnly, String serverName, String cursor)
            throws Exception {
        var after = cursor == null ? "" : ", after: \"%s\"".formatted(cursor);
        var body = query(readOnly, """
                query {
                    root: contentWebAddressServers(serverName: "%1$s", first: 1%2$s) {
                        totalCount edges { cursor node { server { serverName } contentWebAddress { contentWebAddressName } } }
                    }
                    server(serverName: "%1$s") {
                        nested: contentWebAddressServers(first: 1%2$s) {
                            totalCount edges { cursor node { server { serverName } contentWebAddress { contentWebAddressName } } }
                        }
                    }
                }
                """.formatted(serverName, after));
        assertThat(body).doesNotContainKey("errors");
        var root = getMap(body, "data.root");
        assertThat(getMap(body, "data.server.nested")).isEqualTo(root);
        for(var edge : getList(root, "edges")) {
            assertThat(getString(edge, "node.server.serverName")).isEqualTo(serverName);
        }

        return root;
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void activeMappingsAreScopedAndPagedIndependentlyOfCors(boolean readOnly)
            throws Exception {
        login();

        var contentService = ContentUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var contentWebAddressName = "test-" + UUID.randomUUID().toString().substring(0, 12) + ".invalid";

        try {
            createAddress(userVisitPK, contentWebAddressName);
            try {
                var listForm = contentService.getGetContentWebAddressServersForm();
                listForm.setContentWebAddressName(contentWebAddressName);
                var empty = contentService.getContentWebAddressServers(userVisitPK, listForm);
                assertThat(empty.hasErrors()).isFalse();
                var emptyResult = empty.getExecutionResult().getResult();
                assertThat(emptyResult.getContentWebAddress().getContentWebAddressName()).isEqualTo(contentWebAddressName);
                assertThat(emptyResult.getContentWebAddressServers()).isEmpty();
                assertThat(getList(page(readOnly, contentWebAddressName, null), "edges")).isEmpty();

                createMapping(userVisitPK, contentWebAddressName, "localhost");
                createMapping(userVisitPK, contentWebAddressName, "127.0.0.1");
                var first = page(readOnly, contentWebAddressName, null);
                assertThat(getLong(first, "totalCount")).isEqualTo(2);
                var edges = getList(first, "edges");
                assertThat(edges).hasSize(1);
                assertThat(getString(edges.getFirst(), "node.server.serverName")).isEqualTo("127.0.0.1");
                var next = page(readOnly, contentWebAddressName, getString(edges.getFirst(), "cursor"));
                assertThat(getLong(next, "totalCount")).isEqualTo(2);
                assertThat(getList(next, "edges")).hasSize(1);
                assertThat(getString(getList(next, "edges").getFirst(), "node.server.serverName")).isEqualTo("localhost");

                listForm.setLimits(Map.of(ContentWebAddressServerConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
                var limited = contentService.getContentWebAddressServers(userVisitPK, listForm);
                assertThat(limited.hasErrors()).isFalse();
                var result = limited.getExecutionResult().getResult();
                assertThat(result.getContentWebAddressServerCount()).isEqualTo(2L);
                assertThat(result.getContentWebAddressServers()).hasSize(1);
                assertThat(result.getContentWebAddressServers().getFirst().getServerName()).isEqualTo("localhost");
            } finally {
                deleteAddress(userVisitPK, contentWebAddressName);
            }

            createAddress(userVisitPK, contentWebAddressName);
            try {
                assertThat(getLong(page(readOnly, contentWebAddressName, null), "totalCount")).isZero();
                var form = contentService.getGetContentWebAddressServerForm();
                form.setContentWebAddressName(contentWebAddressName);
                form.setServerName("localhost");
                assertThat(contentService.getContentWebAddressServer(userVisitPK, form)
                        .containsExecutionError(ExecutionErrors.UnknownContentWebAddressServer.name())).isTrue();
                createMapping(userVisitPK, contentWebAddressName, "localhost");
                var found = contentService.getContentWebAddressServer(userVisitPK, form);
                assertThat(found.hasErrors()).isFalse();
                var mapping = found.getExecutionResult().getResult().getContentWebAddressServer();
                assertThat(mapping.getContentWebAddressName()).isEqualTo(contentWebAddressName);
                assertThat(mapping.getServerName()).isEqualTo("localhost");
                assertThat(getLong(page(readOnly, contentWebAddressName, null), "totalCount")).isOne();
            } finally {
                deleteAddress(userVisitPK, contentWebAddressName);
            }
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serverFilterReturnsOnlyActiveAddressesInNameOrder(boolean readOnly)
            throws Exception {
        login();

        var contentService = ContentUtil.getHome();
        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var serverName = "server-" + UUID.randomUUID().toString().substring(0, 12) + ".invalid";
        var firstAddress = "a." + serverName;
        var secondAddress = "b." + serverName;
        var createForm = coreService.getCreateServerForm();
        createForm.setServerName(serverName);
        createForm.setIsDefault("false");
        createForm.setSortOrder("10");

        try {
            assertThat(coreService.createServer(userVisitPK, createForm).hasErrors()).isFalse();
            try {
                var form = contentService.getGetContentWebAddressServersForm();
                assertThat(contentService.getContentWebAddressServers(userVisitPK, form)
                        .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
                form.setServerName(serverName);
                var empty = contentService.getContentWebAddressServers(userVisitPK, form);
                assertThat(empty.hasErrors()).isFalse();
                var emptyResult = empty.getExecutionResult().getResult();
                assertThat(emptyResult.getServer().getServerName()).isEqualTo(serverName);
                assertThat(emptyResult.getContentWebAddress()).isNull();
                assertThat(emptyResult.getContentWebAddressServers()).isEmpty();
                assertThat(getList(serverPage(readOnly, serverName, null), "edges")).isEmpty();

                createAddress(userVisitPK, secondAddress);
                try {
                    createMapping(userVisitPK, secondAddress, serverName);
                    createAddress(userVisitPK, firstAddress);
                    try {
                        createMapping(userVisitPK, firstAddress, serverName);
                        createMapping(userVisitPK, firstAddress, "localhost");
                        var first = serverPage(readOnly, serverName, null);
                        assertThat(getLong(first, "totalCount")).isEqualTo(2);
                        var edges = getList(first, "edges");
                        assertThat(edges).hasSize(1);
                        assertThat(getString(edges.getFirst(), "node.contentWebAddress.contentWebAddressName")).isEqualTo(firstAddress);
                        var next = serverPage(readOnly, serverName, getString(edges.getFirst(), "cursor"));
                        assertThat(getLong(next, "totalCount")).isEqualTo(2);
                        var nextEdges = getList(next, "edges");
                        assertThat(nextEdges).hasSize(1);
                        assertThat(getString(nextEdges.getFirst(), "node.contentWebAddress.contentWebAddressName")).isEqualTo(secondAddress);

                        form.setLimits(Map.of(ContentWebAddressServerConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
                        var limited = contentService.getContentWebAddressServers(userVisitPK, form);
                        assertThat(limited.hasErrors()).isFalse();
                        var result = limited.getExecutionResult().getResult();
                        assertThat(result.getServer().getServerName()).isEqualTo(serverName);
                        assertThat(result.getContentWebAddressServerCount()).isEqualTo(2L);
                        assertThat(result.getContentWebAddressServers()).hasSize(1);
                        assertThat(result.getContentWebAddressServers().getFirst().getContentWebAddressName()).isEqualTo(secondAddress);

                        form.setContentWebAddressName(firstAddress);
                        assertThat(contentService.getContentWebAddressServers(userVisitPK, form)
                                .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
                    } finally {
                        deleteAddress(userVisitPK, firstAddress);
                    }
                    assertThat(getLong(serverPage(readOnly, serverName, null), "totalCount")).isOne();
                } finally {
                    deleteAddress(userVisitPK, secondAddress);
                }
            } finally {
                var deleteForm = coreService.getDeleteServerForm();
                deleteForm.setServerName(serverName);
                assertThat(coreService.deleteServer(userVisitPK, deleteForm).hasErrors()).isFalse();
            }
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }


    private Map<String, Object> mutateMapping(String action, String contentWebAddressName, String serverName) throws Exception {
        var clientMutationId = UUID.randomUUID().toString();
        var response = executeUsingPost("""
                mutation {
                    result: %sContentWebAddressServer(input: {
                        contentWebAddressName: "%s"
                        serverName: "%s"
                        clientMutationId: "%s"
                    }) {
                        clientMutationId
                        commandResult {
                            hasErrors
                            hasValidationErrors
                            hasSecurityMessages
                            executionErrors { key }
                        }
                    }
                }
                """.formatted(action, contentWebAddressName, serverName, clientMutationId));
        assertThat(response).doesNotContainKey("errors");
        var result = getMap(response, "data.result");
        assertThat(getString(result, "clientMutationId")).isEqualTo(clientMutationId);
        return getMap(result, "commandResult");
    }

    @Test
    public void anonymousUsersCannotCreateOrDeleteMappings() throws Exception {
        for(var action : List.of("create", "delete")) {
            var result = mutateMapping(action, "localhost", "localhost");
            assertThat(getBoolean(result, "hasSecurityMessages")).isTrue();
            assertThat(getBoolean(result, "hasErrors")).isTrue();
        }
    }

    private void assertMappingError(String action, String contentWebAddressName, String serverName, ExecutionErrors expected)
            throws Exception {
        var result = mutateMapping(action, contentWebAddressName, serverName);
        assertThat(getBoolean(result, "hasErrors")).isTrue();
        assertThat(getList(result, "executionErrors")).extracting(error -> error.get("key")).contains(expected.name());
    }

    @Test
    public void mappingMutationsValidateBothHostnamesAndReportUnknownParents() throws Exception {
        login();

        for(var action : List.of("create", "delete")) {
            assertThat(getBoolean(mutateMapping(action, "bad host!", "localhost"), "hasValidationErrors")).isTrue();
            assertThat(getBoolean(mutateMapping(action, "localhost", "bad host!"), "hasValidationErrors")).isTrue();
            assertMappingError(action, "missing-626.invalid", "localhost", ExecutionErrors.UnknownContentWebAddressName);
            assertMappingError(action, "localhost", "missing-626.invalid", ExecutionErrors.UnknownServerName);
        }
    }

    private Map<String, Object> readMappingState(String address, String unrelatedAddress, String server) throws Exception {
        var response = executeUsingGet("""
                query {
                    address: contentWebAddress(contentWebAddressName: "%1$s") {
                        id
                        contentWebAddressServers { totalCount edges { node { server { serverName } } } }
                    }
                    server(serverName: "%3$s") { id }
                    mapping: contentWebAddressServer(contentWebAddressName: "%1$s", serverName: "%3$s") {
                        contentWebAddress { id }
                        server { id }
                    }
                    byServer: contentWebAddressServers(serverName: "%3$s") {
                        totalCount
                        edges { node { contentWebAddress { contentWebAddressName } } }
                    }
                    unrelated: contentWebAddressServer(contentWebAddressName: "%2$s", serverName: "%3$s") {
                        contentWebAddress { id }
                        server { id }
                    }
                    cors: contentWebAddressCorsPolicy(contentWebAddressName: "%1$s", serviceName: "HTTPS") {
                        id
                        service { id serviceName }
                    }
                }
                """.formatted(address, unrelatedAddress, server));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data");
    }

    @Test
    public void createDeleteAndRecreatePreserveParentsUnrelatedMappingsAndCors() throws Exception {
        login();
        var content = ContentUtil.getHome();
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var userVisitPK = authentication.getDataLoaderUserVisit();
        var suffix = UUID.randomUUID().toString().substring(0, 8);
        var address = "address-" + suffix + ".invalid";
        var unrelatedAddress = "other-" + suffix + ".invalid";
        var server = "backend-" + suffix + ".invalid";
        var addresses = new ArrayList<String>();
        boolean serverCreated = false;

        try {
            createAddress(userVisitPK, address);
            addresses.add(address);
            createAddress(userVisitPK, unrelatedAddress);
            addresses.add(unrelatedAddress);

            var createServer = core.getCreateServerForm();
            createServer.setServerName(server);
            createServer.setIsDefault("false");
            createServer.setSortOrder("20");
            assertThat(core.createServer(userVisitPK, createServer).hasErrors()).isFalse();
            serverCreated = true;

            createMapping(userVisitPK, address, "localhost");
            createMapping(userVisitPK, unrelatedAddress, server);

            var corsForm = content.getCreateContentWebAddressCorsPolicyForm();
            corsForm.setContentWebAddressName(address);
            corsForm.setServiceName("HTTPS");
            assertThat(content.createContentWebAddressCorsPolicy(userVisitPK, corsForm).hasErrors()).isFalse();

            var initial = readMappingState(address, unrelatedAddress, server);
            assertThat(getMap(initial, "mapping")).isNull();
            assertThat(getLong(initial, "address.contentWebAddressServers.totalCount")).isEqualTo(1);
            assertThat(getLong(initial, "byServer.totalCount")).isEqualTo(1);
            assertThat(getString(initial, "cors.service.serviceName")).isEqualTo("HTTPS");
            var corsId = getString(initial, "cors.id");
            assertThat(corsId).isNotBlank();

            assertThat(getBoolean(mutateMapping("create", address, server), "hasErrors")).isFalse();
            assertMappingError("create", address, server, ExecutionErrors.DuplicateContentWebAddressServer);
            var created = readMappingState(address, unrelatedAddress, server);
            assertThat(getString(created, "mapping.contentWebAddress.id")).isEqualTo(getString(initial, "address.id"));
            assertThat(getString(created, "mapping.server.id")).isEqualTo(getString(initial, "server.id"));
            assertThat(getLong(created, "address.contentWebAddressServers.totalCount")).isEqualTo(2);
            assertThat(getLong(created, "byServer.totalCount")).isEqualTo(2);
            assertThat(getString(created, "cors.id")).isEqualTo(corsId);

            assertThat(getBoolean(mutateMapping("delete", address, server), "hasErrors")).isFalse();
            assertMappingError("delete", address, server, ExecutionErrors.UnknownContentWebAddressServer);
            assertThat(readMappingState(address, unrelatedAddress, server)).isEqualTo(initial);

            assertThat(getBoolean(mutateMapping("create", address, server), "hasErrors")).isFalse();
            assertThat(readMappingState(address, unrelatedAddress, server)).isEqualTo(created);
        } finally {
            try {
                for(var name : addresses) {
                    deleteAddress(userVisitPK, name);
                }
                if(serverCreated) {
                    var deleteServer = core.getDeleteServerForm();
                    deleteServer.setServerName(server);
                    assertThat(core.deleteServer(userVisitPK, deleteServer).hasErrors()).isFalse();
                }
            } finally {
                authentication.invalidateUserVisit(userVisitPK);
            }
        }
    }

}
