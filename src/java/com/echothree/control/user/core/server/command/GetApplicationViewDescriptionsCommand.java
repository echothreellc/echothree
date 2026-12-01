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

import com.echothree.control.user.core.common.form.GetApplicationViewDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.ApplicationViewDescription;
import com.echothree.model.data.core.server.factory.ApplicationViewDescriptionFactory;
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
public class GetApplicationViewDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<ApplicationViewDescription, GetApplicationViewDescriptionsForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ApplicationView.name(), SecurityRoles.Description.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    /** Creates a new instance of GetApplicationViewDescriptionsCommand */
    public GetApplicationViewDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private ApplicationView applicationView;

    @Override
    protected void handleForm() {
        var application = applicationLogic.getApplicationByName(this, form.getApplicationName());

        if(!hasExecutionErrors()) {
            applicationView = applicationViewLogic.getApplicationViewByName(this, application, form.getApplicationViewName());
        }
    }

    @Override
    protected Long getTotalEntities() {
        return applicationView == null ? null : applicationControl.countApplicationViewDescriptionsByApplicationView(applicationView);
    }

    @Override
    protected Collection<ApplicationViewDescription> getEntities() {
        return applicationView == null ? null : applicationControl.getApplicationViewDescriptionsByApplicationView(applicationView);
    }

    @Override
    protected BaseResult getResult(Collection<ApplicationViewDescription> applicationViewDescriptions) {
        var result = CoreResultFactory.getGetApplicationViewDescriptionsResult();

        if(applicationViewDescriptions != null) {
            var userVisit = getUserVisit();
            result.setApplicationView(applicationControl.getApplicationViewTransfer(userVisit, applicationView));

            if(session.hasLimit(ApplicationViewDescriptionFactory.class)) {
                result.setApplicationViewDescriptionCount(getTotalEntities());
            }

            result.setApplicationViewDescriptions(applicationControl.getApplicationViewDescriptionTransfers(userVisit, applicationViewDescriptions));
        }

        return result;
    }

}
