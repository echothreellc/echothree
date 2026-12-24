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

package com.echothree.model.control.contactlist.server.logic;

import com.echothree.model.control.chain.common.ChainKinds;
import com.echothree.model.control.chain.common.ChainTypes;
import com.echothree.model.control.chain.common.ChainEntityRoleTypes;
import com.echothree.model.control.chain.server.control.ChainControl;
import com.echothree.model.control.chain.server.logic.ChainInstanceLogic;
import com.echothree.model.control.chain.server.logic.ChainLogic;
import com.echothree.model.control.chain.server.logic.ChainTypeLogic;
import com.echothree.model.data.chain.server.entity.Chain;
import com.echothree.model.data.chain.server.entity.ChainInstance;
import com.echothree.model.data.contactlist.server.entity.ContactList;
import com.echothree.model.data.contactlist.server.entity.PartyContactList;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.control.BaseLogic;
import com.echothree.util.server.message.ExecutionErrorAccumulator;
import java.util.function.Supplier;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ContactListChainLogic
        extends BaseLogic {

    @Inject
    ChainControl chainControl;

    @Inject
    protected ChainInstanceLogic chainInstanceLogic;

    @Inject
    protected ChainLogic chainLogic;

    @Inject
    protected ChainTypeLogic chainTypeLogic;

    protected ContactListChainLogic() {
        super();
    }
    
    /** In looking for the Chain, the following are checked:
     * 1) Check for PartyTypeContactList, if exists, use it; skip 2-3.
     * 2) Check for PartyTypeContactListGroup, if exists, use it; skip 3.
     * 3) Check for default for the particular type of chain needed.
     */
    ChainInstance createContactListChainInstance(final ExecutionErrorAccumulator eea, final ChainTypes chainType,
            final Party party, final ContactList contactList, final BasePK createdBy) {
        var contactListTypeDetail = contactList.getLastDetail().getContactListType().getLastDetail();
        Chain chain = switch(chainType) {
            case CONFIRMATION_REQUEST -> contactListTypeDetail.getConfirmationRequestChain();
            case SUBSCRIBE -> contactListTypeDetail.getSubscribeChain();
            case UNSUBSCRIBE -> contactListTypeDetail.getUnsubscribeChain();
            default -> null;
        };
        ChainInstance chainInstance = null;

        if(chain == null) {
            var contactListChainType = chainTypeLogic.getChainTypeByName(eea, ChainKinds.CONTACT_LIST.name(), chainType.name());

            if(contactListChainType != null) {
                chain = chainLogic.getChain(eea, contactListChainType, party);
            }
        }
        
        if(chain != null) {
            chainInstance = chainInstanceLogic.createChainInstance(eea, chain, createdBy);
        }
        
        return chainInstance;
    }
    
    public PartyContactList createPartyContactListWithChain(final ExecutionErrorAccumulator eea, final ChainTypes chainType,
            final Party party, final ContactList contactList, final BasePK createdBy, final Supplier<PartyContactList> createPartyContactList) {
        PartyContactList partyContactList = null;

        if(!hasExecutionErrors(eea)) {
            var chainInstance = chainType == null ? null : createContactListChainInstance(eea, chainType, party, contactList, createdBy);

            if(!hasExecutionErrors(eea)) {
                partyContactList = createPartyContactList.get();
                linkPartyContactList(chainInstance, partyContactList, createdBy);
            }
        }

        return partyContactList;
    }

    public ChainInstance createContactListUnsubscribeChainInstance(final ExecutionErrorAccumulator eea, final Party party, final PartyContactList partyContactList,
            final BasePK createdBy) {
        var chainInstance = createContactListChainInstance(eea, ChainTypes.UNSUBSCRIBE, party, partyContactList.getLastDetail().getContactList(), createdBy);

        linkPartyContactList(chainInstance, partyContactList, createdBy);

        return chainInstance;
    }

    private void linkPartyContactList(final ChainInstance chainInstance, final PartyContactList partyContactList, final BasePK createdBy) {
        if(chainInstance != null) {
            var chainType = chainInstance.getLastDetail().getChain().getLastDetail().getChainType();

            chainControl.createChainInstanceEntityRole(chainInstance, chainControl.getChainEntityRoleTypeByName(chainType,
                    ChainEntityRoleTypes.PARTY_CONTACT_LIST.name()), partyContactList.getPrimaryKey(), createdBy);
        }
    }
    
}
