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

import com.echothree.model.control.core.server.control.ComponentControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.data.core.common.ComponentVersionConstants;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.model.data.core.server.entity.ComponentStageDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("component stage object")
@GraphQLName("ComponentStage")
public class ComponentStageObject
        extends BaseEntityInstanceObject {

    private final ComponentStage componentStage;

    public ComponentStageObject(ComponentStage componentStage) {
        super(componentStage.getPrimaryKey());

        this.componentStage = componentStage;
    }

    private ComponentStageDetail componentStageDetail; // Optional, use getComponentStageDetail()

    private ComponentStageDetail getComponentStageDetail() {
        if(componentStageDetail == null) {
            componentStageDetail = componentStage.getLastDetail();
        }

        return componentStageDetail;
    }

    @GraphQLField
    @GraphQLDescription("component stage name")
    @GraphQLNonNull
    public String getComponentStageName() {
        return getComponentStageDetail().getComponentStageName();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription() {
        return getComponentStageDetail().getDescription();
    }

    @GraphQLField
    @GraphQLDescription("relative age")
    @GraphQLNonNull
    public int getRelativeAge() {
        return getComponentStageDetail().getRelativeAge();
    }

    @GraphQLField
    @GraphQLDescription("current component versions by stage")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ComponentVersionObject> getComponentVersions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ComponentVersionObject> data = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasComponentVersionsAccess(env)) {
            var componentControl = Session.getModelController(ComponentControl.class);
            var totalCount = componentControl.countComponentVersions(componentStage);

            try(var objectLimiter = new ObjectLimiter(env, ComponentVersionConstants.COMPONENT_VENDOR_NAME,
                    ComponentVersionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var componentVersions = componentControl.getComponentVersions(componentStage).stream()
                        .map(ComponentVersionObject::new)
                        .toList();

                data = new CountedObjects<>(objectLimiter, componentVersions);
            }
        }

        return data;
    }

}
