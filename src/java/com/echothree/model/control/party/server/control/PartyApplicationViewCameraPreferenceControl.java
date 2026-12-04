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
import com.echothree.model.control.party.common.transfer.PartyApplicationViewCameraPreferenceTransfer;
import com.echothree.model.control.party.server.transfer.PartyApplicationViewCameraPreferenceTransferCache;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.model.data.party.server.factory.PartyApplicationViewCameraPreferenceFactory;
import com.echothree.model.data.party.server.value.PartyApplicationViewCameraPreferenceValue;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATIONS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_VIEWS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTIES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_APPLICATION_VIEW_CAMERA_PREFERENCES_APPLICATION_VIEW_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_APPLICATION_VIEW_CAMERA_PREFERENCES_CONTEXT_ENTITY_INSTANCE_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_APPLICATION_VIEW_CAMERA_PREFERENCES_PARTY_FK;
import static com.echothree.model.jooq.server.tables.core.ApplicationDetails.ApplicationDetails;
import static com.echothree.model.jooq.server.tables.core.Applications.Applications;
import static com.echothree.model.jooq.server.tables.core.ApplicationViewDetails.ApplicationViewDetails;
import static com.echothree.model.jooq.server.tables.core.ApplicationViews.ApplicationViews;
import static com.echothree.model.jooq.server.tables.core.EntityInstances.EntityInstances;
import static com.echothree.model.jooq.server.tables.party.Parties.Parties;
import static com.echothree.model.jooq.server.tables.party.PartyDetails.PartyDetails;
import static com.echothree.model.jooq.server.tables.party.PartyApplicationViewCameraPreferences.PartyApplicationViewCameraPreferences;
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
public class PartyApplicationViewCameraPreferenceControl
        extends BaseModelControl {

    @Inject
    PartyApplicationViewCameraPreferenceFactory partyApplicationViewCameraPreferenceFactory;

    @Inject
    PartyApplicationViewCameraPreferenceTransferCache partyApplicationViewCameraPreferenceTransferCache;

    public boolean hasActivePreferencesForUpdate(final ApplicationView applicationView) {
        // Read the current rows even if this transaction has already established a consistent-read snapshot.
        return session.getDslContext()
                .select(PartyApplicationViewCameraPreferences.PARTY_APPLICATION_VIEW_CAMERA_PREFERENCE)
                .from(PartyApplicationViewCameraPreferences)
                .where(PartyApplicationViewCameraPreferences.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                        PartyApplicationViewCameraPreferences.THRU_TIME.eq(Session.MAX_TIME))
                .limit(1)
                .forUpdate()
                .fetchOptional()
                .isPresent();
    }

    public PartyApplicationViewCameraPreference createPartyApplicationViewCameraPreference(final Party party, final ApplicationView applicationView,
            final EntityInstance contextEntityInstance, final boolean cameraLocked, final BasePK createdBy) {
        var partyApplicationViewCameraPreference = partyApplicationViewCameraPreferenceFactory.create(party, applicationView, contextEntityInstance,
                CameraContextKey.from(contextEntityInstance), cameraLocked, session.getStartTime(), Session.MAX_TIME);

        sendEvent(party.getPrimaryKey(), EventTypes.MODIFY, partyApplicationViewCameraPreference.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return partyApplicationViewCameraPreference;
    }

    public PartyApplicationViewCameraPreference getPartyApplicationViewCameraPreference(final Party party, final ApplicationView applicationView,
            final EntityInstance contextEntityInstance, final EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(PartyApplicationViewCameraPreferences.fields())
                .from(PartyApplicationViewCameraPreferences)
                .where(PartyApplicationViewCameraPreferences.PARTY.eq(party.getPrimaryKey()),
                        PartyApplicationViewCameraPreferences.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                        PartyApplicationViewCameraPreferences.CONTEXT_KEY.eq(CameraContextKey.from(contextEntityInstance)),
                        PartyApplicationViewCameraPreferences.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return partyApplicationViewCameraPreferenceFactory.getEntityFromQuery(entityPermission, query);
    }

    private long countPartyApplicationViewCameraPreferences(final Condition condition) {
        return session.getDslContext()
                .selectCount()
                .from(PartyApplicationViewCameraPreferences)
                .where(condition, PartyApplicationViewCameraPreferences.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countPartyApplicationViewCameraPreferencesByParty(final Party party) {
        return countPartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.PARTY.eq(party.getPrimaryKey()));
    }

    public long countPartyApplicationViewCameraPreferencesByApplicationView(final ApplicationView applicationView) {
        return countPartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()));
    }

    public long countPartyApplicationViewCameraPreferencesByContextEntityInstance(final EntityInstance contextEntityInstance) {
        return countPartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.CONTEXT_ENTITY_INSTANCE.eq(contextEntityInstance.getPrimaryKey()));
    }

    private List<PartyApplicationViewCameraPreference> getPartyApplicationViewCameraPreferences(final Condition condition,
            final EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(PartyApplicationViewCameraPreferences.fields())
                .from(PartyApplicationViewCameraPreferences);
        var activePreferences = condition.and(PartyApplicationViewCameraPreferences.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(baseQuery
                    .join(Parties).onKey(PARTY_APPLICATION_VIEW_CAMERA_PREFERENCES_PARTY_FK)
                    .join(PartyDetails).onKey(PARTIES_LAST_DETAIL_FK)
                    .join(ApplicationViews).onKey(PARTY_APPLICATION_VIEW_CAMERA_PREFERENCES_APPLICATION_VIEW_FK)
                    .join(ApplicationViewDetails).onKey(APPLICATION_VIEWS_LAST_DETAIL_FK)
                    .join(Applications).on(Applications.APPLICATION.eq(ApplicationViewDetails.APPLICATION))
                    .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                    .leftJoin(EntityInstances).onKey(PARTY_APPLICATION_VIEW_CAMERA_PREFERENCES_CONTEXT_ENTITY_INSTANCE_FK)
                    .where(activePreferences)
                    .orderBy(PartyDetails.PARTY_NAME, ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME,
                            ApplicationViewDetails.APPLICATION_VIEW_NAME, EntityInstances.UUID),
                    PartyApplicationViewCameraPreferenceFactory.class);
            case READ_WRITE -> baseQuery
                    .where(activePreferences)
                    .forUpdate();
        };

        return partyApplicationViewCameraPreferenceFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<PartyApplicationViewCameraPreference> getPartyApplicationViewCameraPreferencesByParty(final Party party) {
        return getPartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.PARTY.eq(party.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public List<PartyApplicationViewCameraPreference> getPartyApplicationViewCameraPreferencesByApplicationView(final ApplicationView applicationView) {
        return getPartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public List<PartyApplicationViewCameraPreference> getPartyApplicationViewCameraPreferencesByContextEntityInstance(final EntityInstance contextEntityInstance) {
        return getPartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.CONTEXT_ENTITY_INSTANCE.eq(contextEntityInstance.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public PartyApplicationViewCameraPreferenceValue getPartyApplicationViewCameraPreferenceValue(
            final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference) {
        return partyApplicationViewCameraPreference.getPartyApplicationViewCameraPreferenceValue().clone();
    }

    public PartyApplicationViewCameraPreferenceTransfer getPartyApplicationViewCameraPreferenceTransfer(final UserVisit userVisit,
            final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference) {
        return partyApplicationViewCameraPreferenceTransferCache.getPartyApplicationViewCameraPreferenceTransfer(userVisit, partyApplicationViewCameraPreference);
    }

    public List<PartyApplicationViewCameraPreferenceTransfer> getPartyApplicationViewCameraPreferenceTransfers(final UserVisit userVisit,
            final Collection<PartyApplicationViewCameraPreference> partyApplicationViewCameraPreferences) {
        return partyApplicationViewCameraPreferences.stream()
                .map(partyApplicationViewCameraPreference -> getPartyApplicationViewCameraPreferenceTransfer(userVisit, partyApplicationViewCameraPreference)).toList();
    }

    public void updatePartyApplicationViewCameraPreferenceFromValue(final PartyApplicationViewCameraPreferenceValue partyApplicationViewCameraPreferenceValue,
            final BasePK updatedBy) {
        if(partyApplicationViewCameraPreferenceValue.hasBeenModified()) {
            var partyApplicationViewCameraPreference = partyApplicationViewCameraPreferenceFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    partyApplicationViewCameraPreferenceValue.getPrimaryKey());

            var thruTime = session.getStartTime();
            partyApplicationViewCameraPreference.setThruTime(thruTime);
            partyApplicationViewCameraPreference.store();

            var partyPK = partyApplicationViewCameraPreference.getPartyPK();
            partyApplicationViewCameraPreference = partyApplicationViewCameraPreferenceFactory.create(partyPK, partyApplicationViewCameraPreference.getApplicationViewPK(),
                    partyApplicationViewCameraPreference.getContextEntityInstancePK(), partyApplicationViewCameraPreference.getContextKey(),
                    partyApplicationViewCameraPreferenceValue.getCameraLocked(), thruTime, Session.MAX_TIME);

            sendEvent(partyPK, EventTypes.MODIFY, partyApplicationViewCameraPreference.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deletePartyApplicationViewCameraPreference(final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference, final BasePK deletedBy) {
        partyApplicationViewCameraPreference.setThruTime(session.getStartTime());

        sendEvent(partyApplicationViewCameraPreference.getPartyPK(), EventTypes.MODIFY, partyApplicationViewCameraPreference.getPrimaryKey(), EventTypes.DELETE, deletedBy);
    }

    private void deletePartyApplicationViewCameraPreferences(final Condition condition, final BasePK deletedBy) {
        getPartyApplicationViewCameraPreferences(condition, EntityPermission.READ_WRITE)
                .forEach(preference -> deletePartyApplicationViewCameraPreference(preference, deletedBy));
    }

    public void deletePartyApplicationViewCameraPreferencesByParty(final Party party, final BasePK deletedBy) {
        deletePartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.PARTY.eq(party.getPrimaryKey()), deletedBy);
    }

    public void deletePartyApplicationViewCameraPreferencesByApplicationView(final ApplicationView applicationView, final BasePK deletedBy) {
        deletePartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()), deletedBy);
    }

    public void deletePartyApplicationViewCameraPreferencesByContextEntityInstance(final EntityInstance contextEntityInstance, final BasePK deletedBy) {
        deletePartyApplicationViewCameraPreferences(PartyApplicationViewCameraPreferences.CONTEXT_ENTITY_INSTANCE.eq(contextEntityInstance.getPrimaryKey()), deletedBy);
    }

}
