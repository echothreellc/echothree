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

import com.echothree.control.user.party.common.form.GetPartyApplicationViewCameraPreferencesForm;
import com.echothree.control.user.party.common.result.PartyResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraPreferenceControl;
import com.echothree.model.control.party.server.logic.PartyLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.model.data.party.server.factory.PartyApplicationViewCameraPreferenceFactory;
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
public class GetPartyApplicationViewCameraPreferencesCommand
        extends BasePaginatedMultipleEntitiesCommand<PartyApplicationViewCameraPreference, GetPartyApplicationViewCameraPreferencesForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.PartyApplicationViewCameraPreference.name(), SecurityRoles.List.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("PartyName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    EntityInstanceControl entityInstanceControl;

    @Inject
    PartyApplicationViewCameraPreferenceControl partyApplicationViewCameraPreferenceControl;

    @Inject
    PartyControl partyControl;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    PartyLogic partyLogic;

    public GetPartyApplicationViewCameraPreferencesCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Party selectedParty;
    private ApplicationView applicationView;
    private EntityInstance contextEntityInstance;

    @Override
    protected void handleForm() {
        var partyName = form.getPartyName();
        var applicationName = form.getApplicationName();
        var contextEntityRef = form.getEntityRef();
        var contextUuid = form.getUuid();
        var parameterCount = (partyName == null ? 0 : 1) + (applicationName == null ? 0 : 1)
                + entityInstanceLogic.countPossibleEntitySpecs(contextEntityRef, contextUuid);

        if(parameterCount != 1 || (applicationName == null) != (form.getApplicationViewName() == null)) {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        } else if(partyName != null) {
            selectedParty = partyLogic.getPartyByName(this, partyName);
        } else if(applicationName != null) {
            applicationView = applicationViewLogic.getApplicationView(this, form, EntityPermission.READ_ONLY);
        } else {
            contextEntityInstance = entityInstanceLogic.getEntityInstance(this, contextEntityRef, contextUuid, EntityPermission.READ_ONLY);
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            if(selectedParty != null) {
                totalEntities = partyApplicationViewCameraPreferenceControl.countPartyApplicationViewCameraPreferencesByParty(selectedParty);
            } else if(applicationView != null) {
                totalEntities = partyApplicationViewCameraPreferenceControl.countPartyApplicationViewCameraPreferencesByApplicationView(applicationView);
            } else {
                totalEntities = partyApplicationViewCameraPreferenceControl.countPartyApplicationViewCameraPreferencesByContextEntityInstance(contextEntityInstance);
            }
        }

        return totalEntities;
    }

    @Override
    protected Collection<PartyApplicationViewCameraPreference> getEntities() {
        Collection<PartyApplicationViewCameraPreference> partyApplicationViewCameraPreferences = null;

        if(!hasExecutionErrors()) {
            if(selectedParty != null) {
                partyApplicationViewCameraPreferences = partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreferencesByParty(selectedParty);
            } else if(applicationView != null) {
                partyApplicationViewCameraPreferences = partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreferencesByApplicationView(applicationView);
            } else {
                partyApplicationViewCameraPreferences = partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreferencesByContextEntityInstance(contextEntityInstance);
            }
        }

        return partyApplicationViewCameraPreferences;
    }

    @Override
    protected BaseResult getResult(final Collection<PartyApplicationViewCameraPreference> entities) {
        var result = PartyResultFactory.getGetPartyApplicationViewCameraPreferencesResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(selectedParty != null) {
                result.setParty(partyControl.getPartyTransfer(userVisit, selectedParty));
            } else if(applicationView != null) {
                result.setApplicationView(applicationControl.getApplicationViewTransfer(userVisit, applicationView));
            } else {
                result.setContextEntityInstance(entityInstanceControl.getEntityInstanceTransfer(userVisit, contextEntityInstance, false, false, false, false));
            }

            if(session.hasLimit(PartyApplicationViewCameraPreferenceFactory.class)) {
                result.setPartyApplicationViewCameraPreferenceCount(getTotalEntities());
            }

            result.setPartyApplicationViewCameraPreferences(partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreferenceTransfers(userVisit, entities));
        }

        return result;
    }

}
