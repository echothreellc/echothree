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

import com.echothree.control.user.core.common.form.GetEditorDescriptionsForm;
import com.echothree.control.user.core.common.result.CoreResultFactory;
import com.echothree.model.control.core.server.control.EditorControl;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.party.server.control.PartyControl;
import com.echothree.model.control.party.server.logic.LanguageLogic;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.core.server.entity.Editor;
import com.echothree.model.data.core.server.entity.EditorDescription;
import com.echothree.model.data.core.server.factory.EditorDescriptionFactory;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.BasePaginatedMultipleEntitiesCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import java.util.Collection;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class GetEditorDescriptionsCommand
        extends BasePaginatedMultipleEntitiesCommand<EditorDescription, GetEditorDescriptionsForm> {
    
    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    private final static List<FieldDefinition> FORM_FIELD_DEFINITIONS;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.Editor.name(), SecurityRoles.Description.name())
                ))
        ));
        
        FORM_FIELD_DEFINITIONS = List.of(
                new FieldDefinition("EditorName", FieldType.ENTITY_NAME, false, null, null),
                new FieldDefinition("LanguageIsoName", FieldType.ENTITY_NAME, false, null, null)
        );
    }

    @Inject
    EditorControl editorControl;

    @Inject
    PartyControl partyControl;

    @Inject
    EditorLogic editorLogic;

    @Inject
    LanguageLogic languageLogic;

    /** Creates a new instance of GetEditorDescriptionsCommand */
    public GetEditorDescriptionsCommand() {
        super(COMMAND_SECURITY_DEFINITION, FORM_FIELD_DEFINITIONS, true);
    }

    private Editor editor;
    private Language language;

    @Override
    protected void handleForm() {
        var editorName = form.getEditorName();
        var languageIsoName = form.getLanguageIsoName();

        if(editorName != null && languageIsoName == null) {
            editor = editorLogic.getEditorByName(this, editorName);
        } else if(editorName == null && languageIsoName != null) {
            language = languageLogic.getLanguageByName(this, languageIsoName);
        } else {
            addExecutionError(ExecutionErrors.InvalidParameterCount.name());
        }
    }

    @Override
    protected Long getTotalEntities() {
        Long totalEntities = null;

        if(!hasExecutionErrors()) {
            totalEntities = editor == null ? editorControl.countEditorDescriptionsByLanguage(language)
                    : editorControl.countEditorDescriptionsByEditor(editor);
        }

        return totalEntities;
    }

    @Override
    protected Collection<EditorDescription> getEntities() {
        Collection<EditorDescription> editorDescriptions = null;

        if(!hasExecutionErrors()) {
            editorDescriptions = editor == null ? editorControl.getEditorDescriptionsByLanguage(language)
                    : editorControl.getEditorDescriptionsByEditor(editor);
        }

        return editorDescriptions;
    }

    @Override
    protected BaseResult getResult(Collection<EditorDescription> editorDescriptions) {
        var result = CoreResultFactory.getGetEditorDescriptionsResult();

        if(editorDescriptions != null) {
            var userVisit = getUserVisit();

            if(editor != null) {
                result.setEditor(editorControl.getEditorTransfer(userVisit, editor));
            }

            if(language != null) {
                result.setLanguage(partyControl.getLanguageTransfer(userVisit, language));
            }

            if(session.hasLimit(EditorDescriptionFactory.class)) {
                result.setEditorDescriptionCount(getTotalEntities());
            }

            result.setEditorDescriptions(editorControl.getEditorDescriptionTransfers(userVisit, editorDescriptions));
        }

        return result;
    }
    
}
