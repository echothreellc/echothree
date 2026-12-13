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

package com.echothree.control.user.chain.server.command;

import com.echothree.model.control.chain.server.control.ChainControl;
import com.echothree.model.control.chain.server.logic.ChainInstanceStatusLogic;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class ProcessChainInstanceStatusesCommand
        extends BaseSimpleCommand {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null)
        ));
    }

    @Inject
    ChainControl chainControl;

    @Inject
    ChainInstanceStatusLogic chainInstanceStatusLogic;

    
    /** Creates a new instance of ProcessChainInstanceStatusesCommand */
    public ProcessChainInstanceStatusesCommand() {
        super(COMMAND_SECURITY_DEFINITION, false);
    }

    private static final int CHAIN_INSTANCE_STATUS_COUNT = 10;
    private static final long MAXIMUM_MILLISECONDS = 40 * 1000;

    @Override
    protected BaseResult execute() {
        var startTime = session.getStartTime();
        var exitTime = startTime + MAXIMUM_MILLISECONDS;
        var processedBy = getPartyPK();
        var totalProcessedCount = 0L;

        while(System.currentTimeMillis() < exitTime) {
            var chainInstanceStatuses = chainControl.getChainInstanceStatusesByNextChainActionSetTimeForUpdate(startTime, CHAIN_INSTANCE_STATUS_COUNT);

            for(var chainInstanceStatus : chainInstanceStatuses) {
                if(System.currentTimeMillis() >= exitTime) {
                    break;
                }

                chainInstanceStatusLogic.processChainInstanceStatus(session, chainInstanceStatus, processedBy);
                totalProcessedCount++;
            }

            if(chainInstanceStatuses.size() < CHAIN_INSTANCE_STATUS_COUNT) {
                break;
            }
        }

        if(totalProcessedCount > 0) {
            log.info("Processed {} chain instance statuses", totalProcessedCount);
        }

        return null;
    }
}
