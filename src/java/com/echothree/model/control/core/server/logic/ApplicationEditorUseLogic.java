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

import com.echothree.control.user.core.common.spec.ApplicationEditorUseUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownApplicationEditorUseNameException;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationEditorUse;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationEditorUseLogic
        extends BaseLogic {

    @Inject
    protected ApplicationControl applicationControl;

    @Inject
    protected ApplicationLogic applicationLogic;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ApplicationEditorUseLogic() {
        super();
    }

    public ApplicationEditorUse getApplicationEditorUseByName(final ExecutionErrorAccumulator eea, final Application application,
            final String applicationEditorUseName, final EntityPermission entityPermission) {
        var applicationEditorUse = applicationControl.getApplicationEditorUseByName(application, applicationEditorUseName, entityPermission);

        if(applicationEditorUse == null) {
            handleExecutionError(UnknownApplicationEditorUseNameException.class, eea, ExecutionErrors.UnknownApplicationEditorUseName.name(),
                    application.getLastDetail().getApplicationName(), applicationEditorUseName);
        }

        return applicationEditorUse;
    }

    public ApplicationEditorUse getApplicationEditorUseByName(final ExecutionErrorAccumulator eea, final Application application,
            final String applicationEditorUseName) {
        return getApplicationEditorUseByName(eea, application, applicationEditorUseName, EntityPermission.READ_ONLY);
    }

    public ApplicationEditorUse getApplicationEditorUseByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationEditorUseUniversalSpec universalSpec, final EntityPermission entityPermission) {
        ApplicationEditorUse applicationEditorUse = null;
        var applicationName = universalSpec.getApplicationName();
        var applicationEditorUseName = universalSpec.getApplicationEditorUseName();
        var entitySpecCount = entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        if(applicationName != null && applicationEditorUseName != null && entitySpecCount == 0) {
            var application = applicationLogic.getApplicationByName(eea, applicationName);

            if(eea == null || !eea.hasExecutionErrors()) {
                applicationEditorUse = getApplicationEditorUseByName(eea, application, applicationEditorUseName, entityPermission);
            }
        } else if(applicationName == null && applicationEditorUseName == null && entitySpecCount == 1) {
            var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                    ComponentVendors.ECHO_THREE.name(), EntityTypes.ApplicationEditorUse.name());

            if(eea == null || !eea.hasExecutionErrors()) {
                applicationEditorUse = applicationControl.getApplicationEditorUseByEntityInstance(entityInstance, entityPermission);
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return applicationEditorUse;
    }

    public ApplicationEditorUse getApplicationEditorUseByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationEditorUseUniversalSpec universalSpec) {
        return getApplicationEditorUseByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public ApplicationEditorUse getApplicationEditorUseByUniversalSpecForUpdate(final ExecutionErrorAccumulator eea,
            final ApplicationEditorUseUniversalSpec universalSpec) {
        return getApplicationEditorUseByUniversalSpec(eea, universalSpec, EntityPermission.READ_WRITE);
    }

}
