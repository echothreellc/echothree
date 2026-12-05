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

import com.echothree.control.user.core.common.form.GetEntityListItemTranslationForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.logic.EntityListItemLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityListItemTranslation;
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
public class GetEntityListItemTranslationCommand
        extends BaseSingleEntityCommand<EntityListItemTranslation, GetEntityListItemTranslationForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityListItem.name(), SecurityRoles.Translation.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("EntityAttributeName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityListItemName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    LanguageLogic languageLogic;

    @Inject
    EntityListItemLogic entityListItemLogic;

    /** Creates a new instance of GetEntityListItemTranslationCommand */
    public GetEntityListItemTranslationCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    @Override
    protected EntityListItemTranslation getEntity() {
        EntityListItemTranslation entityListItemTranslation = null;
        var entityListItem = entityListItemLogic.getEntityListItemByName(this, form.getComponentVendorName(), form.getEntityTypeName(), form.getEntityAttributeName(), form.getEntityListItemName());
        var language = languageLogic.getLanguageByName(this, form.getLanguageIsoName());

        if(!hasExecutionErrors()) {
            entityListItemTranslation = coreControl.getEntityListItemTranslation(entityListItem, language);

            if(entityListItemTranslation == null) {
                addExecutionError(ExecutionErrors.UnknownEntityListItemTranslation.name(),
                        form.getComponentVendorName(), form.getEntityTypeName(), form.getEntityAttributeName(), form.getEntityListItemName(), form.getLanguageIsoName());
            }
        }

        return entityListItemTranslation;
    }

    @Override
    protected BaseResult getResult(EntityListItemTranslation entityListItemTranslation) {
        var result = CoreResultFactory.getGetEntityListItemTranslationResult();

        if(entityListItemTranslation != null) {
            result.setEntityListItemTranslation(coreControl.getEntityListItemTranslationTransfer(getUserVisit(), entityListItemTranslation));
        }

        return result;
    }
}
