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
import com.echothree.control.user.core.server.command.GetServiceCommand;
import com.echothree.control.user.core.server.command.GetServiceDescriptionCommand;
import com.echothree.control.user.core.server.command.GetServiceDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetServicesCommand;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.control.core.server.graphql.ProtocolObject;
import com.echothree.model.control.core.server.graphql.ServiceObject;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.control.graphql.server.util.GraphQlExecutionContext;
import com.echothree.model.data.core.common.ServiceConstants;
import com.echothree.model.data.core.common.ServiceDescriptionConstants;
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

public class ServiceTest
        extends GraphQlTestCase {

    @Test
    public void nestedServiceFieldsUseTheirCommandSecurity() {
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
        var serviceObject = new ServiceObject(service);

        var protocol = new Protocol(new ProtocolValue(new ProtocolPK(1L), null, null), EntityPermission.READ_ONLY);
        assertThat(serviceObject.getProtocol(env)).isNull();
        assertThat(new ProtocolObject(protocol).getServices(env).getTotalCount()).isZero();
        assertThat(serviceObject.getServiceDescription(env)).isNull();
        assertThat(serviceObject.getServiceDescriptions(env).getTotalCount()).isZero();
        assertThat(commands).containsExactly(GetProtocolCommand.class, GetServicesCommand.class, GetServiceDescriptionCommand.class,
                GetServiceDescriptionsCommand.class);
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

    private String createService(UserVisitPK userVisitPK)
            throws Exception {
        var coreService = CoreUtil.getHome();
        var serviceName = "TEST" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        var createForm = coreService.getCreateServiceForm();
        createForm.setServiceName(serviceName);
        createForm.setPort("12345");
        createForm.setProtocolName("TCP");
        createForm.setIsDefault("false");
        createForm.setSortOrder("20");
        assertThat(coreService.createService(userVisitPK, createForm).hasErrors()).isFalse();

        return serviceName;
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serviceQueriesWithoutAuthorization(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    service(serviceName: "HTTPS") { serviceName }
                    services { totalCount edges { node { serviceName } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.service")).isNull();
        assertThat(getLong(body, "data.services.totalCount")).isZero();
        assertThat(getList(body, "data.services.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serviceRequiresExactlyOneIdentifier(boolean readOnly)
            throws Exception {
        login();
        setPreferredLanguage("en");

        var byName = query(readOnly, """
                query {
                    service(serviceName: "HTTPS") { ...ServiceFields }
                    contentWebAddressCorsPolicy(contentWebAddressName: "localhost", serviceName: "HTTPS") {
                        service { ...ServiceFields }
                    }
                }
                fragment ServiceFields on Service {
                    serviceName
                    port
                    protocol { id protocolName }
                    id
                    isDefault
                    sortOrder
                    description
                }
                """);
        assertThat(byName).doesNotContainKey("errors");
        assertThat(getString(byName, "data.service.serviceName")).isEqualTo("HTTPS");
        assertThat(getObject(byName, "data.service.isDefault")).isInstanceOf(Boolean.class);
        assertThat(getInteger(byName, "data.service.sortOrder")).isEqualTo(1);
        assertThat(getInteger(byName, "data.service.port")).isEqualTo(443);
        assertThat(getString(byName, "data.service.protocol.protocolName")).isEqualTo("TCP");
        assertThat(getString(byName, "data.service.description")).isEqualTo("Hypertext Transfer Protocol Secure");
        assertThat(getMap(byName, "data.contentWebAddressCorsPolicy.service"))
                .isEqualTo(getMap(byName, "data.service"));
        var serviceId = getString(byName, "data.service.id");
        var protocolId = getString(byName, "data.service.protocol.id");

        var reads = query(readOnly, """
                query {
                    byId: service(id: "%1$s") { serviceName }
                    both: service(serviceName: "HTTPS", id: "%1$s") { serviceName }
                    missing: service(serviceName: "MISSING2546") { serviceName }
                    invalidName: service(serviceName: "bad service!") { serviceName }
                    neither: service { serviceName }
                    invalidId: service(id: "invalid") { serviceName }
                    unknownId: service(id: "%2$s") { serviceName }
                    wrongType: service(id: "%3$s") { serviceName }
                }
                """.formatted(serviceId, UUID.randomUUID(), protocolId));

        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.serviceName")).isEqualTo("HTTPS");
        assertThat(getMap(reads, "data.both")).isNull();
        assertThat(getMap(reads, "data.missing")).isNull();
        assertThat(getMap(reads, "data.invalidName")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.invalidId")).isNull();
        assertThat(getMap(reads, "data.unknownId")).isNull();
        assertThat(getMap(reads, "data.wrongType")).isNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void servicesReturnTheSameTotalAcrossPages(boolean readOnly)
            throws Exception {
        login();

        var body = query(readOnly, """
                query {
                    all: services { totalCount edges { node { serviceName } } }
                    page: services(first: 1) {
                        totalCount
                        edges { cursor node { serviceName } }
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
        assertThat(getString(firstPageEdges.getFirst(), "node.serviceName"))
                .isEqualTo(getString(allEdges.getFirst(), "node.serviceName"));

        var remaining = query(readOnly, """
                query {
                    services(after: "%s") { totalCount edges { node { serviceName } } }
                }
                """.formatted(getString(firstPageEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.services.totalCount")).isEqualTo(totalCount);
        assertThat(getList(remaining, "data.services.edges")).hasSize(Math.toIntExact(totalCount - 1));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serviceDescriptionQueriesWithoutAuthorization(boolean readOnly)
            throws Exception {
        var body = query(readOnly, """
                query {
                    serviceDescription(serviceName: "HTTPS", languageIsoName: "en") { description }
                    serviceDescriptions(serviceName: "HTTPS") { totalCount edges { node { description } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.serviceDescription")).isNull();
        assertThat(getLong(body, "data.serviceDescriptions.totalCount")).isZero();
        assertThat(getList(body, "data.serviceDescriptions.edges")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void serviceDescriptionsUseExactLanguagesAndPaginate(boolean readOnly)
            throws Exception {
        login();
        setPreferredLanguage("de");

        var coreService = CoreUtil.getHome();
        var userVisitPK = AuthenticationUtil.getHome().getDataLoaderUserVisit();
        var serviceName = createService(userVisitPK);

        try {
            var empty = query(readOnly, """
                    query {
                        service(serviceName: "%1$s") { description serviceDescription { description } }
                        serviceDescriptions(serviceName: "%1$s") { totalCount edges { node { description } } }
                    }
                    """.formatted(serviceName));
            assertThat(empty).doesNotContainKey("errors");
            assertThat(getString(empty, "data.service.description")).isEqualTo(serviceName);
            assertThat(getMap(empty, "data.service.serviceDescription")).isNull();
            assertThat(getLong(empty, "data.serviceDescriptions.totalCount")).isZero();
            assertThat(getList(empty, "data.serviceDescriptions.edges")).isEmpty();

            var emptyForm = coreService.getGetServiceDescriptionsForm();
            emptyForm.setServiceName(serviceName);
            emptyForm.setLimits(Map.of(ServiceDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var emptyList = coreService.getServiceDescriptions(userVisitPK, emptyForm);
            assertThat(emptyList.hasErrors()).isFalse();
            var emptyResult = emptyList.getExecutionResult().getResult();
            assertThat(emptyResult.getService().getServiceName()).isEqualTo(serviceName);
            assertThat(emptyResult.getServiceDescriptions()).isEmpty();
            assertThat(emptyResult.getServiceDescriptionCount()).isZero();

            for(var languageIsoName : List.of("en", "fr", "de")) {
                var descriptionForm = coreService.getCreateServiceDescriptionForm();
                descriptionForm.setServiceName(serviceName);
                descriptionForm.setLanguageIsoName(languageIsoName);
                descriptionForm.setDescription("Test " + languageIsoName);
                assertThat(coreService.createServiceDescription(userVisitPK, descriptionForm).hasErrors()).isFalse();
            }

            var expireForm = coreService.getDeleteServiceDescriptionForm();
            expireForm.setServiceName(serviceName);
            expireForm.setLanguageIsoName("de");
            assertThat(coreService.deleteServiceDescription(userVisitPK, expireForm).hasErrors()).isFalse();

            var exactForm = coreService.getGetServiceDescriptionForm();
            exactForm.setServiceName(serviceName);
            exactForm.setLanguageIsoName("fr");
            var exact = coreService.getServiceDescription(userVisitPK, exactForm);
            assertThat(exact.hasErrors()).isFalse();
            assertThat(exact.getExecutionResult().getResult().getServiceDescription().getDescription()).isEqualTo("Test fr");

            var listForm = coreService.getGetServiceDescriptionsForm();
            listForm.setServiceName(serviceName);
            var list = coreService.getServiceDescriptions(userVisitPK, listForm);
            assertThat(list.hasErrors()).isFalse();
            var result = list.getExecutionResult().getResult();
            assertThat(result.getService().getServiceName()).isEqualTo(serviceName);
            assertThat(result.getServiceDescriptions()).hasSize(2);

            listForm.setLimits(Map.of(ServiceDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var limited = coreService.getServiceDescriptions(userVisitPK, listForm);
            assertThat(limited.hasErrors()).isFalse();
            var limitedResult = limited.getExecutionResult().getResult();
            assertThat(limitedResult.getService().getServiceName()).isEqualTo(serviceName);
            assertThat(limitedResult.getServiceDescriptions()).hasSize(1);
            assertThat(limitedResult.getServiceDescriptionCount()).isEqualTo(2L);

            var languageForm = coreService.getGetServiceDescriptionsForm();
            languageForm.setLanguageIsoName("fr");
            var languageList = coreService.getServiceDescriptions(userVisitPK, languageForm);
            assertThat(languageList.hasErrors()).isFalse();
            var languageResult = languageList.getExecutionResult().getResult();
            assertThat(languageResult.getLanguage().getLanguageIsoName()).isEqualTo("fr");
            assertThat(languageResult.getServiceDescriptions()).anySatisfy(description ->
                    assertThat(description.getService().getServiceName()).isEqualTo(serviceName));

            var defaultLanguageForm = coreService.getGetServiceDescriptionsForm();
            defaultLanguageForm.setLanguageIsoName("en");
            var fullLanguagePage = coreService.getServiceDescriptions(userVisitPK, defaultLanguageForm);
            assertThat(fullLanguagePage.hasErrors()).isFalse();
            var descriptions = fullLanguagePage.getExecutionResult().getResult().getServiceDescriptions();
            assertThat(descriptions).extracting(description -> description.getService().getServiceName())
                    .contains("HTTP", "HTTPS", serviceName);
            defaultLanguageForm.setLimits(Map.of(ServiceDescriptionConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var limitedLanguagePage = coreService.getServiceDescriptions(userVisitPK, defaultLanguageForm);
            assertThat(limitedLanguagePage.hasErrors()).isFalse();
            var limitedLanguageResult = limitedLanguagePage.getExecutionResult().getResult();
            assertThat(limitedLanguageResult.getLanguage().getLanguageIsoName()).isEqualTo("en");
            assertThat(limitedLanguageResult.getServiceDescriptionCount()).isEqualTo(descriptions.size());
            assertThat(limitedLanguageResult.getServiceDescriptions()).hasSize(1);

            var body = query(readOnly, """
                    query {
                        exact: serviceDescription(serviceName: "%1$s", languageIsoName: "fr") {
                            description language { languageIsoName } service { serviceName }
                        }
                        missing: serviceDescription(serviceName: "%1$s", languageIsoName: "de") { description }
                        service(serviceName: "%1$s") {
                            description serviceDescription { description }
                            serviceDescriptions(first: 1) { totalCount edges { cursor node { description } } }
                        }
                        byService: serviceDescriptions(serviceName: "%1$s", first: 1) {
                            totalCount edges { cursor node { description } }
                        }
                        byLanguage: serviceDescriptions(languageIsoName: "fr") {
                            totalCount edges { node { service { serviceName } } }
                        }
                        both: serviceDescriptions(serviceName: "%1$s", languageIsoName: "en") { totalCount }
                        neither: serviceDescriptions { totalCount }
                    }
                    """.formatted(serviceName));

            assertThat(body).doesNotContainKey("errors");
            assertThat(getString(body, "data.exact.service.serviceName")).isEqualTo(serviceName);
            assertThat(getString(body, "data.exact.language.languageIsoName")).isEqualTo("fr");
            assertThat(getString(body, "data.exact.description")).isEqualTo("Test fr");
            assertThat(getMap(body, "data.missing")).isNull();
            assertThat(getString(body, "data.service.description")).isEqualTo("Test en");
            assertThat(getString(body, "data.service.serviceDescription.description")).isEqualTo("Test en");
            assertThat(getLong(body, "data.service.serviceDescriptions.totalCount")).isEqualTo(2);
            assertThat(getLong(body, "data.byService.totalCount")).isEqualTo(2);
            var firstPage = getList(body, "data.byService.edges");
            assertThat(firstPage).hasSize(1);
            assertThat(getList(body, "data.service.serviceDescriptions.edges")).isEqualTo(firstPage);
            var languageEdges = getList(body, "data.byLanguage.edges");
            assertThat(languageEdges).hasSize(getInteger(body, "data.byLanguage.totalCount"));
            var serviceNames = new ArrayList<String>(languageEdges.size());
            for(var edge : languageEdges) {
                serviceNames.add(getString(edge, "node.service.serviceName"));
            }
            assertThat(serviceNames).contains(serviceName);
            assertThat(getLong(body, "data.both.totalCount")).isZero();
            assertThat(getLong(body, "data.neither.totalCount")).isZero();

            var remaining = query(readOnly, """
                    query {
                        serviceDescriptions(serviceName: "%s", after: "%s") {
                            totalCount edges { node { description } }
                        }
                    }
                    """.formatted(serviceName, getString(firstPage.getFirst(), "cursor")));
            assertThat(remaining).doesNotContainKey("errors");
            assertThat(getLong(remaining, "data.serviceDescriptions.totalCount")).isEqualTo(2);
            var secondPage = getList(remaining, "data.serviceDescriptions.edges");
            assertThat(secondPage).hasSize(1);
            assertThat(List.of(getString(firstPage.getFirst(), "node.description"),
                    getString(secondPage.getFirst(), "node.description"))).containsExactlyInAnyOrder("Test en", "Test fr");
        } finally {
            var deleteForm = coreService.getDeleteServiceForm();
            deleteForm.setServiceName(serviceName);
            try {
                assertThat(coreService.deleteService(userVisitPK, deleteForm).hasErrors()).isFalse();
            } finally {
                AuthenticationUtil.getHome().invalidateUserVisit(userVisitPK);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void servicesFilterByProtocolAndPreserveNonWebServices(boolean readOnly) throws Exception {
        login();

        var body = query(readOnly, """
                query {
                    all: services { totalCount edges { node { serviceName } } }
                    tcp: services(protocolName: "TCP", first: 1) { ...ServicePage }
                    udp: services(protocolName: "UDP") { ...ServicePage }
                    tcpProtocol: protocol(protocolName: "TCP") { services(first: 1) { ...ServicePage } }
                    udpProtocol: protocol(protocolName: "UDP") { services { ...ServicePage } }
                    unknown: services(protocolName: "MISSING2546") { ...ServicePage }
                }
                fragment ServicePage on ServiceConnection {
                    totalCount
                    edges { cursor node { serviceName } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.tcp")).isEqualTo(getMap(body, "data.tcpProtocol.services"));
        assertThat(getMap(body, "data.udp")).isEqualTo(getMap(body, "data.udpProtocol.services"));
        assertThat(getLong(body, "data.tcp.totalCount")).isGreaterThan(1);
        assertThat(getList(body, "data.tcp.edges")).hasSize(1);
        assertThat(getString(getList(body, "data.udp.edges").getFirst(), "node.serviceName")).isEqualTo("DomainUDP");
        assertThat(getLong(body, "data.unknown.totalCount")).isZero();
        assertThat(getList(body, "data.unknown.edges")).isEmpty();
        var unfilteredNames = new ArrayList<String>();
        for(var edge : getList(body, "data.all.edges")) {
            unfilteredNames.add(getString(edge, "node.serviceName"));
        }
        assertThat(unfilteredNames).contains("HTTPS", "DomainUDP", "SMTP");

        var coreService = CoreUtil.getHome();
        var userVisitPK = AuthenticationUtil.getHome().getDataLoaderUserVisit();
        try {
            var form = coreService.getGetServicesForm();
            form.setProtocolName("TCP");
            form.setLimits(Map.of(ServiceConstants.ENTITY_TYPE_NAME, new Limit("1")));
            var response = coreService.getServices(userVisitPK, form);
            assertThat(response.hasErrors()).isFalse();
            var result = response.getExecutionResult().getResult();
            assertThat(result.getProtocol().getProtocolName()).isEqualTo("TCP");
            assertThat(result.getServices()).hasSize(1);
            assertThat(result.getServiceCount()).isEqualTo(getLong(body, "data.tcp.totalCount"));

            var createForm = coreService.getCreateProtocolForm();
            var emptyProtocolName = "TEST" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            createForm.setProtocolName(emptyProtocolName);
            createForm.setIsDefault("false");
            createForm.setSortOrder("20");
            assertThat(coreService.createProtocol(userVisitPK, createForm).hasErrors()).isFalse();
            try {
                form.setProtocolName(emptyProtocolName);
                var empty = coreService.getServices(userVisitPK, form);
                assertThat(empty.hasErrors()).isFalse();
                var emptyResult = empty.getExecutionResult().getResult();
                assertThat(emptyResult.getProtocol().getProtocolName()).isEqualTo(emptyProtocolName);
                assertThat(emptyResult.getServices()).isEmpty();
                assertThat(emptyResult.getServiceCount()).isZero();
            } finally {
                var deleteForm = coreService.getDeleteProtocolForm();
                deleteForm.setProtocolName(emptyProtocolName);
                assertThat(coreService.deleteProtocol(userVisitPK, deleteForm).hasErrors()).isFalse();
            }
        } finally {
            AuthenticationUtil.getHome().invalidateUserVisit(userVisitPK);
        }
    }

    @Test
    public void setDefaultServiceRequiresOneUniversalIdentifier()
            throws Exception {
        login();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();

        String originalDefaultName = null;
        String serviceName = null;
        try {
            var services = coreService.getServices(userVisitPK, coreService.getGetServicesForm());
            assertThat(services.hasErrors()).isFalse();
            var defaultService = services.getExecutionResult().getResult().getServices().stream()
                    .filter(service -> service.getIsDefault())
                    .findFirst().orElseThrow();
            originalDefaultName = defaultService.getServiceName();
            serviceName = createService(userVisitPK);
            var getForm = coreService.getGetServiceForm();
            getForm.setServiceName(serviceName);
            var created = coreService.getService(userVisitPK, getForm);
            assertThat(created.hasErrors()).isFalse();
            var entityRef = created.getExecutionResult().getResult().getService().getEntityInstance().getEntityRef();
            var serviceId = getString(executeUsingPost("""
                    query { service(serviceName: "%s") { id } }
                    """.formatted(serviceName)), "data.service.id");
            assertThat(serviceId).isNotBlank();

            var form = coreService.getSetDefaultServiceForm();
            assertThat(coreService.setDefaultService(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();
            form.setServiceName(serviceName);
            form.setUuid(serviceId);
            assertThat(coreService.setDefaultService(userVisitPK, form)
                    .containsExecutionError(ExecutionErrors.InvalidParameterCount.name())).isTrue();

            var identifiers = Map.of("ServiceName", serviceName, "EntityRef", entityRef, "Uuid", serviceId);
            for(var identifier : identifiers.entrySet()) {
                var restoreForm = coreService.getSetDefaultServiceForm();
                restoreForm.setServiceName(originalDefaultName);
                assertThat(coreService.setDefaultService(userVisitPK, restoreForm).hasErrors()).isFalse();

                var setDefaultForm = coreService.getSetDefaultServiceForm();
                setDefaultForm.set(identifier.getKey(), identifier.getValue());
                assertThat(coreService.setDefaultService(userVisitPK, setDefaultForm).hasErrors())
                        .as(identifier.getKey()).isFalse();
                var changed = coreService.getService(userVisitPK, getForm);
                assertThat(changed.hasErrors()).isFalse();
                assertThat(changed.getExecutionResult().getResult().getService().getIsDefault()).isTrue();
            }
        } finally {
            try {
                if(serviceName != null) {
                    var restoreForm = coreService.getSetDefaultServiceForm();
                    restoreForm.setServiceName(originalDefaultName);
                    assertThat(coreService.setDefaultService(userVisitPK, restoreForm).hasErrors()).isFalse();

                    var deleteForm = coreService.getDeleteServiceForm();
                    deleteForm.setServiceName(serviceName);
                    assertThat(coreService.deleteService(userVisitPK, deleteForm).hasErrors()).isFalse();
                }
            } finally {
                authenticationService.invalidateUserVisit(userVisitPK);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ServiceName", "EntityRef", "Uuid"})
    public void editAndDeleteServiceByUniversalIdentifier(String identifier)
            throws Exception {
        login();

        var coreService = CoreUtil.getHome();
        var authenticationService = AuthenticationUtil.getHome();
        var userVisitPK = authenticationService.getDataLoaderUserVisit();
        var serviceName = createService(userVisitPK);
        var getForm = coreService.getGetServiceForm();
        getForm.setServiceName(serviceName);
        var deleted = false;

        try {
            var found = coreService.getService(userVisitPK, getForm);
            assertThat(found.hasErrors()).isFalse();
            var service = found.getExecutionResult().getResult().getService();
            var identifierValue = switch(identifier) {
                case "ServiceName" -> serviceName;
                case "EntityRef" -> service.getEntityInstance().getEntityRef();
                case "Uuid" -> getString(executeUsingPost("""
                        query { service(serviceName: "%s") { id } }
                        """.formatted(serviceName)), "data.service.id");
                default -> throw new IllegalArgumentException(identifier);
            };
            assertThat(identifierValue).isNotBlank();

            var spec = coreService.getServiceUniversalSpec();
            spec.set(identifier, identifierValue);
            var editForm = coreService.getEditServiceForm();
            editForm.setSpec(spec);
            editForm.setEditMode(EditMode.LOCK);
            assertThat(coreService.editService(userVisitPK, editForm).hasErrors()).isFalse();
            editForm.setEditMode(EditMode.ABANDON);
            assertThat(coreService.editService(userVisitPK, editForm).hasErrors()).isFalse();

            editForm.setEditMode(EditMode.LOCK);
            var locked = coreService.editService(userVisitPK, editForm);
            assertThat(locked.hasErrors()).isFalse();
            var result = locked.getExecutionResult().getResult();
            assertThat(result.getService().getServiceName()).isEqualTo(serviceName);
            var edit = result.getEdit();
            edit.setSortOrder("25");
            editForm.setEdit(edit);
            editForm.setEditMode(EditMode.UPDATE);
            assertThat(coreService.editService(userVisitPK, editForm).hasErrors()).isFalse();

            var updated = coreService.getService(userVisitPK, getForm);
            assertThat(updated.hasErrors()).isFalse();
            assertThat(updated.getExecutionResult().getResult().getService().getSortOrder()).isEqualTo(25);

            var deleteForm = coreService.getDeleteServiceForm();
            deleteForm.set(identifier, identifierValue);
            assertThat(coreService.deleteService(userVisitPK, deleteForm).hasErrors()).isFalse();
            deleted = true;
            assertThat(coreService.getService(userVisitPK, getForm).containsExecutionError(ExecutionErrors.UnknownServiceName.name())).isTrue();
        } finally {
            if(!deleted) {
                var cleanupForm = coreService.getDeleteServiceForm();
                cleanupForm.setServiceName(serviceName);
                coreService.deleteService(userVisitPK, cleanupForm);
            }
            authenticationService.invalidateUserVisit(userVisitPK);
        }
    }

}
