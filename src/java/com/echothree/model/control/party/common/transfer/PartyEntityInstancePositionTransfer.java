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

package com.echothree.model.control.party.common.transfer;

import com.echothree.model.control.core.common.transfer.ApplicationTransfer;
import com.echothree.model.control.core.common.transfer.EntityInstanceTransfer;
import com.echothree.util.common.transfer.BaseTransfer;

public class PartyEntityInstancePositionTransfer
        extends BaseTransfer {

    private PartyTransfer party;
    private ApplicationTransfer application;
    private EntityInstanceTransfer entityInstance;
    private Long x;
    private Long y;
    private Long z;

    /** Creates a new instance of PartyEntityInstancePositionTransfer */
    public PartyEntityInstancePositionTransfer(PartyTransfer party, ApplicationTransfer application, EntityInstanceTransfer entityInstance,
            Long x, Long y, Long z) {
        this.party = party;
        this.application = application;
        this.entityInstance = entityInstance;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public PartyTransfer getParty() {
        return party;
    }

    public void setParty(PartyTransfer party) {
        this.party = party;
    }

    public ApplicationTransfer getApplication() {
        return application;
    }

    public void setApplication(ApplicationTransfer application) {
        this.application = application;
    }

    @Override
    public EntityInstanceTransfer getEntityInstance() {
        return entityInstance;
    }

    @Override
    public void setEntityInstance(EntityInstanceTransfer entityInstance) {
        this.entityInstance = entityInstance;
    }

    public Long getX() {
        return x;
    }

    public void setX(Long x) {
        this.x = x;
    }

    public Long getY() {
        return y;
    }

    public void setY(Long y) {
        this.y = y;
    }

    public Long getZ() {
        return z;
    }

    public void setZ(Long z) {
        this.z = z;
    }

}
