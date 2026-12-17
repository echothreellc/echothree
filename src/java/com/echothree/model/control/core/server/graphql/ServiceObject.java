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
import com.echothree.model.data.core.common.ServerServiceConstants;
import com.echothree.model.data.core.common.ServiceDescriptionConstants;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.entity.ServiceDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("service object")
@GraphQLName("Service")
public class ServiceObject
        extends BaseEntityInstanceObject {

    private final Service service; // Always Present

    public ServiceObject(Service service) {
        super(service.getPrimaryKey());

        this.service = service;
    }

    private ServiceDetail serviceDetail; // Optional, use getServiceDetail()

    private ServiceDetail getServiceDetail() {
        if(serviceDetail == null) {
            serviceDetail = service.getLastDetail();
        }

        return serviceDetail;
    }

    @GraphQLField
    @GraphQLDescription("service name")
    @GraphQLNonNull
    public String getServiceName() {
        return getServiceDetail().getServiceName();
    }

    @GraphQLField
    @GraphQLDescription("port")
    @GraphQLNonNull
    public int getPort() {
        return getServiceDetail().getPort();
    }

    @GraphQLField
    @GraphQLDescription("protocol")
    public ProtocolObject getProtocol(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasProtocolAccess(env)
                ? new ProtocolObject(getServiceDetail().getProtocol()) : null;
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getServiceDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getServiceDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var serverControl = Session.getModelController(ServerControl.class);

        return serverControl.getBestServiceDescription(service, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("service description in the preferred or default language")
    public ServiceDescriptionObject getServiceDescription(final DataFetchingEnvironment env) {
        ServiceDescriptionObject result = null;

        if(CoreSecurityUtils.getHasServiceDescriptionAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var serviceDescription = serverControl.getBestServiceDescriptionEntity(service, language);

            if(serviceDescription != null) {
                result = new ServiceDescriptionObject(serviceDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("service descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ServiceDescriptionObject> getServiceDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ServiceDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasServiceDescriptionsAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var totalCount = serverControl.countServiceDescriptionsByService(service);

            try(var objectLimiter = new ObjectLimiter(env, ServiceDescriptionConstants.COMPONENT_VENDOR_NAME,
                    ServiceDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var serviceDescriptions = serverControl.getServiceDescriptionsByService(service).stream()
                        .map(ServiceDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, serviceDescriptions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("server services")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ServerServiceObject> getServerServices(final DataFetchingEnvironment env) {
        CountingPaginatedData<ServerServiceObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasServerServicesAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var totalCount = serverControl.countServerServicesByService(service);

            try(var objectLimiter = new ObjectLimiter(env, ServerServiceConstants.COMPONENT_VENDOR_NAME,
                    ServerServiceConstants.ENTITY_TYPE_NAME, totalCount)) {
                var serverServices = serverControl.getServerServicesByService(service).stream()
                        .map(ServerServiceObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, serverServices);
            }
        }

        return result;
    }

}
