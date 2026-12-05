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

package com.echothree.control.user.graphql.server.schema;

import com.echothree.control.user.core.server.command.CreateEntityListItemTranslationCommand;
import com.echothree.control.user.core.server.command.DeleteEntityListItemTranslationCommand;
import com.echothree.control.user.core.server.command.EditEntityListItemTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemTranslationsCommand;
import com.echothree.control.user.graphql.server.schema.util.GraphQlSchemaUtils;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.util.server.control.CommandSecurityDefinition;
import graphql.Scalars;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EntityListItemSchemaTest {

    @Test
    public void exposesListItemQueriesByNamesOrId() {
        var queries = GraphQlSchemaUtils.getInstance().getSchema().getQueryType();
        for(var name : List.of("entityListItem", "entityListItems")) {
            var query = queries.getFieldDefinition(name);

            for(var argument : List.of("componentVendorName", "entityTypeName", "entityAttributeName")) {
                assertEquals(Scalars.GraphQLString, query.getArgument(argument).getType());
            }
            assertEquals(Scalars.GraphQLID, query.getArgument("id").getType());
            assertNull(query.getArgument("entityRef"));
        }

        var item = queries.getFieldDefinition("entityListItem");
        assertEquals(Scalars.GraphQLString, item.getArgument("entityListItemName").getType());
        assertEquals("EntityListItem", GraphQLTypeUtil.simplePrint(item.getType()));

        var items = queries.getFieldDefinition("entityListItems");
        assertNull(items.getArgument("entityListItemName"));
        assertNotNull(items.getArgument("first"));
        assertEquals("EntityListItemConnection!", GraphQLTypeUtil.simplePrint(items.getType()));
    }

    @ParameterizedTest
    @CsvSource({"createEntityListItem", "editEntityListItem"})
    public void parentMutationsAcceptOptionalGuidance(String mutationName) {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType().getFieldDefinition(mutationName);
        var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());

        assertEquals(Scalars.GraphQLString, input.getFieldDefinition("guidanceMimeTypeName").getType());
        assertEquals(Scalars.GraphQLString, input.getFieldDefinition("guidance").getType());
    }

    @Test
    public void translationCommandsRequireTheTranslationRole() throws ReflectiveOperationException {
        for(var commandClass : List.of(CreateEntityListItemTranslationCommand.class, EditEntityListItemTranslationCommand.class,
                DeleteEntityListItemTranslationCommand.class, GetEntityListItemTranslationCommand.class, GetEntityListItemTranslationsCommand.class)) {
            var field = commandClass.getDeclaredField("COMMAND_SECURITY_DEFINITION");
            field.setAccessible(true);
            var securityDefinition = (CommandSecurityDefinition)field.get(null);
            var employeeDefinition = securityDefinition.getPartyTypeDefinitions().stream()
                    .filter(partyTypeDefinition -> PartyTypes.EMPLOYEE.name().equals(partyTypeDefinition.getPartyTypeName()))
                    .findFirst().orElseThrow();

            assertEquals(1, employeeDefinition.getSecurityRoleDefinitions().size());
            var roleDefinition = employeeDefinition.getSecurityRoleDefinitions().get(0);
            assertEquals(SecurityRoleGroups.EntityListItem.name(), roleDefinition.getSecurityRoleGroupName());
            assertEquals(SecurityRoles.Translation.name(), roleDefinition.getSecurityRoleName());
        }
    }

    @Test
    public void exposesTranslationQueriesParentFieldsAndMutations() {
        var schema = GraphQlSchemaUtils.getInstance().getSchema();
        for(var name : List.of("entityListItemTranslation", "entityListItemTranslations")) {
            var query = schema.getQueryType().getFieldDefinition(name);
            assertEquals("String!", GraphQLTypeUtil.simplePrint(query.getArgument("componentVendorName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(query.getArgument("entityTypeName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(query.getArgument("entityAttributeName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(query.getArgument("entityListItemName").getType()));
        }
        var exactTranslation = schema.getQueryType().getFieldDefinition("entityListItemTranslation");
        assertEquals("String!", GraphQLTypeUtil.simplePrint(exactTranslation.getArgument("languageIsoName").getType()));

        var entityListItem = schema.getObjectType("EntityListItem");
        for(var name : List.of("description", "entityListItemTranslation", "entityListItemTranslations")) {
            assertNotNull(entityListItem.getFieldDefinition(name));
        }
        var translation = schema.getObjectType("EntityListItemTranslation");
        for(var name : List.of("entityListItem", "language", "description", "guidanceMimeType", "guidance")) {
            assertNotNull(translation.getFieldDefinition(name));
        }

        for(var name : List.of("createEntityListItemTranslation", "editEntityListItemTranslation", "deleteEntityListItemTranslation")) {
            var mutation = schema.getMutationType().getFieldDefinition(name);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
            for(var identifier : List.of("componentVendorName", "entityTypeName", "entityAttributeName", "entityListItemName", "languageIsoName")) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition(identifier).getType()));
            }
        }
    }

}
