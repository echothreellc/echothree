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

import com.echothree.control.user.content.common.form.GetContentWebAddressCorsPoliciesForm;
import com.echothree.control.user.content.common.result.ContentResultFactory;
import com.echothree.control.user.content.server.command.common.ContentWebAddressCorsPolicyUtil;
import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.content.server.entity.ContentWebAddress;
import com.echothree.model.data.content.server.entity.ContentWebAddressCorsPolicy;
import com.echothree.model.data.content.server.factory.ContentWebAddressCorsPolicyFactory;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BasePaginatedMultipleEntitiesCommand;
import java.util.Collection;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetContentWebAddressCorsPoliciesCommand
        extends BasePaginatedMultipleEntitiesCommand<ContentWebAddressCorsPolicy, GetContentWebAddressCorsPoliciesForm> {

    @Inject
    ContentControl contentControl;

    private ContentWebAddress contentWebAddress;

    public GetContentWebAddressCorsPoliciesCommand() {
        super(ContentWebAddressCorsPolicyUtil.security(SecurityRoles.List), List.of(ContentWebAddressCorsPolicyUtil.ADDRESS), true);
    }

    @Override
    protected void handleForm() {
        contentWebAddress = contentControl.getContentWebAddressByName(form.getContentWebAddressName());

        if(contentWebAddress == null) {
            addExecutionError(ExecutionErrors.UnknownContentWebAddressName.name(), form.getContentWebAddressName());
        }
    }

    @Override
    protected Long getTotalEntities() {
        return contentWebAddress == null ? 0L : contentControl.countContentWebAddressCorsPolicies(contentWebAddress);
    }

    @Override
    protected Collection<ContentWebAddressCorsPolicy> getEntities() {
        return contentWebAddress == null ? null : contentControl.getContentWebAddressCorsPolicies(contentWebAddress);
    }

    @Override
    protected BaseResult getResult(Collection<ContentWebAddressCorsPolicy> entities) {
        var result = ContentResultFactory.getGetContentWebAddressCorsPoliciesResult();

        if(entities != null) {
            var userVisit = getUserVisit();

            if(session.hasLimit(ContentWebAddressCorsPolicyFactory.class)) {
                result.setContentWebAddressCorsPolicyCount(getTotalEntities());
            }

            result.setContentWebAddress(contentControl.getContentWebAddressTransfer(userVisit, contentWebAddress));
            result.setContentWebAddressCorsPolicies(contentControl.getContentWebAddressCorsPolicyTransfers(userVisit, entities));
        }

        return result;
    }
}
