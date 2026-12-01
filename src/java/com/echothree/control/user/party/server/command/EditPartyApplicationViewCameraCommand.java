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

package com.echothree.control.user.party.server.command;

import com.echothree.control.user.party.common.edit.PartyEditFactory;
import com.echothree.control.user.party.common.edit.PartyApplicationViewCameraEdit;
import com.echothree.control.user.party.common.result.EditPartyApplicationViewCameraResult;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.control.user.party.common.spec.PartyApplicationViewCameraSpec;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.logic.PartyApplicationViewCameraLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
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
public class EditPartyApplicationViewCameraCommand
        extends BaseEditCommand<PartyApplicationViewCameraSpec, PartyApplicationViewCameraEdit, EditPartyApplicationViewCameraResult,
                PartyApplicationViewCamera, Party> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationViewCamera.name(), SecurityRoles.Edit.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ContextEntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("ContextUuid", FieldType.UUID, false, null, null)
        );

        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("TargetX", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("TargetY", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("TargetZ", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("Yaw", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("Pitch", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("Zoom", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("PanX", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("PanY", FieldType.SIGNED_LONG, true, null, null)
        );
    }

    @Inject
    PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    PartyApplicationViewCameraLogic partyApplicationViewCameraLogic;

    public EditPartyApplicationViewCameraCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditPartyApplicationViewCameraResult getResult() {
        return PartyResultFactory.getEditPartyApplicationViewCameraResult();
    }

    @Override
    public PartyApplicationViewCameraEdit getEdit() {
        return PartyEditFactory.getPartyApplicationViewCameraEdit();
    }

    @Override
    public PartyApplicationViewCamera getEntity(final EditPartyApplicationViewCameraResult result) {
        var partyName = spec.getPartyName();

        return partyApplicationViewCameraLogic.getPartyApplicationViewCamera(this, partyName == null ? getParty() : null,
                spec, editModeToEntityPermission(editMode), true);
    }

    @Override
    public Party getLockEntity(final PartyApplicationViewCamera partyApplicationViewCamera) {
        return partyApplicationViewCamera.getParty();
    }

    @Override
    public void fillInResult(final EditPartyApplicationViewCameraResult result, final PartyApplicationViewCamera partyApplicationViewCamera) {
        result.setPartyApplicationViewCamera(partyApplicationViewCameraControl.getPartyApplicationViewCameraTransfer(
                getUserVisit(), partyApplicationViewCamera));
    }

    @Override
    public void doLock(final PartyApplicationViewCameraEdit edit, final PartyApplicationViewCamera partyApplicationViewCamera) {
        edit.setTargetX(partyApplicationViewCamera.getTargetX().toString());
        edit.setTargetY(partyApplicationViewCamera.getTargetY().toString());
        edit.setTargetZ(partyApplicationViewCamera.getTargetZ().toString());
        edit.setYaw(partyApplicationViewCamera.getYaw().toString());
        edit.setPitch(partyApplicationViewCamera.getPitch().toString());
        edit.setZoom(partyApplicationViewCamera.getZoom().toString());
        edit.setPanX(partyApplicationViewCamera.getPanX().toString());
        edit.setPanY(partyApplicationViewCamera.getPanY().toString());
    }

    @Override
    public void canUpdate(final PartyApplicationViewCamera partyApplicationViewCamera) {
        partyApplicationViewCameraLogic.checkZoom(this, Long.parseLong(edit.getZoom()));
    }

    @Override
    public void doUpdate(final PartyApplicationViewCamera partyApplicationViewCamera) {
        var partyApplicationViewCameraValue = partyApplicationViewCameraControl.getPartyApplicationViewCameraValue(partyApplicationViewCamera);

        partyApplicationViewCameraValue.setTargetX(Long.parseLong(edit.getTargetX()));
        partyApplicationViewCameraValue.setTargetY(Long.parseLong(edit.getTargetY()));
        partyApplicationViewCameraValue.setTargetZ(Long.parseLong(edit.getTargetZ()));
        partyApplicationViewCameraValue.setYaw(Long.parseLong(edit.getYaw()));
        partyApplicationViewCameraValue.setPitch(Long.parseLong(edit.getPitch()));
        partyApplicationViewCameraValue.setZoom(Long.parseLong(edit.getZoom()));
        partyApplicationViewCameraValue.setPanX(Long.parseLong(edit.getPanX()));
        partyApplicationViewCameraValue.setPanY(Long.parseLong(edit.getPanY()));

        partyApplicationViewCameraControl.updatePartyApplicationViewCameraFromValue(partyApplicationViewCameraValue, getPartyPK());
    }

}
