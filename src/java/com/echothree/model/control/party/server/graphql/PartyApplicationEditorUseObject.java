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
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.party.server.logic.PartyApplicationEditorUseLogic;
import com.echothree.model.control.party.server.logic.PartyApplicationEditorUseLogic.EffectiveSettings;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUse;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUseDetail;
import com.echothree.util.common.message.ExecutionErrors;
import graphql.GraphqlErrorBuilder;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.execution.DataFetcherResult;
import graphql.schema.DataFetcher;
import graphql.schema.DataFetchingEnvironment;
import javax.enterprise.inject.spi.CDI;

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

    private EffectiveSettings effectiveSettings;

    private EffectiveSettings getEffectiveSettings(final DataFetchingEnvironment env) {
        var userSession = BaseGraphQl.getUserSession(env);
        var preference = getPartyApplicationEditorUseDetail();
        EffectiveSettings settings = null;

        if(userSession != null && preference.getPartyPK().equals(userSession.getPartyPK())) {
            if(effectiveSettings == null) {
                var logic = CDI.current().select(PartyApplicationEditorUseLogic.class).get();

                effectiveSettings = logic.getEffectiveSettings(preference);
            }

            settings = effectiveSettings;
        }

        return settings;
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
    @GraphQLDataFetcher(ApplicationEditorFetcher.class)
    public ApplicationEditorObject getApplicationEditor(final DataFetchingEnvironment env) {
        var settings = getEffectiveSettings(env);
        var applicationEditor = settings == null ? getPartyApplicationEditorUseDetail().getApplicationEditor() : settings.applicationEditor();

        return applicationEditor != null && CoreSecurityUtils.getHasApplicationEditorAccess(env)
                ? new ApplicationEditorObject(applicationEditor) : null;
    }

    @GraphQLField
    @GraphQLDescription("preferred height")
    public Integer getPreferredHeight(final DataFetchingEnvironment env) {
        var settings = getEffectiveSettings(env);

        return settings == null ? getPartyApplicationEditorUseDetail().getPreferredHeight() : settings.preferredHeight();
    }

    @GraphQLField
    @GraphQLDescription("preferred width")
    public Integer getPreferredWidth(final DataFetchingEnvironment env) {
        var settings = getEffectiveSettings(env);

        return settings == null ? getPartyApplicationEditorUseDetail().getPreferredWidth() : settings.preferredWidth();
    }

    public static class ApplicationEditorFetcher
            implements DataFetcher<DataFetcherResult<ApplicationEditorObject>> {

        @Override
        public DataFetcherResult<ApplicationEditorObject> get(DataFetchingEnvironment env) {
            PartyApplicationEditorUseObject preference = env.getSource();
            var result = DataFetcherResult.<ApplicationEditorObject>newResult();

            if(CoreSecurityUtils.getHasApplicationEditorAccess(env)) {
                var settings = preference.getEffectiveSettings(env);

                if(settings != null && settings.applicationEditor() == null) {
                    result.error(GraphqlErrorBuilder.newError(env).message(ExecutionErrors.UnknownDefaultApplicationEditor.name()).build());
                } else {
                    result.data(preference.getApplicationEditor(env));
                }
            }

            return result.build();
        }

    }

}
