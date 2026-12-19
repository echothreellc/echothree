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

package com.echothree.model.control.core.common.transfer;

import com.echothree.util.common.transfer.BaseTransfer;

public final class ComponentVersionTransfer
        extends BaseTransfer {

    private final ComponentTransfer component;
    private final Integer majorRevision;
    private final Integer minorRevision;
    private final ComponentStageTransfer componentStage;
    private final Integer buildNumber;

    public ComponentVersionTransfer(ComponentTransfer component, Integer majorRevision, Integer minorRevision,
            ComponentStageTransfer componentStage, Integer buildNumber) {
        this.component = component;
        this.majorRevision = majorRevision;
        this.minorRevision = minorRevision;
        this.componentStage = componentStage;
        this.buildNumber = buildNumber;
    }

    public ComponentTransfer getComponent() {
        return component;
    }

    public Integer getMajorRevision() {
        return majorRevision;
    }

    public Integer getMinorRevision() {
        return minorRevision;
    }

    public ComponentStageTransfer getComponentStage() {
        return componentStage;
    }

    public Integer getBuildNumber() {
        return buildNumber;
    }

}
