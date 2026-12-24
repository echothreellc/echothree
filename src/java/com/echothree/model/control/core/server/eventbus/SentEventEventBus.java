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

package com.echothree.model.control.core.server.eventbus;

import com.google.common.eventbus.EventBus;
import io.github.classgraph.ClassGraph;
import javax.enterprise.inject.spi.CDI;

public class SentEventEventBus {

    public static EventBus eventBus;

    static {
        eventBus = new EventBus();

        var classLoader = SentEventEventBus.class.getClassLoader();

        try(var scanResult = new ClassGraph()
                .enableClassLoaders(classLoader)
                .enableClassInfo()
                .enableAnnotationInfo()
                .scan()) {
            final var sentEventSubscriberClasses = scanResult
                    .getClassesWithAnnotation(SentEventSubscriber.class.getName());

            for(var sentEventSubscriberClass : sentEventSubscriberClasses) {
                var subscriberType = classLoader.loadClass(sentEventSubscriberClass.getName());

                eventBus.register(CDI.current().select(subscriberType).get());
            }
        } catch(ClassNotFoundException exception) {
            throw new IllegalStateException("Unable to load a sent event subscriber", exception);
        }
    }

}
