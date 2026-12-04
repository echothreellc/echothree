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

import com.echothree.model.control.accounting.server.control.AccountingControl;
import com.echothree.model.control.associate.server.control.AssociateControl;
import com.echothree.model.control.batch.server.control.BatchControl;
import com.echothree.model.control.chain.server.control.ChainControl;
import com.echothree.model.control.comment.server.control.CommentControl;
import com.echothree.model.control.core.common.EntityAttributeTypes;
import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.control.core.common.transfer.EntityInstanceDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.EntityInstanceTransfer;
import com.echothree.model.control.core.server.CoreDebugFlags;
import com.echothree.model.control.core.server.database.EntityInstancePKsByEntityTypeWithNullDeletedTimeQuery;
import com.echothree.model.control.core.server.transfer.EntityInstanceDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.EntityInstanceTransferCache;
import com.echothree.model.control.message.server.control.MessageControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraPreferenceControl;
import com.echothree.model.control.party.server.control.PartyEntityInstancePositionControl;
import com.echothree.model.control.rating.server.control.RatingControl;
import com.echothree.model.control.search.server.control.SearchControl;
import com.echothree.model.control.security.server.control.SecurityControl;
import com.echothree.model.control.tag.server.control.TagControl;
import com.echothree.model.control.workeffort.server.control.WorkEffortControl;
import com.echothree.model.data.chain.server.entity.ChainInstance;
import com.echothree.model.data.core.common.pk.EntityInstancePK;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.EntityInstanceDescription;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.factory.EntityInstanceDescriptionFactory;
import com.echothree.model.data.core.server.factory.EntityInstanceFactory;
import com.echothree.model.data.core.server.value.EntityInstanceDescriptionValue;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.KeyRegistry.COMPONENT_VENDORS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.KeyRegistry.ENTITY_INSTANCE_DESCRIPTIONS_ENTITY_INSTANCE_FK;
import static com.echothree.model.jooq.server.KeyRegistry.ENTITY_INSTANCE_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.KeyRegistry.ENTITY_INSTANCES_ENTITY_TYPE_FK;
import static com.echothree.model.jooq.server.KeyRegistry.ENTITY_TYPE_DETAILS_COMPONENT_VENDOR_FK;
import static com.echothree.model.jooq.server.KeyRegistry.ENTITY_TYPES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.tables.core.ComponentVendorDetails.ComponentVendorDetails;
import static com.echothree.model.jooq.server.tables.core.ComponentVendors.ComponentVendors;
import static com.echothree.model.jooq.server.tables.core.EntityInstanceDescriptions.EntityInstanceDescriptions;
import static com.echothree.model.jooq.server.tables.core.EntityInstances.EntityInstances;
import static com.echothree.model.jooq.server.tables.core.EntityTypeDetails.EntityTypeDetails;
import static com.echothree.model.jooq.server.tables.core.EntityTypes.EntityTypes;
import static com.echothree.model.jooq.server.tables.party.Languages.Languages;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.cdi.CommandScope;
import com.echothree.util.server.control.BaseModelControl;
import com.echothree.util.server.persistence.BaseEntity;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import com.echothree.util.server.string.UuidUtils;
import com.google.common.base.Splitter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;

