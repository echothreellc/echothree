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
import com.echothree.model.control.party.common.transfer.PartyApplicationViewCameraPreferenceTransfer;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class PartyApplicationViewCameraPreferenceTransferCache
        extends BaseCoreTransferCache<PartyApplicationViewCameraPreference, PartyApplicationViewCameraPreferenceTransfer> {

    @Inject
    ApplicationControl applicationControl;

    @Inject
    PartyControl partyControl;

    /** Creates a new instance of PartyApplicationViewCameraPreferenceTransferCache */
    protected PartyApplicationViewCameraPreferenceTransferCache() {
        super();
    }

    public PartyApplicationViewCameraPreferenceTransfer getPartyApplicationViewCameraPreferenceTransfer(final UserVisit userVisit,
            final PartyApplicationViewCameraPreference partyApplicationViewCameraPreference) {
        var partyApplicationViewCameraPreferenceTransfer = get(partyApplicationViewCameraPreference);

        if(partyApplicationViewCameraPreferenceTransfer == null) {
            var party = partyControl.getPartyTransfer(userVisit, partyApplicationViewCameraPreference.getParty());
            var applicationView = applicationControl.getApplicationViewTransfer(userVisit, partyApplicationViewCameraPreference.getApplicationView());
            var contextEntityInstance = partyApplicationViewCameraPreference.getContextEntityInstance();
            var contextTransfer = contextEntityInstance == null ? null : entityInstanceControl.getEntityInstanceTransfer(
                    userVisit, contextEntityInstance, false, false, false, false);

            partyApplicationViewCameraPreferenceTransfer = new PartyApplicationViewCameraPreferenceTransfer(party, applicationView, contextTransfer,
                    partyApplicationViewCameraPreference.getCameraLocked());
            put(userVisit, partyApplicationViewCameraPreference, partyApplicationViewCameraPreferenceTransfer);
        }

        return partyApplicationViewCameraPreferenceTransfer;
    }

}
