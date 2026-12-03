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
    public void mutationsExposeApplicationInputsAndResults() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var create = mutation.getFieldDefinition("createApplication");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());

        for(var field : List.of("applicationName", "isDefault", "sortOrder")) {
            assertInstanceOf(GraphQLNonNull.class, createInput.getFieldDefinition(field).getType());
        }
        assertFalse(createInput.getFieldDefinition("description").getType() instanceof GraphQLNonNull);
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(create.getType())).getFieldDefinition("id"));

        var edit = mutation.getFieldDefinition("editApplication");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());

        for(var field : List.of("originalApplicationName", "applicationName", "isDefault", "sortOrder", "description")) {
            assertFalse(editInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertEquals(Scalars.GraphQLID, editInput.getFieldDefinition("id").getType());
        assertNull(editInput.getFieldDefinition("entityRef"));
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(edit.getType())).getFieldDefinition("id"));

        var delete = mutation.getFieldDefinition("deleteApplication");
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());

        assertFalse(deleteInput.getFieldDefinition("applicationName").getType() instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLID, deleteInput.getFieldDefinition("id").getType());
        assertNull(deleteInput.getFieldDefinition("entityRef"));
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(delete.getType())).getFieldDefinition("commandResult"));
    }

    @Test
    public void descriptionMutationsExposeTheirRequiredKeyAndDescriptionInput() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var type : List.of("ApplicationDescription", "ApplicationEditorUseDescription")) {
            for(var action : List.of("create", "edit", "delete")) {
                var field = mutation.getFieldDefinition(action + type);
                var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

                assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("applicationName").getType());
                assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("languageIsoName").getType());
                if(type.equals("ApplicationEditorUseDescription")) {
                    assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("applicationEditorUseName").getType());
                }

                var description = input.getFieldDefinition("description");
                switch(action) {
                    case "create", "edit" -> assertInstanceOf(GraphQLNonNull.class, description.getType());
                    case "delete" -> assertNull(description);
                }
            }
        }
    }

    @Test
    public void applicationEditorMutationsExposeTheirCompositeKeyAndEditableFields() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var action : List.of("create", "edit", "delete")) {
            var field = mutation.getFieldDefinition(action + "ApplicationEditor");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

            if(action.equals("create")) {
                assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("applicationName").getType());
                assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("editorName").getType());
                assertNull(input.getFieldDefinition("id"));
            } else {
                for(var argument : List.of("applicationName", "editorName", "id")) {
                    assertFalse(input.getFieldDefinition(argument).getType() instanceof GraphQLNonNull);
                }
                assertEquals("ID", GraphQLTypeUtil.unwrapAll(input.getFieldDefinition("id").getType()).getName());
            }
            assertNull(input.getFieldDefinition("entityRef"));

            for(var value : List.of("isDefault", "sortOrder")) {
                var fieldDefinition = input.getFieldDefinition(value);
                switch(action) {
                    case "create" -> assertInstanceOf(GraphQLNonNull.class, fieldDefinition.getType());
                    case "edit" -> assertFalse(fieldDefinition.getType() instanceof GraphQLNonNull);
                    case "delete" -> assertNull(fieldDefinition);
                }
            }

            var result = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
            assertNotNull(result.getFieldDefinition("commandResult"));
            if(!action.equals("delete")) {
                assertNotNull(result.getFieldDefinition("id"));
            }
        }
    }

    @Test
    public void applicationEditorUseMutationsAcceptAlternativeIdentifiers() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var create = mutation.getFieldDefinition("createApplicationEditorUse");
        var edit = mutation.getFieldDefinition("editApplicationEditorUse");
        var delete = mutation.getFieldDefinition("deleteApplicationEditorUse");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());

        for(var field : List.of("applicationName", "applicationEditorUseName", "isDefault", "sortOrder")) {
            assertInstanceOf(GraphQLNonNull.class, createInput.getFieldDefinition(field).getType());
        }
        for(var field : List.of("defaultEditorName", "defaultHeight", "defaultWidth", "description")) {
            assertFalse(createInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(create.getType())).getFieldDefinition("id"));

        for(var input : List.of(editInput, deleteInput)) {
            assertFalse(input.getFieldDefinition("applicationName").getType() instanceof GraphQLNonNull);
            assertFalse(input.getFieldDefinition("id").getType() instanceof GraphQLNonNull);
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(input.getFieldDefinition("id").getType()).getName());
            assertNull(input.getFieldDefinition("entityRef"));
        }
        assertFalse(editInput.getFieldDefinition("originalApplicationEditorUseName").getType() instanceof GraphQLNonNull);
        for(var field : List.of("applicationEditorUseName", "defaultEditorName", "defaultHeight", "defaultWidth", "isDefault", "sortOrder", "description")) {
            assertFalse(editInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertFalse(deleteInput.getFieldDefinition("applicationEditorUseName").getType() instanceof GraphQLNonNull);
    }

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

    @Test
    public void queriesExposeApplicationEditorKeysAndCountedConnections() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var applicationEditor = query.getFieldDefinition("applicationEditor");
            var applicationEditors = query.getFieldDefinition("applicationEditors");

            assertEquals("ApplicationEditor", GraphQLTypeUtil.unwrapAll(applicationEditor.getType()).getName());
            for(var argument : List.of("applicationName", "editorName")) {
                assertFalse(applicationEditor.getArgument(argument).getType() instanceof GraphQLNonNull);
                assertFalse(applicationEditors.getArgument(argument).getType() instanceof GraphQLNonNull);
            }
            assertFalse(applicationEditor.getArgument("id").getType() instanceof GraphQLNonNull);
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(applicationEditor.getArgument("id").getType()).getName());
            assertNull(applicationEditor.getArgument("entityRef"));

            var application = schema.getObjectType("Application");
            var editor = schema.getObjectType("Editor");
            for(var field : List.of(applicationEditors, application.getFieldDefinition("applicationEditors"),
                    editor.getFieldDefinition("applicationEditors"))) {
                assertInstanceOf(GraphQLNonNull.class, field.getType());
                assertNotNull(field.getArgument("first"));
                assertNotNull(field.getArgument("after"));

                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }

            var applicationEditorType = schema.getObjectType("ApplicationEditor");
            var linkedApplication = applicationEditorType.getFieldDefinition("application");
            var linkedEditor = applicationEditorType.getFieldDefinition("editor");
            assertEquals("Application", GraphQLTypeUtil.unwrapAll(linkedApplication.getType()).getName());
            assertEquals("Editor", GraphQLTypeUtil.unwrapAll(linkedEditor.getType()).getName());
            assertFalse(linkedApplication.getType() instanceof GraphQLNonNull);
            assertFalse(linkedEditor.getType() instanceof GraphQLNonNull);
            assertInstanceOf(GraphQLNonNull.class, applicationEditorType.getFieldDefinition("isDefault").getType());
            assertInstanceOf(GraphQLNonNull.class, applicationEditorType.getFieldDefinition("sortOrder").getType());
        }
    }

    @Test
    public void queriesExposeApplicationEditorUseKeysAndCountedConnections() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var exact = query.getFieldDefinition("applicationEditorUse");
            var rootList = query.getFieldDefinition("applicationEditorUses");

            assertEquals("ApplicationEditorUse", GraphQLTypeUtil.unwrapAll(exact.getType()).getName());
            for(var argument : List.of("applicationName", "applicationEditorUseName", "id")) {
                assertFalse(exact.getArgument(argument).getType() instanceof GraphQLNonNull);
            }
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(exact.getArgument("id").getType()).getName());
            assertNull(exact.getArgument("entityRef"));
            assertInstanceOf(GraphQLNonNull.class, rootList.getArgument("applicationName").getType());
            assertFalse(rootList.getArgument("defaultEditorName").getType() instanceof GraphQLNonNull);

            var application = schema.getObjectType("Application");
            var applicationEditor = schema.getObjectType("ApplicationEditor");
            for(var field : List.of(rootList, application.getFieldDefinition("applicationEditorUses"),
                    applicationEditor.getFieldDefinition("applicationEditorUses"))) {
                assertInstanceOf(GraphQLNonNull.class, field.getType());
                assertNotNull(field.getArgument("first"));
                assertNotNull(field.getArgument("after"));
                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(field.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }

            var applicationEditorUse = schema.getObjectType("ApplicationEditorUse");
            var defaultApplicationEditor = applicationEditorUse.getFieldDefinition("defaultApplicationEditor");
            assertEquals("ApplicationEditor", GraphQLTypeUtil.unwrapAll(defaultApplicationEditor.getType()).getName());
            assertFalse(defaultApplicationEditor.getType() instanceof GraphQLNonNull);
            for(var dimension : List.of("defaultHeight", "defaultWidth")) {
                var type = applicationEditorUse.getFieldDefinition(dimension).getType();
                assertEquals("Int", GraphQLTypeUtil.unwrapAll(type).getName());
                assertFalse(type instanceof GraphQLNonNull);
            }
        }
    }

    @Test
    public void queriesExposeExactAndPaginatedApplicationDescriptionReads() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var application = schema.getObjectType("Application");
            var exact = query.getFieldDefinition("applicationDescription");

            assertEquals("ApplicationDescription", GraphQLTypeUtil.unwrapAll(exact.getType()).getName());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("applicationName").getType());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("languageIsoName").getType());

            var selected = application.getFieldDefinition("applicationDescription");
            assertEquals("ApplicationDescription", GraphQLTypeUtil.unwrapAll(selected.getType()).getName());
            assertFalse(selected.getType() instanceof GraphQLNonNull);

            var rootList = query.getFieldDefinition("applicationDescriptions");
            assertFalse(rootList.getArgument("applicationName").getType() instanceof GraphQLNonNull);
            assertFalse(rootList.getArgument("languageIsoName").getType() instanceof GraphQLNonNull);

            for(var descriptions : List.of(rootList, application.getFieldDefinition("applicationDescriptions"))) {
                assertInstanceOf(GraphQLNonNull.class, descriptions.getType());
                assertNotNull(descriptions.getArgument("first"));
                assertNotNull(descriptions.getArgument("after"));

                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(descriptions.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }

            var applicationDescription = schema.getObjectType("ApplicationDescription");
            assertEquals("Application", GraphQLTypeUtil.unwrapAll(applicationDescription.getFieldDefinition("application").getType()).getName());
            var language = applicationDescription.getFieldDefinition("language");
            assertEquals("Language", GraphQLTypeUtil.unwrapAll(language.getType()).getName());
            assertFalse(language.getType() instanceof GraphQLNonNull);
            assertNull(applicationDescription.getFieldDefinition("languageIsoName"));
            assertInstanceOf(GraphQLNonNull.class, applicationDescription.getFieldDefinition("description").getType());
        }
    }

    @Test
    public void queriesExposeExactAndPaginatedApplicationEditorUseDescriptionReads() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var applicationEditorUse = schema.getObjectType("ApplicationEditorUse");
            var exact = query.getFieldDefinition("applicationEditorUseDescription");

            assertEquals("ApplicationEditorUseDescription", GraphQLTypeUtil.unwrapAll(exact.getType()).getName());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("applicationName").getType());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("applicationEditorUseName").getType());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("languageIsoName").getType());

            var selected = applicationEditorUse.getFieldDefinition("applicationEditorUseDescription");
            assertEquals("ApplicationEditorUseDescription", GraphQLTypeUtil.unwrapAll(selected.getType()).getName());
            assertFalse(selected.getType() instanceof GraphQLNonNull);

            var rootList = query.getFieldDefinition("applicationEditorUseDescriptions");
            assertFalse(rootList.getArgument("applicationName").getType() instanceof GraphQLNonNull);
            assertFalse(rootList.getArgument("applicationEditorUseName").getType() instanceof GraphQLNonNull);
            assertFalse(rootList.getArgument("languageIsoName").getType() instanceof GraphQLNonNull);

            for(var descriptions : List.of(rootList, applicationEditorUse.getFieldDefinition("applicationEditorUseDescriptions"))) {
                assertInstanceOf(GraphQLNonNull.class, descriptions.getType());
                assertNotNull(descriptions.getArgument("first"));
                assertNotNull(descriptions.getArgument("after"));

                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(descriptions.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }

            var applicationEditorUseDescription = schema.getObjectType("ApplicationEditorUseDescription");
            assertEquals("ApplicationEditorUse",
                    GraphQLTypeUtil.unwrapAll(applicationEditorUseDescription.getFieldDefinition("applicationEditorUse").getType()).getName());
            var language = applicationEditorUseDescription.getFieldDefinition("language");
            assertEquals("Language", GraphQLTypeUtil.unwrapAll(language.getType()).getName());
            assertFalse(language.getType() instanceof GraphQLNonNull);
            assertNull(applicationEditorUseDescription.getFieldDefinition("languageIsoName"));
            assertInstanceOf(GraphQLNonNull.class, applicationEditorUseDescription.getFieldDefinition("description").getType());
        }
    }

    @Test
    public void createPartyApplicationEditorUseExposesItsRequiredKeyAndOptionalPreference() {
        var schemas = GraphQlSchemaUtils.getInstance();
        var create = schemas.getSchema().getMutationType().getFieldDefinition("createPartyApplicationEditorUse");
        var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());

        for(var field : List.of("applicationName", "applicationEditorUseName")) {
            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition(field).getType());
        }
        for(var field : List.of("partyName", "editorName", "preferredHeight", "preferredWidth")) {
            assertFalse(input.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertNull(input.getFieldDefinition("id"));
        assertNull(input.getFieldDefinition("entityRef"));

        var result = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(create.getType());
        assertNotNull(result.getFieldDefinition("id"));
        assertNotNull(result.getFieldDefinition("commandResult"));
        assertNull(schemas.getReadOnlySchema().getMutationType());
    }

    @Test
    public void partyApplicationEditorUseEditAndDeleteAcceptAlternativeIdentifiers() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var edit = mutation.getFieldDefinition("editPartyApplicationEditorUse");
        var delete = mutation.getFieldDefinition("deletePartyApplicationEditorUse");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());

        for(var input : List.of(editInput, deleteInput)) {
            for(var field : List.of("partyName", "applicationName", "applicationEditorUseName", "id")) {
                assertFalse(input.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
            }
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(input.getFieldDefinition("id").getType()).getName());
            assertNull(input.getFieldDefinition("entityRef"));
        }
        for(var field : List.of("editorName", "preferredHeight", "preferredWidth")) {
            assertFalse(editInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
            assertNull(deleteInput.getFieldDefinition(field));
        }
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(edit.getType())).getFieldDefinition("id"));
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(delete.getType())).getFieldDefinition("commandResult"));
    }

    @Test
    public void queriesExposePartyApplicationEditorUseKeysAndConnections() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var exact = query.getFieldDefinition("partyApplicationEditorUse");
            assertEquals("PartyApplicationEditorUse", GraphQLTypeUtil.unwrapAll(exact.getType()).getName());
            for(var name : List.of("partyName", "applicationName", "applicationEditorUseName", "id")) {
                assertFalse(exact.getArgument(name).getType() instanceof GraphQLNonNull);
            }
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(exact.getArgument("id").getType()).getName());
            assertNull(exact.getArgument("entityRef"));

            var rootList = query.getFieldDefinition("partyApplicationEditorUses");
            for(var name : List.of("partyName", "applicationName", "applicationEditorUseName", "editorName")) {
                assertFalse(rootList.getArgument(name).getType() instanceof GraphQLNonNull);
            }
            for(var owner : List.of(query, schema.getObjectType("Party"), schema.getObjectType("ApplicationEditorUse"),
                    schema.getObjectType("ApplicationEditor"))) {
                var list = owner.getFieldDefinition("partyApplicationEditorUses");
                assertInstanceOf(GraphQLNonNull.class, list.getType());
                assertNotNull(list.getArgument("first"));
                assertNotNull(list.getArgument("after"));
                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(list.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }
        }
    }

}
