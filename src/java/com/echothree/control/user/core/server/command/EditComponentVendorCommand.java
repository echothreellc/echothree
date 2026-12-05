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

package com.echothree.control.user.core.server.command;

import com.echothree.control.user.core.common.edit.ComponentVendorEdit;
import com.echothree.control.user.core.common.edit.CoreEditFactory;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.control.user.core.common.result.EditComponentVendorResult;
import com.echothree.control.user.core.common.spec.ComponentVendorUniversalSpec;
import com.echothree.model.control.core.server.logic.ComponentVendorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.core.server.entity.MimeType;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseEditCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class EditComponentVendorCommand
        extends BaseEditCommand<ComponentVendorUniversalSpec, ComponentVendorEdit, EditComponentVendorResult, ComponentVendor, ComponentVendor> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> SPEC_FIELD_DEFINITIONS;
    private final static List<FieldDefinition> EDIT_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ComponentVendor.name(), SecurityRoles.Edit.name())
                ))
        ));
        
        SPEC_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("EntityRef", FieldType.ENTITY_REF, false, null, null),
                new FieldDefinition("Uuid", FieldType.UUID, false, null, null)
        );
        
        EDIT_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("ComponentVendorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("Description", FieldType.STRING, false, 1L, 132L),
                new FieldDefinition("GuidanceMimeTypeName", FieldType.MIME_TYPE, false, null, null),
                new FieldDefinition("Guidance", FieldType.STRING, false, null, null)
        );
    }
    
    @Inject
    ComponentVendorLogic componentVendorLogic;

    private MimeType guidanceMimeType;

    /** Creates a new instance of EditComponentVendorCommand */
    public EditComponentVendorCommand() {
        super(COMMAND_SECURITY_DEFINITION, SPEC_FIELD_DEFINITIONS, EDIT_FIELD_DEFINITIONS);
    }
    
    @Override
    public EditComponentVendorResult getResult() {
        return CoreResultFactory.getEditComponentVendorResult();
    }

    @Override
    public ComponentVendorEdit getEdit() {
        return CoreEditFactory.getComponentVendorEdit();
    }

    @Override
    public ComponentVendor getEntity(EditComponentVendorResult result) {
        var componentVendor = componentVendorLogic.getComponentVendorByUniversalSpec(this, spec,
                editModeToEntityPermission(editMode));

        if(componentVendor != null) {
            result.setComponentVendor(componentControl.getComponentVendorTransfer(getUserVisit(), componentVendor));
        }

        return componentVendor;
    }

    @Override
    public ComponentVendor getLockEntity(ComponentVendor componentVendor) {
        return componentVendor;
    }

    @Override
    public void fillInResult(EditComponentVendorResult result, ComponentVendor componentVendor) {
        result.setComponentVendor(componentControl.getComponentVendorTransfer(getUserVisit(), componentVendor));
    }

    @Override
    public void doLock(ComponentVendorEdit edit, ComponentVendor componentVendor) {
        var componentVendorDetail = componentVendor.getLastDetail();
        var guidanceMimeType = componentVendorDetail.getGuidanceMimeType();

        edit.setComponentVendorName(componentVendorDetail.getComponentVendorName());
        edit.setDescription(componentVendorDetail.getDescription());
        edit.setGuidanceMimeTypeName(guidanceMimeType == null ? null : guidanceMimeType.getLastDetail().getMimeTypeName());
        edit.setGuidance(componentVendorDetail.getGuidance());
    }

    @Override
    public void canEdit(ComponentVendor componentVendor) {
        componentVendorLogic.checkComponentVendorCanBeEdited(this, componentVendor, getPartyTypeName());
    }

    @Override
    public void canUpdate(ComponentVendor componentVendor) {
        componentVendorLogic.validateComponentVendorUpdate(this, componentVendor, edit.getComponentVendorName());
        guidanceMimeType = componentVendorLogic.checkGuidance(this, edit.getGuidanceMimeTypeName(), edit.getGuidance());
    }

    @Override
    public void doUpdate(ComponentVendor componentVendor) {
        componentVendorLogic.updateComponentVendor(componentVendor, edit.getComponentVendorName(), edit.getDescription(),
                guidanceMimeType, edit.getGuidance(), getPartyPK());
    }
    
}
