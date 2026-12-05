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

package com.echothree.model.control.core.server.logic;

import com.echothree.model.control.core.common.exception.DuplicateEntityListItemTranslationException;
import com.echothree.model.control.core.common.exception.UnknownEntityListItemNameException;
import com.echothree.model.control.core.server.control.CoreControl;
import com.echothree.model.control.party.common.exception.UnknownLanguageIsoNameException;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.data.core.common.pk.ComponentVendorPK;
import com.echothree.model.data.core.common.pk.EntityAttributePK;
import com.echothree.model.data.core.common.pk.EntityAttributeTypePK;
import com.echothree.model.data.core.common.pk.EntityListItemTranslationPK;
import com.echothree.model.data.core.common.pk.EntityListItemPK;
import com.echothree.model.data.core.common.pk.EntityTypePK;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.core.server.entity.ComponentVendorDetail;
import com.echothree.model.data.core.server.entity.EntityAttribute;
import com.echothree.model.data.core.server.entity.EntityAttributeDetail;
import com.echothree.model.data.core.server.entity.EntityListItem;
import com.echothree.model.data.core.server.entity.EntityListItemTranslation;
import com.echothree.model.data.core.server.entity.MimeType;
import com.echothree.model.data.core.server.entity.EntityListItemDetail;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.EntityTypeDetail;
import com.echothree.model.data.core.server.value.ComponentVendorDetailValue;
import com.echothree.model.data.core.server.value.ComponentVendorValue;
import com.echothree.model.data.core.server.value.EntityAttributeDetailValue;
import com.echothree.model.data.core.server.value.EntityAttributeValue;
import com.echothree.model.data.core.server.value.EntityListItemTranslationValue;
import com.echothree.model.data.core.server.value.EntityListItemDetailValue;
import com.echothree.model.data.core.server.value.EntityListItemValue;
import com.echothree.model.data.core.server.value.EntityTypeDetailValue;
import com.echothree.model.data.core.server.value.EntityTypeValue;
import com.echothree.model.data.party.common.pk.LanguagePK;
import com.echothree.model.data.party.common.pk.PartyPK;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.model.data.party.server.value.LanguageValue;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.message.Messages;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.message.DummyExecutionErrorAccumulator;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("UnnecessaryAssignment") // Supply CDI dependencies without a container.
@ResourceLock("CDIProvider")
public class EntityListItemTranslationLogicTest {

    private static class TestLogic extends EntityListItemLogic {
        private final PartyPK createdBy = new PartyPK(1L);
        private final Language language = new Language(new LanguageValue(new LanguagePK(1L), "en", false, 0), EntityPermission.READ_ONLY);
        private final EntityListItem entityListItem;
        private final EntityListItemTranslation entityListItemTranslation;
        private boolean missingListItem;
        private boolean missingLanguage;
        private boolean duplicate;
        private int languageLookups;
        private int translationLookups;
        private int writes;

