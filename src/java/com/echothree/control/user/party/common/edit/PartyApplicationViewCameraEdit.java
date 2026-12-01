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

package com.echothree.control.user.party.common.edit;

import com.echothree.util.common.form.BaseEdit;

public interface PartyApplicationViewCameraEdit
        extends BaseEdit {

    String getTargetX();
    void setTargetX(String targetX);

    String getTargetY();
    void setTargetY(String targetY);

    String getTargetZ();
    void setTargetZ(String targetZ);

    String getYaw();
    void setYaw(String yaw);

    String getPitch();
    void setPitch(String pitch);

    String getZoom();
    void setZoom(String zoom);

    String getPanX();
    void setPanX(String panX);

    String getPanY();
    void setPanY(String panY);

}
