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

package com.echothree.control.user.test.core.graphql;

import com.echothree.control.user.authentication.common.AuthenticationUtil;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class EntityListItemTest
        extends GraphQlTestCase {

    @Test
    public void translatesAListItemAndPreservesGuidanceAcrossParentEdits() throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);
        assertMutationSucceeds("setUserVisitPreferredLanguage", "languageIsoName: \"en\"");

        var entityTypeName = "TestEntityListItem" + UUID.randomUUID().toString().substring(0, 8);
        var parent = """
                componentVendorName: "ECHO_THREE", entityTypeName: "%s"
                """.formatted(entityTypeName).strip();
        assertMutationSucceeds("createEntityType", parent + """
                , keepAllHistory: "false", isExtensible: "true", sortOrder: "20"
                """);
        try {
            var attribute = parent + ", entityAttributeName: \"TEST_LIST\"";
            assertMutationSucceeds("createEntityAttribute", attribute + """
                    , entityAttributeTypeName: "LISTITEM", trackRevisions: "true", sortOrder: "1"
                    """);
            var selector = attribute + ", entityListItemName: \"TEST_GUIDANCE\"";
            var editSelector = attribute + ", originalEntityListItemName: \"TEST_GUIDANCE\"";
            var french = selector + ", languageIsoName: \"fr\"";
            assertMutationSucceeds("createEntityListItem", selector + """
                    , isDefault: "false", sortOrder: "1",
                    description: "English description", guidanceMimeTypeName: "text/plain", guidance: "English guidance"
                    """);
            assertItemReads(attribute, selector);

            var created = getListItem(readTranslations(attribute, selector));
            assertThat(getString(created, "entityListItemTranslation.guidance")).isEqualTo("English guidance");
            assertMutationSucceeds("editEntityListItem", editSelector + ", guidance: \"Updated guidance\"");
            assertMutationSucceeds("editEntityListItem", editSelector + ", sortOrder: \"2\"");

            assertMutationSucceeds("setUserVisitPreferredLanguage", "languageIsoName: \"fr\"");
            var fallback = getListItem(readTranslations(attribute, selector));
            assertThat(getString(fallback, "description")).isEqualTo("English description");
            assertThat(getString(fallback, "entityListItemTranslation.language.languageIsoName")).isEqualTo("en");
            assertThat(getString(fallback, "entityListItemTranslation.guidance")).isEqualTo("Updated guidance");
            assertThat(getString(fallback, "entityListItemTranslation.guidanceMimeType.mimeTypeName")).isEqualTo("text/plain");

            var invalid = executeUsingPost("""
                    mutation {
                        createEntityListItemTranslation(input: { %s, description: "Français", guidance: "Conseils" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(french));
            assertThat(getBoolean(invalid, "data.createEntityListItemTranslation.commandResult.hasErrors")).isTrue();
            assertMutationSucceeds("createEntityListItemTranslation", french + """
                    , description: "Français", guidanceMimeTypeName: "text/plain", guidance: "Conseils"
                    """);
            var localized = readTranslations(attribute, selector);
            var localizedItem = getListItem(localized);
            assertThat(getString(localizedItem, "description")).isEqualTo("Français");
            assertThat(getLong(localizedItem, "entityListItemTranslations.totalCount")).isEqualTo(2L);
            assertThat(getList(localizedItem, "entityListItemTranslations.edges")).hasSize(1);
            assertThat(getLong(localized, "data.entityListItemTranslations.totalCount")).isEqualTo(2L);
            assertThat(getList(localized, "data.entityListItemTranslations.edges")).hasSize(1);

            assertMutationSucceeds("editEntityListItemTranslation", french + ", description: \"Description française\"");
            var exact = executeUsingPost("""
                    query {
                        entityListItemTranslation(%s) {
                            entityListItem { entityListItemName }
                            language { languageIsoName }
                            description
                            guidance
                            guidanceMimeType { mimeTypeName }
                        }
                    }
                    """.formatted(french));
            assertThat(getString(exact, "data.entityListItemTranslation.entityListItem.entityListItemName")).isEqualTo("TEST_GUIDANCE");
            assertThat(getString(exact, "data.entityListItemTranslation.description")).isEqualTo("Description française");
            assertThat(getString(exact, "data.entityListItemTranslation.guidance")).isEqualTo("Conseils");

            assertMutationSucceeds("deleteEntityListItemTranslation", french);
            assertThat(getString(getListItem(readTranslations(attribute, selector)), "description")).isEqualTo("English description");
            assertMutationSucceeds("deleteEntityListItemTranslation", selector + ", languageIsoName: \"en\"");
            var untranslated = getListItem(readTranslations(attribute, selector));
            assertThat(getString(untranslated, "description")).isEqualTo("TEST_GUIDANCE");
            assertThat(getObject(untranslated, "entityListItemTranslation")).isNull();
        } finally {
            assertMutationSucceeds("deleteEntityType", parent);
        }
    }

    private void assertItemReads(String attribute, String selector) throws Exception {
        var named = executeUsingPost("""
                query {
                    entityAttribute(%s) { id entityInstance { entityRef } }
                    entityListItem(%s) { id entityListItemName entityInstance { entityRef } }
                    entityListItems(%s, first: 1) { totalCount edges { node { id } } }
                }
                """.formatted(attribute, selector, attribute));
        assertThat(named).doesNotContainKey("errors");

        var itemId = getString(named, "data.entityListItem.id");
        var attributeId = getString(named, "data.entityAttribute.id");
        assertThat(getString(named, "data.entityListItem.entityListItemName")).isEqualTo("TEST_GUIDANCE");
        assertThat(getLong(named, "data.entityListItems.totalCount")).isEqualTo(1L);
        assertThat(getList(named, "data.entityListItems.edges"))
                .containsExactly(Map.of("node", Map.of("id", itemId)));

        var identified = executeUsingPost("""
                query {
                    entityListItem(id: "%s") { id }
                    entityListItems(id: "%s", first: 1) { totalCount edges { node { id } } }
                }
                """.formatted(itemId, attributeId));
        assertThat(identified).doesNotContainKey("errors");
        assertThat(getString(identified, "data.entityListItem.id")).isEqualTo(itemId);
        assertThat(getMap(identified, "data.entityListItems")).isEqualTo(getMap(named, "data.entityListItems"));

        var coreService = CoreUtil.getHome();
        var userVisitPK = AuthenticationUtil.getHome().getDataLoaderUserVisit();
        for(var identifier : List.of("Uuid", "EntityRef")) {
            var itemForm = coreService.getGetEntityListItemForm();
            itemForm.set(identifier, identifier.equals("Uuid") ? itemId : getString(named, "data.entityListItem.entityInstance.entityRef"));
            var item = coreService.getEntityListItem(userVisitPK, itemForm);
            assertThat(item.hasErrors()).isFalse();
            assertThat(item.getExecutionResult().getResult().getEntityListItem().getEntityListItemName()).isEqualTo("TEST_GUIDANCE");

            var itemsForm = coreService.getGetEntityListItemsForm();
            itemsForm.set(identifier, identifier.equals("Uuid") ? attributeId : getString(named, "data.entityAttribute.entityInstance.entityRef"));
            var items = coreService.getEntityListItems(userVisitPK, itemsForm);
            assertThat(items.hasErrors()).isFalse();
            assertThat(items.getExecutionResult().getResult().getEntityListItems())
                    .singleElement().satisfies(entityListItem -> assertThat(entityListItem.getEntityListItemName()).isEqualTo("TEST_GUIDANCE"));
        }
    }

    private Map<String, Object> readTranslations(String attribute, String selector) throws Exception {
        return executeUsingPost("""
                query {
                    entityAttribute(%s) {
                        entityListItems(first: 1) {
                            edges {
                                node {
                                    description
                                    entityListItemTranslation {
                                        language { languageIsoName }
                                        guidance
                                        guidanceMimeType { mimeTypeName }
                                    }
                                    entityListItemTranslations(first: 1) { totalCount edges { node { description } } }
                                }
                            }
                        }
                    }
                    entityListItemTranslations(%s, first: 1) { totalCount edges { node { description } } }
                }
                """.formatted(attribute, selector));
    }

    private Map<String, Object> getListItem(Map<String, Object> response) throws Exception {
        var edges = getList(response, "data.entityAttribute.entityListItems.edges");

        assertThat(edges).hasSize(1);

        return getMap(edges.getFirst(), "node");
    }

    private void assertMutationSucceeds(String name, String input) throws Exception {
        var result = executeUsingPost("""
                mutation { %s(input: { %s }) { commandResult { hasErrors } } }
                """.formatted(name, input));
        assertThat(getBoolean(result, "data." + name + ".commandResult.hasErrors")).isFalse();
    }

}