        TestLogic() {
            var componentVendorPK = new ComponentVendorPK(1L);
            var entityTypePK = new EntityTypePK(1L);
            var entityAttributePK = new EntityAttributePK(1L);
            var componentVendorDetail = new ComponentVendorDetail(new ComponentVendorDetailValue(componentVendorPK, "VENDOR", "Vendor", null, null, 1L, Long.MAX_VALUE), EntityPermission.READ_ONLY);
            var componentVendor = new ComponentVendor(new ComponentVendorValue(componentVendorPK, null, null), EntityPermission.READ_ONLY) {
                @Override
                public ComponentVendorDetail getLastDetail() {
                    return componentVendorDetail;
                }
            };
            var entityTypeDetail = new EntityTypeDetail(new EntityTypeDetailValue(entityTypePK, componentVendorPK, "TYPE", false, 0L, true, 0, 1L, Long.MAX_VALUE), EntityPermission.READ_ONLY) {
                @Override
                public ComponentVendor getComponentVendor() {
                    return componentVendor;
                }
            };
            var entityType = new EntityType(new EntityTypeValue(entityTypePK, null, null), EntityPermission.READ_ONLY) {
                @Override
                public EntityTypeDetail getLastDetail() {
                    return entityTypeDetail;
                }
            };
            var entityAttributeDetail = new EntityAttributeDetail(new EntityAttributeDetailValue(entityAttributePK, entityTypePK, "ATTRIBUTE", new EntityAttributeTypePK(1L), false, 0, 1L, Long.MAX_VALUE), EntityPermission.READ_ONLY) {
                @Override
                public EntityType getEntityType() {
                    return entityType;
                }
            };
            var entityAttribute = new EntityAttribute(new EntityAttributeValue(entityAttributePK, null, null), EntityPermission.READ_ONLY) {
                @Override
                public EntityAttributeDetail getLastDetail() {
                    return entityAttributeDetail;
                }
            };
            var entityListItemPK = new EntityListItemPK(1L);
            var entityListItemDetail = new EntityListItemDetail(new EntityListItemDetailValue(entityListItemPK, entityAttributePK, "LIST_ITEM", false, 0, 1L, Long.MAX_VALUE), EntityPermission.READ_ONLY) {
                @Override
                public EntityAttribute getEntityAttribute() {
                    return entityAttribute;
                }
            };
            entityListItem = new EntityListItem(new EntityListItemValue(entityListItemPK, null, null), EntityPermission.READ_ONLY) {
                @Override
                public EntityListItemDetail getLastDetail() {
                    return entityListItemDetail;
                }
            };
            entityListItemTranslation = new EntityListItemTranslation(new EntityListItemTranslationValue(new EntityListItemTranslationPK(1L), entityListItemPK,
                    language.getPrimaryKey(), "Description", null, null, 1L, Long.MAX_VALUE), EntityPermission.READ_WRITE);
            languageLogic = new LanguageLogic() {
                @Override
                public Language getLanguageByName(ExecutionErrorAccumulator eea, String name) {
                    assertEquals("en", name);
                    languageLookups++;
                    if(missingLanguage) {
                        TestLogic.this.handleExecutionError(UnknownLanguageIsoNameException.class, eea, ExecutionErrors.UnknownLanguageIsoName.name(), name);
                    }
                    return missingLanguage ? null : language;
                }
            };
            coreControl = new CoreControl() {
                @Override
                public EntityListItemTranslation getEntityListItemTranslation(EntityListItem group, Language suppliedLanguage) {
                    assertSame(entityListItem, group);
                    assertSame(language, suppliedLanguage);
                    translationLookups++;
                    return duplicate ? entityListItemTranslation : null;
                }

                @Override
                public EntityListItemTranslation createEntityListItemTranslation(EntityListItem group, Language suppliedLanguage, String description, MimeType guidanceMimeType, String guidance, BasePK actor) {
                    assertSame(entityListItem, group);
                    assertSame(language, suppliedLanguage);
                    assertSame(createdBy, actor);
                    assertEquals("Description", description);
                    writes++;
                    return entityListItemTranslation;
                }
            };
        }

        @Override
        public EntityListItem getEntityListItemByName(ExecutionErrorAccumulator eea, String vendor, String type, String attribute, String group) {
            assertEquals("VENDOR", vendor);
            assertEquals("TYPE", type);
            assertEquals("ATTRIBUTE", attribute);
            assertEquals("LIST_ITEM", group);
            if(missingListItem) {
                handleExecutionError(UnknownEntityListItemNameException.class, eea, ExecutionErrors.UnknownEntityListItemName.name(), vendor, type, attribute, group);
            }
            return missingListItem ? null : entityListItem;
        }

        EntityListItemTranslation create(ExecutionErrorAccumulator eea) {
            return createEntityListItemTranslation(eea, "VENDOR", "TYPE", "ATTRIBUTE", "LIST_ITEM", "en", "Description", null, null, createdBy);
        }
    }

    @Test
    void createsTranslationWithResolvedListItemLanguageAndActor() {
        var logic = new TestLogic();
        var errors = new DummyExecutionErrorAccumulator();
        assertSame(logic.entityListItemTranslation, logic.create(errors));
        assertFalse(errors.hasExecutionErrors());
        assertEquals(1, logic.translationLookups);
        assertEquals(1, logic.writes);
    }

