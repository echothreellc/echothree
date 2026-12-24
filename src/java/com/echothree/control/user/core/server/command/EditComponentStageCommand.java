// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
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

import com.echothree.control.user.core.common.edit.ComponentStageEdit;
import com.echothree.control.user.core.common.edit.CoreEditFactory;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditComponentStageResult;
import com.echothree.control.user.core.common.spec.ComponentStageUniversalSpec;
import com.echothree.model.control.core.server.logic.ComponentStageLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ComponentStage;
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
public class EditComponentStageCommand
        extends BaseEditCommand<ComponentStageUniversalSpec, ComponentStageEdit, EditComponentStageResult, ComponentStage, ComponentStage> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
            new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
            new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                    new SecurityRoleDefinition(SecurityRoleGroups.ComponentStage.name(), SecurityRoles.Edit.name())
            ))
    ));

    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS = List.of(
            new FieldDefinition("ComponentStageName", FieldType.ENTITY_NAME, false, null, null),
            new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
            new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
    );

    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS = List.of(
            new FieldDefinition("ComponentStageName", FieldType.ENTITY_NAME, true, null, null),
            new FieldDefinition("Description", FieldType.STRING, true, 1L, 132L),
            new FieldDefinition("RelativeAge", FieldType.UNSIGNED_INTEGER, true, null, null)
    );

    @Inject
    ComponentStageLogic componentStageLogic;

    public EditComponentStageCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditComponentStageResult getResult() {
        return CoreResultFactory.getEditComponentStageResult();
    }

    @Override
    public ComponentStageEdit getEdit() {
        return CoreEditFactory.getComponentStageEdit();
    }

    @Override
    public ComponentStage getEntity(EditComponentStageResult result) {
        return componentStageLogic.getComponentStageByUniversalSpec(this, spec, editModeToEntityPermission(editMode));
    }

    @Override
    public ComponentStage getLockEntity(ComponentStage componentStage) {
        return componentStage;
    }

    @Override
    public void fillInResult(EditComponentStageResult result, ComponentStage componentStage) {
        result.setComponentStage(componentControl.getComponentStageTransfer(getUserVisit(), componentStage));
    }

    @Override
    public void doLock(ComponentStageEdit edit, ComponentStage componentStage) {
        var componentStageDetail = componentStage.getLastDetail();

        edit.setComponentStageName(componentStageDetail.getComponentStageName());
        edit.setDescription(componentStageDetail.getDescription());
        edit.setRelativeAge(componentStageDetail.getRelativeAge().toString());
    }

    @Override
    public void canUpdate(ComponentStage componentStage) {
        var componentStageName = edit.getComponentStageName();
        var duplicateComponentStage = componentControl.getComponentStageByName(componentStageName);

        if(duplicateComponentStage != null && !componentStage.equals(duplicateComponentStage)) {
            addExecutionError(ExecutionErrors.DuplicateComponentStageName.name(), componentStageName);
        }
    }

    @Override
    public void doUpdate(ComponentStage componentStage) {
        var componentStageDetailValue = componentStage.getLastDetailForUpdate().getComponentStageDetailValue().clone();

        componentStageDetailValue.setComponentStageName(edit.getComponentStageName());
        componentStageDetailValue.setDescription(edit.getDescription());
        componentStageDetailValue.setRelativeAge(Integer.valueOf(edit.getRelativeAge()));

        componentControl.updateComponentStageFromValue(componentStageDetailValue, getPartyPK());
    }

}
