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

import com.echothree.control.user.party.common.form.GetPartyApplicationEditorUsesForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationEditorLogic;
import com.echothree.model.control.core.server.logic.ApplicationEditorUseLogic;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyApplicationEditorUseControl;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.PartyLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.model.data.core.server.entity.ApplicationEditorUse;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUse;
import com.echothree.model.data.party.server.factory.PartyApplicationEditorUseFactory;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BasePaginatedMultipleEntitiesCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetPartyApplicationEditorUsesCommand
        extends BasePaginatedMultipleEntitiesCommand<PartyApplicationEditorUse, GetPartyApplicationEditorUsesForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationEditorUse.name(), SecurityRoles.List.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationEditorUseName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EditorName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    PartyApplicationEditorUseControl partyApplicationEditorUseControl;

    @Inject
    PartyControl partyControl;

    @Inject
    PartyLogic partyLogic;

    @Inject
    ApplicationControl applicationControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    ApplicationEditorUseLogic applicationEditorUseLogic;

    @Inject
    ApplicationEditorLogic applicationEditorLogic;

    @Inject
    EditorLogic editorLogic;


    /** Creates a new instance of GetPartyApplicationEditorUsesCommand */
    public GetPartyApplicationEditorUsesCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }
    
    private Party party;
    private ApplicationEditorUse applicationEditorUse;
    private ApplicationEditor applicationEditor;

    @Override
    protected void handleForm() {
        var partyName = form.getPartyName();
        var applicationName = form.getApplicationName();
        var applicationEditorUseName = form.getApplicationEditorUseName();
        var editorName = form.getEditorName();

        if(applicationName == null && applicationEditorUseName == null && editorName == null) {
            party = partyName == null ? getParty() : partyLogic.getPartyByName(this, partyName);

            if(party == null && !hasExecutionErrors()) {
                addExecutionError(ExecutionErrors.InvalidParameterCount.name());
            }
        } else if(partyName == null && applicationName != null && (applicationEditorUseName != null) != (editorName != null)) {
            var application = applicationLogic.getApplicationByName(this, applicationName);

            if(!hasExecutionErrors()) {
                if(applicationEditorUseName != null) {
                    applicationEditorUse = applicationEditorUseLogic.getApplicationEditorUseByName(this, application, applicationEditorUseName);
                } else {
                    var editor = editorLogic.getEditorByName(this, editorName);

                    if(!hasExecutionErrors()) {
                        applicationEditor = applicationEditorLogic.getApplicationEditor(this, application, editor);
                    }
                }
            }
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            if(party != null) {
                totalEntities = partyApplicationEditorUseControl.countPartyApplicationEditorUsesByParty(party);
            } else if(applicationEditorUse != null) {
                totalEntities = partyApplicationEditorUseControl.countPartyApplicationEditorUsesByApplicationEditorUse(applicationEditorUse);
            } else {
                totalEntities = partyApplicationEditorUseControl.countPartyApplicationEditorUsesByApplicationEditor(applicationEditor);
            }
        }

        return totalEntities;
    }

    @Override
    protected Collection<PartyApplicationEditorUse> getEntities() {
        Collection<PartyApplicationEditorUse> entities = null;

        if(!hasExecutionErrors()) {
            if(party != null) {
                entities = partyApplicationEditorUseControl.getPartyApplicationEditorUsesByParty(party);
            } else if(applicationEditorUse != null) {
                entities = partyApplicationEditorUseControl.getPartyApplicationEditorUsesByApplicationEditorUse(applicationEditorUse);
            } else {
                entities = partyApplicationEditorUseControl.getPartyApplicationEditorUsesByApplicationEditor(applicationEditor);
            }
        }

        return entities;
    }

    @Override
    protected BaseResult getResult(Collection<PartyApplicationEditorUse> entities) {
        var result = PartyResultFactory.getGetPartyApplicationEditorUsesResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(party != null) {
                result.setParty(partyControl.getPartyTransfer(userVisit, party));
            } else if(applicationEditorUse != null) {
                result.setApplicationEditorUse(applicationControl.getApplicationEditorUseTransfer(userVisit, applicationEditorUse));
            } else {
                result.setApplicationEditor(applicationControl.getApplicationEditorTransfer(userVisit, applicationEditor));
            }

            if(session.hasLimit(PartyApplicationEditorUseFactory.class)) {
                result.setPartyApplicationEditorUseCount(getTotalEntities());
            }

            result.setPartyApplicationEditorUses(partyApplicationEditorUseControl.getPartyApplicationEditorUseTransfers(new ArrayList<>(entities), userVisit));
        }

        return result;
    }

}
