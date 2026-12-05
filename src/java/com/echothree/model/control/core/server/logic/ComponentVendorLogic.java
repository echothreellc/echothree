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

import com.echothree.control.user.core.common.spec.ComponentVendorUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.MimeTypeUsageTypes;
import com.echothree.model.control.core.common.exception.DuplicateComponentVendorNameException;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.ProtectedComponentVendorException;
import com.echothree.model.control.core.common.exception.UnknownComponentVendorNameException;
import com.echothree.model.control.core.server.control.ComponentControl;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.core.server.entity.MimeType;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ComponentVendorLogic
        extends BaseLogic {

    @Inject
    protected ComponentControl componentControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    @Inject
    protected MimeTypeLogic mimeTypeLogic;

    protected ComponentVendorLogic() {
        super();
    }

    public ComponentVendor createComponentVendor(final ExecutionErrorAccumulator eea, final String componentVendorName,
            final String description, final String guidanceMimeTypeName, final String guidance, final BasePK createdBy) {
        var componentVendor = componentControl.getComponentVendorByName(componentVendorName);

        if(componentVendor == null) {
            var guidanceMimeType = checkGuidance(eea, guidanceMimeTypeName, guidance);

            if(eea == null || !eea.hasExecutionErrors()) {
                componentVendor = componentControl.createComponentVendor(componentVendorName, description, guidanceMimeType, guidance, createdBy);
            }
        } else {
            handleExecutionError(DuplicateComponentVendorNameException.class, eea, ExecutionErrors.DuplicateComponentVendorName.name(),
                    componentVendorName);
        }

        return componentVendor;
    }

    public ComponentVendor getComponentVendorByName(final ExecutionErrorAccumulator eea, final String componentVendorName,
            final EntityPermission entityPermission) {
        var componentVendor = componentControl.getComponentVendorByName(componentVendorName, entityPermission);

        if(componentVendor == null) {
            handleExecutionError(UnknownComponentVendorNameException.class, eea, ExecutionErrors.UnknownComponentVendorName.name(), componentVendorName);
        }

        return componentVendor;
    }

    public ComponentVendor getComponentVendorByName(final ExecutionErrorAccumulator eea, final String componentVendorName) {
        return getComponentVendorByName(eea, componentVendorName, EntityPermission.READ_ONLY);
    }

    public ComponentVendor getComponentVendorByNameForUpdate(final ExecutionErrorAccumulator eea, final String componentVendorName) {
        return getComponentVendorByName(eea, componentVendorName, EntityPermission.READ_WRITE);
    }

    public ComponentVendor getComponentVendorByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ComponentVendorUniversalSpec universalSpec, final EntityPermission entityPermission) {
        ComponentVendor componentVendor = null;
        var componentVendorName = universalSpec.getComponentVendorName();
        var parameterCount = (componentVendorName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(componentVendorName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.ComponentVendor.name());

                    if(eea == null || !eea.hasExecutionErrors()) {
                        componentVendor = componentControl.getComponentVendorByEntityInstance(entityInstance, entityPermission);
                    }
                } else {
                    componentVendor = getComponentVendorByName(eea, componentVendorName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return componentVendor;
    }

    public ComponentVendor getComponentVendorByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ComponentVendorUniversalSpec universalSpec) {
        return getComponentVendorByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public ComponentVendor getComponentVendorByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ComponentVendorUniversalSpec universalSpec) {
        return getComponentVendorByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

    public boolean checkComponentVendorCanBeModified(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor) {
        var componentVendorName = componentVendor.getLastDetail().getComponentVendorName();
        var canBeModified = !ComponentVendors.ECHO_THREE.name().equals(componentVendorName);

        if(!canBeModified) {
            handleExecutionError(ProtectedComponentVendorException.class, eea, ExecutionErrors.ProtectedComponentVendor.name(),
                    componentVendorName);
        }

        return canBeModified;
    }

    public void checkComponentVendorCanBeEdited(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor,
            final String partyTypeName) {
        if(!PartyTypes.UTILITY.name().equals(partyTypeName)) {
            checkComponentVendorCanBeModified(eea, componentVendor);
        }
    }

    public void validateComponentVendorUpdate(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor,
            final String componentVendorName) {
        if(!componentVendor.getLastDetail().getComponentVendorName().equals(componentVendorName)
                && checkComponentVendorCanBeModified(eea, componentVendor)) {
            var duplicateComponentVendor = componentControl.getComponentVendorByName(componentVendorName);

            if(duplicateComponentVendor != null && !componentVendor.equals(duplicateComponentVendor)) {
                handleExecutionError(DuplicateComponentVendorNameException.class, eea, ExecutionErrors.DuplicateComponentVendorName.name(),
                        componentVendorName);
            }
        }
    }

    public MimeType checkGuidance(final ExecutionErrorAccumulator eea, final String guidanceMimeTypeName, final String guidance) {
        return mimeTypeLogic.checkMimeType(eea, guidanceMimeTypeName, guidance, MimeTypeUsageTypes.TEXT.name(),
                ExecutionErrors.MissingRequiredGuidanceMimeTypeName.name(), ExecutionErrors.MissingRequiredGuidance.name(),
                ExecutionErrors.UnknownGuidanceMimeTypeName.name(), ExecutionErrors.UnknownGuidanceMimeTypeUsage.name());
    }

    public void updateComponentVendor(final ComponentVendor componentVendor, final String componentVendorName,
            final String description, final MimeType guidanceMimeType, final String guidance, final BasePK updatedBy) {
        var componentVendorDetailValue = componentControl.getComponentVendorDetailValueForUpdate(componentVendor);

        componentVendorDetailValue.setComponentVendorName(componentVendorName);
        componentVendorDetailValue.setDescription(description);
        componentVendorDetailValue.setGuidanceMimeTypePK(guidanceMimeType == null ? null : guidanceMimeType.getPrimaryKey());
        componentVendorDetailValue.setGuidance(guidance);

        componentControl.updateComponentVendorFromValue(componentVendorDetailValue, updatedBy);
    }

    public void deleteComponentVendor(final ExecutionErrorAccumulator eea, final ComponentVendor componentVendor, final BasePK deletedBy) {
        if(checkComponentVendorCanBeModified(eea, componentVendor)) {
            componentControl.deleteComponentVendor(componentVendor, deletedBy);
        }
    }

}
