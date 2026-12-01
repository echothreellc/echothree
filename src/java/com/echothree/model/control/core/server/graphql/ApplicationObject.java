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

import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("application object")
@GraphQLName("Application")
public class ApplicationObject
        extends BaseEntityInstanceObject {

    private final Application application; // Always Present

    public ApplicationObject(Application application) {
        super(application.getPrimaryKey());

        this.application = application;
    }

    private ApplicationDetail applicationDetail; // Optional, use getApplicationDetail()

    private ApplicationDetail getApplicationDetail() {
        if(applicationDetail == null) {
            applicationDetail = application.getLastDetail();
        }

        return applicationDetail;
    }

    @GraphQLField
    @GraphQLDescription("application name")
    @GraphQLNonNull
    public String getApplicationName() {
        return getApplicationDetail().getApplicationName();
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getApplicationDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getApplicationDetail().getSortOrder();
    }

    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var applicationControl = Session.getModelController(ApplicationControl.class);

        return applicationControl.getBestApplicationDescription(application, BaseGraphQl.getLanguageEntity(env));
    }

}
