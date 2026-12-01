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
import com.echothree.model.data.party.common.pk.PartyApplicationViewCameraPK;
import com.echothree.model.data.party.common.pk.PartyPK;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.party.server.factory.PartyApplicationViewCameraFactory;
import com.echothree.model.data.party.server.value.PartyApplicationViewCameraValue;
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

@ResourceLock("ValueCacheProvider")
public class PartyApplicationViewCameraControlTest {

    @Test
    public void unchangedCamerasKeepTheirVersionAndEditsUseTheSessionTime() throws Exception {
        var control = new UpdateControl();
        var value = control.getPartyApplicationViewCameraValue(control.activeCamera);
        value.setTargetX(3L);
        value.setTargetY(4L);
        value.setTargetZ(5L);
        control.updatePartyApplicationViewCameraFromValue(value, control.partyPK);
        assertEquals(List.of(), control.operations);
        assertNull(control.successor);

        value.setTargetX(Long.MIN_VALUE);
        value.setTargetZ(Long.MAX_VALUE);
        control.updatePartyApplicationViewCameraFromValue(value, control.partyPK);

        assertEquals(List.of("close", "create", "event"), control.operations);
        assertEquals(1000L, control.activeCamera.getThruTime());
        assertEquals(1000L, control.successor.getFromTime());
        assertEquals(Session.MAX_TIME, control.successor.getThruTime());
        assertEquals(Long.MIN_VALUE, control.successor.getTargetX());
        assertEquals(4L, control.successor.getTargetY());
        assertEquals(Long.MAX_VALUE, control.successor.getTargetZ());
        assertEquals(6L, control.successor.getYaw());
        assertEquals(7L, control.successor.getPitch());
        assertEquals(8L, control.successor.getZoom());
        assertEquals(9L, control.successor.getPanX());
        assertEquals(10L, control.successor.getPanY());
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
    private static class UpdateControl extends PartyApplicationViewCameraControl {

        final PartyPK partyPK = new PartyPK(1L);
        final ApplicationViewPK applicationViewPK = new ApplicationViewPK(2L);
        final EntityInstancePK contextEntityInstancePK = new EntityInstancePK(3L);
        final PartyApplicationViewCameraPK cameraPK = new PartyApplicationViewCameraPK(4L);
        final PartyApplicationViewCameraPK successorPK = new PartyApplicationViewCameraPK(5L);
        final List<String> operations = new ArrayList<>();
        final PartyApplicationViewCamera activeCamera;
        PartyApplicationViewCamera successor;

        UpdateControl() throws ReflectiveOperationException {
            session = createSession();
            activeCamera = new PartyApplicationViewCamera(new PartyApplicationViewCameraValue(cameraPK, partyPK,
                    applicationViewPK, contextEntityInstancePK, contextEntityInstancePK.getEntityId(), 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 0L, Session.MAX_TIME), EntityPermission.READ_WRITE) {
                @Override
                public void store() {
                    assertEquals(1000L, getThruTime());
                    operations.add("close");
                }
            };
            partyApplicationViewCameraFactory = new PartyApplicationViewCameraFactory() {
                @Override
                public PartyApplicationViewCamera getEntityFromPK(final EntityPermission permission,
                        final PartyApplicationViewCameraPK selectedPK) {
                    assertEquals(EntityPermission.READ_WRITE, permission);
                    assertEquals(cameraPK, selectedPK);
                    return activeCamera;
                }

                @Override
                public PartyApplicationViewCamera create(final PartyPK selectedPartyPK, final ApplicationViewPK selectedApplicationViewPK,
                        final EntityInstancePK selectedContextEntityInstancePK, final Long contextKey, final Long targetX,
                        final Long targetY, final Long targetZ, final Long yaw, final Long pitch, final Long zoom, final Long panX, final Long panY,
                        final Long fromTime, final Long thruTime) {
                    assertEquals(partyPK, selectedPartyPK);
                    assertEquals(applicationViewPK, selectedApplicationViewPK);
                    assertEquals(contextEntityInstancePK, selectedContextEntityInstancePK);
                    assertEquals(contextEntityInstancePK.getEntityId(), contextKey);
                    operations.add("create");
                    successor = new PartyApplicationViewCamera(new PartyApplicationViewCameraValue(successorPK, selectedPartyPK,
                            selectedApplicationViewPK, selectedContextEntityInstancePK, contextKey, targetX, targetY, targetZ, yaw, pitch, zoom, panX, panY, fromTime, thruTime), EntityPermission.READ_WRITE);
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
