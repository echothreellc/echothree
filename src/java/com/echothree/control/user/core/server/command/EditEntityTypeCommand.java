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
import com.echothree.control.user.core.common.edit.EntityTypeEdit;
import com.echothree.control.user.core.common.form.EditEntityTypeForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditEntityTypeResult;
import com.echothree.control.user.core.common.spec.EntityTypeUniversalSpec;
import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.control.uom.common.UomConstants;
import com.echothree.model.control.uom.server.logic.UnitOfMeasureTypeLogic;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.MimeType;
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
public class EditEntityTypeCommand
        extends BaseEditCommand<EntityTypeUniversalSpec, EntityTypeEdit, EditEntityTypeResult, EntityType, EntityType> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityType.name(), SecurityRoles.Edit.name())
                ))
        ));
        
        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, false, null, null),
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
        );
                
        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("KeepAllHistory", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("LockTimeout", FieldType.UNSIGNED_LONG, false, null, null),
                new FieldDefinition("LockTimeoutUnitOfMeasureTypeName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("IsExtensible", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("SortOrder", FieldType.SIGNED_INTEGER, true, null, null),
                new FieldDefinition("Description", FieldType.STRING, false, 1L, 132L),
                new FieldDefinition("GuidanceMimeTypeName", FieldType.MIME_TYPE, false, null, null),
                new FieldDefinition("Guidance", FieldType.STRING, false, null, null)
        );
    }

    @Inject
    EntityTypeLogic entityTypeLogic;

    @Inject
    UnitOfMeasureTypeLogic unitOfMeasureTypeLogic;

    /** Creates a new instance of EditEntityTypeCommand */
    public EditEntityTypeCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }
    
    @Override
   public EditEntityTypeResult getResult() {
        return CoreResultFactory.getEditEntityTypeResult();
    }

    @Override
    public EntityTypeEdit getEdit() {
        return CoreEditFactory.getEntityTypeEdit();
    }

    @Override
    public EntityType getEntity(EditEntityTypeResult result) {
        return entityTypeLogic.getEntityTypeByUniversalSpec(this, spec, editModeToEntityPermission(editMode));
    }

    @Override
    public EntityType getLockEntity(EntityType entityType) {
        return entityType;
    }

    @Override
    public void fillInResult(EditEntityTypeResult result, EntityType entityType) {
        result.setEntityType(entityTypeControl.getEntityTypeTransfer(getUserVisit(), entityType));
    }

    @Override
    public void doLock(EntityTypeEdit edit, EntityType entityType) {
        var entityTypeTranslation = entityTypeControl.getEntityTypeTranslation(entityType, getPreferredLanguage());
        var entityTypeDetail = entityType.getLastDetail();
        UnitOfMeasureTypeLogic.StringUnitOfMeasure stringUnitOfMeasure;

        edit.setEntityTypeName(entityTypeDetail.getEntityTypeName());
        stringUnitOfMeasure = unitOfMeasureTypeLogic.unitOfMeasureToString(this, UomConstants.UnitOfMeasureKindUseType_TIME, entityTypeDetail.getLockTimeout());
        edit.setLockTimeoutUnitOfMeasureTypeName(stringUnitOfMeasure.getUnitOfMeasureTypeName());
        edit.setLockTimeout(stringUnitOfMeasure.getValue());
        edit.setKeepAllHistory(entityTypeDetail.getKeepAllHistory().toString());
        edit.setIsExtensible(entityTypeDetail.getIsExtensible().toString());
        edit.setSortOrder(entityTypeDetail.getSortOrder().toString());

        if(entityTypeTranslation != null) {
            var guidanceMimeType = entityTypeTranslation.getGuidanceMimeType();

            edit.setDescription(entityTypeTranslation.getDescription());
            edit.setGuidanceMimeTypeName(guidanceMimeType == null ? null : guidanceMimeType.getLastDetail().getMimeTypeName());
            edit.setGuidance(entityTypeTranslation.getGuidance());
        }
    }

    private Long lockTimeout;
    private MimeType guidanceMimeType;

    @Override
    public void canUpdate(EntityType entityType) {
        var componentVendor = entityType.getLastDetail().getComponentVendor();
        var entityTypeName = edit.getEntityTypeName();
        var duplicateEntityType = entityTypeControl.getEntityTypeByName(componentVendor, entityTypeName);

        if(duplicateEntityType != null && !entityType.equals(duplicateEntityType)) {
            addExecutionError(ExecutionErrors.DuplicateEntityTypeName.name(), componentVendor.getLastDetail().getComponentVendorName(), entityTypeName);
        } else {
            lockTimeout = unitOfMeasureTypeLogic.checkUnitOfMeasure(this, UomConstants.UnitOfMeasureKindUseType_TIME,
                    edit.getLockTimeout(), edit.getLockTimeoutUnitOfMeasureTypeName(),
                    null, ExecutionErrors.MissingRequiredLockTimeout.name(), null, ExecutionErrors.MissingRequiredLockTimeoutUnitOfMeasureTypeName.name(),
                    null, ExecutionErrors.UnknownLockTimeoutUnitOfMeasureTypeName.name());
            guidanceMimeType = entityTypeLogic.checkGuidance(this, edit);
            if(edit.getDescription() == null && edit.getGuidance() != null) {
                addExecutionError(ExecutionErrors.MissingRequiredEntityTypeDescription.name());
            }
        }
    }

    @Override
    public void doUpdate(EntityType entityType) {
        var partyPK = getPartyPK();
        var entityTypeDetailValue = entityTypeControl.getEntityTypeDetailValueForUpdate(entityType);
        var entityTypeTranslation = entityTypeControl.getEntityTypeTranslationForUpdate(entityType, getPreferredLanguage());
        var description = edit.getDescription();

        entityTypeDetailValue.setEntityTypeName(edit.getEntityTypeName());
        entityTypeDetailValue.setKeepAllHistory(Boolean.valueOf(edit.getKeepAllHistory()));
        entityTypeDetailValue.setLockTimeout(lockTimeout);
        entityTypeDetailValue.setIsExtensible(Boolean.valueOf(edit.getIsExtensible()));
        entityTypeDetailValue.setSortOrder(Integer.valueOf(edit.getSortOrder()));

        entityTypeControl.updateEntityTypeFromValue(entityTypeDetailValue, partyPK);

        if(description == null) {
            if(entityTypeTranslation != null) {
                entityTypeControl.deleteEntityTypeTranslation(entityTypeTranslation, partyPK);
            }
        } else if(entityTypeTranslation == null) {
            entityTypeControl.createEntityTypeTranslation(entityType, getPreferredLanguage(), description, guidanceMimeType, edit.getGuidance(), partyPK);
        } else {
            var entityTypeTranslationValue = entityTypeControl.getEntityTypeTranslationValue(entityTypeTranslation);

            entityTypeTranslationValue.setDescription(description);
            entityTypeTranslationValue.setGuidanceMimeTypePK(guidanceMimeType == null ? null : guidanceMimeType.getPrimaryKey());
            entityTypeTranslationValue.setGuidance(edit.getGuidance());
            entityTypeControl.updateEntityTypeTranslationFromValue(entityTypeTranslationValue, partyPK);
        }
    }
    
}
