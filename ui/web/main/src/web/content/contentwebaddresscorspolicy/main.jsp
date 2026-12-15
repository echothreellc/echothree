<%@ page pageEncoding="UTF-8" contentType="text/html;charset=UTF-8" %>

<!--                                                                                  -->
<!-- Copyright 2002-2026 Echo Three, LLC                                              -->
<!--                                                                                  -->
<!-- Licensed under the Apache License, Version 2.0 (the "License");                  -->
<!-- you may not use this file except in compliance with the License.                 -->
<!-- You may obtain a copy of the License at                                          -->
<!--                                                                                  -->
<!--     http://www.apache.org/licenses/LICENSE-2.0                                   -->
<!--                                                                                  -->
<!-- Unless required by applicable law or agreed to in writing, software              -->
<!-- distributed under the License is distributed on an "AS IS" BASIS,                -->
<!-- WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.         -->
<!-- See the License for the specific language governing permissions and              -->
<!-- limitations under the License.                                                   -->
<!--                                                                                  -->

<%@ include file="../../include/taglibs.jsp" %>

<html:html xhtml="true">
    <head>
        <title><fmt:message key="pageTitle.contentWebAddressCorsPolicies" /></title>
        <html:base/>
        <%@ include file="../../include/environment.jsp" %>
    </head>
    <body>
        <div id="Header">
            <h2>
                <a href="<c:url value="/action/Portal" />"><fmt:message key="navigation.portal" /></a> &gt;&gt;
                <a href="<c:url value="/action/Content/Main" />"><fmt:message key="navigation.content" /></a> &gt;&gt;
                <a href="<c:url value="/action/Content/ContentWebAddress/Main" />"><fmt:message key="navigation.contentWebAddresses" /></a> &gt;&gt;
                <fmt:message key="navigation.contentWebAddressCorsPolicies" /> for <c:out value="${contentWebAddressName}" />
            </h2>
        </div>
        <div id="Content">
            <et:checkSecurityRoles securityRoles="ContentWebAddressCorsPolicy.Create:Service.Choices:ContentWebAddressCorsPolicy.Delete" />
            <et:hasSecurityRole securityRole="ContentWebAddressCorsPolicy.Create">
                <et:hasSecurityRole securityRole="Service.Choices">
                    <c:url var="addUrl" value="/action/Content/ContentWebAddressCorsPolicy/Add">
                        <c:param name="ContentWebAddressName" value="${contentWebAddressName}" />
                    </c:url>
                    <p><a href="${addUrl}">Add CORS Policy.</a></p>
                </et:hasSecurityRole>
            </et:hasSecurityRole>
            <display:table name="contentWebAddressCorsPolicies" id="contentWebAddressCorsPolicy" class="displaytag">
                <display:column property="serviceName" titleKey="columnTitle.service" />
                <et:hasSecurityRole securityRole="ContentWebAddressCorsPolicy.Delete">
                    <display:column>
                        <c:url var="deleteContentWebAddressCorsPolicyUrl" value="/action/Content/ContentWebAddressCorsPolicy/Delete">
                            <c:param name="ContentWebAddressName" value="${contentWebAddressCorsPolicy.contentWebAddressName}" />
                            <c:param name="ServiceName" value="${contentWebAddressCorsPolicy.serviceName}" />
                        </c:url>
                        <a href="${deleteContentWebAddressCorsPolicyUrl}">Delete</a>
                    </display:column>
                </et:hasSecurityRole>
            </display:table>
        </div>
        <jsp:include page="../../include/userSession.jsp" />
        <jsp:include page="../../include/copyright.jsp" />
    </body>
</html:html>