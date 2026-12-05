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
import graphql.schema.GraphQLTypeUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EntityTypeSchemaTest {

    @ParameterizedTest
    @CsvSource({
            "createEntityType, entityTypeName, true",
            "editEntityType, originalEntityTypeName, false",
            "deleteEntityType, entityTypeName, false"
    })
    public void mutationsExposeOptionalVendorAndIdInputs(String mutationName, String entityTypeNameField, boolean entityTypeNameRequired) {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType().getFieldDefinition(mutationName);
        var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
        var entityTypeNameInput = input.getFieldDefinition(entityTypeNameField).getType();

        assertEquals(Scalars.GraphQLString, input.getFieldDefinition("componentVendorName").getType());
        assertEquals(entityTypeNameRequired, entityTypeNameInput instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLString, GraphQLTypeUtil.unwrapAll(entityTypeNameInput));
        assertEquals(Scalars.GraphQLID, input.getFieldDefinition("id").getType());
        assertNull(input.getFieldDefinition("entityRef"));
    }

}