    @Test
    void missingListItemStopsBeforeLanguageAndTranslationLookups() {
        var logic = new TestLogic();
        logic.missingListItem = true;
        var errors = new DummyExecutionErrorAccumulator();
        assertNull(logic.create(errors));
        assertTrue(errors.hasExecutionErrors());
        assertEquals(0, logic.languageLookups);
        assertEquals(0, logic.translationLookups);
        assertEquals(0, logic.writes);
    }

    @Test
    void missingLanguageStopsBeforeTranslationLookup() {
        var logic = new TestLogic();
        logic.missingLanguage = true;
        var errors = new DummyExecutionErrorAccumulator();
        assertNull(logic.create(errors));
        assertTrue(errors.hasExecutionErrors());
        assertEquals(1, logic.languageLookups);
        assertEquals(0, logic.translationLookups);
        assertEquals(0, logic.writes);
    }

    @Test
    void duplicateReportsCompleteKeyWithoutWriting() {
        var logic = new TestLogic();
        logic.duplicate = true;
        var errors = new DummyExecutionErrorAccumulator();
        logic.create(errors);
        var error = errors.getExecutionErrors().get(Messages.EXECUTION_ERROR).next();
        assertEquals(ExecutionErrors.DuplicateEntityListItemTranslation.name(), error.getKey());
        assertArrayEquals(new Object[]{"VENDOR", "TYPE", "ATTRIBUTE", "LIST_ITEM", "en"}, error.getValues());
        assertEquals(1, logic.translationLookups);
        assertEquals(0, logic.writes);
    }

    @Test
    void fallsBackToTheDefaultLanguageThenTheListItemName() {
        var logic = new TestLogic();
        var french = new Language(new LanguageValue(new LanguagePK(2L), "fr", false, 1), EntityPermission.READ_ONLY);
        var coreControl = new CoreControl() {
            {
                partyControl = new PartyControl() {
                    @Override
                    public Language getDefaultLanguage() {
                        return logic.language;
                    }
                };
            }

            @Override
            public EntityListItemTranslation getEntityListItemTranslation(EntityListItem entityListItem, Language language) {
                return language.equals(logic.language) && logic.duplicate ? logic.entityListItemTranslation : null;
            }
        };

        logic.duplicate = true;
        assertSame(logic.entityListItemTranslation, coreControl.getBestEntityListItemTranslation(logic.entityListItem, french));
        assertEquals("Description", coreControl.getBestEntityListItemDescription(logic.entityListItem, french));

        logic.duplicate = false;
        assertNull(coreControl.getBestEntityListItemTranslation(logic.entityListItem, french));
        assertEquals("LIST_ITEM", coreControl.getBestEntityListItemDescription(logic.entityListItem, french));
    }

    @ParameterizedTest
    @ValueSource(strings = { "success", "owner", "language", "duplicate" })
    void nullAccumulatorCreatesOrThrowsMatchingException(String scenario) {
        var logic = new TestLogic();
        logic.missingListItem = scenario.equals("owner");
        logic.missingLanguage = scenario.equals("language");
        logic.duplicate = scenario.equals("duplicate");

        try(var messages = new LogicExceptionTestSupport()) {
            switch(scenario) {
                case "owner" -> messages.assertException(UnknownEntityListItemNameException.class, "UnknownEntityListItemName", () -> logic.create(null));
                case "language" -> messages.assertException(UnknownLanguageIsoNameException.class, "UnknownLanguageIsoName", () -> logic.create(null));
                case "duplicate" -> messages.assertException(DuplicateEntityListItemTranslationException.class, "DuplicateEntityListItemTranslation", () -> logic.create(null));
                default -> assertSame(logic.entityListItemTranslation, logic.create(null));
            }
        }
        assertEquals(scenario.equals("owner") ? 0 : 1, logic.languageLookups);
        assertEquals(scenario.equals("owner") || scenario.equals("language") ? 0 : 1, logic.translationLookups);
        assertEquals(scenario.equals("success") ? 1 : 0, logic.writes);
    }

}
