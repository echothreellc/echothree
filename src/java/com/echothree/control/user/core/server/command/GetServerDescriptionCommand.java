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

import com.echothree.control.user.core.common.form.GetServerDescriptionForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ServerLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ServerDescription;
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
public class GetServerDescriptionCommand
        extends BaseSingleEntityCommand<ServerDescription, GetServerDescriptionForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Server.name(), SecurityRoles.Description.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ServerName", FieldType.HOST_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    ServerControl serverControl;

    @Inject
    ServerLogic serverLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetServerDescriptionCommand */
    public GetServerDescriptionCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }

    @Override
    protected ServerDescription getEntity() {
        var serverName = form.getServerName();
        var languageIsoName = form.getLanguageIsoName();
        var server = serverLogic.getServerByName(this, serverName);
        var language = languageLogic.getLanguageByName(this, languageIsoName);
        ServerDescription serverDescription = null;

        if(!hasExecutionErrors()) {
            serverDescription = serverControl.getServerDescription(server, language);

            if(serverDescription == null) {
                addExecutionError(ExecutionErrors.UnknownServerDescription.name(), serverName, languageIsoName);
            }
        }

        return serverDescription;
    }

    @Override
    protected BaseResult getResult(ServerDescription serverDescription) {
        var result = CoreResultFactory.getGetServerDescriptionResult();

        if(serverDescription != null) {
            result.setServerDescription(serverControl.getServerDescriptionTransfer(getUserVisit(), serverDescription));
        }

        return result;
    }

}
