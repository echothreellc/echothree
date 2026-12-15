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

package com.echothree.ui.web.main.action.content.contentwebaddresscorspolicy;

import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.ui.web.main.framework.AttributeConstants;
import com.echothree.ui.web.main.framework.MainBaseAddAction;
import com.echothree.ui.web.main.framework.ParameterConstants;
import com.echothree.util.common.command.CommandResult;
import com.echothree.view.client.web.struts.sprout.annotation.SproutAction;
import com.echothree.view.client.web.struts.sprout.annotation.SproutForward;
import com.echothree.view.client.web.struts.sprout.annotation.SproutProperty;
import com.echothree.view.client.web.struts.sslext.config.SecureActionMapping;
import java.util.Map;
import javax.naming.NamingException;
import javax.servlet.http.HttpServletRequest;

@SproutAction(
    path = "/Content/ContentWebAddressCorsPolicy/Add",
    mappingClass = SecureActionMapping.class,
    name = "ContentWebAddressCorsPolicyAdd",
    properties = {
        @SproutProperty(property = "secure", value = "true")
    },
    forwards = {
        @SproutForward(name = "Display", path = "/action/Content/ContentWebAddressCorsPolicy/Main", redirect = true),
        @SproutForward(name = "Form", path = "/content/contentwebaddresscorspolicy/add.jsp")
    }
)
public class AddAction
        extends MainBaseAddAction<AddActionForm> {

    @Override
    public void setupParameters(AddActionForm actionForm, HttpServletRequest request) {
        actionForm.setContentWebAddressName(findParameter(request, ParameterConstants.CONTENT_WEB_ADDRESS_NAME, actionForm.getContentWebAddressName()));
    }

    @Override
    public void setupTransfer(AddActionForm actionForm, HttpServletRequest request) {
        request.setAttribute(AttributeConstants.CONTENT_WEB_ADDRESS_NAME, actionForm.getContentWebAddressName());
    }

    @Override
    public CommandResult doAdd(AddActionForm actionForm, HttpServletRequest request)
            throws NamingException {
        var commandForm = ContentUtil.getHome().getCreateContentWebAddressCorsPolicyForm();

        commandForm.setContentWebAddressName(actionForm.getContentWebAddressName());
        commandForm.setServiceName(actionForm.getServiceChoice());

        return ContentUtil.getHome().createContentWebAddressCorsPolicy(getUserVisitPK(request), commandForm);
    }

    @Override
    public void setupForwardParameters(AddActionForm actionForm, Map<String, String> parameters) {
        parameters.put(ParameterConstants.CONTENT_WEB_ADDRESS_NAME, actionForm.getContentWebAddressName());
    }

}
