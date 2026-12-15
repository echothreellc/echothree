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

package com.echothree.model.control.content.server.transfer;

import com.echothree.model.control.content.common.transfer.ContentWebAddressCorsPolicyTransfer;
import com.echothree.model.data.content.server.entity.ContentWebAddressCorsPolicy;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;

@RequestScoped
public class ContentWebAddressCorsPolicyTransferCache
        extends BaseContentTransferCache<ContentWebAddressCorsPolicy, ContentWebAddressCorsPolicyTransfer> {

    /** Creates a new instance of ContentWebAddressCorsPolicyTransferCache */
    protected ContentWebAddressCorsPolicyTransferCache() {
        super();
    }

    public ContentWebAddressCorsPolicyTransfer getContentWebAddressCorsPolicyTransfer(UserVisit userVisit,
            ContentWebAddressCorsPolicy contentWebAddressCorsPolicy) {
        var contentWebAddressCorsPolicyTransfer = get(contentWebAddressCorsPolicy);

        if(contentWebAddressCorsPolicyTransfer == null) {
            var contentWebAddressName = contentWebAddressCorsPolicy.getContentWebAddress().getLastDetail().getContentWebAddressName();
            var serviceName = contentWebAddressCorsPolicy.getService().getLastDetail().getServiceName();

            contentWebAddressCorsPolicyTransfer = new ContentWebAddressCorsPolicyTransfer(contentWebAddressName, serviceName);
            put(userVisit, contentWebAddressCorsPolicy, contentWebAddressCorsPolicyTransfer);
        }

        return contentWebAddressCorsPolicyTransfer;
    }

}
