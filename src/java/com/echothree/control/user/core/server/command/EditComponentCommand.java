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

import com.echothree.control.user.core.common.edit.ComponentEdit;
import com.echothree.control.user.core.common.edit.CoreEditFactory;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditComponentResult;
import com.echothree.control.user.core.common.spec.ComponentUniversalSpec;
import com.echothree.model.control.core.server.logic.ComponentLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Component;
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
public class EditComponentCommand
        extends BaseEditCommand<ComponentUniversalSpec, ComponentEdit, EditComponentResult, Component, Component> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
            new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
            new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                    new SecurityRoleDefinition(SecurityRoleGroups.Component.name(), SecurityRoles.Edit.name())
            ))
    ));

    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS = List.of(
            new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
            new FieldDefinition("ComponentName", FieldType.ENTITY_NAME, false, null, null),
            new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
            new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
    );

    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS = List.of(
            new FieldDefinition("ComponentName", FieldType.ENTITY_NAME, true, null, null),
            new FieldDefinition("Description", FieldType.STRING, true, 1L, 132L)
    );

    @Inject
    ComponentLogic componentLogic;

    public EditComponentCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditComponentResult getResult() {
        return CoreResultFactory.getEditComponentResult();
    }

    @Override
    public ComponentEdit getEdit() {
        return CoreEditFactory.getComponentEdit();
    }

    @Override
    public Component getEntity(EditComponentResult result) {
        return componentLogic.getComponentByUniversalSpec(this, spec, editModeToEntityPermission(editMode));
    }

    @Override
    public Component getLockEntity(Component component) {
        return component;
    }

    @Override
    public void fillInResult(EditComponentResult result, Component component) {
        result.setComponent(componentControl.getComponentTransfer(getUserVisit(), component));
    }

    @Override
    public void doLock(ComponentEdit edit, Component component) {
        var componentDetail = component.getLastDetail();

        edit.setComponentName(componentDetail.getComponentName());
        edit.setDescription(componentDetail.getDescription());
    }

    @Override
    public void canUpdate(Component component) {
        var componentVendor = component.getLastDetail().getComponentVendor();
        var componentName = edit.getComponentName();
        var duplicateComponent = componentControl.getComponentByName(componentVendor, componentName);

        if(duplicateComponent != null && !component.equals(duplicateComponent)) {
            addExecutionError(ExecutionErrors.DuplicateComponentName.name(),
                    componentVendor.getLastDetail().getComponentVendorName(), componentName);
        }
    }

    @Override
    public void doUpdate(Component component) {
        var componentDetailValue = component.getLastDetailForUpdate().getComponentDetailValue().clone();

        componentDetailValue.setComponentName(edit.getComponentName());
        componentDetailValue.setDescription(edit.getDescription());
        componentControl.updateComponentFromValue(componentDetailValue, getPartyPK());
    }

}
