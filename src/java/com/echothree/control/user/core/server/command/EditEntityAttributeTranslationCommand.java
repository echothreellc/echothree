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
import com.echothree.control.user.core.common.edit.EntityAttributeTranslationEdit;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditEntityAttributeTranslationResult;
import com.echothree.control.user.core.common.spec.EntityAttributeTranslationSpec;
import com.echothree.model.control.core.server.logic.EntityAttributeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityAttribute;
import com.echothree.model.data.core.server.entity.EntityAttributeTranslation;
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
public class EditEntityAttributeTranslationCommand
        extends BaseEditCommand<EntityAttributeTranslationSpec, EntityAttributeTranslationEdit, EditEntityAttributeTranslationResult, EntityAttributeTranslation, EntityAttribute> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityAttribute.name(), SecurityRoles.Translation.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("EntityAttributeName", FieldType.ENTITY_NAME, true, null, null),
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
    EntityAttributeLogic entityAttributeLogic;

    /** Creates a new instance of EditEntityAttributeTranslationCommand */
    public EditEntityAttributeTranslationCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditEntityAttributeTranslationResult getResult() {
        return CoreResultFactory.getEditEntityAttributeTranslationResult();
    }

    @Override
    public EntityAttributeTranslationEdit getEdit() {
        return CoreEditFactory.getEntityAttributeTranslationEdit();
    }

    @Override
    public EntityAttributeTranslation getEntity(EditEntityAttributeTranslationResult result) {
        EntityAttributeTranslation entityAttributeTranslation = null;
        var componentVendorName = spec.getComponentVendorName();
        var entityTypeName = spec.getEntityTypeName();
        var entityAttributeName = spec.getEntityAttributeName();
        var entityAttribute = entityAttributeLogic.getEntityAttributeByName(this, componentVendorName, entityTypeName, entityAttributeName);
        var languageIsoName = spec.getLanguageIsoName();
        var language = languageLogic.getLanguageByName(this, languageIsoName);

        if(!hasExecutionErrors()) {
            entityAttributeTranslation = coreControl.getEntityAttributeTranslation(entityAttribute, language,
                    editModeToEntityPermission(editMode));

            if(entityAttributeTranslation == null) {
                addExecutionError(ExecutionErrors.UnknownEntityAttributeTranslation.name(), componentVendorName, entityTypeName, entityAttributeName, languageIsoName);
            }
        }

        return entityAttributeTranslation;
    }

    @Override
    public EntityAttribute getLockEntity(EntityAttributeTranslation entityAttributeTranslation) {
        return entityAttributeTranslation.getEntityAttribute();
    }

    @Override
    public void fillInResult(EditEntityAttributeTranslationResult result, EntityAttributeTranslation entityAttributeTranslation) {
        result.setEntityAttributeTranslation(coreControl.getEntityAttributeTranslationTransfer(getUserVisit(), entityAttributeTranslation));
    }

    @Override
    public void doLock(EntityAttributeTranslationEdit edit, EntityAttributeTranslation entityAttributeTranslation) {
        var guidanceMimeType = entityAttributeTranslation.getGuidanceMimeType();

        edit.setDescription(entityAttributeTranslation.getDescription());
        edit.setGuidanceMimeTypeName(guidanceMimeType == null ? null : guidanceMimeType.getLastDetail().getMimeTypeName());
        edit.setGuidance(entityAttributeTranslation.getGuidance());
    }

    private MimeType guidanceMimeType;

    @Override
    public void canUpdate(EntityAttributeTranslation entityAttributeTranslation) {
        guidanceMimeType = entityAttributeLogic.checkGuidance(this, edit);
    }

    @Override
    public void doUpdate(EntityAttributeTranslation entityAttributeTranslation) {
        var entityAttributeTranslationValue = coreControl.getEntityAttributeTranslationValue(entityAttributeTranslation);

        entityAttributeTranslationValue.setDescription(edit.getDescription());
        entityAttributeTranslationValue.setGuidanceMimeTypePK(guidanceMimeType == null ? null : guidanceMimeType.getPrimaryKey());
        entityAttributeTranslationValue.setGuidance(edit.getGuidance());

        coreControl.updateEntityAttributeTranslationFromValue(entityAttributeTranslationValue, getPartyPK());
    }

}
