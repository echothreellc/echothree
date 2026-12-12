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

import com.echothree.model.control.chain.common.ChainTypes;
import com.echothree.model.control.contactlist.common.workflow.PartyContactListStatusConstants;
import com.echothree.model.control.contactlist.server.control.ContactListControl;
import com.echothree.model.control.core.server.control.EntityInstanceControl;
import com.echothree.model.control.workflow.server.control.WorkflowControl;
import com.echothree.model.data.chain.server.entity.ChainInstance;
import com.echothree.model.data.contactlist.common.pk.ContactListGroupPK;
import com.echothree.model.data.contactlist.common.pk.ContactListPK;
import com.echothree.model.data.contactlist.common.pk.ContactListDetailPK;
import com.echothree.model.data.contactlist.common.pk.ContactListTypePK;
import com.echothree.model.data.contactlist.common.pk.PartyContactListDetailPK;
import com.echothree.model.data.contactlist.common.pk.PartyContactListPK;
import com.echothree.model.data.contactlist.server.entity.ContactList;
import com.echothree.model.data.contactlist.server.entity.ContactListDetail;
import com.echothree.model.data.contactlist.server.entity.PartyContactList;
import com.echothree.model.data.contactlist.server.entity.PartyContactListDetail;
import com.echothree.model.data.contactlist.server.value.ContactListDetailValue;
import com.echothree.model.data.contactlist.server.value.ContactListValue;
import com.echothree.model.data.contactlist.server.value.PartyContactListDetailValue;
import com.echothree.model.data.contactlist.server.value.PartyContactListValue;
import com.echothree.model.data.core.common.pk.EntityInstancePK;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.party.common.pk.PartyPK;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.workflow.common.pk.WorkflowEntityStatusPK;
import com.echothree.model.data.workflow.common.pk.WorkflowEntrancePK;
import com.echothree.model.data.workflow.common.pk.WorkflowEntranceDetailPK;
import com.echothree.model.data.workflow.common.pk.WorkflowPK;
import com.echothree.model.data.workflow.common.pk.WorkflowStepPK;
import com.echothree.model.data.workflow.common.pk.WorkflowStepDetailPK;
import com.echothree.model.data.workflow.server.entity.WorkflowEntrance;
import com.echothree.model.data.workflow.server.entity.WorkflowEntranceDetail;
import com.echothree.model.data.workflow.common.pk.WorkflowStepTypePK;
import com.echothree.model.data.workflow.server.entity.WorkflowEntityStatus;
import com.echothree.model.data.workflow.server.entity.WorkflowStep;
import com.echothree.model.data.workflow.server.entity.WorkflowStepDetail;
import com.echothree.model.data.workflow.server.value.WorkflowEntityStatusValue;
import com.echothree.model.data.workflow.server.value.WorkflowEntranceDetailValue;
import com.echothree.model.data.workflow.server.value.WorkflowEntranceValue;
import com.echothree.model.data.workflow.server.value.WorkflowStepDetailValue;
import com.echothree.model.data.workflow.server.value.WorkflowStepValue;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.message.Messages;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.message.DummyExecutionErrorAccumulator;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import com.echothree.util.server.persistence.EntityPermission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

class ContactListLogicTest {

    @ParameterizedTest
    @CsvSource({"NEW_ACTIVE, SUBSCRIBE", "NEW_AWAITING_VERIFICATION, CONFIRMATION_REQUEST"})
    @SuppressWarnings("UnnecessaryAssignment") // Supply test doubles without CDI.
    void chainErrorPreventsPartyContactListCreation(String workflowEntranceName, ChainTypes expectedChainType) {
        var logic = new ContactListLogic();
        var errors = new DummyExecutionErrorAccumulator();
        var workflowEntrance = new WorkflowEntrance(new WorkflowEntranceValue(new WorkflowEntrancePK(1L), null, null), EntityPermission.READ_ONLY) {
            @Override
            public WorkflowEntranceDetail getLastDetail() {
                return new WorkflowEntranceDetail(new WorkflowEntranceDetailValue(new WorkflowEntranceDetailPK(1L), getPrimaryKey(),
                        new WorkflowPK(1L), workflowEntranceName, true, 1, 0L, Long.MAX_VALUE),
                        EntityPermission.READ_ONLY);
            }
        };
        var contactList = new ContactList(new ContactListValue(new ContactListPK(1L), null, null), EntityPermission.READ_ONLY) {
            @Override
            public ContactListDetail getLastDetail() {
                return new ContactListDetail(new ContactListDetailValue(new ContactListDetailPK(1L), getPrimaryKey(), "TEST_LIST",
                        new ContactListGroupPK(1L), new ContactListTypePK(1L), null, workflowEntrance.getPrimaryKey(), true, 1, 0L, Long.MAX_VALUE),
                        EntityPermission.READ_ONLY) {
                    @Override
                    public WorkflowEntrance getDefaultPartyContactListStatus() {
                        return workflowEntrance;
                    }
                };
            }
        };
        logic.contactListChainLogic = new ContactListChainLogic() {
            @Override
            ChainInstance createContactListChainInstance(ExecutionErrorAccumulator eea, ChainTypes chainType, Party party,
                    ContactList selectedContactList, BasePK createdBy) {
                assertSame(expectedChainType, chainType);
                assertSame(contactList, selectedContactList);
                eea.addExecutionError(ExecutionErrors.UnknownChainTypeName.name(), "CONTACT_LIST", chainType.name());
                return null;
            }
        };

        assertNull(logic.addContactListToParty(errors, null, contactList, null, null));
        assertEquals(ExecutionErrors.UnknownChainTypeName.name(), errors.getExecutionErrors().get(Messages.EXECUTION_ERROR).next().getKey());
    }

