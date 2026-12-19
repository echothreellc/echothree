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

import com.echothree.control.user.core.common.form.GetComponentVersionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.logic.ComponentStageLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.model.data.core.server.factory.ComponentVersionFactory;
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
public class GetComponentVersionsCommand
        extends BasePaginatedMultipleEntitiesCommand<ComponentVersion, GetComponentVersionsForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ComponentVersion.name(), SecurityRoles.List.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentStageName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ComponentStageLogic componentStageLogic;

    /** Creates a new instance of GetComponentVersionsCommand */
    public GetComponentVersionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private ComponentStage componentStage;

    @Override
    protected void handleForm() {
        var componentStageName = form.getComponentStageName();

        if(componentStageName != null) {
            componentStage = componentStageLogic.getComponentStageByName(this, componentStageName);
        }
    }

    @Override
    protected Long getTotalEntities() {
        return hasExecutionErrors() ? null : componentControl.countComponentVersions(componentStage);
    }

    @Override
    protected Collection<ComponentVersion> getEntities() {
        return hasExecutionErrors() ? null : componentControl.getComponentVersions(componentStage);
    }

    @Override
    protected BaseResult getResult(Collection<ComponentVersion> entities) {
        var result = CoreResultFactory.getGetComponentVersionsResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(componentStage != null) {
                result.setComponentStage(componentControl.getComponentStageTransfer(userVisit, componentStage));
            }

            if(session.hasLimit(ComponentVersionFactory.class)) {
                result.setComponentVersionCount(getTotalEntities());
            }

            result.setComponentVersions(componentControl.getComponentVersionTransfers(userVisit, entities));
        }

        return result;
    }

}
