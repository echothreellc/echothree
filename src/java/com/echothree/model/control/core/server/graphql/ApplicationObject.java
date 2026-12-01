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
import com.echothree.model.control.party.server.control.PartyEntityInstancePositionControl;
import com.echothree.model.control.party.server.graphql.PartyEntityInstancePositionObject;
import com.echothree.model.control.party.server.graphql.PartySecurityUtils;
import com.echothree.model.data.core.common.ApplicationDescriptionConstants;
import com.echothree.model.data.core.common.ApplicationEditorConstants;
import com.echothree.model.data.core.common.ApplicationEditorUseConstants;
import com.echothree.model.data.core.common.ApplicationViewConstants;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationDetail;
import com.echothree.model.data.party.common.PartyEntityInstancePositionConstants;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("application object")
@GraphQLName("Application")
public class ApplicationObject
        extends BaseEntityInstanceObject {

    private final Application application; // Always Present

    public ApplicationObject(Application application) {
        super(application.getPrimaryKey());

        this.application = application;
    }

    private ApplicationDetail applicationDetail; // Optional, use getApplicationDetail()

    private ApplicationDetail getApplicationDetail() {
        if(applicationDetail == null) {
            applicationDetail = application.getLastDetail();
        }

        return applicationDetail;
    }

    @GraphQLField
    @GraphQLDescription("application name")
    @GraphQLNonNull
    public String getApplicationName() {
        return getApplicationDetail().getApplicationName();
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getApplicationDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getApplicationDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var applicationControl = Session.getModelController(ApplicationControl.class);

        return applicationControl.getBestApplicationDescription(application, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("application description in the preferred or default language")
    public ApplicationDescriptionObject getApplicationDescription(final DataFetchingEnvironment env) {
        ApplicationDescriptionObject result = null;

        if(CoreSecurityUtils.getHasApplicationDescriptionAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var applicationDescription = applicationControl.getBestApplicationDescriptionEntity(application, language);

            if(applicationDescription != null) {
                result = new ApplicationDescriptionObject(applicationDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("application descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationDescriptionObject> getApplicationDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationDescriptionsAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationDescriptionsByApplication(application);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationDescriptionConstants.COMPONENT_VENDOR_NAME,
                    ApplicationDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationDescriptions = applicationControl.getApplicationDescriptionsByApplication(application).stream()
                        .map(ApplicationDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationDescriptions);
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
            var totalCount = applicationControl.countApplicationEditorsByApplication(application);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorConstants.COMPONENT_VENDOR_NAME,
                    ApplicationEditorConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationEditors = applicationControl.getApplicationEditorsByApplication(application).stream()
                        .map(ApplicationEditorObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationEditors);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("application editor uses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationEditorUseObject> getApplicationEditorUses(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationEditorUseObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationEditorUsesAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationEditorUsesByApplication(application);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorUseConstants.COMPONENT_VENDOR_NAME,
                    ApplicationEditorUseConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationEditorUses = applicationControl.getApplicationEditorUsesByApplication(application).stream()
                        .map(ApplicationEditorUseObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationEditorUses);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("application views")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ApplicationViewObject> getApplicationViews(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationViewObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasApplicationViewsAccess(env)) {
            var applicationControl = Session.getModelController(ApplicationControl.class);
            var totalCount = applicationControl.countApplicationViewsByApplication(application);

            try(var objectLimiter = new ObjectLimiter(env, ApplicationViewConstants.COMPONENT_VENDOR_NAME,
                    ApplicationViewConstants.ENTITY_TYPE_NAME, totalCount)) {
                var applicationViews = applicationControl.getApplicationViewsByApplication(application).stream()
                        .map(ApplicationViewObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, applicationViews);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("positions for this application")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<PartyEntityInstancePositionObject> getPartyEntityInstancePositions(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyEntityInstancePositionObject> result = Connections.emptyConnection();

        if(PartySecurityUtils.getHasPartyEntityInstancePositionsAccess(env)) {
            var partyEntityInstancePositionControl = Session.getModelController(PartyEntityInstancePositionControl.class);
            var totalCount = partyEntityInstancePositionControl.countPartyEntityInstancePositionsByApplication(application);

            try(var objectLimiter = new ObjectLimiter(env, PartyEntityInstancePositionConstants.COMPONENT_VENDOR_NAME,
                    PartyEntityInstancePositionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var partyEntityInstancePositions = partyEntityInstancePositionControl.getPartyEntityInstancePositionsByApplication(application).stream()
                        .map(PartyEntityInstancePositionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, partyEntityInstancePositions);
            }
        }

        return result;
    }

}
