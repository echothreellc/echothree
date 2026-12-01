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
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.control.party.server.control.PartyApplicationEditorUseControl;
import com.echothree.model.control.party.server.graphql.PartyApplicationEditorUseObject;
import com.echothree.model.control.party.server.graphql.PartySecurityUtils;
import com.echothree.model.data.core.common.ApplicationEditorUseDescriptionConstants;
import com.echothree.model.data.core.server.entity.ApplicationEditorUse;
import com.echothree.model.data.core.server.entity.ApplicationEditorUseDetail;
import com.echothree.model.data.party.common.PartyApplicationEditorUseConstants;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("application editor use object")
@GraphQLName("ApplicationEditorUse")
public class ApplicationEditorUseObject
        extends BaseEntityInstanceObject {

    private final ApplicationEditorUse applicationEditorUse; // Always Present

    public ApplicationEditorUseObject(ApplicationEditorUse applicationEditorUse) {
        super(applicationEditorUse.getPrimaryKey());

        this.applicationEditorUse = applicationEditorUse;
    }

    private ApplicationEditorUseDetail applicationEditorUseDetail; // Optional, use getApplicationEditorUseDetail()

    private ApplicationEditorUseDetail getApplicationEditorUseDetail() {
        if(applicationEditorUseDetail == null) {
            applicationEditorUseDetail = applicationEditorUse.getLastDetail();
        }

        return applicationEditorUseDetail;
    }

    @GraphQLField
    @GraphQLDescription("application editor use name")
    @GraphQLNonNull
    public String getApplicationEditorUseName() {
        return getApplicationEditorUseDetail().getApplicationEditorUseName();
    }

    @GraphQLField
    @GraphQLDescription("application")
    public ApplicationObject getApplication(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationAccess(env) ? new ApplicationObject(getApplicationEditorUseDetail().getApplication()) : null;
    }

    @GraphQLField
    @GraphQLDescription("default application editor")
    public ApplicationEditorObject getDefaultApplicationEditor(final DataFetchingEnvironment env) {
        ApplicationEditorObject result = null;

        if(CoreSecurityUtils.getHasApplicationEditorAccess(env)) {
            var defaultApplicationEditor = getApplicationEditorUseDetail().getDefaultApplicationEditor();

            if(defaultApplicationEditor != null) {
                result = new ApplicationEditorObject(defaultApplicationEditor);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("default height")
    public Integer getDefaultHeight() {
        return getApplicationEditorUseDetail().getDefaultHeight();
    }

    @GraphQLField
    @GraphQLDescription("default width")
    public Integer getDefaultWidth() {
        return getApplicationEditorUseDetail().getDefaultWidth();
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getApplicationEditorUseDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getApplicationEditorUseDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var applicationControl = Session.getModelController(ApplicationControl.class);

        return applicationControl.getBestApplicationEditorUseDescription(applicationEditorUse, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("application editor use description in the preferred or default language")
    public ApplicationEditorUseDescriptionObject getApplicationEditorUseDescription(final DataFetchingEnvironment env) {
        ApplicationEditorUseDescriptionObject result = null;

        if(CoreSecurityUtils.getHasApplicationEditorUseDescriptionAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var applicationEditorUseDescription = applicationControl.getBestApplicationEditorUseDescriptionEntity(applicationEditorUse, language);

            if(applicationEditorUseDescription != null) {
                result = new ApplicationEditorUseDescriptionObject(applicationEditorUseDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("application editor use descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationEditorUseDescriptionObject> getApplicationEditorUseDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationEditorUseDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationEditorUseDescriptionsAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationEditorUseDescriptionsByApplicationEditorUse(applicationEditorUse);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorUseDescriptionConstants.COMPONENT_VENDOR_NAME,
                    ApplicationEditorUseDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationEditorUseDescriptions = applicationControl.getApplicationEditorUseDescriptionsByApplicationEditorUse(applicationEditorUse).stream()
                        .map(ApplicationEditorUseDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationEditorUseDescriptions);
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
            var totalCount = partyApplicationEditorUseControl.countPartyApplicationEditorUsesByApplicationEditorUse(applicationEditorUse);

            try(var objectLimiter = new ObjectLimiter(env, PartyApplicationEditorUseConstants.COMPONENT_VENDOR_NAME,
                    PartyApplicationEditorUseConstants.ENTITY_TYPE_NAME, totalCount)) {
                var partyApplicationEditorUses = partyApplicationEditorUseControl.getPartyApplicationEditorUsesByApplicationEditorUse(applicationEditorUse).stream()
                        .map(PartyApplicationEditorUseObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, partyApplicationEditorUses);
            }
        }

        return result;
    }

}
