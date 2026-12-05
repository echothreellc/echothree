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

package com.echothree.model.control.core.server.transfer;

import com.echothree.model.control.core.common.transfer.EntityTypeTranslationTransfer;
import com.echothree.model.control.core.server.control.EntityTypeControl;
import com.echothree.model.control.core.server.control.MimeTypeControl;
import com.echothree.model.data.core.server.entity.EntityTypeTranslation;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class EntityTypeTranslationTransferCache
        extends BaseCoreDescriptionTransferCache<EntityTypeTranslation, EntityTypeTranslationTransfer> {

    @Inject
    EntityTypeControl entityTypeControl;

    @Inject
    MimeTypeControl mimeTypeControl;

    /** Creates a new instance of EntityTypeTranslationTransferCache */
    protected EntityTypeTranslationTransferCache() {
        super();
    }

    public EntityTypeTranslationTransfer getTransfer(UserVisit userVisit, EntityTypeTranslation entityTypeTranslation) {
        var entityTypeTranslationTransfer = get(entityTypeTranslation);

        if(entityTypeTranslationTransfer == null) {
            var entityTypeTransfer = entityTypeControl.getEntityTypeTransfer(userVisit, entityTypeTranslation.getEntityType());
            var languageTransfer = partyControl.getLanguageTransfer(userVisit, entityTypeTranslation.getLanguage());
            var guidanceMimeType = entityTypeTranslation.getGuidanceMimeType();

            entityTypeTranslationTransfer = new EntityTypeTranslationTransfer(entityTypeTransfer, languageTransfer, entityTypeTranslation.getDescription(),
                    guidanceMimeType == null ? null : mimeTypeControl.getMimeTypeTransfer(userVisit, guidanceMimeType), entityTypeTranslation.getGuidance());
            put(userVisit, entityTypeTranslation, entityTypeTranslationTransfer);
        }

        return entityTypeTranslationTransfer;
    }

}
