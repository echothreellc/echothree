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

import com.echothree.control.user.core.common.form.GetApplicationViewsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.factory.ApplicationViewFactory;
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
public class GetApplicationViewsCommand
        extends BasePaginatedMultipleEntitiesCommand<ApplicationView, GetApplicationViewsForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ApplicationView.name(), SecurityRoles.List.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    ApplicationControl applicationControl;

    @Inject
    ApplicationLogic applicationLogic;

    /** Creates a new instance of GetApplicationViewsCommand */
    public GetApplicationViewsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Application application;

    @Override
    protected void handleForm() {
        application = applicationLogic.getApplicationByName(this, form.getApplicationName());
    }

    @Override
    protected Long getTotalEntities() {
        return application == null ? null : applicationControl.countApplicationViewsByApplication(application);
    }

    @Override
    protected Collection<ApplicationView> getEntities() {
        return application == null ? null : applicationControl.getApplicationViewsByApplication(application);
    }

    @Override
    protected BaseResult getResult(Collection<ApplicationView> applicationViews) {
        var result = CoreResultFactory.getGetApplicationViewsResult();

        if(applicationViews != null) {
            var userVisit = getUserVisit();
            result.setApplication(applicationControl.getApplicationTransfer(userVisit, application));

            if(session.hasLimit(ApplicationViewFactory.class)) {
                result.setApplicationViewCount(getTotalEntities());
            }

            result.setApplicationViews(applicationControl.getApplicationViewTransfers(userVisit, applicationViews));
        }

        return result;
    }

}
