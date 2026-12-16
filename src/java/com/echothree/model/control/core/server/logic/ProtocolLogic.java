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

import com.echothree.control.user.core.common.spec.ProtocolUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownProtocolNameException;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ProtocolLogic
        extends BaseLogic {

    @Inject
    protected ServerControl serverControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ProtocolLogic() {
        super();
    }

    public Protocol getProtocolByName(final ExecutionErrorAccumulator eea, final String protocolName,
            final EntityPermission entityPermission) {
        var protocol = serverControl.getProtocolByName(protocolName, entityPermission);

        if(protocol == null) {
            handleExecutionError(UnknownProtocolNameException.class, eea, ExecutionErrors.UnknownProtocolName.name(), protocolName);
        }

        return protocol;
    }

    public Protocol getProtocolByName(final ExecutionErrorAccumulator eea, final String protocolName) {
        return getProtocolByName(eea, protocolName, EntityPermission.READ_ONLY);
    }

    public Protocol getProtocolByNameForUpdate(final ExecutionErrorAccumulator eea, final String protocolName) {
        return getProtocolByName(eea, protocolName, EntityPermission.READ_WRITE);
    }

    public Protocol getProtocolByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ProtocolUniversalSpec universalSpec, final EntityPermission entityPermission) {
        Protocol protocol = null;
        var protocolName = universalSpec.getProtocolName();
        var parameterCount = (protocolName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(protocolName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.Protocol.name());

                    if(eea == null || !eea.hasExecutionErrors()) {
                        protocol = serverControl.getProtocolByEntityInstance(entityInstance, entityPermission);
                    }
                } else {
                    protocol = getProtocolByName(eea, protocolName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return protocol;
    }

    public Protocol getProtocolByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ProtocolUniversalSpec universalSpec) {
        return getProtocolByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public Protocol getProtocolByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ProtocolUniversalSpec universalSpec) {
        return getProtocolByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

}