@CommandScope
public class EntityInstanceControl
        extends BaseModelControl {

    @Inject
    protected AccountingControl accountingControl;

    @Inject
    protected AppearanceControl appearanceControl;

    @Inject
    protected AssociateControl associateControl;

    @Inject
    protected BatchControl batchControl;

    @Inject
    protected ChainControl chainControl;

    @Inject
    protected CommentControl commentControl;

    @Inject
    protected ComponentControl componentControl;

    @Inject
    protected CoreControl coreControl;

    @Inject
    protected EntityAliasControl entityAliasControl;

    @Inject
    protected EntityTypeControl entityTypeControl;

    @Inject
    protected LinkControl linkControl;

    @Inject
    protected MessageControl messageControl;

    @Inject
    protected PartyApplicationViewCameraControl partyApplicationViewCameraControl;

    @Inject
    protected PartyApplicationViewCameraPreferenceControl partyApplicationViewCameraPreferenceControl;


    @Inject
    protected PartyEntityInstancePositionControl partyEntityInstancePositionControl;

    @Inject
    protected RatingControl ratingControl;

    @Inject
    protected SearchControl searchControl;

    @Inject
    protected SecurityControl securityControl;

    @Inject
    protected TagControl tagControl;

    @Inject
    protected WorkEffortControl workEffortControl;

    /** Creates a new instance of EntityInstanceControl */
    protected EntityInstanceControl() {
        super();
    }

    // --------------------------------------------------------------------------------
    //   Entity Instances
    // --------------------------------------------------------------------------------

    @Inject
    protected EntityInstanceFactory entityInstanceFactory;

    @Inject
    EntityInstanceTransferCache entityInstanceTransferCache;

    public EntityInstance createEntityInstance(EntityType entityType, Long entityUniqueId) {
        return entityInstanceFactory.create(entityType, entityUniqueId, null);
    }

    public EntityInstance createEntityAttributeDefaults(EntityInstance entityInstance, BasePK createdBy) {
        var entityAttributes = coreControl.getEntityAttributesByEntityType(entityInstance.getEntityType());

        entityAttributes.forEach(entityAttribute -> {
            var entityAttributeTypeName = entityAttribute.getLastDetail().getEntityAttributeType().getEntityAttributeTypeName();
            var entityAttributeType = EntityAttributeTypes.valueOf(entityAttributeTypeName);

            switch(entityAttributeType) {
                case BOOLEAN -> {
                    var entityBooleanDefault = coreControl.getEntityBooleanDefault(entityAttribute);

                    if(entityBooleanDefault != null) {
                        coreControl.createEntityBooleanAttribute(entityAttribute, entityInstance, entityBooleanDefault.getBooleanAttribute(), createdBy);
                    }
                }
                case DATE -> {
                    var entityDateDefault = coreControl.getEntityDateDefault(entityAttribute);

                    if(entityDateDefault != null) {
                        coreControl.createEntityDateAttribute(entityAttribute, entityInstance, entityDateDefault.getDateAttribute(), createdBy);
                    }
                }
                case GEOPOINT -> {
                    var entityGeoPointDefault = coreControl.getEntityGeoPointDefault(entityAttribute);

                    if(entityGeoPointDefault != null) {
                        coreControl.createEntityGeoPointAttribute(entityAttribute, entityInstance, entityGeoPointDefault.getLatitude(),
                                entityGeoPointDefault.getLongitude(), entityGeoPointDefault.getElevation(),
                                entityGeoPointDefault.getAltitude(), createdBy);
                    }
                }
                case INTEGER -> {
                    var entityIntegerDefault = coreControl.getEntityIntegerDefault(entityAttribute);

                    if(entityIntegerDefault != null) {
                        coreControl.createEntityIntegerAttribute(entityAttribute, entityInstance, entityIntegerDefault.getIntegerAttribute(), createdBy);
                    }
                }
                case LISTITEM -> {
                    var entityListItemDefault = coreControl.getEntityListItemDefault(entityAttribute);

                    if(entityListItemDefault != null) {
                        coreControl.createEntityListItemAttribute(entityAttribute, entityInstance, entityListItemDefault.getEntityListItem(), createdBy);
                    }
                }
                case LONG -> {
                    var entityLongDefault = coreControl.getEntityLongDefault(entityAttribute);

                    if(entityLongDefault != null) {
                        coreControl.createEntityLongAttribute(entityAttribute, entityInstance, entityLongDefault.getLongAttribute(), createdBy);
                    }
                }
                case MULTIPLELISTITEM ->
                        coreControl.getEntityMultipleListItemDefaults(entityAttribute).forEach((entityMultipleListItemDefault) ->
                                coreControl.createEntityListItemAttribute(entityAttribute, entityInstance, entityMultipleListItemDefault.getEntityListItem(), createdBy));
                case STRING -> {
                    var entityStringDefaults = coreControl.getEntityStringDefaultsByEntityAttribute(entityAttribute);

                    entityStringDefaults.forEach(entityStringDefault ->
                            coreControl.createEntityStringAttribute(entityAttribute, entityInstance, entityStringDefault.getLanguage(),
                                    entityStringDefault.getStringAttribute(), createdBy));
                }
                case TIME -> {
                    var entityTimeDefault = coreControl.getEntityTimeDefault(entityAttribute);

                    if(entityTimeDefault != null) {
                        coreControl.createEntityTimeAttribute(entityAttribute, entityInstance, entityTimeDefault.getTimeAttribute(), createdBy);
                    }
                }
                default -> {}
            }
        });

        return entityInstance;
    }

    public boolean verifyEntityInstance(final EntityInstance entityInstance, final String componentVendorName, final String entityTypeName) {
        var result = true;
        var entityTypeDetail = entityInstance.getEntityType().getLastDetail();

        if(entityTypeDetail.getEntityTypeName().equals(entityTypeName)) {
            if(!entityTypeDetail.getComponentVendor().getLastDetail().getComponentVendorName().equals(componentVendorName)) {
                result = false;
            }
        } else {
            result = false;
        }

        return result;
    }

    public long countEntityInstances() {
        return session.getDslContext()
                .selectCount()
                .from(EntityInstances)
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countEntityInstancesByEntityType(EntityType entityType) {
        return session.getDslContext()
                .selectCount()
                .from(EntityInstances)
                .where(EntityInstances.ENTITY_TYPE.eq(entityType.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<EntityInstance> getEntityInstancesByEntityType(EntityType entityType) {
        var query = session.applyLimit(session.getDslContext()
                .select(EntityInstances.fields())
                .from(EntityInstances)
                .where(EntityInstances.ENTITY_TYPE.eq(entityType.getPrimaryKey()))
                .orderBy(EntityInstances.ENTITY_UNIQUE),
                EntityInstanceFactory.class);

        return entityInstanceFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY, query);
    }

    private EntityInstance getEntityInstance(EntityType entityType, Long entityUniqueId, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(EntityInstances.fields())
                .from(EntityInstances)
                .where(EntityInstances.ENTITY_TYPE.eq(entityType.getPrimaryKey()),
                        EntityInstances.ENTITY_UNIQUE.eq(entityUniqueId));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return entityInstanceFactory.getEntityFromQuery(entityPermission, query);
    }

    public EntityInstance getEntityInstance(EntityType entityType, Long entityUniqueId) {
        return getEntityInstance(entityType, entityUniqueId, EntityPermission.READ_ONLY);
    }

    public EntityInstance getEntityInstanceForUpdate(EntityType entityType, Long entityUniqueId) {
        return getEntityInstance(entityType, entityUniqueId, EntityPermission.READ_WRITE);
    }

    private EntityInstance getEntityInstanceByUuid(String uuid, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(EntityInstances.fields())
                .from(EntityInstances)
                .where(EntityInstances.UUID.eq(EntityInstanceFactory.uuidToBytes(uuid)));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return entityInstanceFactory.getEntityFromQuery(entityPermission, query);
    }

    public EntityInstance getEntityInstanceByUuid(String uuid) {
        return getEntityInstanceByUuid(uuid, EntityPermission.READ_ONLY);
    }

    public EntityInstance getEntityInstanceByUuidForUpdate(String uuid) {
        return getEntityInstanceByUuid(uuid, EntityPermission.READ_WRITE);
    }

    public EntityInstance ensureUuidForEntityInstance(EntityInstance entityInstance, boolean forceRegeneration) {
        var uuid = entityInstance.getUuid();

        if(uuid == null || forceRegeneration) {
            // Convert to READ_WRITE if necessary...
            if(entityInstance.getEntityPermission().equals(EntityPermission.READ_ONLY)) {
                entityInstance = entityInstanceFactory.getEntityFromPK(EntityPermission.READ_WRITE, entityInstance.getPrimaryKey());
            }

            // Keep generating UUIDs until a unique one is found...
            EntityInstance duplicateEntityInstance;
            do {
                uuid = UuidUtils.getInstance().generateUuid(entityInstance);
                duplicateEntityInstance = getEntityInstanceByUuid(uuid);
            } while(duplicateEntityInstance != null);

            // Store it immediately in order to decrease the odds of another thread choosing the same UUID...
            entityInstance.setUuid(uuid);
            entityInstance.store();
        }

        return entityInstance;
    }

    public EntityInstanceTransfer getEntityInstanceTransfer(UserVisit userVisit, EntityInstance entityInstance, boolean includeEntityAppearance,
            boolean includeEntityVisit, boolean includeNames, boolean includeUuid) {
        return entityInstanceTransferCache.getEntityInstanceTransfer(userVisit, entityInstance, includeEntityAppearance,
                includeEntityVisit, includeNames, includeUuid);
    }

    public EntityInstanceTransfer getEntityInstanceTransfer(UserVisit userVisit, BaseEntity baseEntity, boolean includeEntityAppearance,
            boolean includeEntityVisit, boolean includeNames, boolean includeUuid) {
        return getEntityInstanceTransfer(userVisit, getEntityInstanceByBasePK(baseEntity.getPrimaryKey()), includeEntityAppearance,
                includeEntityVisit, includeNames, includeUuid);
    }

    public List<EntityInstanceTransfer> getEntityInstanceTransfers(UserVisit userVisit, Collection<EntityInstance> entityInstances,
            boolean includeEntityAppearance, boolean includeEntityVisit, boolean includeNames, boolean includeUuid) {
        var entityInstanceTransfers = new ArrayList<EntityInstanceTransfer>(entityInstances.size());

        entityInstances.forEach((entityInstance) ->
                entityInstanceTransfers.add(entityInstanceTransferCache.getEntityInstanceTransfer(userVisit, entityInstance,
                        includeEntityAppearance, includeEntityVisit, includeNames, includeUuid))
        );

        return entityInstanceTransfers;
    }

    public List<EntityInstanceTransfer> getEntityInstanceTransfersByEntityType(UserVisit userVisit, EntityType entityType,
            boolean includeEntityAppearance, boolean includeEntityVisit, boolean includeNames, boolean includeUuid) {
        return getEntityInstanceTransfers(userVisit, getEntityInstancesByEntityType(entityType), includeEntityAppearance,
                includeEntityVisit, includeNames, includeUuid);
    }

    /** Gets an EntityInstance for BasePK, creating it if necessary. Overrides function from BaseModelControl.
     * Some errors from this function are normal during the initial load of data into the database.
     */
    private EntityInstance getEntityInstanceByBasePK(BasePK pk, EntityPermission entityPermission) {
        EntityInstance entityInstance = null;

        if(CoreDebugFlags.LogEntityInstanceResolution) {
            log.info(">>> getEntityInstanceByBasePK(pk=" + pk + ")");
        }

        if(pk != null) {
            var componentVendorName = pk.getComponentVendorName();
            var componentVendor = componentControl.getComponentVendorByNameFromCache(componentVendorName);

            if(CoreDebugFlags.LogEntityInstanceResolution) {
                log.info("--- componentVendor = " + componentVendor);
            }

            if(componentVendor != null) {
                var entityTypeName = pk.getEntityTypeName();
                var entityType = entityTypeControl.getEntityTypeByNameFromCache(componentVendor, entityTypeName);

                if(CoreDebugFlags.LogEntityInstanceResolution) {
                    log.info("--- entityType = " + entityType);
                }

                if(entityType != null) {
                    var entityUniqueId = pk.getEntityId();

                    if(CoreDebugFlags.LogEntityInstanceResolution) {
                        log.info("--- entityUniqueId = " + entityUniqueId);
                    }

                    entityInstance = getEntityInstance(entityType, entityUniqueId, entityPermission);
                    if(entityInstance == null) {
                        entityInstance = createEntityInstance(entityType, entityUniqueId);

                        if(entityPermission.equals(EntityPermission.READ_WRITE)) {
                            // Convert to R/W
                            entityInstance = entityInstanceFactory.getEntityFromPK(
                                    EntityPermission.READ_WRITE, entityInstance.getPrimaryKey());
                        }
                    }

                    if(CoreDebugFlags.LogEntityInstanceResolution) {
                        log.info("--- entityInstance = " + entityInstance);
                    }
                } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
                    log.error("getEntityInstanceByBasePK: unknown entityTypeName \"" + componentVendorName + "." + entityTypeName + "\"");
                }
            } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
                log.error("getEntityInstanceByBasePK: unknown componentVendorName \"" + componentVendorName + "\"");
            }
        } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
            log.error("getEntityInstanceByBasePK: PK was null");
        }

        if(CoreDebugFlags.LogEntityInstanceResolution) {
            log.info("<<< entityInstance=" + entityInstance);
        }

        return entityInstance;
    }

    @Override
    public EntityInstance getEntityInstanceByBasePK(BasePK pk) {
        return getEntityInstanceByBasePK(pk, EntityPermission.READ_ONLY);
    }

    public EntityInstance getEntityInstanceByBasePKForUpdate(BasePK pk) {
        return getEntityInstanceByBasePK(pk, EntityPermission.READ_WRITE);
    }

    /** This function handles data passed back from a client. Because of this, missing entity instances
     * are not automatically created if they do not exist. Do not trust what the user is telling us.
     */
    private EntityInstance getEntityInstanceByEntityRef(String entityRef, EntityPermission entityPermission) {
        EntityInstance entityInstance = null;

        if(entityRef != null) {
            var entityRefParts = Splitter.on('.').trimResults().omitEmptyStrings().splitToList(entityRef).toArray(new String[0]);

            if(entityRefParts.length == 3) {
                var componentVendorName = entityRefParts[0];
                var componentVendor = componentControl.getComponentVendorByNameFromCache(componentVendorName);

                if(componentVendor != null) {
                    var entityTypeName = entityRefParts[1];
                    var entityType = entityTypeControl.getEntityTypeByNameFromCache(componentVendor, entityTypeName);

                    if(entityType != null) {
                        var entityUniqueId = Long.valueOf(entityRefParts[2]);

                        entityInstance = getEntityInstance(entityType, entityUniqueId, entityPermission);

                        if(CoreDebugFlags.LogUnresolvedEntityInstances && entityInstance == null) {
                            log.error("getEntityInstanceByEntityRef: unknown entityUniqueId \"" + componentVendorName + "." + entityTypeName + "." + entityUniqueId + "\"");
                        }
                    } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
                        log.error("getEntityInstanceByEntityRef: unknown entityTypeName \"" + componentVendorName + "." + entityTypeName + "\"");
                    }
                } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
                    log.error("getEntityInstanceByEntityRef: unknown componentVendorName \"" + componentVendorName + "\"");
                }
            } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
                log.error("getEntityInstanceByEntityRef: entityRef not valid");
            }
        } else if(CoreDebugFlags.LogUnresolvedEntityInstances) {
            log.error("getEntityInstanceByEntityRef: entityRef was null");
        }

        return entityInstance;
    }

    public EntityInstance getEntityInstanceByEntityRef(String entityRef) {
        return getEntityInstanceByEntityRef(entityRef, EntityPermission.READ_ONLY);
    }

    public EntityInstance getEntityInstanceByEntityRefForUpdate(String entityRef) {
        return getEntityInstanceByEntityRef(entityRef, EntityPermission.READ_WRITE);
    }

    public EntityInstance getEntityInstanceByPK(EntityInstancePK entityInstancePK, EntityPermission entityPermission) {
        return entityInstanceFactory.getEntityFromPK(entityPermission, entityInstancePK);
    }

    public EntityInstance getEntityInstanceByPK(EntityInstancePK entityInstancePK) {
        return getEntityInstanceByPK(entityInstancePK, EntityPermission.READ_ONLY);
    }

    public EntityInstance getEntityInstanceByPKForUpdate(EntityInstancePK entityInstancePK) {
        return getEntityInstanceByPK(entityInstancePK, EntityPermission.READ_WRITE);
    }

    /** This function is a little odd. It doesn't actually delete the Entity Instance, rather, it cleans up all the
     * entities scattered through several components that depend on them.
     */
    public void deleteEntityInstanceDependencies(EntityInstance entityInstance, BasePK deletedBy) {

        accountingControl.deleteTransactionEntityRolesByEntityInstance(entityInstance, deletedBy);
        associateControl.deleteAssociateReferralsByTargetEntityInstance(entityInstance, deletedBy);
        batchControl.deleteBatchEntitiesByEntityInstance(entityInstance, deletedBy);
        commentControl.deleteCommentsByEntityInstance(entityInstance, deletedBy);
        linkControl.deleteLinksBySourceEntityInstance(entityInstance, deletedBy);
        linkControl.deleteLinksByTargetEntityInstance(entityInstance, deletedBy);
        messageControl.deleteEntityMessagesByEntityInstance(entityInstance, deletedBy);
        partyApplicationViewCameraControl.deletePartyApplicationViewCamerasByContextEntityInstance(entityInstance, deletedBy);
        partyApplicationViewCameraPreferenceControl.deletePartyApplicationViewCameraPreferencesByContextEntityInstance(entityInstance, deletedBy);
        partyEntityInstancePositionControl.deletePartyEntityInstancePositionsByEntityInstance(entityInstance, deletedBy);
        ratingControl.deleteRatingsByEntityInstance(entityInstance, deletedBy);
        searchControl.removeSearchResultsByEntityInstance(entityInstance);
        searchControl.removeCachedExecutedSearchResultsByEntityInstance(entityInstance);
        searchControl.deleteSearchResultActionsByEntityInstance(entityInstance, deletedBy);
        securityControl.deletePartyEntitySecurityRolesByEntityInstance(entityInstance, deletedBy);
        tagControl.deleteEntityTagsByEntityInstance(entityInstance, deletedBy);
        workflowControl.deleteWorkflowEntityStatusesByEntityInstance(entityInstance, deletedBy);
        workEffortControl.deleteWorkEffortsByOwningEntityInstance(entityInstance, deletedBy);

        // If an EntityInstance is in a role for a ChainInstance, then that ChainInstance should be deleted. Because an individual
        // EntityInstance may be in more than one role, the list of ChainInstances needs to be deduplicated.
        Set<ChainInstance> chainInstances = new HashSet<>();
        chainControl.getChainInstanceEntityRolesByEntityInstanceForUpdate(entityInstance).forEach((chainInstanceEntityRole) ->
                chainInstances.add(chainInstanceEntityRole.getChainInstanceForUpdate())
        );
        chainControl.deleteChainInstances(chainInstances, deletedBy);

        entityAliasControl.deleteEntityAliasesByEntityInstance(entityInstance, deletedBy);
        coreControl.deleteEntityAttributesByEntityInstance(entityInstance, deletedBy);
        appearanceControl.deleteEntityAppearancesByEntityInstance(entityInstance, deletedBy);
        deleteEntityInstanceDescriptionsByEntityInstance(entityInstance, deletedBy);
    }

    public void deleteEntityInstance(EntityInstance entityInstance, BasePK deletedBy) {
        // sendEvent(...) handles calling back to deleteEntityInstanceDependencies(...)
        sendEvent(entityInstance, EventTypes.DELETE, (EntityInstance)null, null, deletedBy);
    }

    public void deleteEntityInstancesByEntityTypeWithNullDeletedTime(final EntityType entityType, final BasePK deletedBy) {
        for(var entityInstanceResult : new EntityInstancePKsByEntityTypeWithNullDeletedTimeQuery().execute(entityType)) {
            deleteEntityInstance(entityInstanceFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    entityInstanceResult.getEntityInstancePK()), deletedBy);
        }
    }

    public void removeEntityInstance(EntityInstance entityInstance) {
        entityInstance.remove();
    }

    public void removeEntityInstanceByBasePK(BasePK pk) {
        removeEntityInstance(getEntityInstanceByBasePKForUpdate(pk));
    }

    public void removeEntityInstanceByEntityRef(String entityRef) {
        removeEntityInstance(getEntityInstanceByEntityRefForUpdate(entityRef));
    }

    // --------------------------------------------------------------------------------
    //   Entity Instance Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected EntityInstanceDescriptionFactory entityInstanceDescriptionFactory;

    @Inject
    EntityInstanceDescriptionTransferCache entityInstanceDescriptionTransferCache;

    public EntityInstanceDescription createEntityInstanceDescription(EntityInstance entityInstance, Language language,
            String description, BasePK createdBy) {
        var entityInstanceDescription = entityInstanceDescriptionFactory.create(entityInstance, language, description,
                session.getStartTime(), Session.MAX_TIME);

        sendEvent(entityInstance, EventTypes.MODIFY, entityInstanceDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return entityInstanceDescription;
    }

    public EntityInstanceDescription getEntityInstanceDescription(EntityInstance entityInstance, Language language,
            EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(EntityInstanceDescriptions.fields())
                .from(EntityInstanceDescriptions)
                .where(EntityInstanceDescriptions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey()),
                        EntityInstanceDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        EntityInstanceDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return entityInstanceDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public EntityInstanceDescription getEntityInstanceDescription(EntityInstance entityInstance, Language language) {
        return getEntityInstanceDescription(entityInstance, language, EntityPermission.READ_ONLY);
    }

    public EntityInstanceDescription getEntityInstanceDescriptionForUpdate(EntityInstance entityInstance, Language language) {
        return getEntityInstanceDescription(entityInstance, language, EntityPermission.READ_WRITE);
    }

    public EntityInstanceDescriptionTransfer getEntityInstanceDescriptionTransfer(UserVisit userVisit,
            EntityInstanceDescription entityInstanceDescription) {
        return entityInstanceDescriptionTransferCache.getTransfer(userVisit, entityInstanceDescription);
    }

    public List<EntityInstanceDescriptionTransfer> getEntityInstanceDescriptionTransfers(UserVisit userVisit,
            Collection<EntityInstanceDescription> entityInstanceDescriptions) {
        List<EntityInstanceDescriptionTransfer> entityInstanceDescriptionTransfers = new ArrayList<>(entityInstanceDescriptions.size());

        entityInstanceDescriptions.forEach(entityInstanceDescription ->
                entityInstanceDescriptionTransfers.add(getEntityInstanceDescriptionTransfer(userVisit, entityInstanceDescription)));

        return entityInstanceDescriptionTransfers;
    }

    public EntityInstanceDescription getBestEntityInstanceDescription(EntityInstance entityInstance, Language language) {
        var entityInstanceDescription = getEntityInstanceDescription(entityInstance, language);

        if(entityInstanceDescription == null && !language.getIsDefault()) {
            entityInstanceDescription = getEntityInstanceDescription(entityInstance, partyControl.getDefaultLanguage());
        }

        return entityInstanceDescription;
    }

    private List<EntityInstanceDescription> getEntityInstanceDescriptionsByEntityInstance(EntityInstance entityInstance,
            EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(EntityInstanceDescriptions.fields())
                .from(EntityInstanceDescriptions);
        var currentDescriptions = EntityInstanceDescriptions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey())
                .and(EntityInstanceDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(baseQuery
                    .join(Languages).onKey(ENTITY_INSTANCE_DESCRIPTIONS_LANGUAGE_FK)
                    .where(currentDescriptions)
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME), EntityInstanceDescriptionFactory.class);
            case READ_WRITE -> baseQuery
                    .where(currentDescriptions)
                    .forUpdate();
        };

        return entityInstanceDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<EntityInstanceDescription> getEntityInstanceDescriptionsByEntityInstance(EntityInstance entityInstance) {
        return getEntityInstanceDescriptionsByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public List<EntityInstanceDescription> getEntityInstanceDescriptionsByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getEntityInstanceDescriptionsByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countEntityInstanceDescriptionsByEntityInstance(EntityInstance entityInstance) {
        return session.getDslContext()
                .selectCount()
                .from(EntityInstanceDescriptions)
                .where(EntityInstanceDescriptions.ENTITY_INSTANCE.eq(entityInstance.getPrimaryKey()),
                        EntityInstanceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    private List<EntityInstanceDescription> getEntityInstanceDescriptionsByLanguage(Language language,
            EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(EntityInstanceDescriptions.fields())
                .from(EntityInstanceDescriptions);
        var currentDescriptions = EntityInstanceDescriptions.LANGUAGE.eq(language.getPrimaryKey())
                .and(EntityInstanceDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(baseQuery
                    .join(EntityInstances).onKey(ENTITY_INSTANCE_DESCRIPTIONS_ENTITY_INSTANCE_FK)
                    .join(EntityTypes).onKey(ENTITY_INSTANCES_ENTITY_TYPE_FK)
                    .join(EntityTypeDetails).onKey(ENTITY_TYPES_LAST_DETAIL_FK)
                    .join(ComponentVendors).onKey(ENTITY_TYPE_DETAILS_COMPONENT_VENDOR_FK)
                    .join(ComponentVendorDetails).onKey(COMPONENT_VENDORS_LAST_DETAIL_FK)
                    .where(currentDescriptions)
                    .orderBy(ComponentVendorDetails.COMPONENT_VENDOR_NAME, EntityTypeDetails.SORT_ORDER,
                            EntityTypeDetails.ENTITY_TYPE_NAME, EntityInstances.ENTITY_UNIQUE), EntityInstanceDescriptionFactory.class);
            case READ_WRITE -> baseQuery
                    .where(currentDescriptions)
                    .forUpdate();
        };

        return entityInstanceDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<EntityInstanceDescription> getEntityInstanceDescriptionsByLanguage(Language language) {
        return getEntityInstanceDescriptionsByLanguage(language, EntityPermission.READ_ONLY);
    }

    public List<EntityInstanceDescription> getEntityInstanceDescriptionsByLanguageForUpdate(Language language) {
        return getEntityInstanceDescriptionsByLanguage(language, EntityPermission.READ_WRITE);
    }

    public long countEntityInstanceDescriptionsByLanguage(Language language) {
        return session.getDslContext()
                .selectCount()
                .from(EntityInstanceDescriptions)
                .where(EntityInstanceDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        EntityInstanceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public void updateEntityInstanceDescriptionFromValue(EntityInstanceDescriptionValue entityInstanceDescriptionValue,
            BasePK updatedBy) {
        if(entityInstanceDescriptionValue.hasBeenModified()) {
            var entityInstanceDescription = entityInstanceDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    entityInstanceDescriptionValue.getPrimaryKey());
            var entityInstance = entityInstanceDescription.getEntityInstance();

            entityInstanceDescription.setThruTime(session.getStartTime());
            entityInstanceDescription.store();

            var updatedDescription = entityInstanceDescriptionFactory.create(entityInstance, entityInstanceDescription.getLanguage(),
                    entityInstanceDescriptionValue.getDescription(), session.getStartTime(), Session.MAX_TIME);

            sendEvent(entityInstance, EventTypes.MODIFY, updatedDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteEntityInstanceDescription(EntityInstanceDescription entityInstanceDescription, BasePK deletedBy) {
        entityInstanceDescription.setThruTime(session.getStartTime());

        sendEvent(entityInstanceDescription.getEntityInstance(), EventTypes.MODIFY, entityInstanceDescription.getPrimaryKey(),
                EventTypes.DELETE, deletedBy);
    }

    public void deleteEntityInstanceDescriptionsByEntityInstance(EntityInstance entityInstance, BasePK deletedBy) {
        getEntityInstanceDescriptionsByEntityInstanceForUpdate(entityInstance).forEach(
                entityInstanceDescription -> deleteEntityInstanceDescription(entityInstanceDescription, deletedBy));
    }

    public void deleteEntityInstanceDescriptionsByLanguage(Language language, BasePK deletedBy) {
        getEntityInstanceDescriptionsByLanguageForUpdate(language).forEach(
                entityInstanceDescription -> deleteEntityInstanceDescription(entityInstanceDescription, deletedBy));
    }

}
