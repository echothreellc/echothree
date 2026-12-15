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

package com.echothree.control.user.content.server.command.common;

import com.echothree.control.user.content.common.spec.ContentWebAddressCorsPolicySpec;
import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.core.common.Services;
import com.echothree.model.control.core.server.control.ServerControl;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.data.content.server.entity.ContentWebAddressCorsPolicy;
import com.echothree.util.common.validation.FieldDefinition;
import com.echothree.util.common.validation.FieldType;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import com.echothree.util.server.control.SecurityRoleDefinition;
import com.echothree.util.server.persistence.EntityPermission;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class ContentWebAddressCorsPolicyUtil {

    public static final FieldDefinition ADDRESS = new FieldDefinition("ContentWebAddressName", FieldType.HOST_NAME, true, null, null);
    public static final FieldDefinition SERVICE = new FieldDefinition("ServiceName", FieldType.ENTITY_NAME, true, null, null);
    public static final List<FieldDefinition> KEY = List.of(ADDRESS, SERVICE);

    @Inject
    ContentControl contentControl;

    @Inject
    ServerControl serverControl;

    public static CommandSecurityDefinition security(SecurityRoles role) {
        return new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null),
                new PartyTypeDefinition(PartyTypes.EMPLOYEE.name(), List.of(
                        new SecurityRoleDefinition(SecurityRoleGroups.ContentWebAddressCorsPolicy.name(), role.name())
                ))
        ));
    }

    public ContentWebAddressCorsPolicy getContentWebAddressCorsPolicy(ContentWebAddressCorsPolicySpec spec, EntityPermission entityPermission) {
        ContentWebAddressCorsPolicy policy = null;
        var contentWebAddress = contentControl.getContentWebAddressByName(spec.getContentWebAddressName());
        var serviceName = spec.getServiceName();

        if(contentWebAddress != null && Services.isCorsService(serviceName)) {
            var service = serverControl.getServiceByName(serviceName);

            if(service != null) {
                policy = contentControl.getContentWebAddressCorsPolicy(contentWebAddress, service, entityPermission);
            }
        }

        return policy;
    }

    public ContentWebAddressCorsPolicy getContentWebAddressCorsPolicy(ContentWebAddressCorsPolicySpec spec) {
        return getContentWebAddressCorsPolicy(spec, EntityPermission.READ_ONLY);
    }

    public ContentWebAddressCorsPolicy getContentWebAddressCorsPolicyForUpdate(ContentWebAddressCorsPolicySpec spec) {
        return getContentWebAddressCorsPolicy(spec, EntityPermission.READ_WRITE);
    }
}
