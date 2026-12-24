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

public class ContentWebAddressServerSchemaTest {

    private static final List<String> KEY = List.of("contentWebAddressName", "serverName");

    @Test
    public void serverMappingsUseBothHostnamesAndTheSameConnectionInBothSchemas() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var mapping = query.getFieldDefinition("contentWebAddressServer");

            assertEquals("ContentWebAddressServer", GraphQLTypeUtil.simplePrint(mapping.getType()));
            assertEquals(KEY.size(), mapping.getArguments().size());
            for(var field : KEY) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(mapping.getArgument(field).getType()));
            }

            var type = schema.getObjectType("ContentWebAddressServer");
            assertEquals("ContentWebAddress", GraphQLTypeUtil.simplePrint(type.getFieldDefinition("contentWebAddress").getType()));
            assertEquals("Server", GraphQLTypeUtil.simplePrint(type.getFieldDefinition("server").getType()));
            assertNull(type.getFieldDefinition("id"));
            assertNull(type.getFieldDefinition("entityInstance"));

            var servers = query.getFieldDefinition("contentWebAddressServers");
            var byAddress = schema.getObjectType("ContentWebAddress").getFieldDefinition("contentWebAddressServers");
            var byServer = schema.getObjectType("Server").getFieldDefinition("contentWebAddressServers");
            for(var key : KEY) {
                assertEquals("String", GraphQLTypeUtil.simplePrint(servers.getArgument(key).getType()));
                assertNull(byAddress.getArgument(key));
                assertNull(byServer.getArgument(key));
            }

            for(var field : List.of(servers, byAddress, byServer)) {
                assertEquals(GraphQLTypeUtil.simplePrint(servers.getType()), GraphQLTypeUtil.simplePrint(field.getType()));
                assertNotNull(field.getArgument("first"));
                assertNotNull(field.getArgument("after"));
                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                var edge = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(connection.getFieldDefinition("edges").getType());
                assertEquals(type, GraphQLTypeUtil.unwrapAll(edge.getFieldDefinition("node").getType()));
            }
        }
    }


    @Test
    public void relayMutationsUseOnlyTheHostnamePairAndAreWritableOnly() {
        var schemas = GraphQlSchemaUtils.getInstance();
        assertNull(schemas.getReadOnlySchema().getMutationType());

        var mutations = schemas.getSchema().getMutationType();
        assertNull(mutations.getFieldDefinition("editContentWebAddressServer"));

        for(var action : List.of("create", "delete")) {
            var field = mutations.getFieldDefinition(action + "ContentWebAddressServer");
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
