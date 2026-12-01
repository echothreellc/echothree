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
import com.echothree.model.control.party.common.transfer.PartyApplicationViewCameraTransfer;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class PartyApplicationViewCameraTransferCache
        extends BaseCoreTransferCache<PartyApplicationViewCamera, PartyApplicationViewCameraTransfer> {

    @Inject
    ApplicationControl applicationControl;

    @Inject
    PartyControl partyControl;

    /** Creates a new instance of PartyApplicationViewCameraTransferCache */
    protected PartyApplicationViewCameraTransferCache() {
        super();
    }

    public PartyApplicationViewCameraTransfer getPartyApplicationViewCameraTransfer(final UserVisit userVisit,
            final PartyApplicationViewCamera partyApplicationViewCamera) {
        var partyApplicationViewCameraTransfer = get(partyApplicationViewCamera);

        if(partyApplicationViewCameraTransfer == null) {
            var party = partyControl.getPartyTransfer(userVisit, partyApplicationViewCamera.getParty());
            var applicationView = applicationControl.getApplicationViewTransfer(userVisit, partyApplicationViewCamera.getApplicationView());
            var contextEntityInstance = partyApplicationViewCamera.getContextEntityInstance();
            var contextTransfer = contextEntityInstance == null ? null : entityInstanceControl.getEntityInstanceTransfer(
                    userVisit, contextEntityInstance, false, false, false, false);

            partyApplicationViewCameraTransfer = new PartyApplicationViewCameraTransfer(party, applicationView, contextTransfer,
                    partyApplicationViewCamera.getTargetX(), partyApplicationViewCamera.getTargetY(), partyApplicationViewCamera.getTargetZ(),
                    partyApplicationViewCamera.getYaw(), partyApplicationViewCamera.getPitch(), partyApplicationViewCamera.getZoom(),
                    partyApplicationViewCamera.getPanX(), partyApplicationViewCamera.getPanY());
            put(userVisit, partyApplicationViewCamera, partyApplicationViewCameraTransfer);
        }

        return partyApplicationViewCameraTransfer;
    }

}
