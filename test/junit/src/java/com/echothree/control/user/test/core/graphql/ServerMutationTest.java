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
import com.echothree.control.user.communication.common.CommunicationUtil;
import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.communication.common.CommunicationOptions;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ServerMutationTest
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
        setPreferredLanguage("en");
    }

    private Map<String, Object> mutate(String name, String input) throws Exception {
        var clientMutationId = UUID.randomUUID().toString();
        var response = executeUsingPost("""
                mutation {
                    result: %s(input: { %s, clientMutationId: "%s" }) {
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
                """.formatted(name, input, clientMutationId, name.equals("createServer") || name.equals("editServer") ? "id" : ""));
        assertThat(response).doesNotContainKey("errors");
        var result = getMap(response, "data.result");
        assertThat(getString(result, "clientMutationId")).isEqualTo(clientMutationId);
        return result;
    }

    private Map<String, Object> succeeds(String name, String input) throws Exception {
        var result = mutate(name, input);
        assertThat(getBoolean(result, "commandResult.hasErrors")).isFalse();
        return result;
    }

    private void assertExecutionError(Map<String, Object> payload, String errorName) throws Exception {
        assertThat(getList(payload, "commandResult.executionErrors")).extracting(error -> error.get("key")).contains(errorName);
    }

    private String newServerName() {
        return "test-" + UUID.randomUUID().toString().substring(0, 12) + ".invalid";
    }

    private String createInput(String serverName) {
        return "serverName: \"%s\", isDefault: \"false\", sortOrder: \"20\"".formatted(serverName);
    }

    private Map<String, Object> getServer(String input) throws Exception {
        var response = executeUsingGet("""
                query {
                    server(%s) { id serverName isDefault sortOrder description }
                }
                """.formatted(input));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.server");
    }

    @Test
    public void anonymousUsersCannotRunServerMutations() throws Exception {
        for(var operation : Map.of(
                "createServer", createInput("unauthorized.invalid"),
                "editServer", "originalServerName: \"localhost\", sortOrder: \"0\"",
                "deleteServer", "serverName: \"localhost\"",
                "createServerDescription", "serverName: \"localhost\", languageIsoName: \"fr\", description: \"Example\"",
                "editServerDescription", "serverName: \"localhost\", languageIsoName: \"en\", description: \"Example\"",
                "deleteServerDescription", "serverName: \"localhost\", languageIsoName: \"en\"").entrySet()) {
            var result = mutate(operation.getKey(), operation.getValue());
            assertThat(getBoolean(result, "commandResult.hasSecurityMessages")).as(operation.getKey()).isTrue();
            assertThat(getBoolean(result, "commandResult.hasErrors")).isTrue();
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void editsPreserveIdentityAndUseTheOriginalKey(boolean byId) throws Exception {
        login();
        var originalName = newServerName();
        var renamed = newServerName();
        var originalKey = "serverName: \"%s\"".formatted(originalName);
        var created = succeeds("createServer", createInput(originalName) + ", description: \"Initial description\"");
        var id = getString(created, "id");
        assertThat(id).isNotBlank();
        var idKey = "id: \"%s\"".formatted(id);
        var editKey = byId ? idKey : "originalServerName: \"%s\"".formatted(originalName);
        boolean deleted = false;

        try {
            assertExecutionError(mutate("createServer", createInput(originalName)), "DuplicateServerName");
            assertThat(getBoolean(mutate("createServer", createInput("bad host!")), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("editServer", "sortOrder: \"30\""), "InvalidParameterCount");
            assertExecutionError(mutate("editServer", editKey + (byId ? ", originalServerName: \"%s\"".formatted(originalName) : ", " + idKey)),
                    "InvalidParameterCount");
            assertExecutionError(mutate("editServer", editKey + ", serverName: \"localhost\""), "DuplicateServerName");
            assertThat(getBoolean(mutate("editServer", editKey + ", serverName: \"bad host!\""), "commandResult.hasValidationErrors")).isTrue();
            assertThat(getString(getServer(originalKey), "id")).isEqualTo(id);

            var edited = succeeds("editServer", editKey + ", serverName: \"%s\"".formatted(renamed));
            assertThat(getString(edited, "id")).isEqualTo(id);
            assertThat(getServer(originalKey)).isNull();
            var renamedServer = getServer(idKey);
            assertThat(getString(renamedServer, "serverName")).isEqualTo(renamed);
            assertThat(getString(renamedServer, "description")).isEqualTo("Initial description");
            assertThat(getInteger(renamedServer, "sortOrder")).isEqualTo(20);

            succeeds("editServer", idKey + ", description: null");
            assertThat(getString(getServer(idKey), "description")).isEqualTo(renamed);
            assertThat(getBoolean(mutate("deleteServer", "id: \"invalid\""), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("deleteServer", "serverName: \"%s\"".formatted(originalName)), "UnknownServerName");
            succeeds("deleteServer", byId ? idKey : "serverName: \"%s\"".formatted(renamed));
            deleted = true;
            assertThat(getServer(idKey)).isNull();
        } finally {
            if(!deleted) {
                succeeds("deleteServer", idKey);
            }
        }
    }

    @Test
    public void editsChangeTheDefaultAndMaintainLocalizedDescriptions() throws Exception {
        login();
        var existing = executeUsingGet("""
                query {
                    servers { edges { node { id isDefault } } }
                }
                """);
        String originalDefaultId = null;
        for(var edge : getList(existing, "data.servers.edges")) {
            if(getBoolean(edge, "node.isDefault")) {
                originalDefaultId = getString(edge, "node.id");
            }
        }
        assertThat(originalDefaultId).isNotBlank();
        var originalDefaultKey = "id: \"%s\"".formatted(originalDefaultId);
        var serverName = newServerName();
        var serverKey = "serverName: \"%s\"".formatted(serverName);
        var id = getString(succeeds("createServer", createInput(serverName) + ", description: \"English\""), "id");
        var idKey = "id: \"%s\"".formatted(id);

        try {
            succeeds("editServer", idKey + ", isDefault: \"true\"");
            assertThat(getBoolean(getServer(idKey), "isDefault")).isTrue();
            assertThat(getBoolean(getServer(originalDefaultKey), "isDefault")).isFalse();

            var frenchKey = serverKey + ", languageIsoName: \"fr\"";
            succeeds("createServerDescription", frenchKey + ", description: \"Français\"");
            assertExecutionError(mutate("createServerDescription", frenchKey + ", description: \"Duplicate\""), "DuplicateServerDescription");
            assertExecutionError(mutate("createServerDescription", serverKey + ", languageIsoName: \"ZZ\", description: \"Unknown\""),
                    "UnknownLanguageIsoName");
            succeeds("editServerDescription", frenchKey + ", description: \"Français modifié\"");
            var translated = executeUsingGet("""
                    query {
                        french: serverDescription(%s) { description }
                        english: serverDescription(%s, languageIsoName: "en") { description }
                    }
                    """.formatted(frenchKey, serverKey));
            assertThat(translated).doesNotContainKey("errors");
            assertThat(getString(translated, "data.french.description")).isEqualTo("Français modifié");
            assertThat(getString(translated, "data.english.description")).isEqualTo("English");
            succeeds("deleteServerDescription", frenchKey);
            var removed = executeUsingGet("query { serverDescription(" + frenchKey + ") { description } }");
            assertThat(getMap(removed, "data.serverDescription")).isNull();
            assertExecutionError(mutate("editServerDescription", frenchKey + ", description: \"Missing\""), "UnknownServerDescription");
        } finally {
            try {
                succeeds("editServer", originalDefaultKey + ", isDefault: \"true\"");
            } finally {
                succeeds("deleteServer", idKey);
            }
        }
    }

    @Test
    public void serverDeletionRejectsActiveEmailSourcesAndRemovesMappings() throws Exception {
        login();
        var authentication = AuthenticationUtil.getHome();
        var core = CoreUtil.getHome();
        var content = ContentUtil.getHome();
        var communication = CommunicationUtil.getHome();
        var userVisitPK = authentication.getDataLoaderUserVisit();
        var originalName = newServerName();
        var renamed = newServerName();
        var addressName = newServerName();
        var sourceName = "TEST" + UUID.randomUUID().toString().substring(0, 8);
        String serverId = null;
        boolean addressCreated = false;
        boolean sourceCreated = false;
        boolean deleted = false;

        try {
            serverId = getString(succeeds("createServer", createInput(originalName)), "id");
            var idKey = "id: \"%s\"".formatted(serverId);
            var mapping = core.getCreateServerServiceForm();
            mapping.setServerName(originalName);
            mapping.setServiceName("HTTPS");
            assertThat(core.createServerService(userVisitPK, mapping).hasErrors()).isFalse();

            var address = content.getCreateContentWebAddressForm();
            address.setContentWebAddressName(addressName);
            address.setContentCollectionName("ExampleContentCollection");
            assertThat(content.createContentWebAddress(userVisitPK, address).hasErrors()).isFalse();
            addressCreated = true;
            var addressMapping = content.getCreateContentWebAddressServerForm();
            addressMapping.setContentWebAddressName(addressName);
            addressMapping.setServerName(originalName);
            assertThat(content.createContentWebAddressServer(userVisitPK, addressMapping).hasErrors()).isFalse();
            addressMapping.setServerName("localhost");
            assertThat(content.createContentWebAddressServer(userVisitPK, addressMapping).hasErrors()).isFalse();

            var source = communication.getCreateCommunicationSourceForm();
            source.setCommunicationSourceName(sourceName);
            source.setCommunicationSourceTypeName("EMAIL");
            source.setServerName(originalName);
            source.setUsername("test-user");
            source.setPassword("test-only-password");
            source.setReceiveWorkEffortScopeName("SUPPORT");
            source.setSendWorkEffortScopeName("SUPPORT");
            source.setSortOrder("20");
            assertThat(communication.createCommunicationSource(userVisitPK, source).hasErrors()).isFalse();
            sourceCreated = true;

            succeeds("editServer", idKey + ", serverName: \"%s\"".formatted(renamed));
            var mappings = core.getGetServerServicesForm();
            mappings.setServiceName("HTTPS");
            var renamedMappings = core.getServerServices(userVisitPK, mappings);
            assertThat(renamedMappings.hasErrors()).isFalse();
            assertThat(renamedMappings.getExecutionResult().getResult().getServerServices())
                    .anySatisfy(entry -> assertThat(entry.getServer().getServerName()).isEqualTo(renamed));
            var addressMappings = content.getGetContentWebAddressServersForm();
            addressMappings.setContentWebAddressName(addressName);
            var getSource = communication.getGetCommunicationSourceForm();
            getSource.setCommunicationSourceName(sourceName);
            getSource.setOptions(Set.of(CommunicationOptions.CommunicationSourceIncludeRelated));

            assertExecutionError(mutate("deleteServer", idKey), "CannotDeleteServerInUse");
            assertThat(getString(getServer(idKey), "serverName")).isEqualTo(renamed);
            var protectedServices = core.getServerServices(userVisitPK, mappings);
            assertThat(protectedServices.hasErrors()).isFalse();
            assertThat(protectedServices.getExecutionResult().getResult().getServerServices())
                    .anySatisfy(entry -> assertThat(entry.getServer().getServerName()).isEqualTo(renamed));
            var protectedAddresses = content.getContentWebAddressServers(userVisitPK, addressMappings);
            assertThat(protectedAddresses.hasErrors()).isFalse();
            assertThat(protectedAddresses.getExecutionResult().getResult().getContentWebAddressServers())
                    .extracting(entry -> entry.getServerName()).containsExactlyInAnyOrder("localhost", renamed);
            var protectedSource = communication.getCommunicationSource(userVisitPK, getSource);
            assertThat(protectedSource.hasErrors()).isFalse();
            assertThat(protectedSource.getExecutionResult().getResult().getCommunicationSource()
                    .getCommunicationEmailSource().getServer().getServerName()).isEqualTo(renamed);

            var deleteSource = communication.getDeleteCommunicationSourceForm();
            deleteSource.setCommunicationSourceName(sourceName);
            assertThat(communication.deleteCommunicationSource(userVisitPK, deleteSource).hasErrors()).isFalse();
            sourceCreated = false;

            succeeds("deleteServer", idKey);
            deleted = true;
            assertThat(getServer(idKey)).isNull();
            var remainingServices = core.getServerServices(userVisitPK, mappings);
            assertThat(remainingServices.hasErrors()).isFalse();
            assertThat(remainingServices.getExecutionResult().getResult().getServerServices())
                    .noneSatisfy(entry -> assertThat(entry.getServer().getServerName()).isEqualTo(renamed));
            var remainingAddresses = content.getContentWebAddressServers(userVisitPK, addressMappings);
            assertThat(remainingAddresses.hasErrors()).isFalse();
            assertThat(remainingAddresses.getExecutionResult().getResult().getContentWebAddressServers())
                    .extracting(entry -> entry.getServerName()).containsExactly("localhost");
        } finally {
            try {
                if(sourceCreated) {
                    var delete = communication.getDeleteCommunicationSourceForm();
                    delete.setCommunicationSourceName(sourceName);
                    assertThat(communication.deleteCommunicationSource(userVisitPK, delete).hasErrors()).isFalse();
                }
                if(addressCreated) {
                    var delete = content.getDeleteContentWebAddressForm();
                    delete.setContentWebAddressName(addressName);
                    assertThat(content.deleteContentWebAddress(userVisitPK, delete).hasErrors()).isFalse();
                }
                if(serverId != null && !deleted) {
                    succeeds("deleteServer", "id: \"%s\"".formatted(serverId));
                }
            } finally {
                authentication.invalidateUserVisit(userVisitPK);
            }
        }
    }

}
