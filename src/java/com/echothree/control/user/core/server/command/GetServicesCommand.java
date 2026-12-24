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

import com.echothree.control.user.core.common.form.GetServicesForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ProtocolLogic;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.factory.ServiceFactory;
import com.echothree.util.common.command.BaseResult;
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
public class GetServicesCommand
        extends BasePaginatedMultipleEntitiesCommand<Service, GetServicesForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Service.name(), SecurityRoles.List.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ProtocolName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ServerControl serverControl;

    @Inject
    ProtocolLogic protocolLogic;

    private Protocol protocol;

    /** Creates a new instance of GetServicesCommand */
    public GetServicesCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    @Override
    protected void handleForm() {
        var protocolName = form.getProtocolName();

        protocol = protocolName == null ? null : protocolLogic.getProtocolByName(this, protocolName);
    }

    @Override
    protected Long getTotalEntities() {
        return hasExecutionErrors() ? null : protocol == null
                ? serverControl.countServices() : serverControl.countServicesByProtocol(protocol);
    }

    @Override
    protected Collection<Service> getEntities() {
        return hasExecutionErrors() ? null : protocol == null
                ? serverControl.getServices() : serverControl.getServicesByProtocol(protocol);
    }

    @Override
    protected BaseResult getResult(Collection<Service> entities) {
        var result = CoreResultFactory.getGetServicesResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(protocol != null) {
                result.setProtocol(serverControl.getProtocolTransfer(userVisit, protocol));
            }

            if(session.hasLimit(ServiceFactory.class)) {
                result.setServiceCount(getTotalEntities());
            }

            result.setServices(serverControl.getServiceTransfers(userVisit, entities));
        }

        return result;
    }
    
}
