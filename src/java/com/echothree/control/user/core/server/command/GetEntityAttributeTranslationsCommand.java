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

import com.echothree.control.user.core.common.form.GetEntityAttributeTranslationsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.logic.EntityAttributeLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.EntityAttribute;
import com.echothree.model.data.core.server.entity.EntityAttributeTranslation;
import com.echothree.model.data.core.server.factory.EntityAttributeTranslationFactory;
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
public class GetEntityAttributeTranslationsCommand
        extends BasePaginatedMultipleEntitiesCommand<EntityAttributeTranslation, GetEntityAttributeTranslationsForm> {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;

    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.EntityAttribute.name(), SecurityRoles.Translation.name())
                ))
        ));

        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("EntityTypeName", FieldType.ENTITY_TYPE_NAME, true, null, null),
                new FieldDefinition("EntityAttributeName", FieldType.ENTITY_NAME, true, null, null)
        );
    }

    @Inject
    EntityAttributeLogic entityAttributeLogic;

    /** Creates a new instance of GetEntityAttributeTranslationsCommand */
    public GetEntityAttributeTranslationsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private EntityAttribute entityAttribute;

    @Override
    protected void handleForm() {
        entityAttribute = entityAttributeLogic.getEntityAttributeByName(this, form.getComponentVendorName(), form.getEntityTypeName(), form.getEntityAttributeName());
    }

    @Override
    protected Long getTotalEntities() {
        return hasExecutionErrors() ? null : coreControl.countEntityAttributeTranslationsByEntityAttribute(entityAttribute);
    }

    @Override
    protected Collection<EntityAttributeTranslation> getEntities() {
        return hasExecutionErrors() ? null : coreControl.getEntityAttributeTranslationsByEntityAttribute(entityAttribute);
    }

    @Override
    protected BaseResult getResult(Collection<EntityAttributeTranslation> entityAttributeTranslations) {
        var result = CoreResultFactory.getGetEntityAttributeTranslationsResult();

        if(entityAttributeTranslations != null) {
            var userVisit = getUserVisit();

            result.setEntityAttribute(coreControl.getEntityAttributeTransfer(userVisit, entityAttribute, null));
            if(session.hasLimit(EntityAttributeTranslationFactory.class)) {
                result.setEntityAttributeTranslationCount(getTotalEntities());
            }

            result.setEntityAttributeTranslations(coreControl.getEntityAttributeTranslationTransfers(userVisit, entityAttributeTranslations));
        }

        return result;
    }
}
