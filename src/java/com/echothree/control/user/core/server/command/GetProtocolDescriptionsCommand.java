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

import com.echothree.control.user.core.common.form.GetProtocolDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.core.server.logic.ProtocolLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.model.data.core.server.entity.ProtocolDescription;
import com.echothree.model.data.core.server.factory.ProtocolDescriptionFactory;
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
public class GetProtocolDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<ProtocolDescription, GetProtocolDescriptionsForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Protocol.name(), SecurityRoles.Description.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ProtocolName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ServerControl serverControl;

    @Inject
    PartyControl partyControl;

    @Inject
    ProtocolLogic protocolLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetProtocolDescriptionsCommand */
    public GetProtocolDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Protocol protocol;
    private Language language;

    @Override
    protected void handleForm() {
        var protocolName = form.getProtocolName();
        var languageIsoName = form.getLanguageIsoName();

        if(protocolName != null && languageIsoName == null) {
            protocol = protocolLogic.getProtocolByName(this, protocolName);
        } else if(protocolName == null && languageIsoName != null) {
            language = languageLogic.getLanguageByName(this, languageIsoName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = protocol == null ? serverControl.countProtocolDescriptionsByLanguage(language)
                    : serverControl.countProtocolDescriptionsByProtocol(protocol);
        }

        return totalEntities;
    }

    @Override
    protected Collection<ProtocolDescription> getEntities() {
        Collection<ProtocolDescription> protocolDescriptions = null;

        if(!hasExecutionErrors()) {
            protocolDescriptions = protocol == null ? serverControl.getProtocolDescriptionsByLanguage(language)
                    : serverControl.getProtocolDescriptionsByProtocol(protocol);
        }

        return protocolDescriptions;
    }

    @Override
    protected BaseResult getResult(Collection<ProtocolDescription> protocolDescriptions) {
        var result = CoreResultFactory.getGetProtocolDescriptionsResult();

        if(protocolDescriptions != null) {
            var userVisit = getUserVisit();

            if(protocol != null) {
                result.setProtocol(serverControl.getProtocolTransfer(userVisit, protocol));
            }

            if(language != null) {
                result.setLanguage(partyControl.getLanguageTransfer(userVisit, language));
            }

            if(session.hasLimit(ProtocolDescriptionFactory.class)) {
                result.setProtocolDescriptionCount(getTotalEntities());
            }

            result.setProtocolDescriptions(serverControl.getProtocolDescriptionTransfers(userVisit, protocolDescriptions));
        }

        return result;
    }

}
