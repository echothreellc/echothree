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

package com.echothree.model.control.content.server.transfer;

import com.echothree.model.control.content.common.transfer.ContentWebAddressServerTransfer;
import com.echothree.model.data.content.server.entity.ContentWebAddressServer;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;

@RequestScoped
public class ContentWebAddressServerTransferCache
        extends BaseContentTransferCache<ContentWebAddressServer, ContentWebAddressServerTransfer> {

    /** Creates a new instance of ContentWebAddressServerTransferCache */
    protected ContentWebAddressServerTransferCache() {
        super();
    }

    public ContentWebAddressServerTransfer getContentWebAddressServerTransfer(UserVisit userVisit,
            ContentWebAddressServer contentWebAddressServer) {
        var contentWebAddressServerTransfer = get(contentWebAddressServer);

        if(contentWebAddressServerTransfer == null) {
            var contentWebAddressName = contentWebAddressServer.getContentWebAddress().getLastDetail().getContentWebAddressName();
            var serverName = contentWebAddressServer.getServer().getLastDetail().getServerName();

            contentWebAddressServerTransfer = new ContentWebAddressServerTransfer(contentWebAddressName, serverName);
            put(userVisit, contentWebAddressServer, contentWebAddressServerTransfer);
        }

        return contentWebAddressServerTransfer;
    }

}
