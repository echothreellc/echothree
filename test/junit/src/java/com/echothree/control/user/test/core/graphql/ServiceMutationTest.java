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

import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ServiceMutationTest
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
                """.formatted(name, input, clientMutationId, name.equals("createService") || name.equals("editService") ? "id" : ""));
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

    private String newServiceName() {
        return "TEST" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT);
    }

    private String createInput(String serviceName) {
        return "serviceName: \"%s\", port: \"1\", protocolName: \"TCP\", isDefault: \"false\", sortOrder: \"20\"".formatted(serviceName);
    }

    private Map<String, Object> getService(String input) throws Exception {
        var response = executeUsingGet("""
                query {
                    service(%s) { id serviceName port protocol { protocolName } isDefault sortOrder description }
                }
                """.formatted(input));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.service");
    }

    @Test
    public void anonymousUsersCannotRunServiceMutations() throws Exception {
        for(var operation : Map.of(
                "createService", createInput("UNAUTHORIZED2549"),
                "editService", "originalServiceName: \"HTTPS\", sortOrder: \"0\"",
                "deleteService", "serviceName: \"HTTPS\"",
                "createServiceDescription", "serviceName: \"HTTPS\", languageIsoName: \"fr\", description: \"Example\"",
                "editServiceDescription", "serviceName: \"HTTPS\", languageIsoName: \"en\", description: \"Example\"",
                "deleteServiceDescription", "serviceName: \"HTTPS\", languageIsoName: \"en\"").entrySet()) {
            var result = mutate(operation.getKey(), operation.getValue());
            assertThat(getBoolean(result, "commandResult.hasSecurityMessages")).as(operation.getKey()).isTrue();
            assertThat(getBoolean(result, "commandResult.hasErrors")).isTrue();
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void editsPreserveIdentityAndUseTheOriginalKey(boolean byId) throws Exception {
        login();
        var originalName = newServiceName();
        var renamed = newServiceName();
        var originalKey = "serviceName: \"%s\"".formatted(originalName);
        var created = succeeds("createService", createInput(originalName) + ", description: \"Initial description\"");
        var id = getString(created, "id");
        assertThat(id).isNotBlank();
        var idKey = "id: \"%s\"".formatted(id);
        var editKey = byId ? idKey : "originalServiceName: \"%s\"".formatted(originalName);
        boolean deleted = false;

        try {
            assertExecutionError(mutate("createService", createInput(originalName)), "DuplicateServiceName");
            assertThat(getBoolean(mutate("createService", createInput("bad service!")), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("editService", "sortOrder: \"30\""), "InvalidParameterCount");
            assertExecutionError(mutate("editService", editKey + (byId ? ", originalServiceName: \"%s\"".formatted(originalName) : ", " + idKey)),
                    "InvalidParameterCount");
            assertExecutionError(mutate("editService", editKey + ", serviceName: \"HTTPS\""), "DuplicateServiceName");
            assertThat(getBoolean(mutate("editService", editKey + ", serviceName: \"bad service!\""), "commandResult.hasValidationErrors")).isTrue();
            assertThat(getString(getService(originalKey), "id")).isEqualTo(id);

            var edited = succeeds("editService", editKey + ", serviceName: \"%s\"".formatted(renamed));
            assertThat(getString(edited, "id")).isEqualTo(id);
            assertThat(getService(originalKey)).isNull();
            var renamedService = getService(idKey);
            assertThat(getString(renamedService, "serviceName")).isEqualTo(renamed);
            assertThat(getString(renamedService, "description")).isEqualTo("Initial description");
            assertThat(getInteger(renamedService, "sortOrder")).isEqualTo(20);
            assertThat(getInteger(renamedService, "port")).isEqualTo(1);
            assertThat(getString(renamedService, "protocol.protocolName")).isEqualTo("TCP");

            succeeds("editService", idKey + ", description: null");
            assertThat(getString(getService(idKey), "description")).isEqualTo(renamed);
            assertThat(getBoolean(mutate("deleteService", "id: \"invalid\""), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("deleteService", "serviceName: \"%s\"".formatted(originalName)), "UnknownServiceName");
            succeeds("deleteService", byId ? idKey : "serviceName: \"%s\"".formatted(renamed));
            deleted = true;
            assertThat(getService(idKey)).isNull();
        } finally {
            if(!deleted) {
                succeeds("deleteService", idKey);
            }
        }
    }

    @Test
    public void editsChangeTheDefaultAndMaintainLocalizedDescriptions() throws Exception {
        login();
        var existing = executeUsingGet("""
                query {
                    services { edges { node { id isDefault } } }
                }
                """);
        String originalDefaultId = null;
        for(var edge : getList(existing, "data.services.edges")) {
            if(getBoolean(edge, "node.isDefault")) {
                originalDefaultId = getString(edge, "node.id");
            }
        }
        assertThat(originalDefaultId).isNotBlank();
        var originalDefaultKey = "id: \"%s\"".formatted(originalDefaultId);
        var serviceName = newServiceName();
        var serviceKey = "serviceName: \"%s\"".formatted(serviceName);
        var id = getString(succeeds("createService", createInput(serviceName) + ", description: \"English\""), "id");
        var idKey = "id: \"%s\"".formatted(id);

        try {
            succeeds("editService", idKey + ", isDefault: \"true\"");
            assertThat(getBoolean(getService(idKey), "isDefault")).isTrue();
            assertThat(getBoolean(getService(originalDefaultKey), "isDefault")).isFalse();

            var frenchKey = serviceKey + ", languageIsoName: \"fr\"";
            succeeds("createServiceDescription", frenchKey + ", description: \"Français\"");
            assertExecutionError(mutate("createServiceDescription", frenchKey + ", description: \"Duplicate\""), "DuplicateServiceDescription");
            assertExecutionError(mutate("createServiceDescription", serviceKey + ", languageIsoName: \"ZZ\", description: \"Unknown\""),
                    "UnknownLanguageIsoName");
            succeeds("editServiceDescription", frenchKey + ", description: \"Français modifié\"");
            var translated = executeUsingGet("""
                    query {
                        french: serviceDescription(%s) { description }
                        english: serviceDescription(%s, languageIsoName: "en") { description }
                    }
                    """.formatted(frenchKey, serviceKey));
            assertThat(translated).doesNotContainKey("errors");
            assertThat(getString(translated, "data.french.description")).isEqualTo("Français modifié");
            assertThat(getString(translated, "data.english.description")).isEqualTo("English");
            succeeds("deleteServiceDescription", frenchKey);
            var removed = executeUsingGet("query { serviceDescription(" + frenchKey + ") { description } }");
            assertThat(getMap(removed, "data.serviceDescription")).isNull();
            assertExecutionError(mutate("editServiceDescription", frenchKey + ", description: \"Missing\""), "UnknownServiceDescription");
        } finally {
            try {
                succeeds("editService", originalDefaultKey + ", isDefault: \"true\"");
            } finally {
                succeeds("deleteService", idKey);
            }
        }
    }

    @Test
    public void validatesPortsAndProtocolsAndPreservesSeededWebServicesAndCors() throws Exception {
        login();
        var seededQuery = """
                query {
                    http: service(serviceName: "HTTP") { id port protocol { protocolName } }
                    https: service(serviceName: "HTTPS") { id port protocol { protocolName } }
                    cors: contentWebAddressCorsPolicy(contentWebAddressName: "localhost", serviceName: "HTTPS") {
                        id
                        service { id }
                    }
                }
                """;
        var seeded = executeUsingGet(seededQuery);
        assertThat(seeded).doesNotContainKey("errors");
        assertThat(getInteger(seeded, "data.http.port")).isEqualTo(80);
        assertThat(getInteger(seeded, "data.https.port")).isEqualTo(443);
        assertThat(getString(seeded, "data.cors.service.id")).isEqualTo(getString(seeded, "data.https.id"));

        var serviceName = newServiceName();
        var create = createInput(serviceName);
        for(var invalidPort : List.of("0", "65536", "invalid")) {
            var input = create.replace("port: \"1\"", "port: \"%s\"".formatted(invalidPort));
            assertThat(getBoolean(mutate("createService", input), "commandResult.hasValidationErrors")).isTrue();
        }
        assertExecutionError(mutate("createService", create.replace("protocolName: \"TCP\"", "protocolName: \"MISSING2549\"")),
                "UnknownProtocolName");

        var id = getString(succeeds("createService", create), "id");
        var idKey = "id: \"%s\"".formatted(id);
        boolean deleted = false;
        try {
            assertThat(getInteger(getService(idKey), "port")).isEqualTo(1);
            assertThat(getBoolean(mutate("editService", idKey + ", port: \"65536\""), "commandResult.hasValidationErrors")).isTrue();
            assertThat(getBoolean(mutate("editService", idKey + ", port: null"), "commandResult.hasValidationErrors")).isTrue();
            assertExecutionError(mutate("editService", idKey + ", protocolName: \"MISSING2549\""), "UnknownProtocolName");
            assertThat(getInteger(getService(idKey), "port")).isEqualTo(1);
            assertThat(getString(getService(idKey), "protocol.protocolName")).isEqualTo("TCP");

            succeeds("editService", idKey + ", port: \"65535\", protocolName: \"UDP\"");
            var updated = getService(idKey);
            assertThat(getInteger(updated, "port")).isEqualTo(65535);
            assertThat(getString(updated, "protocol.protocolName")).isEqualTo("UDP");
            succeeds("deleteService", idKey);
            deleted = true;
            assertThat(getService(idKey)).isNull();
            assertThat(executeUsingGet(seededQuery)).isEqualTo(seeded);
        } finally {
            if(!deleted) {
                succeeds("deleteService", idKey);
            }
        }
    }

}
