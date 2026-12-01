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

import com.echothree.control.user.core.common.edit.ApplicationViewDescriptionEdit;
import com.echothree.control.user.core.common.edit.CoreEditFactory;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditApplicationViewDescriptionResult;
import com.echothree.control.user.core.common.spec.ApplicationViewDescriptionSpec;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.ApplicationViewDescription;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseEditCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class EditApplicationViewDescriptionCommand
        extends BaseEditCommand<ApplicationViewDescriptionSpec, ApplicationViewDescriptionEdit, EditApplicationViewDescriptionResult, ApplicationViewDescription, ApplicationView> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ApplicationView.name(), SecurityRoles.Description.name())
                ))
        ));

        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );

        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("Description", FieldType.STRING, true, 1L, 132L)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of EditApplicationViewDescriptionCommand */
    public EditApplicationViewDescriptionCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }

    @Override
    public EditApplicationViewDescriptionResult getResult() {
        return CoreResultFactory.getEditApplicationViewDescriptionResult();
    }

    @Override
    public ApplicationViewDescriptionEdit getEdit() {
        return CoreEditFactory.getApplicationViewDescriptionEdit();
    }

    @Override
    public ApplicationViewDescription getEntity(EditApplicationViewDescriptionResult result) {
        var applicationName = spec.getApplicationName();
        var applicationViewName = spec.getApplicationViewName();
        var languageIsoName = spec.getLanguageIsoName();
        var application = applicationLogic.getApplicationByName(this, applicationName);
        var language = languageLogic.getLanguageByName(this, languageIsoName);
        ApplicationViewDescription applicationViewDescription = null;

        if(!hasExecutionErrors()) {
            var entityPermission = editModeToEntityPermission(editMode);
            var applicationView = applicationViewLogic.getApplicationViewByName(this, application, applicationViewName, entityPermission);

            if(!hasExecutionErrors()) {
                applicationViewDescription = applicationControl.getApplicationViewDescription(applicationView, language, entityPermission);

                if(applicationViewDescription == null) {
                    addExecutionError(ExecutionErrors.UnknownApplicationViewDescription.name(), applicationName, applicationViewName, languageIsoName);
                }
            }
        }

        return applicationViewDescription;
    }

    @Override
    public ApplicationView getLockEntity(ApplicationViewDescription applicationViewDescription) {
        return applicationViewDescription.getApplicationView();
    }

    @Override
    public void fillInResult(EditApplicationViewDescriptionResult result, ApplicationViewDescription applicationViewDescription) {
        result.setApplicationViewDescription(applicationControl.getApplicationViewDescriptionTransfer(getUserVisit(), applicationViewDescription));
    }

    @Override
    public void doLock(ApplicationViewDescriptionEdit edit, ApplicationViewDescription applicationViewDescription) {
        edit.setDescription(applicationViewDescription.getDescription());
    }

    @Override
    public void doUpdate(ApplicationViewDescription applicationViewDescription) {
        var applicationViewDescriptionValue = applicationControl.getApplicationViewDescriptionValue(applicationViewDescription);
        applicationViewDescriptionValue.setDescription(edit.getDescription());

        applicationControl.updateApplicationViewDescriptionFromValue(applicationViewDescriptionValue, getPartyPK());
    }

}
