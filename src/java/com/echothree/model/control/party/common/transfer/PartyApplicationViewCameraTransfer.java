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

import com.echothree.model.control.core.common.transfer.ApplicationViewTransfer;
import com.echothree.model.control.core.common.transfer.EntityInstanceTransfer;
import com.echothree.util.common.transfer.BaseTransfer;

public class PartyApplicationViewCameraTransfer
        extends BaseTransfer {

    private PartyTransfer party;
    private ApplicationViewTransfer applicationView;
    private EntityInstanceTransfer contextEntityInstance;
    private Long targetX;
    private Long targetY;
    private Long targetZ;
    private Long yaw;
    private Long pitch;
    private Long zoom;
    private Long panX;
    private Long panY;

    public PartyApplicationViewCameraTransfer(PartyTransfer party, ApplicationViewTransfer applicationView,
            EntityInstanceTransfer contextEntityInstance, Long targetX, Long targetY, Long targetZ, Long yaw, Long pitch,
            Long zoom, Long panX, Long panY) {
        this.party = party;
        this.applicationView = applicationView;
        this.contextEntityInstance = contextEntityInstance;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.yaw = yaw;
        this.pitch = pitch;
        this.zoom = zoom;
        this.panX = panX;
        this.panY = panY;
    }

    public PartyTransfer getParty() {
        return party;
    }

    public void setParty(PartyTransfer party) {
        this.party = party;
    }

    public ApplicationViewTransfer getApplicationView() {
        return applicationView;
    }

    public void setApplicationView(ApplicationViewTransfer applicationView) {
        this.applicationView = applicationView;
    }

    public EntityInstanceTransfer getContextEntityInstance() {
        return contextEntityInstance;
    }

    public void setContextEntityInstance(EntityInstanceTransfer contextEntityInstance) {
        this.contextEntityInstance = contextEntityInstance;
    }

    public Long getTargetX() {
        return targetX;
    }

    public void setTargetX(Long targetX) {
        this.targetX = targetX;
    }

    public Long getTargetY() {
        return targetY;
    }

    public void setTargetY(Long targetY) {
        this.targetY = targetY;
    }

    public Long getTargetZ() {
        return targetZ;
    }

    public void setTargetZ(Long targetZ) {
        this.targetZ = targetZ;
    }

    public Long getYaw() {
        return yaw;
    }

    public void setYaw(Long yaw) {
        this.yaw = yaw;
    }

    public Long getPitch() {
        return pitch;
    }

    public void setPitch(Long pitch) {
        this.pitch = pitch;
    }

    public Long getZoom() {
        return zoom;
    }

    public void setZoom(Long zoom) {
        this.zoom = zoom;
    }

    public Long getPanX() {
        return panX;
    }

    public void setPanX(Long panX) {
        this.panX = panX;
    }

    public Long getPanY() {
        return panY;
    }

    public void setPanY(Long panY) {
        this.panY = panY;
    }

}
