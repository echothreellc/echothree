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

import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class EntityAttributeTest
        extends GraphQlTestCase {

    @Test
    public void translatesAnAttributeAndPreservesGuidanceAcrossParentEdits() throws Exception {
        assertMutationSucceeds("employeeLogin", """
                username: "test e", password: "password", companyName: "TEST_COMPANY"
                """);
        assertMutationSucceeds("setUserVisitPreferredLanguage", "languageIsoName: \"en\"");

        var entityTypeName = "TestEntityAttribute" + UUID.randomUUID().toString().substring(0, 8);
        var parent = """
                componentVendorName: "ECHO_THREE", entityTypeName: "%s"
                """.formatted(entityTypeName).strip();
        assertMutationSucceeds("createEntityType", parent + """
                , keepAllHistory: "false", isExtensible: "true", sortOrder: "20"
                """);
        try {
            var selector = parent + ", entityAttributeName: \"TEST_GUIDANCE\"";
            var editSelector = parent + ", originalEntityAttributeName: \"TEST_GUIDANCE\"";
            var french = selector + ", languageIsoName: \"fr\"";
            assertMutationSucceeds("createEntityAttribute", selector + """
                    , entityAttributeTypeName: "STRING", trackRevisions: "true", sortOrder: "1",
                    description: "English description", guidanceMimeTypeName: "text/plain", guidance: "English guidance"
                    """);
            var created = readTranslations(selector);
            assertThat(getString(created, "data.entityAttribute.entityAttributeTranslation.guidance")).isEqualTo("English guidance");
            assertMutationSucceeds("editEntityAttribute", editSelector + ", guidance: \"Updated guidance\"");
            assertMutationSucceeds("editEntityAttribute", editSelector + ", sortOrder: \"2\"");

            assertMutationSucceeds("setUserVisitPreferredLanguage", "languageIsoName: \"fr\"");
            var fallback = readTranslations(selector);
            assertThat(getString(fallback, "data.entityAttribute.description")).isEqualTo("English description");
            assertThat(getString(fallback, "data.entityAttribute.entityAttributeTranslation.language.languageIsoName")).isEqualTo("en");
            assertThat(getString(fallback, "data.entityAttribute.entityAttributeTranslation.guidance")).isEqualTo("Updated guidance");
            assertThat(getString(fallback, "data.entityAttribute.entityAttributeTranslation.guidanceMimeType.mimeTypeName")).isEqualTo("text/plain");

            var invalid = executeUsingPost("""
                    mutation {
                        createEntityAttributeTranslation(input: { %s, description: "Français", guidance: "Conseils" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(french));
            assertThat(getBoolean(invalid, "data.createEntityAttributeTranslation.commandResult.hasErrors")).isTrue();
            assertMutationSucceeds("createEntityAttributeTranslation", french + """
                    , description: "Français", guidanceMimeTypeName: "text/plain", guidance: "Conseils"
                    """);
            var localized = readTranslations(selector);
            assertThat(getString(localized, "data.entityAttribute.description")).isEqualTo("Français");
            assertThat(getLong(localized, "data.entityAttribute.entityAttributeTranslations.totalCount")).isEqualTo(2L);
            assertThat(getList(localized, "data.entityAttribute.entityAttributeTranslations.edges")).hasSize(1);
            assertThat(getLong(localized, "data.entityAttributeTranslations.totalCount")).isEqualTo(2L);
            assertThat(getList(localized, "data.entityAttributeTranslations.edges")).hasSize(1);

            assertMutationSucceeds("editEntityAttributeTranslation", french + ", description: \"Description française\"");
            var exact = executeUsingPost("""
                    query {
                        entityAttributeTranslation(%s) {
                            entityAttribute { entityAttributeName }
                            language { languageIsoName }
                            description
                            guidance
                            guidanceMimeType { mimeTypeName }
                        }
                    }
                    """.formatted(french));
            assertThat(getString(exact, "data.entityAttributeTranslation.entityAttribute.entityAttributeName")).isEqualTo("TEST_GUIDANCE");
            assertThat(getString(exact, "data.entityAttributeTranslation.description")).isEqualTo("Description française");
            assertThat(getString(exact, "data.entityAttributeTranslation.guidance")).isEqualTo("Conseils");

            assertMutationSucceeds("deleteEntityAttributeTranslation", french);
            assertThat(getString(readTranslations(selector), "data.entityAttribute.description")).isEqualTo("English description");
            assertMutationSucceeds("deleteEntityAttributeTranslation", selector + ", languageIsoName: \"en\"");
            var untranslated = readTranslations(selector);
            assertThat(getString(untranslated, "data.entityAttribute.description")).isEqualTo("TEST_GUIDANCE");
            assertThat(getObject(untranslated, "data.entityAttribute.entityAttributeTranslation")).isNull();
        } finally {
            assertMutationSucceeds("deleteEntityType", parent);
        }
    }

    private Map<String, Object> readTranslations(String selector) throws Exception {
        return executeUsingPost("""
                query {
                    entityAttribute(%s) {
                        description
                        entityAttributeTranslation {
                            language { languageIsoName }
                            guidance
                            guidanceMimeType { mimeTypeName }
                        }
                        entityAttributeTranslations(first: 1) { totalCount edges { node { description } } }
                    }
                    entityAttributeTranslations(%s, first: 1) { totalCount edges { node { description } } }
                }
                """.formatted(selector, selector));
    }

    private void assertMutationSucceeds(String name, String input) throws Exception {
        var result = executeUsingPost("""
                mutation { %s(input: { %s }) { commandResult { hasErrors } } }
                """.formatted(name, input));
        assertThat(getBoolean(result, "data." + name + ".commandResult.hasErrors")).isFalse();
    }

}
