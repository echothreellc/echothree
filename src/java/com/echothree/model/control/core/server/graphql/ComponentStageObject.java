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
import com.echothree.model.data.core.server.entity.ComponentStage;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;

@GraphQLDescription("component stage object")
@GraphQLName("ComponentStage")
public class ComponentStageObject
        extends BaseEntityInstanceObject {

    private final ComponentStage componentStage;

    public ComponentStageObject(ComponentStage componentStage) {
        super(componentStage.getPrimaryKey());

        this.componentStage = componentStage;
    }

    @GraphQLField
    @GraphQLDescription("component stage name")
    @GraphQLNonNull
    public String getComponentStageName() {
        return componentStage.getComponentStageName();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription() {
        return componentStage.getDescription();
    }

    @GraphQLField
    @GraphQLDescription("relative age")
    @GraphQLNonNull
    public int getRelativeAge() {
        return componentStage.getRelativeAge();
    }

}
