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

package com.echothree.control.user.core.server.command;

import com.echothree.model.control.core.server.control.EntityLockControl;
import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class RemovedExpiredEntityLocksCommand
        extends BaseSimpleCommand {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null)
        ));
    }

    @Inject
    EntityLockControl entityLockControl;

    
    /** Creates a new instance of RemovedExpiredEntityLocksCommand */
    public RemovedExpiredEntityLocksCommand() {
        super(COMMAND_SECURITY_DEFINITION, false);
    }

    private static final int ENTITY_LOCK_COUNT = 100;
    private static final long MAXIMUM_MILLISECONDS = 45 * 1000;

    @Override
    protected BaseResult execute() {
        var startTime = session.getStartTime();
        var exitTime = startTime + MAXIMUM_MILLISECONDS;
        var lockExpirationTime = startTime - 24 * 60 * 60 * 1000; // 24 hours
        var totalRemovedCount = 0L;

        while(System.currentTimeMillis() < exitTime) {
            var removedCount = entityLockControl.removeEntityLocksByLockExpirationTime(lockExpirationTime, ENTITY_LOCK_COUNT);

            totalRemovedCount += removedCount;

            if(removedCount < ENTITY_LOCK_COUNT) {
                break;
            }
        }

        if(totalRemovedCount > 0) {
            log.info("Removed {} expired entity locks", totalRemovedCount);
        }
        
        return null;
    }
    
}
