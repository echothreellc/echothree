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

import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationTest
        extends GraphQlTestCase {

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

    @Test
    public void applicationQueriesWithoutAuthorization()
            throws Exception {
        var body = executeUsingPost("""
                query {
                    application(applicationName: "main") { applicationName }
                    applications { totalCount edges { node { applicationName } } }
                }
                """);

        assertThat(body).doesNotContainKey("errors");
        assertThat(getMap(body, "data.application")).isNull();
        assertThat(getLong(body, "data.applications.totalCount")).isZero();
        assertThat(getList(body, "data.applications.edges")).isEmpty();
    }

    @Test
    public void applicationRequiresExactlyOneIdentifier()
            throws Exception {
        login();

        var byName = executeUsingPost("""
                query {
                    application(applicationName: "main") { applicationName id isDefault sortOrder description }
                }
                """);
        assertThat(byName).doesNotContainKey("errors");
        assertThat(getString(byName, "data.application.applicationName")).isEqualTo("main");
        assertThat(getBoolean(byName, "data.application.isDefault")).isTrue();
        assertThat(getInteger(byName, "data.application.sortOrder")).isEqualTo(1);
        assertThat(getString(byName, "data.application.description")).isEqualTo("main");
        var applicationId = getString(byName, "data.application.id");

        var reads = executeUsingPost("""
                query {
                    byId: application(id: "%1$s") { applicationName }
                    both: application(applicationName: "main", id: "%1$s") { applicationName }
                    neither: application { applicationName }
                    invalidId: application(id: "invalid") { applicationName }
                }
                """.formatted(applicationId));

        assertThat(reads).doesNotContainKey("errors");
        assertThat(getString(reads, "data.byId.applicationName")).isEqualTo("main");
        assertThat(getMap(reads, "data.both")).isNull();
        assertThat(getMap(reads, "data.neither")).isNull();
        assertThat(getMap(reads, "data.invalidId")).isNull();
    }

    @Test
    public void applicationsReturnsTheSameTotalAcrossPages()
            throws Exception {
        login();

        var body = executeUsingPost("""
                query {
                    all: applications { totalCount edges { node { applicationName } } }
                    page: applications(first: 1) {
                        totalCount
                        edges { cursor node { applicationName } }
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
        assertThat(getString(firstPageEdges.getFirst(), "node.applicationName"))
                .isEqualTo(getString(allEdges.getFirst(), "node.applicationName"));

        var remaining = executeUsingPost("""
                query {
                    applications(after: "%s") { totalCount edges { node { applicationName } } }
                }
                """.formatted(getString(firstPageEdges.getFirst(), "cursor")));

        assertThat(remaining).doesNotContainKey("errors");
        assertThat(getLong(remaining, "data.applications.totalCount")).isEqualTo(totalCount);
        assertThat(getList(remaining, "data.applications.edges")).hasSize(Math.toIntExact(totalCount - 1));
    }

}
