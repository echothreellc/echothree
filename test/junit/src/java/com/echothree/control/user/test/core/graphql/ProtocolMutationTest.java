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
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ProtocolMutationTest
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
                """.formatted(name, input, clientMutationId, name.equals("createProtocol") || name.equals("editProtocol") ? "id" : ""));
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

    private String newProtocolName() {
        return "TEST" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT);
    }

    private String createInput(String protocolName) {
        return "protocolName: \"%s\", isDefault: \"false\", sortOrder: \"20\"".formatted(protocolName);
    }

    private Map<String, Object> getProtocol(String input) throws Exception {
        var response = executeUsingGet("""
                query {
                    protocol(%s) { id protocolName isDefault sortOrder description }
                }
                """.formatted(input));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.protocol");
    }

    @Test
    public void anonymousUsersCannotRunProtocolMutations() throws Exception {
        for(var operation : Map.of(
                "createProtocol", createInput("UNAUTHORIZED2548"),
                "editProtocol", "originalProtocolName: \"TCP\", sortOrder: \"0\"",
                "deleteProtocol", "protocolName: \"TCP\"",
                "createProtocolDescription", "protocolName: \"TCP\", languageIsoName: \"fr\", description: \"Example\"",
                "editProtocolDescription", "protocolName: \"TCP\", languageIsoName: \"en\", description: \"Example\"",
                "deleteProtocolDescription", "protocolName: \"TCP\", languageIsoName: \"en\"").entrySet()) {
            var result = mutate(operation.getKey(), operation.getValue());
            assertThat(getBoolean(result, "commandResult.hasSecurityMessages")).as(operation.getKey()).isTrue();
            assertThat(getBoolean(result, "commandResult.hasErrors")).isTrue();
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void editsPreserveIdentityAndUseTheOriginalKey(boolean byId) throws Exception {
        login();
        var originalName = newProtocolName();
        var renamed = newProtocolName();
        var originalKey = "protocolName: \"%s\"".formatted(originalName);
        var created = succeeds("createProtocol", createInput(originalName) + ", description: \"Initial description\"");
        var id = getString(created, "id");
        assertThat(id).isNotBlank();
        var idKey = "id: \"%s\"".formatted(id);
        var editKey = byId ? idKey : "originalProtocolName: \"%s\"".formatted(originalName);
        boolean deleted = false;

        try {
            assertExecutionError(mutate("createProtocol", createInput(originalName)), "DuplicateProtocolName");
            assertThat(getBoolean(mutate("createProtocol", createInput("bad protocol!")), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("editProtocol", "sortOrder: \"30\""), "InvalidParameterCount");
            assertExecutionError(mutate("editProtocol", editKey + (byId ? ", originalProtocolName: \"%s\"".formatted(originalName) : ", " + idKey)),
                    "InvalidParameterCount");
            assertExecutionError(mutate("editProtocol", editKey + ", protocolName: \"TCP\""), "DuplicateProtocolName");
            assertThat(getBoolean(mutate("editProtocol", editKey + ", protocolName: \"bad protocol!\""), "commandResult.hasValidationErrors")).isTrue();
            assertThat(getString(getProtocol(originalKey), "id")).isEqualTo(id);

            var edited = succeeds("editProtocol", editKey + ", protocolName: \"%s\"".formatted(renamed));
            assertThat(getString(edited, "id")).isEqualTo(id);
            assertThat(getProtocol(originalKey)).isNull();
            var renamedProtocol = getProtocol(idKey);
            assertThat(getString(renamedProtocol, "protocolName")).isEqualTo(renamed);
            assertThat(getString(renamedProtocol, "description")).isEqualTo("Initial description");
            assertThat(getInteger(renamedProtocol, "sortOrder")).isEqualTo(20);

            succeeds("editProtocol", idKey + ", description: null");
            assertThat(getString(getProtocol(idKey), "description")).isEqualTo(renamed);
            assertThat(getBoolean(mutate("deleteProtocol", "id: \"invalid\""), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("deleteProtocol", "protocolName: \"%s\"".formatted(originalName)), "UnknownProtocolName");
            succeeds("deleteProtocol", byId ? idKey : "protocolName: \"%s\"".formatted(renamed));
            deleted = true;
            assertThat(getProtocol(idKey)).isNull();
        } finally {
            if(!deleted) {
                succeeds("deleteProtocol", idKey);
            }
        }
    }

    @Test
    public void editsChangeTheDefaultAndMaintainLocalizedDescriptions() throws Exception {
        login();
        var existing = executeUsingGet("""
                query {
                    protocols { edges { node { id isDefault } } }
                }
                """);
        String originalDefaultId = null;
        for(var edge : getList(existing, "data.protocols.edges")) {
            if(getBoolean(edge, "node.isDefault")) {
                originalDefaultId = getString(edge, "node.id");
            }
        }
        assertThat(originalDefaultId).isNotBlank();
        var originalDefaultKey = "id: \"%s\"".formatted(originalDefaultId);
        var protocolName = newProtocolName();
        var protocolKey = "protocolName: \"%s\"".formatted(protocolName);
        var id = getString(succeeds("createProtocol", createInput(protocolName) + ", description: \"English\""), "id");
        var idKey = "id: \"%s\"".formatted(id);

        try {
            succeeds("editProtocol", idKey + ", isDefault: \"true\"");
            assertThat(getBoolean(getProtocol(idKey), "isDefault")).isTrue();
            assertThat(getBoolean(getProtocol(originalDefaultKey), "isDefault")).isFalse();

            var frenchKey = protocolKey + ", languageIsoName: \"fr\"";
            succeeds("createProtocolDescription", frenchKey + ", description: \"Français\"");
            assertExecutionError(mutate("createProtocolDescription", frenchKey + ", description: \"Duplicate\""), "DuplicateProtocolDescription");
            assertExecutionError(mutate("createProtocolDescription", protocolKey + ", languageIsoName: \"ZZ\", description: \"Unknown\""),
                    "UnknownLanguageIsoName");
            succeeds("editProtocolDescription", frenchKey + ", description: \"Français modifié\"");
            var translated = executeUsingGet("""
                    query {
                        french: protocolDescription(%s) { description }
                        english: protocolDescription(%s, languageIsoName: "en") { description }
                    }
                    """.formatted(frenchKey, protocolKey));
            assertThat(translated).doesNotContainKey("errors");
            assertThat(getString(translated, "data.french.description")).isEqualTo("Français modifié");
            assertThat(getString(translated, "data.english.description")).isEqualTo("English");
            succeeds("deleteProtocolDescription", frenchKey);
            var removed = executeUsingGet("query { protocolDescription(" + frenchKey + ") { description } }");
            assertThat(getMap(removed, "data.protocolDescription")).isNull();
            assertExecutionError(mutate("editProtocolDescription", frenchKey + ", description: \"Missing\""), "UnknownProtocolDescription");
        } finally {
            try {
                succeeds("editProtocol", originalDefaultKey + ", isDefault: \"true\"");
            } finally {
                succeeds("deleteProtocol", idKey);
            }
        }
    }

    @Test
    public void renamingPreservesServiceReferencesAndDeletingCascadesToServices() throws Exception {
        login();
        var authentication = AuthenticationUtil.getHome();
        var core = CoreUtil.getHome();
        var userVisitPK = authentication.getDataLoaderUserVisit();
        var originalName = newProtocolName();
        var renamed = newProtocolName();
        var serviceName = "SVC" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String protocolId = null;
        boolean serviceCreated = false;
        boolean deleted = false;

        try {
            protocolId = getString(succeeds("createProtocol", createInput(originalName)), "id");
            var idKey = "id: \"%s\"".formatted(protocolId);
            var createService = core.getCreateServiceForm();
            createService.setServiceName(serviceName);
            createService.setProtocolName(originalName);
            createService.setPort("12345");
            createService.setIsDefault("false");
            createService.setSortOrder("20");
            assertThat(core.createService(userVisitPK, createService).hasErrors()).isFalse();
            serviceCreated = true;

            var edited = succeeds("editProtocol", idKey + ", protocolName: \"%s\"".formatted(renamed));
            assertThat(getString(edited, "id")).isEqualTo(protocolId);
            var serviceQuery = """
                    query {
                        service(serviceName: "%s") { serviceName protocol { protocolName id } }
                    }
                    """.formatted(serviceName);
            var service = executeUsingGet(serviceQuery);
            assertThat(service).doesNotContainKey("errors");
            assertThat(getString(service, "data.service.serviceName")).isEqualTo(serviceName);
            assertThat(getString(service, "data.service.protocol.id")).isEqualTo(protocolId);
            assertThat(getString(service, "data.service.protocol.protocolName")).isEqualTo(renamed);

            succeeds("deleteProtocol", idKey);
            deleted = true;
            assertThat(getProtocol(idKey)).isNull();
            var afterDelete = executeUsingGet(serviceQuery);
            assertThat(afterDelete).doesNotContainKey("errors");
            assertThat(getMap(afterDelete, "data.service")).isNull();
            assertThat(getProtocol("protocolName: \"TCP\"")).isNotNull();
        } finally {
            try {
                if(protocolId != null && !deleted) {
                    try {
                        if(serviceCreated) {
                            var deleteService = core.getDeleteServiceForm();
                            deleteService.setServiceName(serviceName);
                            assertThat(core.deleteService(userVisitPK, deleteService).hasErrors()).isFalse();
                        }
                    } finally {
                        succeeds("deleteProtocol", "id: \"%s\"".formatted(protocolId));
                    }
                }
            } finally {
                authentication.invalidateUserVisit(userVisitPK);
            }
        }
    }

}
