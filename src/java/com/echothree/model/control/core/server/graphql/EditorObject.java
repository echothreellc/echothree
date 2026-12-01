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

package com.echothree.model.control.core.server.graphql;

import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.control.EditorControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.data.core.common.ApplicationEditorConstants;
import com.echothree.model.data.core.common.EditorDescriptionConstants;
import com.echothree.model.data.core.server.entity.Editor;
import com.echothree.model.data.core.server.entity.EditorDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("editor object")
@GraphQLName("Editor")
public class EditorObject
        extends BaseEntityInstanceObject {

    private final Editor editor; // Always Present

    public EditorObject(Editor editor) {
        super(editor.getPrimaryKey());

        this.editor = editor;
    }

    private EditorDetail editorDetail; // Optional, use getEditorDetail()

    private EditorDetail getEditorDetail() {
        if(editorDetail == null) {
            editorDetail = editor.getLastDetail();
        }

        return editorDetail;
    }

    @GraphQLField
    @GraphQLDescription("editor name")
    @GraphQLNonNull
    public String getEditorName() {
        return getEditorDetail().getEditorName();
    }

    @GraphQLField
    @GraphQLDescription("has dimensions")
    @GraphQLNonNull
    public boolean getHasDimensions() {
        return getEditorDetail().getHasDimensions();
    }

    @GraphQLField
    @GraphQLDescription("minimum height")
    public Integer getMinimumHeight() {
        return getEditorDetail().getMinimumHeight();
    }

    @GraphQLField
    @GraphQLDescription("minimum width")
    public Integer getMinimumWidth() {
        return getEditorDetail().getMinimumWidth();
    }

    @GraphQLField
    @GraphQLDescription("maximum height")
    public Integer getMaximumHeight() {
        return getEditorDetail().getMaximumHeight();
    }

    @GraphQLField
    @GraphQLDescription("maximum width")
    public Integer getMaximumWidth() {
        return getEditorDetail().getMaximumWidth();
    }

    @GraphQLField
    @GraphQLDescription("default height")
    public Integer getDefaultHeight() {
        return getEditorDetail().getDefaultHeight();
    }

    @GraphQLField
    @GraphQLDescription("default width")
    public Integer getDefaultWidth() {
        return getEditorDetail().getDefaultWidth();
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getEditorDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getEditorDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var editorControl = Session.getModelController(EditorControl.class);

        return editorControl.getBestEditorDescription(editor, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("editor description in the preferred or default language")
    public EditorDescriptionObject getEditorDescription(final DataFetchingEnvironment env) {
        EditorDescriptionObject result = null;

        if(CoreSecurityUtils.getHasEditorDescriptionAccess(env)) {
            var editorControl = Session.getModelController(EditorControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var editorDescription = editorControl.getBestEditorDescriptionEntity(editor, language);

            if(editorDescription != null) {
                result = new EditorDescriptionObject(editorDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("editor descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<EditorDescriptionObject> getEditorDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<EditorDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasEditorDescriptionsAccess(env)) {
            var editorControl = Session.getModelController(EditorControl.class);
            var totalCount = editorControl.countEditorDescriptionsByEditor(editor);

            try(var objectLimiter = new ObjectLimiter(env, EditorDescriptionConstants.COMPONENT_VENDOR_NAME,
                    EditorDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var editorDescriptions = editorControl.getEditorDescriptionsByEditor(editor).stream()
                        .map(EditorDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, editorDescriptions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("application editors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationEditorObject> getApplicationEditors(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationEditorObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationEditorsAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationEditorsByEditor(editor);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorConstants.COMPONENT_VENDOR_NAME,
                    ApplicationEditorConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationEditors = applicationControl.getApplicationEditorsByEditor(editor).stream()
                        .map(ApplicationEditorObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationEditors);
            }
        }

        return result;
    }

}
