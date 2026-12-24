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

package com.echothree.model.control.core.server.logic;

import com.echothree.control.user.core.common.spec.ServiceUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownServiceNameException;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ServiceLogic
        extends BaseLogic {

    @Inject
    protected ServerControl serverControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ServiceLogic() {
        super();
    }

    public Service getServiceByName(final ExecutionErrorAccumulator eea, final String serviceName,
            final EntityPermission entityPermission) {
        var service = serverControl.getServiceByName(serviceName, entityPermission);

        if(service == null) {
            handleExecutionError(UnknownServiceNameException.class, eea, ExecutionErrors.UnknownServiceName.name(), serviceName);
        }

        return service;
    }

    public Service getServiceByName(final ExecutionErrorAccumulator eea, final String serviceName) {
        return getServiceByName(eea, serviceName, EntityPermission.READ_ONLY);
    }

    public Service getServiceByNameForUpdate(final ExecutionErrorAccumulator eea, final String serviceName) {
        return getServiceByName(eea, serviceName, EntityPermission.READ_WRITE);
    }

    public Service getServiceByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ServiceUniversalSpec universalSpec, final EntityPermission entityPermission) {
        Service service = null;
        var serviceName = universalSpec.getServiceName();
        var parameterCount = (serviceName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(serviceName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.Service.name());

                    if(eea == null || !eea.hasExecutionErrors()) {
                        service = serverControl.getServiceByEntityInstance(entityInstance, entityPermission);
                    }
                } else {
                    service = getServiceByName(eea, serviceName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return service;
    }

    public Service getServiceByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ServiceUniversalSpec universalSpec) {
        return getServiceByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public Service getServiceByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ServiceUniversalSpec universalSpec) {
        return getServiceByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

}
