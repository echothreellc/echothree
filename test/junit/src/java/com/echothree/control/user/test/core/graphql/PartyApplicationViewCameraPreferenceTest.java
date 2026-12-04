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
import com.echothree.control.user.carrier.common.CarrierUtil;
import com.echothree.control.user.party.common.PartyUtil;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.common.CoreOptions;
import com.echothree.model.data.party.common.PartyApplicationViewCameraPreferenceConstants;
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

public class PartyApplicationViewCameraPreferenceTest
        extends GraphQlTestCase {

    private static final String LOCKED = "cameraLocked: \"true\"";
    private static final String UNLOCKED = "cameraLocked: \"false\"";

    @Test
    public void preferenceContextAndViewLifecycle() throws Exception {
        assertThat(mutate("createPartyApplicationViewCameraPreference", """
                applicationName: "ontology-explorer", applicationViewName: "EXPLORE", cameraLocked: "true"
                """)).containsEntry("hasSecurityMessages", true);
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
        var activeApplication = application;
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
            var otherExplore = contextApplication + ", applicationViewName: \"EXPLORE\"";
            var vendor = application + ", applicationViewName: \"VENDOR\"";
            var neighborhood = application + ", applicationViewName: \"NEIGHBORHOOD\"";
            succeeded("createApplicationView", explore + ", requiresContext: \"false\"");
            succeeded("createApplicationView", otherExplore + ", requiresContext: \"false\"");
            succeeded("createApplicationView", vendor + ", requiresContext: \"true\", "
                    + "contextComponentVendorName: \"ECHO_THREE\", contextEntityTypeName: \"ComponentVendor\"");
            succeeded("createApplicationView", neighborhood + ", requiresContext: \"true\"");

            assertThat(preference(explore)).isNull();
            assertThat(count(explore)).isZero();
            assertThat(mutate("createPartyApplicationViewCameraPreference", explore + applicationContext + ", " + LOCKED))
                    .containsEntry("hasExecutionErrors", true);
            assertThat(mutate("createPartyApplicationViewCameraPreference", vendor + ", " + LOCKED))
                    .containsEntry("hasExecutionErrors", true);
            assertThat(mutate("createPartyApplicationViewCameraPreference", vendor + applicationContext + ", " + LOCKED))
                    .containsEntry("hasExecutionErrors", true);
            assertThat(mutate("createPartyApplicationViewCameraPreference", explore + ", " + LOCKED.replace("true", "invalid")))
                    .containsEntry("hasValidationErrors", true);

            var idempotencyKey = UUID.randomUUID().toString();
            var create = mutation("createPartyApplicationViewCameraPreference", explore + ", " + LOCKED
                    + ", clientMutationId: \"" + idempotencyKey + "\"");
            var first = executeUsingPost(create, idempotencyKey);
            assertThat(getMap(first, "data.result.commandResult")).containsEntry("hasErrors", false);
            assertThat(getString(first, "data.result.clientMutationId")).isEqualTo(idempotencyKey);
            assertThat(executeUsingPost(create, idempotencyKey)).isEqualTo(first);
            assertThat(mutate("createPartyApplicationViewCameraPreference", explore + ", " + LOCKED))
                    .containsEntry("hasExecutionErrors", true);
            assertThat(preference(explore)).containsEntry("cameraLocked", true);
            assertThat(preference(explore + ", " + partySelector)).isEqualTo(preference(explore));
            assertThat(preference(otherExplore)).isNull();

            succeeded("createPartyApplicationViewCamera", explore + """
                    , targetX: "1", targetY: "2", targetZ: "3", yaw: "4", pitch: "5", zoom: "6", panX: "7", panY: "8"
                    """);
            assertThat(mutate("editPartyApplicationViewCameraPreference", explore + ", cameraLocked: \"invalid\""))
                    .containsEntry("hasValidationErrors", true);
            succeeded("editPartyApplicationViewCameraPreference", explore + ", " + UNLOCKED);
            succeeded("editPartyApplicationViewCameraPreference", explore + ", " + UNLOCKED);
            assertThat(preference(explore)).containsEntry("cameraLocked", false);
            var pose = executeUsingGet("query { partyApplicationViewCamera(" + explore + ") { zoom } }");
            assertThat(getString(pose, "data.partyApplicationViewCamera.zoom")).isEqualTo("6");

            succeeded("createPartyApplicationViewCameraPreference", vendor + vendorContext + ", " + LOCKED);
            succeeded("createPartyApplicationViewCameraPreference", neighborhood + applicationContext + ", " + LOCKED);
            succeeded("createPartyApplicationViewCameraPreference", neighborhood + vendorContext + ", " + UNLOCKED);
            verifyCommandSelectors(applicationName, partyName, getString(entities, "data.componentVendor.id"));
            verifyConcurrentCreation(applicationName, partyName);
            verifyConcurrentContextFlagChange(application);
            verifyPartyDeletion(applicationName, explore);
            assertThat(count(neighborhood)).isEqualTo(2L);
            assertThat(count(vendorContextSelector)).isEqualTo(initialVendorCount + 2);
            assertThat(preference(neighborhood + applicationContext)).containsEntry("cameraLocked", true);
            assertThat(preference(neighborhood + vendorContext)).containsEntry("cameraLocked", false);
            var page = executeUsingGet("""
                    query {
                        partyApplicationViewCameraPreferences(%s, first: 1) {
                            totalCount
                            edges {
                                node { cameraLocked party { partyName } applicationView { applicationViewName } contextEntityInstance { id } }
                            }
                        }
                    }
                    """.formatted(neighborhood));
            assertThat(page).doesNotContainKey("errors");
            assertThat(getLong(page, "data.partyApplicationViewCameraPreferences.totalCount")).isEqualTo(2L);
            assertThat(getList(page, "data.partyApplicationViewCameraPreferences.edges")).hasSize(1);

            var originalVendor = application + ", originalApplicationViewName: \"VENDOR\"";
            assertThat(mutate("editApplicationView", originalVendor + ", requiresContext: \"false\"")).containsEntry("hasExecutionErrors", true);
            succeeded("editApplicationView", originalVendor + ", applicationViewName: \"RENAMED\"");
            var renamedVendor = application + ", applicationViewName: \"RENAMED\"";
            assertThat(preference(renamedVendor + vendorContext)).containsEntry("cameraLocked", true);
            assertThat(mutate("createPartyApplicationViewCameraPreference", renamedVendor + applicationContext + ", " + LOCKED))
                    .containsEntry("hasExecutionErrors", true);
            succeeded("deletePartyApplicationViewCameraPreference", renamedVendor + vendorContext);
            assertThat(preference(renamedVendor + vendorContext)).isNull();
            assertThat(mutate("deletePartyApplicationViewCameraPreference", renamedVendor + vendorContext))
                    .containsEntry("hasExecutionErrors", true);
            succeeded("editApplicationView", application + ", originalApplicationViewName: \"RENAMED\", requiresContext: \"false\"");
            succeeded("createPartyApplicationViewCameraPreference", renamedVendor + ", " + LOCKED);

            succeeded("deleteApplication", contextApplication);
            contextApplicationDeleted = true;
            assertThat(count(neighborhood)).isEqualTo(1L);
            assertThat(preference(neighborhood + vendorContext)).containsEntry("cameraLocked", false);
            succeeded("deleteApplicationView", neighborhood);
            assertThat(count(vendorContextSelector)).isEqualTo(initialVendorCount);
            assertThat(preference(renamedVendor)).containsEntry("cameraLocked", true);
            assertThat(preference(explore)).containsEntry("cameraLocked", false);

            var beforeDelete = count(partySelector);
            var renamedApplicationName = applicationName + "_RENAMED";
            succeeded("editApplication", "originalApplicationName: \"%s\", applicationName: \"%s\""
                    .formatted(applicationName, renamedApplicationName));
            activeApplication = "applicationName: \"%s\"".formatted(renamedApplicationName);
            assertThat(preference(activeApplication + ", applicationViewName: \"EXPLORE\"")).containsEntry("cameraLocked", false);
            assertThat(preference(activeApplication + ", applicationViewName: \"RENAMED\"")).containsEntry("cameraLocked", true);
            succeeded("deleteApplication", activeApplication);
            applicationDeleted = true;
            assertThat(count(partySelector)).isEqualTo(beforeDelete - 2);
        } finally {
            if(!contextApplicationDeleted) {
                mutate("deleteApplication", contextApplication);
            }
            if(!applicationDeleted) {
                mutate("deleteApplication", activeApplication);
            }
        }
    }

    private void verifyPartyDeletion(final String carrierName, final String viewSelector) throws Exception {
        var authenticationService = AuthenticationUtil.getHome();
        var carrierService = CarrierUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var delete = carrierService.getDeleteCarrierForm();
        delete.setCarrierName(carrierName);
        var carrierExists = false;

        try {
            var beforeCreate = count(viewSelector);
            var create = carrierService.getCreateCarrierForm();
            create.setCarrierName(carrierName);
            create.setCarrierTypeName("DEUTSCHE_POST");
            create.setName("Camera preference test carrier");
            create.setIsDefault("false");
            create.setSortOrder("1");
            var result = carrierService.createCarrier(userVisitPK, create);
            assertThat(result.hasErrors()).isFalse();
            carrierExists = true;

            var carrierPreference = viewSelector + ", partyName: \"" + result.getResult().getPartyName() + "\"";
            succeeded("createPartyApplicationViewCameraPreference", carrierPreference + ", " + LOCKED);
            assertThat(preference(carrierPreference)).containsEntry("cameraLocked", true);
            assertThat(count(viewSelector)).isEqualTo(beforeCreate + 1);

            assertThat(carrierService.deleteCarrier(userVisitPK, delete).hasErrors()).isFalse();
            carrierExists = false;
            assertThat(count(viewSelector)).isEqualTo(beforeCreate);
            assertThat(preference(viewSelector)).containsEntry("cameraLocked", false);
        } finally {
            if(carrierExists) {
                carrierService.deleteCarrier(userVisitPK, delete);
            }
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

    private void verifyCommandSelectors(final String applicationName, final String partyName, final String vendorUuid) throws Exception {
        var authenticationService = AuthenticationUtil.getHome();
        var partyService = PartyUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        try {
            var list = partyService.getGetPartyApplicationViewCameraPreferencesForm();
            list.setOptions(Set.of(CoreOptions.EntityInstanceIncludeUuidIfAvailable));
            assertThat(partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            list.setPartyName(partyName);
            var byParty = partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list);
            assertThat(byParty.hasErrors()).isFalse();
            assertThat(byParty.getResult().getParty().getPartyName()).isEqualTo(partyName);

            list.setPartyName(null);
            list.setApplicationName(applicationName);
            assertThat(partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            list.setApplicationViewName("NEIGHBORHOOD");
            list.setLimits(Map.of(PartyApplicationViewCameraPreferenceConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
            var byView = partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list);
            assertThat(byView.hasErrors()).isFalse();
            assertThat(byView.getResult().getApplicationView().getApplicationViewName()).isEqualTo("NEIGHBORHOOD");
            assertThat(byView.getResult().getPartyApplicationViewCameraPreferenceCount()).isEqualTo(2L);
            assertThat(byView.getResult().getPartyApplicationViewCameraPreferences()).hasSize(1);

            list.setApplicationName(null);
            list.setApplicationViewName(null);
            list.setLimits(null);
            list.setUuid(vendorUuid);
            var byUuid = partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list);
            assertThat(byUuid.hasErrors()).isFalse();
            var context = byUuid.getResult().getContextEntityInstance();
            assertThat(context.getUuid()).isEqualTo(vendorUuid);
            list.setEntityRef(context.getEntityRef());
            assertThat(partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            list.setUuid(null);
            var byEntityRef = partyService.getPartyApplicationViewCameraPreferences(userVisitPK, list);
            assertThat(byEntityRef.hasErrors()).isFalse();
            assertThat(byEntityRef.getResult().getContextEntityInstance().getUuid()).isEqualTo(vendorUuid);

            var get = partyService.getGetPartyApplicationViewCameraPreferenceForm();
            get.setPartyName(partyName);
            get.setApplicationName(applicationName);
            get.setApplicationViewName("VENDOR");
            get.setEntityRef(context.getEntityRef());
            var byKey = partyService.getPartyApplicationViewCameraPreference(userVisitPK, get);
            assertThat(byKey.hasErrors()).isFalse();
            assertThat(byKey.getResult().getPartyApplicationViewCameraPreference().getCameraLocked()).isTrue();

            get.setUuid(vendorUuid);
            assertThat(partyService.getPartyApplicationViewCameraPreference(userVisitPK, get)
                    .containsExecutionError(ExecutionErrors.InvalidApplicationViewCameraContext.name())).isTrue();

            get.setEntityRef(null);
            get.setPartyName(null);
            var forUtilityParty = partyService.getPartyApplicationViewCameraPreference(userVisitPK, get);
            assertThat(forUtilityParty.hasErrors()).isFalse();
            assertThat(forUtilityParty.getResult().getPartyApplicationViewCameraPreference()).isNull();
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
                    var form = partyService.getCreatePartyApplicationViewCameraPreferenceForm();
                    form.setPartyName(partyName);
                    form.setApplicationName(applicationName);
                    form.setApplicationViewName("RACE");
                    form.setCameraLocked("true");
                    ready.countDown();
                    assertThat(start.await(10, TimeUnit.SECONDS)).isTrue();

                    var result = partyService.createPartyApplicationViewCameraPreference(userVisitPK, form);
                    if(result.hasErrors()) {
                        assertThat(result.containsExecutionError(ExecutionErrors.DuplicatePartyApplicationViewCameraPreference.name())).isTrue();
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
                return mutate("createPartyApplicationViewCameraPreference", view + ", " + LOCKED);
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
        var result = executeUsingGet("query { partyApplicationViewCameraPreferences(" + selector + ", first: 1) { totalCount } }");
        return getLong(result, "data.partyApplicationViewCameraPreferences.totalCount");
    }

    private Map<String, Object> preference(final String selector) throws Exception {
        var result = executeUsingGet("query { partyApplicationViewCameraPreference(" + selector + ") { cameraLocked } }");
        assertThat(result).doesNotContainKey("errors");
        return getMap(result, "data.partyApplicationViewCameraPreference");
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
                + "}) { clientMutationId commandResult { hasErrors hasSecurityMessages hasExecutionErrors hasValidationErrors } } }";
    }

}
