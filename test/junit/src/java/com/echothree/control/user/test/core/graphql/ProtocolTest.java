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
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.core.server.command.GetProtocolCommand;
import com.echothree.control.user.core.server.command.GetProtocolDescriptionCommand;
import com.echothree.control.user.core.server.command.GetProtocolDescriptionsCommand;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.server.graphql.ProtocolObject;
import com.echothree.model.control.core.server.graphql.ServiceObject;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.GraphQlExecutionContext;
import com.echothree.model.data.core.common.ProtocolDescriptionConstants;
import com.echothree.model.data.core.common.pk.ProtocolPK;
import com.echothree.model.data.core.common.pk.ServicePK;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.value.ProtocolValue;
import com.echothree.model.data.core.server.value.ServiceValue;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.form.BaseForm;
import com.echothree.util.common.message.ExecutionErrors;
import com.echothree.util.common.transfer.Limit;
import com.echothree.util.server.control.GraphQlSecurityCommand;
import com.echothree.util.server.persistence.EntityPermission;
import graphql.GraphQLContext;
import graphql.schema.DataFetchingEnvironmentImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ProtocolTest
        extends GraphQlTestCase {

    @Test
    public void nestedProtocolFieldsUseTheirCommandSecurity() {
        var commands = new ArrayList<Class<?>>();
        var executionContext = new GraphQlExecutionContext(null, null, null, null) {
            @Override
            public <F extends BaseForm> boolean hasAccess(Class<? extends GraphQlSecurityCommand<F>> command) {
                commands.add(command);
                return false;
            }
        };
        var env = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
                .graphQLContext(GraphQLContext.newContext().of(BaseGraphQl.GRAPHQL_EXECUTION_CONTEXT, executionContext).build())
                .build();
        var service = new Service(new ServiceValue(new ServicePK(1L), null, null), EntityPermission.READ_ONLY);
        var protocol = new Protocol(new ProtocolValue(new ProtocolPK(1L), null, null), EntityPermission.READ_ONLY);
        var protocolObject = new ProtocolObject(protocol);

        assertThat(new ServiceObject(service).getProtocol(env)).isNull();
        assertThat(protocolObject.getProtocolDescription(env)).isNull();
        assertThat(protocolObject.getProtocolDescriptions(env).getTotalCount()).isZero();
        assertThat(commands).containsExactly(GetProtocolCommand.class, GetProtocolDescriptionCommand.class,
                GetProtocolDescriptionsCommand.class);
    }

    private void login()
            throws Exception {
        var loginBody = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY", clientMutationId: "1" }) {
                        commandResult {
                            hasErrors
                        }
                    }
                }
                """);

        assertThat(getBoolean(loginBody, "data.employeeLogin.commandResult.hasErrors")).isFalse();
    }

    private Map<String, Object> query(boolean readOnly, String query)
            throws Exception {
        return readOnly ? executeUsingGet(query) : executeUsingPost(query);
    }

    private String createProtocol(UserVisitPK userVisitPK)
            throws Exception {
        var coreService = CoreUtil.getHome();
        var protocolName = "TEST" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        var createForm = coreService.getCreateProtocolForm();
        createForm.setProtocolName(protocolName);
        createForm.setIsDefault("false");
        createForm.setSortOrder("20");
        assertThat(coreService.createProtocol(userVisitPK, createForm).hasErrors()).isFalse();

        return protocolName;
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void protocolQueriesWithoutAuthorization(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    protocol(protocolName: "TCP") { protocolName }
                    protocols { totalCount edges { node { protocolName } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.protocol")).isNull();
        assertThat(getLong(body, "data.protocols.totalCount")).isZero();
        assertThat(getList(body, "data.protocols.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void protocolRequiresExactlyOneIdentifier(boolean readOnly)
            throws Exception {
        login();

        var byName = query(readOnly, """
                query {
                    protocol(protocolName: "TCP") { ...ProtocolFields }
                    contentWebAddressCorsPolicy(contentWebAddressName: "localhost", serviceName: "HTTPS") {
                        service { protocol { ...ProtocolFields } }
                    }
                }
                fragment ProtocolFields on Protocol {
                    protocolName
                    id
                    isDefault
                    sortOrder
                    description
                }
                """);
        assertThat(byName).doesNotContainKey("errors");
        assertThat(getString(byName, "data.protocol.protocolName")).isEqualTo("TCP");
        assertThat(getBoolean(byName, "data.protocol.isDefault")).isTrue();
        assertThat(getInteger(byName, "data.protocol.sortOrder")).isEqualTo(1);
        assertThat(getString(byName, "data.protocol.description")).isEqualTo("TCP");
        assertThat(getMap(byName, "data.contentWebAddressCorsPolicy.service.protocol"))
                .isEqualTo(getMap(byName, "data.protocol"));
        var protocolId = getString(byName, "data.protocol.id");

        var reads = query(readOnly, """
                query {
                    byId: protocol(id: "%1$s") { protocolName }
                    both: protocol(protocolName: "TCP", id: "%1$s") { protocolName }
                    missing: protocol(protocolName: "MISSING2545") { protocolName }
                    invalidName: protocol(protocolName: "bad protocol!") { protocolName }
                    neither: protocol { protocolName }
                    invalidId: protocol(id: "invalid") { protocolName }
                    unknownId: protocol(id: "%2$s") { protocolName }
                }
                """.formatted(protocolId, UUID.randomUUID()));

        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.protocolName")).isEqualTo("TCP");
        assertThat(getMap(reads, "data.both")).isNull();
        assertThat(getMap(reads, "data.missing")).isNull();
        assertThat(getMap(reads, "data.invalidName")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.invalidId")).isNull();
        assertThat(getMap(reads, "data.unknownId")).isNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void protocolsReturnTheSameTotalAcrossPages(boolean readOnly)
            throws Exception {
        login();

        var body = query(readOnly, """
                query {
                    all: protocols { totalCount edges { node { protocolName } } }
                    page: protocols(first: 1) {
                        totalCount
                        edges { cursor node { protocolName } }
                    }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        var totalCount = getLong(body, "data.all.totalCount");
        var allEdges = getList(body, "data.all.edges");
        var firstPageEdges = getList(body, "data.page.edges");
        assertThat(totalCount).isPositive();
        assertThat(allEdges).hasSize(Math.toIntExact(totalCount));
        assertThat(getLong(body, "data.page.totalCount")).isEqualTo(totalCount);
        assertThat(firstPageEdges).hasSize(1);
        assertThat(getString(firstPageEdges.getFirst(), "node.protocolName"))
                .isEqualTo(getString(allEdges.getFirst(), "node.protocolName"));

        var remaining = query(readOnly, """
                query {
                    protocols(after: "%s") { totalCount edges { node { protocolName } } }
                }
                """.formatted(getString(firstPageEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.protocols.totalCount")).isEqualTo(totalCount);
        assertThat(getList(remaining, "data.protocols.edges")).hasSize(Math.toIntExact(totalCount - 1));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void protocolDescriptionQueriesWithoutAuthorization(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    protocolDescription(protocolName: "TCP", languageIsoName: "en") { description }
                    protocolDescriptions(protocolName: "TCP") { totalCount edges { node { description } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.protocolDescription")).isNull();
        assertThat(getLong(body, "data.protocolDescriptions.totalCount")).isZero();
        assertThat(getList(body, "data.protocolDescriptions.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void protocolDescriptionsUseExactLanguagesAndPaginate(boolean readOnly)
            throws Exception {
        login();
        setPreferredLanguage("en");

        var coreService = CoreUtil.getHome();
        var userVisitPK = AuthenticationUtil.getHome().getDataLoaderUserVisit();
        var protocolName = createProtocol(userVisitPK);

        try {
            var empty = query(readOnly, """
                    query {
                        protocol(protocolName: "%1$s") { description protocolDescription { description } }
                        protocolDescriptions(protocolName: "%1$s") { totalCount edges { node { description } } }
                    }
                    """.formatted(protocolName));
            assertThat(empty).doesNotContainKey("errors");
            assertThat(getString(empty, "data.protocol.description")).isEqualTo(protocolName);
            assertThat(getMap(empty, "data.protocol.protocolDescription")).isNull();
            assertThat(getLong(empty, "data.protocolDescriptions.totalCount")).isZero();
            assertThat(getList(empty, "data.protocolDescriptions.edges")).isEmpty();

            var emptyForm = coreService.getGetProtocolDescriptionsForm();
            emptyForm.setProtocolName(protocolName);
            emptyForm.setLimits(Map.of(ProtocolDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var emptyList = coreService.getProtocolDescriptions(userVisitPK, emptyForm);
            assertThat(emptyList.hasErrors()).isFalse();
            var emptyResult = emptyList.getExecutionResult().getResult();
            assertThat(emptyResult.getProtocol().getProtocolName()).isEqualTo(protocolName);
            assertThat(emptyResult.getProtocolDescriptions()).isEmpty();
            assertThat(emptyResult.getProtocolDescriptionCount()).isZero();

            for(var languageIsoName : List.of("en", "fr", "de")) {
                var descriptionForm = coreService.getCreateProtocolDescriptionForm();
                descriptionForm.setProtocolName(protocolName);
                descriptionForm.setLanguageIsoName(languageIsoName);
                descriptionForm.setDescription("Test " + languageIsoName);
                assertThat(coreService.createProtocolDescription(userVisitPK, descriptionForm).hasErrors()).isFalse();
            }

            var expireForm = coreService.getDeleteProtocolDescriptionForm();
            expireForm.setProtocolName(protocolName);
            expireForm.setLanguageIsoName("de");
            assertThat(coreService.deleteProtocolDescription(userVisitPK, expireForm).hasErrors()).isFalse();

            var exactForm = coreService.getGetProtocolDescriptionForm();
            exactForm.setProtocolName(protocolName);
            exactForm.setLanguageIsoName("fr");
            var exact = coreService.getProtocolDescription(userVisitPK, exactForm);
            assertThat(exact.hasErrors()).isFalse();
            assertThat(exact.getExecutionResult().getResult().getProtocolDescription().getDescription()).isEqualTo("Test fr");

            var listForm = coreService.getGetProtocolDescriptionsForm();
            listForm.setProtocolName(protocolName);
            var list = coreService.getProtocolDescriptions(userVisitPK, listForm);
            assertThat(list.hasErrors()).isFalse();
            var result = list.getExecutionResult().getResult();
            assertThat(result.getProtocol().getProtocolName()).isEqualTo(protocolName);
            assertThat(result.getProtocolDescriptions()).hasSize(2);

            listForm.setLimits(Map.of(ProtocolDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var limited = coreService.getProtocolDescriptions(userVisitPK, listForm);
            assertThat(limited.hasErrors()).isFalse();
            var limitedResult = limited.getExecutionResult().getResult();
            assertThat(limitedResult.getProtocol().getProtocolName()).isEqualTo(protocolName);
            assertThat(limitedResult.getProtocolDescriptions()).hasSize(1);
            assertThat(limitedResult.getProtocolDescriptionCount()).isEqualTo(2L);

            var languageForm = coreService.getGetProtocolDescriptionsForm();
            languageForm.setLanguageIsoName("fr");
            var languageList = coreService.getProtocolDescriptions(userVisitPK, languageForm);
            assertThat(languageList.hasErrors()).isFalse();
            var languageResult = languageList.getExecutionResult().getResult();
            assertThat(languageResult.getLanguage().getLanguageIsoName()).isEqualTo("fr");
            assertThat(languageResult.getProtocolDescriptions()).anySatisfy(description ->
                    assertThat(description.getProtocol().getProtocolName()).isEqualTo(protocolName));

            var defaultLanguageForm = coreService.getGetProtocolDescriptionsForm();
            defaultLanguageForm.setLanguageIsoName("en");
            var fullLanguagePage = coreService.getProtocolDescriptions(userVisitPK, defaultLanguageForm);
            assertThat(fullLanguagePage.hasErrors()).isFalse();
            var descriptions = fullLanguagePage.getExecutionResult().getResult().getProtocolDescriptions();
            assertThat(descriptions).extracting(description -> description.getProtocol().getProtocolName())
                    .contains("TCP", "UDP", protocolName);
            defaultLanguageForm.setLimits(Map.of(ProtocolDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var limitedLanguagePage = coreService.getProtocolDescriptions(userVisitPK, defaultLanguageForm);
            assertThat(limitedLanguagePage.hasErrors()).isFalse();
            var limitedLanguageResult = limitedLanguagePage.getExecutionResult().getResult();
            assertThat(limitedLanguageResult.getLanguage().getLanguageIsoName()).isEqualTo("en");
            assertThat(limitedLanguageResult.getProtocolDescriptionCount()).isEqualTo(descriptions.size());
            assertThat(limitedLanguageResult.getProtocolDescriptions()).hasSize(1);

            var body = query(readOnly, """
                    query {
                        exact: protocolDescription(protocolName: "%1$s", languageIsoName: "fr") {
                            description language { languageIsoName } protocol { protocolName }
                        }
                        missing: protocolDescription(protocolName: "%1$s", languageIsoName: "de") { description }
                        protocol(protocolName: "%1$s") {
                            description protocolDescription { description }
                            protocolDescriptions(first: 1) { totalCount edges { cursor node { description } } }
                        }
                        byProtocol: protocolDescriptions(protocolName: "%1$s", first: 1) {
                            totalCount edges { cursor node { description } }
                        }
                        byLanguage: protocolDescriptions(languageIsoName: "fr") {
                            totalCount edges { node { protocol { protocolName } } }
                        }
                        both: protocolDescriptions(protocolName: "%1$s", languageIsoName: "en") { totalCount }
                        neither: protocolDescriptions { totalCount }
                    }
                    """.formatted(protocolName));

            assertThat(body).doesNotContainKey("errors");
            assertThat(getString(body, "data.exact.protocol.protocolName")).isEqualTo(protocolName);
            assertThat(getString(body, "data.exact.language.languageIsoName")).isEqualTo("fr");
            assertThat(getString(body, "data.exact.description")).isEqualTo("Test fr");
            assertThat(getMap(body, "data.missing")).isNull();
            assertThat(getString(body, "data.protocol.description")).isEqualTo("Test en");
            assertThat(getString(body, "data.protocol.protocolDescription.description")).isEqualTo("Test en");
            assertThat(getLong(body, "data.protocol.protocolDescriptions.totalCount")).isEqualTo(2);
            assertThat(getLong(body, "data.byProtocol.totalCount")).isEqualTo(2);
            var firstPage = getList(body, "data.byProtocol.edges");
            assertThat(firstPage).hasSize(1);
            assertThat(getList(body, "data.protocol.protocolDescriptions.edges")).isEqualTo(firstPage);
            var languageEdges = getList(body, "data.byLanguage.edges");
            assertThat(languageEdges).hasSize(getInteger(body, "data.byLanguage.totalCount"));
            var protocolNames = new ArrayList<String>(languageEdges.size());
            for(var edge : languageEdges) {
                protocolNames.add(getString(edge, "node.protocol.protocolName"));
            }
            assertThat(protocolNames).contains(protocolName);
            assertThat(getLong(body, "data.both.totalCount")).isZero();
            assertThat(getLong(body, "data.neither.totalCount")).isZero();

            var remaining = query(readOnly, """
                    query {
                        protocolDescriptions(protocolName: "%s", after: "%s") {
                            totalCount edges { node { description } }
                        }
                    }
                    """.formatted(protocolName, getString(firstPage.getFirst(), "cursor")));
            assertThat(remaining).doesNotContainKey("errors");
            assertThat(getLong(remaining, "data.protocolDescriptions.totalCount")).isEqualTo(2);
            var secondPage = getList(remaining, "data.protocolDescriptions.edges");
            assertThat(secondPage).hasSize(1);
            assertThat(List.of(getString(firstPage.getFirst(), "node.description"),
                    getString(secondPage.getFirst(), "node.description"))).containsExactlyInAnyOrder("Test en", "Test fr");
        } finally {
            var deleteForm = coreService.getDeleteProtocolForm();
            deleteForm.setProtocolName(protocolName);
            try {
                assertThat(coreService.deleteProtocol(userVisitPK, deleteForm).hasErrors()).isFalse();
            } finally {
                AuthenticationUtil.getHome().invalidateUserVisit(userVisitPK);
            }
        }
    }

    @Test
    public void setDefaultProtocolRequiresOneUniversalIdentifier()
            throws Exception {
        login();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        String originalDefaultName = null;
        String protocolName = null;
        try {
            var protocols = coreService.getProtocols(userVisitPK, coreService.getGetProtocolsForm());
            assertThat(protocols.hasErrors()).isFalse();
            var defaultProtocol = protocols.getExecutionResult().getResult().getProtocols().stream()
                    .filter(protocol -> protocol.getIsDefault())
                    .findFirst().orElseThrow();
            originalDefaultName = defaultProtocol.getProtocolName();
            protocolName = createProtocol(userVisitPK);
            var getForm = coreService.getGetProtocolForm();
            getForm.setProtocolName(protocolName);
            var created = coreService.getProtocol(userVisitPK, getForm);
            assertThat(created.hasErrors()).isFalse();
            var entityRef = created.getExecutionResult().getResult().getProtocol().getEntityInstance().getEntityRef();
            var protocolId = getString(executeUsingPost("""
                    query { protocol(protocolName: "%s") { id } }
                    """.formatted(protocolName)), "data.protocol.id");
            assertThat(protocolId).isNotBlank();

            var form = coreService.getSetDefaultProtocolForm();
            assertThat(coreService.setDefaultProtocol(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            form.setProtocolName(protocolName);
            form.setUuid(protocolId);
            assertThat(coreService.setDefaultProtocol(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            var identifiers = Map.of("ProtocolName", protocolName, "EntityRef", entityRef, "Uuid", protocolId);
            for(var identifier : identifiers.entrySet()) {
                var restoreForm = coreService.getSetDefaultProtocolForm();
                restoreForm.setProtocolName(originalDefaultName);
                assertThat(coreService.setDefaultProtocol(userVisitPK, restoreForm).hasErrors()).isFalse();

                var setDefaultForm = coreService.getSetDefaultProtocolForm();
                setDefaultForm.set(identifier.getKey(), identifier.getValue());
                assertThat(coreService.setDefaultProtocol(userVisitPK, setDefaultForm).hasErrors())
                        .as(identifier.getKey()).isFalse();
                var changed = coreService.getProtocol(userVisitPK, getForm);
                assertThat(changed.hasErrors()).isFalse();
                assertThat(changed.getExecutionResult().getResult().getProtocol().getIsDefault()).isTrue();
            }
        } finally {
            try {
                if(protocolName != null) {
                    var restoreForm = coreService.getSetDefaultProtocolForm();
                    restoreForm.setProtocolName(originalDefaultName);
                    assertThat(coreService.setDefaultProtocol(userVisitPK, restoreForm).hasErrors()).isFalse();

                    var deleteForm = coreService.getDeleteProtocolForm();
                    deleteForm.setProtocolName(protocolName);
                    assertThat(coreService.deleteProtocol(userVisitPK, deleteForm).hasErrors()).isFalse();
                }
            } finally {
                authenticationService.invalidateUserVisit(userVisitPK);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ProtocolName", "EntityRef", "Uuid"})
    public void editAndDeleteProtocolByUniversalIdentifier(String identifier)
            throws Exception {
        login();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var protocolName = createProtocol(userVisitPK);
        var getForm = coreService.getGetProtocolForm();
        getForm.setProtocolName(protocolName);
        var deleted = false;

        try {
            var found = coreService.getProtocol(userVisitPK, getForm);
            assertThat(found.hasErrors()).isFalse();
            var protocol = found.getExecutionResult().getResult().getProtocol();
            var identifierValue = switch(identifier) {
                case "ProtocolName" -> protocolName;
                case "EntityRef" -> protocol.getEntityInstance().getEntityRef();
                case "Uuid" -> getString(executeUsingPost("""
                        query { protocol(protocolName: "%s") { id } }
                        """.formatted(protocolName)), "data.protocol.id");
                default -> throw new IllegalArgumentException(identifier);
            };
            assertThat(identifierValue).isNotBlank();

            var spec = coreService.getProtocolUniversalSpec();
            spec.set(identifier, identifierValue);
            var editForm = coreService.getEditProtocolForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            assertThat(coreService.editProtocol(userVisitPK, editForm).hasErrors()).isFalse();
            editForm.setEditMode(EditMode.ABANDON);
            assertThat(coreService.editProtocol(userVisitPK, editForm).hasErrors()).isFalse();

            editForm.setEditMode(EditMode.LOCK);
            var locked = coreService.editProtocol(userVisitPK, editForm);
            assertThat(locked.hasErrors()).isFalse();
            var result = locked.getExecutionResult().getResult();
            assertThat(result.getProtocol().getProtocolName()).isEqualTo(protocolName);
            var edit = result.getEdit();
            edit.setSortOrder("25");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(coreService.editProtocol(userVisitPK, editForm).hasErrors()).isFalse();

            var updated = coreService.getProtocol(userVisitPK, getForm);
            assertThat(updated.hasErrors()).isFalse();
            assertThat(updated.getExecutionResult().getResult().getProtocol().getSortOrder()).isEqualTo(25);

            var deleteForm = coreService.getDeleteProtocolForm();
            deleteForm.set(identifier, identifierValue);
            assertThat(coreService.deleteProtocol(userVisitPK, deleteForm).hasErrors()).isFalse();
            deleted = true;
            assertThat(coreService.getProtocol(userVisitPK, getForm).containsExecutionError(ExecutionErrors.UnknownProtocolName.name())).isTrue();
        } finally {
            if(!deleted) {
                var cleanupForm = coreService.getDeleteProtocolForm();
                cleanupForm.setProtocolName(protocolName);
                coreService.deleteProtocol(userVisitPK, cleanupForm);
            }
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

}
