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

import com.echothree.control.user.core.common.edit.ComponentVersionEdit;
import com.echothree.control.user.core.common.edit.CoreEditFactory;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditComponentVersionResult;
import com.echothree.control.user.core.common.spec.ComponentSpec;
import com.echothree.model.control.core.server.logic.ComponentLogic;
import com.echothree.model.control.core.server.logic.ComponentStageLogic;
import com.echothree.model.control.core.server.logic.ComponentVersionLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.util.common.command.EditMode;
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
public class EditComponentVersionCommand
        extends BaseEditCommand<ComponentSpec, ComponentVersionEdit, EditComponentVersionResult, Component, Component> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ComponentVersion.name(), SecurityRoles.Edit.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ComponentName", FieldType.ENTITY_NAME, true, null, null)
        );

        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("MajorRevision", FieldType.UNSIGNED_INTEGER, true, null, null),
                new FieldDefinition("MinorRevision", FieldType.UNSIGNED_INTEGER, true, null, null),
                new FieldDefinition("ComponentStageName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("BuildNumber", FieldType.SIGNED_INTEGER, true, null, null)
        );
    }

    @Inject
    ComponentLogic componentLogic;

    @Inject
    ComponentStageLogic componentStageLogic;

    @Inject
    ComponentVersionLogic componentVersionLogic;

    private ComponentVersion componentVersion;
    private ComponentStage componentStage;

    public EditComponentVersionCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditComponentVersionResult getResult() {
        return CoreResultFactory.getEditComponentVersionResult();
    }

    @Override
    public ComponentVersionEdit getEdit() {
        return CoreEditFactory.getComponentVersionEdit();
    }

    @Override
    public Component getEntity(EditComponentVersionResult result) {
        var component = componentLogic.getComponentBySpec(this, spec, editModeToEntityPermission(editMode));

        if(component != null && !EditMode.ABANDON.equals(editMode)) {
            componentVersion = componentVersionLogic.getComponentVersion(this, component);
        }

        return component;
    }

    @Override
    public Component getLockEntity(Component component) {
        return component;
    }

    @Override
    public void fillInResult(EditComponentVersionResult result, Component component) {
        if(componentVersion != null) {
            result.setComponentVersion(componentControl.getComponentVersionTransfer(getUserVisit(), componentVersion));
        }
    }

    @Override
    public void doLock(ComponentVersionEdit edit, Component component) {
        edit.setMajorRevision(componentVersion.getMajorRevision().toString());
        edit.setMinorRevision(componentVersion.getMinorRevision().toString());
        edit.setComponentStageName(componentVersion.getComponentStage().getLastDetail().getComponentStageName());
        edit.setBuildNumber(componentVersion.getBuildNumber().toString());
    }

    @Override
    public void canUpdate(Component component) {
        // A stage delete locks the stage before its versions. Acquire locks in the same order here.
        componentStage = componentStageLogic.getComponentStageByNameForUpdate(this, edit.getComponentStageName());

        if(componentStage != null) {
            componentVersion = componentVersionLogic.getComponentVersionForUpdate(this, component);
        }
    }

    @Override
    public void doUpdate(Component component) {
        var componentVersionValue = componentVersion.getComponentVersionValue().clone();

        componentVersionValue.setMajorRevision(Integer.valueOf(edit.getMajorRevision()));
        componentVersionValue.setMinorRevision(Integer.valueOf(edit.getMinorRevision()));
        componentVersionValue.setComponentStagePK(componentStage.getPrimaryKey());
        componentVersionValue.setBuildNumber(Integer.valueOf(edit.getBuildNumber()));

        componentControl.updateComponentVersionFromValue(componentVersionValue, getPartyPK());
    }

}
