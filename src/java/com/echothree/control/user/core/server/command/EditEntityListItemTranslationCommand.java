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
import com.echothree.control.user.core.common.edit.EntityListItemTranslationEdit;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditEntityListItemTranslationResult;
import com.echothree.control.user.core.common.spec.EntityListItemTranslationSpec;
import com.echothree.model.control.core.server.logic.EntityListItemLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityListItem;
import com.echothree.model.data.core.server.entity.EntityListItemTranslation;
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
public class EditEntityListItemTranslationCommand
        extends BaseEditCommand<EntityListItemTranslationSpec, EntityListItemTranslationEdit, EditEntityListItemTranslationResult, EntityListItemTranslation, EntityListItem> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityListItem.name(), SecurityRoles.Translation.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("EntityAttributeName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityListItemName", FieldType.ENTITY_NAME, true, null, null),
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
    EntityListItemLogic entityListItemLogic;

    /** Creates a new instance of EditEntityListItemTranslationCommand */
    public EditEntityListItemTranslationCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditEntityListItemTranslationResult getResult() {
        return CoreResultFactory.getEditEntityListItemTranslationResult();
    }

    @Override
    public EntityListItemTranslationEdit getEdit() {
        return CoreEditFactory.getEntityListItemTranslationEdit();
    }

    @Override
    public EntityListItemTranslation getEntity(EditEntityListItemTranslationResult result) {
        EntityListItemTranslation entityListItemTranslation = null;
        var componentVendorName = spec.getComponentVendorName();
        var entityTypeName = spec.getEntityTypeName();
        var entityAttributeName = spec.getEntityAttributeName();
        var entityListItemName = spec.getEntityListItemName();
        var entityListItem = entityListItemLogic.getEntityListItemByName(this, componentVendorName, entityTypeName, entityAttributeName, entityListItemName);
        var languageIsoName = spec.getLanguageIsoName();
        var language = languageLogic.getLanguageByName(this, languageIsoName);

        if(!hasExecutionErrors()) {
            entityListItemTranslation = coreControl.getEntityListItemTranslation(entityListItem, language,
                    editModeToEntityPermission(editMode));

            if(entityListItemTranslation == null) {
                addExecutionError(ExecutionErrors.UnknownEntityListItemTranslation.name(), componentVendorName, entityTypeName, entityAttributeName, entityListItemName, languageIsoName);
            }
        }

        return entityListItemTranslation;
    }

    @Override
    public EntityListItem getLockEntity(EntityListItemTranslation entityListItemTranslation) {
        return entityListItemTranslation.getEntityListItem();
    }

    @Override
    public void fillInResult(EditEntityListItemTranslationResult result, EntityListItemTranslation entityListItemTranslation) {
        result.setEntityListItemTranslation(coreControl.getEntityListItemTranslationTransfer(getUserVisit(), entityListItemTranslation));
    }

    @Override
    public void doLock(EntityListItemTranslationEdit edit, EntityListItemTranslation entityListItemTranslation) {
        var guidanceMimeType = entityListItemTranslation.getGuidanceMimeType();

        edit.setDescription(entityListItemTranslation.getDescription());
        edit.setGuidanceMimeTypeName(guidanceMimeType == null ? null : guidanceMimeType.getLastDetail().getMimeTypeName());
        edit.setGuidance(entityListItemTranslation.getGuidance());
    }

    private MimeType guidanceMimeType;

    @Override
    public void canUpdate(EntityListItemTranslation entityListItemTranslation) {
        guidanceMimeType = entityListItemLogic.checkGuidance(this, edit);
    }

    @Override
    public void doUpdate(EntityListItemTranslation entityListItemTranslation) {
        var entityListItemTranslationValue = coreControl.getEntityListItemTranslationValue(entityListItemTranslation);

        entityListItemTranslationValue.setDescription(edit.getDescription());
        entityListItemTranslationValue.setGuidanceMimeTypePK(guidanceMimeType == null ? null : guidanceMimeType.getPrimaryKey());
        entityListItemTranslationValue.setGuidance(edit.getGuidance());

        coreControl.updateEntityListItemTranslationFromValue(entityListItemTranslationValue, getPartyPK());
    }

}
