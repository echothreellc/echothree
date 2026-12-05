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
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

public class ComponentVendorTest
        extends GraphQlTestCase {

    @Test
    public void componentVendorsQueryNoAuth()
            throws Exception {
        var componentVendorsBody = executeUsingPost("""
                query {
                    componentVendors {
                        edges {
                            node {
                                componentVendorName
                            }
                        }
                    }
                }
        """);

        assertThat(getList(componentVendorsBody, "data.componentVendors.edges")).size().isEqualTo(0);
    }

    @Test
    public void componentVendorQueryNoAuth()
            throws Exception {
        var componentVendorBody = executeUsingPost("""
                query {
                    componentVendor(componentVendorName: "%s") {
                        componentVendorName
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE));

        assertThat(getMap(componentVendorBody, "data.componentVendor")).isNull();
    }

    @Test
    public void componentVendorsQuery()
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

        var componentVendorsBody = executeUsingPost("""
                query {
                    componentVendors {
                        edges {
                            node {
                                componentVendorName
                            }
                        }
                    }
                }
                """);

        assertThat(getList(componentVendorsBody, "data.componentVendors.edges")).size().isGreaterThan(0);
    }

    @Test
    public void componentVendorQuery()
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

        var componentVendorBody = executeUsingPost("""
                query {
                    componentVendor(componentVendorName: "%s") {
                        componentVendorName
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE));

        assertThat(getString(componentVendorBody, "data.componentVendor.componentVendorName")).isEqualTo(ComponentVendors.ECHO_THREE.toString());
    }

    @Test
    public void componentVendorQueryWithEntityTypes()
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

        var componentVendorBody = executeUsingPost("""
                query {
                    componentVendor(componentVendorName: "%s") {
                        componentVendorName
                        description
                        id
                        guidance
                        guidanceMimeType { mimeTypeName }
                        entityTypes {
                            totalCount
                            edges {
                                node {
                                    entityTypeName
                                    description
                                    id
                                }
                            }
                        }
                    }
                }
                """.formatted(ComponentVendors.ECHO_THREE));

        assertThat(getString(componentVendorBody, "data.componentVendor.componentVendorName")).isEqualTo(ComponentVendors.ECHO_THREE.toString());
        assertThat(getMap(componentVendorBody, "data.componentVendor"))
                .containsEntry("guidance", null)
                .containsEntry("guidanceMimeType", null);
        var entityTypeCount = getLong(componentVendorBody, "data.componentVendor.entityTypes.totalCount");
        assertThat(entityTypeCount).isGreaterThan(0);
        assertThat(getList(componentVendorBody, "data.componentVendor.entityTypes.edges")).size().isEqualTo(entityTypeCount);
    }

    @Test
    public void componentVendorGuidanceLifecycle()
            throws Exception {
        var login = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(login, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var componentVendorName = "TEST_COMPONENT_VENDOR_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        var createFields = "componentVendorName: \"%s\", description: \"Vendor\"".formatted(componentVendorName);
        var editFields = "originalComponentVendorName: \"%s\"".formatted(componentVendorName);

        var invalidCreate = mutateComponentVendor("createComponentVendor", createFields + ", guidance: \"Missing MIME type\"");
        assertThat(invalidCreate).containsEntry("hasErrors", true);
        assertThat(getString(getList(invalidCreate, "executionErrors").getFirst(), "key"))
                .isEqualTo(ExecutionErrors.MissingRequiredGuidanceMimeTypeName.name());

        var created = mutateComponentVendor("createComponentVendor",
                createFields + ", guidanceMimeTypeName: \"text/plain\", guidance: \"Original guidance\"");
        assertThat(created).containsEntry("hasErrors", false);
        try {
            var original = readComponentVendor(componentVendorName);
            assertThat(original).containsEntry("description", "Vendor").containsEntry("guidance", "Original guidance");
            assertThat(getString(original, "guidanceMimeType.mimeTypeName")).isEqualTo("text/plain");

            var invalidEdit = mutateComponentVendor("editComponentVendor", editFields + ", guidance: null");
            assertThat(invalidEdit).containsEntry("hasErrors", true);
            assertThat(getString(getList(invalidEdit, "executionErrors").getFirst(), "key"))
                    .isEqualTo(ExecutionErrors.MissingRequiredGuidance.name());
            assertThat(readComponentVendor(componentVendorName)).isEqualTo(original);

            var edited = mutateComponentVendor("editComponentVendor", editFields + ", guidance: \"Updated guidance\"");
            assertThat(edited).containsEntry("hasErrors", false);
            var updated = readComponentVendor(componentVendorName);
            assertThat(updated).containsEntry("description", "Vendor").containsEntry("guidance", "Updated guidance");
            assertThat(getString(updated, "guidanceMimeType.mimeTypeName")).isEqualTo("text/plain");

            var cleared = mutateComponentVendor("editComponentVendor", editFields + ", guidanceMimeTypeName: null, guidance: null");
            assertThat(cleared).containsEntry("hasErrors", false);
            assertThat(readComponentVendor(componentVendorName)).containsEntry("description", "Vendor")
                    .containsEntry("guidance", null)
                    .containsEntry("guidanceMimeType", null);
        } finally {
            assertThat(mutateComponentVendor("deleteComponentVendor", "componentVendorName: \"%s\"".formatted(componentVendorName)))
                    .containsEntry("hasErrors", false);
        }
    }

    private Map<String, Object> mutateComponentVendor(String mutation, String fields)
            throws Exception {
        var response = executeUsingPost("""
                mutation {
                    %s(input: { %s }) {
                        commandResult { hasErrors executionErrors { key } }
                    }
                }
                """.formatted(mutation, fields));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data." + mutation + ".commandResult");
    }

    private Map<String, Object> readComponentVendor(String componentVendorName)
            throws Exception {
        var response = executeUsingPost("""
                query {
                    componentVendor(componentVendorName: "%s") {
                        description
                        guidance
                        guidanceMimeType { mimeTypeName }
                    }
                }
                """.formatted(componentVendorName));
        assertThat(response).doesNotContainKey("errors");
        return getMap(response, "data.componentVendor");
    }

}
