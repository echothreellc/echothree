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

import com.echothree.control.user.party.common.form.GetPartyApplicationViewCameraPreferenceForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraPreferenceControl;
import com.echothree.model.control.party.server.logic.PartyApplicationViewCameraPreferenceLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseSingleEntityCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import com.echothree.util.server.persistence.EntityPermission;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetPartyApplicationViewCameraPreferenceCommand
        extends BaseSingleEntityCommand<PartyApplicationViewCameraPreference, GetPartyApplicationViewCameraPreferenceForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationViewCameraPreference.name(), SecurityRoles.Review.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
        );
    }

    @Inject
    PartyApplicationViewCameraPreferenceControl partyApplicationViewCameraPreferenceControl;

    @Inject
    PartyApplicationViewCameraPreferenceLogic partyApplicationViewCameraPreferenceLogic;

    public GetPartyApplicationViewCameraPreferenceCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }

    @Override
    protected PartyApplicationViewCameraPreference getEntity() {
        var partyName = form.getPartyName();

        return partyApplicationViewCameraPreferenceLogic.getPartyApplicationViewCameraPreference(this, partyName == null ? getParty() : null,
                form, EntityPermission.READ_ONLY, false);
    }

    @Override
    protected BaseResult getResult(final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference) {
        var result = PartyResultFactory.getGetPartyApplicationViewCameraPreferenceResult();

        if(partyApplicationViewCameraPreference != null) {
            result.setPartyApplicationViewCameraPreference(partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreferenceTransfer(
                    getUserVisit(), partyApplicationViewCameraPreference));
        }

        return result;
    }

}
