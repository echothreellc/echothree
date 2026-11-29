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

import com.echothree.model.control.core.server.logic.EntityTypeLogic;
import com.echothree.model.control.party.common.exception.DuplicatePartyEntityTypeException;
import com.echothree.model.control.party.common.exception.InvalidPartyTypeException;
import com.echothree.model.control.party.common.exception.UnknownPartyEntityTypeException;
import com.echothree.model.control.party.common.exception.UnknownPartyNameException;
import com.echothree.model.control.party.server.control.PartyEntityTypeControl;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyEntityType;
import com.echothree.model.data.party.server.value.PartyEntityTypeValue;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PartyEntityTypeLogic
        extends BaseLogic {

    @Inject
    PartyEntityTypeControl partyEntityTypeControl;

    @Inject
    EntityTypeLogic entityTypeLogic;

    @Inject
    PartyLogic partyLogic;

    private Party resolveParty(final ExecutionErrorAccumulator eea, final Party defaultParty, final String partyName) {
        var party = partyName == null ? defaultParty : partyLogic.getPartyByName(eea, partyName);

        if(partyName == null && party == null) {
            handleExecutionError(UnknownPartyNameException.class, eea, ExecutionErrors.UnknownPartyName.name(), partyName);
        }

        return party;
    }

    public void createPartyEntityType(final ExecutionErrorAccumulator eea, final Party defaultParty, final String partyName,
            final String componentVendorName, final String entityTypeName, final boolean confirmDelete,
            final boolean confirmRemove, final BasePK createdBy) {
        var party = resolveParty(eea, defaultParty, partyName);

        if(party != null) {
            var partyDetail = party.getLastDetail();
            var partyType = partyDetail.getPartyType();

            if(!partyType.getAllowUserLogins()) {
                handleExecutionError(InvalidPartyTypeException.class, eea, ExecutionErrors.InvalidPartyType.name(),
                        partyType.getPartyTypeName());
            } else {
                var entityType = entityTypeLogic.getEntityTypeByName(eea, componentVendorName, entityTypeName);

                if(entityType != null) {
                    if(partyEntityTypeControl.getPartyEntityType(party, entityType) == null) {
                        partyEntityTypeControl.createPartyEntityType(party, entityType, confirmDelete, confirmRemove, createdBy);
                    } else {
                        handleExecutionError(DuplicatePartyEntityTypeException.class, eea, ExecutionErrors.DuplicatePartyEntityType.name(),
                                partyDetail.getPartyName(), componentVendorName, entityTypeName);
                    }
                }
            }
        }
    }

    public PartyEntityType getOrCreateDefaultPartyEntityType(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final String componentVendorName, final String entityTypeName, final BasePK createdBy) {
        var party = resolveParty(eea, defaultParty, null);
        var entityType = entityTypeLogic.getEntityTypeByName(eea, componentVendorName, entityTypeName);
        PartyEntityType partyEntityType = null;

        if(!hasExecutionErrors(eea)) {
            partyEntityType = partyEntityTypeControl.getPartyEntityType(party, entityType);

            if(partyEntityType == null) {
                partyEntityType = partyEntityTypeControl.createPartyEntityType(party, entityType, true, true, createdBy);
            }
        }

        return partyEntityType;
    }

    public PartyEntityType getPartyEntityTypeByName(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final String partyName, final String componentVendorName, final String entityTypeName,
            final EntityPermission entityPermission) {
        var party = resolveParty(eea, defaultParty, partyName);
        var entityType = entityTypeLogic.getEntityTypeByName(eea, componentVendorName, entityTypeName);
        PartyEntityType partyEntityType = null;

        if(!hasExecutionErrors(eea)) {
            partyEntityType = partyEntityTypeControl.getPartyEntityType(party, entityType, entityPermission);

            if(partyEntityType == null) {
                handleExecutionError(UnknownPartyEntityTypeException.class, eea, ExecutionErrors.UnknownPartyEntityType.name(),
                        party.getLastDetail().getPartyName(), componentVendorName, entityTypeName);
            }
        }

        return partyEntityType;
    }

    public PartyEntityType getPartyEntityTypeByName(final ExecutionErrorAccumulator eea, final Party defaultParty,
            final String partyName, final String componentVendorName, final String entityTypeName) {
        return getPartyEntityTypeByName(eea, defaultParty, partyName, componentVendorName, entityTypeName, EntityPermission.READ_ONLY);
    }

    public void updatePartyEntityTypeFromValue(final PartyEntityTypeValue partyEntityTypeValue, final BasePK updatedBy) {
        partyEntityTypeControl.updatePartyEntityTypeFromValue(partyEntityTypeValue, updatedBy);
    }

    public void deletePartyEntityType(final PartyEntityType partyEntityType, final BasePK deletedBy) {
        partyEntityTypeControl.deletePartyEntityType(partyEntityType, deletedBy);
    }

}
