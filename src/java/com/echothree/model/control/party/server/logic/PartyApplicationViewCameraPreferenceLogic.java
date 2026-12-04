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

import com.echothree.control.user.party.common.spec.PartyApplicationViewCameraPreferenceSpec;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.party.common.exception.DuplicatePartyApplicationViewCameraPreferenceException;
import com.echothree.model.control.party.common.exception.UnknownPartyApplicationViewCameraPreferenceException;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraPreferenceControl;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PartyApplicationViewCameraPreferenceLogic
        extends BaseLogic {

    @Inject
    PartyApplicationViewCameraPreferenceControl partyApplicationViewCameraPreferenceControl;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    @Inject
    CameraContextLogic cameraContextLogic;

    public void createPartyApplicationViewCameraPreference(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final PartyApplicationViewCameraPreferenceSpec spec, final boolean cameraLocked, final BasePK createdBy) {
        var party = cameraContextLogic.resolveParty(eea, defaultParty, spec.getPartyName(), EntityPermission.READ_WRITE);
        var applicationView = applicationViewLogic.getApplicationView(eea, spec, EntityPermission.READ_WRITE);

        if(!hasExecutionErrors(eea)) {
            var contextEntityInstance = cameraContextLogic.resolveContext(eea, applicationView, spec, spec.getEntityRef(),
                    spec.getUuid(), EntityPermission.READ_WRITE);

            if(!hasExecutionErrors(eea)) {
                if(partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreference(party, applicationView, contextEntityInstance,
                        EntityPermission.READ_WRITE) == null) {
                    partyApplicationViewCameraPreferenceControl.createPartyApplicationViewCameraPreference(party, applicationView, contextEntityInstance,
                            cameraLocked, createdBy);
                } else {
                    handleExecutionError(DuplicatePartyApplicationViewCameraPreferenceException.class, eea,
                            ExecutionErrors.DuplicatePartyApplicationViewCameraPreference.name(), party.getLastDetail().getPartyName(),
                            spec.getApplicationName(), spec.getApplicationViewName(),
                            cameraContextLogic.contextIdentifier(spec.getEntityRef(), spec.getUuid()));
                }
            }
        }
    }

    public PartyApplicationViewCameraPreference getPartyApplicationViewCameraPreference(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final PartyApplicationViewCameraPreferenceSpec spec, final EntityPermission entityPermission, final boolean required) {
        var party = cameraContextLogic.resolveParty(eea, defaultParty, spec.getPartyName(), entityPermission);
        var applicationView = applicationViewLogic.getApplicationView(eea, spec, entityPermission);
        PartyApplicationViewCameraPreference partyApplicationViewCameraPreference = null;

        if(!hasExecutionErrors(eea)) {
            var contextEntityInstance = cameraContextLogic.resolveContext(eea, applicationView, spec, spec.getEntityRef(),
                    spec.getUuid(), entityPermission);

            if(!hasExecutionErrors(eea)) {
                partyApplicationViewCameraPreference = partyApplicationViewCameraPreferenceControl.getPartyApplicationViewCameraPreference(party, applicationView,
                        contextEntityInstance, entityPermission);

                if(required && partyApplicationViewCameraPreference == null) {
                    handleExecutionError(UnknownPartyApplicationViewCameraPreferenceException.class, eea,
                            ExecutionErrors.UnknownPartyApplicationViewCameraPreference.name(), party.getLastDetail().getPartyName(),
                            spec.getApplicationName(), spec.getApplicationViewName(),
                            cameraContextLogic.contextIdentifier(spec.getEntityRef(), spec.getUuid()));
                }
            }
        }

        return partyApplicationViewCameraPreference;
    }

}
