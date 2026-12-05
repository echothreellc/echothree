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
import com.echothree.control.user.core.common.edit.EntityTypeTranslationEdit;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditEntityTypeTranslationResult;
import com.echothree.control.user.core.common.spec.EntityTypeTranslationSpec;
import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.EntityTypeTranslation;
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
public class EditEntityTypeTranslationCommand
        extends BaseEditCommand<EntityTypeTranslationSpec, EntityTypeTranslationEdit, EditEntityTypeTranslationResult, EntityTypeTranslation, EntityType> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityType.name(), SecurityRoles.Translation.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );

        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("Description", FieldType.STRING, true, 1L, 132L),
                new FieldDefinition("GuidanceMimeTypeName", FieldType.MIME_TYPE, false, null, null),
                new FieldDefinition("Guidance", FieldType.STRING, false, null, null)
        );
    }

    @Inject
    LanguageLogic languageLogic;

    @Inject
    EntityTypeLogic entityTypeLogic;

    /** Creates a new instance of EditEntityTypeTranslationCommand */
    public EditEntityTypeTranslationCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditEntityTypeTranslationResult getResult() {
        return CoreResultFactory.getEditEntityTypeTranslationResult();
    }

    @Override
    public EntityTypeTranslationEdit getEdit() {
        return CoreEditFactory.getEntityTypeTranslationEdit();
    }

    @Override
    public EntityTypeTranslation getEntity(EditEntityTypeTranslationResult result) {
        EntityTypeTranslation entityTypeTranslation = null;
        var componentVendorName = spec.getComponentVendorName();
        var entityTypeName = spec.getEntityTypeName();
        var entityType = entityTypeLogic.getEntityTypeByName(this, componentVendorName, entityTypeName);
        var languageIsoName = spec.getLanguageIsoName();
        var language = languageLogic.getLanguageByName(this, languageIsoName);

        if(!hasExecutionErrors()) {
            entityTypeTranslation = entityTypeControl.getEntityTypeTranslation(entityType, language,
                    editModeToEntityPermission(editMode));

            if(entityTypeTranslation == null) {
                addExecutionError(ExecutionErrors.UnknownEntityTypeTranslation.name(), componentVendorName, entityTypeName, languageIsoName);
            }
        }

        return entityTypeTranslation;
    }

    @Override
    public EntityType getLockEntity(EntityTypeTranslation entityTypeTranslation) {
        return entityTypeTranslation.getEntityType();
    }

    @Override
    public void fillInResult(EditEntityTypeTranslationResult result, EntityTypeTranslation entityTypeTranslation) {
        result.setEntityTypeTranslation(entityTypeControl.getEntityTypeTranslationTransfer(getUserVisit(), entityTypeTranslation));
    }

    @Override
    public void doLock(EntityTypeTranslationEdit edit, EntityTypeTranslation entityTypeTranslation) {
        var guidanceMimeType = entityTypeTranslation.getGuidanceMimeType();

        edit.setDescription(entityTypeTranslation.getDescription());
        edit.setGuidanceMimeTypeName(guidanceMimeType == null ? null : guidanceMimeType.getLastDetail().getMimeTypeName());
        edit.setGuidance(entityTypeTranslation.getGuidance());
    }

    private MimeType guidanceMimeType;

    @Override
    public void canUpdate(EntityTypeTranslation entityTypeTranslation) {
        guidanceMimeType = entityTypeLogic.checkGuidance(this, edit);
    }

    @Override
    public void doUpdate(EntityTypeTranslation entityTypeTranslation) {
        var entityTypeTranslationValue = entityTypeControl.getEntityTypeTranslationValue(entityTypeTranslation);

        entityTypeTranslationValue.setDescription(edit.getDescription());
        entityTypeTranslationValue.setGuidanceMimeTypePK(guidanceMimeType == null ? null : guidanceMimeType.getPrimaryKey());
        entityTypeTranslationValue.setGuidance(edit.getGuidance());

        entityTypeControl.updateEntityTypeTranslationFromValue(entityTypeTranslationValue, getPartyPK());
    }

}
