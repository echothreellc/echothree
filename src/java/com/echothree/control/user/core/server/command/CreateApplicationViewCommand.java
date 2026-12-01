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

import com.echothree.control.user.core.common.form.CreateApplicationViewForm;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import com.echothree.util.server.persistence.EntityPermission;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class CreateApplicationViewCommand
        extends BaseSimpleCommand<CreateApplicationViewForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ApplicationView.name(), SecurityRoles.Create.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ApplicationName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("ApplicationViewName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("RequiresContext", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("ContextComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("ContextEntityTypeName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    @Inject
    EntityTypeLogic entityTypeLogic;

    /** Creates a new instance of CreateApplicationViewCommand */
    public CreateApplicationViewCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }

    @Override
    protected BaseResult execute() {
        var application = applicationLogic.getApplicationByName(this, form.getApplicationName(), EntityPermission.READ_WRITE);
        var contextComponentVendorName = form.getContextComponentVendorName();
        var contextEntityTypeName = form.getContextEntityTypeName();
        EntityType contextEntityType = null;

        if((contextComponentVendorName == null) != (contextEntityTypeName == null)) {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        } else if(contextEntityTypeName != null) {
            contextEntityType = entityTypeLogic.getEntityTypeByName(this, contextComponentVendorName, contextEntityTypeName);
        }

        if(!hasExecutionErrors()) {
            applicationViewLogic.createApplicationView(this, application, form.getApplicationViewName(),
                    Boolean.valueOf(form.getRequiresContext()), contextEntityType, getPartyPK());
        }

        return null;
    }

}
