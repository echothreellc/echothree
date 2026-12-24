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

import com.echothree.control.user.core.common.form.GetServiceDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ServiceLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.entity.ServiceDescription;
import com.echothree.model.data.core.server.factory.ServiceDescriptionFactory;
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
public class GetServiceDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<ServiceDescription, GetServiceDescriptionsForm> {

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
                new FieldDefinition("ServiceName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ServerControl serverControl;

    @Inject
    PartyControl partyControl;

    @Inject
    ServiceLogic serviceLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetServiceDescriptionsCommand */
    public GetServiceDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Service service;
    private Language language;

    @Override
    protected void handleForm() {
        var serviceName = form.getServiceName();
        var languageIsoName = form.getLanguageIsoName();

        if(serviceName != null && languageIsoName == null) {
            service = serviceLogic.getServiceByName(this, serviceName);
        } else if(serviceName == null && languageIsoName != null) {
            language = languageLogic.getLanguageByName(this, languageIsoName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = service == null ? serverControl.countServiceDescriptionsByLanguage(language)
                    : serverControl.countServiceDescriptionsByService(service);
        }

        return totalEntities;
    }

    @Override
    protected Collection<ServiceDescription> getEntities() {
        Collection<ServiceDescription> serviceDescriptions = null;

        if(!hasExecutionErrors()) {
            serviceDescriptions = service == null ? serverControl.getServiceDescriptionsByLanguage(language)
                    : serverControl.getServiceDescriptionsByService(service);
        }

        return serviceDescriptions;
    }

    @Override
    protected BaseResult getResult(Collection<ServiceDescription> serviceDescriptions) {
        var result = CoreResultFactory.getGetServiceDescriptionsResult();

        if(serviceDescriptions != null) {
            var userVisit = getUserVisit();

            if(service != null) {
                result.setService(serverControl.getServiceTransfer(userVisit, service));
            }

            if(language != null) {
                result.setLanguage(partyControl.getLanguageTransfer(userVisit, language));
            }

            if(session.hasLimit(ServiceDescriptionFactory.class)) {
                result.setServiceDescriptionCount(getTotalEntities());
            }

            result.setServiceDescriptions(serverControl.getServiceDescriptionTransfers(userVisit, serviceDescriptions));
        }

        return result;
    }

}
