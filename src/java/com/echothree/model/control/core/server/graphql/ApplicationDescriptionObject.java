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

import com.echothree.model.control.graphql.server.graphql.BaseObject;
import com.echothree.model.control.party.server.graphql.LanguageObject;
import com.echothree.model.control.party.server.graphql.PartySecurityUtils;
import com.echothree.model.data.core.server.entity.ApplicationDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLName("ApplicationDescription")
public class ApplicationDescriptionObject
        extends BaseObject {

    private final ApplicationDescription applicationDescription;

    public ApplicationDescriptionObject(ApplicationDescription applicationDescription) {
        this.applicationDescription = applicationDescription;
    }

    @GraphQLField
    public ApplicationObject getApplication(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasApplicationAccess(env)
                ? new ApplicationObject(applicationDescription.getApplication()) : null;
    }

    @GraphQLField
    public LanguageObject getLanguage(final DataFetchingEnvironment env) {
        return PartySecurityUtils.getHasLanguageAccess(env) ? new LanguageObject(applicationDescription.getLanguage()) : null;
    }

    @GraphQLField
    @GraphQLNonNull
    public String getDescription() {
        return applicationDescription.getDescription();
    }

}
