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

import com.echothree.control.user.core.common.spec.ApplicationViewSpec;
import com.echothree.control.user.core.common.spec.ApplicationViewUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.DuplicateApplicationViewNameException;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownApplicationViewNameException;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.party.common.exception.ApplicationViewHasActiveCamerasException;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraPreferenceControl;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationViewLogic
        extends BaseLogic {

    @Inject
    protected ApplicationControl applicationControl;

    @Inject
    protected PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    protected PartyApplicationViewCameraPreferenceControl partyApplicationViewCameraPreferenceControl;


    @Inject
    protected ApplicationLogic applicationLogic;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected ApplicationViewLogic() {
        super();
    }

    public void createApplicationView(final ExecutionErrorAccumulator eea, final Application application,
            final String applicationViewName, final Boolean requiresContext, final EntityType contextEntityType, final BasePK createdBy) {
        if(applicationControl.getApplicationViewByName(application, applicationViewName, EntityPermission.READ_WRITE) == null) {
            applicationControl.createApplicationView(application, applicationViewName, requiresContext, contextEntityType, createdBy);
        } else {
            handleExecutionError(DuplicateApplicationViewNameException.class, eea, ExecutionErrors.DuplicateApplicationViewName.name(),
                    application.getLastDetail().getApplicationName(), applicationViewName);
        }
    }

    public void checkRequiresContext(final ExecutionErrorAccumulator eea, final ApplicationView applicationView,
            final Boolean requiresContext) {
        var applicationViewDetail = applicationView.getLastDetailForUpdate();

        if(!requiresContext.equals(applicationViewDetail.getRequiresContext())
                && (partyApplicationViewCameraControl.hasActiveCamerasForUpdate(applicationView)
                || partyApplicationViewCameraPreferenceControl.hasActivePreferencesForUpdate(applicationView))) {
            handleExecutionError(ApplicationViewHasActiveCamerasException.class, eea, ExecutionErrors.ApplicationViewHasActiveCameras.name(),
                    applicationViewDetail.getApplication().getLastDetail().getApplicationName(), applicationViewDetail.getApplicationViewName());
        }
    }

    public void checkApplicationViewName(final ExecutionErrorAccumulator eea, final ApplicationView applicationView,
            final String applicationViewName) {
        var applicationViewDetail = applicationView.getLastDetail();
        if(!applicationViewName.equals(applicationViewDetail.getApplicationViewName())) {
            var application = applicationViewDetail.getApplication();
            var duplicateApplicationView = applicationControl.getApplicationViewByName(application, applicationViewName, EntityPermission.READ_WRITE);

            if(duplicateApplicationView != null && !applicationView.equals(duplicateApplicationView)) {
                handleExecutionError(DuplicateApplicationViewNameException.class, eea, ExecutionErrors.DuplicateApplicationViewName.name(),
                        application.getLastDetail().getApplicationName(), applicationViewName);
            }
        }
    }

    public ApplicationView getApplicationViewByName(final ExecutionErrorAccumulator eea, final Application application,
            final String applicationViewName, final EntityPermission entityPermission) {
        var applicationView = applicationControl.getApplicationViewByName(application, applicationViewName, entityPermission);

        if(applicationView == null) {
            handleExecutionError(UnknownApplicationViewNameException.class, eea, ExecutionErrors.UnknownApplicationViewName.name(),
                    application.getLastDetail().getApplicationName(), applicationViewName);
        }

        return applicationView;
    }

    public ApplicationView getApplicationViewByName(final ExecutionErrorAccumulator eea, final Application application,
            final String applicationViewName) {
        return getApplicationViewByName(eea, application, applicationViewName, EntityPermission.READ_ONLY);
    }

    public ApplicationView getApplicationViewByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationViewUniversalSpec universalSpec, final EntityPermission entityPermission) {
        var applicationName = universalSpec.getApplicationName();
        var applicationViewName = universalSpec.getApplicationViewName();
        var entitySpecCount = entityInstanceLogic.countPossibleEntitySpecs(universalSpec);
        ApplicationView applicationView = null;

        if(applicationName != null && applicationViewName != null && entitySpecCount == 0) {
            var application = applicationLogic.getApplicationByName(eea, applicationName, entityPermission);

            if(application != null) {
                applicationView = getApplicationViewByName(eea, application, applicationViewName, entityPermission);
            }
        } else if(applicationName == null && applicationViewName == null && entitySpecCount == 1) {
            var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                    ComponentVendors.ECHO_THREE.name(), EntityTypes.ApplicationView.name());

            if(entityInstance != null) {
                applicationView = applicationControl.getApplicationViewByEntityInstance(entityInstance, entityPermission);

                if(applicationView == null) {
                    handleExecutionError(UnknownApplicationViewNameException.class, eea, ExecutionErrors.UnknownApplicationViewName.name(),
                            universalSpec.getEntityRef() == null ? universalSpec.getUuid() : universalSpec.getEntityRef());
                } else if(applicationView.getActiveDetail() == null) {
                    var applicationViewDetail = applicationView.getLastDetail();

                    handleExecutionError(UnknownApplicationViewNameException.class, eea, ExecutionErrors.UnknownApplicationViewName.name(),
                            applicationViewDetail.getApplication().getLastDetail().getApplicationName(), applicationViewDetail.getApplicationViewName());
                    applicationView = null;
                }
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return applicationView;
    }

    public ApplicationView getApplicationViewByUniversalSpec(final ExecutionErrorAccumulator eea,
            final ApplicationViewUniversalSpec universalSpec) {
        return getApplicationViewByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public ApplicationView getApplicationView(final ExecutionErrorAccumulator eea, final ApplicationViewSpec spec,
            final EntityPermission entityPermission) {
        var application = applicationLogic.getApplicationByName(eea, spec.getApplicationName(), entityPermission);

        return application == null ? null
                : getApplicationViewByName(eea, application, spec.getApplicationViewName(), entityPermission);
    }

}
