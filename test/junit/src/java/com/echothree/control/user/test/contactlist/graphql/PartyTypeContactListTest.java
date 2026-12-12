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

import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class PartyTypeContactListTest extends GraphQlTestCase {

    @Test
    public void mutationsCreateEditAndDeleteTheAssociation() throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);

        var contactListName = "TEST_ASSOCIATION_" + UUID.randomUUID().toString().substring(0, 8);
        var contactListSelector = "contactListName: \"%s\"".formatted(contactListName);
        assertMutationSucceeds("createContactList", contactListSelector + """
                , contactListGroupName: "TEST_CONTACT_LIST_GROUP", contactListTypeName: "TEST_CONTACT_LIST_TYPE",
                defaultPartyContactListStatusChoice: "NEW_ACTIVE", isDefault: "false", sortOrder: "80"
                """);

        try {
            var associationSelector = "partyTypeName: \"CUSTOMER\", " + contactListSelector;
            var createFields = associationSelector + ", addWhenCreated: \"false\"";
            assertExecutionError("createPartyTypeContactList", createFields.replace("CUSTOMER", "UNKNOWN_PARTY_TYPE"),
                    ExecutionErrors.UnknownPartyTypeName);
            assertExecutionError("createPartyTypeContactList", createFields.replace(contactListName, "UNKNOWN_CONTACT_LIST"),
                    ExecutionErrors.UnknownContactListName);

            assertMutationSucceeds("createPartyTypeContactList", createFields);
            assertThat(getBoolean(getAssociation(associationSelector), "addWhenCreated")).isFalse();
            assertExecutionError("createPartyTypeContactList", createFields, ExecutionErrors.DuplicatePartyTypeContactList);

            var editFields = associationSelector + ", addWhenCreated: \"true\"";
            assertMutationSucceeds("editPartyTypeContactList", editFields);
            assertThat(getBoolean(getAssociation(associationSelector), "addWhenCreated")).isTrue();

            assertMutationSucceeds("deletePartyTypeContactList", associationSelector);
            assertThat(getAssociation(associationSelector)).isNull();
            assertExecutionError("editPartyTypeContactList", editFields, ExecutionErrors.UnknownPartyTypeContactList);
            assertExecutionError("deletePartyTypeContactList", associationSelector, ExecutionErrors.UnknownPartyTypeContactList);
        } finally {
            assertMutationSucceeds("deleteContactList", contactListSelector);
        }
    }

    private Map<String, Object> getAssociation(String selector) throws Exception {
        var result = executeUsingPost("""
                query { partyTypeContactList(%s) { addWhenCreated } }
                """.formatted(selector));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.partyTypeContactList");
    }

    private Map<String, Object> executeMutation(String mutationName, String input) throws Exception {
        var result = executeUsingPost("""
                mutation {
                    %s(input: { %s }) {
                        commandResult { hasErrors executionErrors { key } }
                    }
                }
                """.formatted(mutationName, input));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data." + mutationName + ".commandResult");
    }

    private void assertMutationSucceeds(String mutationName, String input) throws Exception {
        var commandResult = executeMutation(mutationName, input);
        assertThat(getBoolean(commandResult, "hasErrors")).as("%s: %s", mutationName, commandResult).isFalse();
    }

    private void assertExecutionError(String mutationName, String input, ExecutionErrors expectedError) throws Exception {
        var commandResult = executeMutation(mutationName, input);
        assertThat(getBoolean(commandResult, "hasErrors")).isTrue();
        assertThat(getList(commandResult, "executionErrors")).extracting(error -> error.get("key")).contains(expectedError.name());
    }

}
