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

import com.echothree.control.user.core.common.form.CreateEditorForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class CreateEditorCommand
        extends BaseSimpleCommand<CreateEditorForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Editor.name(), SecurityRoles.Create.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EditorName", FieldType.ENTITY_NAME, true, null, null),
                new FieldDefinition("HasDimensions", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("MinimumHeight", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("MinimumWidth", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("MaximumHeight", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("MaximumWidth", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("DefaultHeight", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("DefaultWidth", FieldType.UNSIGNED_INTEGER, false, null, null),
                new FieldDefinition("IsDefault", FieldType.BOOLEAN, true, null, null),
                new FieldDefinition("SortOrder", FieldType.SIGNED_INTEGER, true, null, null),
                new FieldDefinition("Description", FieldType.STRING, false, 1L, 132L)
        );
    }

    @Inject
    EditorLogic editorLogic;

    /** Creates a new instance of CreateEditorCommand */
    public CreateEditorCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, false);
    }
    
    @Override
    protected BaseResult execute() {
        var result = CoreResultFactory.getCreateEditorResult();
        var editorName = form.getEditorName();
        var hasDimensions = Boolean.valueOf(form.getHasDimensions());
        var minimumHeightInput = form.getMinimumHeight();
        var minimumHeight = minimumHeightInput == null ? null : Integer.valueOf(minimumHeightInput);
        var minimumWidthInput = form.getMinimumWidth();
        var minimumWidth = minimumWidthInput == null ? null : Integer.valueOf(minimumWidthInput);
        var maximumHeightInput = form.getMaximumHeight();
        var maximumHeight = maximumHeightInput == null ? null : Integer.valueOf(maximumHeightInput);
        var maximumWidthInput = form.getMaximumWidth();
        var maximumWidth = maximumWidthInput == null ? null : Integer.valueOf(maximumWidthInput);
        var defaultHeightInput = form.getDefaultHeight();
        var defaultHeight = defaultHeightInput == null ? null : Integer.valueOf(defaultHeightInput);
        var defaultWidthInput = form.getDefaultWidth();
        var defaultWidth = defaultWidthInput == null ? null : Integer.valueOf(defaultWidthInput);
        var isDefault = Boolean.valueOf(form.getIsDefault());
        var sortOrder = Integer.valueOf(form.getSortOrder());
        var description = form.getDescription();

        var editor = editorLogic.createEditor(this, editorName, hasDimensions, minimumHeight, minimumWidth, maximumHeight, maximumWidth,
                defaultHeight, defaultWidth, isDefault, sortOrder, getPreferredLanguage(), description, getPartyPK());
        
        if(editor != null) {
            result.setEntityRef(editor.getPrimaryKey().getEntityRef());
            result.setEditorName(editor.getLastDetail().getEditorName());
        }

        return result;
    }
    
}
