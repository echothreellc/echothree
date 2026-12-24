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

import com.echothree.model.control.core.common.exception.UnknownServerServiceException;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.model.data.core.server.entity.ServerService;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ServerServiceLogic
        extends BaseLogic {

    @Inject
    protected ServerControl serverControl;

    @Inject
    protected ServerLogic serverLogic;

    @Inject
    protected ServiceLogic serviceLogic;

    protected ServerServiceLogic() {
        super();
    }

    public ServerService getServerService(final ExecutionErrorAccumulator eea,
            final Server server, final Service service,
            final EntityPermission entityPermission) {
        var serverService = serverControl.getServerService(server, service, entityPermission);

        if(serverService == null) {
            handleExecutionError(UnknownServerServiceException.class, eea, ExecutionErrors.UnknownServerService.name(),
                    server.getLastDetail().getServerName(), service.getLastDetail().getServiceName());
        }

        return serverService;
    }

    public ServerService getServerService(final ExecutionErrorAccumulator eea,
            final Server server, final Service service) {
        return getServerService(eea, server, service, EntityPermission.READ_ONLY);
    }

    public ServerService getServerServiceForUpdate(final ExecutionErrorAccumulator eea,
            final Server server, final Service service) {
        return getServerService(eea, server, service, EntityPermission.READ_WRITE);
    }

    public ServerService getServerServiceByName(final ExecutionErrorAccumulator eea,
            final String serverName, final String serviceName, final EntityPermission entityPermission) {
        ServerService serverService = null;
        var server = serverLogic.getServerByName(eea, serverName);

        if(server != null) {
            var service = serviceLogic.getServiceByName(eea, serviceName);

            if(service != null) {
                serverService = getServerService(eea, server, service, entityPermission);
            }
        }

        return serverService;
    }

    public ServerService getServerServiceByName(final ExecutionErrorAccumulator eea,
            final String serverName, final String serviceName) {
        return getServerServiceByName(eea, serverName, serviceName, EntityPermission.READ_ONLY);
    }

    public ServerService getServerServiceByNameForUpdate(final ExecutionErrorAccumulator eea,
            final String serverName, final String serviceName) {
        return getServerServiceByName(eea, serverName, serviceName, EntityPermission.READ_WRITE);
    }

}
