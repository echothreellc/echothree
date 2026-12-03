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

public class EditorSchemaTest {

    @Test
    public void mutationsExposeEditorInputsAndResults() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();
        var create = mutation.getFieldDefinition("createEditor");
        var createInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(create.getArgument("input").getType());

        for(var field : List.of("editorName", "hasDimensions", "isDefault", "sortOrder")) {
            assertInstanceOf(GraphQLNonNull.class, createInput.getFieldDefinition(field).getType());
        }
        for(var field : List.of("minimumHeight", "minimumWidth", "maximumHeight", "maximumWidth", "defaultHeight", "defaultWidth", "description")) {
            assertFalse(createInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(create.getType())).getFieldDefinition("id"));

        var edit = mutation.getFieldDefinition("editEditor");
        var editInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(edit.getArgument("input").getType());

        assertFalse(editInput.getFieldDefinition("originalEditorName").getType() instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLID, editInput.getFieldDefinition("id").getType());
        assertNull(editInput.getFieldDefinition("entityRef"));
        for(var field : List.of("editorName", "hasDimensions", "minimumHeight", "minimumWidth", "maximumHeight", "maximumWidth", "defaultHeight", "defaultWidth", "isDefault", "sortOrder", "description")) {
            assertFalse(editInput.getFieldDefinition(field).getType() instanceof GraphQLNonNull);
        }
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(edit.getType())).getFieldDefinition("id"));

        var delete = mutation.getFieldDefinition("deleteEditor");
        var deleteInput = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(delete.getArgument("input").getType());

        assertFalse(deleteInput.getFieldDefinition("editorName").getType() instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLID, deleteInput.getFieldDefinition("id").getType());
        assertNull(deleteInput.getFieldDefinition("entityRef"));
        assertNotNull(((GraphQLObjectType)GraphQLTypeUtil.unwrapAll(delete.getType())).getFieldDefinition("commandResult"));
    }

    @Test
    public void descriptionMutationsExposeTheirRequiredKeyAndDescriptionInput() {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType();

        for(var action : List.of("create", "edit", "delete")) {
            var field = mutation.getFieldDefinition(action + "EditorDescription");
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(field.getArgument("input").getType());

            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("editorName").getType());
            assertInstanceOf(GraphQLNonNull.class, input.getFieldDefinition("languageIsoName").getType());

            var description = input.getFieldDefinition("description");
            switch(action) {
                case "create", "edit" -> assertInstanceOf(GraphQLNonNull.class, description.getType());
                case "delete" -> assertNull(description);
            }
        }
    }

    @Test
    public void queriesExposeEditorAndCountedConnection() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var editor = query.getFieldDefinition("editor");

            assertEquals("Editor", GraphQLTypeUtil.unwrapAll(editor.getType()).getName());
            assertFalse(editor.getArgument("editorName").getType() instanceof GraphQLNonNull);
            assertFalse(editor.getArgument("id").getType() instanceof GraphQLNonNull);
            assertEquals("ID", GraphQLTypeUtil.unwrapAll(editor.getArgument("id").getType()).getName());
            assertNull(editor.getArgument("entityRef"));

            var editorType = schema.getObjectType("Editor");
            for(var field : List.of("editorName", "hasDimensions", "isDefault", "sortOrder", "description")) {
                assertInstanceOf(GraphQLNonNull.class, editorType.getFieldDefinition(field).getType());
            }

            for(var field : List.of("minimumHeight", "minimumWidth", "maximumHeight", "maximumWidth", "defaultHeight", "defaultWidth")) {
                var dimension = editorType.getFieldDefinition(field);
                assertEquals("Int", GraphQLTypeUtil.unwrapAll(dimension.getType()).getName());
                assertFalse(dimension.getType() instanceof GraphQLNonNull);
            }

            var editors = query.getFieldDefinition("editors");
            assertInstanceOf(GraphQLNonNull.class, editors.getType());
            assertNotNull(editors.getArgument("first"));
            assertNotNull(editors.getArgument("after"));

            var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(editors.getType());
            assertNotNull(connection.getFieldDefinition("totalCount"));
            assertNotNull(connection.getFieldDefinition("edges"));
        }
    }

    @Test
    public void queriesExposeExactAndPaginatedEditorDescriptionReads() {
        var schemas = GraphQlSchemaUtils.getInstance();

        for(var schema : List.of(schemas.getSchema(), schemas.getReadOnlySchema())) {
            var query = schema.getQueryType();
            var editor = schema.getObjectType("Editor");
            var exact = query.getFieldDefinition("editorDescription");

            assertEquals("EditorDescription", GraphQLTypeUtil.unwrapAll(exact.getType()).getName());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("editorName").getType());
            assertInstanceOf(GraphQLNonNull.class, exact.getArgument("languageIsoName").getType());

            var selected = editor.getFieldDefinition("editorDescription");
            assertEquals("EditorDescription", GraphQLTypeUtil.unwrapAll(selected.getType()).getName());
            assertFalse(selected.getType() instanceof GraphQLNonNull);

            var rootList = query.getFieldDefinition("editorDescriptions");
            assertFalse(rootList.getArgument("editorName").getType() instanceof GraphQLNonNull);
            assertFalse(rootList.getArgument("languageIsoName").getType() instanceof GraphQLNonNull);

            for(var descriptions : List.of(rootList, editor.getFieldDefinition("editorDescriptions"))) {
                assertInstanceOf(GraphQLNonNull.class, descriptions.getType());
                assertNotNull(descriptions.getArgument("first"));
                assertNotNull(descriptions.getArgument("after"));

                var connection = (GraphQLObjectType)GraphQLTypeUtil.unwrapAll(descriptions.getType());
                assertNotNull(connection.getFieldDefinition("totalCount"));
                assertNotNull(connection.getFieldDefinition("edges"));
            }

            var editorDescription = schema.getObjectType("EditorDescription");
            assertEquals("Editor", GraphQLTypeUtil.unwrapAll(editorDescription.getFieldDefinition("editor").getType()).getName());
            var language = editorDescription.getFieldDefinition("language");
            assertEquals("Language", GraphQLTypeUtil.unwrapAll(language.getType()).getName());
            assertFalse(language.getType() instanceof GraphQLNonNull);
            assertNull(editorDescription.getFieldDefinition("languageIsoName"));
            assertInstanceOf(GraphQLNonNull.class, editorDescription.getFieldDefinition("description").getType());
        }
    }

}
