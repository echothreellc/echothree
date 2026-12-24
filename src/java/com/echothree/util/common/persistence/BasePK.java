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

package com.echothree.util.common.persistence;

import java.io.Serializable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class BasePK
        implements Serializable {
    
    private final String componentVendorName;
    private final String entityTypeName;
    private final @Nullable Long entityId;
    
    private transient @Nullable Integer _hashCode;
    private transient @Nullable String _entityRef;
    private transient @Nullable String _stringValue;
    
    /** Creates a new instance of BasePK */
    public BasePK(final String componentVendorName, final String entityTypeName, final @Nullable Long entityId) {
        this.componentVendorName = componentVendorName;
        this.entityTypeName = entityTypeName;
        this.entityId = entityId;
    }
    
    @Override
    public int hashCode() {
        if(_hashCode == null) {
            _hashCode = this.entityId.hashCode();
        }
        
        return _hashCode;
    }

    @Override
    public boolean equals(final Object obj) {
        if(obj instanceof BasePK that) {
            return componentVendorName.equals(that.componentVendorName)
                    && entityTypeName.equals(that.entityTypeName)
                    &&  entityId.equals(that.entityId);
        } else {
            return false;
        }
    }
    
    /**
     * Returns String representation of this PK in the form of "componentVendorName.entityTypeName.entityId".
     * @return String representation of this PK in the form of "componentVendorName.entityTypeName.entityId".
     */
    @NonNull
    public String getEntityRef() {
        if(_entityRef == null) {
            _entityRef = getComponentVendorName() + "." + getEntityTypeName() + "." + getEntityId();
        }
        
        return _entityRef;
    }

    /**
     * Returns String representation of this PK in the form of "[componentVendorName.entityTypeName.entityId]".
     * @return String representation of this PK in the form of "[componentVendorName.entityTypeName.entityId]".
     */
    @Override
    @NonNull
    public String toString() {
        if( _stringValue == null ) {
            _stringValue = "[" + getEntityRef() + ']';
        }
        
        return _stringValue;
    }
    
    /**
     * Returns the componentVendorName.
     * @return the componentVendorName
     */
    @NonNull
    public String getComponentVendorName() {
        return componentVendorName;
    }
    
    /**
     * Returns the entityTypeName.
     * @return the entityTypeName
     */
    @NonNull
    public String getEntityTypeName() {
        return entityTypeName;
    }
    
    /**
     * Returns the entityId.
     * @return the entityId, or null if the key was created before an identity was assigned
     */
    @Nullable
    public Long getEntityId() {
        return entityId;
    }
    
}
