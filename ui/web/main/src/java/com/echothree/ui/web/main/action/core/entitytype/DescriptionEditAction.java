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

package com.echothree.ui.web.main.action.core.entitytype;

import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.core.common.edit.EntityTypeTranslationEdit;
import com.echothree.control.user.core.common.form.EditEntityTypeTranslationForm;
import com.echothree.control.user.core.common.result.EditEntityTypeTranslationResult;
import com.echothree.control.user.core.common.spec.EntityTypeTranslationSpec;
import com.echothree.ui.web.main.framework.AttributeConstants;
import com.echothree.ui.web.main.framework.MainBaseEditAction;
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
    path = "/Core/EntityType/DescriptionEdit",
    mappingClass = SecureActionMapping.class,
    name = "EntityTypeTranslationEdit",
    properties = {
        @SproutProperty(property = "secure", value = "true")
    },
    forwards = {
        @SproutForward(name = "Display", path = "/action/Core/EntityType/Description", redirect = true),
        @SproutForward(name = "Form", path = "/core/entitytype/descriptionEdit.jsp")
    }
)
public class DescriptionEditAction
        extends MainBaseEditAction<DescriptionEditActionForm, EntityTypeTranslationSpec, EntityTypeTranslationEdit, EditEntityTypeTranslationForm, EditEntityTypeTranslationResult> {
    
    @Override
    protected EntityTypeTranslationSpec getSpec(HttpServletRequest request, DescriptionEditActionForm actionForm)
            throws NamingException {
        var spec = CoreUtil.getHome().getEntityTypeTranslationSpec();
        
        spec.setComponentVendorName(findParameter(request, ParameterConstants.COMPONENT_VENDOR_NAME, actionForm.getComponentVendorName()));
        spec.setEntityTypeName(findParameter(request, ParameterConstants.ENTITY_TYPE_NAME, actionForm.getEntityTypeName()));
        spec.setLanguageIsoName(findParameter(request, ParameterConstants.LANGUAGE_ISO_NAME, actionForm.getLanguageIsoName()));
        
        return spec;
    }
    
    @Override
    protected EntityTypeTranslationEdit getEdit(HttpServletRequest request, DescriptionEditActionForm actionForm)
            throws NamingException {
        var edit = CoreUtil.getHome().getEntityTypeTranslationEdit();

        edit.setDescription(actionForm.getDescription());
        edit.setGuidanceMimeTypeName(actionForm.getGuidanceMimeTypeChoice());
        edit.setGuidance(actionForm.getGuidance());

        return edit;
    }
    
    @Override
    protected EditEntityTypeTranslationForm getForm()
            throws NamingException {
        return CoreUtil.getHome().getEditEntityTypeTranslationForm();
    }
    
    @Override
    protected void setupActionForm(HttpServletRequest request, DescriptionEditActionForm actionForm, EditEntityTypeTranslationResult result, EntityTypeTranslationSpec spec, EntityTypeTranslationEdit edit) {
        actionForm.setComponentVendorName(spec.getComponentVendorName());
        actionForm.setEntityTypeName(spec.getEntityTypeName());
        actionForm.setLanguageIsoName(spec.getLanguageIsoName());
        actionForm.setDescription(edit.getDescription());
        actionForm.setGuidanceMimeTypeChoice(edit.getGuidanceMimeTypeName());
        actionForm.setGuidance(edit.getGuidance());
    }
    
    @Override
    protected CommandResult doEdit(HttpServletRequest request, EditEntityTypeTranslationForm commandForm)
            throws Exception {
        return CoreUtil.getHome().editEntityTypeTranslation(getUserVisitPK(request), commandForm);
    }
    
    @Override
    public void setupForwardParameters(DescriptionEditActionForm actionForm, Map<String, String> parameters) {
        parameters.put(ParameterConstants.COMPONENT_VENDOR_NAME, actionForm.getComponentVendorName());
        parameters.put(ParameterConstants.ENTITY_TYPE_NAME, actionForm.getEntityTypeName());
    }
    
    @Override
    protected void setupTransferForForm(HttpServletRequest request, DescriptionEditActionForm actionForm, EditEntityTypeTranslationResult result) {
        request.setAttribute(AttributeConstants.ENTITY_TYPE_TRANSLATION, result.getEntityTypeTranslation());
    }

}
