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

import com.echothree.control.user.core.common.spec.ApplicationEditorUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownApplicationEditorException;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.model.data.core.server.entity.Editor;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationEditorLogic
        extends BaseLogic {

    @Inject
    protected ApplicationControl applicationControl;

    @Inject
    protected ApplicationLogic applicationLogic;

    @Inject
    protected EditorLogic editorLogic;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ApplicationEditorLogic() {
        super();
    }

    public ApplicationEditor getApplicationEditor(final ExecutionErrorAccumulator eea, final Application application, final Editor editor,
            final EntityPermission entityPermission) {
        var applicationEditor = applicationControl.getApplicationEditor(application, editor, entityPermission);

        if(applicationEditor == null) {
            handleExecutionError(UnknownApplicationEditorException.class, eea, ExecutionErrors.UnknownApplicationEditor.name(),
                    application.getLastDetail().getApplicationName(), editor.getLastDetail().getEditorName());
        }

        return applicationEditor;
    }

    public ApplicationEditor getApplicationEditor(final ExecutionErrorAccumulator eea, final Application application, final Editor editor) {
        return getApplicationEditor(eea, application, editor, EntityPermission.READ_ONLY);
    }

    public ApplicationEditor getApplicationEditorByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationEditorUniversalSpec universalSpec, final EntityPermission entityPermission) {
        ApplicationEditor applicationEditor = null;
        var applicationName = universalSpec.getApplicationName();
        var editorName = universalSpec.getEditorName();
        var entitySpecCount = entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        if(applicationName != null && editorName != null && entitySpecCount == 0) {
            var application = applicationLogic.getApplicationByName(eea, applicationName);
            var editor = editorLogic.getEditorByName(eea, editorName);

            if(eea == null || !eea.hasExecutionErrors()) {
                applicationEditor = getApplicationEditor(eea, application, editor, entityPermission);
            }
        } else if(applicationName == null && editorName == null && entitySpecCount == 1) {
            var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                    ComponentVendors.ECHO_THREE.name(), EntityTypes.ApplicationEditor.name());

            if(eea == null || !eea.hasExecutionErrors()) {
                applicationEditor = applicationControl.getApplicationEditorByEntityInstance(entityInstance, entityPermission);
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return applicationEditor;
    }

    public ApplicationEditor getApplicationEditorByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationEditorUniversalSpec universalSpec) {
        return getApplicationEditorByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public ApplicationEditor getApplicationEditorByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ApplicationEditorUniversalSpec universalSpec) {
        return getApplicationEditorByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

}
