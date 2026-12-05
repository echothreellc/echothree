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

import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.data.core.common.pk.ComponentVendorDetailPK;
import com.echothree.model.data.core.common.pk.ComponentVendorPK;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.core.server.entity.ComponentVendorDetail;
import com.echothree.model.data.core.server.value.ComponentVendorDetailValue;
import com.echothree.model.data.core.server.value.ComponentVendorValue;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.message.Messages;
import com.echothree.util.server.message.DummyExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ComponentVendorLogicTest {

    private static final String SYSTEM_VENDOR_NAME = ComponentVendors.ECHO_THREE.name();

    private ComponentVendor systemVendor() {
        var vendorPK = new ComponentVendorPK(1L);
        var vendorDetailPK = new ComponentVendorDetailPK(1L);
        var vendorDetail = new ComponentVendorDetail(new ComponentVendorDetailValue(vendorDetailPK, vendorPK,
                SYSTEM_VENDOR_NAME, "Echo Three", null, null, 0L, Long.MAX_VALUE), EntityPermission.READ_ONLY);

        return new ComponentVendor(new ComponentVendorValue(vendorPK, vendorDetailPK, vendorDetailPK), EntityPermission.READ_ONLY) {
            @Override
            public ComponentVendorDetail getLastDetail() {
                return vendorDetail;
            }
        };
    }

    @Test
    public void utilityCanEditTheSystemVendorWithoutRenamingIt() {
        var logic = new ComponentVendorLogic();
        var vendor = systemVendor();
        var editErrors = new DummyExecutionErrorAccumulator();
        var renameErrors = new DummyExecutionErrorAccumulator();
        var deleteErrors = new DummyExecutionErrorAccumulator();

        logic.checkComponentVendorCanBeEdited(editErrors, vendor, PartyTypes.UTILITY.name());
        logic.validateComponentVendorUpdate(editErrors, vendor, SYSTEM_VENDOR_NAME);
        assertFalse(editErrors.hasExecutionErrors());

        logic.validateComponentVendorUpdate(renameErrors, vendor, "RENAMED_VENDOR");
        assertTrue(renameErrors.getExecutionErrors().containsKey(Messages.EXECUTION_ERROR, ExecutionErrors.ProtectedComponentVendor.name()));

        logic.deleteComponentVendor(deleteErrors, vendor, null);
        assertTrue(deleteErrors.getExecutionErrors().containsKey(Messages.EXECUTION_ERROR, ExecutionErrors.ProtectedComponentVendor.name()));
    }

    @Test
    public void employeeCannotEditTheSystemVendor() {
        var logic = new ComponentVendorLogic();
        var editErrors = new DummyExecutionErrorAccumulator();

        logic.checkComponentVendorCanBeEdited(editErrors, systemVendor(), PartyTypes.EMPLOYEE.name());
        assertTrue(editErrors.getExecutionErrors().containsKey(Messages.EXECUTION_ERROR, ExecutionErrors.ProtectedComponentVendor.name()));
    }

}
