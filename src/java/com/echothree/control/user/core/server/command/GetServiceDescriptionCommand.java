// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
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

import com.echothree.control.user.core.common.form.GetServiceDescriptionForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ServiceLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ServiceDescription;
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
public class GetServiceDescriptionCommand
        extends BaseSingleEntityCommand<ServiceDescription, GetServiceDescriptionForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Service.name(), SecurityRoles.Description.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ServiceName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    ServerControl serverControl;

    @Inject
    ServiceLogic serviceLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetServiceDescriptionCommand */
    public GetServiceDescriptionCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }

    @Override
    protected ServiceDescription getEntity() {
        var serviceName = form.getServiceName();
        var languageIsoName = form.getLanguageIsoName();
        var service = serviceLogic.getServiceByName(this, serviceName);
        var language = languageLogic.getLanguageByName(this, languageIsoName);
        ServiceDescription serviceDescription = null;

        if(!hasExecutionErrors()) {
            serviceDescription = serverControl.getServiceDescription(service, language);

            if(serviceDescription == null) {
                addExecutionError(ExecutionErrors.UnknownServiceDescription.name(), serviceName, languageIsoName);
            }
        }

        return serviceDescription;
    }

    @Override
    protected BaseResult getResult(ServiceDescription serviceDescription) {
        var result = CoreResultFactory.getGetServiceDescriptionResult();

        if(serviceDescription != null) {
            result.setServiceDescription(serverControl.getServiceDescriptionTransfer(getUserVisit(), serviceDescription));
        }

        return result;
    }

}
