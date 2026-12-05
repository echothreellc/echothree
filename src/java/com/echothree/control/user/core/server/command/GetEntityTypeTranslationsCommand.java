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

import com.echothree.control.user.core.common.form.GetEntityTypeTranslationsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.EntityTypeTranslation;
import com.echothree.model.data.core.server.factory.EntityTypeTranslationFactory;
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
public class GetEntityTypeTranslationsCommand
        extends BasePaginatedMultipleEntitiesCommand<EntityTypeTranslation, GetEntityTypeTranslationsForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityType.name(), SecurityRoles.Translation.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null)
        );
    }

    @Inject
    EntityTypeLogic entityTypeLogic;

    /** Creates a new instance of GetEntityTypeTranslationsCommand */
    public GetEntityTypeTranslationsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private EntityType entityType;

    @Override
    protected void handleForm() {
        entityType = entityTypeLogic.getEntityTypeByName(this, form.getComponentVendorName(), form.getEntityTypeName());
    }

    @Override
    protected Long getTotalEntities() {
        return hasExecutionErrors() ? null : entityTypeControl.countEntityTypeTranslationsByEntityType(entityType);
    }

    @Override
    protected Collection<EntityTypeTranslation> getEntities() {
        return hasExecutionErrors() ? null : entityTypeControl.getEntityTypeTranslationsByEntityType(entityType);
    }

    @Override
    protected BaseResult getResult(Collection<EntityTypeTranslation> entityTypeTranslations) {
        var result = CoreResultFactory.getGetEntityTypeTranslationsResult();

        if(entityTypeTranslations != null) {
            var userVisit = getUserVisit();

            result.setEntityType(entityTypeControl.getEntityTypeTransfer(userVisit, entityType));
            if(session.hasLimit(EntityTypeTranslationFactory.class)) {
                result.setEntityTypeTranslationCount(getTotalEntities());
            }

            result.setEntityTypeTranslations(entityTypeControl.getEntityTypeTranslationTransfers(userVisit, entityTypeTranslations));
        }

        return result;
    }
}
