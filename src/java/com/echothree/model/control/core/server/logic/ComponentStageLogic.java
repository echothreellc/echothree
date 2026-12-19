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

package com.echothree.model.control.core.server.logic;

import com.echothree.control.user.core.common.spec.ComponentStageUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownComponentStageNameException;
import com.echothree.model.control.core.common.exception.UnknownEntityRefException;
import com.echothree.model.control.core.common.exception.UnknownUuidException;
import com.echothree.model.control.core.server.control.ComponentControl;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ComponentStageLogic
        extends BaseLogic {

    @Inject
    protected ComponentControl componentControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ComponentStageLogic() {
        super();
    }

    public ComponentStage getComponentStageByName(final ExecutionErrorAccumulator eea, final String componentStageName,
            final EntityPermission entityPermission) {
        var componentStage = componentControl.getComponentStageByName(componentStageName, entityPermission);

        if(componentStage == null) {
            handleExecutionError(UnknownComponentStageNameException.class, eea, ExecutionErrors.UnknownComponentStageName.name(), componentStageName);
        }

        return componentStage;
    }

    public ComponentStage getComponentStageByName(final ExecutionErrorAccumulator eea, final String componentStageName) {
        return getComponentStageByName(eea, componentStageName, EntityPermission.READ_ONLY);
    }

    public ComponentStage getComponentStageByNameForUpdate(final ExecutionErrorAccumulator eea, final String componentStageName) {
        return getComponentStageByName(eea, componentStageName, EntityPermission.READ_WRITE);
    }

    public ComponentStage getComponentStageByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ComponentStageUniversalSpec universalSpec, final EntityPermission entityPermission) {
        ComponentStage componentStage = null;
        var componentStageName = universalSpec.getComponentStageName();
        var parameterCount = (componentStageName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(componentStageName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.ComponentStage.name());

                    if(entityInstance != null) {
                        componentStage = componentControl.getComponentStageByEntityInstance(entityInstance, entityPermission);

                        if(componentStage == null) {
                            if(universalSpec.getUuid() != null) {
                                handleExecutionError(UnknownUuidException.class, eea, ExecutionErrors.UnknownUuid.name(), universalSpec.getUuid());
                            } else {
                                handleExecutionError(UnknownEntityRefException.class, eea, ExecutionErrors.UnknownEntityRef.name(), universalSpec.getEntityRef());
                            }
                        }
                    }
                } else {
                    componentStage = getComponentStageByName(eea, componentStageName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return componentStage;
    }

    public ComponentStage getComponentStageByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ComponentStageUniversalSpec universalSpec) {
        return getComponentStageByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public ComponentStage getComponentStageByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ComponentStageUniversalSpec universalSpec) {
        return getComponentStageByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

}
