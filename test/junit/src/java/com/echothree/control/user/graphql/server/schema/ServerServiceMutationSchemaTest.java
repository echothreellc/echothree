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

public class ServerServiceMutationSchemaTest {

    private static final List<String> KEY = List.of("serverName", "serviceName");

    @Test
    public void relayMutationsUseOnlyTheNamePairAndAreWritableOnly() {
        var schemas = GraphQlSchemaUtils.getInstance();
        assertNull(schemas.getReadOnlySchema().getMutationType());

        var mutations = schemas.getSchema().getMutationType();
        assertNull(mutations.getFieldDefinition("editServerService"));

        for(var action : List.of("create", "delete")) {
            var field = mutations.getFieldDefinition(action + "ServerService");
            assertNotNull(field);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());
            var payload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());

            assertEquals(KEY.size() + 1, input.getFieldDefinitions().size());
            for(var name : KEY) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition(name).getType()));
            }
            assertNotNull(input.getFieldDefinition("clientMutationId"));
            assertNotNull(payload.getFieldDefinition("clientMutationId"));
            assertNotNull(payload.getFieldDefinition("commandResult"));
            assertNull(payload.getFieldDefinition("id"));
            assertNull(payload.getFieldDefinition("entityInstance"));
        }
    }
}
