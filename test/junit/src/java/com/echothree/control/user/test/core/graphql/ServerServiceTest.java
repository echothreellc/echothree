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
import com.echothree.control.user.core.server.command.GetProtocolCommand;
import com.echothree.control.user.core.server.command.GetServerCommand;
import com.echothree.control.user.core.server.command.GetServerServicesCommand;
import com.echothree.control.user.core.server.command.GetServiceCommand;
import com.echothree.control.user.scale.common.ScaleUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.server.graphql.ServerObject;
import com.echothree.model.control.core.server.graphql.ServerServiceObject;
import com.echothree.model.control.core.server.graphql.ServiceObject;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.GraphQlExecutionContext;
import com.echothree.model.data.core.common.ServerServiceConstants;
import com.echothree.model.data.core.common.pk.ServerPK;
import com.echothree.model.data.core.common.pk.ServicePK;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.value.ServerValue;
import com.echothree.model.data.core.server.value.ServiceValue;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.form.BaseForm;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import com.echothree.util.server.control.GraphQlSecurityCommand;
import com.echothree.util.server.persistence.EntityPermission;
import graphql.GraphQLContext;
import graphql.schema.DataFetchingEnvironmentImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ServerServiceTest
        extends GraphQlTestCase {

    private void login() throws Exception {
        var response = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(response, "data.employeeLogin.commandResult.hasErrors")).isFalse();
    }

    private Map<String, Object> query(boolean readOnly, String query) throws Exception {
        return readOnly ? executeUsingGet(query) : executeUsingPost(query);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void exactLookupValidatesBothNamesAndUsesCommandSecurity(boolean readOnly) throws Exception {
        var query = """
                query {
                    exact: serverService(serverName: "localhost", serviceName: "HTTPS") {
                        server { id serverName }
                        service { id serviceName protocol { protocolName } }
                    }
                    list: serverServices(serverName: "localhost") { totalCount edges { node { service { serviceName } } } }
                    unknownServer: serverService(serverName: "missing-2547.invalid", serviceName: "HTTPS") { server { serverName } }
                    unknownService: serverService(serverName: "localhost", serviceName: "MISSING2547") { service { serviceName } }
                    invalidServer: serverService(serverName: "bad host!", serviceName: "HTTPS") { server { serverName } }
                    invalidService: serverService(serverName: "localhost", serviceName: "bad service!") { service { serviceName } }
                    neither: serverServices { totalCount }
                    both: serverServices(serverName: "localhost", serviceName: "HTTPS") { totalCount }
                    type: __type(name: "ServerService") { fields { name } }
                }
                """;
        var denied = query(readOnly, query);
        assertThat(denied).doesNotContainKey("errors");
        assertThat(getMap(denied, "data.exact")).isNull();
        assertThat(getLong(denied, "data.list.totalCount")).isZero();
        assertThat(getList(denied, "data.list.edges")).isEmpty();

        login();
        var allowed = query(readOnly, query);
        assertThat(allowed).doesNotContainKey("errors");
        assertThat(getString(allowed, "data.exact.server.serverName")).isEqualTo("localhost");
        assertThat(getString(allowed, "data.exact.service.serviceName")).isEqualTo("HTTPS");
        assertThat(getString(allowed, "data.exact.service.protocol.protocolName")).isEqualTo("TCP");
        assertThat(getString(allowed, "data.exact.server.id")).isNotBlank();
        assertThat(getString(allowed, "data.exact.service.id")).isNotBlank();
        assertThat(getList(allowed, "data.type.fields")).extracting(field -> field.get("name"))
                .containsExactlyInAnyOrder("server", "service");
        for(var alias : List.of("unknownServer", "unknownService", "invalidServer", "invalidService")) {
            assertThat(getMap(allowed, "data." + alias)).isNull();
        }
        assertThat(getLong(allowed, "data.neither.totalCount")).isZero();
        assertThat(getLong(allowed, "data.both.totalCount")).isZero();

        for(var argument : List.of("serverName: \"localhost\"", "serviceName: \"HTTPS\"")) {
            var missing = query(readOnly, "query { serverService(" + argument + ") { server { serverName } } }");
            assertThat(getList(missing, "errors")).isNotEmpty();
        }
    }

    @Test
    public void nestedFieldsCheckTheirOwnCommandPermissions() {
        var commands = new ArrayList<Class<?>>();
        var context = new GraphQlExecutionContext(null, null, null, null) {
            @Override
            public <F extends BaseForm> boolean hasAccess(Class<? extends GraphQlSecurityCommand<F>> command) {
                commands.add(command);
                return false;
            }
        };
        var env = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
                .graphQLContext(GraphQLContext.newContext().of(BaseGraphQl.GRAPHQL_EXECUTION_CONTEXT, context).build())
                .build();
        var mapping = new ServerServiceObject(null);
        var server = new ServerObject(new Server(new ServerValue(new ServerPK(1L), null, null), EntityPermission.READ_ONLY));
        var service = new ServiceObject(new Service(new ServiceValue(new ServicePK(1L), null, null), EntityPermission.READ_ONLY));

        assertThat(mapping.getServer(env)).isNull();
        assertThat(mapping.getService(env)).isNull();
        assertThat(server.getServerServices(env).getTotalCount()).isZero();
        assertThat(service.getServerServices(env).getTotalCount()).isZero();
        assertThat(service.getProtocol(env)).isNull();
        assertThat(commands).containsExactly(GetServerCommand.class, GetServiceCommand.class, GetServerServicesCommand.class,
                GetServerServicesCommand.class, GetProtocolCommand.class);
    }

    private void createServer(UserVisitPK userVisitPK, String name, String sortOrder) throws Exception {
        var core = CoreUtil.getHome();
        var form = core.getCreateServerForm();
        form.setServerName(name);
        form.setSortOrder(sortOrder);
        form.setIsDefault("false");
        assertThat(core.createServer(userVisitPK, form).hasErrors()).isFalse();
    }

    private void createService(UserVisitPK userVisitPK, String name, String sortOrder) throws Exception {
        var core = CoreUtil.getHome();
        var form = core.getCreateServiceForm();
        form.setServiceName(name);
        form.setPort("12345");
        form.setProtocolName("TCP");
        form.setSortOrder(sortOrder);
        form.setIsDefault("false");
        assertThat(core.createService(userVisitPK, form).hasErrors()).isFalse();
    }

    private void createMapping(UserVisitPK userVisitPK, String serverName, String serviceName) throws Exception {
        var core = CoreUtil.getHome();
        var form = core.getCreateServerServiceForm();
        form.setServerName(serverName);
        form.setServiceName(serviceName);
        assertThat(core.createServerService(userVisitPK, form).hasErrors()).isFalse();
    }

    private Map<String, Object> mutateMapping(String action, String serverName, String serviceName) throws Exception {
        var mutation = action + "ServerService";
        var clientMutationId = UUID.randomUUID().toString();
        var response = executeUsingPost("""
                mutation {
                    %s(input: { serverName: "%s", serviceName: "%s", clientMutationId: "%s" }) {
                        clientMutationId
                        commandResult {
                            hasErrors
                            hasValidationErrors
                            hasSecurityMessages
                            executionErrors { key }
                        }
                    }
                }
                """.formatted(mutation, serverName, serviceName, clientMutationId));
        assertThat(response).doesNotContainKey("errors");
        assertThat(getString(response, "data." + mutation + ".clientMutationId")).isEqualTo(clientMutationId);
        return getMap(response, "data." + mutation + ".commandResult");
    }

    private void assertExecutionError(Map<String, Object> result, ExecutionErrors error) throws Exception {
        assertThat(getBoolean(result, "hasErrors")).isTrue();
        assertThat(getList(result, "executionErrors")).extracting(message -> message.get("key"))
                .containsExactly(error.name());
    }

    @Test
    public void mutationsRejectAnonymousVisitors() throws Exception {
        for(var action : List.of("create", "delete")) {
            var result = mutateMapping(action, "localhost", "HTTPS");
            assertThat(getBoolean(result, "hasErrors")).isTrue();
            assertThat(getBoolean(result, "hasSecurityMessages")).isTrue();
        }
    }

    @Test
    public void mutationsValidateBothNamesAndRequireExistingParents() throws Exception {
        login();
        for(var action : List.of("create", "delete")) {
            assertThat(getBoolean(mutateMapping(action, "bad host!", "HTTPS"), "hasValidationErrors")).isTrue();
            assertThat(getBoolean(mutateMapping(action, "localhost", "bad service!"), "hasValidationErrors")).isTrue();
            assertExecutionError(mutateMapping(action, "missing-2550.invalid", "HTTPS"), ExecutionErrors.UnknownServerName);
            assertExecutionError(mutateMapping(action, "localhost", "MISSING2550"), ExecutionErrors.UnknownServiceName);
        }
    }

    private Map<String, Object> getMutationState(String serverName) throws Exception {
        var response = executeUsingGet("""
                query {
                    server(serverName: "%1$s") { id serverName }
                    service(serviceName: "HTTPS") { id serviceName }
                    target: serverService(serverName: "%1$s", serviceName: "HTTPS") { ...Mapping }
                    unrelated: serverService(serverName: "%1$s", serviceName: "HTTP") { ...Mapping }
                }
                fragment Mapping on ServerService {
                    server { id serverName }
                    service { id serviceName }
                }
                """.formatted(serverName));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data");
    }

    @Test
    public void mutationsPreserveParentsAndUnrelatedMappingsAndCascadeToScales() throws Exception {
        login();
        var core = CoreUtil.getHome();
        var scale = ScaleUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var userVisitPK = authentication.getDataLoaderUserVisit();
        var suffix = UUID.randomUUID().toString().substring(0, 8);
        var serverName = "mapping-" + suffix + ".example.com";
        var scaleName = "TEST_SCALE_" + suffix.toUpperCase(Locale.ROOT);

        try {
            createServer(userVisitPK, serverName, "20");
            try {
                createMapping(userVisitPK, serverName, "HTTP");
                var before = getMutationState(serverName);
                assertThat(getString(before, "server.id")).isNotBlank();
                assertThat(getString(before, "service.id")).isNotBlank();
                assertThat(getMap(before, "unrelated")).isNotNull();
                assertThat(getMap(before, "target")).isNull();
                assertExecutionError(mutateMapping("delete", serverName, "HTTPS"), ExecutionErrors.UnknownServerService);

                assertThat(getBoolean(mutateMapping("create", serverName, "HTTPS"), "hasErrors")).isFalse();
                var created = getMutationState(serverName);
                assertThat(getMap(created, "target.server")).isEqualTo(getMap(before, "server"));
                assertThat(getMap(created, "target.service")).isEqualTo(getMap(before, "service"));
                assertExecutionError(mutateMapping("create", serverName, "HTTPS"), ExecutionErrors.DuplicateServerService);

                var createScale = scale.getCreateScaleForm();
                createScale.setScaleName(scaleName);
                createScale.setScaleTypeName("TEST");
                createScale.setServerName(serverName);
                createScale.setServiceName("HTTPS");
                createScale.setIsDefault("false");
                createScale.setSortOrder("20");
                assertThat(scale.createScale(userVisitPK, createScale).hasErrors()).isFalse();
                var getScale = scale.getGetScaleForm();
                getScale.setScaleName(scaleName);
                assertThat(scale.getScale(userVisitPK, getScale).hasErrors()).isFalse();

                assertThat(getBoolean(mutateMapping("delete", serverName, "HTTPS"), "hasErrors")).isFalse();
                assertThat(getMutationState(serverName)).isEqualTo(before);
                assertThat(scale.getScale(userVisitPK, getScale)
                        .containsExecutionError(ExecutionErrors.UnknownScaleName.name())).isTrue();

                assertThat(getBoolean(mutateMapping("create", serverName, "HTTPS"), "hasErrors")).isFalse();
                assertThat(getMutationState(serverName)).isEqualTo(created);
            } finally {
                var delete = core.getDeleteServerForm();
                delete.setServerName(serverName);
                assertThat(core.deleteServer(userVisitPK, delete).hasErrors()).isFalse();
            }
        } finally {
            authentication.invalidateUserVisit(userVisitPK);
        }
    }

    private Map<String, Object> page(boolean readOnly, String parentField, String parentName, String pagination) throws Exception {
        var data = query(readOnly, """
                query {
                    root: serverServices(%1$sName: "%2$s"%3$s) { ...MappingPage }
                    parent: %1$s(%1$sName: "%2$s") { serverServices%4$s { ...MappingPage } }
                }
                fragment MappingPage on ServerServiceConnection {
                    totalCount
                    edges {
                        cursor
                        node { server { serverName } service { serviceName } }
                    }
                }
                """.formatted(parentField, parentName, pagination.isEmpty() ? "" : ", " + pagination,
                pagination.isEmpty() ? "" : "(" + pagination + ")"));
        assertThat(data).doesNotContainKey("errors");
        var rootPage = getMap(data, "data.root");
        assertThat(getMap(data, "data.parent.serverServices")).isEqualTo(rootPage);
        return rootPage;
    }

    private void assertTwoPages(boolean readOnly, String parentField, String parentName, String otherField,
            String firstName, String secondName) throws Exception {
        var first = page(readOnly, parentField, parentName, "first: 1");
        assertThat(getLong(first, "totalCount")).isEqualTo(2);
        var firstEdges = getList(first, "edges");
        assertThat(firstEdges).hasSize(1);
        assertThat(getString(firstEdges.getFirst(), "node." + otherField + "." + otherField + "Name")).isEqualTo(firstName);
        var second = page(readOnly, parentField, parentName, "first: 1, after: \"%s\"".formatted(getString(firstEdges.getFirst(), "cursor")));
        assertThat(getLong(second, "totalCount")).isEqualTo(2);
        var secondEdges = getList(second, "edges");
        assertThat(secondEdges).hasSize(1);
        assertThat(getString(secondEdges.getFirst(), "node." + otherField + "." + otherField + "Name")).isEqualTo(secondName);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void activeMappingsAreScopedAndPagedInBothDirections(boolean readOnly) throws Exception {
        login();
        var core = CoreUtil.getHome();
        var authentication = AuthenticationUtil.getHome();
        var userVisitPK = authentication.getDataLoaderUserVisit();
        var suffix = UUID.randomUUID().toString().substring(0, 8);
        var firstServer = "z-" + suffix + ".example.com";
        var secondServer = "a-" + suffix + ".example.com";
        var firstService = "Z" + suffix.toUpperCase(Locale.ROOT);
        var secondService = "A" + suffix.toUpperCase(Locale.ROOT);
        var servers = new ArrayList<String>();
        var services = new ArrayList<String>();

        try {
            createServer(userVisitPK, firstServer, "10");
            servers.add(firstServer);
            createServer(userVisitPK, secondServer, "20");
            servers.add(secondServer);
            createService(userVisitPK, firstService, "10");
            services.add(firstService);
            createService(userVisitPK, secondService, "20");
            services.add(secondService);

            assertThat(getLong(page(readOnly, "server", firstServer, ""), "totalCount")).isZero();
            assertThat(getLong(page(readOnly, "service", firstService, ""), "totalCount")).isZero();

            var byServer = core.getGetServerServicesForm();
            byServer.setServerName(firstServer);
            byServer.setLimits(Map.of(ServerServiceConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var byService = core.getGetServerServicesForm();
            byService.setServiceName(firstService);
            byService.setLimits(Map.of(ServerServiceConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var emptyServer = core.getServerServices(userVisitPK, byServer);
            var emptyService = core.getServerServices(userVisitPK, byService);
            assertThat(emptyServer.hasErrors()).isFalse();
            assertThat(emptyService.hasErrors()).isFalse();
            assertThat(emptyServer.getExecutionResult().getResult().getServer().getServerName()).isEqualTo(firstServer);
            assertThat(emptyService.getExecutionResult().getResult().getService().getServiceName()).isEqualTo(firstService);
            for(var result : List.of(emptyServer, emptyService)) {
                assertThat(result.getExecutionResult().getResult().getServerServices()).isEmpty();
                assertThat(result.getExecutionResult().getResult().getServerServicesCount()).isZero();
            }

            var exact = core.getGetServerServiceForm();
            exact.setServerName(firstServer);
            exact.setServiceName(firstService);
            assertThat(core.getServerService(userVisitPK, exact)
                    .containsExecutionError(ExecutionErrors.UnknownServerService.name())).isTrue();
            exact.setServerName("missing-2547.invalid");
            assertThat(core.getServerService(userVisitPK, exact)
                    .containsExecutionError(ExecutionErrors.UnknownServerName.name())).isTrue();
            exact.setServerName(firstServer);
            exact.setServiceName("MISSING2547");
            assertThat(core.getServerService(userVisitPK, exact)
                    .containsExecutionError(ExecutionErrors.UnknownServiceName.name())).isTrue();
            exact.setServiceName(firstService);
            createMapping(userVisitPK, firstServer, secondService);
            createMapping(userVisitPK, secondServer, firstService);
            createMapping(userVisitPK, firstServer, firstService);
            assertThat(core.getServerService(userVisitPK, exact).hasErrors()).isFalse();

            assertTwoPages(readOnly, "server", firstServer, "service", firstService, secondService);
            assertTwoPages(readOnly, "service", firstService, "server", firstServer, secondServer);
            assertThat(getLong(page(readOnly, "server", secondServer, ""), "totalCount")).isEqualTo(1);
            assertThat(getLong(page(readOnly, "service", secondService, ""), "totalCount")).isEqualTo(1);

            for(var form : List.of(byServer, byService)) {
                var response = core.getServerServices(userVisitPK, form);
                assertThat(response.hasErrors()).isFalse();
                var result = response.getExecutionResult().getResult();
                assertThat(result.getServerServicesCount()).isEqualTo(2);
                assertThat(result.getServerServices()).hasSize(1);
                var mapping = result.getServerServices().getFirst();
                assertThat(mapping.getServer().getServerName()).isEqualTo(firstServer);
                assertThat(mapping.getService().getServiceName()).isEqualTo(firstService);
            }
            var invalid = core.getGetServerServicesForm();
            assertThat(core.getServerServices(userVisitPK, invalid)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            invalid.setServerName(firstServer);
            invalid.setServiceName(firstService);
            assertThat(core.getServerServices(userVisitPK, invalid)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            var delete = core.getDeleteServerServiceForm();
            delete.setServerName(firstServer);
            delete.setServiceName(firstService);
            assertThat(core.deleteServerService(userVisitPK, delete).hasErrors()).isFalse();
            assertThat(core.getServerService(userVisitPK, exact)
                    .containsExecutionError(ExecutionErrors.UnknownServerService.name())).isTrue();
            assertThat(getLong(page(readOnly, "server", firstServer, ""), "totalCount")).isEqualTo(1);
            assertThat(getLong(page(readOnly, "service", firstService, ""), "totalCount")).isEqualTo(1);
            createMapping(userVisitPK, firstServer, firstService);
            assertTwoPages(readOnly, "server", firstServer, "service", firstService, secondService);
            assertTwoPages(readOnly, "service", firstService, "server", firstServer, secondServer);
        } finally {
            try {
                for(var name : servers) {
                    var delete = core.getDeleteServerForm();
                    delete.setServerName(name);
                    assertThat(core.deleteServer(userVisitPK, delete).hasErrors()).isFalse();
                }
                for(var name : services) {
                    var delete = core.getDeleteServiceForm();
                    delete.setServiceName(name);
                    assertThat(core.deleteService(userVisitPK, delete).hasErrors()).isFalse();
                }
            } finally {
                authentication.invalidateUserVisit(userVisitPK);
            }
        }
    }

}
