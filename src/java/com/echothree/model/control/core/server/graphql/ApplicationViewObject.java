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
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.graphql.PartyApplicationViewCameraObject;
import com.echothree.model.control.party.server.graphql.PartySecurityUtils;
import com.echothree.model.data.core.common.ApplicationViewDescriptionConstants;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.ApplicationViewDetail;
import com.echothree.model.data.party.common.PartyApplicationViewCameraConstants;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("application view object")
@GraphQLName("ApplicationView")
public class ApplicationViewObject
        extends BaseEntityInstanceObject {

    private final ApplicationView applicationView;

    public ApplicationViewObject(ApplicationView applicationView) {
        super(applicationView.getPrimaryKey());

        this.applicationView = applicationView;
    }

    private ApplicationViewDetail applicationViewDetail;

    private ApplicationViewDetail getApplicationViewDetail() {
        if(applicationViewDetail == null) {
            applicationViewDetail = applicationView.getLastDetail();
        }

        return applicationViewDetail;
    }

    @GraphQLField
    @GraphQLDescription("application")
    public ApplicationObject getApplication(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationAccess(env) ? new ApplicationObject(getApplicationViewDetail().getApplication()) : null;
    }

    @GraphQLField
    @GraphQLDescription("application view name")
    @GraphQLNonNull
    public String getApplicationViewName() {
        return getApplicationViewDetail().getApplicationViewName();
    }

    @GraphQLField
    @GraphQLDescription("whether this view requires a context entity")
    @GraphQLNonNull
    public boolean getRequiresContext() {
        return getApplicationViewDetail().getRequiresContext();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var applicationControl = Session.getModelController(ApplicationControl.class);

        return applicationControl.getBestApplicationViewDescription(applicationView, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("application view description in the preferred or default language")
    public ApplicationViewDescriptionObject getApplicationViewDescription(final DataFetchingEnvironment env) {
        ApplicationViewDescriptionObject result = null;

        if(CoreSecurityUtils.getHasApplicationViewDescriptionAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var applicationViewDescription = applicationControl.getBestApplicationViewDescriptionEntity(applicationView, language);

            if(applicationViewDescription != null) {
                result = new ApplicationViewDescriptionObject(applicationViewDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("application view descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationViewDescriptionObject> getApplicationViewDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationViewDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationViewDescriptionsAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationViewDescriptionsByApplicationView(applicationView);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationViewDescriptionConstants.COMPONENT_VENDOR_NAME,
                    ApplicationViewDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationViewDescriptions = applicationControl.getApplicationViewDescriptionsByApplicationView(applicationView).stream()
                        .map(ApplicationViewDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationViewDescriptions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("positions for this application")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<PartyApplicationViewCameraObject> getPartyApplicationViewCameras(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyApplicationViewCameraObject> result = Connections.emptyConnection();

        if(PartySecurityUtils.getHasPartyApplicationViewCamerasAccess(env)) {
            var partyApplicationViewCameraControl = Session.getModelController(PartyApplicationViewCameraControl.class);
            var totalCount = partyApplicationViewCameraControl.countPartyApplicationViewCamerasByApplicationView(applicationView);

            try(var objectLimiter = new ObjectLimiter(env, PartyApplicationViewCameraConstants.COMPONENT_VENDOR_NAME,
                    PartyApplicationViewCameraConstants.ENTITY_TYPE_NAME, totalCount)) {
                var partyApplicationViewCameras = partyApplicationViewCameraControl.getPartyApplicationViewCamerasByApplicationView(applicationView).stream()
                        .map(PartyApplicationViewCameraObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, partyApplicationViewCameras);
            }
        }

        return result;
    }


}
