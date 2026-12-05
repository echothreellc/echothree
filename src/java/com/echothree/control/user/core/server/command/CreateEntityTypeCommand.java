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

import com.echothree.control.user.core.common.form.CreateEntityTypeForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.logic.ComponentVendorLogic;
import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.control.uom.common.UomConstants;
import com.echothree.model.control.uom.server.logic.UnitOfMeasureTypeLogic;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class CreateEntityTypeCommand
        extends BaseSimpleCommand<CreateEntityTypeForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityType.name(), SecurityRoles.Create.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null),
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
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
    ComponentVendorLogic componentVendorLogic;

    @Inject
    EntityTypeLogic entityTypeLogic;

    @Inject
    UnitOfMeasureTypeLogic unitOfMeasureTypeLogic;

    /** Creates a new instance of CreateEntityTypeCommand */
    public CreateEntityTypeCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }
    
    @Override
    protected BaseResult execute() {
        var result = CoreResultFactory.getCreateEntityTypeResult();
        var componentVendor = componentVendorLogic.getComponentVendorByUniversalSpec(this, form);
        EntityType entityType = null;

        if(componentVendor != null) {
            var entityTypeName = form.getEntityTypeName();

            entityType = entityTypeControl.getEntityTypeByName(componentVendor, entityTypeName);

            if(entityType == null) {
                var lockTimeout = unitOfMeasureTypeLogic.checkUnitOfMeasure(this, UomConstants.UnitOfMeasureKindUseType_TIME,
                        form.getLockTimeout(), form.getLockTimeoutUnitOfMeasureTypeName(),
                        null, ExecutionErrors.MissingRequiredLockTimeout.name(), null, ExecutionErrors.MissingRequiredLockTimeoutUnitOfMeasureTypeName.name(),
                        null, ExecutionErrors.UnknownLockTimeoutUnitOfMeasureTypeName.name());

                var guidanceMimeType = entityTypeLogic.checkGuidance(this, form);
                var guidance = form.getGuidance();
                var description = form.getDescription();
                if(description == null && guidance != null) {
                    addExecutionError(ExecutionErrors.MissingRequiredEntityTypeDescription.name());
                }

                if(!hasExecutionErrors()) {
                    var partyPK = getPartyPK();
                    var keepAllHistory = Boolean.valueOf(form.getKeepAllHistory());
                    var isExtensible = Boolean.valueOf(form.getIsExtensible());
                    var sortOrder = Integer.valueOf(form.getSortOrder());

                    entityType = entityTypeControl.createEntityType(componentVendor, entityTypeName, keepAllHistory, lockTimeout,
                            isExtensible, sortOrder, partyPK);

                    if(description != null) {
                        entityTypeControl.createEntityTypeTranslation(entityType, getPreferredLanguage(), description, guidanceMimeType, guidance, partyPK);
                    }
                }
            } else {
                addExecutionError(ExecutionErrors.DuplicateEntityTypeName.name(),
                        componentVendor.getLastDetail().getComponentVendorName(), entityTypeName);
            }
        }

        if(entityType != null) {
            var basePK = entityType.getPrimaryKey();
            var entityTypeDetail = entityType.getLastDetail();

            result.setComponentVendorName(entityTypeDetail.getComponentVendor().getLastDetail().getComponentVendorName());
            result.setEntityTypeName(entityTypeDetail.getEntityTypeName());
            result.setEntityRef(basePK.getEntityRef());
        }

        return result;
    }
    
}
