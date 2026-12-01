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

import javax.inject.Inject;
import com.echothree.model.control.core.common.transfer.ApplicationViewTransfer;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.user.server.entity.UserVisit;
import javax.enterprise.context.RequestScoped;

@RequestScoped
public class ApplicationViewTransferCache
        extends BaseCoreTransferCache<ApplicationView, ApplicationViewTransfer> {

    @Inject
    ApplicationControl applicationControl;

    /** Creates a new instance of ApplicationViewTransferCache */
    protected ApplicationViewTransferCache() {
        super();

        setIncludeEntityInstance(true);
    }

    public ApplicationViewTransfer getApplicationViewTransfer(UserVisit userVisit, ApplicationView applicationView) {
        var applicationViewTransfer = get(applicationView);

        if(applicationViewTransfer == null) {
            var applicationViewDetail = applicationView.getLastDetail();
            var applicationTransfer = applicationControl.getApplicationTransfer(userVisit, applicationViewDetail.getApplication());
            var applicationViewName = applicationViewDetail.getApplicationViewName();
            var requiresContext = applicationViewDetail.getRequiresContext();

            applicationViewTransfer = new ApplicationViewTransfer(applicationTransfer, applicationViewName, requiresContext);
            put(userVisit, applicationView, applicationViewTransfer);
        }

        return applicationViewTransfer;
    }

}
