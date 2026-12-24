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

package com.echothree.control.user.content.server.command;

import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.security.common.SecurityRoleGroups;
import com.echothree.model.control.security.common.SecurityRoles;
import com.echothree.model.control.security.server.logic.SecurityRoleLogic;
import com.echothree.model.control.user.server.control.UserControl;
import com.echothree.model.data.party.common.pk.PartyDetailPK;
import com.echothree.model.data.party.common.pk.PartyPK;
import com.echothree.model.data.party.common.pk.PartyTypePK;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyDetail;
import com.echothree.model.data.party.server.entity.PartyType;
import com.echothree.model.data.party.server.value.PartyDetailValue;
import com.echothree.model.data.party.server.value.PartyTypeValue;
import com.echothree.model.data.party.server.value.PartyValue;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ContentWebAddressServerCommandSecurityTest {

    @ParameterizedTest
    @EnumSource(value = SecurityRoles.class, names = {"Create", "Delete"})
    @SuppressWarnings("UnnecessaryAssignment") // Supply command dependencies without CDI.
    public void employeeWithOneRoleCanOnlyRunItsMatchingCommand(SecurityRoles grantedRole) {
        var partyPK = new PartyPK(1L);
        var partyTypePK = new PartyTypePK(1L);
        var partyType = new PartyType(new PartyTypeValue(partyTypePK, PartyTypes.EMPLOYEE.name(), null, null,
                true, false, false, 1), EntityPermission.READ_ONLY);
        var partyDetail = new PartyDetail(new PartyDetailValue(new PartyDetailPK(1L), partyPK, "TEST_EMPLOYEE", partyTypePK,
                null, null, null, null, 0L, Long.MAX_VALUE), EntityPermission.READ_ONLY) {
            @Override
            public PartyType getPartyType() {
                return partyType;
            }
        };
        var employee = new Party(new PartyValue(partyPK, null, null), EntityPermission.READ_ONLY) {
            @Override
            public PartyDetail getLastDetail() {
                return partyDetail;
            }
        };
        var users = new UserControl() {
            @Override
            public Party getPartyFromUserVisitPK(UserVisitPK userVisitPK) {
                return employee;
            }
        };
        var roles = new SecurityRoleLogic() {
            @Override
            public boolean hasSecurityRoleUsingNames(ExecutionErrorAccumulator eea, Party party, String groupName, String roleName) {
                return SecurityRoleGroups.ContentWebAddressServer.name().equals(groupName) && grantedRole.name().equals(roleName);
            }
        };

        var create = new CreateContentWebAddressServerCommand() {
            boolean hasAccess() {
                userControl = users;
                securityRoleLogic = roles;
                return checkCommandSecurityDefinition();
            }
        };
        var delete = new DeleteContentWebAddressServerCommand() {
            boolean hasAccess() {
                userControl = users;
                securityRoleLogic = roles;
                return checkCommandSecurityDefinition();
            }
        };

        assertEquals(grantedRole == SecurityRoles.Create, create.hasAccess());
        assertEquals(grantedRole == SecurityRoles.Delete, delete.hasAccess());
    }
}
