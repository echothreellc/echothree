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


import com.echothree.model.control.core.server.graphql.ApplicationEditorObject;
import com.echothree.model.control.core.server.graphql.ApplicationEditorUseObject;
import com.echothree.model.control.core.server.graphql.CoreSecurityUtils;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUse;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUseDetail;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("party application editor use object")
@GraphQLName("PartyApplicationEditorUse")
public class PartyApplicationEditorUseObject
        extends BaseEntityInstanceObject {

    private final PartyApplicationEditorUse partyApplicationEditorUse;

    public PartyApplicationEditorUseObject(PartyApplicationEditorUse partyApplicationEditorUse) {
        super(partyApplicationEditorUse.getPrimaryKey());

        this.partyApplicationEditorUse = partyApplicationEditorUse;
    }

    private PartyApplicationEditorUseDetail partyApplicationEditorUseDetail;

    private PartyApplicationEditorUseDetail getPartyApplicationEditorUseDetail() {
        if(partyApplicationEditorUseDetail == null) {
            partyApplicationEditorUseDetail = partyApplicationEditorUse.getLastDetail();
        }

        return partyApplicationEditorUseDetail;
    }

    @GraphQLField
    @GraphQLDescription("party")
    public PartyObject getParty(final DataFetchingEnvironment env) {
        var party = getPartyApplicationEditorUseDetail().getParty();

        return PartySecurityUtils.getHasPartyAccess(env, party) ? new PartyObject(party) : null;
    }

    @GraphQLField
    @GraphQLDescription("application editor use")
    public ApplicationEditorUseObject getApplicationEditorUse(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationEditorUseAccess(env)
                ? new ApplicationEditorUseObject(getPartyApplicationEditorUseDetail().getApplicationEditorUse()) : null;
    }

    @GraphQLField
    @GraphQLDescription("preferred application editor")
    public ApplicationEditorObject getApplicationEditor(final DataFetchingEnvironment env) {
        var applicationEditor = getPartyApplicationEditorUseDetail().getApplicationEditor();

        return applicationEditor != null && CoreSecurityUtils.getHasApplicationEditorAccess(env)
                ? new ApplicationEditorObject(applicationEditor) : null;
    }

    @GraphQLField
    @GraphQLDescription("preferred height")
    public Integer getPreferredHeight() {
        return getPartyApplicationEditorUseDetail().getPreferredHeight();
    }

    @GraphQLField
    @GraphQLDescription("preferred width")
    public Integer getPreferredWidth() {
        return getPartyApplicationEditorUseDetail().getPreferredWidth();
    }

}
