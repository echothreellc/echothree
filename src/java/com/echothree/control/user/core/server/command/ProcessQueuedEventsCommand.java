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

package com.echothree.control.user.core.server.command;

import com.echothree.model.control.party.common.PartyTypes;
import com.echothree.model.data.core.server.entity.EventSubscriber;
import com.echothree.model.data.core.server.entity.QueuedEvent;
import com.echothree.util.common.command.BaseResult;
import com.echothree.util.server.control.BaseSimpleCommand;
import com.echothree.util.server.control.CommandSecurityDefinition;
import com.echothree.util.server.control.PartyTypeDefinition;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.enterprise.context.Dependent;

@Dependent
public class ProcessQueuedEventsCommand
        extends BaseSimpleCommand {

    private final static CommandSecurityDefinition COMMAND_SECURITY_DEFINITION;
    
    static {
        COMMAND_SECURITY_DEFINITION = new CommandSecurityDefinition(List.of(
                new PartyTypeDefinition(PartyTypes.UTILITY.name(), null)
        ));
    }
    
    /** Creates a new instance of ProcessQueuedEventsCommand */
    public ProcessQueuedEventsCommand() {
        super(COMMAND_SECURITY_DEFINITION, false);
    }

    private static final int QUEUED_EVENT_COUNT = 100;
    private static final long MAXIMUM_MILLISECONDS = 45 * 1000;

    private void processQueuedEvent(QueuedEvent queuedEvent) {
        var event = queuedEvent.getEvent();
        var eventSubscribers = new HashSet<EventSubscriber>();
        var eventType = event.getEventType();
        var entityInstance = event.getEntityInstance();
        var entityType = entityInstance.getEntityType();
        var eventSubscriberEventTypes = eventControl.getEventSubscriberEventTypes(eventType);
        var eventSubscriberEntityTypes = eventControl.getEventSubscriberEntityTypes(entityType, eventType);
        var eventSubscriberEntityInstances = eventControl.getEventSubscriberEntityInstances(entityInstance, eventType);

        eventSubscriberEventTypes.stream().map((eventSubscriberEventType) -> eventSubscriberEventType.getEventSubscriber()).filter((eventSubscriber) -> !eventSubscribers.contains(eventSubscriber)).map((eventSubscriber) -> {
            eventControl.createQueuedSubscriberEvent(eventSubscriber, event);
            return eventSubscriber;
        }).forEach(eventSubscribers::add);

        eventSubscriberEntityTypes.stream().map((eventSubscriberEntityType) -> eventSubscriberEntityType.getEventSubscriber()).filter((eventSubscriber) -> !eventSubscribers.contains(eventSubscriber)).map((eventSubscriber) -> {
            eventControl.createQueuedSubscriberEvent(eventSubscriber, event);
            return eventSubscriber;
        }).forEach(eventSubscribers::add);

        eventSubscriberEntityInstances.stream().map((eventSubscriberEntityInstance) -> eventSubscriberEntityInstance.getEventSubscriber()).filter((eventSubscriber) -> !eventSubscribers.contains(eventSubscriber)).map((eventSubscriber) -> {
            eventControl.createQueuedSubscriberEvent(eventSubscriber, event);
            return eventSubscriber;
        }).forEach(eventSubscribers::add);

        eventControl.removeQueuedEvent(queuedEvent);
    }

    @Override
    protected BaseResult execute() {
        var exitTime = session.getStartTime() + MAXIMUM_MILLISECONDS;
        var totalProcessedCount = 0L;

        while(System.currentTimeMillis() < exitTime) {
            var queuedEvents = eventControl.getQueuedEventsForUpdate(QUEUED_EVENT_COUNT);

            for(var queuedEvent : queuedEvents) {
                if(System.currentTimeMillis() >= exitTime) {
                    break;
                }

                processQueuedEvent(queuedEvent);
                totalProcessedCount++;
            }

            if(queuedEvents.size() < QUEUED_EVENT_COUNT) {
                break;
            }
        }

        if(totalProcessedCount > 0) {
            log.info("Processed {} queued events", totalProcessedCount);
        }

        return null;
    }
}
