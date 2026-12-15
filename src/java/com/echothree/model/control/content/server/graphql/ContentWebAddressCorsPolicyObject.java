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

package com.echothree.model.control.content.server.graphql;

import com.echothree.model.control.core.server.graphql.CoreSecurityUtils;
import com.echothree.model.control.core.server.graphql.ServiceObject;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.data.content.server.entity.ContentWebAddressCorsPolicy;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("CORS approval for a web address and service on its standard port")
@GraphQLName("ContentWebAddressCorsPolicy")
public class ContentWebAddressCorsPolicyObject
        extends BaseEntityInstanceObject {

    private final ContentWebAddressCorsPolicy contentWebAddressCorsPolicy;

    public ContentWebAddressCorsPolicyObject(ContentWebAddressCorsPolicy contentWebAddressCorsPolicy) {
        super(contentWebAddressCorsPolicy.getPrimaryKey());

        this.contentWebAddressCorsPolicy = contentWebAddressCorsPolicy;
    }

    @GraphQLField
    @GraphQLDescription("content web address")
    public ContentWebAddressObject getContentWebAddress(final DataFetchingEnvironment env) {
        return ContentSecurityUtils.getHasContentWebAddressAccess(env)
                ? new ContentWebAddressObject(contentWebAddressCorsPolicy.getContentWebAddress()) : null;
    }

    @GraphQLField
    @GraphQLDescription("service")
    public ServiceObject getService(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasServiceAccess(env)
                ? new ServiceObject(contentWebAddressCorsPolicy.getService()) : null;
    }

}
