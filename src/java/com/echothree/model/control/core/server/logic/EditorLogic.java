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

package com.echothree.model.control.core.server.logic;

import com.echothree.control.user.core.common.spec.EditorUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.DuplicateEditorNameException;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownEditorNameException;
import com.echothree.model.control.core.server.control.EditorControl;
import com.echothree.model.data.core.server.entity.Editor;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EditorLogic
        extends BaseLogic {

    @Inject
    protected EditorControl editorControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected EditorLogic() {
        super();
    }

    public Editor createEditor(final ExecutionErrorAccumulator eea, final String editorName, final Boolean hasDimensions,
            final Integer minimumHeight, final Integer minimumWidth, final Integer maximumHeight, final Integer maximumWidth,
            final Integer defaultHeight, final Integer defaultWidth, final Boolean isDefault, final Integer sortOrder,
            final Language language, final String description, final BasePK createdBy) {
        var editor = editorControl.getEditorByName(editorName);

        if(editor == null) {
            editor = editorControl.createEditor(editorName, hasDimensions, minimumHeight, minimumWidth, maximumHeight, maximumWidth,
                    defaultHeight, defaultWidth, isDefault, sortOrder, createdBy);

            if(description != null) {
                editorControl.createEditorDescription(editor, language, description, createdBy);
            }
        } else {
            handleExecutionError(DuplicateEditorNameException.class, eea, ExecutionErrors.DuplicateEditorName.name(), editorName);
        }

        return editor;
    }

    public Editor getEditorByName(final ExecutionErrorAccumulator eea, final String editorName,
            final EntityPermission entityPermission) {
        var editor = editorControl.getEditorByName(editorName, entityPermission);

        if(editor == null) {
            handleExecutionError(UnknownEditorNameException.class, eea, ExecutionErrors.UnknownEditorName.name(), editorName);
        }

        return editor;
    }

    public Editor getEditorByName(final ExecutionErrorAccumulator eea, final String editorName) {
        return getEditorByName(eea, editorName, EntityPermission.READ_ONLY);
    }

    public Editor getEditorByUniversalSpec(final ExecutionErrorAccumulator eea,
            final EditorUniversalSpec universalSpec, final EntityPermission entityPermission) {
        Editor editor = null;
        var editorName = universalSpec.getEditorName();
        var parameterCount = (editorName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(editorName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.Editor.name());

                    if(eea == null || !eea.hasExecutionErrors()) {
                        editor = editorControl.getEditorByEntityInstance(entityInstance, entityPermission);
                    }
                } else {
                    editor = getEditorByName(eea, editorName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return editor;
    }

    public Editor getEditorByUniversalSpec(final ExecutionErrorAccumulator eea,
            final EditorUniversalSpec universalSpec) {
        return getEditorByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }
}
