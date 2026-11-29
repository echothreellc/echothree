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
import graphql.schema.GraphQLUnionType;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GraphQlSchemaUtilsTest {

    @Test
    public void bothSchemasRegisterAllUnionsWithConcreteMembersAndResolvers() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            for(var name : List.of("AttributeInterface", "DefaultInterface", "ChainActionInterface",
                    "ContactMechanismInterface", "GeoCodeInterface", "PaymentMethodInterface",
                    "PeriodInterface", "TermInterface", "UnitAmountInterface", "LineAmountInterface")) {
                var union = assertInstanceOf(GraphQLUnionType.class, schema.getType(name), name);

                assertFalse(union.getTypes().isEmpty(), name);
                assertNotNull(schema.getCodeRegistry().getTypeResolver(union), name);
                for(var member : union.getTypes()) {
                    assertInstanceOf(GraphQLObjectType.class, member, name);
                    assertSame(schema.getObjectType(member.getName()), member);
                }
            }
        }
        assertNull(schemas.getReadOnlySchema().getMutationType());
        assertNotNull(schemas.getSchema().getMutationType());
    }

    @Test
    public void bothSchemasExposePartyEntityTypePreferences() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var partyEntityType = schema.getObjectType("PartyEntityType");
            assertNotNull(partyEntityType);
            assertEquals("Party", GraphQLTypeUtil.simplePrint(partyEntityType.getFieldDefinition("party").getType()));
            assertEquals("EntityType", GraphQLTypeUtil.simplePrint(partyEntityType.getFieldDefinition("entityType").getType()));
            assertEquals("Boolean!", GraphQLTypeUtil.simplePrint(partyEntityType.getFieldDefinition("confirmDelete").getType()));
            assertEquals("Boolean!", GraphQLTypeUtil.simplePrint(partyEntityType.getFieldDefinition("confirmRemove").getType()));

            var singleQuery = schema.getQueryType().getFieldDefinition("partyEntityType");
            assertSame(partyEntityType, singleQuery.getType());
            assertEquals("String", GraphQLTypeUtil.simplePrint(singleQuery.getArgument("partyName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(singleQuery.getArgument("componentVendorName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(singleQuery.getArgument("entityTypeName").getType()));

            var listQuery = schema.getQueryType().getFieldDefinition("partyEntityTypes");
            var connectionType = GraphQLTypeUtil.simplePrint(listQuery.getType());
            for(var argumentName : List.of("partyName", "componentVendorName", "entityTypeName")) {
                assertEquals("String", GraphQLTypeUtil.simplePrint(listQuery.getArgument(argumentName).getType()));
            }
            for(var parentType : List.of("Party", "EntityType")) {
                var nestedQuery = schema.getObjectType(parentType).getFieldDefinition("partyEntityTypes");
                assertEquals(connectionType, GraphQLTypeUtil.simplePrint(nestedQuery.getType()), parentType);
            }
        }
    }

    @Test
    public void writableSchemaExposesPartyEntityTypeMutations() {
        var schemas = GraphQlSchemaUtils.getInstance();
        var mutationType = schemas.getSchema().getMutationType();
        var inputsByMutation = Map.of(
                "createPartyEntityType", Map.of("partyName", "String", "confirmDelete", "String!", "confirmRemove", "String!"),
                "editPartyEntityType", Map.of("partyName", "String", "confirmDelete", "String", "confirmRemove", "String"),
                "deletePartyEntityType", Map.of("partyName", "String")
        );

        assertNull(schemas.getReadOnlySchema().getMutationType());

        inputsByMutation.forEach((mutationName, inputs) -> {
            var mutation = mutationType.getFieldDefinition(mutationName);
            assertNotNull(mutation, mutationName);

            var input = assertInstanceOf(GraphQLInputObjectType.class,
                    GraphQLTypeUtil.unwrapNonNull(mutation.getArgument("input").getType()), mutationName);
            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("componentVendorName").getType()), mutationName);
            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("entityTypeName").getType()), mutationName);
            assertEquals(inputs.size() + 3, input.getFieldDefinitions().size(), mutationName);

            inputs.forEach((inputName, type) ->
                    assertEquals(type, GraphQLTypeUtil.simplePrint(input.getFieldDefinition(inputName).getType()),
                            mutationName + "." + inputName));
        });
    }

}
