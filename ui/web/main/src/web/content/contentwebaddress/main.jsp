<%@ page pageEncoding="UTF-8" contentType="text/html;charset=UTF-8" %>

<!--                                                                                  -->
<!-- Copyright 2002-2027 Echo Three, LLC                                              -->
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
        <title>Web Addresses</title>
        <html:base/>
        <%@ include file="../../include/environment.jsp" %>
    </head>
    <body>
        <div id="Header">
            <h2>
                <a href="<c:url value="/action/Portal" />"><fmt:message key="navigation.portal" /></a> &gt;&gt;
                <a href="<c:url value="/action/Content/Main" />">Content</a> &gt;&gt;
                Web Addresses
            </h2>
        </div>
        <div id="Content">
            <et:checkSecurityRoles securityRoles="Event.List:ContentWebAddress.Create:ContentWebAddress.Edit:ContentWebAddress.Delete:ContentWebAddress.Review:ContentWebAddress.Description:ContentWebAddressCorsPolicy.List:ContentCollection.Review" />
            <et:hasSecurityRole securityRole="ContentWebAddressCorsPolicy.List">
                <c:set var="linksInFirstRow" value="true" />
            </et:hasSecurityRole>
            <et:hasSecurityRole securityRoles="ContentWebAddress.Edit:ContentWebAddress.Description:ContentWebAddress.Delete">
                <c:set var="linksInSecondRow" value="true" />
            </et:hasSecurityRole>
            <et:hasSecurityRole securityRole="ContentWebAddress.Create">
                <p><a href="<c:url value="/action/Content/ContentWebAddress/Add" />">Add Web Address.</a></p>
            </et:hasSecurityRole>
            <et:hasSecurityRole securityRole="ContentWebAddress.Review" var="includeReviewUrl" />
            <et:hasSecurityRole securityRole="ContentCollection.Review" var="includeContentCollectionUrl" />
            <display:table name="contentWebAddresses" id="contentWebAddress" class="displaytag">
                <display:column titleKey="columnTitle.name">
                    <c:choose>
                        <c:when test="${includeReviewUrl}">
                            <c:url var="reviewUrl" value="/action/Content/ContentWebAddress/Review">
                                <c:param name="ContentWebAddressName" value="${contentWebAddress.contentWebAddressName}" />
                            </c:url>
                            <a href="${reviewUrl}"><c:out value="${contentWebAddress.contentWebAddressName}" /></a>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${contentWebAddress.contentWebAddressName}" />
                        </c:otherwise>
                    </c:choose>
                </display:column>
                <display:column titleKey="columnTitle.description">
                    <c:out value="${contentWebAddress.description}" />
                </display:column>
                <display:column titleKey="columnTitle.contentCollection">
                    <c:choose>
                        <c:when test="${includeContentCollectionUrl}">
                            <c:url var="contentCollectionUrl" value="/action/Content/ContentCollection/Review">
                                <c:param name="ContentCollectionName" value="${contentWebAddress.contentCollection.contentCollectionName}" />
                            </c:url>
                            <a href="${contentCollectionUrl}"><c:out value="${contentWebAddress.contentCollection.description}" /></a>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${contentWebAddress.contentCollection.description}" />
                        </c:otherwise>
                    </c:choose>
                </display:column>
                <et:hasSecurityRole securityRoles="ContentWebAddressCorsPolicy.List:ContentWebAddress.Edit:ContentWebAddress.Description:ContentWebAddress.Delete">
                    <display:column>
                        <et:hasSecurityRole securityRole="ContentWebAddressCorsPolicy.List">
                            <c:url var="corsUrl" value="/action/Content/ContentWebAddressCorsPolicy/Main">
                                <c:param name="ContentWebAddressName" value="${contentWebAddress.contentWebAddressName}" />
                            </c:url>
                            <a href="${corsUrl}">CORS</a>
                        </et:hasSecurityRole>
                        <c:if test="${linksInFirstRow && linksInSecondRow}">
                            <br />
                        </c:if>
                        <et:hasSecurityRole securityRole="ContentWebAddress.Edit">
                            <c:url var="editContentWebAddressUrl" value="/action/Content/ContentWebAddress/Edit">
                                <c:param name="OriginalContentWebAddressName" value="${contentWebAddress.contentWebAddressName}" />
                            </c:url>
                            <a href="${editContentWebAddressUrl}">Edit</a>
                        </et:hasSecurityRole>
                        <et:hasSecurityRole securityRole="ContentWebAddress.Description">
                            <c:url var="contentWebAddressDescriptionsUrl" value="/action/Content/ContentWebAddress/Description">
                                <c:param name="ContentWebAddressName" value="${contentWebAddress.contentWebAddressName}" />
                            </c:url>
                            <a href="${contentWebAddressDescriptionsUrl}">Descriptions</a>
                        </et:hasSecurityRole>
                        <et:hasSecurityRole securityRole="ContentWebAddress.Delete">
                            <c:url var="deleteContentWebAddressUrl" value="/action/Content/ContentWebAddress/Delete">
                                <c:param name="ContentWebAddressName" value="${contentWebAddress.contentWebAddressName}" />
                            </c:url>
                            <a href="${deleteContentWebAddressUrl}">Delete</a>
                        </et:hasSecurityRole>
                    </display:column>
                </et:hasSecurityRole>
                <et:hasSecurityRole securityRole="Event.List">
                    <display:column>
                        <c:url var="eventsUrl" value="/action/Core/Event/Main">
                            <c:param name="EntityRef" value="${contentWebAddress.entityInstance.entityRef}" />
                        </c:url>
                        <a href="${eventsUrl}">Events</a>
                    </display:column>
                </et:hasSecurityRole>
            </display:table>
        </div>
        <jsp:include page="../../include/userSession.jsp" />
        <jsp:include page="../../include/copyright.jsp" />
    </body>
</html:html>
