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

public class ApplicationSchemaTest {

    @Test
    public void queriesExposeApplicationAndCountedConnection() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var application = query.getFieldDefinition("application");

            assertEquals("Application", GraphQLTypeUtil.unwrapAll(application.getType()).getName());
            assertFalse(application.getArgument("applicationName").getType() instanceof GraphQLNonNull);
            assertFalse(application.getArgument("id").getType() instanceof GraphQLNonNull);
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(application.getArgument("id").getType()).getName());
            assertNull(application.getArgument("entityRef"));

            var applicationType = schema.getObjectType("Application");
            for(var field : List.of("applicationName", "isDefault", "sortOrder", "description")) {
                assertInstanceOf(GraphQLNonNull.class, applicationType.getFieldDefinition(field).getType());
            }

            var applications = query.getFieldDefinition("applications");
            assertInstanceOf(GraphQLNonNull.class, applications.getType());
            assertNotNull(applications.getArgument("first"));
            assertNotNull(applications.getArgument("after"));

            var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(applications.getType());
            assertNotNull(connection.getFieldDefinition("totalCount"));
            assertNotNull(connection.getFieldDefinition("edges"));
        }
    }

}
