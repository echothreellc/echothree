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

import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.data.core.common.ProtocolDescriptionConstants;
import com.echothree.model.data.core.common.ServiceConstants;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.model.data.core.server.entity.ProtocolDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("protocol object")
@GraphQLName("Protocol")
public class ProtocolObject
        extends BaseEntityInstanceObject {

    private final Protocol protocol; // Always Present

    public ProtocolObject(Protocol protocol) {
        super(protocol.getPrimaryKey());

        this.protocol = protocol;
    }

    private ProtocolDetail protocolDetail; // Optional, use getProtocolDetail()

    private ProtocolDetail getProtocolDetail() {
        if(protocolDetail == null) {
            protocolDetail = protocol.getLastDetail();
        }

        return protocolDetail;
    }

    @GraphQLField
    @GraphQLDescription("protocol name")
    @GraphQLNonNull
    public String getProtocolName() {
        return getProtocolDetail().getProtocolName();
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getProtocolDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getProtocolDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var serverControl = Session.getModelController(ServerControl.class);

        return serverControl.getBestProtocolDescription(protocol, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("protocol description in the preferred or default language")
    public ProtocolDescriptionObject getProtocolDescription(final DataFetchingEnvironment env) {
        ProtocolDescriptionObject result = null;

        if(CoreSecurityUtils.getHasProtocolDescriptionAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var protocolDescription = serverControl.getBestProtocolDescriptionEntity(protocol, language);

            if(protocolDescription != null) {
                result = new ProtocolDescriptionObject(protocolDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("protocol descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ProtocolDescriptionObject> getProtocolDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ProtocolDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasProtocolDescriptionsAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var totalCount = serverControl.countProtocolDescriptionsByProtocol(protocol);

            try(var objectLimiter = new ObjectLimiter(env, ProtocolDescriptionConstants.COMPONENT_VENDOR_NAME,
                    ProtocolDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var protocolDescriptions = serverControl.getProtocolDescriptionsByProtocol(protocol).stream()
                        .map(ProtocolDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, protocolDescriptions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("services")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ServiceObject> getServices(final DataFetchingEnvironment env) {
        CountingPaginatedData<ServiceObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasServicesAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var totalCount = serverControl.countServicesByProtocol(protocol);

            try(var objectLimiter = new ObjectLimiter(env, ServiceConstants.COMPONENT_VENDOR_NAME,
                    ServiceConstants.ENTITY_TYPE_NAME, totalCount)) {
                var services = serverControl.getServicesByProtocol(protocol).stream()
                        .map(ServiceObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, services);
            }
        }

        return result;
    }

}
