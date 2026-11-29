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

import com.echothree.control.user.party.common.form.GetPartyEntityTypeForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyEntityTypeControl;
import com.echothree.model.control.party.server.logic.PartyEntityTypeLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.party.server.entity.PartyEntityType;
import com.echothree.model.data.user.common.pk.UserVisitPK;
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
public class GetPartyEntityTypeCommand
        extends BaseSingleEntityCommand<PartyEntityType, GetPartyEntityTypeForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyEntityType.name(), SecurityRoles.Review.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null)
        );
    }

    @Inject
    PartyEntityTypeControl partyEntityTypeControl;

    @Inject
    PartyEntityTypeLogic partyEntityTypeLogic;

    /** Creates a new instance of GetPartyEntityTypeCommand */
    public GetPartyEntityTypeCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    @Override
    protected PartyEntityType getEntity() {
        return form.getPartyName() == null
                ? partyEntityTypeLogic.getOrCreateDefaultPartyEntityType(this, getParty(), form.getComponentVendorName(),
                        form.getEntityTypeName(), getPartyPK())
                : lookupPartyEntityType();
    }

    @Override
    public PartyEntityType getEntityForGraphQl(UserVisitPK userVisitPK, GetPartyEntityTypeForm form) {
        return canQueryByGraphQl(userVisitPK, form) ? lookupPartyEntityType() : null;
    }

    private PartyEntityType lookupPartyEntityType() {
        var partyName = form.getPartyName();

        return partyEntityTypeLogic.getPartyEntityTypeByName(this, partyName == null ? getParty() : null,
                partyName, form.getComponentVendorName(), form.getEntityTypeName(), EntityPermission.READ_ONLY);
    }

    @Override
    protected BaseResult getResult(PartyEntityType partyEntityType) {
        var result = PartyResultFactory.getGetPartyEntityTypeResult();

        if(partyEntityType != null) {
            result.setPartyEntityType(partyEntityTypeControl.getPartyEntityTypeTransfer(getUserVisit(), partyEntityType));
        }

        return result;
    }
    
}
