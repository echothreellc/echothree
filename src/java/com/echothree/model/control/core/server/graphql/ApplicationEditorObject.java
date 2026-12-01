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
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.control.party.server.control.PartyApplicationEditorUseControl;
import com.echothree.model.control.party.server.graphql.PartyApplicationEditorUseObject;
import com.echothree.model.control.party.server.graphql.PartySecurityUtils;
import com.echothree.model.data.core.common.ApplicationEditorUseConstants;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.model.data.core.server.entity.ApplicationEditorDetail;
import com.echothree.model.data.party.common.PartyApplicationEditorUseConstants;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("application editor object")
@GraphQLName("ApplicationEditor")
public class ApplicationEditorObject
        extends BaseEntityInstanceObject {

    private final ApplicationEditor applicationEditor; // Always Present

    public ApplicationEditorObject(ApplicationEditor applicationEditor) {
        super(applicationEditor.getPrimaryKey());

        this.applicationEditor = applicationEditor;
    }

    private ApplicationEditorDetail applicationEditorDetail; // Optional, use getApplicationEditorDetail()

    private ApplicationEditorDetail getApplicationEditorDetail() {
        if(applicationEditorDetail == null) {
            applicationEditorDetail = applicationEditor.getLastDetail();
        }

        return applicationEditorDetail;
    }

    @GraphQLField
    @GraphQLDescription("application")
    public ApplicationObject getApplication(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationAccess(env) ? new ApplicationObject(getApplicationEditorDetail().getApplication()) : null;
    }

    @GraphQLField
    @GraphQLDescription("editor")
    public EditorObject getEditor(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasEditorAccess(env) ? new EditorObject(getApplicationEditorDetail().getEditor()) : null;
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getApplicationEditorDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getApplicationEditorDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("application editor uses that default to this application editor")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationEditorUseObject> getApplicationEditorUses(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationEditorUseObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationEditorUsesAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationEditorUsesByDefaultApplicationEditor(applicationEditor);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorUseConstants.COMPONENT_VENDOR_NAME,
                    ApplicationEditorUseConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationEditorUses = applicationControl.getApplicationEditorUsesByDefaultApplicationEditor(applicationEditor).stream()
                        .map(ApplicationEditorUseObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationEditorUses);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("party application editor uses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<PartyApplicationEditorUseObject> getPartyApplicationEditorUses(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyApplicationEditorUseObject> result = Connections.emptyConnection();

        if(PartySecurityUtils.getHasPartyApplicationEditorUsesAccess(env)) {
            var partyApplicationEditorUseControl = Session.getModelController(PartyApplicationEditorUseControl.class);
            var totalCount = partyApplicationEditorUseControl.countPartyApplicationEditorUsesByApplicationEditor(applicationEditor);

            try(var objectLimiter = new ObjectLimiter(env, PartyApplicationEditorUseConstants.COMPONENT_VENDOR_NAME,
                    PartyApplicationEditorUseConstants.ENTITY_TYPE_NAME, totalCount)) {
                var partyApplicationEditorUses = partyApplicationEditorUseControl.getPartyApplicationEditorUsesByApplicationEditor(applicationEditor).stream()
                        .map(PartyApplicationEditorUseObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, partyApplicationEditorUses);
            }
        }

        return result;
    }

}
