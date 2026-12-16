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

package com.echothree.control.user.content.server.command;

import com.echothree.control.user.content.common.form.GetContentWebAddressServersForm;
import com.echothree.control.user.content.common.result.ContentResultFactory;
import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ServerLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.content.server.entity.ContentWebAddress;
import com.echothree.model.data.content.server.entity.ContentWebAddressServer;
import com.echothree.model.data.content.server.factory.ContentWebAddressServerFactory;
import com.echothree.model.data.core.server.entity.Server;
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
public class GetContentWebAddressServersCommand
        extends BasePaginatedMultipleEntitiesCommand<ContentWebAddressServer, GetContentWebAddressServersForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ContentWebAddressServer.name(), SecurityRoles.List.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ContentWebAddressName", FieldType.HOST_NAME, false, null, null),
                new FieldDefinition("ServerName", FieldType.HOST_NAME, false, null, null)
        );
    }

    @Inject
    ContentControl contentControl;

    @Inject
    ServerControl serverControl;

    @Inject
    ServerLogic serverLogic;

    private ContentWebAddress contentWebAddress;
    private Server server;

    public GetContentWebAddressServersCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    @Override
    protected void handleForm() {
        var contentWebAddressName = form.getContentWebAddressName();
        var serverName = form.getServerName();

        if(contentWebAddressName != null && serverName == null) {
            contentWebAddress = contentControl.getContentWebAddressByName(contentWebAddressName);

            if(contentWebAddress == null) {
                addExecutionError(ExecutionErrors.UnknownContentWebAddressName.name(), contentWebAddressName);
            }
        } else if(contentWebAddressName == null && serverName != null) {
            server = serverLogic.getServerByName(this, serverName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = contentWebAddress == null ? contentControl.countContentWebAddressServersByServer(server)
                    : contentControl.countContentWebAddressServersByContentWebAddress(contentWebAddress);
        }

        return totalEntities;
    }

    @Override
    protected Collection<ContentWebAddressServer> getEntities() {
        Collection<ContentWebAddressServer> contentWebAddressServers = null;

        if(!hasExecutionErrors()) {
            contentWebAddressServers = contentWebAddress == null ? contentControl.getContentWebAddressServersByServer(server)
                    : contentControl.getContentWebAddressServersByContentWebAddress(contentWebAddress);
        }

        return contentWebAddressServers;
    }

    @Override
    protected BaseResult getResult(Collection<ContentWebAddressServer> entities) {
        var result = ContentResultFactory.getGetContentWebAddressServersResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(session.hasLimit(ContentWebAddressServerFactory.class)) {
                result.setContentWebAddressServerCount(getTotalEntities());
            }

            if(contentWebAddress != null) {
                result.setContentWebAddress(contentControl.getContentWebAddressTransfer(userVisit, contentWebAddress));
            } else {
                result.setServer(serverControl.getServerTransfer(userVisit, server));
            }

            result.setContentWebAddressServers(contentControl.getContentWebAddressServerTransfers(userVisit, entities));
        }

        return result;
    }

}
