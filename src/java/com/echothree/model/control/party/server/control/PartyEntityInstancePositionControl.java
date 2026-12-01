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
import com.echothree.model.control.party.common.transfer.PartyEntityInstancePositionTransfer;
import com.echothree.model.control.party.server.transfer.PartyEntityInstancePositionTransferCache;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import com.echothree.model.data.party.server.factory.PartyEntityInstancePositionFactory;
import com.echothree.model.data.party.server.value.PartyEntityInstancePositionValue;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATIONS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTIES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_ENTITY_INSTANCE_POSITIONS_APPLICATION_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_ENTITY_INSTANCE_POSITIONS_ENTITY_INSTANCE_FK;
import static com.echothree.model.jooq.server.keys.party.PartyForeignKeys.PARTY_ENTITY_INSTANCE_POSITIONS_PARTY_FK;
import static com.echothree.model.jooq.server.tables.core.ApplicationDetails.ApplicationDetails;
import static com.echothree.model.jooq.server.tables.core.Applications.Applications;
import static com.echothree.model.jooq.server.tables.core.EntityInstances.EntityInstances;
import static com.echothree.model.jooq.server.tables.party.Parties.Parties;
import static com.echothree.model.jooq.server.tables.party.PartyDetails.PartyDetails;
import static com.echothree.model.jooq.server.tables.party.PartyEntityInstancePositions.PartyEntityInstancePositions;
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
public class PartyEntityInstancePositionControl
        extends BaseModelControl {

    @Inject
    PartyEntityInstancePositionFactory partyEntityInstancePositionFactory;

    @Inject
    PartyEntityInstancePositionTransferCache partyEntityInstancePositionTransferCache;

    public PartyEntityInstancePosition createPartyEntityInstancePosition(final Party party, final Application application,
            final EntityInstance entityInstance, final long x, final long y, final long z, final BasePK createdBy) {
        var partyEntityInstancePosition = partyEntityInstancePositionFactory.create(party, application, entityInstance,
                x, y, z, session.getStartTime(), Session.MAX_TIME);

        sendEvent(party.getPrimaryKey(), EventTypes.MODIFY, partyEntityInstancePosition.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return partyEntityInstancePosition;
    }

    public PartyEntityInstancePosition getPartyEntityInstancePosition(final Party party, final Application application,
            final EntityInstance entityInstance, final EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(PartyEntityInstancePositions.fields())
                .from(PartyEntityInstancePositions)
                .where(PartyEntityInstancePositions.PARTY.eq(party.getPrimaryKey()),
                        PartyEntityInstancePositions.APPLICATION.eq(application.getPrimaryKey()),
                        PartyEntityInstancePositions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey()),
                        PartyEntityInstancePositions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return partyEntityInstancePositionFactory.getEntityFromQuery(entityPermission, query);
    }

    private long countPartyEntityInstancePositions(final Condition condition) {
        return session.getDslContext()
                .selectCount()
                .from(PartyEntityInstancePositions)
                .where(condition, PartyEntityInstancePositions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countPartyEntityInstancePositionsByParty(final Party party) {
        return countPartyEntityInstancePositions(PartyEntityInstancePositions.PARTY.eq(party.getPrimaryKey()));
    }

    public long countPartyEntityInstancePositionsByApplication(final Application application) {
        return countPartyEntityInstancePositions(PartyEntityInstancePositions.APPLICATION.eq(application.getPrimaryKey()));
    }

    public long countPartyEntityInstancePositionsByEntityInstance(final EntityInstance entityInstance) {
        return countPartyEntityInstancePositions(PartyEntityInstancePositions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey()));
    }

    private List<PartyEntityInstancePosition> getPartyEntityInstancePositions(final Condition condition,
            final EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(PartyEntityInstancePositions.fields())
                .from(PartyEntityInstancePositions);
        var activePositions = condition.and(PartyEntityInstancePositions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(baseQuery
                    .join(Parties).onKey(PARTY_ENTITY_INSTANCE_POSITIONS_PARTY_FK)
                    .join(PartyDetails).onKey(PARTIES_LAST_DETAIL_FK)
                    .join(Applications).onKey(PARTY_ENTITY_INSTANCE_POSITIONS_APPLICATION_FK)
                    .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                    .join(EntityInstances).onKey(PARTY_ENTITY_INSTANCE_POSITIONS_ENTITY_INSTANCE_FK)
                    .where(activePositions)
                    .orderBy(PartyDetails.PARTY_NAME, ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME, EntityInstances.UUID),
                    PartyEntityInstancePositionFactory.class);
            case READ_WRITE -> baseQuery
                    .where(activePositions)
                    .forUpdate();
        };

        return partyEntityInstancePositionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<PartyEntityInstancePosition> getPartyEntityInstancePositionsByParty(final Party party) {
        return getPartyEntityInstancePositions(PartyEntityInstancePositions.PARTY.eq(party.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public List<PartyEntityInstancePosition> getPartyEntityInstancePositionsByApplication(final Application application) {
        return getPartyEntityInstancePositions(PartyEntityInstancePositions.APPLICATION.eq(application.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public List<PartyEntityInstancePosition> getPartyEntityInstancePositionsByEntityInstance(final EntityInstance entityInstance) {
        return getPartyEntityInstancePositions(PartyEntityInstancePositions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey()), EntityPermission.READ_ONLY);
    }

    public PartyEntityInstancePositionValue getPartyEntityInstancePositionValue(
            final PartyEntityInstancePosition partyEntityInstancePosition) {
        return partyEntityInstancePosition.getPartyEntityInstancePositionValue().clone();
    }

    public PartyEntityInstancePositionTransfer getPartyEntityInstancePositionTransfer(final UserVisit userVisit,
            final PartyEntityInstancePosition partyEntityInstancePosition) {
        return partyEntityInstancePositionTransferCache.getPartyEntityInstancePositionTransfer(userVisit, partyEntityInstancePosition);
    }

    public List<PartyEntityInstancePositionTransfer> getPartyEntityInstancePositionTransfers(final UserVisit userVisit,
            final Collection<PartyEntityInstancePosition> partyEntityInstancePositions) {
        return partyEntityInstancePositions.stream()
                .map(partyEntityInstancePosition -> getPartyEntityInstancePositionTransfer(userVisit, partyEntityInstancePosition)).toList();
    }

    public void updatePartyEntityInstancePositionFromValue(final PartyEntityInstancePositionValue partyEntityInstancePositionValue,
            final BasePK updatedBy) {
        if(partyEntityInstancePositionValue.hasBeenModified()) {
            var partyEntityInstancePosition = partyEntityInstancePositionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    partyEntityInstancePositionValue.getPrimaryKey());

            var thruTime = session.getStartTime();
            partyEntityInstancePosition.setThruTime(thruTime);
            partyEntityInstancePosition.store();

            var partyPK = partyEntityInstancePosition.getPartyPK();
            partyEntityInstancePosition = partyEntityInstancePositionFactory.create(partyPK, partyEntityInstancePosition.getApplicationPK(),
                    partyEntityInstancePosition.getEntityInstancePK(), partyEntityInstancePositionValue.getX(),
                    partyEntityInstancePositionValue.getY(), partyEntityInstancePositionValue.getZ(), thruTime, Session.MAX_TIME);

            sendEvent(partyPK, EventTypes.MODIFY, partyEntityInstancePosition.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deletePartyEntityInstancePosition(final PartyEntityInstancePosition partyEntityInstancePosition, final BasePK deletedBy) {
        partyEntityInstancePosition.setThruTime(session.getStartTime());

        sendEvent(partyEntityInstancePosition.getPartyPK(), EventTypes.MODIFY, partyEntityInstancePosition.getPrimaryKey(), EventTypes.DELETE, deletedBy);
    }

    private void deletePartyEntityInstancePositions(final Condition condition, final BasePK deletedBy) {
        getPartyEntityInstancePositions(condition, EntityPermission.READ_WRITE)
                .forEach(position -> deletePartyEntityInstancePosition(position, deletedBy));
    }

    public void deletePartyEntityInstancePositionsByParty(final Party party, final BasePK deletedBy) {
        deletePartyEntityInstancePositions(PartyEntityInstancePositions.PARTY.eq(party.getPrimaryKey()), deletedBy);
    }

    public void deletePartyEntityInstancePositionsByApplication(final Application application, final BasePK deletedBy) {
        deletePartyEntityInstancePositions(PartyEntityInstancePositions.APPLICATION.eq(application.getPrimaryKey()), deletedBy);
    }

    public void deletePartyEntityInstancePositionsByEntityInstance(final EntityInstance entityInstance, final BasePK deletedBy) {
        deletePartyEntityInstancePositions(PartyEntityInstancePositions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey()), deletedBy);
    }

}
