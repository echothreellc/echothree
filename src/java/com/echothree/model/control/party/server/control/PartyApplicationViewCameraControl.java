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
import com.echothree.model.control.party.common.transfer.PartyApplicationViewCameraTransfer;
import com.echothree.model.control.party.server.transfer.PartyApplicationViewCameraTransferCache;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.party.server.factory.PartyApplicationViewCameraFactory;
import com.echothree.model.data.party.server.value.PartyApplicationViewCameraValue;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATIONS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_VIEWS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTIES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_APPLICATION_VIEW_CAMERAS_APPLICATION_VIEW_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_APPLICATION_VIEW_CAMERAS_CONTEXT_ENTITY_INSTANCE_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_APPLICATION_VIEW_CAMERAS_PARTY_FK;
import static com.echothree.model.jooq.server.tables.core.ApplicationDetails.ApplicationDetails;
import static com.echothree.model.jooq.server.tables.core.Applications.Applications;
import static com.echothree.model.jooq.server.tables.core.ApplicationViewDetails.ApplicationViewDetails;
import static com.echothree.model.jooq.server.tables.core.ApplicationViews.ApplicationViews;
import static com.echothree.model.jooq.server.tables.core.EntityInstances.EntityInstances;
import static com.echothree.model.jooq.server.tables.party.Parties.Parties;
import static com.echothree.model.jooq.server.tables.party.PartyDetails.PartyDetails;
import static com.echothree.model.jooq.server.tables.party.PartyApplicationViewCameras.PartyApplicationViewCameras;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.cdi.CommandScope;
import com.echothree.util.server.control.BaseModelControl;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import java.util.Collection;
import java.util.List;
import javax.inject.Inject;
import org.jooq.Condition;

