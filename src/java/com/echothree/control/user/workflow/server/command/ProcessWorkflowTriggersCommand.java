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

package com.echothree.control.user.workflow.server.command;

import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.control.workflow.server.control.WorkflowControl;
import com.echothree.model.control.workflow.server.logic.WorkflowTriggerLogic;
import com.echothree.model.data.workflow.common.pk.WorkflowTriggerPK;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import java.util.List;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class ProcessWorkflowTriggersCommand
        extends BaseSimpleCommand {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null)
        ));
    }

    @Inject
    WorkflowControl workflowControl;

    @Inject
    WorkflowTriggerLogic workflowTriggerLogic;

    
    /** Creates a new instance of ProcessWorkflowTriggersCommand */
    public ProcessWorkflowTriggersCommand() {
        super(COMMAND_SECURITY_DEFINITION, false);
    }

    private static final int WORKFLOW_TRIGGER_COUNT = 10;
    private static final long MAXIMUM_MILLISECONDS = 40 * 1000;

    @Override
    protected BaseResult execute() {
        var startTime = session.getStartTime();
        var exitTime = startTime + MAXIMUM_MILLISECONDS;
        var triggeredBy = getPartyPK();
        var totalProcessedCount = 0L;
        Long lastTriggerTime = null;
        WorkflowTriggerPK lastWorkflowTriggerPK = null;

        while(!hasExecutionErrors() && System.currentTimeMillis() < exitTime) {
            var workflowTriggers = workflowControl.getWorkflowTriggersByTriggerTimeForUpdate(startTime, lastTriggerTime, lastWorkflowTriggerPK,
                    WORKFLOW_TRIGGER_COUNT);

            for(var workflowTrigger : workflowTriggers) {
                if(System.currentTimeMillis() >= exitTime) {
                    break;
                }

                // Some handlers leave the trigger queued. Advance using its original position.
                lastTriggerTime = workflowTrigger.getTriggerTime();
                lastWorkflowTriggerPK = workflowTrigger.getPrimaryKey();
                workflowTriggerLogic.processWorkflowTrigger(session, this, workflowTrigger, triggeredBy);

                if(hasExecutionErrors()) {
                    break;
                }

                totalProcessedCount++;
            }

            if(workflowTriggers.size() < WORKFLOW_TRIGGER_COUNT) {
                break;
            }
        }

        if(totalProcessedCount > 0) {
            log.info("Processed {} workflow triggers", totalProcessedCount);
        }

        return null;
    }
}
