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

package com.echothree.control.user.test.core.graphql;

import com.echothree.control.user.authentication.common.AuthenticationUtil;
import com.echothree.control.user.party.common.PartyUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.common.CoreOptions;
import com.echothree.model.data.party.common.PartyApplicationViewCameraConstants;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class PartyApplicationViewCameraTest
        extends GraphQlTestCase {

    private static final String POSE = """
            targetX: "-9223372036854775808", targetY: "9223372036854775807", targetZ: "3",
            yaw: "4", pitch: "5", zoom: "6", panX: "7", panY: "8"
            """;

    @Test
    public void cameraContextAndViewLifecycle() throws Exception {
        var login = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(login, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var applicationName = "CAMERA_" + UUID.randomUUID().toString().substring(0, 8);
        var contextApplicationName = applicationName + "_CONTEXT";
        var application = "applicationName: \"%s\"".formatted(applicationName);
        var contextApplication = "applicationName: \"%s\"".formatted(contextApplicationName);
        var contextApplicationDeleted = false;
        var applicationDeleted = false;

        try {
            succeeded("createApplication", application + ", isDefault: \"false\", sortOrder: \"1\"");
            succeeded("createApplication", contextApplication + ", isDefault: \"false\", sortOrder: \"1\"");
            var entities = executeUsingGet("""
                    query {
                        componentVendor(componentVendorName: "ECHO_THREE") { id }
                        application(applicationName: "%s") { id }
                        userSession { party { partyName } }
                    }
                    """.formatted(contextApplicationName));
            var vendorContextSelector = "contextId: \"%s\"".formatted(getString(entities, "data.componentVendor.id"));
            var vendorContext = ", " + vendorContextSelector;
            var initialVendorCount = count(vendorContextSelector);
            var applicationContext = ", contextId: \"%s\"".formatted(getString(entities, "data.application.id"));
            var partyName = getString(entities, "data.userSession.party.partyName");
            var partySelector = "partyName: \"%s\"".formatted(partyName);
            var explore = application + ", applicationViewName: \"EXPLORE\"";
            var vendor = application + ", applicationViewName: \"VENDOR\"";
            var neighborhood = application + ", applicationViewName: \"NEIGHBORHOOD\"";
            succeeded("createApplicationView", explore + ", requiresContext: \"false\"");
            succeeded("createApplicationView", vendor + ", requiresContext: \"true\", "
                    + "contextComponentVendorName: \"ECHO_THREE\", contextEntityTypeName: \"ComponentVendor\"");
            succeeded("createApplicationView", neighborhood + ", requiresContext: \"true\"");

            assertThat(camera(explore)).isNull();
            assertThat(mutate("createPartyApplicationViewCamera", explore + applicationContext + ", " + POSE)).containsEntry("hasExecutionErrors", true);
            assertThat(mutate("createPartyApplicationViewCamera", vendor + ", " + POSE)).containsEntry("hasExecutionErrors", true);
            assertThat(mutate("createPartyApplicationViewCamera", vendor + applicationContext + ", " + POSE)).containsEntry("hasExecutionErrors", true);

            var create = mutation("createPartyApplicationViewCamera", explore + ", " + POSE);
            var idempotencyKey = UUID.randomUUID().toString();
            var first = executeUsingPost(create, idempotencyKey);
            assertThat(getMap(first, "data.result.commandResult")).containsEntry("hasErrors", false);
            assertThat(executeUsingPost(create, idempotencyKey)).isEqualTo(first);
            assertThat(mutate("createPartyApplicationViewCamera", explore + ", " + POSE)).containsEntry("hasExecutionErrors", true);
            assertThat(camera(explore)).containsEntry("targetX", Long.toString(Long.MIN_VALUE))
                    .containsEntry("targetY", Long.toString(Long.MAX_VALUE)).containsEntry("zoom", "6");
            assertThat(camera(explore + ", " + partySelector)).isEqualTo(camera(explore));

            succeeded("createPartyApplicationViewCamera", vendor + vendorContext + ", " + POSE);
            succeeded("createPartyApplicationViewCamera", neighborhood + applicationContext + ", " + POSE);
            succeeded("createPartyApplicationViewCamera", neighborhood + vendorContext + ", " + POSE);
            verifyCommandSelectors(applicationName, partyName, getString(entities, "data.componentVendor.id"));
            verifyConcurrentCreation(applicationName, partyName);
            verifyConcurrentContextFlagChange(application);
            assertThat(count(neighborhood)).isEqualTo(2L);
            assertThat(count(vendorContextSelector)).isEqualTo(initialVendorCount + 2);
            assertThat(count(partySelector)).isGreaterThanOrEqualTo(4L);
            var nested = executeUsingGet("""
                    query {
                        partyApplicationViewCamera(%s%s) {
                            party { partyApplicationViewCameras(first: 1) { totalCount } }
                            applicationView { partyApplicationViewCameras(first: 1) { totalCount } }
                            contextEntityInstance {
                                partyApplicationViewCameras(first: 1) { totalCount }
                                partyApplicationViewCamera(%s) { zoom }
                            }
                        }
                    }
                    """.formatted(neighborhood, applicationContext, neighborhood));
            var cameraPath = "data.partyApplicationViewCamera.";
            assertThat(getLong(nested, cameraPath + "party.partyApplicationViewCameras.totalCount")).isGreaterThanOrEqualTo(4L);
            assertThat(getLong(nested, cameraPath + "applicationView.partyApplicationViewCameras.totalCount")).isEqualTo(2L);
            assertThat(getLong(nested, cameraPath + "contextEntityInstance.partyApplicationViewCameras.totalCount")).isEqualTo(1L);
            assertThat(getString(nested, cameraPath + "contextEntityInstance.partyApplicationViewCamera.zoom")).isEqualTo("6");

            for(var invalid : new String[] {"targetX: \"9223372036854775808\"", "targetZ: null"}) {
                assertThat(mutate("editPartyApplicationViewCamera", explore + ", " + invalid)).containsEntry("hasValidationErrors", true);
            }
            assertThat(mutate("editPartyApplicationViewCamera", explore + ", zoom: \"0\"")).containsEntry("hasExecutionErrors", true);
            succeeded("editPartyApplicationViewCamera", explore + ", panX: \"-7\"");
            succeeded("editPartyApplicationViewCamera", explore + ", panX: \"-7\"");
            assertThat(camera(explore)).containsEntry("panX", "-7").containsEntry("zoom", "6");

            var originalVendor = application + ", originalApplicationViewName: \"VENDOR\"";
            assertThat(mutate("editApplicationView", originalVendor + ", requiresContext: \"false\"")).containsEntry("hasExecutionErrors", true);
            succeeded("editApplicationView", originalVendor + ", applicationViewName: \"RENAMED\"");
            var renamedVendor = application + ", applicationViewName: \"RENAMED\"";
            assertThat(camera(renamedVendor + vendorContext)).containsEntry("zoom", "6");
            assertThat(mutate("createPartyApplicationViewCamera", renamedVendor + applicationContext + ", " + POSE))
                    .containsEntry("hasExecutionErrors", true);
            succeeded("deletePartyApplicationViewCamera", renamedVendor + vendorContext);
            succeeded("editApplicationView", application + ", originalApplicationViewName: \"RENAMED\", requiresContext: \"false\"");
            succeeded("createPartyApplicationViewCamera", renamedVendor + ", " + POSE);

            succeeded("deleteApplication", contextApplication);
            contextApplicationDeleted = true;
            assertThat(count(neighborhood)).isEqualTo(1L);
            assertThat(camera(neighborhood + vendorContext)).containsEntry("zoom", "6");
            succeeded("deleteApplicationView", neighborhood);
            assertThat(count(vendorContextSelector)).isEqualTo(initialVendorCount);
            assertThat(camera(renamedVendor)).containsEntry("zoom", "6");
            assertThat(camera(explore)).containsEntry("panX", "-7");

            var beforeDelete = count(partySelector);
            succeeded("deleteApplication", application);
            applicationDeleted = true;
            assertThat(count(partySelector)).isEqualTo(beforeDelete - 2);
        } finally {
            if(!contextApplicationDeleted) {
                mutate("deleteApplication", contextApplication);
            }
            if(!applicationDeleted) {
                mutate("deleteApplication", application);
            }
        }
    }

    private void verifyCommandSelectors(final String applicationName, final String partyName, final String vendorUuid) throws Exception {
        var authenticationService = AuthenticationUtil.getHome();
        var partyService = PartyUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var list = partyService.getGetPartyApplicationViewCamerasForm();
            list.setOptions(Set.of(CoreOptions.EntityInstanceIncludeUuidIfAvailable));
            assertThat(partyService.getPartyApplicationViewCameras(userVisitPK, list)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            list.setPartyName(partyName);
            var byParty = partyService.getPartyApplicationViewCameras(userVisitPK, list);
            assertThat(byParty.hasErrors()).isFalse();
            assertThat(byParty.getResult().getParty().getPartyName()).isEqualTo(partyName);

            list.setPartyName(null);
            list.setApplicationName(applicationName);
            assertThat(partyService.getPartyApplicationViewCameras(userVisitPK, list)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            list.setApplicationViewName("NEIGHBORHOOD");
            list.setLimits(Map.of(PartyApplicationViewCameraConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
            var byView = partyService.getPartyApplicationViewCameras(userVisitPK, list);
            assertThat(byView.hasErrors()).isFalse();
            assertThat(byView.getResult().getApplicationView().getApplicationViewName()).isEqualTo("NEIGHBORHOOD");
            assertThat(byView.getResult().getPartyApplicationViewCameraCount()).isEqualTo(2L);
            assertThat(byView.getResult().getPartyApplicationViewCameras()).hasSize(1);

            list.setApplicationName(null);
            list.setApplicationViewName(null);
            list.setLimits(null);
            list.setContextUuid(vendorUuid);
            var byUuid = partyService.getPartyApplicationViewCameras(userVisitPK, list);
            assertThat(byUuid.hasErrors()).isFalse();
            var context = byUuid.getResult().getContextEntityInstance();
            assertThat(context.getUuid()).isEqualTo(vendorUuid);
            list.setContextEntityRef(context.getEntityRef());
            assertThat(partyService.getPartyApplicationViewCameras(userVisitPK, list)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            list.setContextUuid(null);
            var byEntityRef = partyService.getPartyApplicationViewCameras(userVisitPK, list);
            assertThat(byEntityRef.hasErrors()).isFalse();
            assertThat(byEntityRef.getResult().getContextEntityInstance().getUuid()).isEqualTo(vendorUuid);

            var get = partyService.getGetPartyApplicationViewCameraForm();
            get.setPartyName(partyName);
            get.setApplicationName(applicationName);
            get.setApplicationViewName("VENDOR");
            get.setContextEntityRef(context.getEntityRef());
            var byKey = partyService.getPartyApplicationViewCamera(userVisitPK, get);
            assertThat(byKey.hasErrors()).isFalse();
            assertThat(byKey.getResult().getPartyApplicationViewCamera().getZoom()).isEqualTo(6L);

            get.setPartyName(null);
            var forUtilityParty = partyService.getPartyApplicationViewCamera(userVisitPK, get);
            assertThat(forUtilityParty.hasErrors()).isFalse();
            assertThat(forUtilityParty.getResult().getPartyApplicationViewCamera()).isNull();
        } finally {
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    private void verifyConcurrentCreation(final String applicationName, final String partyName) throws Exception {
        var view = "applicationName: \"%s\", applicationViewName: \"RACE\"".formatted(applicationName);
        succeeded("createApplicationView", view + ", requiresContext: \"false\"");
        var authenticationService = AuthenticationUtil.getHome();
        var partyService = PartyUtil.getHome();
        var start = new CountDownLatch(1);
        var ready = new CountDownLatch(2);

        try(var executor = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> create = () -> {
                var userVisitPK = authenticationService.getDataLoaderUserVisit();

                try {
                    var form = partyService.getCreatePartyApplicationViewCameraForm();
                    form.setPartyName(partyName);
                    form.setApplicationName(applicationName);
                    form.setApplicationViewName("RACE");
                    form.setTargetX("1");
                    form.setTargetY("2");
                    form.setTargetZ("3");
                    form.setYaw("4");
                    form.setPitch("5");
                    form.setZoom("6");
                    form.setPanX("7");
                    form.setPanY("8");
                    ready.countDown();
                    assertThat(start.await(10, TimeUnit.SECONDS)).isTrue();

                    var result = partyService.createPartyApplicationViewCamera(userVisitPK, form);
                    if(result.hasErrors()) {
                        assertThat(result.containsExecutionError(ExecutionErrors.DuplicatePartyApplicationViewCamera.name())).isTrue();
                    }

                    return !result.hasErrors();
                } finally {
                    authenticationService.invalidateUserVisit(userVisitPK);
                }
            };

            var first = executor.submit(create);
            var second = executor.submit(create);
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            assertThat(first.get(10, TimeUnit.SECONDS)).isNotEqualTo(second.get(10, TimeUnit.SECONDS));
            assertThat(count(view)).isEqualTo(1L);
        } finally {
            succeeded("deleteApplicationView", view);
        }
    }

    private void verifyConcurrentContextFlagChange(final String application) throws Exception {
        var view = application + ", applicationViewName: \"FLAG_RACE\"";
        var edit = application + ", originalApplicationViewName: \"FLAG_RACE\", requiresContext: \"true\"";
        succeeded("createApplicationView", view + ", requiresContext: \"false\"");
        var start = new CountDownLatch(1);
        var ready = new CountDownLatch(2);

        try(var executor = Executors.newFixedThreadPool(2)) {
            var createResult = executor.submit(() -> {
                ready.countDown();
                assertThat(start.await(10, TimeUnit.SECONDS)).isTrue();
                return mutate("createPartyApplicationViewCamera", view + ", " + POSE);
            });
            var editResult = executor.submit(() -> {
                ready.countDown();
                assertThat(start.await(10, TimeUnit.SECONDS)).isTrue();
                return mutate("editApplicationView", edit);
            });
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            var creation = createResult.get(10, TimeUnit.SECONDS);
            var flagChange = editResult.get(10, TimeUnit.SECONDS);
            assertThat(creation.get("hasErrors")).isNotEqualTo(flagChange.get("hasErrors"));
            var activeCamera = Boolean.FALSE.equals(creation.get("hasErrors"));
            assertThat(activeCamera ? flagChange : creation).containsEntry("hasExecutionErrors", true);
            assertThat(count(view)).isEqualTo(activeCamera ? 1L : 0L);

            var result = executeUsingGet("query { applicationView(" + view + ") { requiresContext } }");
            assertThat(getBoolean(result, "data.applicationView.requiresContext")).isEqualTo(!activeCamera);
        } finally {
            succeeded("deleteApplicationView", view);
        }
    }

    private long count(final String selector) throws Exception {
        var result = executeUsingGet("query { partyApplicationViewCameras(" + selector + ", first: 1) { totalCount } }");
        return getLong(result, "data.partyApplicationViewCameras.totalCount");
    }

    private Map<String, Object> camera(final String selector) throws Exception {
        var result = executeUsingGet("query { partyApplicationViewCamera(" + selector + ") { targetX targetY zoom panX } }");
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.partyApplicationViewCamera");
    }

    private void succeeded(final String command, final String arguments) throws Exception {
        assertThat(mutate(command, arguments)).as(command).containsEntry("hasErrors", false);
    }

    private Map<String, Object> mutate(final String command, final String arguments) throws Exception {
        var result = executeUsingPost(mutation(command, arguments));
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.result.commandResult");
    }

    private String mutation(final String command, final String arguments) {
        return "mutation { result: " + command + "(input: {" + arguments
                + "}) { commandResult { hasErrors hasExecutionErrors hasValidationErrors } } }";
    }

}
