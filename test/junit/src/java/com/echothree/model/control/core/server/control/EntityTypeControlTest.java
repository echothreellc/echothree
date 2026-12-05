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

package com.echothree.model.control.core.server.control;

import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.data.core.common.pk.ComponentVendorPK;
import com.echothree.model.data.core.common.pk.EntityTypeDetailPK;
import com.echothree.model.data.core.common.pk.EntityTypePK;
import com.echothree.model.data.core.common.pk.EntityTypeTranslationPK;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.EntityTypeDetail;
import com.echothree.model.data.core.server.entity.EntityTypeTranslation;
import com.echothree.model.data.core.server.value.EntityTypeDetailValue;
import com.echothree.model.data.core.server.value.EntityTypeTranslationValue;
import com.echothree.model.data.core.server.value.EntityTypeValue;
import com.echothree.model.data.party.common.pk.LanguagePK;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.model.data.party.server.value.LanguageValue;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class EntityTypeControlTest {

    @Test
    void prefersTheRequestedTranslationThenFallsBackToTheDefaultLanguageAndEntityTypeName() {
        var entityType = entityType();
        var english = new Language(new LanguageValue(new LanguagePK(1L), "en", true, 1), EntityPermission.READ_ONLY);
        var french = new Language(new LanguageValue(new LanguagePK(2L), "fr", false, 2), EntityPermission.READ_ONLY);
        var englishTranslation = translation(entityType, english, "Example");
        var frenchTranslation = translation(entityType, french, "Exemple");

        var localizedControl = new LocalizedEntityTypeControl(english, Map.of(
                english.getPrimaryKey(), englishTranslation, french.getPrimaryKey(), frenchTranslation));
        assertSame(frenchTranslation, localizedControl.getBestEntityTypeTranslation(entityType, french));
        assertEquals("Exemple", localizedControl.getBestEntityTypeDescription(entityType, french));

        var defaultOnlyControl = new LocalizedEntityTypeControl(english, Map.of(english.getPrimaryKey(), englishTranslation));
        assertSame(englishTranslation, defaultOnlyControl.getBestEntityTypeTranslation(entityType, french));
        assertEquals("Example", defaultOnlyControl.getBestEntityTypeDescription(entityType, french));

        var untranslatedControl = new LocalizedEntityTypeControl(english, Map.of());
        assertNull(untranslatedControl.getBestEntityTypeTranslation(entityType, french));
        assertEquals("ExampleEntityType", untranslatedControl.getBestEntityTypeDescription(entityType, french));
    }

    private static EntityType entityType() {
        var entityTypePK = new EntityTypePK(1L);
        var entityTypeDetailPK = new EntityTypeDetailPK(1L);
        var entityTypeDetail = new EntityTypeDetail(new EntityTypeDetailValue(entityTypeDetailPK, entityTypePK,
                new ComponentVendorPK(1L), "ExampleEntityType", false, null, false, 1, 0L, Session.MAX_TIME),
                EntityPermission.READ_ONLY);
        return new EntityType(new EntityTypeValue(entityTypePK, entityTypeDetailPK, entityTypeDetailPK), EntityPermission.READ_ONLY) {
            @Override
            public EntityTypeDetail getLastDetail() {
                return entityTypeDetail;
            }
        };
    }

    private static EntityTypeTranslation translation(EntityType entityType, Language language, String description) {
        return new EntityTypeTranslation(new EntityTypeTranslationValue(new EntityTypeTranslationPK(language.getPrimaryKey().getEntityId()),
                entityType.getPrimaryKey(), language.getPrimaryKey(), description, null, null, 0L, Session.MAX_TIME),
                EntityPermission.READ_ONLY);
    }

    private static class LocalizedEntityTypeControl extends EntityTypeControl {

        private final Map<LanguagePK, EntityTypeTranslation> translations;

        @SuppressWarnings("UnnecessaryAssignment")
        LocalizedEntityTypeControl(Language defaultLanguage, Map<LanguagePK, EntityTypeTranslation> translations) {
            this.translations = translations;
            partyControl = new PartyControl() {
                @Override
                public Language getDefaultLanguage() {
                    return defaultLanguage;
                }
            };
        }

        @Override
        public EntityTypeTranslation getEntityTypeTranslation(EntityType entityType, Language language) {
            return translations.get(language.getPrimaryKey());
        }
    }

}
