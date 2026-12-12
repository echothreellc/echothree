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
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class ContactListContactMechanismPurposeTest extends BaseGraphQlTestCase {

    @Test
    public void mutationsResolveNamePairsAndIdsAndPreserveDefaultRules() throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);

        var contactListName = "TEST_LIST_PURPOSE_" + UUID.randomUUID().toString().substring(0, 8);
        var contactListSelector = "contactListName: \"%s\"".formatted(contactListName);
        assertMutationSucceeds("createContactList", contactListSelector + """
                , contactListGroupName: "TEST_CONTACT_LIST_GROUP", contactListTypeName: "TEST_CONTACT_LIST_TYPE",
                defaultPartyContactListStatusChoice: "NEW_ACTIVE", isDefault: "false", sortOrder: "80"
                """);

        try {
            var primarySelector = contactListSelector + ", contactMechanismPurposeName: \"PRIMARY_EMAIL\"";
            var otherSelector = contactListSelector + ", contactMechanismPurposeName: \"OTHER_EMAIL\"";
            var createPrimaryFields = primarySelector + ", isDefault: \"false\", sortOrder: \"10\"";
            assertExecutionError("createContactListContactMechanismPurpose", createPrimaryFields.replace(contactListName, "UNKNOWN_CONTACT_LIST"),
                    ExecutionErrors.UnknownContactListName);
            assertExecutionError("createContactListContactMechanismPurpose", createPrimaryFields.replace("PRIMARY_EMAIL", "UNKNOWN_PURPOSE"),
                    ExecutionErrors.UnknownContactMechanismPurposeName);

            var primaryId = getString(assertMutationSucceeds("createContactListContactMechanismPurpose", createPrimaryFields), "id");
            var otherId = getString(assertMutationSucceeds("createContactListContactMechanismPurpose",
                    otherSelector + ", isDefault: \"false\", sortOrder: \"20\""), "id");
            assertThat(primaryId).isNotBlank().isNotEqualTo(otherId);
            assertThat(otherId).isNotBlank();
            assertPurpose(primarySelector, primaryId, true, 10);
            assertPurpose(otherSelector, otherId, false, 20);
            assertExecutionError("createContactListContactMechanismPurpose", createPrimaryFields,
                    ExecutionErrors.DuplicateContactListContactMechanismPurpose);

            var otherIdSelector = "id: \"%s\"".formatted(otherId);
            for(var invalidSelector : List.of("", contactListSelector, "contactMechanismPurposeName: \"PRIMARY_EMAIL\"",
                    primarySelector + ", " + otherIdSelector, contactListSelector + ", " + otherIdSelector)) {
                assertSelectorError(invalidSelector, ExecutionErrors.InvalidParameterCount);
            }
            assertSelectorError("id: \"%s\"".formatted(UUID.randomUUID()), ExecutionErrors.UnknownUuid);
            assertSelectorError("id: \"%s\"".formatted(getDefaultLanguage()), ExecutionErrors.InvalidEntityType);

            var editedPrimary = assertMutationSucceeds("editContactListContactMechanismPurpose", primarySelector + ", sortOrder: \"11\"");
            assertThat(getString(editedPrimary, "id")).isEqualTo(primaryId);
            assertPurpose(primarySelector, primaryId, true, 11);

            var editedOther = assertMutationSucceeds("editContactListContactMechanismPurpose", otherIdSelector + ", isDefault: \"true\"");
            assertThat(getString(editedOther, "id")).isEqualTo(otherId);
            assertPurpose(otherSelector, otherId, true, 20);
            assertPurpose(primarySelector, primaryId, false, 11);

            assertMutationSucceeds("deleteContactListContactMechanismPurpose", primarySelector);
            assertThat(getPurpose(primarySelector)).isNull();
            assertSelectorError(primarySelector, ExecutionErrors.UnknownContactListContactMechanismPurpose);
            assertMutationSucceeds("deleteContactListContactMechanismPurpose", otherIdSelector);
            assertThat(getPurpose(otherSelector)).isNull();
            assertSelectorError(otherIdSelector, ExecutionErrors.DeletedUuid);
        } finally {
            assertMutationSucceeds("deleteContactList", contactListSelector);
        }
    }

    private Map<String, Object> getPurpose(String selector) throws Exception {
        var result = executeUsingPost("""
                query { contactListContactMechanismPurpose(%s) { id isDefault sortOrder } }
                """.formatted(selector));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.contactListContactMechanismPurpose");
    }

    private void assertPurpose(String selector, String expectedId, boolean expectedDefault, int expectedSortOrder) throws Exception {
        var purpose = getPurpose(selector);
        assertThat(getString(purpose, "id")).isEqualTo(expectedId);
        assertThat(getBoolean(purpose, "isDefault")).isEqualTo(expectedDefault);
        assertThat(getInteger(purpose, "sortOrder")).isEqualTo(expectedSortOrder);
    }

    private Map<String, Object> executeMutation(String mutationName, String input) throws Exception {
        var idField = mutationName.equals("createContactListContactMechanismPurpose") || mutationName.equals("editContactListContactMechanismPurpose") ? "id" : "";
        var result = executeUsingPost("""
                mutation {
                    %s(input: { %s }) {
                        %s
                        commandResult { hasErrors executionErrors { key } }
                    }
                }
                """.formatted(mutationName, input, idField));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data." + mutationName);
    }

    private Map<String, Object> assertMutationSucceeds(String mutationName, String input) throws Exception {
        var payload = executeMutation(mutationName, input);
        assertThat(getBoolean(payload, "commandResult.hasErrors")).as("%s: %s", mutationName, payload).isFalse();
        return payload;
    }

    private void assertExecutionError(String mutationName, String input, ExecutionErrors expectedError) throws Exception {
        var payload = executeMutation(mutationName, input);
        assertThat(getBoolean(payload, "commandResult.hasErrors")).isTrue();
        assertThat(getList(payload, "commandResult.executionErrors")).extracting(error -> error.get("key")).contains(expectedError.name());
    }

    private void assertSelectorError(String selector, ExecutionErrors expectedError) throws Exception {
        assertExecutionError("editContactListContactMechanismPurpose", selector, expectedError);
        assertExecutionError("deleteContactListContactMechanismPurpose", selector, expectedError);
    }

}
