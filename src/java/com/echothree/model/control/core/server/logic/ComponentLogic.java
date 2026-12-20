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

import com.echothree.control.user.core.common.spec.ComponentSpec;
import com.echothree.control.user.core.common.spec.ComponentUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownComponentNameException;
import com.echothree.model.control.core.common.exception.UnknownEntityRefException;
import com.echothree.model.control.core.common.exception.UnknownUuidException;
import com.echothree.model.control.core.server.control.ComponentControl;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ComponentLogic
        extends BaseLogic {

    @Inject
    protected ComponentControl componentControl;

    @Inject
    protected ComponentVendorLogic componentVendorLogic;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ComponentLogic() {
        super();
    }

    public Component getComponentByName(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor,
            final String componentName, final EntityPermission entityPermission) {
        var component = componentControl.getComponentByName(componentVendor, componentName, entityPermission);

        if(component == null) {
            handleExecutionError(UnknownComponentNameException.class, eea, ExecutionErrors.UnknownComponentName.name(),
                    componentVendor.getLastDetail().getComponentVendorName(), componentName);
        }

        return component;
    }

    public Component getComponentByName(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor,
            final String componentName) {
        return getComponentByName(eea, componentVendor, componentName, EntityPermission.READ_ONLY);
    }

    public Component getComponentByNameForUpdate(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor,
            final String componentName) {
        return getComponentByName(eea, componentVendor, componentName, EntityPermission.READ_WRITE);
    }

    public Component getComponentBySpec(final ExecutionErrorAccumulator eea, final ComponentSpec componentSpec,
            final EntityPermission entityPermission) {
        Component component = null;
        var componentVendorName = componentSpec.getComponentVendorName();
        var componentName = componentSpec.getComponentName();

        if(componentVendorName != null && componentName != null) {
            var componentVendor = componentVendorLogic.getComponentVendorByName(eea, componentVendorName);

            if(componentVendor != null) {
                component = getComponentByName(eea, componentVendor, componentName, entityPermission);
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return component;
    }

    public Component getComponentBySpecForUpdate(final ExecutionErrorAccumulator eea, final ComponentSpec componentSpec) {
        return getComponentBySpec(eea, componentSpec, EntityPermission.READ_WRITE);
    }

    public Component getComponentByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ComponentUniversalSpec universalSpec, final EntityPermission entityPermission) {
        Component component = null;
        var componentVendorName = universalSpec.getComponentVendorName();
        var componentName = universalSpec.getComponentName();
        var entitySpecCount = entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        if(componentVendorName != null && componentName != null && entitySpecCount == 0) {
            var componentVendor = componentVendorLogic.getComponentVendorByName(eea, componentVendorName);

            if(componentVendor != null) {
                component = getComponentByName(eea, componentVendor, componentName, entityPermission);
            }
        } else if(componentVendorName == null && componentName == null && entitySpecCount == 1) {
            var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                    ComponentVendors.ECHO_THREE.name(), EntityTypes.Component.name());

            if(entityInstance != null) {
                component = componentControl.getComponentByEntityInstance(entityInstance, entityPermission);
                if(component == null) {
                    if(universalSpec.getUuid() != null) {
                        handleExecutionError(UnknownUuidException.class, eea, ExecutionErrors.UnknownUuid.name(), universalSpec.getUuid());
                    } else {
                        handleExecutionError(UnknownEntityRefException.class, eea, ExecutionErrors.UnknownEntityRef.name(), universalSpec.getEntityRef());
                    }
                }
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return component;
    }

    public Component getComponentByUniversalSpec(final ExecutionErrorAccumulator eea, final ComponentUniversalSpec universalSpec) {
        return getComponentByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public Component getComponentByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea, final ComponentUniversalSpec universalSpec) {
        return getComponentByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

}