@CommandScope
public class PartyApplicationViewCameraControl
        extends BaseModelControl {

    @Inject
    PartyApplicationViewCameraFactory partyApplicationViewCameraFactory;

    @Inject
    PartyApplicationViewCameraTransferCache partyApplicationViewCameraTransferCache;

    private long contextKey(final EntityInstance contextEntityInstance) {
        return contextEntityInstance == null ? 0L : contextEntityInstance.getPrimaryKey().getEntityId();
    }

    public boolean hasActiveCamerasForUpdate(final ApplicationView applicationView) {
        // Read the current rows even if this transaction has already established a consistent-read snapshot.
        return session.getDslContext()
                .select(PartyApplicationViewCameras.PARTY_APPLICATION_VIEW_CAMERA)
                .from(PartyApplicationViewCameras)
                .where(PartyApplicationViewCameras.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                        PartyApplicationViewCameras.THRU_TIME.eq(Session.MAX_TIME))
                .limit(1)
                .forUpdate()
                .fetchOptional()
                .isPresent();
    }

    public PartyApplicationViewCamera createPartyApplicationViewCamera(final Party party, final ApplicationView applicationView,
            final EntityInstance contextEntityInstance, final long targetX, final long targetY, final long targetZ,
            final long yaw, final long pitch, final long zoom, final long panX, final long panY, final BasePK createdBy) {
        var partyApplicationViewCamera = partyApplicationViewCameraFactory.create(party, applicationView, contextEntityInstance, contextKey(contextEntityInstance),
                targetX, targetY, targetZ, yaw, pitch, zoom, panX, panY, session.getStartTime(), Session.MAX_TIME);

        sendEvent(party.getPrimaryKey(), EventTypes.MODIFY, partyApplicationViewCamera.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return partyApplicationViewCamera;
    }

    public PartyApplicationViewCamera getPartyApplicationViewCamera(final Party party, final ApplicationView applicationView,
            final EntityInstance contextEntityInstance, final EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(PartyApplicationViewCameras.fields())
                .from(PartyApplicationViewCameras)
                .where(PartyApplicationViewCameras.PARTY.eq(party.getPrimaryKey()),
                        PartyApplicationViewCameras.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                        PartyApplicationViewCameras.CONTEXT_KEY.eq(contextKey(contextEntityInstance)),
                        PartyApplicationViewCameras.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return partyApplicationViewCameraFactory.getEntityFromQuery(entityPermission, query);
    }

    private long countPartyApplicationViewCameras(final Condition condition) {
        return session.getDslContext()
                .selectCount()
                .from(PartyApplicationViewCameras)
                .where(condition, PartyApplicationViewCameras.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countPartyApplicationViewCamerasByParty(final Party party) {
        return countPartyApplicationViewCameras(PartyApplicationViewCameras.PARTY.eq(party.getPrimaryKey()));
    }

    public long countPartyApplicationViewCamerasByApplicationView(final ApplicationView applicationView) {
        return countPartyApplicationViewCameras(PartyApplicationViewCameras.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()));
    }

    public long countPartyApplicationViewCamerasByContextEntityInstance(final EntityInstance contextEntityInstance) {
        return countPartyApplicationViewCameras(PartyApplicationViewCameras.CONTEXT_ENTITY_INSTANCE.eq(contextEntityInstance.getPrimaryKey()));
    }

    private List<PartyApplicationViewCamera> getPartyApplicationViewCameras(final Condition condition,
            final EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(PartyApplicationViewCameras.fields())
                .from(PartyApplicationViewCameras);
        var activePositions = condition.and(PartyApplicationViewCameras.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(baseQuery
                    .join(Parties).onKey(PARTY_APPLICATION_VIEW_CAMERAS_PARTY_FK)
                    .join(PartyDetails).onKey(PARTIES_LAST_DETAIL_FK)
                    .join(ApplicationViews).onKey(PARTY_APPLICATION_VIEW_CAMERAS_APPLICATION_VIEW_FK)
                    .join(ApplicationViewDetails).onKey(APPLICATION_VIEWS_LAST_DETAIL_FK)
                    .join(Applications).on(Applications.APPLICATION.eq(ApplicationViewDetails.APPLICATION))
                    .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                    .leftJoin(EntityInstances).onKey(PARTY_APPLICATION_VIEW_CAMERAS_CONTEXT_ENTITY_INSTANCE_FK)
                    .where(activePositions)
                    .orderBy(PartyDetails.PARTY_NAME, ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME,
                            ApplicationViewDetails.APPLICATION_VIEW_NAME, EntityInstances.UUID),
                    PartyApplicationViewCameraFactory.class);
            case READ_WRITE -> baseQuery
                    .where(activePositions)
                    .forUpdate();
        };

        return partyApplicationViewCameraFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<PartyApplicationViewCamera> getPartyApplicationViewCamerasByParty(final Party party) {
        return getPartyApplicationViewCameras(PartyApplicationViewCameras.PARTY.eq(party.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public List<PartyApplicationViewCamera> getPartyApplicationViewCamerasByApplicationView(final ApplicationView applicationView) {
        return getPartyApplicationViewCameras(PartyApplicationViewCameras.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public List<PartyApplicationViewCamera> getPartyApplicationViewCamerasByContextEntityInstance(final EntityInstance contextEntityInstance) {
        return getPartyApplicationViewCameras(PartyApplicationViewCameras.CONTEXT_ENTITY_INSTANCE.eq(contextEntityInstance.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public PartyApplicationViewCameraValue getPartyApplicationViewCameraValue(
            final PartyApplicationViewCamera partyApplicationViewCamera) {
        return partyApplicationViewCamera.getPartyApplicationViewCameraValue().clone();
    }

    public PartyApplicationViewCameraTransfer getPartyApplicationViewCameraTransfer(final UserVisit userVisit,
            final PartyApplicationViewCamera partyApplicationViewCamera) {
        return partyApplicationViewCameraTransferCache.getPartyApplicationViewCameraTransfer(userVisit, partyApplicationViewCamera);
    }

    public List<PartyApplicationViewCameraTransfer> getPartyApplicationViewCameraTransfers(final UserVisit userVisit,
            final Collection<PartyApplicationViewCamera> partyApplicationViewCameras) {
        return partyApplicationViewCameras.stream()
                .map(partyApplicationViewCamera -> getPartyApplicationViewCameraTransfer(userVisit, partyApplicationViewCamera)).toList();
    }

    public void updatePartyApplicationViewCameraFromValue(final PartyApplicationViewCameraValue partyApplicationViewCameraValue,
            final BasePK updatedBy) {
        if(partyApplicationViewCameraValue.hasBeenModified()) {
            var partyApplicationViewCamera = partyApplicationViewCameraFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    partyApplicationViewCameraValue.getPrimaryKey());

            var thruTime = session.getStartTime();
            partyApplicationViewCamera.setThruTime(thruTime);
            partyApplicationViewCamera.store();

            var partyPK = partyApplicationViewCamera.getPartyPK();
            partyApplicationViewCamera = partyApplicationViewCameraFactory.create(partyPK, partyApplicationViewCamera.getApplicationViewPK(),
                    partyApplicationViewCamera.getContextEntityInstancePK(), partyApplicationViewCamera.getContextKey(),
                    partyApplicationViewCameraValue.getTargetX(), partyApplicationViewCameraValue.getTargetY(),
                    partyApplicationViewCameraValue.getTargetZ(), partyApplicationViewCameraValue.getYaw(),
                    partyApplicationViewCameraValue.getPitch(), partyApplicationViewCameraValue.getZoom(),
                    partyApplicationViewCameraValue.getPanX(), partyApplicationViewCameraValue.getPanY(), thruTime, Session.MAX_TIME);

            sendEvent(partyPK, EventTypes.MODIFY, partyApplicationViewCamera.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deletePartyApplicationViewCamera(final PartyApplicationViewCamera partyApplicationViewCamera, final BasePK deletedBy) {
        partyApplicationViewCamera.setThruTime(session.getStartTime());

        sendEvent(partyApplicationViewCamera.getPartyPK(), EventTypes.MODIFY, partyApplicationViewCamera.getPrimaryKey(), EventTypes.DELETE, deletedBy);
    }

    private void deletePartyApplicationViewCameras(final Condition condition, final BasePK deletedBy) {
        getPartyApplicationViewCameras(condition, EntityPermission.READ_WRITE)
                .forEach(position -> deletePartyApplicationViewCamera(position, deletedBy));
    }

    public void deletePartyApplicationViewCamerasByParty(final Party party, final BasePK deletedBy) {
        deletePartyApplicationViewCameras(PartyApplicationViewCameras.PARTY.eq(party.getPrimaryKey()), deletedBy);
    }

    public void deletePartyApplicationViewCamerasByApplicationView(final ApplicationView applicationView, final BasePK deletedBy) {
        deletePartyApplicationViewCameras(PartyApplicationViewCameras.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()), deletedBy);
    }

    public void deletePartyApplicationViewCamerasByContextEntityInstance(final EntityInstance contextEntityInstance, final BasePK deletedBy) {
        deletePartyApplicationViewCameras(PartyApplicationViewCameras.CONTEXT_ENTITY_INSTANCE.eq(contextEntityInstance.getPrimaryKey()), deletedBy);
    }

}
