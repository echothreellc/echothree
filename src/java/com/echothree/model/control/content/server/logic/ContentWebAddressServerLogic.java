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

package com.echothree.model.control.content.server.logic;

import com.echothree.model.control.content.common.exception.UnknownContentWebAddressNameException;
import com.echothree.model.control.content.common.exception.UnknownContentWebAddressServerException;
import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.core.server.logic.ServerLogic;
import com.echothree.model.data.content.server.entity.ContentWebAddress;
import com.echothree.model.data.content.server.entity.ContentWebAddressServer;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ContentWebAddressServerLogic
        extends BaseLogic {

    @Inject
    protected ContentControl contentControl;

    @Inject
    protected ServerLogic serverLogic;

    protected ContentWebAddressServerLogic() {
        super();
    }

    public ContentWebAddressServer getContentWebAddressServer(final ExecutionErrorAccumulator eea,
            final ContentWebAddress contentWebAddress, final Server server,
            final EntityPermission entityPermission) {
        var contentWebAddressServer = contentControl.getContentWebAddressServer(contentWebAddress, server, entityPermission);

        if(contentWebAddressServer == null) {
            handleExecutionError(UnknownContentWebAddressServerException.class, eea, ExecutionErrors.UnknownContentWebAddressServer.name(),
                    contentWebAddress.getLastDetail().getContentWebAddressName(), server.getLastDetail().getServerName());
        }

        return contentWebAddressServer;
    }

    public ContentWebAddressServer getContentWebAddressServer(final ExecutionErrorAccumulator eea,
            final ContentWebAddress contentWebAddress, final Server server) {
        return getContentWebAddressServer(eea, contentWebAddress, server, EntityPermission.READ_ONLY);
    }

    public ContentWebAddressServer getContentWebAddressServerForUpdate(final ExecutionErrorAccumulator eea,
            final ContentWebAddress contentWebAddress, final Server server) {
        return getContentWebAddressServer(eea, contentWebAddress, server, EntityPermission.READ_WRITE);
    }

    public ContentWebAddressServer getContentWebAddressServerByName(final ExecutionErrorAccumulator eea,
            final String contentWebAddressName, final String serverName, final EntityPermission entityPermission) {
        ContentWebAddressServer contentWebAddressServer = null;
        var contentWebAddress = contentControl.getContentWebAddressByName(contentWebAddressName);

        if(contentWebAddress == null) {
            handleExecutionError(UnknownContentWebAddressNameException.class, eea,
                    ExecutionErrors.UnknownContentWebAddressName.name(), contentWebAddressName);
        } else {
            var server = serverLogic.getServerByName(eea, serverName);

            if(server != null) {
                contentWebAddressServer = getContentWebAddressServer(eea, contentWebAddress, server, entityPermission);
            }
        }

        return contentWebAddressServer;
    }

    public ContentWebAddressServer getContentWebAddressServerByName(final ExecutionErrorAccumulator eea,
            final String contentWebAddressName, final String serverName) {
        return getContentWebAddressServerByName(eea, contentWebAddressName, serverName, EntityPermission.READ_ONLY);
    }

    public ContentWebAddressServer getContentWebAddressServerByNameForUpdate(final ExecutionErrorAccumulator eea,
            final String contentWebAddressName, final String serverName) {
        return getContentWebAddressServerByName(eea, contentWebAddressName, serverName, EntityPermission.READ_WRITE);
    }

}
