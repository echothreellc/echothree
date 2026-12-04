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

package com.echothree.model.control.party.server.control;

import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.data.core.common.pk.ApplicationViewPK;
import com.echothree.model.data.core.common.pk.EntityInstancePK;
import com.echothree.model.data.core.server.entity.Event;
import com.echothree.model.data.party.common.pk.PartyApplicationViewCameraPreferencePK;
import com.echothree.model.data.party.common.pk.PartyPK;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.model.data.party.server.factory.PartyApplicationViewCameraPreferenceFactory;
import com.echothree.model.data.party.server.value.PartyApplicationViewCameraPreferenceValue;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import com.echothree.util.server.persistence.valuecache.NullValueCacheImpl;
import com.echothree.util.server.persistence.valuecache.ValueCacheProvider;
import com.echothree.util.server.persistence.valuecache.ValueCacheProviderImpl;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ResourceLock("ValueCacheProvider")
public class PartyApplicationViewCameraPreferenceControlTest {

    @Test
    public void unchangedPreferencesKeepTheirVersionAndEditsUseTheSessionTime() throws Exception {
        var control = new UpdateControl();
        var value = control.getPartyApplicationViewCameraPreferenceValue(control.activePreference);
        value.setCameraLocked(false);
        control.updatePartyApplicationViewCameraPreferenceFromValue(value, control.partyPK);
        assertEquals(List.of(), control.operations);
        assertNull(control.successor);

        value.setCameraLocked(true);
        control.updatePartyApplicationViewCameraPreferenceFromValue(value, control.partyPK);

        assertEquals(List.of("close", "create", "event"), control.operations);
        assertEquals(1000L, control.activePreference.getThruTime());
        assertEquals(1000L, control.successor.getFromTime());
        assertEquals(Session.MAX_TIME, control.successor.getThruTime());
        assertTrue(control.successor.getCameraLocked());
    }

    private static Session createSession() throws ReflectiveOperationException {
        var holder = Class.forName(ValueCacheProviderImpl.class.getName() + "$ValueCacheProviderHolder");
        var field = holder.getDeclaredField("instance");
        field.setAccessible(true);
        var original = field.get(null);

        try {
            field.set(null, (ValueCacheProvider)NullValueCacheImpl::new);
            return new Session() {
                @Override
                public long getStartTime() {
                    return 1000L;
                }
            };
        } finally {
            field.set(null, original);
        }
    }

    @SuppressWarnings("UnnecessaryAssignment")
    private static class UpdateControl extends PartyApplicationViewCameraPreferenceControl {

        final PartyPK partyPK = new PartyPK(1L);
        final ApplicationViewPK applicationViewPK = new ApplicationViewPK(2L);
        final EntityInstancePK contextEntityInstancePK = new EntityInstancePK(3L);
        final PartyApplicationViewCameraPreferencePK preferencePK = new PartyApplicationViewCameraPreferencePK(4L);
        final PartyApplicationViewCameraPreferencePK successorPK = new PartyApplicationViewCameraPreferencePK(5L);
        final List<String> operations = new ArrayList<>();
        final PartyApplicationViewCameraPreference activePreference;
        PartyApplicationViewCameraPreference successor;

        UpdateControl() throws ReflectiveOperationException {
            session = createSession();
            activePreference = new PartyApplicationViewCameraPreference(new PartyApplicationViewCameraPreferenceValue(preferencePK, partyPK,
                    applicationViewPK, contextEntityInstancePK, contextEntityInstancePK.getEntityId(), false, 0L, Session.MAX_TIME), EntityPermission.READ_WRITE) {
                @Override
                public void store() {
                    assertEquals(1000L, getThruTime());
                    operations.add("close");
                }
            };
            partyApplicationViewCameraPreferenceFactory = new PartyApplicationViewCameraPreferenceFactory() {
                @Override
                public PartyApplicationViewCameraPreference getEntityFromPK(final EntityPermission permission,
                        final PartyApplicationViewCameraPreferencePK selectedPK) {
                    assertEquals(EntityPermission.READ_WRITE, permission);
                    assertEquals(preferencePK, selectedPK);
                    return activePreference;
                }

                @Override
                public PartyApplicationViewCameraPreference create(final PartyPK selectedPartyPK, final ApplicationViewPK selectedApplicationViewPK,
                        final EntityInstancePK selectedContextEntityInstancePK, final Long contextKey, final Boolean cameraLocked,
                        final Long fromTime, final Long thruTime) {
                    assertEquals(partyPK, selectedPartyPK);
                    assertEquals(applicationViewPK, selectedApplicationViewPK);
                    assertEquals(contextEntityInstancePK, selectedContextEntityInstancePK);
                    assertEquals(contextEntityInstancePK.getEntityId(), contextKey);
                    operations.add("create");
                    successor = new PartyApplicationViewCameraPreference(new PartyApplicationViewCameraPreferenceValue(successorPK, selectedPartyPK,
                            selectedApplicationViewPK, selectedContextEntityInstancePK, contextKey, cameraLocked, fromTime, thruTime), EntityPermission.READ_WRITE);
                    return successor;
                }
            };
        }

        @Override
        protected Event sendEvent(final BasePK basePK, final EventTypes eventType, final BasePK relatedBasePK,
                final EventTypes relatedEventType, final BasePK createdByBasePK) {
            assertEquals(partyPK, basePK);
            assertEquals(EventTypes.MODIFY, eventType);
            assertEquals(successorPK, relatedBasePK);
            assertEquals(EventTypes.MODIFY, relatedEventType);
            assertEquals(partyPK, createdByBasePK);
            operations.add("event");
            return null;
        }

    }

}
