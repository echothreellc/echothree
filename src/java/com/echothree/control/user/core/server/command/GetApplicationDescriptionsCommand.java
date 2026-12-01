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

import com.echothree.control.user.core.common.form.GetApplicationDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationDescription;
import com.echothree.model.data.core.server.factory.ApplicationDescriptionFactory;
import com.echothree.model.data.party.server.entity.Language;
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
public class GetApplicationDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<ApplicationDescription, GetApplicationDescriptionsForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Application.name(), SecurityRoles.Description.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    PartyControl partyControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetApplicationDescriptionsCommand */
    public GetApplicationDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Application application;
    private Language language;

    @Override
    protected void handleForm() {
        var applicationName = form.getApplicationName();
        var languageIsoName = form.getLanguageIsoName();

        if(applicationName != null && languageIsoName == null) {
            application = applicationLogic.getApplicationByName(this, applicationName);
        } else if(applicationName == null && languageIsoName != null) {
            language = languageLogic.getLanguageByName(this, languageIsoName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = application == null ? applicationControl.countApplicationDescriptionsByLanguage(language)
                    : applicationControl.countApplicationDescriptionsByApplication(application);
        }

        return totalEntities;
    }

    @Override
    protected Collection<ApplicationDescription> getEntities() {
        Collection<ApplicationDescription> applicationDescriptions = null;

        if(!hasExecutionErrors()) {
            applicationDescriptions = application == null ? applicationControl.getApplicationDescriptionsByLanguage(language)
                    : applicationControl.getApplicationDescriptionsByApplication(application);
        }

        return applicationDescriptions;
    }

    @Override
    protected BaseResult getResult(Collection<ApplicationDescription> applicationDescriptions) {
        var result = CoreResultFactory.getGetApplicationDescriptionsResult();

        if(applicationDescriptions != null) {
            var userVisit = getUserVisit();

            if(application != null) {
                result.setApplication(applicationControl.getApplicationTransfer(userVisit, application));
            }

            if(language != null) {
                result.setLanguage(partyControl.getLanguageTransfer(userVisit, language));
            }

            if(session.hasLimit(ApplicationDescriptionFactory.class)) {
                result.setApplicationDescriptionCount(getTotalEntities());
            }

            result.setApplicationDescriptions(applicationControl.getApplicationDescriptionTransfers(userVisit, applicationDescriptions));
        }

        return result;
    }
    
}
