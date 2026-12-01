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

package com.echothree.model.control.party.server.transfer;

import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.transfer.BaseCoreTransferCache;
import com.echothree.model.control.party.common.transfer.PartyEntityInstancePositionTransfer;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class PartyEntityInstancePositionTransferCache
        extends BaseCoreTransferCache<PartyEntityInstancePosition, PartyEntityInstancePositionTransfer> {

    @Inject
    ApplicationControl applicationControl;

    @Inject
    PartyControl partyControl;

    /** Creates a new instance of PartyEntityInstancePositionTransferCache */
    protected PartyEntityInstancePositionTransferCache() {
        super();
    }

    public PartyEntityInstancePositionTransfer getPartyEntityInstancePositionTransfer(final UserVisit userVisit,
            final PartyEntityInstancePosition partyEntityInstancePosition) {
        var partyEntityInstancePositionTransfer = get(partyEntityInstancePosition);

        if(partyEntityInstancePositionTransfer == null) {
            var party = partyControl.getPartyTransfer(userVisit, partyEntityInstancePosition.getParty());
            var application = applicationControl.getApplicationTransfer(userVisit, partyEntityInstancePosition.getApplication());
            var entityInstance = entityInstanceControl.getEntityInstanceTransfer(userVisit, partyEntityInstancePosition.getEntityInstance(),
                    false, false, false, false);
            var x = partyEntityInstancePosition.getX();
            var y = partyEntityInstancePosition.getY();
            var z = partyEntityInstancePosition.getZ();

            partyEntityInstancePositionTransfer = new PartyEntityInstancePositionTransfer(party, application, entityInstance, x, y, z);
            put(userVisit, partyEntityInstancePosition, partyEntityInstancePositionTransfer);
        }

        return partyEntityInstancePositionTransfer;
    }

}
