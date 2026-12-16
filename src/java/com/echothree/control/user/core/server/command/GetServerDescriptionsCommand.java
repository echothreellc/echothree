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

import com.echothree.control.user.core.common.form.GetServerDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ServerLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.model.data.core.server.entity.ServerDescription;
import com.echothree.model.data.core.server.factory.ServerDescriptionFactory;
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
public class GetServerDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<ServerDescription, GetServerDescriptionsForm> {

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
                new FieldDefinition("ServerName", FieldType.HOST_NAME, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ServerControl serverControl;

    @Inject
    PartyControl partyControl;

    @Inject
    ServerLogic serverLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetServerDescriptionsCommand */
    public GetServerDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Server server;
    private Language language;

    @Override
    protected void handleForm() {
        var serverName = form.getServerName();
        var languageIsoName = form.getLanguageIsoName();

        if(serverName != null && languageIsoName == null) {
            server = serverLogic.getServerByName(this, serverName);
        } else if(serverName == null && languageIsoName != null) {
            language = languageLogic.getLanguageByName(this, languageIsoName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = server == null ? serverControl.countServerDescriptionsByLanguage(language)
                    : serverControl.countServerDescriptionsByServer(server);
        }

        return totalEntities;
    }

    @Override
    protected Collection<ServerDescription> getEntities() {
        Collection<ServerDescription> serverDescriptions = null;

        if(!hasExecutionErrors()) {
            serverDescriptions = server == null ? serverControl.getServerDescriptionsByLanguage(language)
                    : serverControl.getServerDescriptionsByServer(server);
        }

        return serverDescriptions;
    }

    @Override
    protected BaseResult getResult(Collection<ServerDescription> serverDescriptions) {
        var result = CoreResultFactory.getGetServerDescriptionsResult();

        if(serverDescriptions != null) {
            var userVisit = getUserVisit();

            if(server != null) {
                result.setServer(serverControl.getServerTransfer(userVisit, server));
            }

            if(language != null) {
                result.setLanguage(partyControl.getLanguageTransfer(userVisit, language));
            }

            if(session.hasLimit(ServerDescriptionFactory.class)) {
                result.setServerDescriptionCount(getTotalEntities());
            }

            result.setServerDescriptions(serverControl.getServerDescriptionTransfers(userVisit, serverDescriptions));
        }

        return result;
    }

}