    @Test
    @SuppressWarnings("UnnecessaryAssignment") // Supply test doubles without CDI.
    void unsubscribeChainErrorPreventsBothDeletes() {
        var logic = new ContactListLogic();
        var errors = new DummyExecutionErrorAccumulator();
        var partyContactList = new PartyContactList(new PartyContactListValue(new PartyContactListPK(1L), null, null),
                EntityPermission.READ_ONLY) {
            @Override
            public PartyContactListDetail getLastDetail() {
                return new PartyContactListDetail(new PartyContactListDetailValue(new PartyContactListDetailPK(1L), getPrimaryKey(),
                        new PartyPK(1L), new ContactListPK(1L), null, 0L, Long.MAX_VALUE),
                        EntityPermission.READ_ONLY) {
                    @Override
                    public Party getParty() {
                        return null;
                    }
                };
            }
        };
        logic.entityInstanceControl = new EntityInstanceControl() {
            @Override
            public EntityInstance getEntityInstanceByBasePK(BasePK primaryKey) {
                return null;
            }
        };
        logic.workflowControl = new WorkflowControl() {
            @Override
            public WorkflowEntityStatus getWorkflowEntityStatusByEntityInstanceForUpdateUsingNames(String workflowName, EntityInstance entityInstance) {
                return new WorkflowEntityStatus(new WorkflowEntityStatusValue(new WorkflowEntityStatusPK(1L), new EntityInstancePK(1L),
                        new WorkflowStepPK(1L), null, 0L, Long.MAX_VALUE), EntityPermission.READ_ONLY) {
                    @Override
                    public WorkflowStep getWorkflowStep() {
                        return new WorkflowStep(new WorkflowStepValue(new WorkflowStepPK(1L), null, null), EntityPermission.READ_ONLY) {
                            @Override
                            public WorkflowStepDetail getLastDetail() {
                                return new WorkflowStepDetail(new WorkflowStepDetailValue(new WorkflowStepDetailPK(1L), getPrimaryKey(),
                                        new WorkflowPK(1L), PartyContactListStatusConstants.WorkflowStep_ACTIVE, new WorkflowStepTypePK(1L),
                                        true, 1, 0L, Long.MAX_VALUE),
                                        EntityPermission.READ_ONLY);
                            }
                        };
                    }
                };
            }

            @Override
            public void deleteWorkflowEntityStatus(WorkflowEntityStatus workflowEntityStatus, BasePK deletedBy) {
                fail("The workflow status must survive a failed unsubscribe chain");
            }
        };
        logic.contactListControl = new ContactListControl() {
            @Override
            public void deletePartyContactList(PartyContactList partyContactList, BasePK deletedBy) {
                fail("The party contact list must survive a failed unsubscribe chain");
            }
        };
        logic.contactListChainLogic = new ContactListChainLogic() {
            @Override
            public ChainInstance createContactListUnsubscribeChainInstance(ExecutionErrorAccumulator eea, Party party,
                    PartyContactList partyContactList, BasePK createdBy) {
                eea.addExecutionError(ExecutionErrors.UnknownChainTypeName.name(), "CONTACT_LIST", "UNSUBSCRIBE");
                return null;
            }
        };

        logic.removeContactListFromParty(errors, partyContactList, null);

        assertEquals(ExecutionErrors.UnknownChainTypeName.name(), errors.getExecutionErrors().get(Messages.EXECUTION_ERROR).next().getKey());
    }
}
