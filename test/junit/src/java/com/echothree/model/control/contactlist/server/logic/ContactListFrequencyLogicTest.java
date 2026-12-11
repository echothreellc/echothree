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

package com.echothree.model.control.contactlist.server.logic;

import com.echothree.control.user.contactlist.common.form.ContactListFormFactory;
import com.echothree.control.user.contactlist.common.spec.ContactListSpecFactory;
import com.echothree.control.user.core.common.spec.UniversalEntitySpec;
import com.echothree.model.control.core.common.ComponentVendors;
import com.echothree.model.control.core.common.EntityTypes;
import com.echothree.model.control.core.server.logic.EntityInstanceLogic;
import com.echothree.model.data.contactlist.common.pk.ContactListFrequencyPK;
import com.echothree.model.data.contactlist.server.entity.ContactListFrequency;
import com.echothree.model.data.contactlist.server.value.ContactListFrequencyValue;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.message.Messages;
import com.echothree.util.server.message.DummyExecutionErrorAccumulator;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class ContactListFrequencyLogicTest {

    @SuppressWarnings("UnnecessaryAssignment") // Supply CDI dependencies without a container.
    private static class TestLogic extends ContactListFrequencyLogic {
        TestLogic() {
            entityInstanceLogic = new EntityInstanceLogic() {
                @Override
                public EntityInstance getEntityInstance(ExecutionErrorAccumulator errorAccumulator, UniversalEntitySpec universalSpec,
                        String componentVendorName, String... entityTypeNames) {
                    assertEquals(ComponentVendors.ECHO_THREE.name(), componentVendorName);
                    assertArrayEquals(new String[] {EntityTypes.ContactListFrequency.name()}, entityTypeNames);
                    errorAccumulator.addExecutionError(ExecutionErrors.DeletedUuid.name(), universalSpec.getUuid());
                    return null;
                }
            };
        }
    }

    @ParameterizedTest
    @EnumSource(EntityPermission.class)
    public void resolvesEditFormByNameWithRequestedPermission(EntityPermission expectedPermission) {
        var spec = ContactListSpecFactory.getContactListFrequencyUniversalSpec();
        spec.setContactListFrequencyName("WEEKLY");
        var editForm = ContactListFormFactory.getEditContactListFrequencyForm();
        editForm.setSpec(spec);

        var errors = new DummyExecutionErrorAccumulator();
        var frequencyValue = new ContactListFrequencyValue(new ContactListFrequencyPK(1L), null, null);
        var contactListFrequency = new ContactListFrequency(frequencyValue, expectedPermission);
        var logic = new TestLogic() {
            @Override
            public ContactListFrequency getContactListFrequencyByName(ExecutionErrorAccumulator errorAccumulator,
                    String contactListFrequencyName, EntityPermission entityPermission) {
                assertEquals("WEEKLY", contactListFrequencyName);
                assertEquals(expectedPermission, entityPermission);
                return contactListFrequency;
            }
        };

        assertSame(contactListFrequency, logic.getContactListFrequencyByUniversalSpec(errors, editForm.getSpec(), false, expectedPermission));
        assertFalse(errors.hasExecutionErrors());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void rejectsMissingOrAmbiguousIdentifiers(boolean ambiguous) {
        var spec = ContactListSpecFactory.getContactListFrequencyUniversalSpec();
        if(ambiguous) {
            spec.setContactListFrequencyName("WEEKLY");
            spec.setUuid("c20fef36-8c15-49cc-8d5b-97b9d851e86a");
        }
        var errors = new DummyExecutionErrorAccumulator();

        assertNull(new TestLogic().getContactListFrequencyByUniversalSpecForUpdate(errors, spec, false));
        assertEquals(ExecutionErrors.InvalidParameterCount.name(), errors.getExecutionErrors().get(Messages.EXECUTION_ERROR).next().getKey());
    }

    @Test
    public void propagatesDeletedUuidErrorFromEntityInstanceLookup() {
        var spec = ContactListSpecFactory.getContactListFrequencyUniversalSpec();
        spec.setUuid("c20fef36-8c15-49cc-8d5b-97b9d851e86a");
        var errors = new DummyExecutionErrorAccumulator();

        assertNull(new TestLogic().getContactListFrequencyByUniversalSpecForUpdate(errors, spec, false));
        assertEquals(ExecutionErrors.DeletedUuid.name(), errors.getExecutionErrors().get(Messages.EXECUTION_ERROR).next().getKey());
    }

}
