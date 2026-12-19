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
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownComponentVersionException;
import com.echothree.model.control.core.server.control.ComponentControl;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ComponentVersionLogic
        extends BaseLogic {

    @Inject
    protected ComponentControl componentControl;

    @Inject
    protected ComponentLogic componentLogic;

    @Inject
    protected ComponentVendorLogic componentVendorLogic;

    protected ComponentVersionLogic() {
        super();
    }

    public ComponentVersion getComponentVersion(final ExecutionErrorAccumulator eea, final Component component,
            final EntityPermission entityPermission) {
        var componentVersion = componentControl.getComponentVersion(component, entityPermission);

        if(componentVersion == null) {
            var componentDetail = component.getLastDetail();
            handleExecutionError(UnknownComponentVersionException.class, eea, ExecutionErrors.UnknownComponentVersion.name(),
                    componentDetail.getComponentVendor().getLastDetail().getComponentVendorName(), componentDetail.getComponentName());
        }

        return componentVersion;
    }

    public ComponentVersion getComponentVersion(final ExecutionErrorAccumulator eea, final Component component) {
        return getComponentVersion(eea, component, EntityPermission.READ_ONLY);
    }

    public ComponentVersion getComponentVersionForUpdate(final ExecutionErrorAccumulator eea, final Component component) {
        return getComponentVersion(eea, component, EntityPermission.READ_WRITE);
    }

    public ComponentVersion getComponentVersionBySpec(final ExecutionErrorAccumulator eea, final ComponentSpec componentSpec,
            final EntityPermission entityPermission) {
        ComponentVersion componentVersion = null;
        var componentVendorName = componentSpec.getComponentVendorName();
        var componentName = componentSpec.getComponentName();

        if(componentVendorName != null && componentName != null) {
            var componentVendor = componentVendorLogic.getComponentVendorByName(eea, componentVendorName);

            if(componentVendor != null) {
                var component = componentLogic.getComponentByName(eea, componentVendor, componentName);

                if(component != null) {
                    componentVersion = getComponentVersion(eea, component, entityPermission);
                }
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return componentVersion;
    }

    public ComponentVersion getComponentVersionBySpec(final ExecutionErrorAccumulator eea, final ComponentSpec componentSpec) {
        return getComponentVersionBySpec(eea, componentSpec, EntityPermission.READ_ONLY);
    }

}
