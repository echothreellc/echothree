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

import com.echothree.model.control.graphql.server.graphql.BaseObject;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("component version object")
@GraphQLName("ComponentVersion")
public class ComponentVersionObject
        extends BaseObject {

    private final ComponentVersion componentVersion;

    public ComponentVersionObject(ComponentVersion componentVersion) {
        this.componentVersion = componentVersion;
    }

    @GraphQLField
    @GraphQLDescription("component")
    public ComponentObject getComponent(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasComponentAccess(env)
                ? new ComponentObject(componentVersion.getComponent()) : null;
    }

    @GraphQLField
    @GraphQLDescription("major revision")
    @GraphQLNonNull
    public int getMajorRevision() {
        return componentVersion.getMajorRevision();
    }

    @GraphQLField
    @GraphQLDescription("minor revision")
    @GraphQLNonNull
    public int getMinorRevision() {
        return componentVersion.getMinorRevision();
    }

    @GraphQLField
    @GraphQLDescription("component stage")
    public ComponentStageObject getComponentStage(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasComponentStageAccess(env)
                ? new ComponentStageObject(componentVersion.getComponentStage()) : null;
    }

    @GraphQLField
    @GraphQLDescription("build number")
    @GraphQLNonNull
    public int getBuildNumber() {
        return componentVersion.getBuildNumber();
    }

}
