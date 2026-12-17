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
import graphql.Scalars;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLNonNull;
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ServiceMutationSchemaTest {

    @Test
    public void mutationsExposeServiceInputsAndResults() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var create = mutation.getFieldDefinition("createService");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());

        for(var field : List.of("serviceName", "port", "protocolName", "isDefault", "sortOrder")) {
            assertInstanceOf(GraphQLNonNull.class, createInput.getFieldDefinition(field).getType());
        }
        assertFalse(createInput.getFieldDefinition("description").getType() instanceof GraphQLNonNull);
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(create.getType())).getFieldDefinition("id"));

        var edit = mutation.getFieldDefinition("editService");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());

        assertFalse(editInput.getFieldDefinition("originalServiceName").getType() instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLID, editInput.getFieldDefinition("id").getType());
        assertNull(editInput.getFieldDefinition("entityRef"));
        for(var field : List.of("serviceName", "port", "protocolName", "isDefault", "sortOrder", "description")) {
            assertFalse(editInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(edit.getType())).getFieldDefinition("id"));

        var delete = mutation.getFieldDefinition("deleteService");
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());

        assertFalse(deleteInput.getFieldDefinition("serviceName").getType() instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLID, deleteInput.getFieldDefinition("id").getType());
        assertNull(deleteInput.getFieldDefinition("entityRef"));
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(delete.getType())).getFieldDefinition("commandResult"));
    }

    @Test
    public void descriptionMutationsExposeTheirRequiredKeyAndDescriptionInput() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var action : List.of("create", "edit", "delete")) {
            var field = mutation.getFieldDefinition(action + "ServiceDescription");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("serviceName").getType());
            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("languageIsoName").getType());

            var description = input.getFieldDefinition("description");
            switch(action) {
                case "create", "edit" -> assertInstanceOf(GraphQLNonNull.class, description.getType());
                case "delete" -> assertNull(description);
            }
        }
    }

    @Test
    public void serviceMutationsAreWritableOnlyAndExposeRelayPayloads() {
        var schemas = GraphQlSchemaUtils.getInstance();
        assertNull(schemas.getReadOnlySchema().getMutationType());

        var mutation = schemas.getSchema().getMutationType();
        assertNull(mutation.getFieldDefinition("setDefaultService"));
        for(var name : List.of("createService", "editService", "deleteService",
                "createServiceDescription", "editServiceDescription", "deleteServiceDescription")) {
            var field = mutation.getFieldDefinition(name);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());
            var payload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());

            assertNotNull(input.getFieldDefinition("clientMutationId"));
            assertNotNull(payload.getFieldDefinition("clientMutationId"));
            assertNotNull(payload.getFieldDefinition("commandResult"));
        }
    }

}
