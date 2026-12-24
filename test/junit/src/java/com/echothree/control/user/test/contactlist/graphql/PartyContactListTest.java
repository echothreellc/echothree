// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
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

public class PartyContactListTest extends BaseGraphQlTestCase {

    @Test
    public void mutationsManagePartyContactListByNamesAndId() throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);
        var userVisit = executeUsingPost("query { userVisit { userKey { party { partyName } } } }");
        assertThat(userVisit).doesNotContainKey("errors");
        var partyName = getString(userVisit, "data.userVisit.userKey.party.partyName");
        assertThat(partyName).isNotBlank();

        var contactListName = "TEST_PARTY_LIST_" + UUID.randomUUID().toString().substring(0, 8);
        var contactListSelector = "contactListName: \"%s\"".formatted(contactListName);
        var partySelector = "partyName: \"%s\"".formatted(partyName);
        var relationshipSelector = partySelector + ", " + contactListSelector;
        assertMutationSucceeds("createContactList", contactListSelector + """
                , contactListGroupName: "TEST_CONTACT_LIST_GROUP", contactListTypeName: "TEST_CONTACT_LIST_TYPE",
                defaultPartyContactListStatusChoice: "NEW_ACTIVE", isDefault: "false", sortOrder: "80"
                """);

        try {
            var purpose = ", preferredContactMechanismPurposeName: \"PRIMARY_EMAIL\"";
            assertExecutionError("createPartyContactList", relationshipSelector + purpose,
                    ExecutionErrors.UnknownContactListContactMechanismPurpose);
            var purposeId = getString(assertMutationSucceeds("createContactListContactMechanismPurpose", contactListSelector + """
                    , contactMechanismPurposeName: "PRIMARY_EMAIL", isDefault: "false", sortOrder: "10"
                    """), "id");
            assertThat(purposeId).isNotBlank();

            var id = getString(assertMutationSucceeds("createPartyContactList", relationshipSelector + purpose), "id");
            assertThat(id).isNotBlank();
            var idSelector = "id: \"%s\"".formatted(id);
            assertPartyContactList(relationshipSelector, id, purposeId, "ACTIVE");
            assertExecutionError("createPartyContactList", relationshipSelector, ExecutionErrors.DuplicatePartyContactList);

            var suspendChoice = "partyContactListStatusChoice: \"SUSPEND_ACTIVE\"";
            for(var invalidSelector : List.of("", partySelector, contactListSelector, relationshipSelector + ", " + idSelector,
                    partySelector + ", " + idSelector)) {
                assertExecutionError("editPartyContactList", invalidSelector, ExecutionErrors.InvalidParameterCount);
                assertExecutionError("deletePartyContactList", invalidSelector, ExecutionErrors.InvalidParameterCount);
                assertExecutionError("setPartyContactListStatus", invalidSelector.isEmpty() ? suspendChoice : invalidSelector + ", " + suspendChoice,
                        ExecutionErrors.InvalidParameterCount);
            }
            assertExecutionError("editPartyContactList", "id: \"%s\"".formatted(UUID.randomUUID()), ExecutionErrors.UnknownUuid);
            assertExecutionError("deletePartyContactList", "id: \"%s\"".formatted(purposeId), ExecutionErrors.InvalidEntityType);

            assertThat(getString(assertMutationSucceeds("editPartyContactList", relationshipSelector), "id")).isEqualTo(id);
            assertPartyContactList(idSelector, id, purposeId, "ACTIVE");
            assertExecutionError("editPartyContactList", idSelector + ", preferredContactMechanismPurposeName: \"OTHER_EMAIL\"",
                    ExecutionErrors.UnknownContactListContactMechanismPurpose);
            assertThat(getString(assertMutationSucceeds("editPartyContactList",
                    idSelector + ", preferredContactMechanismPurposeName: null"), "id")).isEqualTo(id);
            assertPartyContactList(relationshipSelector, id, null, "ACTIVE");

            assertExecutionError("setPartyContactListStatus", idSelector + ", partyContactListStatusChoice: \"RESUME_ACTIVE\"",
                    ExecutionErrors.UnknownPartyContactListStatusChoice);
            assertMutationSucceeds("setPartyContactListStatus", idSelector + ", " + suspendChoice);
            assertPartyContactList(relationshipSelector, id, null, "SUSPENDED");
            assertMutationSucceeds("setPartyContactListStatus", relationshipSelector + ", partyContactListStatusChoice: \"RESUME_ACTIVE\"");
            assertPartyContactList(idSelector, id, null, "ACTIVE");

            assertMutationSucceeds("deletePartyContactList", relationshipSelector);
            assertThat(getPartyContactList(relationshipSelector)).isNull();
            assertExecutionError("setPartyContactListStatus", idSelector + ", " + suspendChoice, ExecutionErrors.DeletedUuid);

            var recreatedId = getString(assertMutationSucceeds("createPartyContactList", relationshipSelector), "id");
            assertThat(recreatedId).isNotBlank().isNotEqualTo(id);
            assertMutationSucceeds("deletePartyContactList", "id: \"%s\"".formatted(recreatedId));
            assertThat(getPartyContactList(relationshipSelector)).isNull();
        } finally {
            assertMutationSucceeds("deleteContactList", contactListSelector);
        }
    }

    @Test
    public void statusMutationRequiresAuthorization() throws Exception {
        var payload = executeMutation("setPartyContactListStatus", """
                id: "%s", partyContactListStatusChoice: "SUSPEND_ACTIVE"
                """.formatted(UUID.randomUUID()));
        assertThat(getBoolean(payload, "commandResult.hasErrors")).isTrue();
        assertThat(getBoolean(payload, "commandResult.hasSecurityMessages")).isTrue();
    }

    private Map<String, Object> getPartyContactList(String selector) throws Exception {
        var result = executeUsingPost("""
                query { partyContactList(%s) {
                    id
                    preferredContactListContactMechanismPurpose { id }
                    partyContactListStatus { workflowStep { workflowStepName } }
                } }
                """.formatted(selector));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.partyContactList");
    }

    private void assertPartyContactList(String selector, String id, String purposeId, String workflowStep) throws Exception {
        var partyContactList = getPartyContactList(selector);
        assertThat(getString(partyContactList, "id")).isEqualTo(id);
        var purpose = getMap(partyContactList, "preferredContactListContactMechanismPurpose");
        if(purposeId == null) {
            assertThat(purpose).isNull();
        } else {
            assertThat(getString(purpose, "id")).isEqualTo(purposeId);
        }
        assertThat(getString(partyContactList, "partyContactListStatus.workflowStep.workflowStepName")).isEqualTo(workflowStep);
    }

    private Map<String, Object> executeMutation(String mutationName, String input) throws Exception {
        var idField = switch(mutationName) {
            case "createPartyContactList", "editPartyContactList", "createContactListContactMechanismPurpose" -> "id";
            default -> "";
        };
        var result = executeUsingPost("""
                mutation {
                    %s(input: { %s }) {
                        %s
                        commandResult { hasErrors hasSecurityMessages executionErrors { key } }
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

}
