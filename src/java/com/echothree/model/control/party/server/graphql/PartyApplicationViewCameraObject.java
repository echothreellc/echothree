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

package com.echothree.model.control.party.server.graphql;

import com.echothree.model.control.core.server.graphql.ApplicationViewObject;
import com.echothree.model.control.core.server.graphql.CoreSecurityUtils;
import com.echothree.model.control.core.server.graphql.EntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.BaseObject;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("party application view camera object")
@GraphQLName("PartyApplicationViewCamera")
public class PartyApplicationViewCameraObject
        extends BaseObject {

    private final PartyApplicationViewCamera partyApplicationViewCamera;

    public PartyApplicationViewCameraObject(final PartyApplicationViewCamera partyApplicationViewCamera) {
        this.partyApplicationViewCamera = partyApplicationViewCamera;
    }

    @GraphQLField
    @GraphQLDescription("party")
    public PartyObject getParty(final DataFetchingEnvironment env) {
        var party = partyApplicationViewCamera.getParty();

        return PartySecurityUtils.getHasPartyAccess(env, party) ? new PartyObject(party) : null;
    }

    @GraphQLField
    @GraphQLDescription("application view")
    public ApplicationViewObject getApplicationView(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationViewAccess(env) ? new ApplicationViewObject(partyApplicationViewCamera.getApplicationView()) : null;
    }

    @GraphQLField
    @GraphQLDescription("context entity instance")
    public EntityInstanceObject getContextEntityInstance(final DataFetchingEnvironment env) {
        var contextEntityInstance = partyApplicationViewCamera.getContextEntityInstance();

        return contextEntityInstance != null && CoreSecurityUtils.getHasEntityInstanceAccess(env)
                ? new EntityInstanceObject(contextEntityInstance) : null;
    }

    @GraphQLField
    @GraphQLNonNull
    public String getTargetX() {
        return partyApplicationViewCamera.getTargetX().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getTargetY() {
        return partyApplicationViewCamera.getTargetY().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getTargetZ() {
        return partyApplicationViewCamera.getTargetZ().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getYaw() {
        return partyApplicationViewCamera.getYaw().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getPitch() {
        return partyApplicationViewCamera.getPitch().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getZoom() {
        return partyApplicationViewCamera.getZoom().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getPanX() {
        return partyApplicationViewCamera.getPanX().toString();
    }

    @GraphQLField
    @GraphQLNonNull
    public String getPanY() {
        return partyApplicationViewCamera.getPanY().toString();
    }

}
