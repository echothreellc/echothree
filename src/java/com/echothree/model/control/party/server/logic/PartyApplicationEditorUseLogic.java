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

package com.echothree.model.control.party.server.logic;


import com.echothree.control.user.party.common.spec.PartyApplicationEditorUseUniversalSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.server.control.ApplicationControl;
import com.echothree.model.control.core.server.logic.ApplicationEditorLogic;
import com.echothree.model.control.core.server.logic.ApplicationEditorUseLogic;
import com.echothree.model.control.core.server.logic.ApplicationLogic;
import com.echothree.model.control.core.server.logic.EditorLogic;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.control.party.common.exception.UnknownPartyApplicationEditorUseException;
import com.echothree.model.control.party.server.control.PartyApplicationEditorUseControl;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.model.data.core.server.entity.ApplicationEditorUse;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUse;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUseDetail;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PartyApplicationEditorUseLogic
        extends BaseLogic {

    public record EffectiveSettings(ApplicationEditor applicationEditor, Integer preferredHeight, Integer preferredWidth) { }

    @Inject
    protected ApplicationControl applicationControl;

    @Inject
    protected PartyApplicationEditorUseControl partyApplicationEditorUseControl;

    @Inject
    protected PartyLogic partyLogic;

    @Inject
    protected ApplicationLogic applicationLogic;

    @Inject
    protected ApplicationEditorUseLogic applicationEditorUseLogic;

    @Inject
    protected ApplicationEditorLogic applicationEditorLogic;

    @Inject
    protected EditorLogic editorLogic;

    @Inject
    protected EntityInstanceLogic entityInstanceLogic;

    protected PartyApplicationEditorUseLogic() {
        super();
    }

    public PartyApplicationEditorUse getPartyApplicationEditorUse(final ExecutionErrorAccumulator eea, final Party party,
            final ApplicationEditorUse applicationEditorUse, final EntityPermission entityPermission) {
        var partyApplicationEditorUse = partyApplicationEditorUseControl.getPartyApplicationEditorUse(party, applicationEditorUse, entityPermission);

        if(partyApplicationEditorUse == null) {
            var applicationEditorUseDetail = applicationEditorUse.getLastDetail();

            handleExecutionError(UnknownPartyApplicationEditorUseException.class, eea, ExecutionErrors.UnknownPartyApplicationEditorUse.name(),
                    party.getLastDetail().getPartyName(), applicationEditorUseDetail.getApplication().getLastDetail().getApplicationName(),
                    applicationEditorUseDetail.getApplicationEditorUseName());
        }

        return partyApplicationEditorUse;
    }

    public PartyApplicationEditorUse getPartyApplicationEditorUseByUniversalSpec(final ExecutionErrorAccumulator eea,
            final PartyApplicationEditorUseUniversalSpec universalSpec, final EntityPermission entityPermission, final Party defaultParty) {
        PartyApplicationEditorUse partyApplicationEditorUse = null;
        var partyName = universalSpec.getPartyName();
        var applicationName = universalSpec.getApplicationName();
        var applicationEditorUseName = universalSpec.getApplicationEditorUseName();
        var entitySpecCount = entityInstanceLogic.countPossibleEntitySpecs(universalSpec);

        if((partyName != null || defaultParty != null) && applicationName != null && applicationEditorUseName != null && entitySpecCount == 0) {
            var party = partyName == null ? defaultParty : partyLogic.getPartyByName(eea, partyName);

            if(eea == null || !eea.hasExecutionErrors()) {
                var application = applicationLogic.getApplicationByName(eea, applicationName);

                if(eea == null || !eea.hasExecutionErrors()) {
                    var applicationEditorUse = applicationEditorUseLogic.getApplicationEditorUseByName(eea, application, applicationEditorUseName);

                    if(eea == null || !eea.hasExecutionErrors()) {
                        partyApplicationEditorUse = getPartyApplicationEditorUse(eea, party, applicationEditorUse, entityPermission);
                    }
                }
            }
        } else if(partyName == null && applicationName == null && applicationEditorUseName == null && entitySpecCount == 1) {
            var entityInstance = entityInstanceLogic.getEntityInstance(eea, universalSpec,
                    ComponentVendors.ECHO_THREE.name(), EntityTypes.PartyApplicationEditorUse.name());

            if(eea == null || !eea.hasExecutionErrors()) {
                partyApplicationEditorUse = partyApplicationEditorUseControl.getPartyApplicationEditorUseByEntityInstance(entityInstance, entityPermission);
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }

        return partyApplicationEditorUse;
    }

    public PartyApplicationEditorUse getPartyApplicationEditorUseByUniversalSpec(final ExecutionErrorAccumulator eea,
            final PartyApplicationEditorUseUniversalSpec universalSpec, final EntityPermission entityPermission) {
        return getPartyApplicationEditorUseByUniversalSpec(eea, universalSpec, entityPermission, null);
    }

    public PartyApplicationEditorUse getPartyApplicationEditorUseByUniversalSpec(final ExecutionErrorAccumulator eea,
            final PartyApplicationEditorUseUniversalSpec universalSpec) {
        return getPartyApplicationEditorUseByUniversalSpec(eea, universalSpec, EntityPermission.READ_ONLY);
    }

    public ApplicationEditor getApplicationEditor(final ExecutionErrorAccumulator eea, final Application application, final String editorName) {
        ApplicationEditor applicationEditor = null;

        if(editorName != null) {
            var editor = editorLogic.getEditorByName(eea, editorName);

            if(eea == null || !eea.hasExecutionErrors()) {
                applicationEditor = applicationEditorLogic.getApplicationEditor(eea, application, editor);
            }
        }

        return applicationEditor;
    }

    public EffectiveSettings getEffectiveSettings(final PartyApplicationEditorUseDetail preference) {
        var applicationEditorUseDetail = preference.getApplicationEditorUse().getLastDetail();
        var applicationEditor = preference.getApplicationEditor();
        var preferredHeight = preference.getPreferredHeight();
        var preferredWidth = preference.getPreferredWidth();

        if(applicationEditor == null) {
            applicationEditor = applicationEditorUseDetail.getDefaultApplicationEditor();

            if(applicationEditor == null) {
                applicationEditor = applicationControl.getDefaultApplicationEditor(applicationEditorUseDetail.getApplication());
            }
        }

        if(preferredHeight == null) {
            preferredHeight = applicationEditorUseDetail.getDefaultHeight();
        }

        if(preferredWidth == null) {
            preferredWidth = applicationEditorUseDetail.getDefaultWidth();
        }

        if(applicationEditor != null && (preferredHeight == null || preferredWidth == null)) {
            var editorDetail = applicationEditor.getLastDetail().getEditor().getLastDetail();

            if(preferredHeight == null) {
                preferredHeight = editorDetail.getDefaultHeight();
            }

            if(preferredWidth == null) {
                preferredWidth = editorDetail.getDefaultWidth();
            }
        }

        return new EffectiveSettings(applicationEditor, preferredHeight, preferredWidth);
    }

}
