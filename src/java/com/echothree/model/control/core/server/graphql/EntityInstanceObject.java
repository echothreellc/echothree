// --------------------------------------------------------------------------------
// Copyright 2002-2027 Echo Three, LLC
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

package com.echothree.model.control.core.server.graphql;

import com.echothree.control.user.party.common.PartyUtil;
import com.echothree.control.user.party.server.command.GetPartyApplicationViewCameraCommand;
import com.echothree.control.user.party.server.command.GetPartyEntityInstancePositionCommand;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.server.control.AppearanceControl;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.core.server.control.EntityLockControl;
import com.echothree.model.control.core.server.control.EventControl;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.control.party.server.control.PartyApplicationViewCameraControl;
import com.echothree.model.control.party.server.control.PartyEntityInstancePositionControl;
import com.echothree.model.control.party.server.graphql.PartyApplicationViewCameraObject;
import com.echothree.model.control.party.server.graphql.PartyEntityInstancePositionObject;
import com.echothree.model.control.party.server.graphql.PartySecurityUtils;
import com.echothree.model.control.user.server.control.UserControl;
import com.echothree.model.data.core.common.EntityInstanceDescriptionConstants;
import com.echothree.model.data.core.common.EventConstants;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.common.PartyApplicationViewCameraConstants;
import com.echothree.model.data.party.common.PartyEntityInstancePositionConstants;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import com.echothree.util.server.persistence.EntityDescriptionUtils;
import com.echothree.util.server.persistence.EntityNamesUtils;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;
import java.util.ArrayList;
import javax.enterprise.inject.spi.CDI;
import javax.naming.NamingException;

