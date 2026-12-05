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

package com.echothree.control.user.core.server.command;

import com.echothree.control.user.core.common.edit.CoreEditFactory;
import com.echothree.control.user.core.common.edit.EntityListItemEdit;
import com.echothree.control.user.core.common.form.EditEntityListItemForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditEntityListItemResult;
import com.echothree.control.user.core.common.spec.EntityListItemUniversalSpec;
import com.echothree.model.control.core.server.logic.EntityListItemLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityListItem;
import com.echothree.model.data.core.server.entity.MimeType;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseEditCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class EditEntityListItemCommand
        extends BaseEditCommand<EntityListItemUniversalSpec, EntityListItemEdit, EditEntityListItemResult, EntityListItem, EntityListItem> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityListItem.name(), SecurityRoles.Edit.name())
                ))
        ));
        
        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null),
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, false, null, null),
                new FieldDefinition("EntityAttributeName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EntityListItemName", FieldType.ENTITY_NAME, false, null, null)
        );
        
        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EntityListItemName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("IsDefault", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("SortOrder", FieldType.SIGNED_INTEGER, true, null, null),
                new FieldDefinition("Description", FieldType.STRING, false, 1L, 132L),
                new FieldDefinition("GuidanceMimeTypeName", FieldType.MIME_TYPE, false, null, null),
                new FieldDefinition("Guidance", FieldType.STRING, false, null, null)
        );
    }

    @Inject
    EntityListItemLogic entityListItemLogic;

    
    /** Creates a new instance of EditEntityListItemCommand */
    public EditEntityListItemCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }
    
    @Override
   public EditEntityListItemResult getResult() {
        return CoreResultFactory.getEditEntityListItemResult();
    }

    @Override
    public EntityListItemEdit getEdit() {
        return CoreEditFactory.getEntityListItemEdit();
    }

    EntityListItem entityListItem = null;
    
    @Override
    public EntityListItem getEntity(EditEntityListItemResult result) {
        entityListItem = entityListItemLogic.getEntityListItemByUniversalSpec(this,
                spec, editModeToEntityPermission(editMode));

        return entityListItem;
    }

    @Override
    public EntityListItem getLockEntity(EntityListItem entityListItem) {
        return entityListItem;
    }

    @Override
    public void fillInResult(EditEntityListItemResult result, EntityListItem entityListItem) {

        result.setEntityListItem(coreControl.getEntityListItemTransfer(getUserVisit(), entityListItem, null));
    }

    @Override
    public void doLock(EntityListItemEdit edit, EntityListItem entityListItem) {
        var entityListItemTranslation = coreControl.getEntityListItemTranslation(entityListItem, getPreferredLanguage());
        var entityListItemDetail = entityListItem.getLastDetail();

        edit.setEntityListItemName(entityListItemDetail.getEntityListItemName());
        edit.setIsDefault(entityListItemDetail.getIsDefault().toString());
        edit.setSortOrder(entityListItemDetail.getSortOrder().toString());

        if(entityListItemTranslation != null) {
            var guidanceMimeType = entityListItemTranslation.getGuidanceMimeType();

            edit.setDescription(entityListItemTranslation.getDescription());
            edit.setGuidanceMimeTypeName(guidanceMimeType == null ? null : guidanceMimeType.getLastDetail().getMimeTypeName());
            edit.setGuidance(entityListItemTranslation.getGuidance());
        }
    }

    private MimeType guidanceMimeType;

    @Override
    public void canUpdate(EntityListItem entityListItem) {
        var entityListItemName = edit.getEntityListItemName();
        var duplicateEntityListItem = coreControl.getEntityListItemByName(entityListItem.getLastDetail().getEntityAttribute(),
                entityListItemName);

        if(duplicateEntityListItem != null && !entityListItem.equals(duplicateEntityListItem)) {
            var entityAttributeDetail = entityListItem.getLastDetail().getEntityAttribute().getLastDetail();
            var entityTypeDetail = entityAttributeDetail.getEntityType().getLastDetail();

            addExecutionError(ExecutionErrors.DuplicateEntityListItemName.name(),
                    entityTypeDetail.getComponentVendor().getLastDetail().getComponentVendorName(),
                    entityTypeDetail.getEntityTypeName(), entityAttributeDetail.getEntityAttributeName(), entityListItemName);
        } else {
            guidanceMimeType = entityListItemLogic.checkParentTranslation(this, edit);
        }
    }

    @Override
    public void doUpdate(EntityListItem entityListItem) {
        var partyPK = getPartyPK();
        var entityListItemDetailValue = coreControl.getEntityListItemDetailValueForUpdate(entityListItem);
        var entityListItemTranslation = coreControl.getEntityListItemTranslationForUpdate(entityListItem, getPreferredLanguage());
        var description = edit.getDescription();

        entityListItemDetailValue.setEntityListItemName(edit.getEntityListItemName());
        entityListItemDetailValue.setIsDefault(Boolean.valueOf(edit.getIsDefault()));
        entityListItemDetailValue.setSortOrder(Integer.valueOf(edit.getSortOrder()));

        entityListItemLogic.updateEntityListItemFromValue(session, entityListItemDetailValue, partyPK);

        if(description == null) {
            if(entityListItemTranslation != null) {
                coreControl.deleteEntityListItemTranslation(entityListItemTranslation, partyPK);
            }
        } else if(entityListItemTranslation == null) {
            coreControl.createEntityListItemTranslation(entityListItem, getPreferredLanguage(), description, guidanceMimeType, edit.getGuidance(), partyPK);
        } else {
            var entityListItemTranslationValue = coreControl.getEntityListItemTranslationValue(entityListItemTranslation);

            entityListItemTranslationValue.setDescription(description);
            entityListItemTranslationValue.setGuidanceMimeTypePK(guidanceMimeType == null ? null : guidanceMimeType.getPrimaryKey());
            entityListItemTranslationValue.setGuidance(edit.getGuidance());
            coreControl.updateEntityListItemTranslationFromValue(entityListItemTranslationValue, partyPK);
        }
    }
    
}
