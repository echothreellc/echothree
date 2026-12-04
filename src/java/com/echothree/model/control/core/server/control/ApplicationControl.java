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

package com.echothree.model.control.core.server.control;

import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.control.core.common.choice.ApplicationChoicesBean;
import com.echothree.model.control.core.common.choice.ApplicationEditorChoicesBean;
import com.echothree.model.control.core.common.choice.ApplicationEditorUseChoicesBean;
import com.echothree.model.control.core.common.transfer.ApplicationDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationEditorTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationEditorUseDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationViewDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationEditorUseTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationViewTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationTransfer;
import com.echothree.model.control.core.server.transfer.ApplicationDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.ApplicationEditorTransferCache;
import com.echothree.model.control.core.server.transfer.ApplicationEditorUseDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.ApplicationViewDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.ApplicationEditorUseTransferCache;
import com.echothree.model.control.core.server.transfer.ApplicationViewTransferCache;
import com.echothree.model.control.core.server.transfer.ApplicationTransferCache;
import com.echothree.model.control.party.server.control.PartyApplicationEditorUseControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraPreferenceControl;
import com.echothree.model.control.party.server.control.PartyEntityInstancePositionControl;
import com.echothree.model.data.core.common.pk.ApplicationEditorPK;
import com.echothree.model.data.core.common.pk.ApplicationEditorUsePK;
import com.echothree.model.data.core.common.pk.ApplicationViewPK;
import com.echothree.model.data.core.common.pk.ApplicationPK;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationDescription;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.model.data.core.server.entity.ApplicationEditorUse;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.ApplicationEditorUseDescription;
import com.echothree.model.data.core.server.entity.ApplicationViewDescription;
import com.echothree.model.data.core.server.entity.Editor;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.factory.ApplicationDescriptionFactory;
import com.echothree.model.data.core.server.factory.ApplicationDetailFactory;
import com.echothree.model.data.core.server.factory.ApplicationEditorDetailFactory;
import com.echothree.model.data.core.server.factory.ApplicationEditorFactory;
import com.echothree.model.data.core.server.factory.ApplicationEditorUseDescriptionFactory;
import com.echothree.model.data.core.server.factory.ApplicationViewDescriptionFactory;
import com.echothree.model.data.core.server.factory.ApplicationEditorUseDetailFactory;
import com.echothree.model.data.core.server.factory.ApplicationViewDetailFactory;
import com.echothree.model.data.core.server.factory.ApplicationEditorUseFactory;
import com.echothree.model.data.core.server.factory.ApplicationViewFactory;
import com.echothree.model.data.core.server.factory.ApplicationFactory;
import com.echothree.model.data.core.server.value.ApplicationDescriptionValue;
import com.echothree.model.data.core.server.value.ApplicationDetailValue;
import com.echothree.model.data.core.server.value.ApplicationEditorDetailValue;
import com.echothree.model.data.core.server.value.ApplicationEditorUseDescriptionValue;
import com.echothree.model.data.core.server.value.ApplicationViewDescriptionValue;
import com.echothree.model.data.core.server.value.ApplicationEditorUseDetailValue;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATIONS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATIONS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_DESCRIPTIONS_APPLICATION_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITORS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_DETAILS_APPLICATION_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_DETAILS_EDITOR_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_VIEWS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_USES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_VIEWS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_USE_DESCRIPTIONS_APPLICATION_EDITOR_USE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_USE_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_VIEW_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.APPLICATION_EDITOR_USE_DETAILS_APPLICATION_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.EDITORS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.tables.core.ApplicationDescriptions.ApplicationDescriptions;
import static com.echothree.model.jooq.server.tables.core.ApplicationDetails.ApplicationDetails;
import static com.echothree.model.jooq.server.tables.core.ApplicationEditorDetails.ApplicationEditorDetails;
import static com.echothree.model.jooq.server.tables.core.ApplicationEditorUseDescriptions.ApplicationEditorUseDescriptions;
import static com.echothree.model.jooq.server.tables.core.ApplicationViewDescriptions.ApplicationViewDescriptions;
import static com.echothree.model.jooq.server.tables.core.ApplicationEditorUseDetails.ApplicationEditorUseDetails;
import static com.echothree.model.jooq.server.tables.core.ApplicationViewDetails.ApplicationViewDetails;
import static com.echothree.model.jooq.server.tables.core.ApplicationEditorUses.ApplicationEditorUses;
import static com.echothree.model.jooq.server.tables.core.ApplicationViews.ApplicationViews;
import static com.echothree.model.jooq.server.tables.core.ApplicationEditors.ApplicationEditors;
import static com.echothree.model.jooq.server.tables.core.Applications.Applications;
import static com.echothree.model.jooq.server.tables.core.EditorDetails.EditorDetails;
import static com.echothree.model.jooq.server.tables.core.Editors.Editors;
import static com.echothree.model.jooq.server.tables.party.Languages.Languages;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.cdi.CommandScope;
import com.echothree.util.server.control.BaseModelControl;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import javax.inject.Inject;

