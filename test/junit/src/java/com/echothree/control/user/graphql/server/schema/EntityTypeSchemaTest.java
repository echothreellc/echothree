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

import com.echothree.control.user.core.server.command.CreateEntityTypeTranslationCommand;
import com.echothree.control.user.core.server.command.DeleteEntityTypeTranslationCommand;
import com.echothree.control.user.core.server.command.EditEntityTypeTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeTranslationsCommand;
import com.echothree.control.user.graphql.server.schema.util.GraphQlSchemaUtils;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.util.server.control.CommandSecurityDefinition;
import graphql.Scalars;
import graphql.schema.GraphQLInputObjectType;
import graphql.schema.GraphQLNonNull;
import graphql.schema.GraphQLTypeUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EntityTypeSchemaTest {

    @ParameterizedTest
    @CsvSource({
            "createEntityType, entityTypeName, true",
            "editEntityType, originalEntityTypeName, false",
            "deleteEntityType, entityTypeName, false"
    })
    public void mutationsExposeOptionalVendorAndIdInputs(String mutationName, String entityTypeNameField, boolean entityTypeNameRequired) {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType().getFieldDefinition(mutationName);
        var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
        var entityTypeNameInput = input.getFieldDefinition(entityTypeNameField).getType();

        assertEquals(Scalars.GraphQLString, input.getFieldDefinition("componentVendorName").getType());
        assertEquals(entityTypeNameRequired, entityTypeNameInput instanceof GraphQLNonNull);
        assertEquals(Scalars.GraphQLString, GraphQLTypeUtil.unwrapAll(entityTypeNameInput));
        assertEquals(Scalars.GraphQLID, input.getFieldDefinition("id").getType());
        assertNull(input.getFieldDefinition("entityRef"));
    }

    @ParameterizedTest
    @CsvSource({"createEntityType", "editEntityType"})
    public void parentMutationsAcceptOptionalGuidance(String mutationName) {
        var mutation = GraphQlSchemaUtils.getInstance().getSchema().getMutationType().getFieldDefinition(mutationName);
        var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());

        assertEquals(Scalars.GraphQLString, input.getFieldDefinition("guidanceMimeTypeName").getType());
        assertEquals(Scalars.GraphQLString, input.getFieldDefinition("guidance").getType());
    }

    @Test
    public void translationCommandsRequireTheTranslationRole() throws ReflectiveOperationException {
        for(var commandClass : List.of(CreateEntityTypeTranslationCommand.class, EditEntityTypeTranslationCommand.class,
                DeleteEntityTypeTranslationCommand.class, GetEntityTypeTranslationCommand.class, GetEntityTypeTranslationsCommand.class)) {
            var field = commandClass.getDeclaredField("COMMAND_SECURITY_DEFINITION");
            field.setAccessible(true);
            var securityDefinition = (CommandSecurityDefinition)field.get(null);
            var employeeDefinition = securityDefinition.getPartyTypeDefinitions().stream()
                    .filter(partyTypeDefinition -> PartyTypes.EMPLOYEE.name().equals(partyTypeDefinition.getPartyTypeName()))
                    .findFirst().orElseThrow();

            assertEquals(1, employeeDefinition.getSecurityRoleDefinitions().size());
            var roleDefinition = employeeDefinition.getSecurityRoleDefinitions().get(0);
            assertEquals(SecurityRoleGroups.EntityType.name(), roleDefinition.getSecurityRoleGroupName());
            assertEquals(SecurityRoles.Translation.name(), roleDefinition.getSecurityRoleName());
        }
    }

    @Test
    public void exposesTranslationQueriesParentFieldsAndMutations() {
        var schema = GraphQlSchemaUtils.getInstance().getSchema();
        for(var name : List.of("entityTypeTranslation", "entityTypeTranslations")) {
            var query = schema.getQueryType().getFieldDefinition(name);
            assertEquals("String!", GraphQLTypeUtil.simplePrint(query.getArgument("componentVendorName").getType()));
            assertEquals("String!", GraphQLTypeUtil.simplePrint(query.getArgument("entityTypeName").getType()));
        }
        var exactTranslation = schema.getQueryType().getFieldDefinition("entityTypeTranslation");
        assertEquals("String!", GraphQLTypeUtil.simplePrint(exactTranslation.getArgument("languageIsoName").getType()));

        var entityType = schema.getObjectType("EntityType");
        for(var name : List.of("description", "entityTypeTranslation", "entityTypeTranslations")) {
            assertNotNull(entityType.getFieldDefinition(name));
        }
        var translation = schema.getObjectType("EntityTypeTranslation");
        for(var name : List.of("entityType", "language", "description", "guidanceMimeType", "guidance")) {
            assertNotNull(translation.getFieldDefinition(name));
        }

        for(var name : List.of("createEntityTypeTranslation", "editEntityTypeTranslation", "deleteEntityTypeTranslation")) {
            var mutation = schema.getMutationType().getFieldDefinition(name);
            var input = (GraphQLInputObjectType)GraphQLTypeUtil.unwrapAll(mutation.getArgument("input").getType());
            for(var identifier : List.of("componentVendorName", "entityTypeName", "languageIsoName")) {
                assertEquals("String!", GraphQLTypeUtil.simplePrint(input.getFieldDefinition(identifier).getType()));
            }
        }
    }

}
