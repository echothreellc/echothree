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

package com.echothree.model.control.content.common.transfer;

import com.echothree.util.common.transfer.BaseTransfer;

public class ContentWebAddressServerTransfer
        extends BaseTransfer {

    private final String contentWebAddressName;
    private final String serverName;

    public ContentWebAddressServerTransfer(String contentWebAddressName, String serverName) {
        this.contentWebAddressName = contentWebAddressName;
        this.serverName = serverName;
    }

    public String getContentWebAddressName() {
        return contentWebAddressName;
    }

    public String getServerName() {
        return serverName;
    }

}
