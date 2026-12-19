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

package com.echothree.model.jooq.server.records.core;

import com.echothree.model.data.core.common.pk.EntityInstancePK;
import com.echothree.model.data.core.common.pk.EntityTypePK;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EntityInstancesNullnessTest {

    @Test
    public void uuidArrayHasNullableTypeAnnotations() throws NoSuchMethodException {
        var uuidGetter = EntityInstances.class.getMethod("Uuid");
        var uuidSetter = EntityInstances.class.getMethod("Uuid", byte[].class);
        var recordConstructor = EntityInstances.class.getConstructor(
                EntityInstancePK.class, EntityTypePK.class, Long.class, byte[].class);

        assertAll(
                () -> assertTrue(uuidGetter.getAnnotatedReturnType().isAnnotationPresent(Nullable.class),
                        "The UUID getter should return a nullable array"),
                () -> assertTrue(uuidSetter.getAnnotatedParameterTypes()[0].isAnnotationPresent(Nullable.class),
                        "The UUID setter should accept a nullable array"),
                () -> assertTrue(recordConstructor.getAnnotatedParameterTypes()[3].isAnnotationPresent(Nullable.class),
                        "The constructor should accept a nullable UUID array")
        );
    }

}
