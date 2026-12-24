// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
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

import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.content.server.graphql.ContentSecurityUtils;
import com.echothree.model.control.content.server.graphql.ContentWebAddressServerObject;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.data.content.common.ContentWebAddressServerConstants;
import com.echothree.model.data.core.common.ServerDescriptionConstants;
import com.echothree.model.data.core.common.ServerServiceConstants;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.model.data.core.server.entity.ServerDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("server object")
@GraphQLName("Server")
public class ServerObject
        extends BaseEntityInstanceObject {

    private final Server server; // Always Present

    public ServerObject(Server server) {
        super(server.getPrimaryKey());

        this.server = server;
    }

    private ServerDetail serverDetail; // Optional, use getServerDetail()

    private ServerDetail getServerDetail() {
        if(serverDetail == null) {
            serverDetail = server.getLastDetail();
        }

        return serverDetail;
    }

    @GraphQLField
    @GraphQLDescription("server name")
    @GraphQLNonNull
    public String getServerName() {
        return getServerDetail().getServerName();
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getServerDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getServerDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var serverControl = Session.getModelController(ServerControl.class);

        return serverControl.getBestServerDescription(server, BaseGraphQl.getLanguageEntity(env));
    }

    @GraphQLField
    @GraphQLDescription("server description in the preferred or default language")
    public ServerDescriptionObject getServerDescription(final DataFetchingEnvironment env) {
        ServerDescriptionObject result = null;

        if(CoreSecurityUtils.getHasServerDescriptionAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var language = BaseGraphQl.getLanguageEntity(env);
            var serverDescription = serverControl.getBestServerDescriptionEntity(server, language);

            if(serverDescription != null) {
                result = new ServerDescriptionObject(serverDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("server descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ServerDescriptionObject> getServerDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<ServerDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasServerDescriptionsAccess(env)) {
            var serverControl = Session.getModelController(ServerControl.class);
            var totalCount = serverControl.countServerDescriptionsByServer(server);

            try(var objectLimiter = new ObjectLimiter(env, ServerDescriptionConstants.COMPONENT_VENDOR_NAME,
                    ServerDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var serverDescriptions = serverControl.getServerDescriptionsByServer(server).stream()
                        .map(ServerDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, serverDescriptions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("active content web addresses for this server")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<ContentWebAddressServerObject> getContentWebAddressServers(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContentWebAddressServerObject> result = Connections.emptyConnection();

        if(ContentSecurityUtils.getHasContentWebAddressServersAccess(env)) {
            var contentControl = Session.getModelController(ContentControl.class);
            var totalCount = contentControl.countContentWebAddressServersByServer(server);

            try(var objectLimiter = new ObjectLimiter(env, ContentWebAddressServerConstants.COMPONENT_VENDOR_NAME,
                    ContentWebAddressServerConstants.ENTITY_TYPE_NAME, totalCount)) {
                var contentWebAddressServers = contentControl.getContentWebAddressServersByServer(server).stream()
                        .map(ContentWebAddressServerObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, contentWebAddressServers);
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
            var totalCount = serverControl.countServerServicesByServer(server);

            try(var objectLimiter = new ObjectLimiter(env, ServerServiceConstants.COMPONENT_VENDOR_NAME,
                    ServerServiceConstants.ENTITY_TYPE_NAME, totalCount)) {
                var serverServices = serverControl.getServerServicesByServer(server).stream()
                        .map(ServerServiceObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, serverServices);
            }
        }

        return result;
    }

}
