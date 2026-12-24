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

import com.echothree.control.user.core.common.spec.ServerUniversalSpec;
import com.echothree.model.control.communication.server.control.CommunicationControl;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.CannotDeleteServerInUseException;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownServerNameException;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ServerLogic
        extends BaseLogic {

    @Inject
    protected ServerControl serverControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    @Inject
    protected CommunicationControl communicationControl;

    protected ServerLogic() {
        super();
    }

    public Server getServerByName(final ExecutionErrorAccumulator eea, final String serverName,
            final EntityPermission entityPermission) {
        var server = serverControl.getServerByName(serverName, entityPermission);

        if(server == null) {
            handleExecutionError(UnknownServerNameException.class, eea, ExecutionErrors.UnknownServerName.name(), serverName);
        }

        return server;
    }

    public Server getServerByName(final ExecutionErrorAccumulator eea, final String serverName) {
        return getServerByName(eea, serverName, EntityPermission.READ_ONLY);
    }

    public Server getServerByNameForUpdate(final ExecutionErrorAccumulator eea, final String serverName) {
        return getServerByName(eea, serverName, EntityPermission.READ_WRITE);
    }

    public Server getServerByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ServerUniversalSpec universalSpec, final EntityPermission entityPermission) {
        Server server = null;
        var serverName = universalSpec.getServerName();
        var parameterCount = (serverName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(serverName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.Server.name());

                    if(eea == null || !eea.hasExecutionErrors()) {
                        server = serverControl.getServerByEntityInstance(entityInstance, entityPermission);
                    }
                } else {
                    server = getServerByName(eea, serverName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return server;
    }

    public Server getServerByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ServerUniversalSpec universalSpec) {
        return getServerByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public Server getServerByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ServerUniversalSpec universalSpec) {
        return getServerByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

    public void deleteServer(final ExecutionErrorAccumulator eea, final Server server, final BasePK deletedBy) {
        var communicationEmailSourceCount = communicationControl.countCommunicationEmailSourcesByServer(server);

        if(communicationEmailSourceCount == 0) {
            serverControl.deleteServer(server, deletedBy);
        } else {
            handleExecutionError(CannotDeleteServerInUseException.class, eea, ExecutionErrors.CannotDeleteServerInUse.name(),
                    server.getLastDetail().getServerName());
        }
    }

}
