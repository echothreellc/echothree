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

import com.echothree.control.user.core.common.form.GetEditorDescriptionForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.EditorControl;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EditorDescription;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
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
public class GetEditorDescriptionCommand
        extends BaseSingleEntityCommand<EditorDescription, GetEditorDescriptionForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Editor.name(), SecurityRoles.Description.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EditorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    EditorControl editorControl;

    @Inject
    EditorLogic editorLogic;

    @Inject
    LanguageLogic languageLogic;
    
    /** Creates a new instance of GetEditorDescriptionCommand */
    public GetEditorDescriptionCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }
    
    @Override
    protected EditorDescription getEntity() {
        var editorName = form.getEditorName();
        var languageIsoName = form.getLanguageIsoName();
        var editor = editorLogic.getEditorByName(this, editorName);
        var language = languageLogic.getLanguageByName(this, languageIsoName);
        EditorDescription editorDescription = null;

        if(!hasExecutionErrors()) {
            editorDescription = editorControl.getEditorDescription(editor, language);

            if(editorDescription == null) {
                addExecutionError(ExecutionErrors.UnknownEditorDescription.name(), editorName, languageIsoName);
            }
        }

        return editorDescription;
    }

    @Override
    protected BaseResult getResult(EditorDescription editorDescription) {
        var result = CoreResultFactory.getGetEditorDescriptionResult();

        if(editorDescription != null) {
            result.setEditorDescription(editorControl.getEditorDescriptionTransfer(getUserVisit(), editorDescription));
        }

        return result;
    }
    
}
