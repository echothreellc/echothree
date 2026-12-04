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

import com.echothree.control.user.party.common.spec.PartyApplicationViewCameraSpec;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.party.common.exception.DuplicatePartyApplicationViewCameraException;
import com.echothree.model.control.party.common.exception.InvalidApplicationViewCameraZoomException;
import com.echothree.model.control.party.common.exception.UnknownPartyApplicationViewCameraException;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PartyApplicationViewCameraLogic
        extends BaseLogic {

    @Inject
    PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    @Inject
    CameraContextLogic cameraContextLogic;

    public void checkZoom(final ExecutionErrorAccumulator eea, final long zoom) {
        if(zoom <= 0) {
            handleExecutionError(InvalidApplicationViewCameraZoomException.class, eea,
                    ExecutionErrors.InvalidApplicationViewCameraZoom.name(), Long.toString(zoom));
        }
    }

    public void createPartyApplicationViewCamera(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final PartyApplicationViewCameraSpec spec, final long targetX, final long targetY, final long targetZ, final long yaw,
            final long pitch, final long zoom, final long panX, final long panY, final BasePK createdBy) {
        checkZoom(eea, zoom);
        var party = cameraContextLogic.resolveParty(eea, defaultParty, spec.getPartyName(), EntityPermission.READ_WRITE);
        var applicationView = applicationViewLogic.getApplicationView(eea, spec, EntityPermission.READ_WRITE);

        if(!hasExecutionErrors(eea)) {
            var contextEntityInstance = cameraContextLogic.resolveContext(eea, applicationView, spec, spec.getContextEntityRef(),
                    spec.getContextUuid(), EntityPermission.READ_WRITE);

            if(!hasExecutionErrors(eea)) {
                if(partyApplicationViewCameraControl.getPartyApplicationViewCamera(party, applicationView, contextEntityInstance,
                        EntityPermission.READ_WRITE) == null) {
                    partyApplicationViewCameraControl.createPartyApplicationViewCamera(party, applicationView, contextEntityInstance,
                            targetX, targetY, targetZ, yaw, pitch, zoom, panX, panY, createdBy);
                } else {
                    handleExecutionError(DuplicatePartyApplicationViewCameraException.class, eea,
                            ExecutionErrors.DuplicatePartyApplicationViewCamera.name(), party.getLastDetail().getPartyName(),
                            spec.getApplicationName(), spec.getApplicationViewName(),
                            cameraContextLogic.contextIdentifier(spec.getContextEntityRef(), spec.getContextUuid()));
                }
            }
        }
    }

    public PartyApplicationViewCamera getPartyApplicationViewCamera(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final PartyApplicationViewCameraSpec spec, final EntityPermission entityPermission, final boolean required) {
        var party = cameraContextLogic.resolveParty(eea, defaultParty, spec.getPartyName(), entityPermission);
        var applicationView = applicationViewLogic.getApplicationView(eea, spec, entityPermission);
        PartyApplicationViewCamera partyApplicationViewCamera = null;

        if(!hasExecutionErrors(eea)) {
            var contextEntityInstance = cameraContextLogic.resolveContext(eea, applicationView, spec, spec.getContextEntityRef(),
                    spec.getContextUuid(), entityPermission);

            if(!hasExecutionErrors(eea)) {
                partyApplicationViewCamera = partyApplicationViewCameraControl.getPartyApplicationViewCamera(party, applicationView,
                        contextEntityInstance, entityPermission);

                if(required && partyApplicationViewCamera == null) {
                    handleExecutionError(UnknownPartyApplicationViewCameraException.class, eea,
                            ExecutionErrors.UnknownPartyApplicationViewCamera.name(), party.getLastDetail().getPartyName(),
                            spec.getApplicationName(), spec.getApplicationViewName(),
                            cameraContextLogic.contextIdentifier(spec.getContextEntityRef(), spec.getContextUuid()));
                }
            }
        }

        return partyApplicationViewCamera;
    }

}
