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

package com.echothree.control.user.content.server.command;

import com.echothree.control.user.content.common.form.GetCorsPolicyForm;
import com.echothree.control.user.content.common.result.ContentResultFactory;
import com.echothree.control.user.content.server.command.common.ContentWebAddressCorsPolicyUtil;
import com.echothree.model.control.core.common.Services;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseSimpleCommand;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetCorsPolicyCommand
        extends BaseSimpleCommand<GetCorsPolicyForm> {

    private static final List<FieldDefinition> FORM_FIELD_DEFINITIONS = List.of(
            ContentWebAddressCorsPolicyUtil.ADDRESS,
            ContentWebAddressCorsPolicyUtil.SERVICE,
            new FieldDefinition("Port", FieldType.UNSIGNED_INTEGER, true, 1L, 65535L)
    );

    @Inject
    ContentWebAddressCorsPolicyUtil contentWebAddressCorsPolicyUtil;

    public GetCorsPolicyCommand() {
        super(null, FORM_FIELD_DEFINITIONS, false);
        setUpdateLastCommandTime(false);
    }

    @Override
    protected BaseResult execute() {
        var result = ContentResultFactory.getGetCorsPolicyResult();
        var port = Integer.valueOf(form.getPort());
        var policy = port == Services.standardWebPort(form.getServiceName()) ? contentWebAddressCorsPolicyUtil.getContentWebAddressCorsPolicy(form) : null;

        result.setAllowed(policy != null && port.equals(policy.getService().getLastDetail().getPort()));

        return result;
    }
}
