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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ContactListAssociationTest extends GraphQlTestCase {

    @ParameterizedTest
    @CsvSource({
        "PartyType, '', UnknownContactListName, DuplicatePartyTypeContactList, UnknownPartyTypeContactList",
        "PartyType, Group, UnknownContactListGroupName, DuplicatePartyTypeContactListGroup, UnknownPartyTypeContactListGroup",
        "CustomerType, '', UnknownContactListName, DuplicateCustomerTypeContactList, UnknownCustomerTypeContactList",
        "CustomerType, Group, UnknownContactListGroupName, DuplicateCustomerTypeContactListGroup, UnknownCustomerTypeContactListGroup"
    })
    public void mutationsCreateEditAndDeleteTheAssociation(String ownerEntityName, String contactListSuffix,
            ExecutionErrors unknownContactListError, ExecutionErrors duplicateAssociationError, ExecutionErrors unknownAssociationError) throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);

        var contactListName = "TEST_ASSOCIATION_" + UUID.randomUUID().toString().substring(0, 8);
        var contactListEntityName = "ContactList" + contactListSuffix;
        var contactListSelector = "contactList%sName: \"%s\"".formatted(contactListSuffix, contactListName);
        var createContactListFields = contactListSelector + ", isDefault: \"false\", sortOrder: \"80\"";
        if(contactListSuffix.isEmpty()) {
            createContactListFields += """
                    , contactListGroupName: "TEST_CONTACT_LIST_GROUP", contactListTypeName: "TEST_CONTACT_LIST_TYPE",
                    defaultPartyContactListStatusChoice: "NEW_ACTIVE"
                    """;
        }
        assertMutationSucceeds("create" + contactListEntityName, createContactListFields);

        try {
            var customerTypeAssociation = ownerEntityName.equals("CustomerType");
            var ownerQueryPrefix = customerTypeAssociation ? "customerType" : "partyType";
            var ownerName = customerTypeAssociation ? "TEST" : "CUSTOMER";
            var unknownOwnerError = customerTypeAssociation ? ExecutionErrors.UnknownCustomerTypeName : ExecutionErrors.UnknownPartyTypeName;
            var associationTypeName = ownerEntityName + contactListEntityName;
            var associationQueryName = ownerQueryPrefix + contactListEntityName;
            var associationSelector = "%sName: \"%s\", %s".formatted(ownerQueryPrefix, ownerName, contactListSelector);
            var createFields = associationSelector + ", addWhenCreated: \"false\"";
            assertExecutionError("create" + associationTypeName, createFields.replace("\"" + ownerName + "\"", "\"UNKNOWN_TYPE\""),
                    unknownOwnerError);
            assertExecutionError("create" + associationTypeName, createFields.replace(contactListName, "UNKNOWN_CONTACT_LIST"),
                    unknownContactListError);

            assertMutationSucceeds("create" + associationTypeName, createFields);
            assertThat(getBoolean(getAssociation(associationQueryName, associationSelector), "addWhenCreated")).isFalse();
            assertExecutionError("create" + associationTypeName, createFields, duplicateAssociationError);

            var editFields = associationSelector + ", addWhenCreated: \"true\"";
            assertMutationSucceeds("edit" + associationTypeName, editFields);
            assertThat(getBoolean(getAssociation(associationQueryName, associationSelector), "addWhenCreated")).isTrue();

            assertMutationSucceeds("delete" + associationTypeName, associationSelector);
            assertThat(getAssociation(associationQueryName, associationSelector)).isNull();
            assertExecutionError("edit" + associationTypeName, editFields, unknownAssociationError);
            assertExecutionError("delete" + associationTypeName, associationSelector, unknownAssociationError);
        } finally {
            assertMutationSucceeds("delete" + contactListEntityName, contactListSelector);
        }
    }

    private Map<String, Object> getAssociation(String queryName, String selector) throws Exception {
        var result = executeUsingPost("""
                query { %s(%s) { addWhenCreated } }
                """.formatted(queryName, selector));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data." + queryName);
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
