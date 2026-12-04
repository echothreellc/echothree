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
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("party application view camera preference object")
@GraphQLName("PartyApplicationViewCameraPreference")
public class PartyApplicationViewCameraPreferenceObject
        extends BaseObject {

    private final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference;

    public PartyApplicationViewCameraPreferenceObject(final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference) {
        this.partyApplicationViewCameraPreference = partyApplicationViewCameraPreference;
    }

    @GraphQLField
    @GraphQLDescription("party")
    public PartyObject getParty(final DataFetchingEnvironment env) {
        var party = partyApplicationViewCameraPreference.getParty();

        return PartySecurityUtils.getHasPartyAccess(env, party) ? new PartyObject(party) : null;
    }

    @GraphQLField
    @GraphQLDescription("application view")
    public ApplicationViewObject getApplicationView(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationViewAccess(env) ? new ApplicationViewObject(partyApplicationViewCameraPreference.getApplicationView()) : null;
    }

    @GraphQLField
    @GraphQLDescription("context entity instance")
    public EntityInstanceObject getContextEntityInstance(final DataFetchingEnvironment env) {
        var contextEntityInstance = partyApplicationViewCameraPreference.getContextEntityInstance();

        return contextEntityInstance != null && CoreSecurityUtils.getHasEntityInstanceAccess(env)
                ? new EntityInstanceObject(contextEntityInstance) : null;
    }

    @GraphQLField
    @GraphQLNonNull
    public Boolean getCameraLocked() {
        return partyApplicationViewCameraPreference.getCameraLocked();
    }

}
