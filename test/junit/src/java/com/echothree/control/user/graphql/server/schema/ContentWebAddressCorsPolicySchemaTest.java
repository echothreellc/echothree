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

public class ContentWebAddressCorsPolicySchemaTest {

    private static final List<String> KEY = List.of("contentWebAddressName", "serviceName");

    @Test
    public void policyQueriesAndAddressRelationshipUseTheSameConnectionInBothSchemas() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var policy = query.getFieldDefinition("contentWebAddressCorsPolicy");

            assertEquals("ContentWebAddressCorsPolicy", GraphQLTypeUtil.simplePrint(policy.getType()));
            assertEquals(KEY.size(), policy.getArguments().size());
            for(var field : KEY) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(policy.getArgument(field).getType()));
            }

            var type = schema.getObjectType("ContentWebAddressCorsPolicy");
            assertEquals("ContentWebAddress", GraphQLTypeUtil.simplePrint(type.getFieldDefinition("contentWebAddress").getType()));
            assertEquals("Service", GraphQLTypeUtil.simplePrint(type.getFieldDefinition("service").getType()));
            var service = schema.getObjectType("Service");
            assertEquals("String!", GraphQLTypeUtil.simplePrint(service.getFieldDefinition("serviceName").getType()));
            assertEquals("Int!", GraphQLTypeUtil.simplePrint(service.getFieldDefinition("port").getType()));
            assertEquals("Protocol", GraphQLTypeUtil.simplePrint(service.getFieldDefinition("protocol").getType()));
            var protocol = schema.getObjectType("Protocol");
            assertEquals("String!", GraphQLTypeUtil.simplePrint(protocol.getFieldDefinition("protocolName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(protocol.getFieldDefinition("description").getType()));
            assertEquals("Boolean!", GraphQLTypeUtil.simplePrint(protocol.getFieldDefinition("isDefault").getType()));
            assertEquals("Int!", GraphQLTypeUtil.simplePrint(protocol.getFieldDefinition("sortOrder").getType()));
            assertNull(type.getFieldDefinition("serviceName"));
            assertNull(type.getFieldDefinition("port"));
            assertNull(type.getFieldDefinition("allowCredentials"));

            var policies = query.getFieldDefinition("contentWebAddressCorsPolicies");
            var related = schema.getObjectType("ContentWebAddress").getFieldDefinition("contentWebAddressCorsPolicies");
            assertEquals("String!", GraphQLTypeUtil.simplePrint(policies.getArgument("contentWebAddressName").getType()));
            assertNull(related.getArgument("contentWebAddressName"));
            assertEquals(GraphQLTypeUtil.simplePrint(policies.getType()), GraphQLTypeUtil.simplePrint(related.getType()));

            for(var field : List.of(policies, related)) {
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
    public void relayMutationsOnlyGrantAndRevokeCompleteOrigins() {
        var schemas = GraphQlSchemaUtils.getInstance();
        assertNull(schemas.getReadOnlySchema().getMutationType());

        assertNull(schemas.getSchema().getMutationType().getFieldDefinition("editContentWebAddressCorsPolicy"));

        for(var action : List.of("create", "delete")) {
            var mutation = schemas.getSchema().getMutationType().getFieldDefinition(action + "ContentWebAddressCorsPolicy");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());

            for(var field : KEY) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition(field).getType()));
            }
            assertNull(input.getFieldDefinition("port"));
            assertNull(input.getFieldDefinition("allowCredentials"));
            assertNull(input.getFieldDefinition("entityRef"));
            assertNotNull(input.getFieldDefinition("clientMutationId"));
            var payload = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(mutation.getType());
            assertNotNull(payload.getFieldDefinition("commandResult"));
            assertNotNull(payload.getFieldDefinition("clientMutationId"));
        }
    }
}
