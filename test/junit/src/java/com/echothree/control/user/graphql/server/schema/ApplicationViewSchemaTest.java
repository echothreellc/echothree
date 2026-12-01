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
import graphql.schema.GraphQLFieldDefinition;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ApplicationViewSchemaTest {

    @Test
    public void applicationViewQueriesExposeNamesAndUuidAndCountedConnections() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var view = query.getFieldDefinition("applicationView");
            assertEquals("ApplicationView", GraphQLTypeUtil.simplePrint(view.getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(view.getArgument("applicationName").getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(view.getArgument("applicationViewName").getType()));
            assertEquals("ID", GraphQLTypeUtil.simplePrint(view.getArgument("id").getType()));
            assertNull(view.getArgument("entityRef"));

            var views = query.getFieldDefinition("applicationViews");
            assertEquals("String!", GraphQLTypeUtil.simplePrint(views.getArgument("applicationName").getType()));
            assertCountedConnection(views);
            assertCountedConnection(schema.getObjectType("Application").getFieldDefinition("applicationViews"));

            var viewType = schema.getObjectType("ApplicationView");
            assertEquals("Boolean!", GraphQLTypeUtil.simplePrint(viewType.getFieldDefinition("requiresContext").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(viewType.getFieldDefinition("description").getType()));
            assertEquals("ApplicationViewDescription", GraphQLTypeUtil.simplePrint(viewType.getFieldDefinition("applicationViewDescription").getType()));
            assertCountedConnection(viewType.getFieldDefinition("applicationViewDescriptions"));
        }
    }

    @Test
    public void applicationViewMutationsUseRelayInputs() {
        var mutationType = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        for(var action : List.of("create", "edit", "delete")) {
            var mutation = mutationType.getFieldDefinition(action + "ApplicationView");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
            var result = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(mutation.getType());
            assertNotNull(input.getFieldDefinition("clientMutationId"));
            assertNotNull(result.getFieldDefinition("clientMutationId"));
            assertNotNull(result.getFieldDefinition("commandResult"));
            assertNull(input.getFieldDefinition("entityRef"));

            switch(action) {
                case "create" -> {
                    assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("applicationName").getType()));
                    assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("applicationViewName").getType()));
                    assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("requiresContext").getType()));
                    assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("contextComponentVendorName").getType()));
                    assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("contextEntityTypeName").getType()));
                }
                case "edit" -> {
                    assertEquals("ID", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("id").getType()));
                    assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("originalApplicationViewName").getType()));
                    assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("requiresContext").getType()));
                }
                case "delete" -> {
                    assertEquals("ID", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("id").getType()));
                    assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("applicationViewName").getType()));
                }
            }
        }
    }

    private void assertCountedConnection(GraphQLFieldDefinition field) {
        assertNotNull(field.getArgument("first"));
        assertNotNull(field.getArgument("after"));
        var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
        assertNotNull(connection.getFieldDefinition("totalCount"));
        assertNotNull(connection.getFieldDefinition("edges"));
    }

}
