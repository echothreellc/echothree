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

import com.echothree.control.user.party.common.form.CreatePartyApplicationViewCameraForm;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.PartyApplicationViewCameraLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.util.common.command.BaseResult;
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
public class CreatePartyApplicationViewCameraCommand
        extends BaseSimpleCommand<CreatePartyApplicationViewCameraForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationViewCamera.name(), SecurityRoles.Create.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ContextEntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("ContextUuid", FieldType.UUID, false, null, null),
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
    PartyApplicationViewCameraLogic partyApplicationViewCameraLogic;

    public CreatePartyApplicationViewCameraCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }

    @Override
    protected BaseResult execute() {
        var partyName = form.getPartyName();

        partyApplicationViewCameraLogic.createPartyApplicationViewCamera(this, partyName == null ? getParty() : null, form,
                Long.parseLong(form.getTargetX()), Long.parseLong(form.getTargetY()), Long.parseLong(form.getTargetZ()),
                Long.parseLong(form.getYaw()), Long.parseLong(form.getPitch()), Long.parseLong(form.getZoom()),
                Long.parseLong(form.getPanX()), Long.parseLong(form.getPanY()), getPartyPK());

        return null;
    }

}
