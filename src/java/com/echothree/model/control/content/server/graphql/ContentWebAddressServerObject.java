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

package com.echothree.model.control.content.server.graphql;

import com.echothree.model.control.core.server.graphql.CoreSecurityUtils;
import com.echothree.model.control.core.server.graphql.ServerObject;
import com.echothree.model.control.graphql.server.graphql.BaseObject;
import com.echothree.model.data.content.server.entity.ContentWebAddressServer;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("backend server mapping for a content web address")
@GraphQLName("ContentWebAddressServer")
public class ContentWebAddressServerObject
        extends BaseObject {

    private final ContentWebAddressServer contentWebAddressServer;

    public ContentWebAddressServerObject(ContentWebAddressServer contentWebAddressServer) {
        this.contentWebAddressServer = contentWebAddressServer;
    }

    @GraphQLField
    @GraphQLDescription("content web address")
    public ContentWebAddressObject getContentWebAddress(final DataFetchingEnvironment env) {
        return ContentSecurityUtils.getHasContentWebAddressAccess(env)
                ? new ContentWebAddressObject(contentWebAddressServer.getContentWebAddress()) : null;
    }

    @GraphQLField
    @GraphQLDescription("server")
    public ServerObject getServer(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasServerAccess(env)
                ? new ServerObject(contentWebAddressServer.getServer()) : null;
    }

}
