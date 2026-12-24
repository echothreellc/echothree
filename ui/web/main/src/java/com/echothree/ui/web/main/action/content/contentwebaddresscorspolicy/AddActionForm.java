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

package com.echothree.ui.web.main.action.content.contentwebaddresscorspolicy;

import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.model.control.core.common.Services;
import com.echothree.model.control.core.common.choice.ServiceChoicesBean;
import com.echothree.view.client.web.struts.BaseActionForm;
import com.echothree.view.client.web.struts.sprout.annotation.SproutForm;
import java.util.List;
import javax.naming.NamingException;
import org.apache.struts.util.LabelValueBean;

@SproutForm(name="ContentWebAddressCorsPolicyAdd")
public class AddActionForm
        extends BaseActionForm {

    private ServiceChoicesBean serviceChoices;

    private String contentWebAddressName;
    private String serviceChoice;

    private void setupServiceChoices() {
        if(serviceChoices == null) {
            try {
                var commandForm = CoreUtil.getHome().getGetServiceChoicesForm();

                commandForm.setDefaultServiceChoice(serviceChoice);
                commandForm.setAllowNullChoice(String.valueOf(false));

                var commandResult = CoreUtil.getHome().getServiceChoices(userVisitPK, commandForm);
                if(!commandResult.hasErrors()) {
                    serviceChoices = commandResult.getExecutionResult().getResult().getServiceChoices();
                }
            } catch (NamingException ne) {
                // failed, serviceChoices remains null, no default
            }
        }

        if(serviceChoices != null && serviceChoice == null) {
            var defaultService = serviceChoices.getDefaultValue();
            var values = serviceChoices.getValues();

            if(values.contains(Services.HTTPS.name())) {
                serviceChoice = Services.HTTPS.name();
            } else if(Services.isCorsService(defaultService) && values.contains(defaultService)) {
                serviceChoice = defaultService;
            }
        }
    }

    public String getContentWebAddressName() {
        return contentWebAddressName;
    }

    public void setContentWebAddressName(String contentWebAddressName) {
        this.contentWebAddressName = contentWebAddressName;
    }

    public List<LabelValueBean> getServiceChoices() {
        List<LabelValueBean> choices = List.of();

        setupServiceChoices();
        if(serviceChoices != null) {
            choices = convertChoices(serviceChoices).stream()
                    .filter(choice -> Services.isCorsService(choice.getValue()))
                    .toList();
        }

        return choices;
    }

    public void setServiceChoice(String serviceChoice) {
        this.serviceChoice = serviceChoice;
    }

    public String getServiceChoice() {
        setupServiceChoices();

        return serviceChoice;
    }
}
