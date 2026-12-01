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

package com.echothree.model.control.party.server.logic;

import com.echothree.control.user.party.common.spec.PartyEntityInstancePositionSpec;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.exception.DuplicatePartyEntityInstancePositionException;
import com.echothree.model.control.party.common.exception.UnknownPartyEntityInstancePositionException;
import com.echothree.model.control.party.server.control.PartyEntityInstancePositionControl;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PartyEntityInstancePositionLogic
        extends BaseLogic {

    @Inject
    PartyEntityInstancePositionControl partyEntityInstancePositionControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    PartyLogic partyLogic;

    private Party resolveParty(final ExecutionErrorAccumulator eea, final Party defaultParty, final String partyName) {
        return partyName == null ? defaultParty : partyLogic.getPartyByName(eea, partyName);
    }

    public void createPartyEntityInstancePosition(final ExecutionErrorAccumulator eea,
            final Party defaultParty, final PartyEntityInstancePositionSpec spec, final long x, final long y, final long z,
            final BasePK createdBy) {
        var party = resolveParty(eea, defaultParty, spec.getPartyName());
        var application = applicationLogic.getApplicationByName(eea, spec.getApplicationName());
        var entityInstance = entityInstanceLogic.getEntityInstance(eea, spec);

        if(!hasExecutionErrors(eea)) {
            if(partyEntityInstancePositionControl.getPartyEntityInstancePosition(party, application, entityInstance,
                    EntityPermission.READ_WRITE) == null) {
                partyEntityInstancePositionControl.createPartyEntityInstancePosition(
                        party, application, entityInstance, x, y, z, createdBy);
            } else {
                handleExecutionError(DuplicatePartyEntityInstancePositionException.class, eea,
                        ExecutionErrors.DuplicatePartyEntityInstancePosition.name(), party.getLastDetail().getPartyName(),
                        spec.getApplicationName(), spec.getEntityRef() == null ? spec.getUuid() : spec.getEntityRef());
            }
        }
    }

    public PartyEntityInstancePosition getPartyEntityInstancePosition(final ExecutionErrorAccumulator eea,
            final Party defaultParty, final PartyEntityInstancePositionSpec spec, final EntityPermission entityPermission) {
        var party = resolveParty(eea, defaultParty, spec.getPartyName());
        var application = applicationLogic.getApplicationByName(eea, spec.getApplicationName());
        var entityInstance = entityInstanceLogic.getEntityInstance(eea, spec);
        PartyEntityInstancePosition partyEntityInstancePosition = null;

        if(!hasExecutionErrors(eea)) {
            partyEntityInstancePosition = partyEntityInstancePositionControl.getPartyEntityInstancePosition(
                    party, application, entityInstance, entityPermission);

            if(partyEntityInstancePosition == null) {
                handleExecutionError(UnknownPartyEntityInstancePositionException.class, eea,
                        ExecutionErrors.UnknownPartyEntityInstancePosition.name(), party.getLastDetail().getPartyName(),
                        spec.getApplicationName(), spec.getEntityRef() == null ? spec.getUuid() : spec.getEntityRef());
            }
        }

        return partyEntityInstancePosition;
    }

}
