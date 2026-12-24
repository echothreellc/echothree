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

package com.echothree.model.control.core.server.control;

import com.echothree.model.control.content.server.control.ContentControl;
import com.echothree.model.control.core.common.EventTypes;
import com.echothree.model.control.core.common.choice.ProtocolChoicesBean;
import com.echothree.model.control.core.common.choice.ServerChoicesBean;
import com.echothree.model.control.core.common.choice.ServiceChoicesBean;
import com.echothree.model.control.core.common.transfer.ProtocolDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.ProtocolTransfer;
import com.echothree.model.control.core.common.transfer.ServerDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.ServerServiceTransfer;
import com.echothree.model.control.core.common.transfer.ServerTransfer;
import com.echothree.model.control.core.common.transfer.ServiceDescriptionTransfer;
import com.echothree.model.control.core.common.transfer.ServiceTransfer;
import com.echothree.model.control.core.server.transfer.ProtocolDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.ProtocolTransferCache;
import com.echothree.model.control.core.server.transfer.ServerDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.ServerServiceTransferCache;
import com.echothree.model.control.core.server.transfer.ServerTransferCache;
import com.echothree.model.control.core.server.transfer.ServiceDescriptionTransferCache;
import com.echothree.model.control.core.server.transfer.ServiceTransferCache;
import com.echothree.model.control.scale.server.control.ScaleControl;
import com.echothree.model.data.core.common.pk.ProtocolPK;
import com.echothree.model.data.core.common.pk.ServerPK;
import com.echothree.model.data.core.common.pk.ServicePK;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.model.data.core.server.entity.ProtocolDescription;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.model.data.core.server.entity.ServerDescription;
import com.echothree.model.data.core.server.entity.ServerService;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.entity.ServiceDescription;
import com.echothree.model.data.core.server.factory.ProtocolDescriptionFactory;
import com.echothree.model.data.core.server.factory.ProtocolDetailFactory;
import com.echothree.model.data.core.server.factory.ProtocolFactory;
import com.echothree.model.data.core.server.factory.ServerDescriptionFactory;
import com.echothree.model.data.core.server.factory.ServerDetailFactory;
import com.echothree.model.data.core.server.factory.ServerFactory;
import com.echothree.model.data.core.server.factory.ServerServiceFactory;
import com.echothree.model.data.core.server.factory.ServiceDescriptionFactory;
import com.echothree.model.data.core.server.factory.ServiceDetailFactory;
import com.echothree.model.data.core.server.factory.ServiceFactory;
import com.echothree.model.data.core.server.value.ProtocolDescriptionValue;
import com.echothree.model.data.core.server.value.ProtocolDetailValue;
import com.echothree.model.data.core.server.value.ServerDescriptionValue;
import com.echothree.model.data.core.server.value.ServerDetailValue;
import com.echothree.model.data.core.server.value.ServerServiceValue;
import com.echothree.model.data.core.server.value.ServiceDescriptionValue;
import com.echothree.model.data.core.server.value.ServiceDetailValue;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.model.data.user.server.entity.UserVisit;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.PROTOCOLS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.PROTOCOL_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.PROTOCOL_DESCRIPTIONS_PROTOCOL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVERS_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVERS_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVER_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVER_DESCRIPTIONS_SERVER_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVER_SERVICES_SERVER_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVER_SERVICES_SERVICE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVICES_ACTIVE_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVICES_LAST_DETAIL_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVICE_DESCRIPTIONS_LANGUAGE_FK;
import static com.echothree.model.jooq.server.keys.core.CoreForeignKeys.SERVICE_DESCRIPTIONS_SERVICE_FK;
import static com.echothree.model.jooq.server.tables.core.ProtocolDescriptions.ProtocolDescriptions;
import static com.echothree.model.jooq.server.tables.core.ProtocolDetails.ProtocolDetails;
import static com.echothree.model.jooq.server.tables.core.Protocols.Protocols;
import static com.echothree.model.jooq.server.tables.core.ServerDescriptions.ServerDescriptions;
import static com.echothree.model.jooq.server.tables.core.ServerDetails.ServerDetails;
import static com.echothree.model.jooq.server.tables.core.ServerServices.ServerServices;
import static com.echothree.model.jooq.server.tables.core.Servers.Servers;
import static com.echothree.model.jooq.server.tables.core.ServiceDescriptions.ServiceDescriptions;
import static com.echothree.model.jooq.server.tables.core.ServiceDetails.ServiceDetails;
import static com.echothree.model.jooq.server.tables.core.Services.Services;
import static com.echothree.model.jooq.server.tables.party.Languages.Languages;
import com.echothree.util.common.persistence.BasePK;
import com.echothree.util.server.cdi.CommandScope;
import com.echothree.util.server.control.BaseModelControl;
import com.echothree.util.server.persistence.EntityPermission;
import com.echothree.util.server.persistence.Session;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import javax.inject.Inject;