@CommandScope
public class ApplicationControl
        extends BaseModelControl {

    @Inject
    protected EditorControl editorControl;

    @Inject
    protected PartyApplicationEditorUseControl partyApplicationEditorUseControl;

    @Inject
    protected PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    protected PartyApplicationViewCameraPreferenceControl partyApplicationViewCameraPreferenceControl;


    @Inject
    protected PartyEntityInstancePositionControl partyEntityInstancePositionControl;

    /** Creates a new instance of ApplicationControl */
    protected ApplicationControl() {
        super();
    }

    // --------------------------------------------------------------------------------
    //   Applications
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationDetailFactory applicationDetailFactory;

    @Inject
    protected ApplicationFactory applicationFactory;

    @Inject
    ApplicationTransferCache applicationTransferCache;

    public Application createApplication(String applicationName, Boolean isDefault, Integer sortOrder, BasePK createdBy) {
        var defaultApplication = getDefaultApplication();
        var defaultFound = defaultApplication != null;

        if(defaultFound && isDefault) {
            var defaultApplicationDetailValue = getDefaultApplicationDetailValueForUpdate();

            defaultApplicationDetailValue.setIsDefault(false);
            updateApplicationFromValue(defaultApplicationDetailValue, false, createdBy);
        } else if(!defaultFound) {
            isDefault = true;
        }

        var application = applicationFactory.create();
        var applicationDetail = applicationDetailFactory.create(application, applicationName, isDefault, sortOrder, session.getStartTime(),
                Session.MAX_TIME);

        // Convert to R/W
        application = applicationFactory.getEntityFromPK(EntityPermission.READ_WRITE, application.getPrimaryKey());
        application.setActiveDetail(applicationDetail);
        application.setLastDetail(applicationDetail);
        application.store();

        sendEvent(application.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return application;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.Application */
    public Application getApplicationByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ApplicationPK(entityInstance.getEntityUniqueId());

        return applicationFactory.getEntityFromPK(entityPermission, pk);
    }

    public Application getApplicationByEntityInstance(EntityInstance entityInstance) {
        return getApplicationByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public Application getApplicationByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getApplicationByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countApplications() {
        return session.getDslContext()
                .selectCount()
                .from(Applications)
                .join(ApplicationDetails).onKey(APPLICATIONS_ACTIVE_DETAIL_FK)
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public Application getApplicationByName(String applicationName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Applications.fields())
                .from(Applications)
                .join(ApplicationDetails).onKey(APPLICATIONS_ACTIVE_DETAIL_FK)
                .where(ApplicationDetails.APPLICATION_NAME.eq(applicationName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationFactory.getEntityFromQuery(entityPermission, query);
    }

    public Application getApplicationByName(String applicationName) {
        return getApplicationByName(applicationName, EntityPermission.READ_ONLY);
    }

    public Application getApplicationByNameForUpdate(String applicationName) {
        return getApplicationByName(applicationName, EntityPermission.READ_WRITE);
    }

    public ApplicationDetailValue getApplicationDetailValueForUpdate(Application application) {
        return application == null? null: application.getLastDetailForUpdate().getApplicationDetailValue().clone();
    }

    public ApplicationDetailValue getApplicationDetailValueByNameForUpdate(String applicationName) {
        return getApplicationDetailValueForUpdate(getApplicationByNameForUpdate(applicationName));
    }

    private Application getDefaultApplication(EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Applications.fields())
                .from(Applications)
                .join(ApplicationDetails).onKey(APPLICATIONS_ACTIVE_DETAIL_FK)
                .where(ApplicationDetails.IS_DEFAULT.eq(true));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationFactory.getEntityFromQuery(entityPermission, query);
    }

    public Application getDefaultApplication() {
        return getDefaultApplication(EntityPermission.READ_ONLY);
    }

    public Application getDefaultApplicationForUpdate() {
        return getDefaultApplication(EntityPermission.READ_WRITE);
    }

    public ApplicationDetailValue getDefaultApplicationDetailValueForUpdate() {
        return getDefaultApplicationForUpdate().getLastDetailForUpdate().getApplicationDetailValue().clone();
    }

    private List<Application> getApplications(EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(Applications.fields())
                    .from(Applications)
                    .join(ApplicationDetails).onKey(APPLICATIONS_ACTIVE_DETAIL_FK)
                    .orderBy(ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME),
                    ApplicationFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(Applications.fields())
                    .from(Applications)
                    .where(Applications.ACTIVE_DETAIL.isNotNull())
                    .forUpdate();
        };

        return applicationFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<Application> getApplications() {
        return getApplications(EntityPermission.READ_ONLY);
    }

    public List<Application> getApplicationsForUpdate() {
        return getApplications(EntityPermission.READ_WRITE);
    }

    public ApplicationTransfer getApplicationTransfer(UserVisit userVisit, Application application) {
        return applicationTransferCache.getApplicationTransfer(userVisit, application);
    }

    public List<ApplicationTransfer> getApplicationTransfers(UserVisit userVisit, Collection<Application> applications) {
        List<ApplicationTransfer> applicationTransfers = new ArrayList<>(applications.size());

        applications.forEach((application) ->
                applicationTransfers.add(applicationTransferCache.getApplicationTransfer(userVisit, application))
        );

        return applicationTransfers;
    }

    public List<ApplicationTransfer> getApplicationTransfers(UserVisit userVisit) {
        return getApplicationTransfers(userVisit, getApplications());
    }

    public ApplicationChoicesBean getApplicationChoices(String defaultApplicationChoice, Language language, boolean allowNullChoice) {
        var applications = getApplications();
        var size = applications.size();
        var labels = new ArrayList<String>(size);
        var values = new ArrayList<String>(size);
        String defaultValue = null;

        if(allowNullChoice) {
            labels.add("");
            values.add("");

            if(defaultApplicationChoice == null) {
                defaultValue = "";
            }
        }

        for(var application : applications) {
            var applicationDetail = application.getLastDetail();

            var label = getBestApplicationDescription(application, language);
            var value = applicationDetail.getApplicationName();

            labels.add(label == null? value: label);
            values.add(value);

            var usingDefaultChoice = defaultApplicationChoice != null && defaultApplicationChoice.equals(value);
            if(usingDefaultChoice || (defaultValue == null && applicationDetail.getIsDefault())) {
                defaultValue = value;
            }
        }

        return new ApplicationChoicesBean(labels, values, defaultValue);
    }

    private void updateApplicationFromValue(ApplicationDetailValue applicationDetailValue, boolean checkDefault, BasePK updatedBy) {
        if(applicationDetailValue.hasBeenModified()) {
            var application = applicationFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    applicationDetailValue.getApplicationPK());
            var applicationDetail = application.getActiveDetailForUpdate();

            applicationDetail.setThruTime(session.getStartTime());
            applicationDetail.store();

            var applicationPK = applicationDetail.getApplicationPK(); // Not updated
            var applicationName = applicationDetailValue.getApplicationName();
            var isDefault = applicationDetailValue.getIsDefault();
            var sortOrder = applicationDetailValue.getSortOrder();

            if(checkDefault) {
                var defaultApplication = getDefaultApplication();
                var defaultFound = defaultApplication != null && !defaultApplication.equals(application);

                if(isDefault && defaultFound) {
                    // If I'm the default, and a default already existed...
                    var defaultApplicationDetailValue = getDefaultApplicationDetailValueForUpdate();

                    defaultApplicationDetailValue.setIsDefault(false);
                    updateApplicationFromValue(defaultApplicationDetailValue, false, updatedBy);
                } else if(!isDefault && !defaultFound) {
                    // If I'm not the default, and no other default exists...
                    isDefault = true;
                }
            }

            applicationDetail = applicationDetailFactory.create(applicationPK, applicationName, isDefault, sortOrder, session.getStartTime(),
                    Session.MAX_TIME);

            application.setActiveDetail(applicationDetail);
            application.setLastDetail(applicationDetail);

            sendEvent(applicationPK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void updateApplicationFromValue(ApplicationDetailValue applicationDetailValue, BasePK updatedBy) {
        updateApplicationFromValue(applicationDetailValue, true, updatedBy);
    }

    private void deleteApplication(Application application, boolean checkDefault, BasePK deletedBy) {
        var applicationDetail = application.getLastDetailForUpdate();

        partyEntityInstancePositionControl.deletePartyEntityInstancePositionsByApplication(application, deletedBy);
        deleteApplicationDescriptionsByApplication(application, deletedBy);
        deleteApplicationEditorsByApplication(application, deletedBy);
        deleteApplicationEditorUsesByApplication(application, deletedBy);
        deleteApplicationViewsByApplication(application, deletedBy);

        applicationDetail.setThruTime(session.getStartTime());
        application.setActiveDetail(null);
        application.store();

        if(checkDefault) {
            // Check for default, and pick one if necessary
            var defaultApplication = getDefaultApplication();

            if(defaultApplication == null) {
                var applications = getApplicationsForUpdate();

                if(!applications.isEmpty()) {
                    var iter = applications.iterator();
                    if(iter.hasNext()) {
                        defaultApplication = iter.next();
                    }
                    var applicationDetailValue = Objects.requireNonNull(defaultApplication).getLastDetailForUpdate().getApplicationDetailValue().clone();

                    applicationDetailValue.setIsDefault(true);
                    updateApplicationFromValue(applicationDetailValue, false, deletedBy);
                }
            }
        }

        sendEvent(application.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteApplication(Application application, BasePK deletedBy) {
        deleteApplication(application, true, deletedBy);
    }

    private void deleteApplications(List<Application> applications, boolean checkDefault, BasePK deletedBy) {
        applications.forEach((application) -> deleteApplication(application, checkDefault, deletedBy));
    }

    public void deleteApplications(List<Application> applications, BasePK deletedBy) {
        deleteApplications(applications, true, deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Application Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationDescriptionFactory applicationDescriptionFactory;

    @Inject
    ApplicationDescriptionTransferCache applicationDescriptionTransferCache;

    public ApplicationDescription createApplicationDescription(Application application, Language language, String description, BasePK createdBy) {
        var applicationDescription = applicationDescriptionFactory.create(application, language, description,
                session.getStartTime(), Session.MAX_TIME);

        sendEvent(application.getPrimaryKey(), EventTypes.MODIFY, applicationDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return applicationDescription;
    }

    public ApplicationDescription getApplicationDescription(Application application, Language language, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationDescriptions.fields())
                .from(ApplicationDescriptions)
                .where(ApplicationDescriptions.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationDescription getApplicationDescription(Application application, Language language) {
        return getApplicationDescription(application, language, EntityPermission.READ_ONLY);
    }

    public ApplicationDescription getApplicationDescriptionForUpdate(Application application, Language language) {
        return getApplicationDescription(application, language, EntityPermission.READ_WRITE);
    }

    public ApplicationDescriptionValue getApplicationDescriptionValue(ApplicationDescription applicationDescription) {
        return applicationDescription == null? null: applicationDescription.getApplicationDescriptionValue().clone();
    }

    public ApplicationDescriptionValue getApplicationDescriptionValueForUpdate(Application application, Language language) {
        return getApplicationDescriptionValue(getApplicationDescriptionForUpdate(application, language));
    }

    private List<ApplicationDescription> getApplicationDescriptionsByApplication(Application application, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationDescriptions.fields())
                    .from(ApplicationDescriptions)
                    .join(Languages).onKey(APPLICATION_DESCRIPTIONS_LANGUAGE_FK)
                    .where(ApplicationDescriptions.APPLICATION.eq(application.getPrimaryKey()),
                            ApplicationDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME),
                    ApplicationDescriptionFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationDescriptions.fields())
                    .from(ApplicationDescriptions)
                    .where(ApplicationDescriptions.APPLICATION.eq(application.getPrimaryKey()),
                            ApplicationDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return applicationDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationDescription> getApplicationDescriptionsByApplication(Application application) {
        return getApplicationDescriptionsByApplication(application, EntityPermission.READ_ONLY);
    }

    public List<ApplicationDescription> getApplicationDescriptionsByApplicationForUpdate(Application application) {
        return getApplicationDescriptionsByApplication(application, EntityPermission.READ_WRITE);
    }

    public long countApplicationDescriptionsByApplication(Application application) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationDescriptions)
                .where(ApplicationDescriptions.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ApplicationDescription> getApplicationDescriptionsByLanguage(Language language) {
        var query = session.getDslContext()
                .select(ApplicationDescriptions.fields())
                .from(ApplicationDescriptions)
                .join(Applications).onKey(APPLICATION_DESCRIPTIONS_APPLICATION_FK)
                .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                .where(ApplicationDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .orderBy(ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME);

        return applicationDescriptionFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY,
                session.applyLimit(query, ApplicationDescriptionFactory.class));
    }

    public long countApplicationDescriptionsByLanguage(Language language) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationDescriptions)
                .where(ApplicationDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ApplicationDescription getBestApplicationDescriptionEntity(Application application, Language language) {
        var applicationDescription = getApplicationDescription(application, language);

        if(applicationDescription == null && !language.getIsDefault()) {
            applicationDescription = getApplicationDescription(application, partyControl.getDefaultLanguage());
        }

        return applicationDescription;
    }

    public String getBestApplicationDescription(Application application, Language language) {
        var applicationDescription = getBestApplicationDescriptionEntity(application, language);

        return applicationDescription == null ? application.getLastDetail().getApplicationName() : applicationDescription.getDescription();
    }

    public ApplicationDescriptionTransfer getApplicationDescriptionTransfer(UserVisit userVisit, ApplicationDescription applicationDescription) {
        return applicationDescriptionTransferCache.getApplicationDescriptionTransfer(userVisit, applicationDescription);
    }

    public List<ApplicationDescriptionTransfer> getApplicationDescriptionTransfers(UserVisit userVisit,
            Collection<ApplicationDescription> applicationDescriptions) {
        List<ApplicationDescriptionTransfer> applicationDescriptionTransfers = new ArrayList<>(applicationDescriptions.size());

        applicationDescriptions.forEach((applicationDescription) ->
                applicationDescriptionTransfers.add(getApplicationDescriptionTransfer(userVisit, applicationDescription))
        );

        return applicationDescriptionTransfers;
    }

    public List<ApplicationDescriptionTransfer> getApplicationDescriptionTransfersByApplication(UserVisit userVisit, Application application) {
        return getApplicationDescriptionTransfers(userVisit, getApplicationDescriptionsByApplication(application));
    }

    public void updateApplicationDescriptionFromValue(ApplicationDescriptionValue applicationDescriptionValue, BasePK updatedBy) {
        if(applicationDescriptionValue.hasBeenModified()) {
            var applicationDescription = applicationDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    applicationDescriptionValue.getPrimaryKey());

            applicationDescription.setThruTime(session.getStartTime());
            applicationDescription.store();

            var application = applicationDescription.getApplication();
            var language = applicationDescription.getLanguage();
            var description = applicationDescriptionValue.getDescription();

            applicationDescription = applicationDescriptionFactory.create(application, language, description,
                    session.getStartTime(), Session.MAX_TIME);

            sendEvent(application.getPrimaryKey(), EventTypes.MODIFY, applicationDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteApplicationDescription(ApplicationDescription applicationDescription, BasePK deletedBy) {
        applicationDescription.setThruTime(session.getStartTime());

        sendEvent(applicationDescription.getApplicationPK(), EventTypes.MODIFY, applicationDescription.getPrimaryKey(), EventTypes.DELETE, deletedBy);

    }

    public void deleteApplicationDescriptionsByApplication(Application application, BasePK deletedBy) {
        var applicationDescriptions = getApplicationDescriptionsByApplicationForUpdate(application);

        applicationDescriptions.forEach((applicationDescription) ->
                deleteApplicationDescription(applicationDescription, deletedBy)
        );
    }

    // --------------------------------------------------------------------------------
    //   Application Editors
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationEditorDetailFactory applicationEditorDetailFactory;

    @Inject
    protected ApplicationEditorFactory applicationEditorFactory;

    @Inject
    ApplicationEditorTransferCache applicationEditorTransferCache;

    public ApplicationEditor createApplicationEditor(Application application, Editor editor, Boolean isDefault, Integer sortOrder, BasePK createdBy) {
        var defaultApplicationEditor = getDefaultApplicationEditor(application);
        var defaultFound = defaultApplicationEditor != null;

        if(defaultFound && isDefault) {
            var defaultApplicationEditorDetailValue = getDefaultApplicationEditorDetailValueForUpdate(application);

            defaultApplicationEditorDetailValue.setIsDefault(false);
            updateApplicationEditorFromValue(defaultApplicationEditorDetailValue, false, createdBy);
        } else if(!defaultFound) {
            isDefault = true;
        }

        var applicationEditor = applicationEditorFactory.create();
        var applicationEditorDetail = applicationEditorDetailFactory.create(applicationEditor, application, editor, isDefault,
                sortOrder, session.getStartTime(), Session.MAX_TIME);

        // Convert to R/W
        applicationEditor = applicationEditorFactory.getEntityFromPK(EntityPermission.READ_WRITE, applicationEditor.getPrimaryKey());
        applicationEditor.setActiveDetail(applicationEditorDetail);
        applicationEditor.setLastDetail(applicationEditorDetail);
        applicationEditor.store();

        sendEvent(applicationEditor.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return applicationEditor;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.ApplicationEditor */
    public ApplicationEditor getApplicationEditorByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ApplicationEditorPK(entityInstance.getEntityUniqueId());

        return applicationEditorFactory.getEntityFromPK(entityPermission, pk);
    }

    public ApplicationEditor getApplicationEditorByEntityInstance(EntityInstance entityInstance) {
        return getApplicationEditorByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public ApplicationEditor getApplicationEditorByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getApplicationEditorByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countApplicationEditorsByApplication(final Application application) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationEditors)
                .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorDetails.APPLICATION.eq(application.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countApplicationEditorsByEditor(final Editor editor) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationEditors)
                .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorDetails.EDITOR.eq(editor.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ApplicationEditor getApplicationEditor(Application application, Editor editor, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationEditors.fields())
                .from(ApplicationEditors)
                .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorDetails.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationEditorDetails.EDITOR.eq(editor.getPrimaryKey()));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationEditorFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationEditor getApplicationEditor(Application application, Editor editor) {
        return getApplicationEditor(application, editor, EntityPermission.READ_ONLY);
    }

    public ApplicationEditor getApplicationEditorForUpdate(Application application, Editor editor) {
        return getApplicationEditor(application, editor, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorDetailValue getApplicationEditorDetailValueForUpdate(ApplicationEditor applicationEditor) {
        return applicationEditor == null? null: applicationEditor.getLastDetailForUpdate().getApplicationEditorDetailValue().clone();
    }

    public ApplicationEditorDetailValue getApplicationEditorDetailValueForUpdate(Application application, Editor editor) {
        return getApplicationEditorDetailValueForUpdate(getApplicationEditorForUpdate(application, editor));
    }

    private ApplicationEditor getDefaultApplicationEditor(Application application, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationEditors.fields())
                .from(ApplicationEditors)
                .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorDetails.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationEditorDetails.IS_DEFAULT.eq(true));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationEditorFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationEditor getDefaultApplicationEditor(Application application) {
        return getDefaultApplicationEditor(application, EntityPermission.READ_ONLY);
    }

    public ApplicationEditor getDefaultApplicationEditorForUpdate(Application application) {
        return getDefaultApplicationEditor(application, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorDetailValue getDefaultApplicationEditorDetailValueForUpdate(Application application) {
        return getDefaultApplicationEditorForUpdate(application).getLastDetailForUpdate().getApplicationEditorDetailValue().clone();
    }

    private List<ApplicationEditor> getApplicationEditorsByApplication(Application application, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationEditors.fields())
                    .from(ApplicationEditors)
                    .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                    .join(Editors).onKey(APPLICATION_EDITOR_DETAILS_EDITOR_FK)
                    .join(EditorDetails).onKey(EDITORS_LAST_DETAIL_FK)
                    .where(ApplicationEditorDetails.APPLICATION.eq(application.getPrimaryKey()))
                    .orderBy(EditorDetails.SORT_ORDER, EditorDetails.EDITOR_NAME),
                    ApplicationEditorFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationEditors.fields())
                    .from(ApplicationEditors)
                    .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                    .where(ApplicationEditorDetails.APPLICATION.eq(application.getPrimaryKey()))
                    .forUpdate();
        };

        return applicationEditorFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationEditor> getApplicationEditorsByApplication(Application application) {
        return getApplicationEditorsByApplication(application, EntityPermission.READ_ONLY);
    }

    public List<ApplicationEditor> getApplicationEditorsByApplicationForUpdate(Application application) {
        return getApplicationEditorsByApplication(application, EntityPermission.READ_WRITE);
    }

    private List<ApplicationEditor> getApplicationEditorsByEditor(Editor editor, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationEditors.fields())
                    .from(ApplicationEditors)
                    .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                    .join(Applications).onKey(APPLICATION_EDITOR_DETAILS_APPLICATION_FK)
                    .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                    .where(ApplicationEditorDetails.EDITOR.eq(editor.getPrimaryKey()))
                    .orderBy(ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME),
                    ApplicationEditorFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationEditors.fields())
                    .from(ApplicationEditors)
                    .join(ApplicationEditorDetails).onKey(APPLICATION_EDITORS_ACTIVE_DETAIL_FK)
                    .where(ApplicationEditorDetails.EDITOR.eq(editor.getPrimaryKey()))
                    .forUpdate();
        };

        return applicationEditorFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationEditor> getApplicationEditorsByEditor(Editor editor) {
        return getApplicationEditorsByEditor(editor, EntityPermission.READ_ONLY);
    }

    public List<ApplicationEditor> getApplicationEditorsByEditorForUpdate(Editor editor) {
        return getApplicationEditorsByEditor(editor, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorTransfer getApplicationEditorTransfer(UserVisit userVisit, ApplicationEditor applicationEditor) {
        return applicationEditorTransferCache.getApplicationEditorTransfer(userVisit, applicationEditor);
    }

    public List<ApplicationEditorTransfer> getApplicationEditorTransfers(UserVisit userVisit, Collection<ApplicationEditor> applicationEditors) {
        List<ApplicationEditorTransfer> applicationEditorTransfers = new ArrayList<>(applicationEditors.size());

        applicationEditors.forEach((applicationEditor) ->
                applicationEditorTransfers.add(applicationEditorTransferCache.getApplicationEditorTransfer(userVisit, applicationEditor))
        );

        return applicationEditorTransfers;
    }

    public List<ApplicationEditorTransfer> getApplicationEditorTransfersByApplication(UserVisit userVisit, Application application) {
        return getApplicationEditorTransfers(userVisit, getApplicationEditorsByApplication(application));
    }

    public List<ApplicationEditorTransfer> getApplicationEditorTransfersByEditor(UserVisit userVisit, Editor editor) {
        return getApplicationEditorTransfers(userVisit, getApplicationEditorsByEditor(editor));
    }

    public ApplicationEditorChoicesBean getApplicationEditorChoices(String defaultApplicationEditorChoice, Language language, boolean allowNullChoice,
            Application application) {
        var applicationEditors = getApplicationEditorsByApplication(application);
        var size = applicationEditors.size();
        var labels = new ArrayList<String>(size);
        var values = new ArrayList<String>(size);
        String defaultValue = null;

        if(allowNullChoice) {
            labels.add("");
            values.add("");

            if(defaultApplicationEditorChoice == null) {
                defaultValue = "";
            }
        }

        for(var applicationEditor : applicationEditors) {
            var applicationEditorDetail = applicationEditor.getLastDetail();
            var editor = applicationEditorDetail.getEditor();

            var label = editorControl.getBestEditorDescription(editor, language);
            var value = editor.getLastDetail().getEditorName();

            labels.add(label == null? value: label);
            values.add(value);

            var usingDefaultChoice = defaultApplicationEditorChoice != null && defaultApplicationEditorChoice.equals(value);
            if(usingDefaultChoice || (defaultValue == null && applicationEditorDetail.getIsDefault())) {
                defaultValue = value;
            }
        }

        return new ApplicationEditorChoicesBean(labels, values, defaultValue);
    }

    private void updateApplicationEditorFromValue(ApplicationEditorDetailValue applicationEditorDetailValue, boolean checkDefault, BasePK updatedBy) {
        if(applicationEditorDetailValue.hasBeenModified()) {
            var applicationEditor = applicationEditorFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    applicationEditorDetailValue.getApplicationEditorPK());
            var applicationEditorDetail = applicationEditor.getActiveDetailForUpdate();

            applicationEditorDetail.setThruTime(session.getStartTime());
            applicationEditorDetail.store();

            var applicationEditorPK = applicationEditorDetail.getApplicationEditorPK(); // Not updated
            var application = applicationEditorDetail.getApplication();
            var applicationPK = application.getPrimaryKey(); // Not updated
            var editorPK = applicationEditorDetail.getEditorPK(); // Not updated
            var isDefault = applicationEditorDetailValue.getIsDefault();
            var sortOrder = applicationEditorDetailValue.getSortOrder();

            if(checkDefault) {
                var defaultApplicationEditor = getDefaultApplicationEditor(application);
                var defaultFound = defaultApplicationEditor != null && !defaultApplicationEditor.equals(applicationEditor);

                if(isDefault && defaultFound) {
                    // If I'm the default, and a default already existed...
                    var defaultApplicationEditorDetailValue = getDefaultApplicationEditorDetailValueForUpdate(application);

                    defaultApplicationEditorDetailValue.setIsDefault(false);
                    updateApplicationEditorFromValue(defaultApplicationEditorDetailValue, false, updatedBy);
                } else if(!isDefault && !defaultFound) {
                    // If I'm not the default, and no other default exists...
                    isDefault = true;
                }
            }

            applicationEditorDetail = applicationEditorDetailFactory.create(applicationEditorPK, applicationPK, editorPK, isDefault, sortOrder,
                    session.getStartTime(), Session.MAX_TIME);

            applicationEditor.setActiveDetail(applicationEditorDetail);
            applicationEditor.setLastDetail(applicationEditorDetail);

            sendEvent(applicationEditorPK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void updateApplicationEditorFromValue(ApplicationEditorDetailValue applicationEditorDetailValue, BasePK updatedBy) {
        updateApplicationEditorFromValue(applicationEditorDetailValue, true, updatedBy);
    }

    private void deleteApplicationEditor(ApplicationEditor applicationEditor, boolean checkDefault, BasePK deletedBy) {
        var applicationEditorDetail = applicationEditor.getLastDetailForUpdate();
        var application = applicationEditorDetail.getApplication();

        deleteApplicationEditorUsesByDefaultApplicationEditor(applicationEditor, checkDefault, deletedBy);
        partyApplicationEditorUseControl.deletePartyApplicationEditorUsesByApplicationEditor(applicationEditor, deletedBy);

        applicationEditorDetail.setThruTime(session.getStartTime());
        applicationEditor.setActiveDetail(null);
        applicationEditor.store();

        if(checkDefault) {
            // Check for default, and pick one if necessary
            var defaultApplicationEditor = getDefaultApplicationEditor(application);

            if(defaultApplicationEditor == null) {
                var applicationEditors = getApplicationEditorsByApplicationForUpdate(application);

                if(!applicationEditors.isEmpty()) {
                    var iter = applicationEditors.iterator();
                    if(iter.hasNext()) {
                        defaultApplicationEditor = iter.next();
                    }
                    var applicationEditorDetailValue = Objects.requireNonNull(defaultApplicationEditor).getLastDetailForUpdate().getApplicationEditorDetailValue().clone();

                    applicationEditorDetailValue.setIsDefault(true);
                    updateApplicationEditorFromValue(applicationEditorDetailValue, false, deletedBy);
                }
            }
        }

        sendEvent(applicationEditor.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteApplicationEditor(ApplicationEditor applicationEditor, BasePK deletedBy) {
        deleteApplicationEditor(applicationEditor, true, deletedBy);
    }

    private void deleteApplicationEditors(List<ApplicationEditor> applicationEditors, boolean checkDefault, BasePK deletedBy) {
        applicationEditors.forEach((applicationEditor) -> deleteApplicationEditor(applicationEditor, checkDefault, deletedBy));
    }

    public void deleteApplicationEditors(List<ApplicationEditor> applicationEditors, BasePK deletedBy) {
        deleteApplicationEditors(applicationEditors, true, deletedBy);
    }

    public void deleteApplicationEditorsByApplication(Application application, BasePK deletedBy) {
        deleteApplicationEditors(getApplicationEditorsByApplicationForUpdate(application), false, deletedBy);
    }

    public void deleteApplicationEditorsByEditor(Editor editor, BasePK deletedBy) {
        deleteApplicationEditors(getApplicationEditorsByEditorForUpdate(editor), deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Application Editor Uses
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationEditorUseDetailFactory applicationEditorUseDetailFactory;

    @Inject
    protected ApplicationEditorUseFactory applicationEditorUseFactory;

    @Inject
    ApplicationEditorUseTransferCache applicationEditorUseTransferCache;

    public ApplicationEditorUse createApplicationEditorUse(Application application, String applicationEditorUseName, ApplicationEditor defaultApplicationEditor,
            Integer defaultHeight, Integer defaultWidth, Boolean isDefault, Integer sortOrder, BasePK createdBy) {
        var defaultApplicationEditorUse = getDefaultApplicationEditorUse(application);
        var defaultFound = defaultApplicationEditorUse != null;

        if(defaultFound && isDefault) {
            var defaultApplicationEditorUseDetailValue = getDefaultApplicationEditorUseDetailValueForUpdate(application);

            defaultApplicationEditorUseDetailValue.setIsDefault(false);
            updateApplicationEditorUseFromValue(defaultApplicationEditorUseDetailValue, false, createdBy);
        } else if(!defaultFound) {
            isDefault = true;
        }

        var applicationEditorUse = applicationEditorUseFactory.create();
        var applicationEditorUseDetail = applicationEditorUseDetailFactory.create(applicationEditorUse, application,
                applicationEditorUseName, defaultApplicationEditor, defaultHeight, defaultWidth, isDefault, sortOrder, session.getStartTime(),
                Session.MAX_TIME);

        // Convert to R/W
        applicationEditorUse = applicationEditorUseFactory.getEntityFromPK(EntityPermission.READ_WRITE, applicationEditorUse.getPrimaryKey());
        applicationEditorUse.setActiveDetail(applicationEditorUseDetail);
        applicationEditorUse.setLastDetail(applicationEditorUseDetail);
        applicationEditorUse.store();

        sendEvent(applicationEditorUse.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return applicationEditorUse;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.ApplicationEditorUse */
    public ApplicationEditorUse getApplicationEditorUseByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ApplicationEditorUsePK(entityInstance.getEntityUniqueId());

        return applicationEditorUseFactory.getEntityFromPK(entityPermission, pk);
    }

    public ApplicationEditorUse getApplicationEditorUseByEntityInstance(EntityInstance entityInstance) {
        return getApplicationEditorUseByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public ApplicationEditorUse getApplicationEditorUseByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getApplicationEditorUseByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countApplicationEditorUsesByApplication(final Application application) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationEditorUses)
                .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorUseDetails.APPLICATION.eq(application.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countApplicationEditorUsesByDefaultApplicationEditor(final ApplicationEditor defaultApplicationEditor) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationEditorUses)
                .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorUseDetails.DEFAULT_APPLICATION_EDITOR.eq(defaultApplicationEditor.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ApplicationEditorUse getApplicationEditorUseByName(Application application, String applicationEditorUseName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationEditorUses.fields())
                .from(ApplicationEditorUses)
                .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorUseDetails.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationEditorUseDetails.APPLICATION_EDITOR_USE_NAME.eq(applicationEditorUseName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationEditorUseFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationEditorUse getApplicationEditorUseByName(Application application, String applicationEditorUseName) {
        return getApplicationEditorUseByName(application, applicationEditorUseName, EntityPermission.READ_ONLY);
    }

    public ApplicationEditorUse getApplicationEditorUseByNameForUpdate(Application application, String applicationEditorUseName) {
        return getApplicationEditorUseByName(application, applicationEditorUseName, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorUseDetailValue getApplicationEditorUseDetailValueForUpdate(ApplicationEditorUse applicationEditorUse) {
        return applicationEditorUse == null ? null : applicationEditorUse.getLastDetailForUpdate().getApplicationEditorUseDetailValue().clone();
    }

    public ApplicationEditorUseDetailValue getApplicationEditorUseDetailValueByNameForUpdate(Application application, String applicationEditorUseName) {
        return getApplicationEditorUseDetailValueForUpdate(getApplicationEditorUseByNameForUpdate(application, applicationEditorUseName));
    }

    private ApplicationEditorUse getDefaultApplicationEditorUse(Application application, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationEditorUses.fields())
                .from(ApplicationEditorUses)
                .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                .where(ApplicationEditorUseDetails.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationEditorUseDetails.IS_DEFAULT.eq(true));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationEditorUseFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationEditorUse getDefaultApplicationEditorUse(Application application) {
        return getDefaultApplicationEditorUse(application, EntityPermission.READ_ONLY);
    }

    public ApplicationEditorUse getDefaultApplicationEditorUseForUpdate(Application application) {
        return getDefaultApplicationEditorUse(application, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorUseDetailValue getDefaultApplicationEditorUseDetailValueForUpdate(Application application) {
        return getDefaultApplicationEditorUseForUpdate(application).getLastDetailForUpdate().getApplicationEditorUseDetailValue().clone();
    }

    private List<ApplicationEditorUse> getApplicationEditorUsesByApplication(Application application, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationEditorUses.fields())
                    .from(ApplicationEditorUses)
                    .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                    .where(ApplicationEditorUseDetails.APPLICATION.eq(application.getPrimaryKey()))
                    .orderBy(ApplicationEditorUseDetails.SORT_ORDER, ApplicationEditorUseDetails.APPLICATION_EDITOR_USE_NAME),
                    ApplicationEditorUseFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationEditorUses.fields())
                    .from(ApplicationEditorUses)
                    .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                    .where(ApplicationEditorUseDetails.APPLICATION.eq(application.getPrimaryKey()))
                    .forUpdate();
        };

        return applicationEditorUseFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationEditorUse> getApplicationEditorUsesByApplication(Application application) {
        return getApplicationEditorUsesByApplication(application, EntityPermission.READ_ONLY);
    }

    public List<ApplicationEditorUse> getApplicationEditorUsesByApplicationForUpdate(Application application) {
        return getApplicationEditorUsesByApplication(application, EntityPermission.READ_WRITE);
    }

    private List<ApplicationEditorUse> getApplicationEditorUsesByDefaultApplicationEditor(ApplicationEditor defaultApplicationEditor,
            EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationEditorUses.fields())
                    .from(ApplicationEditorUses)
                    .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                    .join(Applications).onKey(APPLICATION_EDITOR_USE_DETAILS_APPLICATION_FK)
                    .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                    .where(ApplicationEditorUseDetails.DEFAULT_APPLICATION_EDITOR.eq(defaultApplicationEditor.getPrimaryKey()))
                    .orderBy(ApplicationEditorUseDetails.SORT_ORDER, ApplicationEditorUseDetails.APPLICATION_EDITOR_USE_NAME, ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME),
                    ApplicationEditorUseFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationEditorUses.fields())
                    .from(ApplicationEditorUses)
                    .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_ACTIVE_DETAIL_FK)
                    .where(ApplicationEditorUseDetails.DEFAULT_APPLICATION_EDITOR.eq(defaultApplicationEditor.getPrimaryKey()))
                    .forUpdate();
        };

        return applicationEditorUseFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationEditorUse> getApplicationEditorUsesByDefaultApplicationEditor(ApplicationEditor defaultApplicationEditor) {
        return getApplicationEditorUsesByDefaultApplicationEditor(defaultApplicationEditor, EntityPermission.READ_ONLY);
    }

    public List<ApplicationEditorUse> getApplicationEditorUsesByDefaultApplicationEditorForUpdate(ApplicationEditor defaultApplicationEditor) {
        return getApplicationEditorUsesByDefaultApplicationEditor(defaultApplicationEditor, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorUseTransfer getApplicationEditorUseTransfer(UserVisit userVisit, ApplicationEditorUse applicationEditorUse) {
        return applicationEditorUseTransferCache.getApplicationEditorUseTransfer(userVisit, applicationEditorUse);
    }

    public List<ApplicationEditorUseTransfer> getApplicationEditorUseTransfers(List<ApplicationEditorUse> applicationEditorUses, UserVisit userVisit) {
        List<ApplicationEditorUseTransfer> applicationEditorUseTransfers = new ArrayList<>(applicationEditorUses.size());

        applicationEditorUses.forEach((applicationEditorUse) ->
                applicationEditorUseTransfers.add(applicationEditorUseTransferCache.getApplicationEditorUseTransfer(userVisit, applicationEditorUse))
        );

        return applicationEditorUseTransfers;
    }

    public List<ApplicationEditorUseTransfer> getApplicationEditorUseTransfersByApplication(UserVisit userVisit, Application application) {
        return getApplicationEditorUseTransfers(getApplicationEditorUsesByApplication(application), userVisit);
    }

    public List<ApplicationEditorUseTransfer> getApplicationEditorUseTransfersByDefaultApplicationEditor(UserVisit userVisit, ApplicationEditor defaultApplicationEditor) {
        return getApplicationEditorUseTransfers(getApplicationEditorUsesByDefaultApplicationEditor(defaultApplicationEditor), userVisit);
    }

    public ApplicationEditorUseChoicesBean getApplicationEditorUseChoices(String defaultApplicationEditorUseChoice, Language language, boolean allowNullChoice,
            Application application) {
        var applicationEditorUses = getApplicationEditorUsesByApplication(application);
        var size = applicationEditorUses.size();
        var labels = new ArrayList<String>(size);
        var values = new ArrayList<String>(size);
        String defaultValue = null;

        if(allowNullChoice) {
            labels.add("");
            values.add("");

            if(defaultApplicationEditorUseChoice == null) {
                defaultValue = "";
            }
        }

        for(var applicationEditorUse : applicationEditorUses) {
            var applicationEditorUseDetail = applicationEditorUse.getLastDetail();

            var label = getBestApplicationEditorUseDescription(applicationEditorUse, language);
            var value = applicationEditorUseDetail.getApplicationEditorUseName();

            labels.add(label == null? value: label);
            values.add(value);

            var usingDefaultChoice = defaultApplicationEditorUseChoice != null && defaultApplicationEditorUseChoice.equals(value);
            if(usingDefaultChoice || (defaultValue == null && applicationEditorUseDetail.getIsDefault())) {
                defaultValue = value;
            }
        }

        return new ApplicationEditorUseChoicesBean(labels, values, defaultValue);
    }

    private void updateApplicationEditorUseFromValue(ApplicationEditorUseDetailValue applicationEditorUseDetailValue, boolean checkDefault, BasePK updatedBy) {
        if(applicationEditorUseDetailValue.hasBeenModified()) {
            var applicationEditorUse = applicationEditorUseFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    applicationEditorUseDetailValue.getApplicationEditorUsePK());
            var applicationEditorUseDetail = applicationEditorUse.getActiveDetailForUpdate();

            applicationEditorUseDetail.setThruTime(session.getStartTime());
            applicationEditorUseDetail.store();

            var applicationEditorUsePK = applicationEditorUseDetail.getApplicationEditorUsePK(); // Not updated
            var application = applicationEditorUseDetail.getApplication();
            var applicationPK = application.getPrimaryKey(); // Not updated
            var applicationEditorUseName = applicationEditorUseDetailValue.getApplicationEditorUseName();
            var defaultApplicationEditorPK = applicationEditorUseDetailValue.getDefaultApplicationEditorPK();
            var defaultHeight = applicationEditorUseDetailValue.getDefaultHeight();
            var defaultWidth = applicationEditorUseDetailValue.getDefaultWidth();
            var isDefault = applicationEditorUseDetailValue.getIsDefault();
            var sortOrder = applicationEditorUseDetailValue.getSortOrder();

            if(checkDefault) {
                var defaultApplicationEditorUse = getDefaultApplicationEditorUse(application);
                var defaultFound = defaultApplicationEditorUse != null && !defaultApplicationEditorUse.equals(applicationEditorUse);

                if(isDefault && defaultFound) {
                    // If I'm the default, and a default already existed...
                    var defaultApplicationEditorUseDetailValue = getDefaultApplicationEditorUseDetailValueForUpdate(application);

                    defaultApplicationEditorUseDetailValue.setIsDefault(false);
                    updateApplicationEditorUseFromValue(defaultApplicationEditorUseDetailValue, false, updatedBy);
                } else if(!isDefault && !defaultFound) {
                    // If I'm not the default, and no other default exists...
                    isDefault = true;
                }
            }

            applicationEditorUseDetail = applicationEditorUseDetailFactory.create(applicationEditorUsePK, applicationPK, applicationEditorUseName,
                    defaultApplicationEditorPK, defaultHeight, defaultWidth, isDefault, sortOrder, session.getStartTime(), Session.MAX_TIME);

            applicationEditorUse.setActiveDetail(applicationEditorUseDetail);
            applicationEditorUse.setLastDetail(applicationEditorUseDetail);

            sendEvent(applicationEditorUsePK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void updateApplicationEditorUseFromValue(ApplicationEditorUseDetailValue applicationEditorUseDetailValue, BasePK updatedBy) {
        updateApplicationEditorUseFromValue(applicationEditorUseDetailValue, true, updatedBy);
    }

    private void deleteApplicationEditorUse(ApplicationEditorUse applicationEditorUse, boolean checkDefault, BasePK deletedBy) {
        var applicationEditorUseDetail = applicationEditorUse.getLastDetailForUpdate();
        var application = applicationEditorUseDetail.getApplication();

        deleteApplicationEditorUseDescriptionsByApplicationEditorUse(applicationEditorUse, deletedBy);
        partyApplicationEditorUseControl.deletePartyApplicationEditorUsesByParty(applicationEditorUse, deletedBy);

        applicationEditorUseDetail.setThruTime(session.getStartTime());
        applicationEditorUse.setActiveDetail(null);
        applicationEditorUse.store();

        if(checkDefault) {
            promoteDefaultApplicationEditorUse(application, deletedBy);
        }

        sendEvent(applicationEditorUse.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    private void promoteDefaultApplicationEditorUse(Application application, BasePK updatedBy) {
        if(getDefaultApplicationEditorUse(application) == null) {
            var applicationEditorUses = getApplicationEditorUsesByApplicationForUpdate(application);

            if(!applicationEditorUses.isEmpty()) {
                var defaultApplicationEditorUse = applicationEditorUses.getFirst();
                var applicationEditorUseDetailValue = defaultApplicationEditorUse.getLastDetailForUpdate().getApplicationEditorUseDetailValue().clone();

                applicationEditorUseDetailValue.setIsDefault(true);
                updateApplicationEditorUseFromValue(applicationEditorUseDetailValue, false, updatedBy);
            }
        }
    }

    public void deleteApplicationEditorUse(ApplicationEditorUse applicationEditorUse, BasePK deletedBy) {
        deleteApplicationEditorUse(applicationEditorUse, true, deletedBy);
    }

    private void deleteApplicationEditorUses(List<ApplicationEditorUse> applicationEditorUses, boolean checkDefault, BasePK deletedBy) {
        applicationEditorUses.forEach((applicationEditorUse) -> deleteApplicationEditorUse(applicationEditorUse, checkDefault, deletedBy));
    }

    public void deleteApplicationEditorUses(List<ApplicationEditorUse> applicationEditorUses, BasePK deletedBy) {
        deleteApplicationEditorUses(applicationEditorUses, true, deletedBy);
    }

    public void deleteApplicationEditorUsesByApplication(Application application, BasePK deletedBy) {
        deleteApplicationEditorUses(getApplicationEditorUsesByApplicationForUpdate(application), false, deletedBy);
    }

    private void deleteApplicationEditorUsesByDefaultApplicationEditor(ApplicationEditor defaultApplicationEditor, boolean checkDefault, BasePK deletedBy) {
        var applicationEditorUses = getApplicationEditorUsesByDefaultApplicationEditorForUpdate(defaultApplicationEditor);

        deleteApplicationEditorUses(applicationEditorUses, false, deletedBy);

        if(checkDefault && !applicationEditorUses.isEmpty()) {
            promoteDefaultApplicationEditorUse(defaultApplicationEditor.getLastDetail().getApplication(), deletedBy);
        }
    }

    public void deleteApplicationEditorUsesByDefaultApplicationEditor(ApplicationEditor defaultApplicationEditor, BasePK deletedBy) {
        deleteApplicationEditorUsesByDefaultApplicationEditor(defaultApplicationEditor, true, deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Application Editor Use Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationEditorUseDescriptionFactory applicationEditorUseDescriptionFactory;

    @Inject
    ApplicationEditorUseDescriptionTransferCache applicationEditorUseDescriptionTransferCache;

    public ApplicationEditorUseDescription createApplicationEditorUseDescription(ApplicationEditorUse applicationEditorUse, Language language,
            String description, BasePK createdBy) {
        var applicationEditorUseDescription = applicationEditorUseDescriptionFactory.create(applicationEditorUse,
                language, description, session.getStartTime(), Session.MAX_TIME);

        sendEvent(applicationEditorUse.getPrimaryKey(), EventTypes.MODIFY, applicationEditorUseDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return applicationEditorUseDescription;
    }

    public ApplicationEditorUseDescription getApplicationEditorUseDescription(ApplicationEditorUse applicationEditorUse, Language language, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationEditorUseDescriptions.fields())
                .from(ApplicationEditorUseDescriptions)
                .where(ApplicationEditorUseDescriptions.APPLICATION_EDITOR_USE.eq(applicationEditorUse.getPrimaryKey()),
                        ApplicationEditorUseDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationEditorUseDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationEditorUseDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationEditorUseDescription getApplicationEditorUseDescription(ApplicationEditorUse applicationEditorUse, Language language) {
        return getApplicationEditorUseDescription(applicationEditorUse, language, EntityPermission.READ_ONLY);
    }

    public ApplicationEditorUseDescription getApplicationEditorUseDescriptionForUpdate(ApplicationEditorUse applicationEditorUse, Language language) {
        return getApplicationEditorUseDescription(applicationEditorUse, language, EntityPermission.READ_WRITE);
    }

    public ApplicationEditorUseDescriptionValue getApplicationEditorUseDescriptionValue(ApplicationEditorUseDescription applicationEditorUseDescription) {
        return applicationEditorUseDescription == null? null: applicationEditorUseDescription.getApplicationEditorUseDescriptionValue().clone();
    }

    public ApplicationEditorUseDescriptionValue getApplicationEditorUseDescriptionValueForUpdate(ApplicationEditorUse applicationEditorUse, Language language) {
        return getApplicationEditorUseDescriptionValue(getApplicationEditorUseDescriptionForUpdate(applicationEditorUse, language));
    }

    private List<ApplicationEditorUseDescription> getApplicationEditorUseDescriptionsByApplicationEditorUse(ApplicationEditorUse applicationEditorUse, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationEditorUseDescriptions.fields())
                    .from(ApplicationEditorUseDescriptions)
                    .join(Languages).onKey(APPLICATION_EDITOR_USE_DESCRIPTIONS_LANGUAGE_FK)
                    .where(ApplicationEditorUseDescriptions.APPLICATION_EDITOR_USE.eq(applicationEditorUse.getPrimaryKey()),
                            ApplicationEditorUseDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME),
                    ApplicationEditorUseDescriptionFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationEditorUseDescriptions.fields())
                    .from(ApplicationEditorUseDescriptions)
                    .where(ApplicationEditorUseDescriptions.APPLICATION_EDITOR_USE.eq(applicationEditorUse.getPrimaryKey()),
                            ApplicationEditorUseDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return applicationEditorUseDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationEditorUseDescription> getApplicationEditorUseDescriptionsByApplicationEditorUse(ApplicationEditorUse applicationEditorUse) {
        return getApplicationEditorUseDescriptionsByApplicationEditorUse(applicationEditorUse, EntityPermission.READ_ONLY);
    }

    public List<ApplicationEditorUseDescription> getApplicationEditorUseDescriptionsByApplicationEditorUseForUpdate(ApplicationEditorUse applicationEditorUse) {
        return getApplicationEditorUseDescriptionsByApplicationEditorUse(applicationEditorUse, EntityPermission.READ_WRITE);
    }

    public long countApplicationEditorUseDescriptionsByApplicationEditorUse(ApplicationEditorUse applicationEditorUse) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationEditorUseDescriptions)
                .where(ApplicationEditorUseDescriptions.APPLICATION_EDITOR_USE.eq(applicationEditorUse.getPrimaryKey()),
                        ApplicationEditorUseDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ApplicationEditorUseDescription> getApplicationEditorUseDescriptionsByLanguage(Language language) {
        var query = session.getDslContext()
                .select(ApplicationEditorUseDescriptions.fields())
                .from(ApplicationEditorUseDescriptions)
                .join(ApplicationEditorUses).onKey(APPLICATION_EDITOR_USE_DESCRIPTIONS_APPLICATION_EDITOR_USE_FK)
                .join(ApplicationEditorUseDetails).onKey(APPLICATION_EDITOR_USES_LAST_DETAIL_FK)
                .join(Applications).onKey(APPLICATION_EDITOR_USE_DETAILS_APPLICATION_FK)
                .join(ApplicationDetails).onKey(APPLICATIONS_LAST_DETAIL_FK)
                .where(ApplicationEditorUseDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationEditorUseDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .orderBy(ApplicationEditorUseDetails.SORT_ORDER, ApplicationEditorUseDetails.APPLICATION_EDITOR_USE_NAME,
                        ApplicationDetails.SORT_ORDER, ApplicationDetails.APPLICATION_NAME);

        return applicationEditorUseDescriptionFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY,
                session.applyLimit(query, ApplicationEditorUseDescriptionFactory.class));
    }

    public long countApplicationEditorUseDescriptionsByLanguage(Language language) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationEditorUseDescriptions)
                .where(ApplicationEditorUseDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationEditorUseDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ApplicationEditorUseDescription getBestApplicationEditorUseDescriptionEntity(ApplicationEditorUse applicationEditorUse, Language language) {
        var applicationEditorUseDescription = getApplicationEditorUseDescription(applicationEditorUse, language);

        if(applicationEditorUseDescription == null && !language.getIsDefault()) {
            applicationEditorUseDescription = getApplicationEditorUseDescription(applicationEditorUse, partyControl.getDefaultLanguage());
        }

        return applicationEditorUseDescription;
    }

    public String getBestApplicationEditorUseDescription(ApplicationEditorUse applicationEditorUse, Language language) {
        var applicationEditorUseDescription = getBestApplicationEditorUseDescriptionEntity(applicationEditorUse, language);

        return applicationEditorUseDescription == null ? applicationEditorUse.getLastDetail().getApplicationEditorUseName()
                : applicationEditorUseDescription.getDescription();
    }

    public ApplicationEditorUseDescriptionTransfer getApplicationEditorUseDescriptionTransfer(UserVisit userVisit, ApplicationEditorUseDescription applicationEditorUseDescription) {
        return applicationEditorUseDescriptionTransferCache.getApplicationEditorUseDescriptionTransfer(userVisit, applicationEditorUseDescription);
    }

    public List<ApplicationEditorUseDescriptionTransfer> getApplicationEditorUseDescriptionTransfersByApplicationEditorUse(UserVisit userVisit, ApplicationEditorUse applicationEditorUse) {
        return getApplicationEditorUseDescriptionTransfers(userVisit, getApplicationEditorUseDescriptionsByApplicationEditorUse(applicationEditorUse));
    }

    public List<ApplicationEditorUseDescriptionTransfer> getApplicationEditorUseDescriptionTransfers(UserVisit userVisit,
            Collection<ApplicationEditorUseDescription> applicationEditorUseDescriptions) {
        List<ApplicationEditorUseDescriptionTransfer> applicationEditorUseDescriptionTransfers = new ArrayList<>(applicationEditorUseDescriptions.size());

        applicationEditorUseDescriptions.forEach((applicationEditorUseDescription) ->
                applicationEditorUseDescriptionTransfers.add(applicationEditorUseDescriptionTransferCache.getApplicationEditorUseDescriptionTransfer(userVisit, applicationEditorUseDescription))
        );

        return applicationEditorUseDescriptionTransfers;
    }

    public void updateApplicationEditorUseDescriptionFromValue(ApplicationEditorUseDescriptionValue applicationEditorUseDescriptionValue, BasePK updatedBy) {
        if(applicationEditorUseDescriptionValue.hasBeenModified()) {
            var applicationEditorUseDescription = applicationEditorUseDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    applicationEditorUseDescriptionValue.getPrimaryKey());

            applicationEditorUseDescription.setThruTime(session.getStartTime());
            applicationEditorUseDescription.store();

            var applicationEditorUse = applicationEditorUseDescription.getApplicationEditorUse();
            var language = applicationEditorUseDescription.getLanguage();
            var description = applicationEditorUseDescriptionValue.getDescription();

            applicationEditorUseDescription = applicationEditorUseDescriptionFactory.create(applicationEditorUse, language, description,
                    session.getStartTime(), Session.MAX_TIME);

            sendEvent(applicationEditorUse.getPrimaryKey(), EventTypes.MODIFY, applicationEditorUseDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteApplicationEditorUseDescription(ApplicationEditorUseDescription applicationEditorUseDescription, BasePK deletedBy) {
        applicationEditorUseDescription.setThruTime(session.getStartTime());

        sendEvent(applicationEditorUseDescription.getApplicationEditorUsePK(), EventTypes.MODIFY, applicationEditorUseDescription.getPrimaryKey(), EventTypes.DELETE, deletedBy);

    }

    public void deleteApplicationEditorUseDescriptionsByApplicationEditorUse(ApplicationEditorUse applicationEditorUse, BasePK deletedBy) {
        var applicationEditorUseDescriptions = getApplicationEditorUseDescriptionsByApplicationEditorUseForUpdate(applicationEditorUse);

        applicationEditorUseDescriptions.forEach((applicationEditorUseDescription) ->
                deleteApplicationEditorUseDescription(applicationEditorUseDescription, deletedBy)
        );
    }

    // --------------------------------------------------------------------------------
    //   Application Views
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationViewDetailFactory applicationViewDetailFactory;

    @Inject
    protected ApplicationViewFactory applicationViewFactory;

    @Inject
    ApplicationViewTransferCache applicationViewTransferCache;

    public ApplicationView createApplicationView(Application application, String applicationViewName, Boolean requiresContext,
            EntityType contextEntityType, BasePK createdBy) {
        var applicationView = applicationViewFactory.create();
        var applicationViewDetail = applicationViewDetailFactory.create(applicationView, application, applicationViewName,
                requiresContext, contextEntityType, session.getStartTime(), Session.MAX_TIME);

        applicationView = applicationViewFactory.getEntityFromPK(EntityPermission.READ_WRITE, applicationView.getPrimaryKey());
        applicationView.setActiveDetail(applicationViewDetail);
        applicationView.setLastDetail(applicationViewDetail);
        applicationView.store();

        sendEvent(applicationView.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return applicationView;
    }

    public ApplicationView getApplicationViewByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var applicationViewPK = new ApplicationViewPK(entityInstance.getEntityUniqueId());
        var applicationView = applicationViewFactory.getEntityFromPK(EntityPermission.READ_ONLY, applicationViewPK);

        if(applicationView != null && entityPermission == EntityPermission.READ_WRITE) {
            applicationFactory.getEntityFromPK(EntityPermission.READ_WRITE, applicationView.getLastDetail().getApplicationPK());
            applicationView = applicationViewFactory.getEntityFromPK(EntityPermission.READ_WRITE, applicationViewPK);
        }

        return applicationView;
    }

    public long countApplicationViewsByApplication(final Application application) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationViews)
                .join(ApplicationViewDetails).onKey(APPLICATION_VIEWS_LAST_DETAIL_FK)
                .where(ApplicationViewDetails.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationViewDetails.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ApplicationView getApplicationViewByName(Application application, String applicationViewName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationViews.fields())
                .from(ApplicationViews)
                .join(ApplicationViewDetails).onKey(APPLICATION_VIEWS_LAST_DETAIL_FK)
                .where(ApplicationViewDetails.APPLICATION.eq(application.getPrimaryKey()),
                        ApplicationViewDetails.APPLICATION_VIEW_NAME.eq(applicationViewName),
                        ApplicationViewDetails.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationViewFactory.getEntityFromQuery(entityPermission, query);
    }

    private List<ApplicationView> getApplicationViewsByApplication(Application application, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationViews.fields())
                    .from(ApplicationViews)
                    .join(ApplicationViewDetails).onKey(APPLICATION_VIEWS_LAST_DETAIL_FK)
                    .where(ApplicationViewDetails.APPLICATION.eq(application.getPrimaryKey()),
                            ApplicationViewDetails.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(ApplicationViewDetails.APPLICATION_VIEW_NAME),
                    ApplicationViewFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationViews.fields())
                    .from(ApplicationViews)
                    .join(ApplicationViewDetails).onKey(APPLICATION_VIEWS_ACTIVE_DETAIL_FK)
                    .where(ApplicationViewDetails.APPLICATION.eq(application.getPrimaryKey()))
                    .forUpdate();
        };

        return applicationViewFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationView> getApplicationViewsByApplication(Application application) {
        return getApplicationViewsByApplication(application, EntityPermission.READ_ONLY);
    }

    public List<ApplicationView> getApplicationViewsByApplicationForUpdate(Application application) {
        return getApplicationViewsByApplication(application, EntityPermission.READ_WRITE);
    }

    public ApplicationViewTransfer getApplicationViewTransfer(UserVisit userVisit, ApplicationView applicationView) {
        return applicationViewTransferCache.getApplicationViewTransfer(userVisit, applicationView);
    }

    public List<ApplicationViewTransfer> getApplicationViewTransfers(UserVisit userVisit, Collection<ApplicationView> applicationViews) {
        List<ApplicationViewTransfer> applicationViewTransfers = new ArrayList<>(applicationViews.size());

        applicationViews.forEach((applicationView) ->
                applicationViewTransfers.add(applicationViewTransferCache.getApplicationViewTransfer(userVisit, applicationView))
        );

        return applicationViewTransfers;
    }

    public void updateApplicationView(ApplicationView applicationView, String applicationViewName, Boolean requiresContext, BasePK updatedBy) {
        var applicationViewDetail = applicationView.getLastDetailForUpdate();

        if(!applicationViewName.equals(applicationViewDetail.getApplicationViewName())
                || !requiresContext.equals(applicationViewDetail.getRequiresContext())) {
            applicationViewDetail.setThruTime(session.getStartTime());
            applicationViewDetail.store();

            var updatedDetail = applicationViewDetailFactory.create(applicationView, applicationViewDetail.getApplication(),
                    applicationViewName, requiresContext, applicationViewDetail.getContextEntityType(),
                    session.getStartTime(), Session.MAX_TIME);
            applicationView.setActiveDetail(updatedDetail);
            applicationView.setLastDetail(updatedDetail);
            applicationView.store();

            sendEvent(applicationView.getPrimaryKey(), EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void deleteApplicationView(ApplicationView applicationView, BasePK deletedBy) {
        var applicationViewDetail = applicationView.getLastDetailForUpdate();

        partyApplicationViewCameraControl.deletePartyApplicationViewCamerasByApplicationView(applicationView, deletedBy);
        partyApplicationViewCameraPreferenceControl.deletePartyApplicationViewCameraPreferencesByApplicationView(applicationView, deletedBy);
        deleteApplicationViewDescriptionsByApplicationView(applicationView, deletedBy);

        applicationViewDetail.setThruTime(session.getStartTime());
        applicationView.setActiveDetail(null);
        applicationView.store();

        sendEvent(applicationView.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteApplicationViewsByApplication(Application application, BasePK deletedBy) {
        getApplicationViewsByApplicationForUpdate(application).forEach(applicationView -> deleteApplicationView(applicationView, deletedBy));
    }

    // --------------------------------------------------------------------------------
    //   Application View Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected ApplicationViewDescriptionFactory applicationViewDescriptionFactory;

    @Inject
    ApplicationViewDescriptionTransferCache applicationViewDescriptionTransferCache;

    public ApplicationViewDescription createApplicationViewDescription(ApplicationView applicationView, Language language,
            String description, BasePK createdBy) {
        var applicationViewDescription = applicationViewDescriptionFactory.create(applicationView,
                language, description, session.getStartTime(), Session.MAX_TIME);

        sendEvent(applicationView.getPrimaryKey(), EventTypes.MODIFY, applicationViewDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return applicationViewDescription;
    }

    public ApplicationViewDescription getApplicationViewDescription(ApplicationView applicationView, Language language, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ApplicationViewDescriptions.fields())
                .from(ApplicationViewDescriptions)
                .where(ApplicationViewDescriptions.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                        ApplicationViewDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ApplicationViewDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return applicationViewDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ApplicationViewDescription getApplicationViewDescription(ApplicationView applicationView, Language language) {
        return getApplicationViewDescription(applicationView, language, EntityPermission.READ_ONLY);
    }

    public ApplicationViewDescriptionValue getApplicationViewDescriptionValue(ApplicationViewDescription applicationViewDescription) {
        return applicationViewDescription == null? null: applicationViewDescription.getApplicationViewDescriptionValue().clone();
    }

    private List<ApplicationViewDescription> getApplicationViewDescriptionsByApplicationView(ApplicationView applicationView, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ApplicationViewDescriptions.fields())
                    .from(ApplicationViewDescriptions)
                    .join(Languages).onKey(APPLICATION_VIEW_DESCRIPTIONS_LANGUAGE_FK)
                    .where(ApplicationViewDescriptions.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                            ApplicationViewDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME),
                    ApplicationViewDescriptionFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ApplicationViewDescriptions.fields())
                    .from(ApplicationViewDescriptions)
                    .where(ApplicationViewDescriptions.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                            ApplicationViewDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return applicationViewDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ApplicationViewDescription> getApplicationViewDescriptionsByApplicationView(ApplicationView applicationView) {
        return getApplicationViewDescriptionsByApplicationView(applicationView, EntityPermission.READ_ONLY);
    }

    public List<ApplicationViewDescription> getApplicationViewDescriptionsByApplicationViewForUpdate(ApplicationView applicationView) {
        return getApplicationViewDescriptionsByApplicationView(applicationView, EntityPermission.READ_WRITE);
    }

    public long countApplicationViewDescriptionsByApplicationView(ApplicationView applicationView) {
        return session.getDslContext()
                .selectCount()
                .from(ApplicationViewDescriptions)
                .where(ApplicationViewDescriptions.APPLICATION_VIEW.eq(applicationView.getPrimaryKey()),
                        ApplicationViewDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ApplicationViewDescription getBestApplicationViewDescriptionEntity(ApplicationView applicationView, Language language) {
        var applicationViewDescription = getApplicationViewDescription(applicationView, language);

        if(applicationViewDescription == null && !language.getIsDefault()) {
            applicationViewDescription = getApplicationViewDescription(applicationView, partyControl.getDefaultLanguage());
        }

        return applicationViewDescription;
    }

    public String getBestApplicationViewDescription(ApplicationView applicationView, Language language) {
        var applicationViewDescription = getBestApplicationViewDescriptionEntity(applicationView, language);

        return applicationViewDescription == null ? applicationView.getLastDetail().getApplicationViewName()
                : applicationViewDescription.getDescription();
    }

    public ApplicationViewDescriptionTransfer getApplicationViewDescriptionTransfer(UserVisit userVisit, ApplicationViewDescription applicationViewDescription) {
        return applicationViewDescriptionTransferCache.getApplicationViewDescriptionTransfer(userVisit, applicationViewDescription);
    }

    public List<ApplicationViewDescriptionTransfer> getApplicationViewDescriptionTransfers(UserVisit userVisit,
            Collection<ApplicationViewDescription> applicationViewDescriptions) {
        List<ApplicationViewDescriptionTransfer> applicationViewDescriptionTransfers = new ArrayList<>(applicationViewDescriptions.size());

        applicationViewDescriptions.forEach((applicationViewDescription) ->
                applicationViewDescriptionTransfers.add(applicationViewDescriptionTransferCache.getApplicationViewDescriptionTransfer(userVisit, applicationViewDescription))
        );

        return applicationViewDescriptionTransfers;
    }

    public void updateApplicationViewDescriptionFromValue(ApplicationViewDescriptionValue applicationViewDescriptionValue, BasePK updatedBy) {
        if(applicationViewDescriptionValue.hasBeenModified()) {
            var applicationViewDescription = applicationViewDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    applicationViewDescriptionValue.getPrimaryKey());

            applicationViewDescription.setThruTime(session.getStartTime());
            applicationViewDescription.store();

            var applicationView = applicationViewDescription.getApplicationView();
            var language = applicationViewDescription.getLanguage();
            var description = applicationViewDescriptionValue.getDescription();

            applicationViewDescription = applicationViewDescriptionFactory.create(applicationView, language, description,
                    session.getStartTime(), Session.MAX_TIME);

            sendEvent(applicationView.getPrimaryKey(), EventTypes.MODIFY, applicationViewDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteApplicationViewDescription(ApplicationViewDescription applicationViewDescription, BasePK deletedBy) {
        applicationViewDescription.setThruTime(session.getStartTime());

        sendEvent(applicationViewDescription.getApplicationViewPK(), EventTypes.MODIFY, applicationViewDescription.getPrimaryKey(), EventTypes.DELETE, deletedBy);
    }

    public void deleteApplicationViewDescriptionsByApplicationView(ApplicationView applicationView, BasePK deletedBy) {
        var applicationViewDescriptions = getApplicationViewDescriptionsByApplicationViewForUpdate(applicationView);

        applicationViewDescriptions.forEach((applicationViewDescription) ->
                deleteApplicationViewDescription(applicationViewDescription, deletedBy)
        );
    }

}
