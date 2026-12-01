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

import com.echothree.control.user.party.common.form.CreatePartyApplicationEditorUseForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.core.server.logic.ApplicationEditorLogic;
import com.echothree.model.control.core.server.logic.ApplicationEditorUseLogic;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyApplicationEditorUseControl;
import com.echothree.model.control.party.server.logic.PartyLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUse;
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
public class CreatePartyApplicationEditorUseCommand
        extends BaseSimpleCommand<CreatePartyApplicationEditorUseForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationEditorUse.name(), SecurityRoles.Create.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationEditorUseName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EditorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("PreferredHeight", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("PreferredWidth", FieldType.UNSIGNED_INTEGER, false, null, null)
        );
    }

    @Inject
    PartyApplicationEditorUseControl partyApplicationEditorUseControl;

    @Inject
    ApplicationEditorLogic applicationEditorLogic;

    @Inject
    ApplicationEditorUseLogic applicationEditorUseLogic;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    EditorLogic editorLogic;

    @Inject
    PartyLogic partyLogic;

    
    /** Creates a new instance of CreatePartyApplicationEditorUseCommand */
    public CreatePartyApplicationEditorUseCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }
    
    @Override
    protected BaseResult execute() {
        var result = PartyResultFactory.getCreatePartyApplicationEditorUseResult();
        PartyApplicationEditorUse partyApplicationEditorUse = null;
        var partyName = form.getPartyName();
        var party = partyLogic.getPartyByName(this, partyName);
        
        if(!hasExecutionErrors()) {
            var applicationName = form.getApplicationName();
            var application = applicationLogic.getApplicationByName(this, applicationName);
            
            if(!hasExecutionErrors()) {
                var applicationEditorUseName = form.getApplicationEditorUseName();
                var applicationEditorUse = applicationEditorUseLogic.getApplicationEditorUseByName(this, application, applicationEditorUseName);
                
                if(!hasExecutionErrors()) {
                    partyApplicationEditorUse = partyApplicationEditorUseControl.getPartyApplicationEditorUse(party, applicationEditorUse);
                    
                    if(partyApplicationEditorUse == null) {
                        var editorName = form.getEditorName();
                        var editor = editorName == null ? null : editorLogic.getEditorByName(this, editorName);
                        
                        if(!hasExecutionErrors()) {
                            var applicationEditor = editor == null ? null : applicationEditorLogic.getApplicationEditor(this, application, editor);
                            
                            if(!hasExecutionErrors()) {
                                var strPreferredHeight = form.getPreferredHeight();
                                var preferredHeight = strPreferredHeight == null ? null : Integer.valueOf(strPreferredHeight);
                                var strPreferredWidth = form.getPreferredWidth();
                                var preferredWidth = strPreferredWidth == null ? null : Integer.valueOf(strPreferredWidth);

                                partyApplicationEditorUse = partyApplicationEditorUseControl.createPartyApplicationEditorUse(party, applicationEditorUse, applicationEditor, preferredHeight, preferredWidth,
                                        getPartyPK());
                            }
                        }
                    } else {
                        addExecutionError(ExecutionErrors.DuplicatePartyApplicationEditorUse.name(), partyName, applicationName, applicationEditorUseName);
                    }
                }
            }
        }
        
        if(partyApplicationEditorUse != null) {
            result.setEntityRef(partyApplicationEditorUse.getPrimaryKey().getEntityRef());
            result.setPartyName(partyApplicationEditorUse.getLastDetail().getParty().getLastDetail().getPartyName());
            result.setApplicationName(partyApplicationEditorUse.getLastDetail().getApplicationEditorUse().getLastDetail().getApplication().getLastDetail().getApplicationName());
            result.setApplicationEditorUseName(partyApplicationEditorUse.getLastDetail().getApplicationEditorUse().getLastDetail().getApplicationEditorUseName());
        }

        return result;
    }
    
}
