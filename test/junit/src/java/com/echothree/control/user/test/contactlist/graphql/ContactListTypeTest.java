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

package com.echothree.control.user.test.contactlist.graphql;

import com.echothree.control.user.test.common.graphql.BaseGraphQlTestCase;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.Map;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class ContactListTypeTest extends BaseGraphQlTestCase {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void typeMutationsResolveByNameOrUuidAndPreservePartialEdits(boolean identifyById) throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);

        var originalName = "TEST_TYPE_" + UUID.randomUUID().toString().substring(0, 8);
        var updatedName = originalName + "_EDITED";
        var createFields = """
                contactListTypeName: "%s", usedForSolicitation: "true", isDefault: "false", sortOrder: "80",
                subscribeChainName: "TEST_SUBSCRIBE", unsubscribeChainName: "TEST_UNSUBSCRIBE",
                description: "Original description"
                """.formatted(originalName);

        if(identifyById) {
            assertExecutionError("createContactListType", createFields + ", confirmationRequestChainName: \"TEST_SUBSCRIBE\"",
                    ExecutionErrors.UnknownConfirmationRequestChainName);
        }

        var created = assertMutationSucceeds("createContactListType", createFields + ", confirmationRequestChainName: \"TEST_CONFIRMATION_REQUEST\"");
        var typeId = getString(created, "id");
        var nameSelector = "contactListTypeName: \"%s\"".formatted(originalName);
        var idSelector = "id: \"%s\"".formatted(typeId);
        var editNameSelector = "originalContactListTypeName: \"%s\"".formatted(originalName);
        var deleted = false;

        try {
            assertThat(typeId).isNotBlank();

            if(identifyById) {
                assertInvalidSelectors("", "", ExecutionErrors.InvalidParameterCount);
                assertInvalidSelectors(editNameSelector + ", " + idSelector, nameSelector + ", " + idSelector, ExecutionErrors.InvalidParameterCount);
                var unknownId = "id: \"%s\"".formatted(UUID.randomUUID());
                assertInvalidSelectors(unknownId, unknownId, ExecutionErrors.UnknownUuid);
                var wrongTypeId = "id: \"%s\"".formatted(getDefaultLanguage());
                assertInvalidSelectors(wrongTypeId, wrongTypeId, ExecutionErrors.InvalidEntityType);
            }

            var editSelector = identifyById ? idSelector : editNameSelector;
            var edited = assertMutationSucceeds("editContactListType", editSelector + ", contactListTypeName: \"%s\", sortOrder: \"81\"".formatted(updatedName));
            nameSelector = "contactListTypeName: \"%s\"".formatted(updatedName);
            assertThat(getString(edited, "id")).isEqualTo(typeId);

            var updated = getContactListType(nameSelector);
            assertThat(getString(updated, "id")).isEqualTo(typeId);
            assertThat(getString(updated, "contactListTypeName")).isEqualTo(updatedName);
            assertThat(getInteger(updated, "sortOrder")).isEqualTo(81);
            assertThat(getBoolean(updated, "usedForSolicitation")).isTrue();
            assertThat(getString(updated, "description")).isEqualTo("Original description");
            assertThat(getString(updated, "confirmationRequestChain.chainName")).isEqualTo("TEST_CONFIRMATION_REQUEST");
            assertThat(getString(updated, "subscribeChain.chainName")).isEqualTo("TEST_SUBSCRIBE");
            assertThat(getString(updated, "unsubscribeChain.chainName")).isEqualTo("TEST_UNSUBSCRIBE");

            var clearSelector = identifyById ? idSelector : "originalContactListTypeName: \"%s\"".formatted(updatedName);
            assertMutationSucceeds("editContactListType", clearSelector + ", confirmationRequestChainName: null, subscribeChainName: null, "
                    + "unsubscribeChainName: null, description: null, usedForSolicitation: \"false\"");
            var cleared = getContactListType(idSelector);
            assertThat(getMap(cleared, "confirmationRequestChain")).isNull();
            assertThat(getMap(cleared, "subscribeChain")).isNull();
            assertThat(getMap(cleared, "unsubscribeChain")).isNull();
            assertThat(getString(cleared, "description")).isEqualTo(updatedName);
            assertThat(getBoolean(cleared, "usedForSolicitation")).isFalse();
            assertThat(getInteger(cleared, "sortOrder")).isEqualTo(81);

            assertMutationSucceeds("deleteContactListType", identifyById ? idSelector : nameSelector);
            deleted = true;
            assertThat(getContactListType(nameSelector)).isNull();
            assertInvalidSelectors(idSelector, idSelector, ExecutionErrors.DeletedUuid);
        } finally {
            if(!deleted) {
                assertMutationSucceeds("deleteContactListType", nameSelector);
            }
        }
    }

    private Map<String, Object> getContactListType(String selector) throws Exception {
        var result = executeUsingPost("""
                query {
                    contactListType(%s) {
                        id contactListTypeName usedForSolicitation sortOrder description
                        confirmationRequestChain { chainName }
                        subscribeChain { chainName }
                        unsubscribeChain { chainName }
                    }
                }
                """.formatted(selector));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.contactListType");
    }

    private Map<String, Object> executeMutation(String mutationName, String inputs) throws Exception {
        var idField = mutationName.equals("createContactListType") || mutationName.equals("editContactListType") ? "id" : "";
        var result = executeUsingPost("""
                mutation {
                    %s(input: { %s }) {
                        %s
                        commandResult { hasErrors executionErrors { key } }
                    }
                }
                """.formatted(mutationName, inputs, idField));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data." + mutationName);
    }

    private Map<String, Object> assertMutationSucceeds(String mutationName, String inputs) throws Exception {
        var payload = executeMutation(mutationName, inputs);
        assertThat(getBoolean(payload, "commandResult.hasErrors")).as("%s: %s", mutationName, payload).isFalse();
        return payload;
    }

    private void assertExecutionError(String mutationName, String inputs, ExecutionErrors expectedError) throws Exception {
        var payload = executeMutation(mutationName, inputs);
        assertThat(getBoolean(payload, "commandResult.hasErrors")).isTrue();
        assertThat(getList(payload, "commandResult.executionErrors")).extracting(error -> error.get("key")).contains(expectedError.name());
    }

    private void assertInvalidSelectors(String editInputs, String deleteInputs, ExecutionErrors expectedError) throws Exception {
        assertExecutionError("editContactListType", editInputs, expectedError);
        assertExecutionError("deleteContactListType", deleteInputs, expectedError);
    }

}
