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

import com.echothree.model.control.core.server.control.CoreControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.control.user.server.control.UserControl;
import com.echothree.model.data.core.common.EntityListItemTranslationConstants;
import com.echothree.model.data.core.server.entity.EntityListItem;
import com.echothree.model.data.core.server.entity.EntityListItemDetail;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;
import java.util.ArrayList;
import java.util.stream.Collectors;

@GraphQLDescription("entity list item object")
@GraphQLName("EntityListItem")
public class EntityListItemObject
        extends BaseEntityInstanceObject {
    
    private final EntityListItem entityListItem; // Always Present
    
    public EntityListItemObject(EntityListItem entityListItem) {
        super(entityListItem.getPrimaryKey());
        
        this.entityListItem = entityListItem;
    }

    private EntityListItemDetail entityListItemDetail; // Optional, use getEntityListItemDetail()
    
    private EntityListItemDetail getEntityListItemDetail() {
        if(entityListItemDetail == null) {
            entityListItemDetail = entityListItem.getLastDetail();
        }
        
        return entityListItemDetail;
    }

    @GraphQLField
    @GraphQLDescription("entity attribute")
    public EntityAttributeObject getEntityAttribute(final DataFetchingEnvironment env) {
        return CoreSecurityUtils.getHasEntityAttributeAccess(env) ? new EntityAttributeObject(getEntityListItemDetail().getEntityAttribute(), null) : null;
    }

    @GraphQLField
    @GraphQLDescription("entity list item name")
    @GraphQLNonNull
    public String getEntityListItemName() {
        return getEntityListItemDetail().getEntityListItemName();
    }
    
    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return getEntityListItemDetail().getIsDefault();
    }
    
    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return getEntityListItemDetail().getSortOrder();
    }
    
    @GraphQLField
    @GraphQLDescription("description")
    @GraphQLNonNull
    public String getDescription(final DataFetchingEnvironment env) {
        var coreControl = Session.getModelController(CoreControl.class);
        var userControl = Session.getModelController(UserControl.class);

        return coreControl.getBestEntityListItemDescription(entityListItem, userControl.getPreferredLanguageFromUserVisit(BaseGraphQl.getUserVisit(env)));
    }

    @GraphQLField
    @GraphQLDescription("entity list item translation")
    public EntityListItemTranslationObject getEntityListItemTranslation(final DataFetchingEnvironment env) {
        if(CoreSecurityUtils.getHasEntityListItemTranslationAccess(env)) {
            var coreControl = Session.getModelController(CoreControl.class);
            var userControl = Session.getModelController(UserControl.class);
            var entityListItemTranslation = coreControl.getBestEntityListItemTranslation(entityListItem,
                    userControl.getPreferredLanguageFromUserVisit(BaseGraphQl.getUserVisit(env)));

            return entityListItemTranslation == null ? null : new EntityListItemTranslationObject(entityListItemTranslation);
        } else {
            return null;
        }
    }

    @GraphQLField
    @GraphQLDescription("entity list item translations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<EntityListItemTranslationObject> getEntityListItemTranslations(final DataFetchingEnvironment env) {
        if(CoreSecurityUtils.getHasEntityListItemTranslationsAccess(env)) {
            var coreControl = Session.getModelController(CoreControl.class);
            var totalCount = coreControl.countEntityListItemTranslationsByEntityListItem(entityListItem);

            try(var objectLimiter = new ObjectLimiter(env, EntityListItemTranslationConstants.COMPONENT_VENDOR_NAME,
                    EntityListItemTranslationConstants.ENTITY_TYPE_NAME, totalCount)) {
                var entities = coreControl.getEntityListItemTranslationsByEntityListItem(entityListItem);
                var entityListItemTranslations = entities.stream()
                        .map(EntityListItemTranslationObject::new)
                        .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                return new CountedObjects<>(objectLimiter, entityListItemTranslations);
            }
        } else {
            return Connections.emptyConnection();
        }
    }

}
