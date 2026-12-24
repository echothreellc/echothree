// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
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

package com.echothree.model.control.core.server.transfer;

import com.echothree.model.control.core.common.transfer.ComponentVersionTransfer;
import com.echothree.model.control.core.server.control.ComponentControl;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class ComponentVersionTransferCache
        extends BaseCoreTransferCache<ComponentVersion, ComponentVersionTransfer> {

    @Inject
    ComponentControl componentControl;

    public ComponentVersionTransfer getComponentVersionTransfer(UserVisit userVisit, ComponentVersion componentVersion) {
        var componentVersionTransfer = get(componentVersion);

        if(componentVersionTransfer == null) {
            var componentTransfer = componentControl.getComponentTransfer(userVisit, componentVersion.getComponent());
            var componentStageTransfer = componentControl.getComponentStageTransfer(userVisit, componentVersion.getComponentStage());

            componentVersionTransfer = new ComponentVersionTransfer(componentTransfer, componentVersion.getMajorRevision(),
                    componentVersion.getMinorRevision(), componentStageTransfer, componentVersion.getBuildNumber());
            put(userVisit, componentVersion, componentVersionTransfer);
        }

        return componentVersionTransfer;
    }

}
