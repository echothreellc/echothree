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

package com.echothree.control.user.party.common.result;

import com.echothree.model.control.core.common.transfer.ApplicationEditorTransfer;
import com.echothree.model.control.core.common.transfer.ApplicationEditorUseTransfer;
import com.echothree.model.control.party.common.transfer.PartyApplicationEditorUseTransfer;
import com.echothree.model.control.party.common.transfer.PartyTransfer;
import com.echothree.util.common.command.BaseResult;
import java.util.List;

public interface GetPartyApplicationEditorUsesResult
        extends BaseResult {
    
    PartyTransfer getParty();
    void setParty(PartyTransfer party);

    ApplicationEditorUseTransfer getApplicationEditorUse();
    void setApplicationEditorUse(ApplicationEditorUseTransfer applicationEditorUse);

    ApplicationEditorTransfer getApplicationEditor();
    void setApplicationEditor(ApplicationEditorTransfer applicationEditor);

    Long getPartyApplicationEditorUseCount();
    void setPartyApplicationEditorUseCount(Long partyApplicationEditorUseCount);

    List<PartyApplicationEditorUseTransfer> getPartyApplicationEditorUses();
    void setPartyApplicationEditorUses(List<PartyApplicationEditorUseTransfer> partyApplicationEditorUses);
    
}
