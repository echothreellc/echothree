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
import com.echothree.model.control.core.common.transfer.ComponentStageTransfer;
import com.echothree.model.control.core.common.transfer.ComponentTransfer;
import com.echothree.model.control.core.common.transfer.ComponentVendorResultTransfer;
import com.echothree.model.control.core.common.transfer.ComponentVendorTransfer;
import com.echothree.model.control.core.common.transfer.ComponentVersionTransfer;
import com.echothree.model.control.core.server.graphql.ComponentVendorObject;
import com.echothree.model.control.core.server.transfer.ComponentVendorTransferCache;
import com.echothree.model.control.core.server.transfer.ComponentVersionTransferCache;
import com.echothree.model.control.search.common.SearchOptions;
import com.echothree.model.control.search.server.control.SearchControl;
import com.echothree.model.data.core.common.pk.ComponentPK;
import com.echothree.model.data.core.common.pk.ComponentStagePK;
import com.echothree.model.data.core.common.pk.ComponentVendorPK;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.MimeType;
import com.echothree.model.data.core.server.factory.ComponentDetailFactory;
import com.echothree.model.data.core.server.factory.ComponentFactory;
import com.echothree.model.data.core.server.factory.ComponentStageDetailFactory;
import com.echothree.model.data.core.server.factory.ComponentStageFactory;
import com.echothree.model.data.core.server.factory.ComponentVendorDetailFactory;
import com.echothree.model.data.core.server.factory.ComponentVendorFactory;
import com.echothree.model.data.core.server.factory.ComponentVersionFactory;
import com.echothree.model.data.core.server.value.ComponentDetailValue;
import com.echothree.model.data.core.server.value.ComponentStageDetailValue;
import com.echothree.model.data.core.server.value.ComponentVersionValue;
import com.echothree.model.data.core.server.value.ComponentVendorDetailValue;
import com.echothree.model.data.search.common.CachedExecutedSearchResultConstants;
import com.echothree.model.data.search.common.SearchResultConstants;
import com.echothree.model.data.search.server.entity.UserVisitSearch;
import com.echothree.model.data.search.server.factory.CachedExecutedSearchResultFactory;
import com.echothree.model.data.search.server.factory.SearchResultFactory;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENTS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENTS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENT_STAGES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENT_VERSIONS_COMPONENT_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENT_DETAILS_COMPONENT_VENDOR_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENT_VENDORS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.COMPONENT_VENDORS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.search.SearchForeignKeys.CACHED_EXECUTED_SEARCH_RESULTS_ENTITY_INSTANCE_FK;
import static com.echothree.model.jooq.server.keys.search.SearchForeignKeys.SEARCH_RESULTS_ENTITY_INSTANCE_FK;
import static com.echothree.model.jooq.server.tables.core.ComponentDetails.ComponentDetails;
import static com.echothree.model.jooq.server.tables.core.ComponentStageDetails.ComponentStageDetails;
import static com.echothree.model.jooq.server.tables.core.ComponentStages.ComponentStages;
import static com.echothree.model.jooq.server.tables.core.ComponentVendorDetails.ComponentVendorDetails;
import static com.echothree.model.jooq.server.tables.core.ComponentVendors.ComponentVendors;
import static com.echothree.model.jooq.server.tables.core.ComponentVersions.ComponentVersions;
import static com.echothree.model.jooq.server.tables.core.Components.Components;
import static com.echothree.model.jooq.server.tables.core.EntityInstances.EntityInstances;
import static com.echothree.model.jooq.server.tables.search.CachedExecutedSearchResults.CachedExecutedSearchResults;
import static com.echothree.model.jooq.server.tables.search.SearchResults.SearchResults;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.cdi.CommandScope;
import com.echothree.util.server.control.BaseModelControl;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import org.jooq.Select;
import static org.jooq.impl.DSL.noCondition;

