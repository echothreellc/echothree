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

import com.echothree.control.user.core.common.spec.ApplicationUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.DuplicateApplicationNameException;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownApplicationNameException;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationLogic
        extends BaseLogic {

    @Inject
    protected ApplicationControl applicationControl;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ApplicationLogic() {
        super();
    }

    public Application createApplication(final ExecutionErrorAccumulator eea, final String applicationName,
            final Boolean isDefault, final Integer sortOrder, final Language language, final String description, final BasePK createdBy) {
        var application = applicationControl.getApplicationByName(applicationName);

        if(application == null) {
            application = applicationControl.createApplication(applicationName, isDefault, sortOrder, createdBy);

            if(description != null) {
                applicationControl.createApplicationDescription(application, language, description, createdBy);
            }
        } else {
            handleExecutionError(DuplicateApplicationNameException.class, eea, ExecutionErrors.DuplicateApplicationName.name(), applicationName);
        }

        return application;
    }
    
    public Application getApplicationByName(final ExecutionErrorAccumulator eea, final String applicationName,
            final EntityPermission entityPermission) {
        var application = applicationControl.getApplicationByName(applicationName, entityPermission);

        if(application == null) {
            handleExecutionError(UnknownApplicationNameException.class, eea, ExecutionErrors.UnknownApplicationName.name(), applicationName);
        }

        return application;
    }

    public Application getApplicationByName(final ExecutionErrorAccumulator eea, final String applicationName) {
        return getApplicationByName(eea, applicationName, EntityPermission.READ_ONLY);
    }

    public Application getApplicationByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationUniversalSpec universalSpec, final EntityPermission entityPermission) {
        Application application = null;
        var applicationName = universalSpec.getApplicationName();
        var parameterCount = (applicationName == null ? 0 : 1) + entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        switch(parameterCount) {
            case 1 -> {
                if(applicationName == null) {
                    var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                            ComponentVendors.ECHO_THREE.name(), EntityTypes.Application.name());

                    if(eea == null || !eea.hasExecutionErrors()) {
                        application = applicationControl.getApplicationByEntityInstance(entityInstance, entityPermission);
                    }
                } else {
                    application = getApplicationByName(eea, applicationName, entityPermission);
                }
            }
            default ->
                    handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return application;
    }

    public Application getApplicationByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationUniversalSpec universalSpec) {
        return getApplicationByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }
}
