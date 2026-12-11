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

public class ContactListTest extends BaseGraphQlTestCase {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void listMutationsResolveByNameOrUuidAndPreservePartialEdits(boolean identifyById) throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);

        var originalName = "TEST_LIST_" + UUID.randomUUID().toString().substring(0, 8);
        var updatedName = originalName + "_EDITED";
        var createFields = """
                contactListName: "%s", contactListGroupName: "TEST_CONTACT_LIST_GROUP", contactListTypeName: "TEST_CONTACT_LIST_TYPE",
                contactListFrequencyName: "TEST_CONTACT_LIST_FREQUENCY", defaultPartyContactListStatusChoice: "NEW_ACTIVE",
                isDefault: "false", sortOrder: "80", description: "Original description"
                """.formatted(originalName);

        if(identifyById) {
            assertExecutionError("createContactList", createFields.replace("TEST_CONTACT_LIST_GROUP", "UNKNOWN_GROUP"),
                    ExecutionErrors.UnknownContactListGroupName);
            assertExecutionError("createContactList", createFields.replace("TEST_CONTACT_LIST_TYPE", "UNKNOWN_TYPE"),
                    ExecutionErrors.UnknownContactListTypeName);
            assertExecutionError("createContactList", createFields.replace("TEST_CONTACT_LIST_FREQUENCY", "UNKNOWN_FREQUENCY"),
                    ExecutionErrors.UnknownContactListFrequencyName);
            assertExecutionError("createContactList", createFields.replace("NEW_ACTIVE", "UNKNOWN_STATUS"),
                    ExecutionErrors.UnknownDefaultPartyContactListStatusChoice);
        }

        var created = assertMutationSucceeds("createContactList", createFields);
        var contactListId = getString(created, "id");
        var nameSelector = "contactListName: \"%s\"".formatted(originalName);
        var idSelector = "id: \"%s\"".formatted(contactListId);
        var editNameSelector = "originalContactListName: \"%s\"".formatted(originalName);
        var deleted = false;

        try {
            assertThat(contactListId).isNotBlank();

            if(identifyById) {
                assertInvalidSelectors("", "", ExecutionErrors.InvalidParameterCount);
                assertInvalidSelectors(editNameSelector + ", " + idSelector, nameSelector + ", " + idSelector, ExecutionErrors.InvalidParameterCount);
                var unknownId = "id: \"%s\"".formatted(UUID.randomUUID());
                assertInvalidSelectors(unknownId, unknownId, ExecutionErrors.UnknownUuid);
                var wrongTypeId = "id: \"%s\"".formatted(getDefaultLanguage());
                assertInvalidSelectors(wrongTypeId, wrongTypeId, ExecutionErrors.InvalidEntityType);
            }

            var editSelector = identifyById ? idSelector : editNameSelector;
            var edited = assertMutationSucceeds("editContactList", editSelector + ", contactListName: \"%s\", sortOrder: \"81\"".formatted(updatedName));
            nameSelector = "contactListName: \"%s\"".formatted(updatedName);
            assertThat(getString(edited, "id")).isEqualTo(contactListId);

            var updated = getContactList(nameSelector);
            assertThat(getString(updated, "id")).isEqualTo(contactListId);
            assertThat(getString(updated, "contactListName")).isEqualTo(updatedName);
            assertThat(getInteger(updated, "sortOrder")).isEqualTo(81);
            assertThat(getBoolean(updated, "isDefault")).isFalse();
            assertThat(getString(updated, "description")).isEqualTo("Original description");
            assertThat(getString(updated, "contactListGroup.contactListGroupName")).isEqualTo("TEST_CONTACT_LIST_GROUP");
            assertThat(getString(updated, "contactListType.contactListTypeName")).isEqualTo("TEST_CONTACT_LIST_TYPE");
            assertThat(getString(updated, "contactListFrequency.contactListFrequencyName")).isEqualTo("TEST_CONTACT_LIST_FREQUENCY");
            assertThat(getString(updated, "defaultPartyContactListStatus.workflowEntranceName")).isEqualTo("NEW_ACTIVE");

            var clearSelector = identifyById ? idSelector : "originalContactListName: \"%s\"".formatted(updatedName);
            assertMutationSucceeds("editContactList", clearSelector + ", contactListFrequencyName: null, description: null");
            var cleared = getContactList(idSelector);
            assertThat(getMap(cleared, "contactListFrequency")).isNull();
            assertThat(getString(cleared, "description")).isEqualTo(updatedName);
            assertThat(getInteger(cleared, "sortOrder")).isEqualTo(81);

            assertMutationSucceeds("deleteContactList", identifyById ? idSelector : nameSelector);
            deleted = true;
            assertThat(getContactList(nameSelector)).isNull();
            assertInvalidSelectors(idSelector, idSelector, ExecutionErrors.DeletedUuid);
        } finally {
            if(!deleted) {
                assertMutationSucceeds("deleteContactList", nameSelector);
            }
        }
    }

    private Map<String, Object> getContactList(String selector) throws Exception {
        var result = executeUsingPost("""
                query {
                    contactList(%s) {
                        id contactListName isDefault sortOrder description
                        contactListGroup { contactListGroupName }
                        contactListType { contactListTypeName }
                        contactListFrequency { contactListFrequencyName }
                        defaultPartyContactListStatus { workflowEntranceName }
                    }
                }
                """.formatted(selector));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.contactList");
    }

    private Map<String, Object> executeMutation(String mutationName, String inputs) throws Exception {
        var idField = mutationName.equals("createContactList") || mutationName.equals("editContactList") ? "id" : "";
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
        assertExecutionError("editContactList", editInputs, expectedError);
        assertExecutionError("deleteContactList", deleteInputs, expectedError);
    }

}
