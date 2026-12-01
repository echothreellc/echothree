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

public class PartyApplicationViewCameraSchemaTest {

    @Test
    public void camerasUseBackingContextIdsAndDecimalStrings() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var cameras = query.getFieldDefinition("partyApplicationViewCameras");
            assertEquals("String", GraphQLTypeUtil.simplePrint(cameras.getArgument("partyName").getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(cameras.getArgument("applicationName").getType()));
            assertEquals("String", GraphQLTypeUtil.simplePrint(cameras.getArgument("applicationViewName").getType()));
            assertEquals("ID", GraphQLTypeUtil.simplePrint(cameras.getArgument("contextId").getType()));
            assertNull(cameras.getArgument("contextEntityInstanceId"));
            assertNull(cameras.getArgument("entityRef"));
            assertNotNull(cameras.getArgument("first"));
            assertNotNull(cameras.getArgument("after"));
            var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(cameras.getType());
            assertNotNull(connection.getFieldDefinition("totalCount"));
            assertNotNull(connection.getFieldDefinition("edges"));

            for(var parent : List.of("Party", "ApplicationView", "EntityInstance")) {
                var relatedCameras = schema.getObjectType(parent).getFieldDefinition("partyApplicationViewCameras");
                assertNotNull(relatedCameras.getArgument("first"));
                assertNotNull(relatedCameras.getArgument("after"));

                var relatedConnection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(relatedCameras.getType());
                assertNotNull(relatedConnection.getFieldDefinition("totalCount"));
                assertNotNull(relatedConnection.getFieldDefinition("edges"));
            }

            var currentCamera = schema.getObjectType("EntityInstance").getFieldDefinition("partyApplicationViewCamera");
            assertEquals("PartyApplicationViewCamera", GraphQLTypeUtil.simplePrint(currentCamera.getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(currentCamera.getArgument("applicationName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(currentCamera.getArgument("applicationViewName").getType()));
            assertEquals(2, currentCamera.getArguments().size());

            var exact = query.getFieldDefinition("partyApplicationViewCamera");
            assertEquals("String", GraphQLTypeUtil.simplePrint(exact.getArgument("partyName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(exact.getArgument("applicationName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(exact.getArgument("applicationViewName").getType()));
            assertEquals("ID", GraphQLTypeUtil.simplePrint(exact.getArgument("contextId").getType()));
            assertNull(exact.getArgument("contextEntityInstanceId"));
            assertNull(exact.getArgument("entityRef"));

            var camera = schema.getObjectType("PartyApplicationViewCamera");
            assertEquals("Party", GraphQLTypeUtil.simplePrint(camera.getFieldDefinition("party").getType()));
            assertEquals("ApplicationView", GraphQLTypeUtil.simplePrint(camera.getFieldDefinition("applicationView").getType()));
            assertEquals("EntityInstance", GraphQLTypeUtil.simplePrint(camera.getFieldDefinition("contextEntityInstance").getType()));
            assertNull(camera.getFieldDefinition("contextEntityInstanceId"));
            for(var poseField : List.of("targetX", "targetY", "targetZ", "yaw", "pitch", "zoom", "panX", "panY")) {
                var field = camera.getFieldDefinition(poseField);

                assertEquals("String!", GraphQLTypeUtil.simplePrint(field.getType()));
            }
        }

        var mutations = schemas.getSchema().getMutationType();
        for(var action : List.of("create", "edit", "delete")) {
            var mutation = mutations.getFieldDefinition(action + "PartyApplicationViewCamera");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("applicationName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("applicationViewName").getType()));
            assertEquals("ID", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("contextId").getType()));
            assertNull(input.getFieldDefinition("contextEntityInstanceId"));
            assertEquals("String", GraphQLTypeUtil.simplePrint(input.getFieldDefinition("partyName").getType()));
            assertNull(input.getFieldDefinition("entityRef"));
            assertNotNull(input.getFieldDefinition("clientMutationId"));
            for(var poseField : List.of("targetX", "targetY", "targetZ", "yaw", "pitch", "zoom", "panX", "panY")) {
                var field = input.getFieldDefinition(poseField);

                switch(action) {
                    case "create" -> assertEquals("String!", GraphQLTypeUtil.simplePrint(field.getType()));
                    case "edit" -> assertEquals("String", GraphQLTypeUtil.simplePrint(field.getType()));
                    case "delete" -> assertNull(field);
                }
            }
            var result = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(mutation.getType());
            assertNotNull(result.getFieldDefinition("commandResult"));
            assertNotNull(result.getFieldDefinition("clientMutationId"));
        }
    }

}
