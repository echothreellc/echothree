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

package com.echothree.model.control.core.server.transfer;

import com.echothree.model.control.core.common.CoreOptions;
import com.echothree.model.control.core.common.CoreProperties;
import com.echothree.model.control.core.common.transfer.ComponentVendorTransfer;
import com.echothree.model.control.core.server.control.MimeTypeControl;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.user.server.entity.UserVisit;
import com.echothree.util.common.form.TransferProperties;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class ComponentVendorTransferCache
        extends BaseCoreTransferCache<ComponentVendor, ComponentVendorTransfer> {
    
    TransferProperties transferProperties;
    boolean filterComponentVendorName;
    boolean filterDescription;
    boolean filterEntityInstance;
    boolean filterGuidance;
    boolean filterGuidanceMimeType;

    @Inject
    MimeTypeControl mimeTypeControl;

    /** Creates a new instance of ComponentVendorTransferCache */
    protected ComponentVendorTransferCache() {
        super();

        var options = session.getOptions();
        if(options != null) {
            setIncludeUuid(options.contains(CoreOptions.ComponentVendorIncludeUuid));
        }

        transferProperties = session.getTransferProperties();
        if(transferProperties != null) {
            var properties = transferProperties.getProperties(ComponentVendorTransfer.class);
            
            if(properties != null) {
                filterComponentVendorName = !properties.contains(CoreProperties.COMPONENT_VENDOR_NAME);
                filterDescription = !properties.contains(CoreProperties.DESCRIPTION);
                filterEntityInstance = !properties.contains(CoreProperties.ENTITY_INSTANCE);
                filterGuidance = !properties.contains(CoreProperties.GUIDANCE);
                filterGuidanceMimeType = !properties.contains(CoreProperties.GUIDANCE_MIME_TYPE);
            }
        }
        
        setIncludeEntityInstance(!filterEntityInstance);
    }
    
    public ComponentVendorTransfer getComponentVendorTransfer(UserVisit userVisit, ComponentVendor componentVendor) {
        var componentVendorTransfer = get(componentVendor);
        
        if(componentVendorTransfer == null) {
            var componentVendorDetail = componentVendor.getLastDetail();
            var componentVendorName = filterComponentVendorName ? null : componentVendorDetail.getComponentVendorName();
            var description = filterDescription ? null : componentVendorDetail.getDescription();
            
            var guidanceMimeType = filterGuidanceMimeType ? null : componentVendorDetail.getGuidanceMimeType();
            var guidance = filterGuidance ? null : componentVendorDetail.getGuidance();

            componentVendorTransfer = new ComponentVendorTransfer(componentVendorName, description,
                    guidanceMimeType == null ? null : mimeTypeControl.getMimeTypeTransfer(userVisit, guidanceMimeType), guidance);
            put(userVisit, componentVendor, componentVendorTransfer);
        }
        
        return componentVendorTransfer;
    }
    
}
