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

import com.echothree.control.user.graphql.server.schema.util.GraphQlSchemaUtils;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLNonNull;
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class ContactListMutationSchemaTest {

    @ParameterizedTest
    @ValueSource(strings = {"Group", "Frequency"})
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
        assertEquals("Group".equals(contactListEntitySuffix),
                editInput.getFieldDefinition(originalNameField).getType() instanceof GraphQLNonNull);
        for(var optionalField : List.of(nameField, "isDefault", "sortOrder", "description")) {
            assertFalse(editInput.getFieldDefinition(optionalField).getType() instanceof GraphQLNonNull);
        }
        var editPayload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(edit.getType());
        assertEquals("String", GraphQLTypeUtil.unwrapAll(editPayload.getFieldDefinition("id").getType()).getName());

        var delete = mutation.getFieldDefinition("delete" + entityName);
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());
        assertEquals("Group".equals(contactListEntitySuffix),
                deleteInput.getFieldDefinition(nameField).getType() instanceof GraphQLNonNull);
    }

    @Test
    public void frequencyEditAndDeleteExposeAnOptionalId() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var mutationName : List.of("editContactListFrequency", "deleteContactListFrequency")) {
            var field = mutation.getFieldDefinition(mutationName);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

            assertEquals("ID", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("id").getType()));
        }
    }

}
