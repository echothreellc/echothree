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

import com.echothree.model.control.core.server.graphql.ApplicationObject;
import com.echothree.model.control.core.server.graphql.CoreSecurityUtils;
import com.echothree.model.control.core.server.graphql.EntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.BaseObject;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("party entity instance position object")
@GraphQLName("PartyEntityInstancePosition")
public class PartyEntityInstancePositionObject
        extends BaseObject {

    private final PartyEntityInstancePosition partyEntityInstancePosition;

    public PartyEntityInstancePositionObject(final PartyEntityInstancePosition partyEntityInstancePosition) {
        this.partyEntityInstancePosition = partyEntityInstancePosition;
    }

    @GraphQLField
    @GraphQLDescription("party")
    public PartyObject getParty(final DataFetchingEnvironment env) {
        var party = partyEntityInstancePosition.getParty();

        return PartySecurityUtils.getHasPartyAccess(env, party) ? new PartyObject(party) : null;
    }

    @GraphQLField
    @GraphQLDescription("application")
    public ApplicationObject getApplication(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationAccess(env) ? new ApplicationObject(partyEntityInstancePosition.getApplication()) : null;
    }

    @GraphQLField
    @GraphQLDescription("entity instance")
    public EntityInstanceObject getEntityInstance(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasEntityInstanceAccess(env) ? new EntityInstanceObject(partyEntityInstancePosition.getEntityInstance()) : null;
    }

    @GraphQLField
    @GraphQLDescription("x coordinate")
    @GraphQLNonNull
    public String getX() {
        return partyEntityInstancePosition.getX().toString();
    }

    @GraphQLField
    @GraphQLDescription("y coordinate")
    @GraphQLNonNull
    public String getY() {
        return partyEntityInstancePosition.getY().toString();
    }

    @GraphQLField
    @GraphQLDescription("z coordinate")
    @GraphQLNonNull
    public String getZ() {
        return partyEntityInstancePosition.getZ().toString();
    }

}
