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
import com.echothree.control.user.party.common.edit.PartyEntityInstancePositionEdit;
import com.echothree.control.user.party.common.result.EditPartyEntityInstancePositionResult;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.control.user.party.common.spec.PartyEntityInstancePositionSpec;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyEntityInstancePositionControl;
import com.echothree.model.control.party.server.logic.PartyEntityInstancePositionLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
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
public class EditPartyEntityInstancePositionCommand
        extends BaseEditCommand<PartyEntityInstancePositionSpec, PartyEntityInstancePositionEdit, EditPartyEntityInstancePositionResult,
                PartyEntityInstancePosition, Party> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyEntityInstancePosition.name(), SecurityRoles.Edit.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
        );

        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("X", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("Y", FieldType.SIGNED_LONG, true, null, null),
                new FieldDefinition("Z", FieldType.SIGNED_LONG, true, null, null)
        );
    }

    @Inject
    PartyEntityInstancePositionControl partyEntityInstancePositionControl;

    @Inject
    PartyEntityInstancePositionLogic partyEntityInstancePositionLogic;

    public EditPartyEntityInstancePositionCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditPartyEntityInstancePositionResult getResult() {
        return PartyResultFactory.getEditPartyEntityInstancePositionResult();
    }

    @Override
    public PartyEntityInstancePositionEdit getEdit() {
        return PartyEditFactory.getPartyEntityInstancePositionEdit();
    }

    @Override
    public PartyEntityInstancePosition getEntity(final EditPartyEntityInstancePositionResult result) {
        var partyName = spec.getPartyName();

        return partyEntityInstancePositionLogic.getPartyEntityInstancePosition(this, partyName == null ? getParty() : null,
                spec, editModeToEntityPermission(editMode));
    }

    @Override
    public Party getLockEntity(final PartyEntityInstancePosition partyEntityInstancePosition) {
        return partyEntityInstancePosition.getParty();
    }

    @Override
    public void fillInResult(final EditPartyEntityInstancePositionResult result, final PartyEntityInstancePosition partyEntityInstancePosition) {
        result.setPartyEntityInstancePosition(partyEntityInstancePositionControl.getPartyEntityInstancePositionTransfer(
                getUserVisit(), partyEntityInstancePosition));
    }

    @Override
    public void doLock(final PartyEntityInstancePositionEdit edit, final PartyEntityInstancePosition partyEntityInstancePosition) {
        edit.setX(partyEntityInstancePosition.getX().toString());
        edit.setY(partyEntityInstancePosition.getY().toString());
        edit.setZ(partyEntityInstancePosition.getZ().toString());
    }

    @Override
    public void doUpdate(final PartyEntityInstancePosition partyEntityInstancePosition) {
        var partyEntityInstancePositionValue = partyEntityInstancePositionControl.getPartyEntityInstancePositionValue(partyEntityInstancePosition);

        partyEntityInstancePositionValue.setX(Long.parseLong(edit.getX()));
        partyEntityInstancePositionValue.setY(Long.parseLong(edit.getY()));
        partyEntityInstancePositionValue.setZ(Long.parseLong(edit.getZ()));

        partyEntityInstancePositionControl.updatePartyEntityInstancePositionFromValue(partyEntityInstancePositionValue, getPartyPK());
    }

}
