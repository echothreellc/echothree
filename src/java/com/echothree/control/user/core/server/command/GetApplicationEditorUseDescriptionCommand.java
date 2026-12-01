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

import com.echothree.control.user.core.common.form.GetApplicationEditorUseDescriptionForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationEditorUseLogic;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationEditorUseDescription;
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
public class GetApplicationEditorUseDescriptionCommand
        extends BaseSingleEntityCommand<ApplicationEditorUseDescription, GetApplicationEditorUseDescriptionForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ApplicationEditorUse.name(), SecurityRoles.Description.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationEditorUseName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    ApplicationEditorUseLogic applicationEditorUseLogic;

    @Inject
    LanguageLogic languageLogic;
    
    /** Creates a new instance of GetApplicationEditorUseDescriptionCommand */
    public GetApplicationEditorUseDescriptionCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }
    
    @Override
    protected ApplicationEditorUseDescription getEntity() {
        var applicationName = form.getApplicationName();
        var applicationEditorUseName = form.getApplicationEditorUseName();
        var languageIsoName = form.getLanguageIsoName();
        var application = applicationLogic.getApplicationByName(this, applicationName);
        var language = languageLogic.getLanguageByName(this, languageIsoName);
        ApplicationEditorUseDescription applicationEditorUseDescription = null;

        if(!hasExecutionErrors()) {
            var applicationEditorUse = applicationEditorUseLogic.getApplicationEditorUseByName(this, application, applicationEditorUseName);

            if(!hasExecutionErrors()) {
                applicationEditorUseDescription = applicationControl.getApplicationEditorUseDescription(applicationEditorUse, language);

                if(applicationEditorUseDescription == null) {
                    addExecutionError(ExecutionErrors.UnknownApplicationEditorUseDescription.name(), applicationName, applicationEditorUseName, languageIsoName);
                }
            }
        }

        return applicationEditorUseDescription;
    }

    @Override
    protected BaseResult getResult(ApplicationEditorUseDescription applicationEditorUseDescription) {
        var result = CoreResultFactory.getGetApplicationEditorUseDescriptionResult();

        if(applicationEditorUseDescription != null) {
            result.setApplicationEditorUseDescription(applicationControl.getApplicationEditorUseDescriptionTransfer(getUserVisit(), applicationEditorUseDescription));
        }

        return result;
    }
    
}
