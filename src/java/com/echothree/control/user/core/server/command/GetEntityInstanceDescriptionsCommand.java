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

import com.echothree.control.user.core.common.form.GetEntityInstanceDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.EntityInstanceDescription;
import com.echothree.model.data.core.server.factory.EntityInstanceDescriptionFactory;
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
public class GetEntityInstanceDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<EntityInstanceDescription, GetEntityInstanceDescriptionsForm> {

    private static final CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private static final List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityInstance.name(), SecurityRoles.Description.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    EntityInstanceControl entityInstanceControl;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetEntityInstanceDescriptionsCommand */
    public GetEntityInstanceDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private EntityInstance entityInstance;
    private Language language;

    @Override
    protected void handleForm() {
        var identifierCount = entityInstanceLogic.countPossibleEntitySpecs(form);
        var languageIsoName = form.getLanguageIsoName();

        if(identifierCount == 1 && languageIsoName == null) {
            entityInstance = entityInstanceLogic.getEntityInstanceForDescription(this, form);
        } else if(identifierCount == 0 && languageIsoName != null) {
            language = languageLogic.getLanguageByName(this, languageIsoName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = entityInstance == null ? entityInstanceControl.countEntityInstanceDescriptionsByLanguage(language)
                    : entityInstanceControl.countEntityInstanceDescriptionsByEntityInstance(entityInstance);
        }

        return totalEntities;
    }

    @Override
    protected Collection<EntityInstanceDescription> getEntities() {
        Collection<EntityInstanceDescription> entityInstanceDescriptions = null;

        if(!hasExecutionErrors()) {
            entityInstanceDescriptions = entityInstance == null ? entityInstanceControl.getEntityInstanceDescriptionsByLanguage(language)
                    : entityInstanceControl.getEntityInstanceDescriptionsByEntityInstance(entityInstance);
        }

        return entityInstanceDescriptions;
    }

    @Override
    protected BaseResult getResult(Collection<EntityInstanceDescription> entityInstanceDescriptions) {
        var result = CoreResultFactory.getGetEntityInstanceDescriptionsResult();

        if(entityInstanceDescriptions != null) {
            var userVisit = getUserVisit();

            if(session.hasLimit(EntityInstanceDescriptionFactory.class)) {
                result.setEntityInstanceDescriptionCount(getTotalEntities());
            }

            result.setEntityInstanceDescriptions(entityInstanceControl.getEntityInstanceDescriptionTransfers(userVisit, entityInstanceDescriptions));
        }

        return result;
    }
}
