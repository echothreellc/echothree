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

import com.echothree.model.control.graphql.server.graphql.BaseObject;
import com.echothree.model.data.core.server.entity.ServerService;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("server service mapping")
@GraphQLName("ServerService")
public class ServerServiceObject
        extends BaseObject {

    private final ServerService serverService;

    public ServerServiceObject(ServerService serverService) {
        this.serverService = serverService;
    }

    @GraphQLField
    @GraphQLDescription("server")
    public ServerObject getServer(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasServerAccess(env)
                ? new ServerObject(serverService.getServer()) : null;
    }

    @GraphQLField
    @GraphQLDescription("service")
    public ServiceObject getService(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasServiceAccess(env)
                ? new ServiceObject(serverService.getService()) : null;
    }

}
