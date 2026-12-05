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

package com.echothree.ui.web.main.action.core.entitylistitem;

import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.model.control.core.common.MimeTypeUsageTypes;
import com.echothree.model.control.core.common.choice.MimeTypeChoicesBean;
import com.echothree.view.client.web.struts.BaseActionForm;
import com.echothree.view.client.web.struts.sprout.annotation.SproutForm;
import java.util.List;
import javax.naming.NamingException;
import org.apache.struts.util.LabelValueBean;

@SproutForm(name="EntityListItemTranslationEdit")
public class DescriptionEditActionForm
        extends BaseActionForm {
    
    private String componentVendorName;
    private String entityTypeName;
    private String entityAttributeName;
    private String entityListItemName;
    private String languageIsoName;
    private String description;
    private MimeTypeChoicesBean guidanceMimeTypeChoices;
    private String guidanceMimeTypeChoice;
    private String guidance;
    
    public String getComponentVendorName() {
        return componentVendorName;
    }
    
    public void setComponentVendorName(String componentVendorName) {
        this.componentVendorName = componentVendorName;
    }
    
    public String getEntityTypeName() {
        return entityTypeName;
    }
    
    public void setEntityTypeName(String entityTypeName) {
        this.entityTypeName = entityTypeName;
    }
    
    public String getEntityAttributeName() {
        return entityAttributeName;
    }
    
    public void setEntityAttributeName(String entityAttributeName) {
        this.entityAttributeName = entityAttributeName;
    }
    
    public String getEntityListItemName() {
        return entityListItemName;
    }
    
    public void setEntityListItemName(String entityListItemName) {
        this.entityListItemName = entityListItemName;
    }
    
    public String getLanguageIsoName() {
        return languageIsoName;
    }
    
    public void setLanguageIsoName(String languageIsoName) {
        this.languageIsoName = languageIsoName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }

    public List<LabelValueBean> getGuidanceMimeTypeChoices() throws NamingException {
        if(guidanceMimeTypeChoices == null) {
            var coreService = CoreUtil.getHome();
            var commandForm = coreService.getGetMimeTypeChoicesForm();

            commandForm.setDefaultMimeTypeChoice(guidanceMimeTypeChoice);
            commandForm.setAllowNullChoice("true");
            commandForm.setMimeTypeUsageTypeName(MimeTypeUsageTypes.TEXT.name());

            var commandResult = coreService.getMimeTypeChoices(userVisitPK, commandForm);
            if(!commandResult.hasErrors()) {
                guidanceMimeTypeChoices = commandResult.getResult().getMimeTypeChoices();
            }
        }

        return convertChoicesOrEmptyChoice(guidanceMimeTypeChoices);
    }

    public String getGuidanceMimeTypeChoice() {
        return guidanceMimeTypeChoice;
    }

    public void setGuidanceMimeTypeChoice(String guidanceMimeTypeChoice) {
        this.guidanceMimeTypeChoice = guidanceMimeTypeChoice;
    }

    public String getGuidance() {
        return guidance;
    }

    public void setGuidance(String guidance) {
        this.guidance = guidance;
    }

}
