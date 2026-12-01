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

import com.echothree.control.user.core.common.spec.EntityInstanceAttributeSpec;
import com.echothree.control.user.core.common.spec.EntityRefSpec;
import com.echothree.control.user.core.common.spec.UniversalEntitySpec;
import com.echothree.control.user.core.common.spec.UuidSpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.control.core.common.exception.DeletedEntityRefException;
import com.echothree.model.control.core.common.exception.DeletedUuidException;
import com.echothree.model.control.core.common.exception.DuplicateEntityInstanceDescriptionException;
import com.echothree.model.control.core.common.exception.InvalidComponentVendorException;
import com.echothree.model.control.core.common.exception.InvalidEntityTypeException;
import com.echothree.model.control.core.common.exception.InvalidParameterCountException;
import com.echothree.model.control.core.common.exception.UnknownEntityInstanceDescriptionException;
import com.echothree.model.control.core.common.exception.UnknownEntityRefException;
import com.echothree.model.control.core.common.exception.UnknownUuidException;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.core.server.control.EventControl;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.EntityInstanceDescription;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.value.EntityInstanceDescriptionValue;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityIdGenerator;
import com.echothree.util.server.persistence.EntityPermission;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EntityInstanceLogic
        extends BaseLogic {

    @Inject
    protected EntityInstanceControl entityInstanceControl;

    @Inject
    protected EventControl eventControl;

    protected EntityInstanceLogic() {
        super();
    }

    public EntityInstance createEntityInstance(final ExecutionErrorAccumulator eea, final EntityType entityType,
            final Language language, final String description, final BasePK createdBy) {
        var entityTypeDetail = entityType.getLastDetail();
        var componentVendorName = entityTypeDetail.getComponentVendor().getLastDetail().getComponentVendorName();
        EntityInstance entityInstance = null;

        if(!ComponentVendors.ECHO_THREE.name().equals(componentVendorName)) {
            var entityTypeName = entityTypeDetail.getEntityTypeName();
            var entityIdGenerator = new EntityIdGenerator(componentVendorName, entityTypeName, 1); // TODO
            var entityId = entityIdGenerator.getNextEntityId();
            var basePK = new BasePK(componentVendorName, entityTypeName, entityId);
            var event = eventControl.sendEvent(basePK, EventTypes.CREATE, null, null, createdBy);

            entityInstance = event.getEntityInstance();

            if(description != null) {
                entityInstanceControl.createEntityInstanceDescription(entityInstance, language, description, createdBy);
            }
        } else {
            handleExecutionError(InvalidComponentVendorException.class, eea, ExecutionErrors.InvalidComponentVendor.name(), componentVendorName);
        }

        return entityInstance;
    }

    private boolean checkEntityTimeForDeletion(EntityInstance entityInstance, EntityPermission entityPermission) {
        boolean wasDeleted = false;
        var entityTime = eventControl.getEntityTime(entityInstance, entityPermission);

        // If the EntityTime is null, then we're not going to find a DeletedTime, which means it must exist...
        // do not mark it as having been deleted.
        if(entityTime != null) {
            // Check the DeletedTime...
            if(entityTime.getDeletedTime() != null) {
                // It's been deleted.
                wasDeleted = true;
            }
        }

        return wasDeleted;
    }
    
    public EntityInstance getEntityInstanceAttribute(final ExecutionErrorAccumulator eea,
            final EntityInstanceAttributeSpec entityInstanceAttributeSpec) {
        var entityRef = entityInstanceAttributeSpec.getEntityRefAttribute();
        var uuid = entityInstanceAttributeSpec.getUuidAttribute();

        return getEntityInstance(eea, entityRef, uuid, EntityPermission.READ_ONLY);
    }

    public EntityInstance getEntityInstanceByEntityRef(final ExecutionErrorAccumulator eea, final String entityRef) {
        return getEntityInstanceByEntityRef(eea, entityRef, EntityPermission.READ_ONLY);
    }

    private EntityInstance getEntityInstanceByEntityRef(final ExecutionErrorAccumulator eea, final String entityRef,
            final EntityPermission entityPermission) {
        var entityInstance = entityInstanceControl.getEntityInstanceByEntityRef(entityRef);

        if(entityInstance == null) {
            handleExecutionError(UnknownEntityRefException.class, eea, ExecutionErrors.UnknownEntityRef.name(), entityRef);
        } else {
            var wasDeleted = checkEntityTimeForDeletion(entityInstance, entityPermission);

            if(wasDeleted) {
                entityInstance = null;
                handleExecutionError(DeletedEntityRefException.class, eea, ExecutionErrors.DeletedEntityRef.name(), entityRef);
            }
        }


        return entityInstance;
    }

    public EntityInstance getEntityInstanceByEntityRef(final ExecutionErrorAccumulator eea, final EntityRefSpec spec) {
        return getEntityInstanceByEntityRef(eea, spec.getEntityRef());
    }
    
    public EntityInstance getEntityInstanceByUuid(final ExecutionErrorAccumulator eea, final String uuid) {
        return getEntityInstanceByUuid(eea, uuid, EntityPermission.READ_ONLY);
    }

    private EntityInstance getEntityInstanceByUuid(final ExecutionErrorAccumulator eea, final String uuid,
            final EntityPermission entityPermission) {
        var entityInstance = entityInstanceControl.getEntityInstanceByUuid(uuid);

        if(entityInstance == null) {
            handleExecutionError(UnknownUuidException.class, eea, ExecutionErrors.UnknownUuid.name(), uuid);
        } else {
            var wasDeleted = checkEntityTimeForDeletion(entityInstance, entityPermission);

            if(wasDeleted) {
                entityInstance = null;
                handleExecutionError(DeletedUuidException.class, eea, ExecutionErrors.DeletedUuid.name(), uuid);
            }
        }

        return entityInstance;
    }

    public EntityInstance getEntityInstanceByUuid(final ExecutionErrorAccumulator eea, final UuidSpec spec) {
        return getEntityInstanceByUuid(eea, spec.getUuid());
    }
    
    public EntityInstance getEntityInstance(final ExecutionErrorAccumulator eea, final String entityRef,
            final String uuid, final String componentVendorName, final String... entityTypeNames) {
        return getEntityInstance(eea, entityRef, uuid, EntityPermission.READ_ONLY, componentVendorName, entityTypeNames);
    }

    private EntityInstance getEntityInstance(final ExecutionErrorAccumulator eea, final String entityRef,
            final String uuid, final EntityPermission entityPermission, final String componentVendorName, final String... entityTypeNames) {
        var parameterCount = countPossibleEntitySpecs(entityRef, uuid);
        EntityInstance entityInstance = null;
        
        if(parameterCount == 1) {
            if(entityRef != null) {
                entityInstance = getEntityInstanceByEntityRef(eea, entityRef, entityPermission);
            } else if(uuid != null) {
                entityInstance = getEntityInstanceByUuid(eea, uuid, entityPermission);
            }
        } else {
            handleExecutionError(InvalidParameterCountException.class, eea, ExecutionErrors.InvalidParameterCount.name());
        }
        
        if((eea == null || !eea.hasExecutionErrors()) && componentVendorName != null && entityTypeNames.length > 0) {
            var entityTypeDetail = entityInstance.getEntityType().getLastDetail();
            var foundComponentVendorName = entityTypeDetail.getComponentVendor().getLastDetail().getComponentVendorName();
            var foundEntityTypeName = entityTypeDetail.getEntityTypeName();
            var found = false;
            
            if(foundComponentVendorName.equals(componentVendorName)) {
                for(var entityTypeName : entityTypeNames) {
                    if(entityTypeName.equals(foundEntityTypeName)) {
                        found = true;
                        break;
                    }
                }
            }
            
            if(!found) {
                handleExecutionError(InvalidEntityTypeException.class, eea, ExecutionErrors.InvalidEntityType.name(), foundComponentVendorName, foundEntityTypeName);
                entityInstance = null;
            }
        }
        
        return entityInstance;
    }
    
    public EntityInstance getEntityInstance(final ExecutionErrorAccumulator eea, final EntityRefSpec entityRefSpec,
            final UuidSpec uuidSpec, final String componentVendorName, final String... entityTypeNames) {
        return getEntityInstance(eea, entityRefSpec.getEntityRef(), uuidSpec.getUuid(),
                componentVendorName, entityTypeNames);
    }
    
    public EntityInstance getEntityInstance(final ExecutionErrorAccumulator eea, final UniversalEntitySpec universalEntitySpec) {
        return getEntityInstance(eea, universalEntitySpec.getEntityRef(),
                universalEntitySpec.getUuid(), EntityPermission.READ_ONLY);
    }
    
    public EntityInstance getEntityInstance(final ExecutionErrorAccumulator eea, final UniversalEntitySpec universalEntitySpec,
            final String componentVendorName, final String... entityTypeNames) {
        return getEntityInstance(eea, universalEntitySpec.getEntityRef(),
                universalEntitySpec.getUuid(), componentVendorName, entityTypeNames);
    }
    
    public EntityInstance getEntityInstance(final ExecutionErrorAccumulator eea, final String entityRef,
            final String uuid, final EntityPermission entityPermission) {
        return getEntityInstance(eea, entityRef, uuid, entityPermission, null);
    }

    public int countPossibleEntitySpecs(final String entityRef, final String uuid) {
        return (entityRef == null ? 0 : 1) + (uuid == null ? 0 : 1);
    }
    
    public int countPossibleEntitySpecs(final EntityRefSpec entityRefSpec, final UuidSpec uuidSpec) {
        return countPossibleEntitySpecs(entityRefSpec == null ? null : entityRefSpec.getEntityRef(),
                uuidSpec == null ? null : uuidSpec.getUuid());
    }
    
    public int countPossibleEntitySpecs(final UniversalEntitySpec universalEntitySpec) {
        return universalEntitySpec == null ? 0 : countPossibleEntitySpecs(universalEntitySpec.getEntityRef(),
                universalEntitySpec.getUuid());
    }
    
    public String getEntityRefFromEntityInstance(EntityInstance entityInstance) {
        var entityTypeDetail = entityInstance.getEntityType().getLastDetail();
        var componentVendorDetail = entityTypeDetail.getComponentVendor().getLastDetail();
        
        return componentVendorDetail.getComponentVendorName() + '.' +
                entityTypeDetail.getEntityTypeName() + '.' +
                entityInstance.getEntityUniqueId();
    }

    public void deleteEntityInstance(final ExecutionErrorAccumulator eea, final EntityInstance entityInstance, final BasePK deletedBy) {
        var componentVendorName = entityInstance.getEntityType().getLastDetail().getComponentVendor().getLastDetail().getComponentVendorName();

        if(!ComponentVendors.ECHO_THREE.name().equals(componentVendorName)) {
            entityInstanceControl.deleteEntityInstance(entityInstance, deletedBy);
        } else {
            handleExecutionError(InvalidComponentVendorException.class, eea, ExecutionErrors.InvalidComponentVendor.name(), componentVendorName);
        }
    }

    public void removeEntityInstance(final ExecutionErrorAccumulator eea, final EntityInstance entityInstance) {
        var componentVendorName = entityInstance.getEntityType().getLastDetail().getComponentVendor().getLastDetail().getComponentVendorName();

        if(!ComponentVendors.ECHO_THREE.name().equals(componentVendorName)) {
            entityInstanceControl.removeEntityInstance(entityInstance);
        } else {
            handleExecutionError(InvalidComponentVendorException.class, eea, ExecutionErrors.InvalidComponentVendor.name(), componentVendorName);
        }
    }

    public void createEntityInstanceDescription(final ExecutionErrorAccumulator eea, final EntityInstance entityInstance,
            final Language language, final String description, final BasePK createdBy) {
        if(getEntityInstanceDescription(entityInstance, language) == null) {
            entityInstanceControl.createEntityInstanceDescription(entityInstance, language, description, createdBy);
        } else {
            handleExecutionError(DuplicateEntityInstanceDescriptionException.class, eea, ExecutionErrors.DuplicateEntityInstanceDescription.name(),
                    getEntityRefFromEntityInstance(entityInstance), language.getLanguageIsoName());
        }
    }

    public void setEntityInstanceDescription(final EntityInstance entityInstance, final Language language,
            final String description, final BasePK updatedBy) {
        var entityInstanceDescription = entityInstanceControl.getEntityInstanceDescriptionForUpdate(entityInstance, language);

        if(entityInstanceDescription == null && description != null) {
            entityInstanceControl.createEntityInstanceDescription(entityInstance, language, description, updatedBy);
        } else if(entityInstanceDescription != null) {
            if(description == null) {
                entityInstanceControl.deleteEntityInstanceDescription(entityInstanceDescription, updatedBy);
            } else {
                var entityInstanceDescriptionValue = entityInstanceDescription.getEntityInstanceDescriptionValue();

                entityInstanceDescriptionValue.setDescription(description);
                updateEntityInstanceDescriptionFromValue(entityInstanceDescriptionValue, updatedBy);
            }
        }
    }

    public EntityInstance getEntityInstanceForDescription(final ExecutionErrorAccumulator eea, final UniversalEntitySpec spec) {
        var entityInstance = getEntityInstance(eea, spec);

        if(entityInstance != null) {
            var componentVendorName = entityInstance.getEntityType().getLastDetail().getComponentVendor()
                    .getLastDetail().getComponentVendorName();

            if(ComponentVendors.ECHO_THREE.name().equals(componentVendorName)) {
                handleExecutionError(InvalidComponentVendorException.class, eea, ExecutionErrors.InvalidComponentVendor.name(), componentVendorName);
                entityInstance = null;
            }
        }

        return entityInstance;
    }

    public EntityInstanceDescription getEntityInstanceDescription(final EntityInstance entityInstance, final Language language) {
        return entityInstanceControl.getEntityInstanceDescription(entityInstance, language);
    }

    public EntityInstanceDescription getEntityInstanceDescription(final ExecutionErrorAccumulator eea, final EntityInstance entityInstance,
            final Language language, final EntityPermission entityPermission) {
        var entityInstanceDescription = entityInstanceControl.getEntityInstanceDescription(entityInstance, language, entityPermission);

        if(entityInstanceDescription == null) {
            handleExecutionError(UnknownEntityInstanceDescriptionException.class, eea, ExecutionErrors.UnknownEntityInstanceDescription.name(),
                    getEntityRefFromEntityInstance(entityInstance), language.getLanguageIsoName());
        }

        return entityInstanceDescription;
    }

    public EntityInstanceDescription getEntityInstanceDescription(final ExecutionErrorAccumulator eea, final EntityInstance entityInstance,
            final Language language) {
        return getEntityInstanceDescription(eea, entityInstance, language, EntityPermission.READ_ONLY);
    }

    public void updateEntityInstanceDescriptionFromValue(final EntityInstanceDescriptionValue entityInstanceDescriptionValue,
            final BasePK updatedBy) {
        entityInstanceControl.updateEntityInstanceDescriptionFromValue(entityInstanceDescriptionValue, updatedBy);
    }

    public void deleteEntityInstanceDescription(final ExecutionErrorAccumulator eea, final EntityInstance entityInstance,
            final Language language, final BasePK deletedBy) {
        var entityInstanceDescription = getEntityInstanceDescription(eea, entityInstance, language, EntityPermission.READ_WRITE);

        if(entityInstanceDescription != null) {
            entityInstanceControl.deleteEntityInstanceDescription(entityInstanceDescription, deletedBy);
        }
    }

}