@CommandScope
public class ServerControl
        extends BaseModelControl {

    @Inject
    protected ContentControl contentControl;

    @Inject
    protected ScaleControl scaleControl;

    /** Creates a new instance of ServerControl */
    protected ServerControl() {
        super();
    }

    // --------------------------------------------------------------------------------
    //   Protocols
    // --------------------------------------------------------------------------------

    @Inject
    protected ProtocolDetailFactory protocolDetailFactory;

    @Inject
    protected ProtocolFactory protocolFactory;

    @Inject
    ProtocolTransferCache protocolTransferCache;

    public Protocol createProtocol(String protocolName, Boolean isDefault, Integer sortOrder, BasePK createdBy) {
        var defaultProtocol = getDefaultProtocol();
        var defaultFound = defaultProtocol != null;

        if(defaultFound && isDefault) {
            var defaultProtocolDetailValue = getDefaultProtocolDetailValueForUpdate();

            defaultProtocolDetailValue.setIsDefault(false);
            updateProtocolFromValue(defaultProtocolDetailValue, false, createdBy);
        } else if(!defaultFound) {
            isDefault = true;
        }

        var protocol = protocolFactory.create();
        var protocolDetail = protocolDetailFactory.create(protocol, protocolName, isDefault, sortOrder, session.getStartTime(),
                Session.MAX_TIME);

        // Convert to R/W
        protocol = protocolFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                protocol.getPrimaryKey());
        protocol.setActiveDetail(protocolDetail);
        protocol.setLastDetail(protocolDetail);
        protocol.store();

        sendEvent(protocol.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return protocol;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.Protocol */
    public Protocol getProtocolByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ProtocolPK(entityInstance.getEntityUniqueId());

        return protocolFactory.getEntityFromPK(entityPermission, pk);
    }

    public Protocol getProtocolByEntityInstance(EntityInstance entityInstance) {
        return getProtocolByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public Protocol getProtocolByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getProtocolByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countProtocols() {
        return session.getDslContext()
                .selectCount()
                .from(Protocols)
                .join(ProtocolDetails).onKey(PROTOCOLS_ACTIVE_DETAIL_FK)
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public Protocol getProtocolByName(String protocolName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Protocols.fields())
                .from(Protocols)
                .join(ProtocolDetails).onKey(PROTOCOLS_ACTIVE_DETAIL_FK)
                .where(ProtocolDetails.PROTOCOL_NAME.eq(protocolName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return protocolFactory.getEntityFromQuery(entityPermission, query);
    }

    public Protocol getProtocolByName(String protocolName) {
        return getProtocolByName(protocolName, EntityPermission.READ_ONLY);
    }

    public Protocol getProtocolByNameForUpdate(String protocolName) {
        return getProtocolByName(protocolName, EntityPermission.READ_WRITE);
    }

    public ProtocolDetailValue getProtocolDetailValueForUpdate(Protocol protocol) {
        return protocol == null? null: protocol.getLastDetailForUpdate().getProtocolDetailValue().clone();
    }

    public ProtocolDetailValue getProtocolDetailValueByNameForUpdate(String protocolName) {
        return getProtocolDetailValueForUpdate(getProtocolByNameForUpdate(protocolName));
    }

    private Protocol getDefaultProtocol(EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Protocols.fields())
                .from(Protocols)
                .join(ProtocolDetails).onKey(PROTOCOLS_ACTIVE_DETAIL_FK)
                .where(ProtocolDetails.IS_DEFAULT.eq(true));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return protocolFactory.getEntityFromQuery(entityPermission, query);
    }

    public Protocol getDefaultProtocol() {
        return getDefaultProtocol(EntityPermission.READ_ONLY);
    }

    public Protocol getDefaultProtocolForUpdate() {
        return getDefaultProtocol(EntityPermission.READ_WRITE);
    }

    public ProtocolDetailValue getDefaultProtocolDetailValueForUpdate() {
        return getDefaultProtocolForUpdate().getLastDetailForUpdate().getProtocolDetailValue().clone();
    }

    private List<Protocol> getProtocols(EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(Protocols.fields())
                    .from(Protocols)
                    .join(ProtocolDetails).onKey(PROTOCOLS_ACTIVE_DETAIL_FK)
                    .orderBy(ProtocolDetails.SORT_ORDER, ProtocolDetails.PROTOCOL_NAME),
                    ProtocolFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(Protocols.fields())
                    .from(Protocols)
                    .where(Protocols.ACTIVE_DETAIL.isNotNull())
                    .forUpdate();
        };

        return protocolFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<Protocol> getProtocols() {
        return getProtocols(EntityPermission.READ_ONLY);
    }

    public List<Protocol> getProtocolsForUpdate() {
        return getProtocols(EntityPermission.READ_WRITE);
    }

    public ProtocolTransfer getProtocolTransfer(UserVisit userVisit, Protocol protocol) {
        return protocolTransferCache.getProtocolTransfer(userVisit, protocol);
    }

    public List<ProtocolTransfer> getProtocolTransfers(UserVisit userVisit, Collection<Protocol> protocols) {
        List<ProtocolTransfer> protocolTransfers = new ArrayList<>(protocols.size());

        protocols.forEach((protocol) ->
                protocolTransfers.add(protocolTransferCache.getProtocolTransfer(userVisit, protocol))
        );

        return protocolTransfers;
    }

    public List<ProtocolTransfer> getProtocolTransfers(UserVisit userVisit) {
        return getProtocolTransfers(userVisit, getProtocols());
    }

    public ProtocolChoicesBean getProtocolChoices(String defaultProtocolChoice, Language language, boolean allowNullChoice) {
        var protocols = getProtocols();
        var size = protocols.size();
        var labels = new ArrayList<String>(size);
        var values = new ArrayList<String>(size);
        String defaultValue = null;

        if(allowNullChoice) {
            labels.add("");
            values.add("");

            if(defaultProtocolChoice == null) {
                defaultValue = "";
            }
        }

        for(var protocol : protocols) {
            var protocolDetail = protocol.getLastDetail();

            var label = getBestProtocolDescription(protocol, language);
            var value = protocolDetail.getProtocolName();

            labels.add(label == null? value: label);
            values.add(value);

            var usingDefaultChoice = defaultProtocolChoice != null && defaultProtocolChoice.equals(value);
            if(usingDefaultChoice || (defaultValue == null && protocolDetail.getIsDefault())) {
                defaultValue = value;
            }
        }

        return new ProtocolChoicesBean(labels, values, defaultValue);
    }

    private void updateProtocolFromValue(ProtocolDetailValue protocolDetailValue, boolean checkDefault, BasePK updatedBy) {
        if(protocolDetailValue.hasBeenModified()) {
            var protocol = protocolFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    protocolDetailValue.getProtocolPK());
            var protocolDetail = protocol.getActiveDetailForUpdate();

            protocolDetail.setThruTime(session.getStartTime());
            protocolDetail.store();

            var protocolPK = protocolDetail.getProtocolPK(); // Not updated
            var protocolName = protocolDetailValue.getProtocolName();
            var isDefault = protocolDetailValue.getIsDefault();
            var sortOrder = protocolDetailValue.getSortOrder();

            if(checkDefault) {
                var defaultProtocol = getDefaultProtocol();
                var defaultFound = defaultProtocol != null && !defaultProtocol.equals(protocol);

                if(isDefault && defaultFound) {
                    // If I'm the default, and a default already existed...
                    var defaultProtocolDetailValue = getDefaultProtocolDetailValueForUpdate();

                    defaultProtocolDetailValue.setIsDefault(false);
                    updateProtocolFromValue(defaultProtocolDetailValue, false, updatedBy);
                } else if(!isDefault && !defaultFound) {
                    // If I'm not the default, and no other default exists...
                    isDefault = true;
                }
            }

            protocolDetail = protocolDetailFactory.create(protocolPK, protocolName, isDefault, sortOrder, session.getStartTime(),
                    Session.MAX_TIME);

            protocol.setActiveDetail(protocolDetail);
            protocol.setLastDetail(protocolDetail);

            sendEvent(protocolPK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void updateProtocolFromValue(ProtocolDetailValue protocolDetailValue, BasePK updatedBy) {
        updateProtocolFromValue(protocolDetailValue, true, updatedBy);
    }

    private void deleteProtocol(Protocol protocol, boolean checkDefault, BasePK deletedBy) {
        var protocolDetail = protocol.getLastDetailForUpdate();

        deleteServicesByProtocol(protocol, deletedBy);
        deleteProtocolDescriptionsByProtocol(protocol, deletedBy);

        protocolDetail.setThruTime(session.getStartTime());
        protocol.setActiveDetail(null);
        protocol.store();

        if(checkDefault) {
            // Check for default, and pick one if necessary
            var defaultProtocol = getDefaultProtocol();

            if(defaultProtocol == null) {
                var protocols = getProtocolsForUpdate();

                if(!protocols.isEmpty()) {
                    var iter = protocols.iterator();
                    if(iter.hasNext()) {
                        defaultProtocol = iter.next();
                    }
                    var protocolDetailValue = Objects.requireNonNull(defaultProtocol).getLastDetailForUpdate().getProtocolDetailValue().clone();

                    protocolDetailValue.setIsDefault(true);
                    updateProtocolFromValue(protocolDetailValue, false, deletedBy);
                }
            }
        }

        sendEvent(protocol.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteProtocol(Protocol protocol, BasePK deletedBy) {
        deleteProtocol(protocol, true, deletedBy);
    }

    private void deleteProtocols(List<Protocol> protocols, boolean checkDefault, BasePK deletedBy) {
        protocols.forEach((protocol) -> deleteProtocol(protocol, checkDefault, deletedBy));
    }

    public void deleteProtocols(List<Protocol> protocols, BasePK deletedBy) {
        deleteProtocols(protocols, true, deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Protocol Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected ProtocolDescriptionFactory protocolDescriptionFactory;

    @Inject
    ProtocolDescriptionTransferCache protocolDescriptionTransferCache;

    public ProtocolDescription createProtocolDescription(Protocol protocol, Language language, String description, BasePK createdBy) {
        var protocolDescription = protocolDescriptionFactory.create(protocol, language, description,
                session.getStartTime(), Session.MAX_TIME);

        sendEvent(protocol.getPrimaryKey(), EventTypes.MODIFY, protocolDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return protocolDescription;
    }

    private ProtocolDescription getProtocolDescription(Protocol protocol, Language language, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ProtocolDescriptions.fields())
                .from(ProtocolDescriptions)
                .where(ProtocolDescriptions.PROTOCOL.eq(protocol.getPrimaryKey()),
                        ProtocolDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ProtocolDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return protocolDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ProtocolDescription getProtocolDescription(Protocol protocol, Language language) {
        return getProtocolDescription(protocol, language, EntityPermission.READ_ONLY);
    }

    public ProtocolDescription getProtocolDescriptionForUpdate(Protocol protocol, Language language) {
        return getProtocolDescription(protocol, language, EntityPermission.READ_WRITE);
    }

    public ProtocolDescriptionValue getProtocolDescriptionValue(ProtocolDescription protocolDescription) {
        return protocolDescription == null? null: protocolDescription.getProtocolDescriptionValue().clone();
    }

    public ProtocolDescriptionValue getProtocolDescriptionValueForUpdate(Protocol protocol, Language language) {
        return getProtocolDescriptionValue(getProtocolDescriptionForUpdate(protocol, language));
    }

    private List<ProtocolDescription> getProtocolDescriptionsByProtocol(Protocol protocol, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ProtocolDescriptions.fields())
                    .from(ProtocolDescriptions)
                    .join(Languages).onKey(PROTOCOL_DESCRIPTIONS_LANGUAGE_FK)
                    .where(ProtocolDescriptions.PROTOCOL.eq(protocol.getPrimaryKey()),
                            ProtocolDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME),
                    ProtocolDescriptionFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ProtocolDescriptions.fields())
                    .from(ProtocolDescriptions)
                    .where(ProtocolDescriptions.PROTOCOL.eq(protocol.getPrimaryKey()),
                            ProtocolDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return protocolDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ProtocolDescription> getProtocolDescriptionsByProtocol(Protocol protocol) {
        return getProtocolDescriptionsByProtocol(protocol, EntityPermission.READ_ONLY);
    }

    public List<ProtocolDescription> getProtocolDescriptionsByProtocolForUpdate(Protocol protocol) {
        return getProtocolDescriptionsByProtocol(protocol, EntityPermission.READ_WRITE);
    }

    public long countProtocolDescriptionsByProtocol(Protocol protocol) {
        return session.getDslContext()
                .selectCount()
                .from(ProtocolDescriptions)
                .where(ProtocolDescriptions.PROTOCOL.eq(protocol.getPrimaryKey()),
                        ProtocolDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ProtocolDescription> getProtocolDescriptionsByLanguage(Language language) {
        var query = session.getDslContext()
                .select(ProtocolDescriptions.fields())
                .from(ProtocolDescriptions)
                .join(Protocols).onKey(PROTOCOL_DESCRIPTIONS_PROTOCOL_FK)
                .join(ProtocolDetails).onKey(PROTOCOLS_ACTIVE_DETAIL_FK)
                .where(ProtocolDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ProtocolDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .orderBy(ProtocolDetails.SORT_ORDER, ProtocolDetails.PROTOCOL_NAME);

        return protocolDescriptionFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY,
                session.applyLimit(query, ProtocolDescriptionFactory.class));
    }

    public long countProtocolDescriptionsByLanguage(Language language) {
        return session.getDslContext()
                .selectCount()
                .from(ProtocolDescriptions)
                .join(Protocols).onKey(PROTOCOL_DESCRIPTIONS_PROTOCOL_FK)
                .join(ProtocolDetails).onKey(PROTOCOLS_ACTIVE_DETAIL_FK)
                .where(ProtocolDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ProtocolDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ProtocolDescription getBestProtocolDescriptionEntity(Protocol protocol, Language language) {
        var protocolDescription = getProtocolDescription(protocol, language);

        if(protocolDescription == null && !language.getIsDefault()) {
            protocolDescription = getProtocolDescription(protocol, partyControl.getDefaultLanguage());
        }

        return protocolDescription;
    }

    public String getBestProtocolDescription(Protocol protocol, Language language) {
        var protocolDescription = getBestProtocolDescriptionEntity(protocol, language);

        return protocolDescription == null ? protocol.getLastDetail().getProtocolName() : protocolDescription.getDescription();
    }

    public ProtocolDescriptionTransfer getProtocolDescriptionTransfer(UserVisit userVisit, ProtocolDescription protocolDescription) {
        return protocolDescriptionTransferCache.getProtocolDescriptionTransfer(userVisit, protocolDescription);
    }

    public List<ProtocolDescriptionTransfer> getProtocolDescriptionTransfers(UserVisit userVisit,
            Collection<ProtocolDescription> protocolDescriptions) {
        List<ProtocolDescriptionTransfer> protocolDescriptionTransfers = new ArrayList<>(protocolDescriptions.size());

        protocolDescriptions.forEach((protocolDescription) ->
                protocolDescriptionTransfers.add(getProtocolDescriptionTransfer(userVisit, protocolDescription))
        );

        return protocolDescriptionTransfers;
    }

    public List<ProtocolDescriptionTransfer> getProtocolDescriptionTransfersByProtocol(UserVisit userVisit, Protocol protocol) {
        return getProtocolDescriptionTransfers(userVisit, getProtocolDescriptionsByProtocol(protocol));
    }

    public void updateProtocolDescriptionFromValue(ProtocolDescriptionValue protocolDescriptionValue, BasePK updatedBy) {
        if(protocolDescriptionValue.hasBeenModified()) {
            var protocolDescription = protocolDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    protocolDescriptionValue.getPrimaryKey());

            protocolDescription.setThruTime(session.getStartTime());
            protocolDescription.store();

            var protocol = protocolDescription.getProtocol();
            var language = protocolDescription.getLanguage();
            var description = protocolDescriptionValue.getDescription();

            protocolDescription = protocolDescriptionFactory.create(protocol, language, description,
                    session.getStartTime(), Session.MAX_TIME);

            sendEvent(protocol.getPrimaryKey(), EventTypes.MODIFY, protocolDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteProtocolDescription(ProtocolDescription protocolDescription, BasePK deletedBy) {
        protocolDescription.setThruTime(session.getStartTime());

        sendEvent(protocolDescription.getProtocolPK(), EventTypes.MODIFY, protocolDescription.getPrimaryKey(), EventTypes.DELETE, deletedBy);

    }

    public void deleteProtocolDescriptionsByProtocol(Protocol protocol, BasePK deletedBy) {
        var protocolDescriptions = getProtocolDescriptionsByProtocolForUpdate(protocol);

        protocolDescriptions.forEach((protocolDescription) ->
                deleteProtocolDescription(protocolDescription, deletedBy)
        );
    }

    // --------------------------------------------------------------------------------
    //   Services
    // --------------------------------------------------------------------------------

    @Inject
    protected ServiceDetailFactory serviceDetailFactory;

    @Inject
    protected ServiceFactory serviceFactory;

    @Inject
    ServiceTransferCache serviceTransferCache;

    public Service createService(String serviceName, Integer port, Protocol protocol, Boolean isDefault, Integer sortOrder, BasePK createdBy) {
        var defaultService = getDefaultService();
        var defaultFound = defaultService != null;

        if(defaultFound && isDefault) {
            var defaultServiceDetailValue = getDefaultServiceDetailValueForUpdate();

            defaultServiceDetailValue.setIsDefault(false);
            updateServiceFromValue(defaultServiceDetailValue, false, createdBy);
        } else if(!defaultFound) {
            isDefault = true;
        }

        var service = serviceFactory.create();
        var serviceDetail = serviceDetailFactory.create(service, serviceName, port, protocol, isDefault, sortOrder,
                session.getStartTime(), Session.MAX_TIME);

        // Convert to R/W
        service = serviceFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                service.getPrimaryKey());
        service.setActiveDetail(serviceDetail);
        service.setLastDetail(serviceDetail);
        service.store();

        sendEvent(service.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return service;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.Service */
    public Service getServiceByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ServicePK(entityInstance.getEntityUniqueId());

        return serviceFactory.getEntityFromPK(entityPermission, pk);
    }

    public Service getServiceByEntityInstance(EntityInstance entityInstance) {
        return getServiceByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public Service getServiceByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getServiceByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countServices() {
        return session.getDslContext()
                .selectCount()
                .from(Services)
                .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public Service getServiceByName(String serviceName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Services.fields())
                .from(Services)
                .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                .where(ServiceDetails.SERVICE_NAME.eq(serviceName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serviceFactory.getEntityFromQuery(entityPermission, query);
    }

    public Service getServiceByName(String serviceName) {
        return getServiceByName(serviceName, EntityPermission.READ_ONLY);
    }

    public Service getServiceByNameForUpdate(String serviceName) {
        return getServiceByName(serviceName, EntityPermission.READ_WRITE);
    }

    public ServiceDetailValue getServiceDetailValueForUpdate(Service service) {
        return service == null? null: service.getLastDetailForUpdate().getServiceDetailValue().clone();
    }

    public ServiceDetailValue getServiceDetailValueByNameForUpdate(String serviceName) {
        return getServiceDetailValueForUpdate(getServiceByNameForUpdate(serviceName));
    }

    private Service getDefaultService(EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Services.fields())
                .from(Services)
                .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                .where(ServiceDetails.IS_DEFAULT.eq(true));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serviceFactory.getEntityFromQuery(entityPermission, query);
    }

    public Service getDefaultService() {
        return getDefaultService(EntityPermission.READ_ONLY);
    }

    public Service getDefaultServiceForUpdate() {
        return getDefaultService(EntityPermission.READ_WRITE);
    }

    public ServiceDetailValue getDefaultServiceDetailValueForUpdate() {
        return getDefaultServiceForUpdate().getLastDetailForUpdate().getServiceDetailValue().clone();
    }

    private List<Service> getServices(EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(Services.fields())
                    .from(Services)
                    .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                    .orderBy(ServiceDetails.SORT_ORDER, ServiceDetails.SERVICE_NAME),
                    ServiceFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(Services.fields())
                    .from(Services)
                    .where(Services.ACTIVE_DETAIL.isNotNull())
                    .forUpdate();
        };

        return serviceFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<Service> getServices() {
        return getServices(EntityPermission.READ_ONLY);
    }

    public List<Service> getServicesForUpdate() {
        return getServices(EntityPermission.READ_WRITE);
    }

    private List<Service> getServicesByProtocol(Protocol protocol, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(Services.fields())
                    .from(Services)
                    .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                    .where(ServiceDetails.PROTOCOL.eq(protocol.getPrimaryKey()))
                    .orderBy(ServiceDetails.SORT_ORDER, ServiceDetails.SERVICE_NAME),
                    ServiceFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(Services.fields())
                    .from(Services)
                    .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                    .where(ServiceDetails.PROTOCOL.eq(protocol.getPrimaryKey()))
                    .forUpdate();
        };

        return serviceFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public long countServicesByProtocol(Protocol protocol) {
        return session.getDslContext()
                .selectCount()
                .from(Services)
                .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                .where(ServiceDetails.PROTOCOL.eq(protocol.getPrimaryKey()))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<Service> getServicesByProtocol(Protocol protocol) {
        return getServicesByProtocol(protocol, EntityPermission.READ_ONLY);
    }

    public List<Service> getServicesByProtocolForUpdate(Protocol protocol) {
        return getServicesByProtocol(protocol, EntityPermission.READ_WRITE);
    }

    public ServiceTransfer getServiceTransfer(UserVisit userVisit, Service service) {
        return serviceTransferCache.getServiceTransfer(userVisit, service);
    }

    public List<ServiceTransfer> getServiceTransfers(UserVisit userVisit, Collection<Service> services) {
        List<ServiceTransfer> serviceTransfers = new ArrayList<>(services.size());

        services.forEach((service) ->
                serviceTransfers.add(serviceTransferCache.getServiceTransfer(userVisit, service))
        );

        return serviceTransfers;
    }

    public List<ServiceTransfer> getServiceTransfers(UserVisit userVisit) {
        return getServiceTransfers(userVisit, getServices());
    }

    public ServiceChoicesBean getServiceChoices(String defaultServiceChoice, Language language, boolean allowNullChoice) {
        var services = getServices();
        var size = services.size();
        var labels = new ArrayList<String>(size);
        var values = new ArrayList<String>(size);
        String defaultValue = null;

        if(allowNullChoice) {
            labels.add("");
            values.add("");

            if(defaultServiceChoice == null) {
                defaultValue = "";
            }
        }

        for(var service : services) {
            var serviceDetail = service.getLastDetail();

            var label = getBestServiceDescription(service, language);
            var value = serviceDetail.getServiceName();

            labels.add(label == null? value: label);
            values.add(value);

            var usingDefaultChoice = defaultServiceChoice != null && defaultServiceChoice.equals(value);
            if(usingDefaultChoice || (defaultValue == null && serviceDetail.getIsDefault())) {
                defaultValue = value;
            }
        }

        return new ServiceChoicesBean(labels, values, defaultValue);
    }

    private void updateServiceFromValue(ServiceDetailValue serviceDetailValue, boolean checkDefault, BasePK updatedBy) {
        if(serviceDetailValue.hasBeenModified()) {
            var service = serviceFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    serviceDetailValue.getServicePK());
            var serviceDetail = service.getActiveDetailForUpdate();

            serviceDetail.setThruTime(session.getStartTime());
            serviceDetail.store();

            var servicePK = serviceDetail.getServicePK(); // Not updated
            var serviceName = serviceDetailValue.getServiceName();
            var port = serviceDetailValue.getPort();
            var protocolPK = serviceDetailValue.getProtocolPK();
            var isDefault = serviceDetailValue.getIsDefault();
            var sortOrder = serviceDetailValue.getSortOrder();

            if(checkDefault) {
                var defaultService = getDefaultService();
                var defaultFound = defaultService != null && !defaultService.equals(service);

                if(isDefault && defaultFound) {
                    // If I'm the default, and a default already existed...
                    var defaultServiceDetailValue = getDefaultServiceDetailValueForUpdate();

                    defaultServiceDetailValue.setIsDefault(false);
                    updateServiceFromValue(defaultServiceDetailValue, false, updatedBy);
                } else if(!isDefault && !defaultFound) {
                    // If I'm not the default, and no other default exists...
                    isDefault = true;
                }
            }

            serviceDetail = serviceDetailFactory.create(servicePK, serviceName, port, protocolPK, isDefault, sortOrder, session.getStartTime(),
                    Session.MAX_TIME);

            service.setActiveDetail(serviceDetail);
            service.setLastDetail(serviceDetail);

            sendEvent(servicePK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void updateServiceFromValue(ServiceDetailValue serviceDetailValue, BasePK updatedBy) {
        updateServiceFromValue(serviceDetailValue, true, updatedBy);
    }

    private void deleteService(Service service, boolean checkDefault, BasePK deletedBy) {
        var serviceDetail = service.getLastDetailForUpdate();

        contentControl.deleteContentWebAddressCorsPoliciesByService(service, deletedBy);
        deleteServerServicesByService(service, deletedBy);
        deleteServiceDescriptionsByService(service, deletedBy);

        serviceDetail.setThruTime(session.getStartTime());
        service.setActiveDetail(null);
        service.store();

        if(checkDefault) {
            // Check for default, and pick one if necessary
            var defaultService = getDefaultService();

            if(defaultService == null) {
                var services = getServicesForUpdate();

                if(!services.isEmpty()) {
                    var iter = services.iterator();
                    if(iter.hasNext()) {
                        defaultService = iter.next();
                    }
                    var serviceDetailValue = Objects.requireNonNull(defaultService).getLastDetailForUpdate().getServiceDetailValue().clone();

                    serviceDetailValue.setIsDefault(true);
                    updateServiceFromValue(serviceDetailValue, false, deletedBy);
                }
            }
        }

        sendEvent(service.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteService(Service service, BasePK deletedBy) {
        deleteService(service, true, deletedBy);
    }

    private void deleteServices(List<Service> services, boolean checkDefault, BasePK deletedBy) {
        services.forEach((service) -> deleteService(service, checkDefault, deletedBy));
    }

    public void deleteServices(List<Service> services, BasePK deletedBy) {
        deleteServices(services, true, deletedBy);
    }

    public void deleteServicesByProtocol(Protocol protocol, BasePK deletedBy) {
        deleteServices(getServicesByProtocolForUpdate(protocol), deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Service Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected ServiceDescriptionFactory serviceDescriptionFactory;

    @Inject
    ServiceDescriptionTransferCache serviceDescriptionTransferCache;

    public ServiceDescription createServiceDescription(Service service, Language language, String description, BasePK createdBy) {
        var serviceDescription = serviceDescriptionFactory.create(service, language, description,
                session.getStartTime(), Session.MAX_TIME);

        sendEvent(service.getPrimaryKey(), EventTypes.MODIFY, serviceDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return serviceDescription;
    }

    private ServiceDescription getServiceDescription(Service service, Language language, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ServiceDescriptions.fields())
                .from(ServiceDescriptions)
                .where(ServiceDescriptions.SERVICE.eq(service.getPrimaryKey()),
                        ServiceDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ServiceDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serviceDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ServiceDescription getServiceDescription(Service service, Language language) {
        return getServiceDescription(service, language, EntityPermission.READ_ONLY);
    }

    public ServiceDescription getServiceDescriptionForUpdate(Service service, Language language) {
        return getServiceDescription(service, language, EntityPermission.READ_WRITE);
    }

    public ServiceDescriptionValue getServiceDescriptionValue(ServiceDescription serviceDescription) {
        return serviceDescription == null? null: serviceDescription.getServiceDescriptionValue().clone();
    }

    public ServiceDescriptionValue getServiceDescriptionValueForUpdate(Service service, Language language) {
        return getServiceDescriptionValue(getServiceDescriptionForUpdate(service, language));
    }

    private List<ServiceDescription> getServiceDescriptionsByService(Service service, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ServiceDescriptions.fields())
                    .from(ServiceDescriptions)
                    .join(Languages).onKey(SERVICE_DESCRIPTIONS_LANGUAGE_FK)
                    .where(ServiceDescriptions.SERVICE.eq(service.getPrimaryKey()),
                            ServiceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME),
                    ServiceDescriptionFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ServiceDescriptions.fields())
                    .from(ServiceDescriptions)
                    .where(ServiceDescriptions.SERVICE.eq(service.getPrimaryKey()),
                            ServiceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return serviceDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ServiceDescription> getServiceDescriptionsByService(Service service) {
        return getServiceDescriptionsByService(service, EntityPermission.READ_ONLY);
    }

    public List<ServiceDescription> getServiceDescriptionsByServiceForUpdate(Service service) {
        return getServiceDescriptionsByService(service, EntityPermission.READ_WRITE);
    }

    public long countServiceDescriptionsByService(Service service) {
        return session.getDslContext()
                .selectCount()
                .from(ServiceDescriptions)
                .where(ServiceDescriptions.SERVICE.eq(service.getPrimaryKey()),
                        ServiceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ServiceDescription> getServiceDescriptionsByLanguage(Language language) {
        var query = session.getDslContext()
                .select(ServiceDescriptions.fields())
                .from(ServiceDescriptions)
                .join(Services).onKey(SERVICE_DESCRIPTIONS_SERVICE_FK)
                .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                .where(ServiceDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ServiceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .orderBy(ServiceDetails.SORT_ORDER, ServiceDetails.SERVICE_NAME);

        return serviceDescriptionFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY,
                session.applyLimit(query, ServiceDescriptionFactory.class));
    }

    public long countServiceDescriptionsByLanguage(Language language) {
        return session.getDslContext()
                .selectCount()
                .from(ServiceDescriptions)
                .join(Services).onKey(SERVICE_DESCRIPTIONS_SERVICE_FK)
                .join(ServiceDetails).onKey(SERVICES_ACTIVE_DETAIL_FK)
                .where(ServiceDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ServiceDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ServiceDescription getBestServiceDescriptionEntity(Service service, Language language) {
        var serviceDescription = getServiceDescription(service, language);

        if(serviceDescription == null && !language.getIsDefault()) {
            serviceDescription = getServiceDescription(service, partyControl.getDefaultLanguage());
        }

        return serviceDescription;
    }

    public String getBestServiceDescription(Service service, Language language) {
        var serviceDescription = getBestServiceDescriptionEntity(service, language);

        return serviceDescription == null ? service.getLastDetail().getServiceName() : serviceDescription.getDescription();
    }

    public ServiceDescriptionTransfer getServiceDescriptionTransfer(UserVisit userVisit, ServiceDescription serviceDescription) {
        return serviceDescriptionTransferCache.getServiceDescriptionTransfer(userVisit, serviceDescription);
    }

    public List<ServiceDescriptionTransfer> getServiceDescriptionTransfers(UserVisit userVisit,
            Collection<ServiceDescription> serviceDescriptions) {
        List<ServiceDescriptionTransfer> serviceDescriptionTransfers = new ArrayList<>(serviceDescriptions.size());

        serviceDescriptions.forEach((serviceDescription) ->
                serviceDescriptionTransfers.add(getServiceDescriptionTransfer(userVisit, serviceDescription))
        );

        return serviceDescriptionTransfers;
    }

    public List<ServiceDescriptionTransfer> getServiceDescriptionTransfersByService(UserVisit userVisit, Service service) {
        return getServiceDescriptionTransfers(userVisit, getServiceDescriptionsByService(service));
    }

    public void updateServiceDescriptionFromValue(ServiceDescriptionValue serviceDescriptionValue, BasePK updatedBy) {
        if(serviceDescriptionValue.hasBeenModified()) {
            var serviceDescription = serviceDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    serviceDescriptionValue.getPrimaryKey());

            serviceDescription.setThruTime(session.getStartTime());
            serviceDescription.store();

            var service = serviceDescription.getService();
            var language = serviceDescription.getLanguage();
            var description = serviceDescriptionValue.getDescription();

            serviceDescription = serviceDescriptionFactory.create(service, language, description,
                    session.getStartTime(), Session.MAX_TIME);

            sendEvent(service.getPrimaryKey(), EventTypes.MODIFY, serviceDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteServiceDescription(ServiceDescription serviceDescription, BasePK deletedBy) {
        serviceDescription.setThruTime(session.getStartTime());

        sendEvent(serviceDescription.getServicePK(), EventTypes.MODIFY, serviceDescription.getPrimaryKey(), EventTypes.DELETE, deletedBy);

    }

    public void deleteServiceDescriptionsByService(Service service, BasePK deletedBy) {
        var serviceDescriptions = getServiceDescriptionsByServiceForUpdate(service);

        serviceDescriptions.forEach((serviceDescription) ->
                deleteServiceDescription(serviceDescription, deletedBy)
        );
    }

    // --------------------------------------------------------------------------------
    //   Servers
    // --------------------------------------------------------------------------------

    @Inject
    protected ServerDetailFactory serverDetailFactory;

    @Inject
    protected ServerFactory serverFactory;

    @Inject
    ServerTransferCache serverTransferCache;

    public Server createServer(String serverName, Boolean isDefault, Integer sortOrder, BasePK createdBy) {
        var defaultServer = getDefaultServer();
        var defaultFound = defaultServer != null;

        if(defaultFound && isDefault) {
            var defaultServerDetailValue = getDefaultServerDetailValueForUpdate();

            defaultServerDetailValue.setIsDefault(false);
            updateServerFromValue(defaultServerDetailValue, false, createdBy);
        } else if(!defaultFound) {
            isDefault = true;
        }

        var server = serverFactory.create();
        var serverDetail = serverDetailFactory.create(server, serverName, isDefault, sortOrder, session.getStartTime(),
                Session.MAX_TIME);

        // Convert to R/W
        server = serverFactory.getEntityFromPK(EntityPermission.READ_WRITE, server.getPrimaryKey());
        server.setActiveDetail(serverDetail);
        server.setLastDetail(serverDetail);
        server.store();

        sendEvent(server.getPrimaryKey(), EventTypes.CREATE, null, null, createdBy);

        return server;
    }

    /** Assume that the entityInstance passed to this function is a ECHO_THREE.Server */
    public Server getServerByEntityInstance(EntityInstance entityInstance, EntityPermission entityPermission) {
        var pk = new ServerPK(entityInstance.getEntityUniqueId());

        return serverFactory.getEntityFromPK(entityPermission, pk);
    }

    public Server getServerByEntityInstance(EntityInstance entityInstance) {
        return getServerByEntityInstance(entityInstance, EntityPermission.READ_ONLY);
    }

    public Server getServerByEntityInstanceForUpdate(EntityInstance entityInstance) {
        return getServerByEntityInstance(entityInstance, EntityPermission.READ_WRITE);
    }

    public long countServers() {
        return session.getDslContext()
                .selectCount()
                .from(Servers)
                .join(ServerDetails).onKey(SERVERS_ACTIVE_DETAIL_FK)
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public Server getServerByName(String serverName, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Servers.fields())
                .from(Servers)
                .join(ServerDetails).onKey(SERVERS_ACTIVE_DETAIL_FK)
                .where(ServerDetails.SERVER_NAME.eq(serverName));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serverFactory.getEntityFromQuery(entityPermission, query);
    }

    public Server getServerByName(String serverName) {
        return getServerByName(serverName, EntityPermission.READ_ONLY);
    }

    public Server getServerByNameForUpdate(String serverName) {
        return getServerByName(serverName, EntityPermission.READ_WRITE);
    }

    public ServerDetailValue getServerDetailValueForUpdate(Server server) {
        return server == null? null: server.getLastDetailForUpdate().getServerDetailValue().clone();
    }

    public ServerDetailValue getServerDetailValueByNameForUpdate(String serverName) {
        return getServerDetailValueForUpdate(getServerByNameForUpdate(serverName));
    }

    private Server getDefaultServer(EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(Servers.fields())
                .from(Servers)
                .join(ServerDetails).onKey(SERVERS_ACTIVE_DETAIL_FK)
                .where(ServerDetails.IS_DEFAULT.eq(true));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serverFactory.getEntityFromQuery(entityPermission, query);
    }

    public Server getDefaultServer() {
        return getDefaultServer(EntityPermission.READ_ONLY);
    }

    public Server getDefaultServerForUpdate() {
        return getDefaultServer(EntityPermission.READ_WRITE);
    }

    public ServerDetailValue getDefaultServerDetailValueForUpdate() {
        return getDefaultServerForUpdate().getLastDetailForUpdate().getServerDetailValue().clone();
    }

    private List<Server> getServers(EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(Servers.fields())
                    .from(Servers)
                    .join(ServerDetails).onKey(SERVERS_ACTIVE_DETAIL_FK)
                    .orderBy(ServerDetails.SORT_ORDER, ServerDetails.SERVER_NAME),
                    ServerFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(Servers.fields())
                    .from(Servers)
                    .where(Servers.ACTIVE_DETAIL.isNotNull())
                    .forUpdate();
        };

        return serverFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<Server> getServers() {
        return getServers(EntityPermission.READ_ONLY);
    }

    public List<Server> getServersForUpdate() {
        return getServers(EntityPermission.READ_WRITE);
    }

    public ServerTransfer getServerTransfer(UserVisit userVisit, Server server) {
        return serverTransferCache.getServerTransfer(userVisit, server);
    }

    public List<ServerTransfer> getServerTransfers(UserVisit userVisit, Collection<Server> servers) {
        List<ServerTransfer> serverTransfers = new ArrayList<>(servers.size());

        servers.forEach((server) ->
                serverTransfers.add(serverTransferCache.getServerTransfer(userVisit, server))
        );

        return serverTransfers;
    }

    public List<ServerTransfer> getServerTransfers(UserVisit userVisit) {
        return getServerTransfers(userVisit, getServers());
    }

    public ServerChoicesBean getServerChoices(String defaultServerChoice, Language language, boolean allowNullChoice) {
        var servers = getServers();
        var size = servers.size();
        var labels = new ArrayList<String>(size);
        var values = new ArrayList<String>(size);
        String defaultValue = null;

        if(allowNullChoice) {
            labels.add("");
            values.add("");

            if(defaultServerChoice == null) {
                defaultValue = "";
            }
        }

        for(var server : servers) {
            var serverDetail = server.getLastDetail();

            var label = getBestServerDescription(server, language);
            var value = serverDetail.getServerName();

            labels.add(label == null? value: label);
            values.add(value);

            var usingDefaultChoice = defaultServerChoice != null && defaultServerChoice.equals(value);
            if(usingDefaultChoice || (defaultValue == null && serverDetail.getIsDefault())) {
                defaultValue = value;
            }
        }

        return new ServerChoicesBean(labels, values, defaultValue);
    }

    private void updateServerFromValue(ServerDetailValue serverDetailValue, boolean checkDefault, BasePK updatedBy) {
        if(serverDetailValue.hasBeenModified()) {
            var server = serverFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    serverDetailValue.getServerPK());
            var serverDetail = server.getActiveDetailForUpdate();

            serverDetail.setThruTime(session.getStartTime());
            serverDetail.store();

            var serverPK = serverDetail.getServerPK(); // Not updated
            var serverName = serverDetailValue.getServerName();
            var isDefault = serverDetailValue.getIsDefault();
            var sortOrder = serverDetailValue.getSortOrder();

            if(checkDefault) {
                var defaultServer = getDefaultServer();
                var defaultFound = defaultServer != null && !defaultServer.equals(server);

                if(isDefault && defaultFound) {
                    // If I'm the default, and a default already existed...
                    var defaultServerDetailValue = getDefaultServerDetailValueForUpdate();

                    defaultServerDetailValue.setIsDefault(false);
                    updateServerFromValue(defaultServerDetailValue, false, updatedBy);
                } else if(!isDefault && !defaultFound) {
                    // If I'm not the default, and no other default exists...
                    isDefault = true;
                }
            }

            serverDetail = serverDetailFactory.create(serverPK, serverName, isDefault, sortOrder, session.getStartTime(),
                    Session.MAX_TIME);

            server.setActiveDetail(serverDetail);
            server.setLastDetail(serverDetail);

            sendEvent(serverPK, EventTypes.MODIFY, null, null, updatedBy);
        }
    }

    public void updateServerFromValue(ServerDetailValue serverDetailValue, BasePK updatedBy) {
        updateServerFromValue(serverDetailValue, true, updatedBy);
    }

    private void deleteServer(Server server, boolean checkDefault, BasePK deletedBy) {
        var serverDetail = server.getLastDetailForUpdate();

        deleteServerServicesByServer(server, deletedBy);
        contentControl.deleteContentWebAddressServersByServer(server, deletedBy);
        deleteServerDescriptionsByServer(server, deletedBy);

        serverDetail.setThruTime(session.getStartTime());
        server.setActiveDetail(null);
        server.store();

        if(checkDefault) {
            // Check for default, and pick one if necessary
            var defaultServer = getDefaultServer();

            if(defaultServer == null) {
                var servers = getServersForUpdate();

                if(!servers.isEmpty()) {
                    var iter = servers.iterator();
                    if(iter.hasNext()) {
                        defaultServer = iter.next();
                    }
                    var serverDetailValue = Objects.requireNonNull(defaultServer).getLastDetailForUpdate().getServerDetailValue().clone();

                    serverDetailValue.setIsDefault(true);
                    updateServerFromValue(serverDetailValue, false, deletedBy);
                }
            }
        }

        sendEvent(server.getPrimaryKey(), EventTypes.DELETE, null, null, deletedBy);
    }

    public void deleteServer(Server server, BasePK deletedBy) {
        deleteServer(server, true, deletedBy);
    }

    private void deleteServers(List<Server> servers, boolean checkDefault, BasePK deletedBy) {
        servers.forEach((server) -> deleteServer(server, checkDefault, deletedBy));
    }

    public void deleteServers(List<Server> servers, BasePK deletedBy) {
        deleteServers(servers, true, deletedBy);
    }

    // --------------------------------------------------------------------------------
    //   Server Descriptions
    // --------------------------------------------------------------------------------

    @Inject
    protected ServerDescriptionFactory serverDescriptionFactory;

    @Inject
    ServerDescriptionTransferCache serverDescriptionTransferCache;

    public ServerDescription createServerDescription(Server server, Language language, String description, BasePK createdBy) {
        var serverDescription = serverDescriptionFactory.create(server, language, description,
                session.getStartTime(), Session.MAX_TIME);

        sendEvent(server.getPrimaryKey(), EventTypes.MODIFY, serverDescription.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return serverDescription;
    }

    private ServerDescription getServerDescription(Server server, Language language, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ServerDescriptions.fields())
                .from(ServerDescriptions)
                .where(ServerDescriptions.SERVER.eq(server.getPrimaryKey()),
                        ServerDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ServerDescriptions.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serverDescriptionFactory.getEntityFromQuery(entityPermission, query);
    }

    public ServerDescription getServerDescription(Server server, Language language) {
        return getServerDescription(server, language, EntityPermission.READ_ONLY);
    }

    public ServerDescription getServerDescriptionForUpdate(Server server, Language language) {
        return getServerDescription(server, language, EntityPermission.READ_WRITE);
    }

    public ServerDescriptionValue getServerDescriptionValue(ServerDescription serverDescription) {
        return serverDescription == null? null: serverDescription.getServerDescriptionValue().clone();
    }

    public ServerDescriptionValue getServerDescriptionValueForUpdate(Server server, Language language) {
        return getServerDescriptionValue(getServerDescriptionForUpdate(server, language));
    }

    private List<ServerDescription> getServerDescriptionsByServer(Server server, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ServerDescriptions.fields())
                    .from(ServerDescriptions)
                    .join(Languages).onKey(SERVER_DESCRIPTIONS_LANGUAGE_FK)
                    .where(ServerDescriptions.SERVER.eq(server.getPrimaryKey()),
                            ServerDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(Languages.SORT_ORDER, Languages.LANGUAGE_ISO_NAME),
                    ServerDescriptionFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ServerDescriptions.fields())
                    .from(ServerDescriptions)
                    .where(ServerDescriptions.SERVER.eq(server.getPrimaryKey()),
                            ServerDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return serverDescriptionFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ServerDescription> getServerDescriptionsByServer(Server server) {
        return getServerDescriptionsByServer(server, EntityPermission.READ_ONLY);
    }

    public List<ServerDescription> getServerDescriptionsByServerForUpdate(Server server) {
        return getServerDescriptionsByServer(server, EntityPermission.READ_WRITE);
    }

    public long countServerDescriptionsByServer(Server server) {
        return session.getDslContext()
                .selectCount()
                .from(ServerDescriptions)
                .where(ServerDescriptions.SERVER.eq(server.getPrimaryKey()),
                        ServerDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public List<ServerDescription> getServerDescriptionsByLanguage(Language language) {
        var query = session.getDslContext()
                .select(ServerDescriptions.fields())
                .from(ServerDescriptions)
                .join(Servers).onKey(SERVER_DESCRIPTIONS_SERVER_FK)
                .join(ServerDetails).onKey(SERVERS_LAST_DETAIL_FK)
                .where(ServerDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ServerDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .orderBy(ServerDetails.SORT_ORDER, ServerDetails.SERVER_NAME);

        return serverDescriptionFactory.getEntitiesFromQuery(EntityPermission.READ_ONLY,
                session.applyLimit(query, ServerDescriptionFactory.class));
    }

    public long countServerDescriptionsByLanguage(Language language) {
        return session.getDslContext()
                .selectCount()
                .from(ServerDescriptions)
                .where(ServerDescriptions.LANGUAGE.eq(language.getPrimaryKey()),
                        ServerDescriptions.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ServerDescription getBestServerDescriptionEntity(Server server, Language language) {
        var serverDescription = getServerDescription(server, language);

        if(serverDescription == null && !language.getIsDefault()) {
            serverDescription = getServerDescription(server, partyControl.getDefaultLanguage());
        }

        return serverDescription;
    }

    public String getBestServerDescription(Server server, Language language) {
        var serverDescription = getBestServerDescriptionEntity(server, language);

        return serverDescription == null ? server.getLastDetail().getServerName() : serverDescription.getDescription();
    }

    public ServerDescriptionTransfer getServerDescriptionTransfer(UserVisit userVisit, ServerDescription serverDescription) {
        return serverDescriptionTransferCache.getServerDescriptionTransfer(userVisit, serverDescription);
    }

    public List<ServerDescriptionTransfer> getServerDescriptionTransfers(UserVisit userVisit,
            Collection<ServerDescription> serverDescriptions) {
        List<ServerDescriptionTransfer> serverDescriptionTransfers = new ArrayList<>(serverDescriptions.size());

        serverDescriptions.forEach((serverDescription) ->
                serverDescriptionTransfers.add(getServerDescriptionTransfer(userVisit, serverDescription))
        );

        return serverDescriptionTransfers;
    }

    public List<ServerDescriptionTransfer> getServerDescriptionTransfersByServer(UserVisit userVisit, Server server) {
        return getServerDescriptionTransfers(userVisit, getServerDescriptionsByServer(server));
    }

    public void updateServerDescriptionFromValue(ServerDescriptionValue serverDescriptionValue, BasePK updatedBy) {
        if(serverDescriptionValue.hasBeenModified()) {
            var serverDescription = serverDescriptionFactory.getEntityFromPK(EntityPermission.READ_WRITE,
                    serverDescriptionValue.getPrimaryKey());

            serverDescription.setThruTime(session.getStartTime());
            serverDescription.store();

            var server = serverDescription.getServer();
            var language = serverDescription.getLanguage();
            var description = serverDescriptionValue.getDescription();

            serverDescription = serverDescriptionFactory.create(server, language, description,
                    session.getStartTime(), Session.MAX_TIME);

            sendEvent(server.getPrimaryKey(), EventTypes.MODIFY, serverDescription.getPrimaryKey(), EventTypes.MODIFY, updatedBy);
        }
    }

    public void deleteServerDescription(ServerDescription serverDescription, BasePK deletedBy) {
        serverDescription.setThruTime(session.getStartTime());

        sendEvent(serverDescription.getServerPK(), EventTypes.MODIFY, serverDescription.getPrimaryKey(), EventTypes.DELETE, deletedBy);

    }

    public void deleteServerDescriptionsByServer(Server server, BasePK deletedBy) {
        var serverDescriptions = getServerDescriptionsByServerForUpdate(server);

        serverDescriptions.forEach((serverDescription) ->
                deleteServerDescription(serverDescription, deletedBy)
        );
    }

    // --------------------------------------------------------------------------------
    //   Server Services
    // --------------------------------------------------------------------------------

    @Inject
    protected ServerServiceFactory serverServiceFactory;

    @Inject
    ServerServiceTransferCache serverServiceTransferCache;

    public ServerService createServerService(Server server, Service service, BasePK createdBy) {
        var serverService = serverServiceFactory.create(server, service, session.getStartTime(), Session.MAX_TIME);

        sendEvent(server.getPrimaryKey(), EventTypes.MODIFY, serverService.getPrimaryKey(), EventTypes.CREATE, createdBy);

        return serverService;
    }

    public long countServerServicesByServer(final Server server) {
        return session.getDslContext()
                .selectCount()
                .from(ServerServices)
                .where(ServerServices.SERVER.eq(server.getPrimaryKey()),
                        ServerServices.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public long countServerServicesByService(final Service service) {
        return session.getDslContext()
                .selectCount()
                .from(ServerServices)
                .where(ServerServices.SERVICE.eq(service.getPrimaryKey()),
                        ServerServices.THRU_TIME.eq(Session.MAX_TIME))
                .fetchOptional(0, Long.class)
                .orElse(0L);
    }

    public ServerService getServerService(Server server, Service service, EntityPermission entityPermission) {
        var baseQuery = session.getDslContext()
                .select(ServerServices.fields())
                .from(ServerServices)
                .where(ServerServices.SERVER.eq(server.getPrimaryKey()),
                        ServerServices.SERVICE.eq(service.getPrimaryKey()),
                        ServerServices.THRU_TIME.eq(Session.MAX_TIME));

        var query = switch(entityPermission) {
            case READ_ONLY -> baseQuery;
            case READ_WRITE -> baseQuery.forUpdate();
        };

        return serverServiceFactory.getEntityFromQuery(entityPermission, query);
    }

    public ServerService getServerService(Server server, Service service) {
        return getServerService(server, service, EntityPermission.READ_ONLY);
    }

    public ServerService getServerServiceForUpdate(Server server, Service service) {
        return getServerService(server, service, EntityPermission.READ_WRITE);
    }

    public ServerServiceValue getServerServiceValue(ServerService serverService) {
        return serverService == null? null: serverService.getServerServiceValue().clone();
    }

    public ServerServiceValue getServerServiceValueForUpdate(Server server, Service service) {
        return getServerServiceValue(getServerServiceForUpdate(server, service));
    }

    private List<ServerService> getServerServicesByServer(Server server, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ServerServices.fields())
                    .from(ServerServices)
                    .join(Services).onKey(SERVER_SERVICES_SERVICE_FK)
                    .join(ServiceDetails).onKey(SERVICES_LAST_DETAIL_FK)
                    .where(ServerServices.SERVER.eq(server.getPrimaryKey()),
                            ServerServices.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(ServiceDetails.SORT_ORDER, ServiceDetails.SERVICE_NAME),
                    ServerServiceFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ServerServices.fields())
                    .from(ServerServices)
                    .where(ServerServices.SERVER.eq(server.getPrimaryKey()),
                            ServerServices.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return serverServiceFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ServerService> getServerServicesByServer(Server server) {
        return getServerServicesByServer(server, EntityPermission.READ_ONLY);
    }

    public List<ServerService> getServerServicesByServerForUpdate(Server server) {
        return getServerServicesByServer(server, EntityPermission.READ_WRITE);
    }

    private List<ServerService> getServerServicesByService(Service service, EntityPermission entityPermission) {
        var query = switch(entityPermission) {
            case READ_ONLY -> session.applyLimit(session.getDslContext()
                    .select(ServerServices.fields())
                    .from(ServerServices)
                    .join(Servers).onKey(SERVER_SERVICES_SERVER_FK)
                    .join(ServerDetails).onKey(SERVERS_LAST_DETAIL_FK)
                    .where(ServerServices.SERVICE.eq(service.getPrimaryKey()),
                            ServerServices.THRU_TIME.eq(Session.MAX_TIME))
                    .orderBy(ServerDetails.SORT_ORDER, ServerDetails.SERVER_NAME),
                    ServerServiceFactory.class);
            case READ_WRITE -> session.getDslContext()
                    .select(ServerServices.fields())
                    .from(ServerServices)
                    .where(ServerServices.SERVICE.eq(service.getPrimaryKey()),
                            ServerServices.THRU_TIME.eq(Session.MAX_TIME))
                    .forUpdate();
        };

        return serverServiceFactory.getEntitiesFromQuery(entityPermission, query);
    }

    public List<ServerService> getServerServicesByService(Service service) {
        return getServerServicesByService(service, EntityPermission.READ_ONLY);
    }

    public List<ServerService> getServerServicesByServiceForUpdate(Service service) {
        return getServerServicesByService(service, EntityPermission.READ_WRITE);
    }

    public ServerServiceTransfer getServerServiceTransfer(UserVisit userVisit, ServerService serverService) {
        return serverServiceTransferCache.getServerServiceTransfer(userVisit, serverService);
    }

    public List<ServerServiceTransfer> getServerServiceTransfers(UserVisit userVisit, Collection<ServerService> serverServices) {
        List<ServerServiceTransfer> serverServiceTransfers = new ArrayList<>(serverServices.size());

        serverServices.forEach((serverService) ->
                serverServiceTransfers.add(serverServiceTransferCache.getServerServiceTransfer(userVisit, serverService))
        );

        return serverServiceTransfers;
    }

    public List<ServerServiceTransfer> getServerServiceTransfersByServer(UserVisit userVisit, Server server) {
        return getServerServiceTransfers(userVisit, getServerServicesByServer(server));
    }

    public void deleteServerService(ServerService serverService, BasePK deletedBy) {
        scaleControl.deleteScalesByServerService(serverService, deletedBy);

        serverService.setThruTime(session.getStartTime());

        sendEvent(serverService.getServerPK(), EventTypes.MODIFY, serverService.getPrimaryKey(), EventTypes.DELETE, deletedBy);

    }

    public void deleteServerServices(List<ServerService> serverServices, BasePK deletedBy) {
        serverServices.forEach((serverService) ->
                deleteServerService(serverService, deletedBy)
        );
    }

    public void deleteServerServicesByServer(Server server, BasePK deletedBy) {
        deleteServerServices(getServerServicesByServerForUpdate(server), deletedBy);
    }

    public void deleteServerServicesByService(Service service, BasePK deletedBy) {
        deleteServerServices(getServerServicesByServiceForUpdate(service), deletedBy);
    }

}
