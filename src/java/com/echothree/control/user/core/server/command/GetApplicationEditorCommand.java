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

package com.echothree.control.user.core.server.command;

import com.echothree.control.user.core.common.form.GetApplicationEditorForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationEditorLogic;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseSingleEntityCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetApplicationEditorCommand
        extends BaseSingleEntityCommand<ApplicationEditor, GetApplicationEditorForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ApplicationEditor.name(), SecurityRoles.Review.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EditorName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    protected ApplicationControl applicationControl;

    @Inject
    protected ApplicationEditorLogic applicationEditorLogic;

    @Inject
    protected ApplicationLogic applicationLogic;

    @Inject
    protected EditorLogic editorLogic;

    /** Creates a new instance of GetApplicationEditorCommand */
    public GetApplicationEditorCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }
    
    @Override
    protected ApplicationEditor getEntity() {
        ApplicationEditor applicationEditor = null;
        var applicationName = form.getApplicationName();
        var application = applicationLogic.getApplicationByName(this, applicationName);
        
        if(!hasExecutionErrors()) {
            var editorName = form.getEditorName();
            var editor = editorLogic.getEditorByName(this, editorName);
            
            if(!hasExecutionErrors()) {
                applicationEditor = applicationEditorLogic.getApplicationEditor(this, application, editor);
                
                if(!hasExecutionErrors()) {
                    sendEvent(applicationEditor.getPrimaryKey(), EventTypes.READ, null, null, getPartyPK());
                }
            }
        }
        
        return applicationEditor;
    }

    @Override
    protected BaseResult getResult(ApplicationEditor applicationEditor) {
        var result = CoreResultFactory.getGetApplicationEditorResult();

        if(applicationEditor != null) {
            result.setApplicationEditor(applicationControl.getApplicationEditorTransfer(getUserVisit(), applicationEditor));
        }

        return result;
    }
    
}
