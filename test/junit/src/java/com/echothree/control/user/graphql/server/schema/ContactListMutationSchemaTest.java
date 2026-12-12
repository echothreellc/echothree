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

package com.echothree.control.user.graphql.server.schema;

import com.echothree.control.user.contactlist.common.form.ContactListFormFactory;
import com.echothree.control.user.contactlist.common.spec.ContactListSpecFactory;
import com.echothree.control.user.graphql.server.schema.util.GraphQlSchemaUtils;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLNonNull;
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class ContactListMutationSchemaTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "Group", "Frequency", "Type"})
    public void mutationsExposeRequiredNamesOptionalEditFieldsAndIds(String contactListEntitySuffix) {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var entityName = "ContactList" + contactListEntitySuffix;
        var nameField = "contactList" + contactListEntitySuffix + "Name";
        var originalNameField = "original" + entityName + "Name";

        var create = mutation.getFieldDefinition("create" + entityName);
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());
        for(var requiredField : List.of(nameField, "isDefault", "sortOrder")) {
            assertInstanceOf(GraphQLNonNull.class, createInput.getFieldDefinition(requiredField).getType());
        }
        assertFalse(createInput.getFieldDefinition("description").getType() instanceof GraphQLNonNull);
        var createPayload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(create.getType());
        assertEquals("String", GraphQLTypeUtil.unwrapAll(createPayload.getFieldDefinition("id").getType()).getName());

        var edit = mutation.getFieldDefinition("edit" + entityName);
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());
        assertEquals("ID", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition("id").getType()));
        for(var optionalField : List.of(originalNameField, nameField, "isDefault", "sortOrder", "description")) {
            assertFalse(editInput.getFieldDefinition(optionalField).getType() instanceof GraphQLNonNull);
        }
        var editPayload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(edit.getType());
        assertEquals("String", GraphQLTypeUtil.unwrapAll(editPayload.getFieldDefinition("id").getType()).getName());

        var delete = mutation.getFieldDefinition("delete" + entityName);
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());
        assertEquals("ID", GraphQLTypeUtil.simplePrint(deleteInput.getFieldDefinition("id").getType()));
        assertFalse(deleteInput.getFieldDefinition(nameField).getType() instanceof GraphQLNonNull);
    }

    @ParameterizedTest
    @CsvSource({
        "PartyType, partyTypeName, ''",
        "PartyType, partyTypeName, Group",
        "CustomerType, customerTypeName, ''",
        "CustomerType, customerTypeName, Group"
    })
    public void contactListAssociationMutationsIdentifyTheAssociationByBothNames(String ownerEntityName, String ownerNameField,
            String contactListSuffix) {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var operation : List.of("create", "edit", "delete")) {
            var field = mutation.getFieldDefinition(operation + ownerEntityName + "ContactList" + contactListSuffix);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition(ownerNameField).getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("contactList" + contactListSuffix + "Name").getType()));
            if(!operation.equals("delete")) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("addWhenCreated").getType()));
            }

            var payload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
            assertEquals("CommandResult!", GraphQLTypeUtil.simplePrint(payload.getFieldDefinition("commandResult").getType()));
            assertNull(payload.getFieldDefinition("id"));
        }
    }

    @Test
    public void contactListMutationsExposeRelationshipsAndDefaultStatus() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var create = mutation.getFieldDefinition("createContactList");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());
        var edit = mutation.getFieldDefinition("editContactList");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());

        for(var field : List.of("contactListGroupName", "contactListTypeName", "defaultPartyContactListStatusChoice")) {
            assertEquals("String!", GraphQLTypeUtil.simplePrint(createInput.getFieldDefinition(field).getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition(field).getType()));
        }
        assertEquals("String", GraphQLTypeUtil.simplePrint(createInput.getFieldDefinition("contactListFrequencyName").getType()));
        assertEquals("String", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition("contactListFrequencyName").getType()));
    }

    @Test
    public void contactListContactMechanismPurposeMutationsExposeNamesAndStableIds() {
        var schema = GraphQlSchemaUtils.getInstance().getSchema();
        var mutation = schema.getMutationType();
        var create = mutation.getFieldDefinition("createContactListContactMechanismPurpose");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());
        for(var field : List.of("contactListName", "contactMechanismPurposeName", "isDefault", "sortOrder")) {
            assertEquals("String!", GraphQLTypeUtil.simplePrint(createInput.getFieldDefinition(field).getType()));
        }

        var edit = mutation.getFieldDefinition("editContactListContactMechanismPurpose");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());
        for(var field : List.of("contactListName", "contactMechanismPurposeName", "isDefault", "sortOrder")) {
            assertEquals("String", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition(field).getType()));
        }
        assertEquals("ID", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition("id").getType()));

        var delete = mutation.getFieldDefinition("deleteContactListContactMechanismPurpose");
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());
        for(var field : List.of("contactListName", "contactMechanismPurposeName")) {
            assertEquals("String", GraphQLTypeUtil.simplePrint(deleteInput.getFieldDefinition(field).getType()));
        }
        assertEquals("ID", GraphQLTypeUtil.simplePrint(deleteInput.getFieldDefinition("id").getType()));

        for(var field : List.of(create, edit)) {
            var payload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
            assertEquals("String", GraphQLTypeUtil.simplePrint(payload.getFieldDefinition("id").getType()));
        }
        var deletePayload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(delete.getType());
        assertEquals("CommandResult!", GraphQLTypeUtil.simplePrint(deletePayload.getFieldDefinition("commandResult").getType()));
        assertNotNull(schema.getObjectType("ContactListContactMechanismPurpose").getFieldDefinition("id"));
    }

    @Test
    public void partyContactListMutationsExposeSelectorsPreferredPurposeAndStatusChoice() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var operation : List.of("createPartyContactList", "editPartyContactList", "deletePartyContactList", "setPartyContactListStatus")) {
            var field = mutation.getFieldDefinition(operation);
            assertNotNull(field, operation);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());
            var payload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
            var requiredNames = operation.equals("createPartyContactList");
            var returnsId = requiredNames || operation.equals("editPartyContactList");
            var nameType = requiredNames ? "String!" : "String";

            assertEquals(nameType, GraphQLTypeUtil.simplePrint(input.getFieldDefinition("partyName").getType()));
            assertEquals(nameType, GraphQLTypeUtil.simplePrint(input.getFieldDefinition("contactListName").getType()));
            assertNull(input.getFieldDefinition("entityRef"));
            if(requiredNames) {
                assertNull(input.getFieldDefinition("id"));
            } else {
                assertEquals("ID", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("id").getType()));
            }
            if(returnsId) {
                assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("preferredContactMechanismPurposeName").getType()));
                assertEquals("String", GraphQLTypeUtil.simplePrint(payload.getFieldDefinition("id").getType()));
            }
            if(operation.equals("setPartyContactListStatus")) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("partyContactListStatusChoice").getType()));
            }
            assertEquals("CommandResult!", GraphQLTypeUtil.simplePrint(payload.getFieldDefinition("commandResult").getType()));
        }
    }

    @Test
    public void contactListTypeMutationsExposeChainNamesAndSolicitationFlag() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var create = mutation.getFieldDefinition("createContactListType");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());
        var edit = mutation.getFieldDefinition("editContactListType");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());

        assertEquals("String!", GraphQLTypeUtil.simplePrint(createInput.getFieldDefinition("usedForSolicitation").getType()));
        assertEquals("String", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition("usedForSolicitation").getType()));
        for(var chainNameField : List.of("confirmationRequestChainName", "subscribeChainName", "unsubscribeChainName")) {
            assertEquals("String", GraphQLTypeUtil.simplePrint(createInput.getFieldDefinition(chainNameField).getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(editInput.getFieldDefinition(chainNameField).getType()));
        }
    }

    @Test
    public void groupCommandFormsCarryTheTargetSelector() {
        var groupName = "NEWSLETTERS";
        var uuid = "c20fef36-8c15-49cc-8d5b-97b9d851e86a";
        var spec = ContactListSpecFactory.getContactListGroupUniversalSpec();
        var editForm = ContactListFormFactory.getEditContactListGroupForm();
        var deleteForm = ContactListFormFactory.getDeleteContactListGroupForm();

        spec.setContactListGroupName(groupName);
        editForm.setSpec(spec);
        deleteForm.setContactListGroupName(groupName);
        assertEquals(groupName, editForm.getSpec().getContactListGroupName());
        assertEquals(groupName, deleteForm.getContactListGroupName());

        spec.setContactListGroupName(null);
        spec.setUuid(uuid);
        deleteForm.setContactListGroupName(null);
        deleteForm.setUuid(uuid);
        assertEquals(uuid, editForm.getSpec().getUuid());
        assertEquals(uuid, deleteForm.getUuid());
    }

}
