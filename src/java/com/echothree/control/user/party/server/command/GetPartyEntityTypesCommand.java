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

import com.echothree.control.user.party.common.form.GetPartyEntityTypesForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.control.PartyEntityTypeControl;
import com.echothree.model.control.party.server.logic.PartyLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyEntityType;
import com.echothree.model.data.party.server.factory.PartyEntityTypeFactory;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BasePaginatedMultipleEntitiesCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.Collection;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetPartyEntityTypesCommand
        extends BasePaginatedMultipleEntitiesCommand<PartyEntityType, GetPartyEntityTypesForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyEntityType.name(), SecurityRoles.List.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, false, null, null)
        );
    }

    @Inject
    PartyControl partyControl;

    @Inject
    PartyEntityTypeControl partyEntityTypeControl;

    @Inject
    EntityTypeLogic entityTypeLogic;

    @Inject
    PartyLogic partyLogic;

    /** Creates a new instance of GetPartyEntityTypesCommand */
    public GetPartyEntityTypesCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Party selectedParty;
    private EntityType entityType;

    @Override
    protected void handleForm() {
        var partyName = form.getPartyName();
        var componentVendorName = form.getComponentVendorName();
        var entityTypeName = form.getEntityTypeName();

        if((componentVendorName == null) != (entityTypeName == null) || (partyName != null && entityTypeName != null)) {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        } else if(entityTypeName != null) {
            entityType = entityTypeLogic.getEntityTypeByName(this, componentVendorName, entityTypeName);
        } else {
            selectedParty = partyName == null ? getParty() : partyLogic.getPartyByName(this, partyName);
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = selectedParty != null ? partyEntityTypeControl.countPartyEntityTypesByParty(selectedParty)
                    : partyEntityTypeControl.countPartyEntityTypesByEntityType(entityType);
        }

        return totalEntities;
    }

    @Override
    protected Collection<PartyEntityType> getEntities() {
        Collection<PartyEntityType> partyEntityTypes = null;

        if(!hasExecutionErrors()) {
            partyEntityTypes = selectedParty != null ? partyEntityTypeControl.getPartyEntityTypesByParty(selectedParty)
                    : partyEntityTypeControl.getPartyEntityTypesByEntityType(entityType);
        }

        return partyEntityTypes;
    }

    @Override
    protected BaseResult getResult(Collection<PartyEntityType> entities) {
        var result = PartyResultFactory.getGetPartyEntityTypesResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(selectedParty != null) {
                result.setParty(partyControl.getPartyTransfer(userVisit, selectedParty));
            } else {
                result.setEntityType(entityTypeControl.getEntityTypeTransfer(userVisit, entityType));
            }

            if(session.hasLimit(PartyEntityTypeFactory.class)) {
                result.setPartyEntityTypeCount(getTotalEntities());
            }

            result.setPartyEntityTypes(partyEntityTypeControl.getPartyEntityTypeTransfers(userVisit, entities));
        }

        return result;
    }
    
}
