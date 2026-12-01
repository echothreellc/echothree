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

import com.echothree.control.user.core.common.spec.ApplicationViewSpec;
import com.echothree.control.user.party.common.spec.PartyApplicationViewCameraSpec;
import com.echothree.model.control.core.common.exception.InvalidEntityTypeException;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.ApplicationViewLogic;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.exception.DuplicatePartyApplicationViewCameraException;
import com.echothree.model.control.party.common.exception.InvalidApplicationViewCameraContextException;
import com.echothree.model.control.party.common.exception.InvalidApplicationViewCameraZoomException;
import com.echothree.model.control.party.common.exception.UnknownPartyApplicationViewCameraException;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.party.server.factory.PartyFactory;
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
    PartyFactory partyFactory;

    @Inject
    PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    ApplicationLogic applicationLogic;

    @Inject
    ApplicationViewLogic applicationViewLogic;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    PartyLogic partyLogic;

    private Party resolveParty(final ExecutionErrorAccumulator eea, final Party defaultParty, final String partyName,
            final EntityPermission entityPermission) {
        return partyName == null ? partyFactory.getEntityFromPK(entityPermission, defaultParty.getPrimaryKey())
                : partyLogic.getPartyByName(eea, partyName, entityPermission);
    }

    public ApplicationView getApplicationView(final ExecutionErrorAccumulator eea, final ApplicationViewSpec spec,
            final EntityPermission entityPermission) {
        var application = applicationLogic.getApplicationByName(eea, spec.getApplicationName(), entityPermission);

        return application == null ? null
                : applicationViewLogic.getApplicationViewByName(eea, application, spec.getApplicationViewName(), entityPermission);
    }

    private EntityInstance resolveContext(final ExecutionErrorAccumulator eea, final ApplicationView applicationView,
            final PartyApplicationViewCameraSpec spec, final EntityPermission entityPermission) {
        var applicationViewDetail = entityPermission == EntityPermission.READ_WRITE
                ? applicationView.getActiveDetailForUpdate() : applicationView.getActiveDetail();
        var requiresContext = applicationViewDetail.getRequiresContext();
        var contextEntityRef = spec.getContextEntityRef();
        var contextUuid = spec.getContextUuid();
        var parameterCount = entityInstanceLogic.countPossibleEntitySpecs(contextEntityRef, contextUuid);
        EntityInstance contextEntityInstance = null;

        if(parameterCount != (requiresContext ? 1 : 0)) {
            handleExecutionError(InvalidApplicationViewCameraContextException.class, eea,
                    ExecutionErrors.InvalidApplicationViewCameraContext.name(), spec.getApplicationName(), spec.getApplicationViewName());
        } else if(requiresContext) {
            contextEntityInstance = entityInstanceLogic.getEntityInstance(eea, contextEntityRef, contextUuid, entityPermission);
            var contextEntityTypePK = applicationViewDetail.getContextEntityTypePK();

            if(contextEntityInstance != null && contextEntityTypePK != null
                    && !contextEntityTypePK.equals(contextEntityInstance.getEntityTypePK())) {
                var actualEntityTypeDetail = contextEntityInstance.getEntityType().getLastDetail();
                handleExecutionError(InvalidEntityTypeException.class, eea, ExecutionErrors.InvalidEntityType.name(),
                        actualEntityTypeDetail.getComponentVendor().getLastDetail().getComponentVendorName(),
                        actualEntityTypeDetail.getEntityTypeName());
                contextEntityInstance = null;
            }
        }

        return contextEntityInstance;
    }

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
        var party = resolveParty(eea, defaultParty, spec.getPartyName(), EntityPermission.READ_WRITE);
        var applicationView = getApplicationView(eea, spec, EntityPermission.READ_WRITE);

        if(!hasExecutionErrors(eea)) {
            var contextEntityInstance = resolveContext(eea, applicationView, spec, EntityPermission.READ_WRITE);

            if(!hasExecutionErrors(eea)) {
                if(partyApplicationViewCameraControl.getPartyApplicationViewCamera(party, applicationView, contextEntityInstance,
                        EntityPermission.READ_WRITE) == null) {
                    partyApplicationViewCameraControl.createPartyApplicationViewCamera(party, applicationView, contextEntityInstance,
                            targetX, targetY, targetZ, yaw, pitch, zoom, panX, panY, createdBy);
                } else {
                    handleExecutionError(DuplicatePartyApplicationViewCameraException.class, eea,
                            ExecutionErrors.DuplicatePartyApplicationViewCamera.name(), party.getLastDetail().getPartyName(),
                            spec.getApplicationName(), spec.getApplicationViewName(), contextIdentifier(spec));
                }
            }
        }
    }

    public PartyApplicationViewCamera getPartyApplicationViewCamera(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final PartyApplicationViewCameraSpec spec, final EntityPermission entityPermission, final boolean required) {
        var party = resolveParty(eea, defaultParty, spec.getPartyName(), entityPermission);
        var applicationView = getApplicationView(eea, spec, entityPermission);
        PartyApplicationViewCamera partyApplicationViewCamera = null;

        if(!hasExecutionErrors(eea)) {
            var contextEntityInstance = resolveContext(eea, applicationView, spec, entityPermission);

            if(!hasExecutionErrors(eea)) {
                partyApplicationViewCamera = partyApplicationViewCameraControl.getPartyApplicationViewCamera(party, applicationView,
                        contextEntityInstance, entityPermission);

                if(required && partyApplicationViewCamera == null) {
                    handleExecutionError(UnknownPartyApplicationViewCameraException.class, eea,
                            ExecutionErrors.UnknownPartyApplicationViewCamera.name(), party.getLastDetail().getPartyName(),
                            spec.getApplicationName(), spec.getApplicationViewName(), contextIdentifier(spec));
                }
            }
        }

        return partyApplicationViewCamera;
    }

    private String contextIdentifier(final PartyApplicationViewCameraSpec spec) {
        return spec.getContextEntityRef() != null ? spec.getContextEntityRef() : spec.getContextUuid() == null ? "" : spec.getContextUuid();
    }

}
