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

package com.echothree.control.user.content.server.command;

import com.echothree.control.user.content.common.form.GetContentWebAddressCorsPolicyForm;
import com.echothree.control.user.content.common.result.ContentResultFactory;
import com.echothree.control.user.content.server.command.common.ContentWebAddressCorsPolicyUtil;
import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.content.server.entity.ContentWebAddressCorsPolicy;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseSingleEntityCommand;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetContentWebAddressCorsPolicyCommand
        extends BaseSingleEntityCommand<ContentWebAddressCorsPolicy, GetContentWebAddressCorsPolicyForm> {

    @Inject
    ContentControl contentControl;

    @Inject
    ContentWebAddressCorsPolicyUtil contentWebAddressCorsPolicyUtil;

    public GetContentWebAddressCorsPolicyCommand() {
        super(ContentWebAddressCorsPolicyUtil.security(SecurityRoles.Review), ContentWebAddressCorsPolicyUtil.KEY, false);
    }

    @Override
    protected ContentWebAddressCorsPolicy getEntity() {
        var policy = contentWebAddressCorsPolicyUtil.getContentWebAddressCorsPolicy(form);

        if(policy == null) {
            addExecutionError(ExecutionErrors.UnknownContentWebAddressCorsPolicy.name(), form.getContentWebAddressName(), form.getServiceName());
        }

        return policy;
    }

    @Override
    protected BaseResult getResult(ContentWebAddressCorsPolicy policy) {
        var result = ContentResultFactory.getGetContentWebAddressCorsPolicyResult();

        if(policy != null) {
            result.setContentWebAddressCorsPolicy(contentControl.getContentWebAddressCorsPolicyTransfer(getUserVisit(), policy));
        }

        return result;
    }
}
