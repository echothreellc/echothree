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

import com.echothree.control.user.party.common.form.CreatePartyEntityTypeForm;
import com.echothree.model.control.party.server.control.PartyEntityTypeControl;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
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
public class CreatePartyEntityTypeCommand
        extends BaseSimpleCommand<CreatePartyEntityTypeForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyEntityType.name(), SecurityRoles.Create.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("ConfirmDelete", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("ConfirmRemove", FieldType.BOOLEAN, true, null, null)
        );
    }

    @Inject
    PartyControl partyControl;

    @Inject
    PartyEntityTypeControl partyEntityTypeControl;

    
    /** Creates a new instance of CreatePartyEntityTypeCommand */
    public CreatePartyEntityTypeCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }
    
    @Override
    protected BaseResult execute() {
        var partyName = form.getPartyName();
        var party = partyControl.getPartyByName(partyName);

        if(party != null) {
            var partyType = party.getLastDetail().getPartyType();

            if(partyType.getAllowUserLogins()) {
                var componentVendorName = form.getComponentVendorName();
                var componentVendor = componentControl.getComponentVendorByName(componentVendorName);

                if(componentVendor != null) {
                    var entityTypeName = form.getEntityTypeName();
                    var entityType = entityTypeControl.getEntityTypeByName(componentVendor, entityTypeName);

                    if(entityType != null) {
                        var partyEntityType = partyEntityTypeControl.getPartyEntityType(party, entityType);

                        if(partyEntityType == null) {
                            var confirmDelete = Boolean.valueOf(form.getConfirmDelete());
                            var confirmRemove = Boolean.valueOf(form.getConfirmRemove());

                            partyEntityTypeControl.createPartyEntityType(party, entityType, confirmDelete, confirmRemove, getPartyPK());
                        } else {
                            addExecutionError(ExecutionErrors.DuplicatePartyEntityType.name());
                        }
                    } else {
                        addExecutionError(ExecutionErrors.UnknownEntityTypeName.name(), componentVendorName, entityTypeName);
                    }
                } else {
                    addExecutionError(ExecutionErrors.UnknownComponentVendorName.name(), componentVendorName);
                }
            } else {
                addExecutionError(ExecutionErrors.InvalidPartyType.name(), partyType.getPartyTypeName());
            }
        } else {
            addExecutionError(ExecutionErrors.UnknownPartyName.name(), partyName);
        }

        return null;
    }
    
}
