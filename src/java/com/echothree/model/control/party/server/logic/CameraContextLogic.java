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
import com.echothree.model.control.core.common.exception.InvalidEntityTypeException;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.exception.InvalidApplicationViewCameraContextException;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.factory.PartyFactory;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import java.util.Objects;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CameraContextLogic
        extends BaseLogic {

    @Inject
    PartyFactory partyFactory;

    @Inject
    EntityInstanceLogic entityInstanceLogic;

    @Inject
    PartyLogic partyLogic;

    public Party resolveParty(final ExecutionErrorAccumulator eea, final Party defaultParty, final String partyName,
            final EntityPermission entityPermission) {
        return partyName == null ? partyFactory.getEntityFromPK(entityPermission, defaultParty.getPrimaryKey())
                : partyLogic.getPartyByName(eea, partyName, entityPermission);
    }

    public EntityInstance resolveContext(final ExecutionErrorAccumulator eea, final ApplicationView applicationView,
            final ApplicationViewSpec spec, final String contextEntityRef, final String contextUuid,
            final EntityPermission entityPermission) {
        var applicationViewDetail = entityPermission == EntityPermission.READ_WRITE
                ? applicationView.getActiveDetailForUpdate() : applicationView.getActiveDetail();
        var requiresContext = applicationViewDetail.getRequiresContext();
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

    String contextIdentifier(final String contextEntityRef, final String contextUuid) {
        return contextEntityRef != null ? contextEntityRef : Objects.toString(contextUuid, "");
    }

}
