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

import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentDetail;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("component object")
@GraphQLName("Component")
public class ComponentObject
        extends BaseEntityInstanceObject {

    private final ComponentDetail componentDetail;

    public ComponentObject(Component component) {
        super(component.getPrimaryKey());

        componentDetail = component.getActiveDetail();
    }

    @GraphQLField
    @GraphQLDescription("component name")
    @GraphQLNonNull
    public String getComponentName() {
        return componentDetail.getComponentName();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription() {
        return componentDetail.getDescription();
    }

    @GraphQLField
    @GraphQLDescription("component vendor")
    public ComponentVendorObject getComponentVendor(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasComponentVendorAccess(env)
                ? new ComponentVendorObject(componentDetail.getComponentVendor()) : null;
    }

}