@GraphQLDescription("entity instance object")
@GraphQLName("EntityInstance")
public class EntityInstanceObject
        extends BaseEntityInstanceObject {
    
    private EntityInstance entityInstance; // Always Present
    
    public EntityInstanceObject(EntityInstance entityInstance) {
        super(entityInstance);

        this.entityInstance = entityInstance;
    }
    
    private static boolean hasParty(final DataFetchingEnvironment env) {
        var userSession = BaseGraphQl.getUserSession(env);

        return userSession != null && userSession.getPartyPK() != null;
    }

    @GraphQLField
    @GraphQLDescription("entity type")
    public EntityTypeObject getEntityType(final DataFetchingEnvironment env) {
        return hasParty(env) ? new EntityTypeObject(entityInstance.getEntityType()) : null;
    }

    @GraphQLField
    @GraphQLDescription("entity unique id")
    public Long getEntityUniqueId(final DataFetchingEnvironment env) {
        return hasParty(env) ? entityInstance.getEntityUniqueId() : null;
    }

    @GraphQLField
    @GraphQLDescription("uuid")
    @GraphQLNonNull
    public String getUuid() {
        var entityInstanceControl = Session.getModelController(EntityInstanceControl.class);

        entityInstance = entityInstanceControl.ensureUuidForEntityInstance(entityInstance, false);

        return entityInstance.getUuid();
    }

    @GraphQLField
    @GraphQLDescription("entity ref")
    public String getEntityRef(final DataFetchingEnvironment env) {
        return hasParty(env) ? basePrimaryKey.getEntityRef() : null;
    }

    @GraphQLField
    @GraphQLDescription("entity time")
    public EntityTimeObject getEntityTime() {
        var eventControl = Session.getModelController(EventControl.class);
        var entityTime = eventControl.getEntityTime(entityInstance);
        
        return entityTime == null ? null : new EntityTimeObject(entityTime);
    }
    
    @GraphQLField
    @GraphQLDescription("entity visit")
    public EntityVisitObject getEntityVisit(final DataFetchingEnvironment env) {
        var eventControl = Session.getModelController(EventControl.class);
        var entityInstanceControl = Session.getModelController(EntityInstanceControl.class);
        var userSession = BaseGraphQl.getUserSession(env);
        var visitingEntityInstance = userSession == null ? null : entityInstanceControl.getEntityInstanceByBasePK(userSession.getPartyPK());
        var entityVisit = visitingEntityInstance == null ? null : eventControl.getEntityVisit(visitingEntityInstance, entityInstance);
        
        return entityVisit == null ? null : new EntityVisitObject(entityVisit);
    }
    
    @GraphQLField
    @GraphQLDescription("entity appearance")
    public EntityAppearanceObject getEntityAppearance() {
        var appearanceControl = Session.getModelController(AppearanceControl.class);
        var entityAppearance = appearanceControl.getEntityAppearance(entityInstance);
        
        return entityAppearance == null ? null : new EntityAppearanceObject(entityAppearance);
    }

    @GraphQLField
    @GraphQLDescription("entity lock")
    public EntityLockObject getEntityLock(final DataFetchingEnvironment env) {
        var entityLockControl = Session.getModelController(EntityLockControl.class);
        var userVisit = BaseGraphQl.getUserVisit(env);
        var entityLockTransfer = entityLockControl.getEntityLockTransferByEntityInstance(userVisit, entityInstance);

        return entityLockTransfer == null ? null : new EntityLockObject(entityLockTransfer);
    }

    @GraphQLField
    @GraphQLDescription("entity names")
    public EntityNamesObject getEntityNames(final DataFetchingEnvironment env) {
        var entityNamesMapping = EntityNamesUtils.getInstance().getEntityNames(entityInstance);

        return entityNamesMapping == null ? null : new EntityNamesObject(entityNamesMapping.getEntityNames());
    }

    @GraphQLField
    @GraphQLDescription("description")
    public String getDescription(final DataFetchingEnvironment env) {
        var userVisit = BaseGraphQl.getUserVisit(env);

        return EntityDescriptionUtils.getInstance().getDescription(userVisit, entityInstance);
    }

    private boolean supportsEntityInstanceDescriptions() {
        var componentVendorName = entityInstance.getEntityType().getLastDetail().getComponentVendor()
                .getLastDetail().getComponentVendorName();

        return !ComponentVendors.ECHO_THREE.name().equals(componentVendorName);
    }

    @GraphQLField
    @GraphQLDescription("entity instance description in the preferred or default language")
    public EntityInstanceDescriptionObject getEntityInstanceDescription(final DataFetchingEnvironment env) {
        EntityInstanceDescriptionObject result = null;

        if(CoreSecurityUtils.getHasEntityInstanceDescriptionAccess(env) && supportsEntityInstanceDescriptions()) {
            var entityInstanceControl = Session.getModelController(EntityInstanceControl.class);
            var userControl = Session.getModelController(UserControl.class);
            var language = userControl.getPreferredLanguageFromUserVisit(BaseGraphQl.getUserVisit(env));
            var entityInstanceDescription = entityInstanceControl.getBestEntityInstanceDescription(entityInstance, language);

            if(entityInstanceDescription != null) {
                result = new EntityInstanceDescriptionObject(entityInstanceDescription);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("entity instance descriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<EntityInstanceDescriptionObject> getEntityInstanceDescriptions(final DataFetchingEnvironment env) {
        CountingPaginatedData<EntityInstanceDescriptionObject> result = Connections.emptyConnection();

        if(CoreSecurityUtils.getHasEntityInstanceDescriptionsAccess(env) && supportsEntityInstanceDescriptions()) {
            var entityInstanceControl = Session.getModelController(EntityInstanceControl.class);
            var totalCount = entityInstanceControl.countEntityInstanceDescriptionsByEntityInstance(entityInstance);

            try(var objectLimiter = new ObjectLimiter(env, EntityInstanceDescriptionConstants.COMPONENT_VENDOR_NAME,
                    EntityInstanceDescriptionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var entityInstanceDescriptions = entityInstanceControl.getEntityInstanceDescriptionsByEntityInstance(entityInstance).stream()
                        .map(EntityInstanceDescriptionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, entityInstanceDescriptions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("position for the signed-in party")
    public PartyEntityInstancePositionObject getPartyEntityInstancePosition(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName) {
        PartyEntityInstancePosition partyEntityInstancePosition;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyEntityInstancePositionForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setEntityRef(basePrimaryKey.getEntityRef());

            partyEntityInstancePosition = CDI.current().select(GetPartyEntityInstancePositionCommand.class).get()
                    .getEntityForGraphQl(BaseGraphQl.getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyEntityInstancePosition == null ? null : new PartyEntityInstancePositionObject(partyEntityInstancePosition);
    }

    @GraphQLField
    @GraphQLDescription("positions for this entity instance")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<PartyEntityInstancePositionObject> getPartyEntityInstancePositions(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyEntityInstancePositionObject> result = Connections.emptyConnection();

        if(PartySecurityUtils.getHasPartyEntityInstancePositionsAccess(env)) {
            var partyEntityInstancePositionControl = Session.getModelController(PartyEntityInstancePositionControl.class);
            var totalCount = partyEntityInstancePositionControl.countPartyEntityInstancePositionsByEntityInstance(entityInstance);

            try(var objectLimiter = new ObjectLimiter(env, PartyEntityInstancePositionConstants.COMPONENT_VENDOR_NAME,
                    PartyEntityInstancePositionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var partyEntityInstancePositions = partyEntityInstancePositionControl.getPartyEntityInstancePositionsByEntityInstance(entityInstance).stream()
                        .map(PartyEntityInstancePositionObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, partyEntityInstancePositions);
            }
        }

        return result;
    }

    @GraphQLField
    @GraphQLDescription("events")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<EventObject> getEvents(final DataFetchingEnvironment env) {
        if(CoreSecurityUtils.getHasEventsAccess(env)) {
            var eventControl = Session.getModelController(EventControl.class);
            var totalCount = eventControl.countEventsByEntityInstance(getEntityInstanceByBasePK());

            try(var objectLimiter = new ObjectLimiter(env, EventConstants.COMPONENT_VENDOR_NAME, EventConstants.ENTITY_TYPE_NAME, totalCount)) {
                var entities = eventControl.getEventsByEntityInstance(getEntityInstanceByBasePK());
                var events = new ArrayList<EventObject>(entities.size());

                for(var entity : entities) {
                    var eventobject = new EventObject(entity);

                    events.add(eventobject);
                }

                return new CountedObjects<>(objectLimiter, events);
            }
        } else {
            return Connections.emptyConnection();
        }
    }

    @GraphQLField
    @GraphQLDescription("position for the signed-in party")
    public PartyApplicationViewCameraObject getPartyApplicationViewCamera(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("applicationViewName") @GraphQLNonNull final String applicationViewName) {
        PartyApplicationViewCamera partyApplicationViewCamera;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationViewCameraForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationViewName(applicationViewName);
            commandForm.setContextEntityRef(basePrimaryKey.getEntityRef());

            partyApplicationViewCamera = CDI.current().select(GetPartyApplicationViewCameraCommand.class).get()
                    .getEntityForGraphQl(BaseGraphQl.getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyApplicationViewCamera == null ? null : new PartyApplicationViewCameraObject(partyApplicationViewCamera);
    }


    @GraphQLField
    @GraphQLDescription("positions for this entity instance")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    public CountingPaginatedData<PartyApplicationViewCameraObject> getPartyApplicationViewCameras(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyApplicationViewCameraObject> result = Connections.emptyConnection();

        if(PartySecurityUtils.getHasPartyApplicationViewCamerasAccess(env)) {
            var partyApplicationViewCameraControl = Session.getModelController(PartyApplicationViewCameraControl.class);
            var totalCount = partyApplicationViewCameraControl.countPartyApplicationViewCamerasByContextEntityInstance(entityInstance);

            try(var objectLimiter = new ObjectLimiter(env, PartyApplicationViewCameraConstants.COMPONENT_VENDOR_NAME,
                    PartyApplicationViewCameraConstants.ENTITY_TYPE_NAME, totalCount)) {
                var partyApplicationViewCameras = partyApplicationViewCameraControl.getPartyApplicationViewCamerasByContextEntityInstance(entityInstance).stream()
                        .map(PartyApplicationViewCameraObject::new)
                        .toList();

                result = new CountedObjects<>(objectLimiter, partyApplicationViewCameras);
            }
        }

        return result;
    }


}