@CommandScope
public class ComponentControl
        extends BaseModelControl {

    @Inject
    protected EntityTypeControl entityTypeControl;

    /** Creates a new instance of ComponentControl */
    protected ComponentControl() {
        super();
    }

    // --------------------------------------------------------------------------------
    //   Component Vendors
    // --------------------------------------------------------------------------------

    @Inject
    protected ComponentVendorDetailFactory componentVendorDetailFactory;

    @Inject
    protected ComponentVendorFactory componentVendorFactory;

    @Inject
    ComponentVendorTransferCache componentVendorTransferCache;

    public ComponentVendor createComponentVendor(String componentVendorName, String description, MimeType guidanceMimeType,
            String guidance, BasePK createdBy) {
        var componentVendor = componentVendorFactory.create();
        var componentVendorDetail = componentVendorDetailFactory.create(componentVendor,
                componentVendorName, description, guidanceMimeType, guidance, session.getStartTime(), Session.MAX_TIME);

        // Convert to R/W
        componentVendor = componentVendorFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                componentVendor.getPrimaryKey());
        componentVendor.setActiveDetail(componentVendorDetail);
        componentVendor.setLastDetail(componentVendorDetail);
        componentVendor.store();

        sendEvent(componentVendor.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return componentVendor;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.ComponentVendor */
    public ComponentVendor getComponentVendorByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ComponentVendorPK(entityInstance.getEntityUniqueId());

        return componentVendorFactory.getEntityFromPK(entityPermission, pk);
    }

    public ComponentVendor getComponentVendorByEntityInstance(EntityInstance entityInstance) {
        return getComponentVendorByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public ComponentVendor getComponentVendorByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getComponentVendorByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countComponentVendors() {
        return session.getDslContext()
                .selectCount()
                .from(ComponentVendors)
                .join(ComponentVendorDetails).onKey(COMPONENT_VENDORS_ACTIVE_DETAIL_FK)
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ComponentVendor getComponentVendorByName(String componentVendorName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ComponentVendors.fields())
                .from(ComponentVendors)
                .join(ComponentVendorDetails).onKey(COMPONENT_VENDORS_ACTIVE_DETAIL_FK)
                .where(ComponentVendorDetails.COMPONENT_VENDOR_NAME.eq(componentVendorName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return componentVendorFactory.getEntityFromQuery(entityPermission, query);
    }

    public ComponentVendor getComponentVendorByName(String componentVendorName) {
        return getComponentVendorByName(componentVendorName, EntityPermission.READ_ONLY);
    }

    public ComponentVendor getComponentVendorByNameForUpdate(String componentVendorName) {
        return getComponentVendorByName(componentVendorName, EntityPermission.READ_WRITE);
    }

    public ComponentVendorDetailValue getComponentVendorDetailValueForUpdate(ComponentVendor componentVendor) {
        return componentVendor == null? null: componentVendor.getLastDetailForUpdate().getComponentVendorDetailValue().clone();
    }

    public ComponentVendorDetailValue getComponentVendorDetailValueByNameForUpdate(String componentVendorName) {
        return getComponentVendorDetailValueForUpdate(getComponentVendorByNameForUpdate(componentVendorName));
    }

    private final Map<String, ComponentVendor> componentVendorCache = new HashMap<>();

    public ComponentVendor getComponentVendorByNameFromCache(String componentVendorName) {
        var componentVendor = componentVendorCache.get(componentVendorName);

        if(componentVendor == null) {
            componentVendor = getComponentVendorByName(componentVendorName);

            if(componentVendor != null) {
                componentVendorCache.put(componentVendorName, componentVendor);
            }
        }

        return componentVendor;
    }

    public List<ComponentVendor> getComponentVendors() {
        var query = session.applyLimit(session.getDslContext()
                .select(ComponentVendors.fields())
                .from(ComponentVendors)
                .join(ComponentVendorDetails).onKey(COMPONENT_VENDORS_ACTIVE_DETAIL_FK)
                .orderBy(ComponentVendorDetails.COMPONENT_VENDOR_NAME),
                ComponentVendorFactory.class);

        return componentVendorFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY, query);
    }

    public ComponentVendorTransfer getComponentVendorTransfer(UserVisit userVisit, ComponentVendor componentVendor) {
        return componentVendorTransferCache.getComponentVendorTransfer(userVisit, componentVendor);
    }

    public List<ComponentVendorTransfer> getComponentVendorTransfers(UserVisit userVisit, Collection<ComponentVendor> componentVendors) {
        var componentVendorTransfers = new ArrayList<ComponentVendorTransfer>(componentVendors.size());

        componentVendors.forEach((componentVendor) ->
                componentVendorTransfers.add(componentVendorTransferCache.getComponentVendorTransfer(userVisit, componentVendor))
        );

        return componentVendorTransfers;
    }

    public List<ComponentVendorTransfer> getComponentVendorTransfers(UserVisit userVisit) {
        return getComponentVendorTransfers(userVisit, getComponentVendors());
    }

    public void updateComponentVendorFromValue(ComponentVendorDetailValue componentVendorDetailValue, BasePK updatedBy) {
        if(componentVendorDetailValue.hasBeenModified()) {
            var componentVendor = componentVendorFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    componentVendorDetailValue.getComponentVendorPK());
            var componentVendorDetail = componentVendor.getActiveDetailForUpdate();

            componentVendorDetail.setThruTime(session.getStartTime());
            componentVendorDetail.store();

            var componentVendorPK = componentVendorDetail.getComponentVendorPK();
            var componentVendorName = componentVendorDetailValue.getComponentVendorName();
            var description = componentVendorDetailValue.getDescription();

            componentVendorDetail = componentVendorDetailFactory.create(componentVendorPK,
                    componentVendorName, description, componentVendorDetailValue.getGuidanceMimeTypePK(),
                    componentVendorDetailValue.getGuidance(), session.getStartTime(), Session.MAX_TIME);

            componentVendor.setActiveDetail(componentVendorDetail);
            componentVendor.setLastDetail(componentVendorDetail);

            sendEvent(componentVendorPK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public ComponentVendor getComponentVendorByPK(ComponentVendorPK pk) {
        return componentVendorFactory.getEntityFromPK(EntityPermission.READ_ONLY, pk);
    }

    public void deleteComponentVendor(ComponentVendor componentVendor, BasePK deletedBy) {
        deleteComponentsByComponentVendor(componentVendor, deletedBy);
        entityTypeControl.deleteEntityTypesByComponentVendor(componentVendor, deletedBy);

        var componentVendorDetail = componentVendor.getLastDetailForUpdate();
        componentVendorDetail.setThruTime(session.getStartTime());
        componentVendor.setActiveDetail(null);
        componentVendor.store();

        sendEvent(componentVendor.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Component Vendor Searches
    // --------------------------------------------------------------------------------

    @Inject
    protected SearchControl searchControl;

    private List<Long> getComponentVendorIdsFromUserVisitSearch(UserVisitSearch userVisitSearch) {
        var search = userVisitSearch.getSearch();
        var cachedSearch = search.getCachedSearch();
        Select<?> query;

        if(cachedSearch == null) {
            query = session.applyLimit(session.getDslContext()
                    .select(EntityInstances.ENTITY_UNIQUE)
                    .from(SearchResults)
                    .join(EntityInstances).onKey(SEARCH_RESULTS_ENTITY_INSTANCE_FK)
                    .where(SearchResults.SEARCH.eq(search.getPrimaryKey()))
                    .orderBy(SearchResults.SORT_ORDER, SearchResults.ENTITY_INSTANCE), SearchResultFactory.class);
        } else {
            var cachedExecutedSearch = searchControl.getCachedExecutedSearch(cachedSearch);

            session.copyLimit(SearchResultConstants.ENTITY_TYPE_NAME, CachedExecutedSearchResultConstants.ENTITY_TYPE_NAME);

            query = session.applyLimit(session.getDslContext()
                    .select(EntityInstances.ENTITY_UNIQUE)
                    .from(CachedExecutedSearchResults)
                    .join(EntityInstances).onKey(CACHED_EXECUTED_SEARCH_RESULTS_ENTITY_INSTANCE_FK)
                    .where(CachedExecutedSearchResults.CACHED_EXECUTED_SEARCH.eq(cachedExecutedSearch.getPrimaryKey()))
                    .orderBy(CachedExecutedSearchResults.SORT_ORDER, CachedExecutedSearchResults.ENTITY_INSTANCE),
                    CachedExecutedSearchResultFactory.class);
        }

        return query.fetch(EntityInstances.ENTITY_UNIQUE);
    }

    public List<ComponentVendorResultTransfer> getComponentVendorResultTransfers(UserVisit userVisit, UserVisitSearch userVisitSearch) {
        var entityIds = getComponentVendorIdsFromUserVisitSearch(userVisitSearch);
        var componentVendorResultTransfers = new ArrayList<ComponentVendorResultTransfer>(entityIds.size());
        var options = session.getOptions();
        var includeComponentVendor = options != null && options.contains(SearchOptions.ComponentVendorResultIncludeComponentVendor);

        for(var entityUniqueId : entityIds) {
            var componentVendor = componentVendorFactory.getEntityFromPK(EntityPermission.READ_ONLY, new ComponentVendorPK(entityUniqueId));
            var componentVendorDetail = componentVendor.getLastDetail();

            componentVendorResultTransfers.add(new ComponentVendorResultTransfer(componentVendorDetail.getComponentVendorName(),
                    includeComponentVendor ? getComponentVendorTransfer(userVisit, componentVendor) : null));
        }

        return componentVendorResultTransfers;
    }

    public List<ComponentVendorObject> getComponentVendorObjectsFromUserVisitSearch(UserVisitSearch userVisitSearch) {
        var componentVendorObjects = new ArrayList<ComponentVendorObject>();

        for(var entityUniqueId : getComponentVendorIdsFromUserVisitSearch(userVisitSearch)) {
            var componentVendor = getComponentVendorByPK(new ComponentVendorPK(entityUniqueId));

            componentVendorObjects.add(new ComponentVendorObject(componentVendor));
        }

        return componentVendorObjects;
    }

    // --------------------------------------------------------------------------------
    //   Components
    // --------------------------------------------------------------------------------

    @Inject
    protected ComponentDetailFactory componentDetailFactory;

    @Inject
    protected ComponentFactory componentFactory;

    public Component createComponent(ComponentVendor componentVendor, String componentName, String description, BasePK createdBy) {
        var component = componentFactory.create();
        var componentDetail = componentDetailFactory.create(componentVendor, component,
                componentName, description, session.getStartTime(), Session.MAX_TIME);

        // Convert to R/W
        component = componentFactory.getEntityFromPK(EntityPermission.READ_WRITE, component.getPrimaryKey());
        component.setActiveDetail(componentDetail);
        component.setLastDetail(componentDetail);
        component.store();

        sendEvent(component.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return component;
    }

    public Component getComponentByName(ComponentVendor componentVendor, String componentName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Components.fields())
                .from(Components)
                .join(ComponentDetails).onKey(COMPONENTS_ACTIVE_DETAIL_FK)
                .where(ComponentDetails.COMPONENT_VENDOR.eq(componentVendor.getPrimaryKey()),
                        ComponentDetails.COMPONENT_NAME.eq(componentName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return componentFactory.getEntityFromQuery(entityPermission, query);
    }

    public Component getComponentByName(ComponentVendor componentVendor, String componentName) {
        return getComponentByName(componentVendor, componentName, EntityPermission.READ_ONLY);
    }

    public Component getComponentByNameForUpdate(ComponentVendor componentVendor, String componentName) {
        return getComponentByName(componentVendor, componentName, EntityPermission.READ_WRITE);
    }

    /** The EntityInstance must have type ECHO_THREE.Component. */
    public Component getComponentByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Components.fields())
                .from(Components)
                .where(Components.COMPONENT.eq(new ComponentPK(entityInstance.getEntityUniqueId())),
                        Components.ACTIVE_DETAIL.isNotNull());

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return componentFactory.getEntityFromQuery(entityPermission, query);
    }

    public long countComponents(ComponentVendor componentVendor) {
        return session.getDslContext()
                .selectCount()
                .from(Components)
                .join(ComponentDetails).onKey(COMPONENTS_ACTIVE_DETAIL_FK)
                .where(componentVendor == null ? noCondition() : ComponentDetails.COMPONENT_VENDOR.eq(componentVendor.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<Component> getComponents(ComponentVendor componentVendor) {
        var baseQuery = session.getDslContext()
                .select(Components.fields())
                .from(Components)
                .join(ComponentDetails).onKey(COMPONENTS_ACTIVE_DETAIL_FK)
                .join(ComponentVendors).onKey(COMPONENT_DETAILS_COMPONENT_VENDOR_FK)
                .join(ComponentVendorDetails).onKey(COMPONENT_VENDORS_LAST_DETAIL_FK)
                .where(componentVendor == null ? noCondition() : ComponentDetails.COMPONENT_VENDOR.eq(componentVendor.getPrimaryKey()))
                .orderBy(ComponentVendorDetails.COMPONENT_VENDOR_NAME, ComponentDetails.COMPONENT_NAME);

        var query = session.applyLimit(baseQuery, ComponentFactory.class);

        return componentFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY, query);
    }

    public List<Component> getComponentsByComponentVendorForUpdate(ComponentVendor componentVendor) {
        var query = session.getDslContext()
                .select(Components.fields())
                .from(Components)
                .join(ComponentDetails).onKey(COMPONENTS_ACTIVE_DETAIL_FK)
                .where(ComponentDetails.COMPONENT_VENDOR.eq(componentVendor.getPrimaryKey()))
                .orderBy(Components.COMPONENT)
                .forUpdate();

        return componentFactory.getEntitiesFromQuery(EntityPermission.READ_WRITE, query);
    }

    public ComponentTransfer getComponentTransfer(UserVisit userVisit, Component component) {
        var componentDetail = component.getActiveDetail();
        var componentTransfer = new ComponentTransfer(getComponentVendorTransfer(userVisit, componentDetail.getComponentVendor()),
                componentDetail.getComponentName(), componentDetail.getDescription());
        componentTransfer.setEntityInstance(entityInstanceControl.getEntityInstanceTransfer(userVisit, component, false, false, false, true));

        return componentTransfer;
    }

    public List<ComponentTransfer> getComponentTransfers(UserVisit userVisit, Collection<Component> components) {
        return components.stream()
                .map(component -> getComponentTransfer(userVisit, component))
                .toList();
    }

    public void updateComponentFromValue(ComponentDetailValue componentDetailValue, BasePK updatedBy) {
        if(componentDetailValue.hasBeenModified()) {
            var componentPK = componentDetailValue.getComponentPK();
            var component = componentFactory.getEntityFromPK(EntityPermission.READ_WRITE, componentPK);
            var componentDetail = component.getActiveDetailForUpdate();

            componentDetail.setThruTime(session.getStartTime());
            componentDetail.store();

            componentDetail = componentDetailFactory.create(componentDetail.getComponentVendorPK(), componentPK,
                    componentDetailValue.getComponentName(), componentDetailValue.getDescription(), session.getStartTime(), Session.MAX_TIME);
            component.setActiveDetail(componentDetail);
            component.setLastDetail(componentDetail);

            sendEvent(componentPK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void deleteComponent(Component component, BasePK deletedBy) {
        deleteComponentVersionsByComponent(component);

        var componentDetail = component.getLastDetailForUpdate();
        componentDetail.setThruTime(session.getStartTime());
        component.setActiveDetail(null);
        component.store();

        sendEvent(component.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteComponentsByComponentVendor(ComponentVendor componentVendor, BasePK deletedBy) {
        getComponentsByComponentVendorForUpdate(componentVendor)
                .forEach(component -> deleteComponent(component, deletedBy));
    }

    // --------------------------------------------------------------------------------
    //   Component Stages
    // --------------------------------------------------------------------------------

    @Inject
    protected ComponentStageDetailFactory componentStageDetailFactory;

    @Inject
    protected ComponentStageFactory componentStageFactory;

    public ComponentStage createComponentStage(String componentStageName, String description, Integer relativeAge, BasePK createdBy) {
        var componentStage = componentStageFactory.create();
        var componentStageDetail = componentStageDetailFactory.create(componentStage, componentStageName, description,
                relativeAge, session.getStartTime(), Session.MAX_TIME);

        componentStage = componentStageFactory.getEntityFromPK(EntityPermission.READ_WRITE, componentStage.getPrimaryKey());
        componentStage.setActiveDetail(componentStageDetail);
        componentStage.setLastDetail(componentStageDetail);
        componentStage.store();

        sendEvent(componentStage.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return componentStage;
    }

    public ComponentStage getComponentStageByName(String componentStageName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ComponentStages.fields())
                .from(ComponentStages)
                .join(ComponentStageDetails).onKey(COMPONENT_STAGES_LAST_DETAIL_FK)
                .where(ComponentStages.ACTIVE_DETAIL.isNotNull(),
                        ComponentStageDetails.COMPONENT_STAGE_NAME.eq(componentStageName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return componentStageFactory.getEntityFromQuery(entityPermission, query);
    }

    public ComponentStage getComponentStageByName(String componentStageName) {
        return getComponentStageByName(componentStageName, EntityPermission.READ_ONLY);
    }

    public ComponentStage getComponentStageByNameForUpdate(String componentStageName) {
        return getComponentStageByName(componentStageName, EntityPermission.READ_WRITE);
    }

    /** The EntityInstance must have type ECHO_THREE.ComponentStage. */
    public ComponentStage getComponentStageByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var componentStagePK = new ComponentStagePK(entityInstance.getEntityUniqueId());
        var baseQuery = session.getDslContext()
                .select(ComponentStages.fields())
                .from(ComponentStages)
                .where(ComponentStages.COMPONENT_STAGE.eq(componentStagePK),
                        ComponentStages.ACTIVE_DETAIL.isNotNull());

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return componentStageFactory.getEntityFromQuery(entityPermission, query);
    }

    public long countComponentStages() {
        return session.getDslContext()
                .selectCount()
                .from(ComponentStages)
                .where(ComponentStages.ACTIVE_DETAIL.isNotNull())
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ComponentStage> getComponentStages() {
        var baseQuery = session.getDslContext()
                .select(ComponentStages.fields())
                .from(ComponentStages)
                .join(ComponentStageDetails).onKey(COMPONENT_STAGES_LAST_DETAIL_FK)
                .where(ComponentStages.ACTIVE_DETAIL.isNotNull())
                .orderBy(ComponentStageDetails.RELATIVE_AGE, ComponentStageDetails.COMPONENT_STAGE_NAME);

        var query = session.applyLimit(baseQuery, ComponentStageFactory.class);

        return componentStageFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY, query);
    }

    public ComponentStageTransfer getComponentStageTransfer(UserVisit userVisit, ComponentStage componentStage) {
        var componentStageDetail = componentStage.getLastDetail();
        var componentStageTransfer = new ComponentStageTransfer(componentStageDetail.getComponentStageName(),
                componentStageDetail.getDescription(), componentStageDetail.getRelativeAge());
        componentStageTransfer.setEntityInstance(entityInstanceControl.getEntityInstanceTransfer(userVisit, componentStage, false, false, false, true));

        return componentStageTransfer;
    }

    public void updateComponentStageFromValue(ComponentStageDetailValue componentStageDetailValue, BasePK updatedBy) {
        if(componentStageDetailValue.hasBeenModified()) {
            var componentStagePK = componentStageDetailValue.getComponentStagePK();
            var componentStage = componentStageFactory.getEntityFromPK(EntityPermission.READ_WRITE, componentStagePK);
            var componentStageDetail = componentStage.getActiveDetailForUpdate();

            componentStageDetail.setThruTime(session.getStartTime());
            componentStageDetail.store();

            componentStageDetail = componentStageDetailFactory.create(componentStagePK, componentStageDetailValue.getComponentStageName(),
                    componentStageDetailValue.getDescription(), componentStageDetailValue.getRelativeAge(), session.getStartTime(), Session.MAX_TIME);
            componentStage.setActiveDetail(componentStageDetail);
            componentStage.setLastDetail(componentStageDetail);

            sendEvent(componentStagePK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void deleteComponentStage(ComponentStage componentStage, BasePK deletedBy) {
        deleteComponentVersionsByComponentStage(componentStage);

        var componentStageDetail = componentStage.getLastDetailForUpdate();
        componentStageDetail.setThruTime(session.getStartTime());
        componentStage.setActiveDetail(null);
        componentStage.store();

        sendEvent(componentStage.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Component Versions
    // --------------------------------------------------------------------------------

    @Inject
    protected ComponentVersionFactory componentVersionFactory;

    @Inject
    ComponentVersionTransferCache componentVersionTransferCache;

    public ComponentVersion createComponentVersion(Component component, Integer majorRevision, Integer minorRevision,
            ComponentStage componentStage, Integer buildNumber, BasePK createdBy) {
        var componentVersion = componentVersionFactory.create(component, majorRevision, minorRevision, componentStage,
                buildNumber, session.getStartTime(), Session.MAX_TIME);

        sendEvent(component.getPrimaryKey(), EventTypes.MODIFY, componentVersion.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return componentVersion;
    }

    public ComponentVersion getComponentVersion(Component component, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ComponentVersions.fields())
                .from(ComponentVersions)
                .where(ComponentVersions.COMPONENT.eq(component.getPrimaryKey()),
                        ComponentVersions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return componentVersionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ComponentVersion getComponentVersion(Component component) {
        return getComponentVersion(component, EntityPermission.READ_ONLY);
    }

    public ComponentVersion getComponentVersionForUpdate(Component component) {
        return getComponentVersion(component, EntityPermission.READ_WRITE);
    }

    public void updateComponentVersionFromValue(ComponentVersionValue componentVersionValue, BasePK updatedBy) {
        if(componentVersionValue.hasBeenModified()) {
            var componentVersion = componentVersionFactory.getEntityFromValue(EntityPermission.READ_WRITE, componentVersionValue);
            var componentPK = componentVersion.getComponentPK();

            componentVersion.setThruTime(session.getStartTime());
            componentVersion.store();

            componentVersion = componentVersionFactory.create(componentPK, componentVersionValue.getMajorRevision(),
                    componentVersionValue.getMinorRevision(), componentVersionValue.getComponentStagePK(),
                    componentVersionValue.getBuildNumber(), session.getStartTime(), Session.MAX_TIME);

            sendEvent(componentPK, EventTypes.MODIFY, componentVersion.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteComponentVersion(ComponentVersion componentVersion, BasePK deletedBy) {
        componentVersion.setThruTime(session.getStartTime());

        sendEvent(componentVersion.getComponentPK(), EventTypes.MODIFY, componentVersion.getPrimaryKey(), EventTypes.DELETE, deletedBy);
    }

    public List<ComponentVersion> getComponentVersionsByComponentForUpdate(Component component) {
        var query = session.getDslContext()
                .select(ComponentVersions.fields())
                .from(ComponentVersions)
                .where(ComponentVersions.COMPONENT.eq(component.getPrimaryKey()))
                .forUpdate();

        return componentVersionFactory.getEntitiesFromQuery(EntityPermission.READ_WRITE, query);
    }

    public void deleteComponentVersionsByComponent(Component component) {
        getComponentVersionsByComponentForUpdate(component).forEach(ComponentVersion::remove);
    }

    public List<ComponentVersion> getComponentVersionsByComponentStageForUpdate(ComponentStage componentStage) {
        var query = session.getDslContext()
                .select(ComponentVersions.fields())
                .from(ComponentVersions)
                .where(ComponentVersions.COMPONENT_STAGE.eq(componentStage.getPrimaryKey()))
                .forUpdate();

        return componentVersionFactory.getEntitiesFromQuery(EntityPermission.READ_WRITE, query);
    }

    public void deleteComponentVersionsByComponentStage(ComponentStage componentStage) {
        getComponentVersionsByComponentStageForUpdate(componentStage).forEach(ComponentVersion::remove);
    }

    public long countComponentVersions(ComponentStage componentStage) {
        return session.getDslContext()
                .selectCount()
                .from(ComponentVersions)
                .where(ComponentVersions.THRU_TIME.eq(Session.MAX_TIME),
                        componentStage == null ? noCondition() : ComponentVersions.COMPONENT_STAGE.eq(componentStage.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ComponentVersion> getComponentVersions(ComponentStage componentStage) {
        var baseQuery = session.getDslContext()
                .select(ComponentVersions.fields())
                .from(ComponentVersions)
                .join(Components).onKey(COMPONENT_VERSIONS_COMPONENT_FK)
                .join(ComponentDetails).onKey(COMPONENTS_LAST_DETAIL_FK)
                .join(ComponentVendors).onKey(COMPONENT_DETAILS_COMPONENT_VENDOR_FK)
                .join(ComponentVendorDetails).onKey(COMPONENT_VENDORS_LAST_DETAIL_FK)
                .where(ComponentVersions.THRU_TIME.eq(Session.MAX_TIME),
                        componentStage == null ? noCondition() : ComponentVersions.COMPONENT_STAGE.eq(componentStage.getPrimaryKey()))
                .orderBy(ComponentVendorDetails.COMPONENT_VENDOR_NAME, ComponentDetails.COMPONENT_NAME);

        var query = session.applyLimit(baseQuery, ComponentVersionFactory.class);

        return componentVersionFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY, query);
    }

    public ComponentVersionTransfer getComponentVersionTransfer(UserVisit userVisit, ComponentVersion componentVersion) {
        return componentVersionTransferCache.getComponentVersionTransfer(userVisit, componentVersion);
    }

    public List<ComponentVersionTransfer> getComponentVersionTransfers(UserVisit userVisit, Collection<ComponentVersion> componentVersions) {
        return componentVersions.stream()
                .map(componentVersion -> getComponentVersionTransfer(userVisit, componentVersion))
                .toList();
    }

}
