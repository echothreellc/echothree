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
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PartyEntityInstancePositionSchemaTest {

    @Test
    public void positionsUseBackingIdsAndDecimalStrings() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var positions = query.getFieldDefinition("partyEntityInstancePositions");
            assertEquals("String", GraphQLTypeUtil.simplePrint(positions.getArgument("partyName").getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(positions.getArgument("applicationName").getType()));
            assertEquals("ID", GraphQLTypeUtil.simplePrint(positions.getArgument("entityInstanceId").getType()));
            assertNull(positions.getArgument("entityRef"));
            assertNotNull(positions.getArgument("first"));
            assertNotNull(positions.getArgument("after"));
            var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(positions.getType());
            assertNotNull(connection.getFieldDefinition("totalCount"));
            assertNotNull(connection.getFieldDefinition("edges"));

            for(var parent : List.of("Party", "Application", "EntityInstance")) {
                var relatedPositions = schema.getObjectType(parent).getFieldDefinition("partyEntityInstancePositions");
                assertNotNull(relatedPositions.getArgument("first"));
                assertNotNull(relatedPositions.getArgument("after"));

                var relatedConnection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(relatedPositions.getType());
                assertNotNull(relatedConnection.getFieldDefinition("totalCount"));
                assertNotNull(relatedConnection.getFieldDefinition("edges"));
            }

            var currentPosition = schema.getObjectType("EntityInstance").getFieldDefinition("partyEntityInstancePosition");
            assertEquals("PartyEntityInstancePosition", GraphQLTypeUtil.simplePrint(currentPosition.getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(currentPosition.getArgument("applicationName").getType()));
            assertEquals(1, currentPosition.getArguments().size());

            var exact = query.getFieldDefinition("partyEntityInstancePosition");
            assertEquals("String", GraphQLTypeUtil.simplePrint(exact.getArgument("partyName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(exact.getArgument("applicationName").getType()));
            assertEquals("ID!", GraphQLTypeUtil.simplePrint(exact.getArgument("entityInstanceId").getType()));
            assertNull(exact.getArgument("entityRef"));

            var position = schema.getObjectType("PartyEntityInstancePosition");
            assertEquals("Party", GraphQLTypeUtil.simplePrint(position.getFieldDefinition("party").getType()));
            assertEquals("Application", GraphQLTypeUtil.simplePrint(position.getFieldDefinition("application").getType()));
            assertEquals("EntityInstance", GraphQLTypeUtil.simplePrint(position.getFieldDefinition("entityInstance").getType()));
            assertNull(position.getFieldDefinition("entityInstanceId"));
            for(var coordinate : List.of("x", "y", "z")) {
                var field = position.getFieldDefinition(coordinate);

                assertEquals("String!", GraphQLTypeUtil.simplePrint(field.getType()));
                assertEquals(coordinate + " coordinate", field.getDescription());
            }
        }

        var mutations = schemas.getSchema().getMutationType();
        for(var action : List.of("create", "edit", "delete")) {
            var mutation = mutations.getFieldDefinition(action + "PartyEntityInstancePosition");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("applicationName").getType()));
            assertEquals("ID!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("entityInstanceId").getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("partyName").getType()));
            assertNull(input.getFieldDefinition("entityRef"));
            assertNotNull(input.getFieldDefinition("clientMutationId"));
            for(var coordinate : List.of("x", "y", "z")) {
                var field = input.getFieldDefinition(coordinate);

                switch(action) {
                    case "create" -> assertEquals("String!", GraphQLTypeUtil.simplePrint(field.getType()));
                    case "edit" -> assertEquals("String", GraphQLTypeUtil.simplePrint(field.getType()));
                    case "delete" -> assertNull(field);
                }
            }
            var result = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(mutation.getType());
            assertNotNull(result.getFieldDefinition("commandResult"));
            if(action.equals("edit")) {
                assertNull(result.getFieldDefinition("partyEntityInstancePosition"));
            }
        }
        assertNull(mutations.getFieldDefinition("upsertPartyEntityInstancePositions"));
    }

}
