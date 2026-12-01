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

package com.echothree.control.user.party.server.command;

import com.echothree.control.user.party.common.form.GetPartyApplicationViewCamerasForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.party.server.logic.PartyApplicationViewCameraLogic;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.logic.PartyLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.party.server.factory.PartyApplicationViewCameraFactory;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BasePaginatedMultipleEntitiesCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import com.echothree.util.server.persistence.EntityPermission;
import java.util.Collection;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetPartyApplicationViewCamerasCommand
        extends BasePaginatedMultipleEntitiesCommand<PartyApplicationViewCamera, GetPartyApplicationViewCamerasForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationViewCamera.name(), SecurityRoles.List.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ContextEntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("ContextUuid", FieldType.UUID, false, null, null)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    EntityInstanceControl entityInstanceControl;

    @Inject
    PartyControl partyControl;

    @Inject
    PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    PartyApplicationViewCameraLogic partyApplicationViewCameraLogic;

    @Inject
    PartyLogic partyLogic;

    public GetPartyApplicationViewCamerasCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Party selectedParty;
    private ApplicationView applicationView;
    private EntityInstance contextEntityInstance;

    @Override
    protected void handleForm() {
        var partyName = form.getPartyName();
        var applicationName = form.getApplicationName();
        var contextEntityRef = form.getContextEntityRef();
        var contextUuid = form.getContextUuid();
        var parameterCount = (partyName == null ? 0 : 1) + (applicationName == null ? 0 : 1)
                + entityInstanceLogic.countPossibleEntitySpecs(contextEntityRef, contextUuid);

        if(parameterCount != 1 || (applicationName == null) != (form.getApplicationViewName() == null)) {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        } else if(partyName != null) {
            selectedParty = partyLogic.getPartyByName(this, partyName);
        } else if(applicationName != null) {
            applicationView = partyApplicationViewCameraLogic.getApplicationView(this, form, EntityPermission.READ_ONLY);
        } else {
            contextEntityInstance = entityInstanceLogic.getEntityInstance(this, contextEntityRef, contextUuid, EntityPermission.READ_ONLY);
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            if(selectedParty != null) {
                totalEntities = partyApplicationViewCameraControl.countPartyApplicationViewCamerasByParty(selectedParty);
            } else if(applicationView != null) {
                totalEntities = partyApplicationViewCameraControl.countPartyApplicationViewCamerasByApplicationView(applicationView);
            } else {
                totalEntities = partyApplicationViewCameraControl.countPartyApplicationViewCamerasByContextEntityInstance(contextEntityInstance);
            }
        }

        return totalEntities;
    }

    @Override
    protected Collection<PartyApplicationViewCamera> getEntities() {
        Collection<PartyApplicationViewCamera> partyApplicationViewCameras = null;

        if(!hasExecutionErrors()) {
            if(selectedParty != null) {
                partyApplicationViewCameras = partyApplicationViewCameraControl.getPartyApplicationViewCamerasByParty(selectedParty);
            } else if(applicationView != null) {
                partyApplicationViewCameras = partyApplicationViewCameraControl.getPartyApplicationViewCamerasByApplicationView(applicationView);
            } else {
                partyApplicationViewCameras = partyApplicationViewCameraControl.getPartyApplicationViewCamerasByContextEntityInstance(contextEntityInstance);
            }
        }

        return partyApplicationViewCameras;
    }

    @Override
    protected BaseResult getResult(final Collection<PartyApplicationViewCamera> entities) {
        var result = PartyResultFactory.getGetPartyApplicationViewCamerasResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(selectedParty != null) {
                result.setParty(partyControl.getPartyTransfer(userVisit, selectedParty));
            } else if(applicationView != null) {
                result.setApplicationView(applicationControl.getApplicationViewTransfer(userVisit, applicationView));
            } else {
                result.setContextEntityInstance(entityInstanceControl.getEntityInstanceTransfer(userVisit, contextEntityInstance, false, false, false, false));
            }

            if(session.hasLimit(PartyApplicationViewCameraFactory.class)) {
                result.setPartyApplicationViewCameraCount(getTotalEntities());
            }

            result.setPartyApplicationViewCameras(partyApplicationViewCameraControl.getPartyApplicationViewCameraTransfers(userVisit, entities));
        }

        return result;
    }

}
