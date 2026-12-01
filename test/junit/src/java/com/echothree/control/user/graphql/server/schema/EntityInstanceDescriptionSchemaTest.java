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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EntityInstanceDescriptionSchemaTest {

    @Test
    public void queriesExposeExactAndPaginatedDescriptionReads() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var entityInstance = schema.getObjectType("EntityInstance");
            var exact = query.getFieldDefinition("entityInstanceDescription");

            assertEquals("EntityInstanceDescription", GraphQLTypeUtil.unwrapAll(exact.getType()).getName());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("id").getType());
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(exact.getArgument("id").getType()).getName());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("languageIsoName").getType());
            assertNull(exact.getArgument("entityRef"));

            var selected = entityInstance.getFieldDefinition("entityInstanceDescription");
            assertEquals("EntityInstanceDescription", GraphQLTypeUtil.unwrapAll(selected.getType()).getName());
            assertFalse(selected.getType() instanceof GraphQLNonNull);
            assertNotNull(entityInstance.getFieldDefinition("description"));

            var rootList = query.getFieldDefinition("entityInstanceDescriptions");
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(rootList.getArgument("id").getType()).getName());
            assertFalse(rootList.getArgument("id").getType() instanceof GraphQLNonNull);
            assertFalse(rootList.getArgument("languageIsoName").getType() instanceof GraphQLNonNull);
            assertNull(rootList.getArgument("entityRef"));

            for(var descriptions : List.of(rootList, entityInstance.getFieldDefinition("entityInstanceDescriptions"))) {
                assertInstanceOf(GraphQLNonNull.class, descriptions.getType());
                assertNotNull(descriptions.getArgument("first"));
                assertNotNull(descriptions.getArgument("after"));

                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(descriptions.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }

            var description = schema.getObjectType("EntityInstanceDescription");
            assertEquals("EntityInstance", GraphQLTypeUtil.unwrapAll(description.getFieldDefinition("entityInstance").getType()).getName());
            var language = description.getFieldDefinition("language");
            assertEquals("Language", GraphQLTypeUtil.unwrapAll(language.getType()).getName());
            assertFalse(language.getType() instanceof GraphQLNonNull);
            assertNull(description.getFieldDefinition("languageIsoName"));
            assertInstanceOf(GraphQLNonNull.class, description.getFieldDefinition("description").getType());
        }
    }

    @Test
    public void editEntityInstanceRequiresAnIdAndAcceptsAnOptionalDescription() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var edit = mutation.getFieldDefinition("editEntityInstance");
        var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());

        assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("id").getType());
        assertEquals("ID", GraphQLTypeUtil.unwrapAll(input.getFieldDefinition("id").getType()).getName());
        assertFalse(input.getFieldDefinition("description").getType() instanceof GraphQLNonNull);
        assertNull(input.getFieldDefinition("entityRef"));
        assertNull(input.getFieldDefinition("languageIsoName"));
    }

    @Test
    public void mutationsExposeRequiredIdentifiersAndDescriptionInput() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var action : List.of("create", "edit", "delete")) {
            var field = mutation.getFieldDefinition(action + "EntityInstanceDescription");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("id").getType());
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(input.getFieldDefinition("id").getType()).getName());
            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("languageIsoName").getType());
            assertNull(input.getFieldDefinition("entityRef"));

            var description = input.getFieldDefinition("description");
            switch(action) {
                case "create" -> assertInstanceOf(GraphQLNonNull.class, description.getType());
                case "edit" -> assertFalse(description.getType() instanceof GraphQLNonNull);
                case "delete" -> assertNull(description);
            }
        }
    }

}
