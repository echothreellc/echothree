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

package com.echothree.control.user.test.core.graphql;

import com.echothree.control.user.authentication.common.AuthenticationUtil;
import com.echothree.control.user.authentication.common.result.GetUserVisitResult;
import com.echothree.control.user.security.common.SecurityUtil;
import com.echothree.control.user.security.common.form.EditSecurityRoleGroupForm;
import com.echothree.control.user.test.common.graphql.GraphQlTestCase;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.EditMode;
import com.echothree.util.common.message.ExecutionErrors;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class SecurityRoleGroupLockTest
        extends GraphQlTestCase {

    private String newSecurityRoleGroupName() {
        return "LOCK_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    @Test
    public void createAndEditSecurityRoleGroupInOneRequest()
            throws Exception {
        var login = executeUsingPost("""
                mutation {
                    employeeLogin(input: { username: "test e", password: "password", companyName: "TEST_COMPANY" }) {
                        commandResult { hasErrors }
                    }
                }
                """);
        assertThat(getBoolean(login, "data.employeeLogin.commandResult.hasErrors")).isFalse();
        var securityRoleGroupName = newSecurityRoleGroupName();

        try {
            var edited = executeUsingPost("""
                    mutation {
                        createSecurityRoleGroup(input: {
                            securityRoleGroupName: "%1$s", isDefault: "false", sortOrder: "1"
                        }) { id commandResult { hasErrors } }
                        editSecurityRoleGroup(input: {
                            originalSecurityRoleGroupName: "%1$s", description: "Edited in the same request"
                        }) { id commandResult { hasErrors } }
                    }
                    """.formatted(securityRoleGroupName));
            assertThat(edited).doesNotContainKey("errors");
            assertThat(getBoolean(edited, "data.createSecurityRoleGroup.commandResult.hasErrors")).isFalse();
            assertThat(getBoolean(edited, "data.editSecurityRoleGroup.commandResult.hasErrors")).isFalse();
            assertThat(getString(edited, "data.editSecurityRoleGroup.id"))
                    .isEqualTo(getString(edited, "data.createSecurityRoleGroup.id"));

            var result = executeUsingPost("""
                    query {
                        securityRoleGroup(securityRoleGroupName: "%s") { description }
                    }
                    """.formatted(securityRoleGroupName));
            assertThat(getString(result, "data.securityRoleGroup.description")).isEqualTo("Edited in the same request");
        } finally {
            var result = executeUsingPost("""
                    mutation {
                        deleteSecurityRoleGroup(input: { securityRoleGroupName: "%s" }) {
                            commandResult { hasErrors }
                        }
                    }
                    """.formatted(securityRoleGroupName));
            assertThat(getBoolean(result, "data.deleteSecurityRoleGroup.commandResult.hasErrors")).isFalse();
        }
    }

    private EditSecurityRoleGroupForm newLockForm(String securityRoleGroupName)
            throws Exception {
        var securityService = SecurityUtil.getHome();
        var spec = securityService.getSecurityRoleGroupUniversalSpec();
        spec.setSecurityRoleGroupName(securityRoleGroupName);
        var form = securityService.getEditSecurityRoleGroupForm();
        form.setSpec(spec);
        form.setEditMode(EditMode.LOCK);

        return form;
    }

    @Test
    public void competingEditsRespectLocksAcrossRequests()
            throws Exception {
        var authenticationService = AuthenticationUtil.getHome();
        var utilityVisit = authenticationService.getDataLoaderUserVisit();
        var securityService = SecurityUtil.getHome();
        var securityRoleGroupName = newSecurityRoleGroupName();
        UserVisitPK employeeVisit = null;
        boolean created = false;

        try {
            var visit = authenticationService.getUserVisit(authenticationService.getGetUserVisitForm());
            assertThat(visit.hasErrors()).isFalse();
            var employeeVisitForLock = visit.getResult(GetUserVisitResult.class).getUserVisitPK();
            employeeVisit = employeeVisitForLock;
            var loginForm = authenticationService.getEmployeeLoginForm();
            loginForm.setUsername("test e");
            loginForm.setPassword("password");
            loginForm.setCompanyName("TEST_COMPANY");
            assertThat(authenticationService.employeeLogin(employeeVisit, loginForm).hasErrors()).isFalse();

            var createForm = securityService.getCreateSecurityRoleGroupForm();
            createForm.setSecurityRoleGroupName(securityRoleGroupName);
            createForm.setIsDefault("false");
            createForm.setSortOrder("1");
            assertThat(securityService.createSecurityRoleGroup(utilityVisit, createForm).hasErrors()).isFalse();
            created = true;

            var utilityLockForm = newLockForm(securityRoleGroupName);
            var employeeLockForm = newLockForm(securityRoleGroupName);

            try(var executor = Executors.newFixedThreadPool(2)) {
                var start = new CyclicBarrier(2);
                var utilityAttempt = executor.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return securityService.editSecurityRoleGroup(utilityVisit, utilityLockForm);
                });
                var employeeAttempt = executor.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return securityService.editSecurityRoleGroup(employeeVisitForLock, employeeLockForm);
                });

                var utilityResult = utilityAttempt.get(10, TimeUnit.SECONDS);
                var employeeResult = employeeAttempt.get(10, TimeUnit.SECONDS);
                assertThat(utilityResult.hasErrors()).isNotEqualTo(employeeResult.hasErrors());
                var successful = utilityResult.hasErrors() ? employeeResult : utilityResult;
                var unsuccessful = utilityResult.hasErrors() ? utilityResult : employeeResult;
                assertThat(unsuccessful.containsExecutionError(ExecutionErrors.EntityLockFailed.name())).isTrue();
                assertThat(successful.getExecutionResult().getResult().getEntityLock()).isNotNull();

                var ownerVisit = utilityResult.hasErrors() ? employeeVisit : utilityVisit;
                var competingVisit = utilityResult.hasErrors() ? utilityVisit : employeeVisit;
                var ownerForm = utilityResult.hasErrors() ? employeeLockForm : utilityLockForm;
                var competingForm = utilityResult.hasErrors() ? utilityLockForm : employeeLockForm;

                var edit = successful.getExecutionResult().getResult().getEdit();
                edit.setParentSecurityRoleGroupName(securityRoleGroupName);
                ownerForm.setEdit(edit);
                ownerForm.setEditMode(EditMode.UPDATE);
                var invalidUpdate = securityService.editSecurityRoleGroup(ownerVisit, ownerForm);
                assertThat(invalidUpdate.containsExecutionError(ExecutionErrors.InvalidParentSecurityRoleGroup.name())).isTrue();
                assertThat(securityService.editSecurityRoleGroup(competingVisit, competingForm)
                        .containsExecutionError(ExecutionErrors.EntityLockFailed.name())).isTrue();

                edit.setParentSecurityRoleGroupName(null);
                edit.setDescription("Updated by the lock owner");
                assertThat(securityService.editSecurityRoleGroup(ownerVisit, ownerForm).hasErrors()).isFalse();
                assertThat(securityService.editSecurityRoleGroup(competingVisit, competingForm).hasErrors()).isFalse();

                competingForm.setEditMode(EditMode.ABANDON);
                assertThat(securityService.editSecurityRoleGroup(competingVisit, competingForm).hasErrors()).isFalse();
                ownerForm.setEditMode(EditMode.LOCK);
                assertThat(securityService.editSecurityRoleGroup(ownerVisit, ownerForm).hasErrors()).isFalse();
            }
        } finally {
            try {
                if(created) {
                    var abandonForm = newLockForm(securityRoleGroupName);
                    abandonForm.setEditMode(EditMode.ABANDON);
                    securityService.editSecurityRoleGroup(utilityVisit, abandonForm);
                    securityService.editSecurityRoleGroup(employeeVisit, abandonForm);
                    var deleteForm = securityService.getDeleteSecurityRoleGroupForm();
                    deleteForm.setSecurityRoleGroupName(securityRoleGroupName);
                    assertThat(securityService.deleteSecurityRoleGroup(utilityVisit, deleteForm).hasErrors()).isFalse();
                }
            } finally {
                if(employeeVisit != null) {
                    authenticationService.invalidateUserVisit(employeeVisit);
                }
                authenticationService.invalidateUserVisit(utilityVisit);
            }
        }
    }

}
