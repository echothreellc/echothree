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
import com.echothree.model.data.party.common.PartyEntityInstancePositionConstants;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class PartyEntityInstancePositionTest
        extends GraphQlTestCase {

    @Test
    public void positionsFollowTheApplicationAndPartyAndCanBeEditedAndDeleted()
            throws Exception {
        var login = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(login, "data.employeeLogin.commandResult.hasErrors")).isFalse();

        var entities = executeUsingGet("""
                query {
                    componentVendor(componentVendorName: "ECHO_THREE") { id }
                    entityType(componentVendorName: "ECHO_THREE", entityTypeName: "Item") { id }
                    entityAttribute(componentVendorName: "ECHO_THREE", entityTypeName: "Item", entityAttributeName: "EXAMPLE_NAME") { id }
                    linkType(linkTypeName: "PART_OF") { id }
                    userSession { party { partyName } }
                }
                """);
        var partyName = getString(entities, "data.userSession.party.partyName");
        var componentVendorId = getString(entities, "data.componentVendor.id");
        var entityTypeId = getString(entities, "data.entityType.id");
        var entityAttributeId = getString(entities, "data.entityAttribute.id");
        var linkTypeId = getString(entities, "data.linkType.id");
        assertThat(componentVendorId).isNotBlank();
        assertThat(entityTypeId).isNotBlank();
        assertThat(entityAttributeId).isNotBlank();
        assertThat(linkTypeId).isNotBlank();

        var applicationName = "TEST_POSITION_" + UUID.randomUUID().toString().substring(0, 8);
        var otherApplicationName = applicationName + "_OTHER";
        try {
            var applications = executeUsingPost("""
                    mutation {
                        first: createApplication(input: { applicationName: "%s", isDefault: "false", sortOrder: "1" }) {
                            commandResult { hasErrors }
                        }
                        second: createApplication(input: { applicationName: "%s", isDefault: "false", sortOrder: "2" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName, otherApplicationName));
            assertThat(getBoolean(applications, "data.first.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(applications, "data.second.commandResult.hasErrors")).isFalse();
            assertThat(getList(getPositions("applicationName", applicationName), "data.partyEntityInstancePositions.edges")).isEmpty();

            var createMutation = positionMutation("create", applicationName, componentVendorId,
                    "-9223372036854775808", "9223372036854775807", "-123456");
            var idempotencyKey = UUID.randomUUID().toString();
            var create = executeUsingPost(createMutation, idempotencyKey);
            assertThat(create).doesNotContainKey("errors");
            assertThat(getBoolean(create, "data.position.commandResult.hasErrors")).isFalse();
            assertThat(getString(create, "data.position.clientMutationId")).isEqualTo("position");
            assertThat(executeUsingPost(createMutation, idempotencyKey)).isEqualTo(create);
            var partial = getList(getPositions("applicationName", applicationName), "data.partyEntityInstancePositions.edges");
            assertThat(partial).hasSize(1);
            var node = partial.getFirst();
            assertThat(getString(node, "node.party.partyName")).isEqualTo(partyName);
            assertThat(getString(node, "node.application.applicationName")).isEqualTo(applicationName);
            assertThat(getString(node, "node.entityInstance.id")).isEqualTo(componentVendorId);
            assertThat(getMap(node, "node"))
                    .containsEntry("x", "-9223372036854775808")
                    .containsEntry("y", "9223372036854775807")
                    .containsEntry("z", "-123456");
            assertThat(getList(getPositions("applicationName", otherApplicationName), "data.partyEntityInstancePositions.edges")).isEmpty();
            assertThat(getList(getPositions("entityInstanceId", componentVendorId), "data.partyEntityInstancePositions.edges")).isNotEmpty();
            assertThat(getList(getPositions("partyName", partyName), "data.partyEntityInstancePositions.edges")).isNotEmpty();
            assertThat(getList(getPositions("entityInstanceId", "malformed"), "data.partyEntityInstancePositions.edges")).isEmpty();
            assertThat(getList(getPositions("entityInstanceId", UUID.randomUUID().toString()), "data.partyEntityInstancePositions.edges"))
                    .isEmpty();

            var exact = executeUsingGet("""
                    query {
                        named: partyEntityInstancePosition(partyName: "%1$s", applicationName: "%2$s", entityInstanceId: "%3$s") {
                            ...Position
                        }
                        current: partyEntityInstancePosition(applicationName: "%2$s", entityInstanceId: "%3$s") {
                            ...Position
                        }
                    }
                    fragment Position on PartyEntityInstancePosition {
                        party { partyName }
                        application { applicationName }
                        entityInstance { id }
                        x y z
                    }
                    """.formatted(partyName, applicationName, componentVendorId));
            assertThat(getMap(exact, "data.named")).isEqualTo(getMap(partial.getFirst(), "node"));
            assertThat(getMap(exact, "data.current")).isEqualTo(getMap(exact, "data.named"));

            var currentPositions = executeUsingGet("""
                    query {
                        entityInstance(id: "%s") {
                            saved: partyEntityInstancePosition(applicationName: "%s") { x y z }
                            missing: partyEntityInstancePosition(applicationName: "%s") { x y z }
                        }
                    }
                    """.formatted(componentVendorId, applicationName, otherApplicationName));
            assertThat(getMap(currentPositions, "data.entityInstance.saved"))
                    .containsEntry("x", "-9223372036854775808")
                    .containsEntry("y", "9223372036854775807")
                    .containsEntry("z", "-123456");
            assertThat(getMap(currentPositions, "data.entityInstance.missing")).isNull();

            var relatedPositions = executeUsingGet("""
                    query {
                        partyEntityInstancePosition(applicationName: "%s", entityInstanceId: "%s") {
                            party { partyEntityInstancePositions(first: 1) { totalCount } }
                            application { partyEntityInstancePositions(first: 1) { totalCount edges { node { x } } } }
                            entityInstance { partyEntityInstancePositions(first: 1) { totalCount } }
                        }
                    }
                    """.formatted(applicationName, componentVendorId));
            var positionPath = "data.partyEntityInstancePosition.";
            assertThat(getLong(relatedPositions, positionPath + "party.partyEntityInstancePositions.totalCount")).isPositive();
            assertThat(getLong(relatedPositions, positionPath + "application.partyEntityInstancePositions.totalCount")).isEqualTo(1L);
            assertThat(getLong(relatedPositions, positionPath + "entityInstance.partyEntityInstancePositions.totalCount")).isPositive();
            var relatedEdges = getList(relatedPositions, positionPath + "application.partyEntityInstancePositions.edges");
            assertThat(relatedEdges).hasSize(1);
            assertThat(getString(relatedEdges.getFirst(), "node.x")).isEqualTo("-9223372036854775808");

            verifyPositionCommands(partyName, applicationName, componentVendorId, entityAttributeId);

            var duplicate = changePosition("create", applicationName, componentVendorId, "1", "2", "3");
            assertThat(getBoolean(duplicate, "data.position.commandResult.hasExecutionErrors")).isTrue();

            for(var invalid : new String[] {"9223372036854775808", "-9223372036854775809", "1.5"}) {
                var rejected = changePosition("edit", applicationName, componentVendorId, invalid, "2", "3");
                assertThat(getBoolean(rejected, "data.position.commandResult.hasValidationErrors")).isTrue();
            }
            assertThat(getList(getPositions("applicationName", applicationName), "data.partyEntityInstancePositions.edges")).isEqualTo(partial);

            for(var attempt = 0; attempt < 2; attempt++) {
                var edited = changePosition("edit", applicationName, componentVendorId, "1", "2", "3");
                assertThat(getBoolean(edited, "data.position.commandResult.hasErrors")).isFalse();
            }

            var editedX = executeUsingPost("""
                    mutation {
                        editPartyEntityInstancePosition(input: { applicationName: "%s", entityInstanceId: "%s", x: "7" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName, componentVendorId));
            assertThat(getBoolean(editedX, "data.editPartyEntityInstancePosition.commandResult.hasErrors")).isFalse();

            var stored = getList(getPositions("applicationName", applicationName), "data.partyEntityInstancePositions.edges");
            assertThat(stored).hasSize(1);
            assertThat(getMap(stored.getFirst(), "node")).containsEntry("x", "7").containsEntry("y", "2").containsEntry("z", "3");

            var deleted = executeUsingPost("""
                    mutation {
                        deletePartyEntityInstancePosition(input: { applicationName: "%s", entityInstanceId: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(applicationName, componentVendorId));
            assertThat(getBoolean(deleted, "data.deletePartyEntityInstancePosition.commandResult.hasErrors")).isFalse();
            assertThat(getList(getPositions("applicationName", applicationName), "data.partyEntityInstancePositions.edges")).isEmpty();
        } finally {
            executeUsingPost("""
                    mutation {
                        first: deleteApplication(input: { applicationName: "%s" }) { commandResult { hasErrors } }
                        second: deleteApplication(input: { applicationName: "%s" }) { commandResult { hasErrors } }
                    }
                    """.formatted(applicationName, otherApplicationName));
        }
    }

    private void verifyPositionCommands(final String partyName, final String applicationName, final String componentVendorId,
            final String entityAttributeId) throws Exception {
        var authenticationService = AuthenticationUtil.getHome();
        var otherVisit = authenticationService.getDataLoaderUserVisit();
        try {
            var partyService = PartyUtil.getHome();
            var listForm = partyService.getGetPartyEntityInstancePositionsForm();
            listForm.setOptions(Set.of(CoreOptions.EntityInstanceIncludeUuidIfAvailable));

            var missingFilter = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(missingFilter.containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            listForm.setPartyName(partyName);
            var byParty = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(byParty.hasErrors()).isFalse();
            assertThat(byParty.getResult().getParty().getPartyName()).isEqualTo(partyName);
            assertThat(byParty.getResult().getApplication()).isNull();
            assertThat(byParty.getResult().getEntityInstance()).isNull();
            assertThat(byParty.getResult().getPartyEntityInstancePositions())
                    .anyMatch(position -> componentVendorId.equals(position.getEntityInstance().getUuid()));

            listForm.setApplicationName(applicationName);
            var multipleFilters = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(multipleFilters.containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            listForm.setPartyName(null);
            listForm.setLimits(Map.of(PartyEntityInstancePositionConstants.ENTITY_TYPE_NAME, new Limit("1", "1")));
            var byApplication = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(byApplication.hasErrors()).isFalse();
            assertThat(byApplication.getResult().getApplication().getApplicationName()).isEqualTo(applicationName);
            assertThat(byApplication.getResult().getParty()).isNull();
            assertThat(byApplication.getResult().getEntityInstance()).isNull();
            assertThat(byApplication.getResult().getPartyEntityInstancePositionCount()).isEqualTo(1L);
            assertThat(byApplication.getResult().getPartyEntityInstancePositions()).isEmpty();

            listForm.setApplicationName(null);
            listForm.setLimits(null);
            listForm.setUuid(componentVendorId);
            var byEntityInstance = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(byEntityInstance.hasErrors()).isFalse();
            assertThat(byEntityInstance.getResult().getEntityInstance().getUuid()).isEqualTo(componentVendorId);
            assertThat(byEntityInstance.getResult().getParty()).isNull();
            assertThat(byEntityInstance.getResult().getApplication()).isNull();
            assertThat(byEntityInstance.getResult().getPartyEntityInstancePositions()).isNotEmpty();

            listForm.setEntityRef(byEntityInstance.getResult().getEntityInstance().getEntityRef());
            var bothEntityIdentifiers = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(bothEntityIdentifiers.containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            listForm.setUuid(null);
            var byEntityRef = partyService.getPartyEntityInstancePositions(otherVisit, listForm);
            assertThat(byEntityRef.hasErrors()).isFalse();
            assertThat(byEntityRef.getResult().getEntityInstance().getUuid()).isEqualTo(componentVendorId);
            assertThat(byEntityRef.getResult().getPartyEntityInstancePositions()).isNotEmpty();

            var getForm = partyService.getGetPartyEntityInstancePositionForm();
            getForm.setOptions(Set.of(CoreOptions.EntityInstanceIncludeUuidIfAvailable));
            getForm.setPartyName(partyName);
            getForm.setApplicationName(applicationName);
            getForm.setEntityRef(byEntityRef.getResult().getEntityInstance().getEntityRef());
            var positionByKey = partyService.getPartyEntityInstancePosition(otherVisit, getForm);
            assertThat(positionByKey.hasErrors()).isFalse();
            var position = positionByKey.getResult().getPartyEntityInstancePosition();
            assertThat(position.getParty().getPartyName()).isEqualTo(partyName);
            assertThat(position.getApplication().getApplicationName()).isEqualTo(applicationName);
            assertThat(position.getEntityInstance().getUuid()).isEqualTo(componentVendorId);
            assertThat(position.getX()).isEqualTo(Long.MIN_VALUE);
            assertThat(position.getY()).isEqualTo(Long.MAX_VALUE);
            assertThat(position.getZ()).isEqualTo(-123456L);

            var deleteForm = partyService.getDeletePartyEntityInstancePositionForm();
            deleteForm.setApplicationName(applicationName);
            deleteForm.setEntityRef(byEntityRef.getResult().getEntityInstance().getEntityRef());
            var deletedByOtherParty = partyService.deletePartyEntityInstancePosition(otherVisit, deleteForm);
            assertThat(deletedByOtherParty.containsExecutionError(ExecutionErrors.UnknownPartyEntityInstancePosition.name())).isTrue();

            var createForm = partyService.getCreatePartyEntityInstancePositionForm();
            createForm.setPartyName(partyName);
            createForm.setApplicationName(applicationName);
            createForm.setUuid(entityAttributeId);
            createForm.setX("1");
            createForm.setY("2");
            createForm.setZ("3");
            assertThat(partyService.createPartyEntityInstancePosition(otherVisit, createForm).hasErrors()).isFalse();

            var spec = partyService.getPartyEntityInstancePositionSpec();
            spec.setPartyName(partyName);
            spec.setApplicationName(applicationName);
            spec.setUuid(entityAttributeId);

            var editForm = partyService.getEditPartyEntityInstancePositionForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            var locked = partyService.editPartyEntityInstancePosition(otherVisit, editForm);
            assertThat(locked.hasErrors()).isFalse();

            var edit = locked.getResult().getEdit();
            edit.setX("4");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(partyService.editPartyEntityInstancePosition(otherVisit, editForm).hasErrors()).isFalse();

            getForm.setEntityRef(null);
            getForm.setUuid(entityAttributeId);
            var editedForParty = partyService.getPartyEntityInstancePosition(otherVisit, getForm);
            assertThat(editedForParty.hasErrors()).isFalse();
            assertThat(editedForParty.getResult().getPartyEntityInstancePosition().getX()).isEqualTo(4L);

            deleteForm.setPartyName(partyName);
            deleteForm.setEntityRef(null);
            deleteForm.setUuid(entityAttributeId);
            assertThat(partyService.deletePartyEntityInstancePosition(otherVisit, deleteForm).hasErrors()).isFalse();
        } finally {
            authenticationService.invalidateUserVisit(otherVisit);
        }
    }

    private Map<String, Object> getPositions(final String argument, final String value)
            throws Exception {
        return executeUsingGet("""
                query {
                    partyEntityInstancePositions(%s: "%s") {
                        totalCount
                        edges {
                            node {
                                party { partyName }
                                application { applicationName }
                                entityInstance { id }
                                x y z
                            }
                        }
                    }
                }
                """.formatted(argument, value));
    }

    private Map<String, Object> changePosition(final String action, final String applicationName,
            final String entityInstanceId, final String x, final String y, final String z)
            throws Exception {
        return executeUsingPost(positionMutation(action, applicationName, entityInstanceId, x, y, z));
    }

    private String positionMutation(final String action, final String applicationName,
            final String entityInstanceId, final String x, final String y, final String z) {
        return """
                mutation {
                    position: %sPartyEntityInstancePosition(input: {
                        applicationName: "%s", entityInstanceId: "%s", x: "%s", y: "%s", z: "%s", clientMutationId: "position"
                    }) {
                        clientMutationId
                        commandResult { hasErrors hasExecutionErrors hasValidationErrors }
                    }
                }
                """.formatted(action, applicationName, entityInstanceId, x, y, z);
    }

}
