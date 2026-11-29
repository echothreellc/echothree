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
import com.echothree.control.user.core.common.edit.EntityInstanceDescriptionEdit;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditEntityInstanceDescriptionResult;
import com.echothree.control.user.core.common.spec.EntityInstanceDescriptionSpec;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.EntityInstanceDescription;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseEditCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import com.echothree.util.server.persistence.BaseEntity;
import com.echothree.util.server.persistence.PersistenceUtils;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class EditEntityInstanceDescriptionCommand
        extends BaseEditCommand<EntityInstanceDescriptionSpec, EntityInstanceDescriptionEdit, EditEntityInstanceDescriptionResult, EntityInstanceDescription, EntityInstance> {

    private static final CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private static final List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private static final List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityInstance.name(), SecurityRoles.Description.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );

        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("Description", FieldType.STRING, true, 1L, 132L)
        );
    }

    @Inject
    EntityInstanceControl entityInstanceControl;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of EditEntityInstanceDescriptionCommand */
    public EditEntityInstanceDescriptionCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditEntityInstanceDescriptionResult getResult() {
        return CoreResultFactory.getEditEntityInstanceDescriptionResult();
    }

    @Override
    public EntityInstanceDescriptionEdit getEdit() {
        return CoreEditFactory.getEntityInstanceDescriptionEdit();
    }

    @Override
    public EntityInstanceDescription getEntity(EditEntityInstanceDescriptionResult result) {
        var entityInstance = entityInstanceLogic.getEntityInstanceForDescription(this, spec);
        var language = languageLogic.getLanguageByName(this, spec.getLanguageIsoName());
        EntityInstanceDescription entityInstanceDescription = null;

        if(!hasExecutionErrors()) {
            entityInstanceDescription = entityInstanceLogic.getEntityInstanceDescription(this, entityInstance, language,
                    editModeToEntityPermission(editMode));
        }

        return entityInstanceDescription;
    }

    @Override
    public EntityInstance getLockEntity(EntityInstanceDescription entityInstanceDescription) {
        return entityInstanceDescription.getEntityInstance();
    }

    @Override
    protected BasePK getLockTargetPK(BaseEntity lockTarget) {
        return PersistenceUtils.getInstance().getBasePKFromEntityInstance((EntityInstance)lockTarget);
    }

    @Override
    public void fillInResult(EditEntityInstanceDescriptionResult result, EntityInstanceDescription entityInstanceDescription) {
        result.setEntityInstanceDescription(entityInstanceControl.getEntityInstanceDescriptionTransfer(getUserVisit(),
                entityInstanceDescription));
    }

    @Override
    public void doLock(EntityInstanceDescriptionEdit edit, EntityInstanceDescription entityInstanceDescription) {
        edit.setDescription(entityInstanceDescription.getDescription());
    }

    @Override
    public void doUpdate(EntityInstanceDescription entityInstanceDescription) {
        var entityInstanceDescriptionValue = entityInstanceDescription.getEntityInstanceDescriptionValue();

        entityInstanceDescriptionValue.setDescription(edit.getDescription());

        entityInstanceLogic.updateEntityInstanceDescriptionFromValue(entityInstanceDescriptionValue, getPartyPK());
    }
}
