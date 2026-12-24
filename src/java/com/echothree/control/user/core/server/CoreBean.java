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

package com.echothree.control.user.core.server;

import com.echothree.control.user.core.common.CoreRemote;
import com.echothree.control.user.core.common.form.*;
import com.echothree.control.user.core.common.result.*;
import com.echothree.control.user.core.server.command.*;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.util.common.command.CommandResult;
import com.echothree.util.common.command.VoidResult;
import javax.ejb.Stateless;
import javax.enterprise.inject.spi.CDI;

@Stateless
public class CoreBean
        extends CoreFormsImpl
        implements CoreRemote, CoreLocal {
    
    // -------------------------------------------------------------------------
    //   Testing
    // -------------------------------------------------------------------------
    
    @Override
    public String ping() {
        return "CoreBean is alive!";
    }
    
    // -------------------------------------------------------------------------
    //   Base Keys
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<GenerateBaseKeysResult> generateBaseKeys(UserVisitPK userVisitPK) {
        return CDI.current().select(GenerateBaseKeysCommand.class).get().run(userVisitPK);
    }
    
    @Override
    public CommandResult<VoidResult> loadBaseKeys(UserVisitPK userVisitPK, LoadBaseKeysForm form) {
        return CDI.current().select(LoadBaseKeysCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<ChangeBaseKeysResult> changeBaseKeys(UserVisitPK userVisitPK, ChangeBaseKeysForm form) {
        return CDI.current().select(ChangeBaseKeysCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Base Encryption Keys
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<GetBaseEncryptionKeyResult> getBaseEncryptionKey(UserVisitPK userVisitPK, GetBaseEncryptionKeyForm form) {
        return CDI.current().select(GetBaseEncryptionKeyCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetBaseEncryptionKeysResult> getBaseEncryptionKeys(UserVisitPK userVisitPK, GetBaseEncryptionKeysForm form) {
        return CDI.current().select(GetBaseEncryptionKeysCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetBaseEncryptionKeyStatusChoicesResult> getBaseEncryptionKeyStatusChoices(UserVisitPK userVisitPK, GetBaseEncryptionKeyStatusChoicesForm form) {
        return CDI.current().select(GetBaseEncryptionKeyStatusChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setBaseEncryptionKeyStatus(UserVisitPK userVisitPK, SetBaseEncryptionKeyStatusForm form) {
        return CDI.current().select(SetBaseEncryptionKeyStatusCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Locks
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> lockEntity(UserVisitPK userVisitPK, LockEntityForm form) {
        return CDI.current().select(LockEntityCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> unlockEntity(UserVisitPK userVisitPK, UnlockEntityForm form) {
        return CDI.current().select(UnlockEntityCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> removedExpiredEntityLocks(UserVisitPK userVisitPK) {
        return CDI.current().select(RemovedExpiredEntityLocksCommand.class).get().run(userVisitPK);
    }
    
    // -------------------------------------------------------------------------
    //   Component Vendors
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateComponentVendorResult> createComponentVendor(UserVisitPK userVisitPK, CreateComponentVendorForm form) {
        return CDI.current().select(CreateComponentVendorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetComponentVendorResult> getComponentVendor(UserVisitPK userVisitPK, GetComponentVendorForm form) {
        return CDI.current().select(GetComponentVendorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetComponentVendorsResult> getComponentVendors(UserVisitPK userVisitPK, GetComponentVendorsForm form) {
        return CDI.current().select(GetComponentVendorsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditComponentVendorResult> editComponentVendor(UserVisitPK userVisitPK, EditComponentVendorForm form) {
        return CDI.current().select(EditComponentVendorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteComponentVendor(UserVisitPK userVisitPK, DeleteComponentVendorForm form) {
        return CDI.current().select(DeleteComponentVendorCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Types
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEntityTypeResult> createEntityType(UserVisitPK userVisitPK, CreateEntityTypeForm form) {
        return CDI.current().select(CreateEntityTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityTypeResult> getEntityType(UserVisitPK userVisitPK, GetEntityTypeForm form) {
        return CDI.current().select(GetEntityTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityTypesResult> getEntityTypes(UserVisitPK userVisitPK, GetEntityTypesForm form) {
        return CDI.current().select(GetEntityTypesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityTypeResult> editEntityType(UserVisitPK userVisitPK, EditEntityTypeForm form) {
        return CDI.current().select(EditEntityTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityType(UserVisitPK userVisitPK, DeleteEntityTypeForm form) {
        return CDI.current().select(DeleteEntityTypeCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Commands
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateCommandResult> createCommand(UserVisitPK userVisitPK, CreateCommandForm form) {
        return CDI.current().select(CreateCommandCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandResult> getCommand(UserVisitPK userVisitPK, GetCommandForm form) {
        return CDI.current().select(GetCommandCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandsResult> getCommands(UserVisitPK userVisitPK, GetCommandsForm form) {
        return CDI.current().select(GetCommandsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditCommandResult> editCommand(UserVisitPK userVisitPK, EditCommandForm form) {
        return CDI.current().select(EditCommandCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteCommand(UserVisitPK userVisitPK, DeleteCommandForm form) {
        return CDI.current().select(DeleteCommandCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Command Descriptions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createCommandDescription(UserVisitPK userVisitPK, CreateCommandDescriptionForm form) {
        return CDI.current().select(CreateCommandDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandDescriptionResult> getCommandDescription(UserVisitPK userVisitPK, GetCommandDescriptionForm form) {
        return CDI.current().select(GetCommandDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandDescriptionsResult> getCommandDescriptions(UserVisitPK userVisitPK, GetCommandDescriptionsForm form) {
        return CDI.current().select(GetCommandDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditCommandDescriptionResult> editCommandDescription(UserVisitPK userVisitPK, EditCommandDescriptionForm form) {
        return CDI.current().select(EditCommandDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteCommandDescription(UserVisitPK userVisitPK, DeleteCommandDescriptionForm form) {
        return CDI.current().select(DeleteCommandDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Command Message Types
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateCommandMessageTypeResult> createCommandMessageType(UserVisitPK userVisitPK, CreateCommandMessageTypeForm form) {
        return CDI.current().select(CreateCommandMessageTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandMessageTypeChoicesResult> getCommandMessageTypeChoices(UserVisitPK userVisitPK, GetCommandMessageTypeChoicesForm form) {
        return CDI.current().select(GetCommandMessageTypeChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandMessageTypeResult> getCommandMessageType(UserVisitPK userVisitPK, GetCommandMessageTypeForm form) {
        return CDI.current().select(GetCommandMessageTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandMessageTypesResult> getCommandMessageTypes(UserVisitPK userVisitPK, GetCommandMessageTypesForm form) {
        return CDI.current().select(GetCommandMessageTypesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultCommandMessageType(UserVisitPK userVisitPK, SetDefaultCommandMessageTypeForm form) {
        return CDI.current().select(SetDefaultCommandMessageTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditCommandMessageTypeResult> editCommandMessageType(UserVisitPK userVisitPK, EditCommandMessageTypeForm form) {
        return CDI.current().select(EditCommandMessageTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteCommandMessageType(UserVisitPK userVisitPK, DeleteCommandMessageTypeForm form) {
        return CDI.current().select(DeleteCommandMessageTypeCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Command Message Type Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createCommandMessageTypeDescription(UserVisitPK userVisitPK, CreateCommandMessageTypeDescriptionForm form) {
        return CDI.current().select(CreateCommandMessageTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandMessageTypeDescriptionResult> getCommandMessageTypeDescription(UserVisitPK userVisitPK, GetCommandMessageTypeDescriptionForm form) {
        return CDI.current().select(GetCommandMessageTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetCommandMessageTypeDescriptionsResult> getCommandMessageTypeDescriptions(UserVisitPK userVisitPK, GetCommandMessageTypeDescriptionsForm form) {
        return CDI.current().select(GetCommandMessageTypeDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditCommandMessageTypeDescriptionResult> editCommandMessageTypeDescription(UserVisitPK userVisitPK, EditCommandMessageTypeDescriptionForm form) {
        return CDI.current().select(EditCommandMessageTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteCommandMessageTypeDescription(UserVisitPK userVisitPK, DeleteCommandMessageTypeDescriptionForm form) {
        return CDI.current().select(DeleteCommandMessageTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Command Messages
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateCommandMessageResult> createCommandMessage(UserVisitPK userVisitPK, CreateCommandMessageForm form) {
        return CDI.current().select(CreateCommandMessageCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetCommandMessageResult> getCommandMessage(UserVisitPK userVisitPK, GetCommandMessageForm form) {
        return CDI.current().select(GetCommandMessageCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetCommandMessagesResult> getCommandMessages(UserVisitPK userVisitPK, GetCommandMessagesForm form) {
        return CDI.current().select(GetCommandMessagesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditCommandMessageResult> editCommandMessage(UserVisitPK userVisitPK, EditCommandMessageForm form) {
        return CDI.current().select(EditCommandMessageCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteCommandMessage(UserVisitPK userVisitPK, DeleteCommandMessageForm form) {
        return CDI.current().select(DeleteCommandMessageCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Command Message Translations
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createCommandMessageTranslation(UserVisitPK userVisitPK, CreateCommandMessageTranslationForm form) {
        return CDI.current().select(CreateCommandMessageTranslationCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetCommandMessageTranslationResult> getCommandMessageTranslation(UserVisitPK userVisitPK, GetCommandMessageTranslationForm form) {
        return CDI.current().select(GetCommandMessageTranslationCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetCommandMessageTranslationsResult> getCommandMessageTranslations(UserVisitPK userVisitPK, GetCommandMessageTranslationsForm form) {
        return CDI.current().select(GetCommandMessageTranslationsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditCommandMessageTranslationResult> editCommandMessageTranslation(UserVisitPK userVisitPK, EditCommandMessageTranslationForm form) {
        return CDI.current().select(EditCommandMessageTranslationCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteCommandMessageTranslation(UserVisitPK userVisitPK, DeleteCommandMessageTranslationForm form) {
        return CDI.current().select(DeleteCommandMessageTranslationCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Entity Instances
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateEntityInstanceResult> createEntityInstance(UserVisitPK userVisitPK, CreateEntityInstanceForm form) {
        return CDI.current().select(CreateEntityInstanceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityInstanceResult> getEntityInstance(UserVisitPK userVisitPK, GetEntityInstanceForm form) {
        return CDI.current().select(GetEntityInstanceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityInstancesResult> getEntityInstances(UserVisitPK userVisitPK, GetEntityInstancesForm form) {
        return CDI.current().select(GetEntityInstancesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityInstanceResult> editEntityInstance(UserVisitPK userVisitPK, EditEntityInstanceForm form) {
        return CDI.current().select(EditEntityInstanceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityInstance(UserVisitPK userVisitPK, DeleteEntityInstanceForm form) {
        return CDI.current().select(DeleteEntityInstanceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> removeEntityInstance(UserVisitPK userVisitPK, RemoveEntityInstanceForm form) {
        return CDI.current().select(RemoveEntityInstanceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GenerateUuidResult> generateUuid(UserVisitPK userVisitPK, GenerateUuidForm form) {
        return CDI.current().select(GenerateUuidCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Entity Instance Descriptions
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityInstanceDescription(UserVisitPK userVisitPK, CreateEntityInstanceDescriptionForm form) {
        return CDI.current().select(CreateEntityInstanceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityInstanceDescriptionResult> getEntityInstanceDescription(UserVisitPK userVisitPK, GetEntityInstanceDescriptionForm form) {
        return CDI.current().select(GetEntityInstanceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityInstanceDescriptionsResult> getEntityInstanceDescriptions(UserVisitPK userVisitPK, GetEntityInstanceDescriptionsForm form) {
        return CDI.current().select(GetEntityInstanceDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityInstanceDescriptionResult> editEntityInstanceDescription(UserVisitPK userVisitPK, EditEntityInstanceDescriptionForm form) {
        return CDI.current().select(EditEntityInstanceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityInstanceDescription(UserVisitPK userVisitPK, DeleteEntityInstanceDescriptionForm form) {
        return CDI.current().select(DeleteEntityInstanceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Event Types
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEventType(UserVisitPK userVisitPK, CreateEventTypeForm form) {
        return CDI.current().select(CreateEventTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEventTypeResult> getEventType(UserVisitPK userVisitPK, GetEventTypeForm form) {
        return CDI.current().select(GetEventTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEventTypesResult> getEventTypes(UserVisitPK userVisitPK, GetEventTypesForm form) {
        return CDI.current().select(GetEventTypesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEventTypeChoicesResult> getEventTypeChoices(UserVisitPK userVisitPK, GetEventTypeChoicesForm form) {
        return CDI.current().select(GetEventTypeChoicesCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Event Type Descriptions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEventTypeDescription(UserVisitPK userVisitPK, CreateEventTypeDescriptionForm form) {
        return CDI.current().select(CreateEventTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Event Groups
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<GetEventGroupResult> getEventGroup(UserVisitPK userVisitPK, GetEventGroupForm form) {
        return CDI.current().select(GetEventGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEventGroupsResult> getEventGroups(UserVisitPK userVisitPK, GetEventGroupsForm form) {
        return CDI.current().select(GetEventGroupsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEventGroupStatusChoicesResult> getEventGroupStatusChoices(UserVisitPK userVisitPK, GetEventGroupStatusChoicesForm form) {
        return CDI.current().select(GetEventGroupStatusChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setEventGroupStatus(UserVisitPK userVisitPK, SetEventGroupStatusForm form) {
        return CDI.current().select(SetEventGroupStatusCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Events
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> sendEvent(UserVisitPK userVisitPK, SendEventForm form) {
        return CDI.current().select(SendEventCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEventsResult> getEvents(UserVisitPK userVisitPK, GetEventsForm form) {
        return CDI.current().select(GetEventsCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Queued Events
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> processQueuedEvents(UserVisitPK userVisitPK) {
        return CDI.current().select(ProcessQueuedEventsCommand.class).get().run(userVisitPK);
    }
    
    // -------------------------------------------------------------------------
    //   Components
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateComponentResult> createComponent(UserVisitPK userVisitPK, CreateComponentForm form) {
        return CDI.current().select(CreateComponentCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetComponentResult> getComponent(UserVisitPK userVisitPK, GetComponentForm form) {
        return CDI.current().select(GetComponentCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetComponentsResult> getComponents(UserVisitPK userVisitPK, GetComponentsForm form) {
        return CDI.current().select(GetComponentsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditComponentResult> editComponent(UserVisitPK userVisitPK, EditComponentForm form) {
        return CDI.current().select(EditComponentCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteComponent(UserVisitPK userVisitPK, DeleteComponentForm form) {
        return CDI.current().select(DeleteComponentCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Component Stages
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateComponentStageResult> createComponentStage(UserVisitPK userVisitPK, CreateComponentStageForm form) {
        return CDI.current().select(CreateComponentStageCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetComponentStageResult> getComponentStage(UserVisitPK userVisitPK, GetComponentStageForm form) {
        return CDI.current().select(GetComponentStageCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetComponentStagesResult> getComponentStages(UserVisitPK userVisitPK, GetComponentStagesForm form) {
        return CDI.current().select(GetComponentStagesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditComponentStageResult> editComponentStage(UserVisitPK userVisitPK, EditComponentStageForm form) {
        return CDI.current().select(EditComponentStageCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteComponentStage(UserVisitPK userVisitPK, DeleteComponentStageForm form) {
        return CDI.current().select(DeleteComponentStageCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Component Versions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createComponentVersion(UserVisitPK userVisitPK, CreateComponentVersionForm form) {
        return CDI.current().select(CreateComponentVersionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetComponentVersionResult> getComponentVersion(UserVisitPK userVisitPK, GetComponentVersionForm form) {
        return CDI.current().select(GetComponentVersionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetComponentVersionsResult> getComponentVersions(UserVisitPK userVisitPK, GetComponentVersionsForm form) {
        return CDI.current().select(GetComponentVersionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditComponentVersionResult> editComponentVersion(UserVisitPK userVisitPK, EditComponentVersionForm form) {
        return CDI.current().select(EditComponentVersionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteComponentVersion(UserVisitPK userVisitPK, DeleteComponentVersionForm form) {
        return CDI.current().select(DeleteComponentVersionCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Entity Alias Types
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateEntityAliasTypeResult> createEntityAliasType(UserVisitPK userVisitPK, CreateEntityAliasTypeForm form) {
        return CDI.current().select(CreateEntityAliasTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasTypeResult> getEntityAliasType(UserVisitPK userVisitPK, GetEntityAliasTypeForm form) {
        return CDI.current().select(GetEntityAliasTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasTypesResult> getEntityAliasTypes(UserVisitPK userVisitPK, GetEntityAliasTypesForm form) {
        return CDI.current().select(GetEntityAliasTypesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasTypeChoicesResult> getEntityAliasTypeChoices(UserVisitPK userVisitPK, GetEntityAliasTypeChoicesForm form) {
        return CDI.current().select(GetEntityAliasTypeChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultEntityAliasType(UserVisitPK userVisitPK, SetDefaultEntityAliasTypeForm form) {
        return CDI.current().select(SetDefaultEntityAliasTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityAliasTypeResult> editEntityAliasType(UserVisitPK userVisitPK, EditEntityAliasTypeForm form) {
        return CDI.current().select(EditEntityAliasTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityAliasType(UserVisitPK userVisitPK, DeleteEntityAliasTypeForm form) {
        return CDI.current().select(DeleteEntityAliasTypeCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Entity Alias Type Descriptions
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityAliasTypeDescription(UserVisitPK userVisitPK, CreateEntityAliasTypeDescriptionForm form) {
        return CDI.current().select(CreateEntityAliasTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasTypeDescriptionResult> getEntityAliasTypeDescription(UserVisitPK userVisitPK, GetEntityAliasTypeDescriptionForm form) {
        return CDI.current().select(GetEntityAliasTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasTypeDescriptionsResult> getEntityAliasTypeDescriptions(UserVisitPK userVisitPK, GetEntityAliasTypeDescriptionsForm form) {
        return CDI.current().select(GetEntityAliasTypeDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityAliasTypeDescriptionResult> editEntityAliasTypeDescription(UserVisitPK userVisitPK, EditEntityAliasTypeDescriptionForm form) {
        return CDI.current().select(EditEntityAliasTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityAliasTypeDescription(UserVisitPK userVisitPK, DeleteEntityAliasTypeDescriptionForm form) {
        return CDI.current().select(DeleteEntityAliasTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Aliases
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityAlias(UserVisitPK userVisitPK, CreateEntityAliasForm form) {
        return CDI.current().select(CreateEntityAliasCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasResult> getEntityAlias(UserVisitPK userVisitPK, GetEntityAliasForm form) {
        return CDI.current().select(GetEntityAliasCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAliasesResult> getEntityAliases(UserVisitPK userVisitPK, GetEntityAliasesForm form) {
        return CDI.current().select(GetEntityAliasesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityAliasResult> editEntityAlias(UserVisitPK userVisitPK, EditEntityAliasForm form) {
        return CDI.current().select(EditEntityAliasCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityAlias(UserVisitPK userVisitPK, DeleteEntityAliasForm form) {
        return CDI.current().select(DeleteEntityAliasCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Entity Attribute Group Descriptions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAttributeGroupDescription(UserVisitPK userVisitPK, CreateEntityAttributeGroupDescriptionForm form) {
        return CDI.current().select(CreateEntityAttributeGroupDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeGroupDescriptionResult> getEntityAttributeGroupDescription(UserVisitPK userVisitPK, GetEntityAttributeGroupDescriptionForm form) {
        return CDI.current().select(GetEntityAttributeGroupDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeGroupDescriptionsResult> getEntityAttributeGroupDescriptions(UserVisitPK userVisitPK, GetEntityAttributeGroupDescriptionsForm form) {
        return CDI.current().select(GetEntityAttributeGroupDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityAttributeGroupDescriptionResult> editEntityAttributeGroupDescription(UserVisitPK userVisitPK, EditEntityAttributeGroupDescriptionForm form) {
        return CDI.current().select(EditEntityAttributeGroupDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityAttributeGroupDescription(UserVisitPK userVisitPK, DeleteEntityAttributeGroupDescriptionForm form) {
        return CDI.current().select(DeleteEntityAttributeGroupDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Attribute Groups
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEntityAttributeGroupResult> createEntityAttributeGroup(UserVisitPK userVisitPK, CreateEntityAttributeGroupForm form) {
        return CDI.current().select(CreateEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeGroupResult> getEntityAttributeGroup(UserVisitPK userVisitPK, GetEntityAttributeGroupForm form) {
        return CDI.current().select(GetEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeGroupsResult> getEntityAttributeGroups(UserVisitPK userVisitPK, GetEntityAttributeGroupsForm form) {
        return CDI.current().select(GetEntityAttributeGroupsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeGroupChoicesResult> getEntityAttributeGroupChoices(UserVisitPK userVisitPK, GetEntityAttributeGroupChoicesForm form) {
        return CDI.current().select(GetEntityAttributeGroupChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultEntityAttributeGroup(UserVisitPK userVisitPK, SetDefaultEntityAttributeGroupForm form) {
        return CDI.current().select(SetDefaultEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityAttributeGroupResult> editEntityAttributeGroup(UserVisitPK userVisitPK, EditEntityAttributeGroupForm form) {
        return CDI.current().select(EditEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityAttributeGroup(UserVisitPK userVisitPK, DeleteEntityAttributeGroupForm form) {
        return CDI.current().select(DeleteEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Attribute Translations
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAttributeTranslation(UserVisitPK userVisitPK, CreateEntityAttributeTranslationForm form) {
        return CDI.current().select(CreateEntityAttributeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeTranslationResult> getEntityAttributeTranslation(UserVisitPK userVisitPK, GetEntityAttributeTranslationForm form) {
        return CDI.current().select(GetEntityAttributeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeTranslationsResult> getEntityAttributeTranslations(UserVisitPK userVisitPK, GetEntityAttributeTranslationsForm form) {
        return CDI.current().select(GetEntityAttributeTranslationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityAttributeTranslationResult> editEntityAttributeTranslation(UserVisitPK userVisitPK, EditEntityAttributeTranslationForm form) {
        return CDI.current().select(EditEntityAttributeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityAttributeTranslation(UserVisitPK userVisitPK, DeleteEntityAttributeTranslationForm form) {
        return CDI.current().select(DeleteEntityAttributeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Attributes
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEntityAttributeResult> createEntityAttribute(UserVisitPK userVisitPK, CreateEntityAttributeForm form) {
        return CDI.current().select(CreateEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeResult> getEntityAttribute(UserVisitPK userVisitPK, GetEntityAttributeForm form) {
        return CDI.current().select(GetEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributesResult> getEntityAttributes(UserVisitPK userVisitPK, GetEntityAttributesForm form) {
        return CDI.current().select(GetEntityAttributesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityAttributeResult> editEntityAttribute(UserVisitPK userVisitPK, EditEntityAttributeForm form) {
        return CDI.current().select(EditEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityAttribute(UserVisitPK userVisitPK, DeleteEntityAttributeForm form) {
        return CDI.current().select(DeleteEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Attribute Entity Attribute Groups
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAttributeEntityAttributeGroup(UserVisitPK userVisitPK, CreateEntityAttributeEntityAttributeGroupForm form) {
        return CDI.current().select(CreateEntityAttributeEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeEntityAttributeGroupResult> getEntityAttributeEntityAttributeGroup(UserVisitPK userVisitPK, GetEntityAttributeEntityAttributeGroupForm form) {
        return CDI.current().select(GetEntityAttributeEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeEntityAttributeGroupsResult> getEntityAttributeEntityAttributeGroups(UserVisitPK userVisitPK, GetEntityAttributeEntityAttributeGroupsForm form) {
        return CDI.current().select(GetEntityAttributeEntityAttributeGroupsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityAttributeEntityAttributeGroupResult> editEntityAttributeEntityAttributeGroup(UserVisitPK userVisitPK, EditEntityAttributeEntityAttributeGroupForm form) {
        return CDI.current().select(EditEntityAttributeEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityAttributeEntityAttributeGroup(UserVisitPK userVisitPK, DeleteEntityAttributeEntityAttributeGroupForm form) {
        return CDI.current().select(DeleteEntityAttributeEntityAttributeGroupCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Attribute Type Descriptions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAttributeTypeDescription(UserVisitPK userVisitPK, CreateEntityAttributeTypeDescriptionForm form) {
        return CDI.current().select(CreateEntityAttributeTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Attribute Types
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAttributeType(UserVisitPK userVisitPK, CreateEntityAttributeTypeForm form) {
        return CDI.current().select(CreateEntityAttributeTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeTypeResult> getEntityAttributeType(UserVisitPK userVisitPK, GetEntityAttributeTypeForm form) {
        return CDI.current().select(GetEntityAttributeTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeTypesResult> getEntityAttributeTypes(UserVisitPK userVisitPK, GetEntityAttributeTypesForm form) {
        return CDI.current().select(GetEntityAttributeTypesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeTypeChoicesResult> getEntityAttributeTypeChoices(UserVisitPK userVisitPK, GetEntityAttributeTypeChoicesForm form) {
        return CDI.current().select(GetEntityAttributeTypeChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity List Item Translations
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityListItemTranslation(UserVisitPK userVisitPK, CreateEntityListItemTranslationForm form) {
        return CDI.current().select(CreateEntityListItemTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityListItemTranslationResult> getEntityListItemTranslation(UserVisitPK userVisitPK, GetEntityListItemTranslationForm form) {
        return CDI.current().select(GetEntityListItemTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityListItemTranslationsResult> getEntityListItemTranslations(UserVisitPK userVisitPK, GetEntityListItemTranslationsForm form) {
        return CDI.current().select(GetEntityListItemTranslationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityListItemTranslationResult> editEntityListItemTranslation(UserVisitPK userVisitPK, EditEntityListItemTranslationForm form) {
        return CDI.current().select(EditEntityListItemTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityListItemTranslation(UserVisitPK userVisitPK, DeleteEntityListItemTranslationForm form) {
        return CDI.current().select(DeleteEntityListItemTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity List Items
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEntityListItemResult> createEntityListItem(UserVisitPK userVisitPK, CreateEntityListItemForm form) {
        return CDI.current().select(CreateEntityListItemCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityListItemResult> getEntityListItem(UserVisitPK userVisitPK, GetEntityListItemForm form) {
        return CDI.current().select(GetEntityListItemCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityListItemsResult> getEntityListItems(UserVisitPK userVisitPK, GetEntityListItemsForm form) {
        return CDI.current().select(GetEntityListItemsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityListItemChoicesResult> getEntityListItemChoices(UserVisitPK userVisitPK, GetEntityListItemChoicesForm form) {
        return CDI.current().select(GetEntityListItemChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultEntityListItem(UserVisitPK userVisitPK, SetDefaultEntityListItemForm form) {
        return CDI.current().select(SetDefaultEntityListItemCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityListItemResult> editEntityListItem(UserVisitPK userVisitPK, EditEntityListItemForm form) {
        return CDI.current().select(EditEntityListItemCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityListItem(UserVisitPK userVisitPK, DeleteEntityListItemForm form) {
        return CDI.current().select(DeleteEntityListItemCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Integer Range Descriptions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityIntegerRangeDescription(UserVisitPK userVisitPK, CreateEntityIntegerRangeDescriptionForm form) {
        return CDI.current().select(CreateEntityIntegerRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityIntegerRangeDescriptionResult> getEntityIntegerRangeDescription(UserVisitPK userVisitPK, GetEntityIntegerRangeDescriptionForm form) {
        return CDI.current().select(GetEntityIntegerRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityIntegerRangeDescriptionsResult> getEntityIntegerRangeDescriptions(UserVisitPK userVisitPK, GetEntityIntegerRangeDescriptionsForm form) {
        return CDI.current().select(GetEntityIntegerRangeDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityIntegerRangeDescriptionResult> editEntityIntegerRangeDescription(UserVisitPK userVisitPK, EditEntityIntegerRangeDescriptionForm form) {
        return CDI.current().select(EditEntityIntegerRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityIntegerRangeDescription(UserVisitPK userVisitPK, DeleteEntityIntegerRangeDescriptionForm form) {
        return CDI.current().select(DeleteEntityIntegerRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Integer Ranges
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEntityIntegerRangeResult> createEntityIntegerRange(UserVisitPK userVisitPK, CreateEntityIntegerRangeForm form) {
        return CDI.current().select(CreateEntityIntegerRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityIntegerRangeResult> getEntityIntegerRange(UserVisitPK userVisitPK, GetEntityIntegerRangeForm form) {
        return CDI.current().select(GetEntityIntegerRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityIntegerRangesResult> getEntityIntegerRanges(UserVisitPK userVisitPK, GetEntityIntegerRangesForm form) {
        return CDI.current().select(GetEntityIntegerRangesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityIntegerRangeChoicesResult> getEntityIntegerRangeChoices(UserVisitPK userVisitPK, GetEntityIntegerRangeChoicesForm form) {
        return CDI.current().select(GetEntityIntegerRangeChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultEntityIntegerRange(UserVisitPK userVisitPK, SetDefaultEntityIntegerRangeForm form) {
        return CDI.current().select(SetDefaultEntityIntegerRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityIntegerRangeResult> editEntityIntegerRange(UserVisitPK userVisitPK, EditEntityIntegerRangeForm form) {
        return CDI.current().select(EditEntityIntegerRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityIntegerRange(UserVisitPK userVisitPK, DeleteEntityIntegerRangeForm form) {
        return CDI.current().select(DeleteEntityIntegerRangeCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Long Range Descriptions
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityLongRangeDescription(UserVisitPK userVisitPK, CreateEntityLongRangeDescriptionForm form) {
        return CDI.current().select(CreateEntityLongRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityLongRangeDescriptionResult> getEntityLongRangeDescription(UserVisitPK userVisitPK, GetEntityLongRangeDescriptionForm form) {
        return CDI.current().select(GetEntityLongRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityLongRangeDescriptionsResult> getEntityLongRangeDescriptions(UserVisitPK userVisitPK, GetEntityLongRangeDescriptionsForm form) {
        return CDI.current().select(GetEntityLongRangeDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityLongRangeDescriptionResult> editEntityLongRangeDescription(UserVisitPK userVisitPK, EditEntityLongRangeDescriptionForm form) {
        return CDI.current().select(EditEntityLongRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityLongRangeDescription(UserVisitPK userVisitPK, DeleteEntityLongRangeDescriptionForm form) {
        return CDI.current().select(DeleteEntityLongRangeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Long Ranges
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEntityLongRangeResult> createEntityLongRange(UserVisitPK userVisitPK, CreateEntityLongRangeForm form) {
        return CDI.current().select(CreateEntityLongRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityLongRangeResult> getEntityLongRange(UserVisitPK userVisitPK, GetEntityLongRangeForm form) {
        return CDI.current().select(GetEntityLongRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityLongRangesResult> getEntityLongRanges(UserVisitPK userVisitPK, GetEntityLongRangesForm form) {
        return CDI.current().select(GetEntityLongRangesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityLongRangeChoicesResult> getEntityLongRangeChoices(UserVisitPK userVisitPK, GetEntityLongRangeChoicesForm form) {
        return CDI.current().select(GetEntityLongRangeChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultEntityLongRange(UserVisitPK userVisitPK, SetDefaultEntityLongRangeForm form) {
        return CDI.current().select(SetDefaultEntityLongRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityLongRangeResult> editEntityLongRange(UserVisitPK userVisitPK, EditEntityLongRangeForm form) {
        return CDI.current().select(EditEntityLongRangeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityLongRange(UserVisitPK userVisitPK, DeleteEntityLongRangeForm form) {
        return CDI.current().select(DeleteEntityLongRangeCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Entity Type Translations
    // -------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityTypeTranslation(UserVisitPK userVisitPK, CreateEntityTypeTranslationForm form) {
        return CDI.current().select(CreateEntityTypeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityTypeTranslationResult> getEntityTypeTranslation(UserVisitPK userVisitPK, GetEntityTypeTranslationForm form) {
        return CDI.current().select(GetEntityTypeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityTypeTranslationsResult> getEntityTypeTranslations(UserVisitPK userVisitPK, GetEntityTypeTranslationsForm form) {
        return CDI.current().select(GetEntityTypeTranslationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityTypeTranslationResult> editEntityTypeTranslation(UserVisitPK userVisitPK, EditEntityTypeTranslationForm form) {
        return CDI.current().select(EditEntityTypeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityTypeTranslation(UserVisitPK userVisitPK, DeleteEntityTypeTranslationForm form) {
        return CDI.current().select(DeleteEntityTypeTranslationCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Mime Type Usage Types
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createMimeTypeUsageType(UserVisitPK userVisitPK, CreateMimeTypeUsageTypeForm form) {
        return CDI.current().select(CreateMimeTypeUsageTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetMimeTypeUsageTypeResult> getMimeTypeUsageType(UserVisitPK userVisitPK, GetMimeTypeUsageTypeForm form) {
        return CDI.current().select(GetMimeTypeUsageTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypeUsageTypesResult> getMimeTypeUsageTypes(UserVisitPK userVisitPK, GetMimeTypeUsageTypesForm form) {
        return CDI.current().select(GetMimeTypeUsageTypesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypeUsageTypeChoicesResult> getMimeTypeUsageTypeChoices(UserVisitPK userVisitPK, GetMimeTypeUsageTypeChoicesForm form) {
        return CDI.current().select(GetMimeTypeUsageTypeChoicesCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Mime Type Usage Type Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createMimeTypeUsageTypeDescription(UserVisitPK userVisitPK, CreateMimeTypeUsageTypeDescriptionForm form) {
        return CDI.current().select(CreateMimeTypeUsageTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Mime Types
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateMimeTypeResult> createMimeType(UserVisitPK userVisitPK, CreateMimeTypeForm form) {
        return CDI.current().select(CreateMimeTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypesResult> getMimeTypes(UserVisitPK userVisitPK, GetMimeTypesForm form) {
        return CDI.current().select(GetMimeTypesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypeResult> getMimeType(UserVisitPK userVisitPK, GetMimeTypeForm form) {
        return CDI.current().select(GetMimeTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypeChoicesResult> getMimeTypeChoices(UserVisitPK userVisitPK, GetMimeTypeChoicesForm form) {
        return CDI.current().select(GetMimeTypeChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultMimeType(UserVisitPK userVisitPK, SetDefaultMimeTypeForm form) {
        return CDI.current().select(SetDefaultMimeTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditMimeTypeResult> editMimeType(UserVisitPK userVisitPK, EditMimeTypeForm form) {
        return CDI.current().select(EditMimeTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteMimeType(UserVisitPK userVisitPK, DeleteMimeTypeForm form) {
        return CDI.current().select(DeleteMimeTypeCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Mime Type Descriptions
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createMimeTypeDescription(UserVisitPK userVisitPK, CreateMimeTypeDescriptionForm form) {
        return CDI.current().select(CreateMimeTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypeDescriptionsResult> getMimeTypeDescriptions(UserVisitPK userVisitPK, GetMimeTypeDescriptionsForm form) {
        return CDI.current().select(GetMimeTypeDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetMimeTypeDescriptionResult> getMimeTypeDescription(UserVisitPK userVisitPK, GetMimeTypeDescriptionForm form) {
        return CDI.current().select(GetMimeTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditMimeTypeDescriptionResult> editMimeTypeDescription(UserVisitPK userVisitPK, EditMimeTypeDescriptionForm form) {
        return CDI.current().select(EditMimeTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteMimeTypeDescription(UserVisitPK userVisitPK, DeleteMimeTypeDescriptionForm form) {
        return CDI.current().select(DeleteMimeTypeDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Mime Type Usages
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createMimeTypeUsage(UserVisitPK userVisitPK, CreateMimeTypeUsageForm form) {
        return CDI.current().select(CreateMimeTypeUsageCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetMimeTypeUsagesResult> getMimeTypeUsages(UserVisitPK userVisitPK, GetMimeTypeUsagesForm form) {
        return CDI.current().select(GetMimeTypeUsagesCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Mime Type File Extensions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createMimeTypeFileExtension(UserVisitPK userVisitPK, CreateMimeTypeFileExtensionForm form) {
        return CDI.current().select(CreateMimeTypeFileExtensionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetMimeTypeFileExtensionResult> getMimeTypeFileExtension(UserVisitPK userVisitPK, GetMimeTypeFileExtensionForm form) {
        return CDI.current().select(GetMimeTypeFileExtensionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetMimeTypeFileExtensionsResult> getMimeTypeFileExtensions(UserVisitPK userVisitPK, GetMimeTypeFileExtensionsForm form) {
        return CDI.current().select(GetMimeTypeFileExtensionsCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Protocols
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<CreateProtocolResult> createProtocol(UserVisitPK userVisitPK, CreateProtocolForm form) {
        return CDI.current().select(CreateProtocolCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetProtocolChoicesResult> getProtocolChoices(UserVisitPK userVisitPK, GetProtocolChoicesForm form) {
        return CDI.current().select(GetProtocolChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetProtocolResult> getProtocol(UserVisitPK userVisitPK, GetProtocolForm form) {
        return CDI.current().select(GetProtocolCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetProtocolsResult> getProtocols(UserVisitPK userVisitPK, GetProtocolsForm form) {
        return CDI.current().select(GetProtocolsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultProtocol(UserVisitPK userVisitPK, SetDefaultProtocolForm form) {
        return CDI.current().select(SetDefaultProtocolCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditProtocolResult> editProtocol(UserVisitPK userVisitPK, EditProtocolForm form) {
        return CDI.current().select(EditProtocolCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteProtocol(UserVisitPK userVisitPK, DeleteProtocolForm form) {
        return CDI.current().select(DeleteProtocolCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Protocol Descriptions
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createProtocolDescription(UserVisitPK userVisitPK, CreateProtocolDescriptionForm form) {
        return CDI.current().select(CreateProtocolDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetProtocolDescriptionResult> getProtocolDescription(UserVisitPK userVisitPK, GetProtocolDescriptionForm form) {
        return CDI.current().select(GetProtocolDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetProtocolDescriptionsResult> getProtocolDescriptions(UserVisitPK userVisitPK, GetProtocolDescriptionsForm form) {
        return CDI.current().select(GetProtocolDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditProtocolDescriptionResult> editProtocolDescription(UserVisitPK userVisitPK, EditProtocolDescriptionForm form) {
        return CDI.current().select(EditProtocolDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteProtocolDescription(UserVisitPK userVisitPK, DeleteProtocolDescriptionForm form) {
        return CDI.current().select(DeleteProtocolDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Services
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<CreateServiceResult> createService(UserVisitPK userVisitPK, CreateServiceForm form) {
        return CDI.current().select(CreateServiceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServiceChoicesResult> getServiceChoices(UserVisitPK userVisitPK, GetServiceChoicesForm form) {
        return CDI.current().select(GetServiceChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServiceResult> getService(UserVisitPK userVisitPK, GetServiceForm form) {
        return CDI.current().select(GetServiceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServicesResult> getServices(UserVisitPK userVisitPK, GetServicesForm form) {
        return CDI.current().select(GetServicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultService(UserVisitPK userVisitPK, SetDefaultServiceForm form) {
        return CDI.current().select(SetDefaultServiceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditServiceResult> editService(UserVisitPK userVisitPK, EditServiceForm form) {
        return CDI.current().select(EditServiceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteService(UserVisitPK userVisitPK, DeleteServiceForm form) {
        return CDI.current().select(DeleteServiceCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Service Descriptions
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createServiceDescription(UserVisitPK userVisitPK, CreateServiceDescriptionForm form) {
        return CDI.current().select(CreateServiceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServiceDescriptionResult> getServiceDescription(UserVisitPK userVisitPK, GetServiceDescriptionForm form) {
        return CDI.current().select(GetServiceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServiceDescriptionsResult> getServiceDescriptions(UserVisitPK userVisitPK, GetServiceDescriptionsForm form) {
        return CDI.current().select(GetServiceDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditServiceDescriptionResult> editServiceDescription(UserVisitPK userVisitPK, EditServiceDescriptionForm form) {
        return CDI.current().select(EditServiceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteServiceDescription(UserVisitPK userVisitPK, DeleteServiceDescriptionForm form) {
        return CDI.current().select(DeleteServiceDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Servers
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<CreateServerResult> createServer(UserVisitPK userVisitPK, CreateServerForm form) {
        return CDI.current().select(CreateServerCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServerChoicesResult> getServerChoices(UserVisitPK userVisitPK, GetServerChoicesForm form) {
        return CDI.current().select(GetServerChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServerResult> getServer(UserVisitPK userVisitPK, GetServerForm form) {
        return CDI.current().select(GetServerCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServersResult> getServers(UserVisitPK userVisitPK, GetServersForm form) {
        return CDI.current().select(GetServersCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultServer(UserVisitPK userVisitPK, SetDefaultServerForm form) {
        return CDI.current().select(SetDefaultServerCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditServerResult> editServer(UserVisitPK userVisitPK, EditServerForm form) {
        return CDI.current().select(EditServerCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteServer(UserVisitPK userVisitPK, DeleteServerForm form) {
        return CDI.current().select(DeleteServerCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Server Descriptions
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createServerDescription(UserVisitPK userVisitPK, CreateServerDescriptionForm form) {
        return CDI.current().select(CreateServerDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServerDescriptionResult> getServerDescription(UserVisitPK userVisitPK, GetServerDescriptionForm form) {
        return CDI.current().select(GetServerDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServerDescriptionsResult> getServerDescriptions(UserVisitPK userVisitPK, GetServerDescriptionsForm form) {
        return CDI.current().select(GetServerDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditServerDescriptionResult> editServerDescription(UserVisitPK userVisitPK, EditServerDescriptionForm form) {
        return CDI.current().select(EditServerDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteServerDescription(UserVisitPK userVisitPK, DeleteServerDescriptionForm form) {
        return CDI.current().select(DeleteServerDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Server Services
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createServerService(UserVisitPK userVisitPK, CreateServerServiceForm form) {
        return CDI.current().select(CreateServerServiceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServerServiceResult> getServerService(UserVisitPK userVisitPK, GetServerServiceForm form) {
        return CDI.current().select(GetServerServiceCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetServerServicesResult> getServerServices(UserVisitPK userVisitPK, GetServerServicesForm form) {
        return CDI.current().select(GetServerServicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteServerService(UserVisitPK userVisitPK, DeleteServerServiceForm form) {
        return CDI.current().select(DeleteServerServiceCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Boolean Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityBooleanDefault(UserVisitPK userVisitPK, CreateEntityBooleanDefaultForm form) {
        return CDI.current().select(CreateEntityBooleanDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityBooleanDefaultResult> editEntityBooleanDefault(UserVisitPK userVisitPK, EditEntityBooleanDefaultForm form) {
        return CDI.current().select(EditEntityBooleanDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityBooleanDefault(UserVisitPK userVisitPK, DeleteEntityBooleanDefaultForm form) {
        return CDI.current().select(DeleteEntityBooleanDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Boolean Attributes
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityBooleanAttribute(UserVisitPK userVisitPK, CreateEntityBooleanAttributeForm form) {
        return CDI.current().select(CreateEntityBooleanAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityBooleanAttributeResult> editEntityBooleanAttribute(UserVisitPK userVisitPK, EditEntityBooleanAttributeForm form) {
        return CDI.current().select(EditEntityBooleanAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityBooleanAttribute(UserVisitPK userVisitPK, DeleteEntityBooleanAttributeForm form) {
        return CDI.current().select(DeleteEntityBooleanAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Integer Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityIntegerDefault(UserVisitPK userVisitPK, CreateEntityIntegerDefaultForm form) {
        return CDI.current().select(CreateEntityIntegerDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityIntegerDefaultResult> editEntityIntegerDefault(UserVisitPK userVisitPK, EditEntityIntegerDefaultForm form) {
        return CDI.current().select(EditEntityIntegerDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityIntegerDefault(UserVisitPK userVisitPK, DeleteEntityIntegerDefaultForm form) {
        return CDI.current().select(DeleteEntityIntegerDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Integer Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityIntegerAttribute(UserVisitPK userVisitPK, CreateEntityIntegerAttributeForm form) {
        return CDI.current().select(CreateEntityIntegerAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityIntegerAttributeResult> editEntityIntegerAttribute(UserVisitPK userVisitPK, EditEntityIntegerAttributeForm form) {
        return CDI.current().select(EditEntityIntegerAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityIntegerAttribute(UserVisitPK userVisitPK, DeleteEntityIntegerAttributeForm form) {
        return CDI.current().select(DeleteEntityIntegerAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity List Item Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityListItemDefault(UserVisitPK userVisitPK, CreateEntityListItemDefaultForm form) {
        return CDI.current().select(CreateEntityListItemDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityListItemDefaultResult> editEntityListItemDefault(UserVisitPK userVisitPK, EditEntityListItemDefaultForm form) {
        return CDI.current().select(EditEntityListItemDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityListItemDefault(UserVisitPK userVisitPK, DeleteEntityListItemDefaultForm form) {
        return CDI.current().select(DeleteEntityListItemDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity List Item Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityListItemAttribute(UserVisitPK userVisitPK, CreateEntityListItemAttributeForm form) {
        return CDI.current().select(CreateEntityListItemAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityListItemAttributeResult> editEntityListItemAttribute(UserVisitPK userVisitPK, EditEntityListItemAttributeForm form) {
        return CDI.current().select(EditEntityListItemAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityListItemAttribute(UserVisitPK userVisitPK, DeleteEntityListItemAttributeForm form) {
        return CDI.current().select(DeleteEntityListItemAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Long Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityLongDefault(UserVisitPK userVisitPK, CreateEntityLongDefaultForm form) {
        return CDI.current().select(CreateEntityLongDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityLongDefaultResult> editEntityLongDefault(UserVisitPK userVisitPK, EditEntityLongDefaultForm form) {
        return CDI.current().select(EditEntityLongDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityLongDefault(UserVisitPK userVisitPK, DeleteEntityLongDefaultForm form) {
        return CDI.current().select(DeleteEntityLongDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Long Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityLongAttribute(UserVisitPK userVisitPK, CreateEntityLongAttributeForm form) {
        return CDI.current().select(CreateEntityLongAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityLongAttributeResult> editEntityLongAttribute(UserVisitPK userVisitPK, EditEntityLongAttributeForm form) {
        return CDI.current().select(EditEntityLongAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityLongAttribute(UserVisitPK userVisitPK, DeleteEntityLongAttributeForm form) {
        return CDI.current().select(DeleteEntityLongAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Multiple List Item Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityMultipleListItemDefault(UserVisitPK userVisitPK, CreateEntityMultipleListItemDefaultForm form) {
        return CDI.current().select(CreateEntityMultipleListItemDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityMultipleListItemDefault(UserVisitPK userVisitPK, DeleteEntityMultipleListItemDefaultForm form) {
        return CDI.current().select(DeleteEntityMultipleListItemDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Multiple List Item Attributes
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityMultipleListItemAttribute(UserVisitPK userVisitPK, CreateEntityMultipleListItemAttributeForm form) {
        return CDI.current().select(CreateEntityMultipleListItemAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityMultipleListItemAttribute(UserVisitPK userVisitPK, DeleteEntityMultipleListItemAttributeForm form) {
        return CDI.current().select(DeleteEntityMultipleListItemAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Name Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityNameAttribute(UserVisitPK userVisitPK, CreateEntityNameAttributeForm form) {
        return CDI.current().select(CreateEntityNameAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityNameAttributeResult> editEntityNameAttribute(UserVisitPK userVisitPK, EditEntityNameAttributeForm form) {
        return CDI.current().select(EditEntityNameAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityNameAttribute(UserVisitPK userVisitPK, DeleteEntityNameAttributeForm form) {
        return CDI.current().select(DeleteEntityNameAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity String Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityStringDefault(UserVisitPK userVisitPK, CreateEntityStringDefaultForm form) {
        return CDI.current().select(CreateEntityStringDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityStringDefaultResult> editEntityStringDefault(UserVisitPK userVisitPK, EditEntityStringDefaultForm form) {
        return CDI.current().select(EditEntityStringDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityStringDefault(UserVisitPK userVisitPK, DeleteEntityStringDefaultForm form) {
        return CDI.current().select(DeleteEntityStringDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity String Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityStringAttribute(UserVisitPK userVisitPK, CreateEntityStringAttributeForm form) {
        return CDI.current().select(CreateEntityStringAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityStringAttributeResult> editEntityStringAttribute(UserVisitPK userVisitPK, EditEntityStringAttributeForm form) {
        return CDI.current().select(EditEntityStringAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityStringAttribute(UserVisitPK userVisitPK, DeleteEntityStringAttributeForm form) {
        return CDI.current().select(DeleteEntityStringAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Geo Point Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityGeoPointDefault(UserVisitPK userVisitPK, CreateEntityGeoPointDefaultForm form) {
        return CDI.current().select(CreateEntityGeoPointDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityGeoPointDefaultResult> editEntityGeoPointDefault(UserVisitPK userVisitPK, EditEntityGeoPointDefaultForm form) {
        return CDI.current().select(EditEntityGeoPointDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityGeoPointDefault(UserVisitPK userVisitPK, DeleteEntityGeoPointDefaultForm form) {
        return CDI.current().select(DeleteEntityGeoPointDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Geo Point Attributes
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityGeoPointAttribute(UserVisitPK userVisitPK, CreateEntityGeoPointAttributeForm form) {
        return CDI.current().select(CreateEntityGeoPointAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityGeoPointAttributeResult> editEntityGeoPointAttribute(UserVisitPK userVisitPK, EditEntityGeoPointAttributeForm form) {
        return CDI.current().select(EditEntityGeoPointAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityGeoPointAttribute(UserVisitPK userVisitPK, DeleteEntityGeoPointAttributeForm form) {
        return CDI.current().select(DeleteEntityGeoPointAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Blob Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityBlobAttribute(UserVisitPK userVisitPK, CreateEntityBlobAttributeForm form) {
        return CDI.current().select(CreateEntityBlobAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityBlobAttributeResult> editEntityBlobAttribute(UserVisitPK userVisitPK, EditEntityBlobAttributeForm form) {
        return CDI.current().select(EditEntityBlobAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityBlobAttributeResult> getEntityBlobAttribute(UserVisitPK userVisitPK, GetEntityBlobAttributeForm form) {
        return CDI.current().select(GetEntityBlobAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityBlobAttribute(UserVisitPK userVisitPK, DeleteEntityBlobAttributeForm form) {
        return CDI.current().select(DeleteEntityBlobAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Entity Clob Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityClobAttribute(UserVisitPK userVisitPK, CreateEntityClobAttributeForm form) {
        return CDI.current().select(CreateEntityClobAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityClobAttributeResult> editEntityClobAttribute(UserVisitPK userVisitPK, EditEntityClobAttributeForm form) {
        return CDI.current().select(EditEntityClobAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityClobAttributeResult> getEntityClobAttribute(UserVisitPK userVisitPK, GetEntityClobAttributeForm form) {
        return CDI.current().select(GetEntityClobAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityClobAttribute(UserVisitPK userVisitPK, DeleteEntityClobAttributeForm form) {
        return CDI.current().select(DeleteEntityClobAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Time Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityTimeDefault(UserVisitPK userVisitPK, CreateEntityTimeDefaultForm form) {
        return CDI.current().select(CreateEntityTimeDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityTimeDefaultResult> editEntityTimeDefault(UserVisitPK userVisitPK, EditEntityTimeDefaultForm form) {
        return CDI.current().select(EditEntityTimeDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityTimeDefault(UserVisitPK userVisitPK, DeleteEntityTimeDefaultForm form) {
        return CDI.current().select(DeleteEntityTimeDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Time Attributes
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityTimeAttribute(UserVisitPK userVisitPK, CreateEntityTimeAttributeForm form) {
        return CDI.current().select(CreateEntityTimeAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityTimeAttributeResult> editEntityTimeAttribute(UserVisitPK userVisitPK, EditEntityTimeAttributeForm form) {
        return CDI.current().select(EditEntityTimeAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityTimeAttribute(UserVisitPK userVisitPK, DeleteEntityTimeAttributeForm form) {
        return CDI.current().select(DeleteEntityTimeAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Date Defaults
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityDateDefault(UserVisitPK userVisitPK, CreateEntityDateDefaultForm form) {
        return CDI.current().select(CreateEntityDateDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityDateDefaultResult> editEntityDateDefault(UserVisitPK userVisitPK, EditEntityDateDefaultForm form) {
        return CDI.current().select(EditEntityDateDefaultCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityDateDefault(UserVisitPK userVisitPK, DeleteEntityDateDefaultForm form) {
        return CDI.current().select(DeleteEntityDateDefaultCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Date Attributes
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityDateAttribute(UserVisitPK userVisitPK, CreateEntityDateAttributeForm form) {
        return CDI.current().select(CreateEntityDateAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditEntityDateAttributeResult> editEntityDateAttribute(UserVisitPK userVisitPK, EditEntityDateAttributeForm form) {
        return CDI.current().select(EditEntityDateAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityDateAttribute(UserVisitPK userVisitPK, DeleteEntityDateAttributeForm form) {
        return CDI.current().select(DeleteEntityDateAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Attribute Entity Types
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAttributeEntityType(UserVisitPK userVisitPK, CreateEntityAttributeEntityTypeForm form) {
        return CDI.current().select(CreateEntityAttributeEntityTypeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAttributeEntityTypeResult> getEntityAttributeEntityType(UserVisitPK userVisitPK, GetEntityAttributeEntityTypeForm form) {
        return CDI.current().select(GetEntityAttributeEntityTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetEntityAttributeEntityTypesResult> getEntityAttributeEntityTypes(UserVisitPK userVisitPK, GetEntityAttributeEntityTypesForm form) {
        return CDI.current().select(GetEntityAttributeEntityTypesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityAttributeEntityType(UserVisitPK userVisitPK, DeleteEntityAttributeEntityTypeForm form) {
        return CDI.current().select(DeleteEntityAttributeEntityTypeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Entity Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityEntityAttribute(UserVisitPK userVisitPK, CreateEntityEntityAttributeForm form) {
        return CDI.current().select(CreateEntityEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityEntityAttributeResult> editEntityEntityAttribute(UserVisitPK userVisitPK, EditEntityEntityAttributeForm form) {
        return CDI.current().select(EditEntityEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityEntityAttribute(UserVisitPK userVisitPK, DeleteEntityEntityAttributeForm form) {
        return CDI.current().select(DeleteEntityEntityAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Entity Collection Attributes
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityCollectionAttribute(UserVisitPK userVisitPK, CreateEntityCollectionAttributeForm form) {
        return CDI.current().select(CreateEntityCollectionAttributeCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityCollectionAttribute(UserVisitPK userVisitPK, DeleteEntityCollectionAttributeForm form) {
        return CDI.current().select(DeleteEntityCollectionAttributeCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Entity Workflow Attributes
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createEntityWorkflowAttribute(UserVisitPK userVisitPK, CreateEntityWorkflowAttributeForm form) {
        return CDI.current().select(CreateEntityWorkflowAttributeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setEntityWorkflowAttributeStatus(UserVisitPK userVisitPK, SetEntityWorkflowAttributeStatusForm form) {
        return CDI.current().select(SetEntityWorkflowAttributeStatusCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteEntityWorkflowAttribute(UserVisitPK userVisitPK, DeleteEntityWorkflowAttributeForm form) {
        return CDI.current().select(DeleteEntityWorkflowAttributeCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Cache Entries
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createCacheEntry(UserVisitPK userVisitPK, CreateCacheEntryForm form) {
        return CDI.current().select(CreateCacheEntryCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetCacheEntryResult> getCacheEntry(UserVisitPK userVisitPK, GetCacheEntryForm form) {
        return CDI.current().select(GetCacheEntryCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetCacheEntriesResult> getCacheEntries(UserVisitPK userVisitPK, GetCacheEntriesForm form) {
        return CDI.current().select(GetCacheEntriesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> removeCacheEntry(UserVisitPK userVisitPK, RemoveCacheEntryForm form) {
        return CDI.current().select(RemoveCacheEntryCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Cache Entry Dependencies
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<GetCacheEntryDependenciesResult> getCacheEntryDependencies(UserVisitPK userVisitPK, GetCacheEntryDependenciesForm form) {
        return CDI.current().select(GetCacheEntryDependenciesCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Applications
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateApplicationResult> createApplication(UserVisitPK userVisitPK, CreateApplicationForm form) {
        return CDI.current().select(CreateApplicationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationChoicesResult> getApplicationChoices(UserVisitPK userVisitPK, GetApplicationChoicesForm form) {
        return CDI.current().select(GetApplicationChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationResult> getApplication(UserVisitPK userVisitPK, GetApplicationForm form) {
        return CDI.current().select(GetApplicationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationsResult> getApplications(UserVisitPK userVisitPK, GetApplicationsForm form) {
        return CDI.current().select(GetApplicationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultApplication(UserVisitPK userVisitPK, SetDefaultApplicationForm form) {
        return CDI.current().select(SetDefaultApplicationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditApplicationResult> editApplication(UserVisitPK userVisitPK, EditApplicationForm form) {
        return CDI.current().select(EditApplicationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteApplication(UserVisitPK userVisitPK, DeleteApplicationForm form) {
        return CDI.current().select(DeleteApplicationCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Applications Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createApplicationDescription(UserVisitPK userVisitPK, CreateApplicationDescriptionForm form) {
        return CDI.current().select(CreateApplicationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationDescriptionResult> getApplicationDescription(UserVisitPK userVisitPK, GetApplicationDescriptionForm form) {
        return CDI.current().select(GetApplicationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationDescriptionsResult> getApplicationDescriptions(UserVisitPK userVisitPK, GetApplicationDescriptionsForm form) {
        return CDI.current().select(GetApplicationDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditApplicationDescriptionResult> editApplicationDescription(UserVisitPK userVisitPK, EditApplicationDescriptionForm form) {
        return CDI.current().select(EditApplicationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteApplicationDescription(UserVisitPK userVisitPK, DeleteApplicationDescriptionForm form) {
        return CDI.current().select(DeleteApplicationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Editors
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateEditorResult> createEditor(UserVisitPK userVisitPK, CreateEditorForm form) {
        return CDI.current().select(CreateEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEditorChoicesResult> getEditorChoices(UserVisitPK userVisitPK, GetEditorChoicesForm form) {
        return CDI.current().select(GetEditorChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEditorResult> getEditor(UserVisitPK userVisitPK, GetEditorForm form) {
        return CDI.current().select(GetEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEditorsResult> getEditors(UserVisitPK userVisitPK, GetEditorsForm form) {
        return CDI.current().select(GetEditorsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultEditor(UserVisitPK userVisitPK, SetDefaultEditorForm form) {
        return CDI.current().select(SetDefaultEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEditorResult> editEditor(UserVisitPK userVisitPK, EditEditorForm form) {
        return CDI.current().select(EditEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEditor(UserVisitPK userVisitPK, DeleteEditorForm form) {
        return CDI.current().select(DeleteEditorCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Editors Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEditorDescription(UserVisitPK userVisitPK, CreateEditorDescriptionForm form) {
        return CDI.current().select(CreateEditorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEditorDescriptionResult> getEditorDescription(UserVisitPK userVisitPK, GetEditorDescriptionForm form) {
        return CDI.current().select(GetEditorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEditorDescriptionsResult> getEditorDescriptions(UserVisitPK userVisitPK, GetEditorDescriptionsForm form) {
        return CDI.current().select(GetEditorDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEditorDescriptionResult> editEditorDescription(UserVisitPK userVisitPK, EditEditorDescriptionForm form) {
        return CDI.current().select(EditEditorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEditorDescription(UserVisitPK userVisitPK, DeleteEditorDescriptionForm form) {
        return CDI.current().select(DeleteEditorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   ApplicationEditors
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateApplicationEditorResult> createApplicationEditor(UserVisitPK userVisitPK, CreateApplicationEditorForm form) {
        return CDI.current().select(CreateApplicationEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorChoicesResult> getApplicationEditorChoices(UserVisitPK userVisitPK, GetApplicationEditorChoicesForm form) {
        return CDI.current().select(GetApplicationEditorChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorResult> getApplicationEditor(UserVisitPK userVisitPK, GetApplicationEditorForm form) {
        return CDI.current().select(GetApplicationEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorsResult> getApplicationEditors(UserVisitPK userVisitPK, GetApplicationEditorsForm form) {
        return CDI.current().select(GetApplicationEditorsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultApplicationEditor(UserVisitPK userVisitPK, SetDefaultApplicationEditorForm form) {
        return CDI.current().select(SetDefaultApplicationEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditApplicationEditorResult> editApplicationEditor(UserVisitPK userVisitPK, EditApplicationEditorForm form) {
        return CDI.current().select(EditApplicationEditorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteApplicationEditor(UserVisitPK userVisitPK, DeleteApplicationEditorForm form) {
        return CDI.current().select(DeleteApplicationEditorCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Application Editor Uses
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateApplicationEditorUseResult> createApplicationEditorUse(UserVisitPK userVisitPK, CreateApplicationEditorUseForm form) {
        return CDI.current().select(CreateApplicationEditorUseCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorUseChoicesResult> getApplicationEditorUseChoices(UserVisitPK userVisitPK, GetApplicationEditorUseChoicesForm form) {
        return CDI.current().select(GetApplicationEditorUseChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorUseResult> getApplicationEditorUse(UserVisitPK userVisitPK, GetApplicationEditorUseForm form) {
        return CDI.current().select(GetApplicationEditorUseCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorUsesResult> getApplicationEditorUses(UserVisitPK userVisitPK, GetApplicationEditorUsesForm form) {
        return CDI.current().select(GetApplicationEditorUsesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultApplicationEditorUse(UserVisitPK userVisitPK, SetDefaultApplicationEditorUseForm form) {
        return CDI.current().select(SetDefaultApplicationEditorUseCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditApplicationEditorUseResult> editApplicationEditorUse(UserVisitPK userVisitPK, EditApplicationEditorUseForm form) {
        return CDI.current().select(EditApplicationEditorUseCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteApplicationEditorUse(UserVisitPK userVisitPK, DeleteApplicationEditorUseForm form) {
        return CDI.current().select(DeleteApplicationEditorUseCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Application Editor Use Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createApplicationEditorUseDescription(UserVisitPK userVisitPK, CreateApplicationEditorUseDescriptionForm form) {
        return CDI.current().select(CreateApplicationEditorUseDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorUseDescriptionResult> getApplicationEditorUseDescription(UserVisitPK userVisitPK, GetApplicationEditorUseDescriptionForm form) {
        return CDI.current().select(GetApplicationEditorUseDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetApplicationEditorUseDescriptionsResult> getApplicationEditorUseDescriptions(UserVisitPK userVisitPK, GetApplicationEditorUseDescriptionsForm form) {
        return CDI.current().select(GetApplicationEditorUseDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditApplicationEditorUseDescriptionResult> editApplicationEditorUseDescription(UserVisitPK userVisitPK, EditApplicationEditorUseDescriptionForm form) {
        return CDI.current().select(EditApplicationEditorUseDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteApplicationEditorUseDescription(UserVisitPK userVisitPK, DeleteApplicationEditorUseDescriptionForm form) {
        return CDI.current().select(DeleteApplicationEditorUseDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Application Views
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createApplicationView(UserVisitPK userVisitPK, CreateApplicationViewForm form) {
        return CDI.current().select(CreateApplicationViewCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetApplicationViewResult> getApplicationView(UserVisitPK userVisitPK, GetApplicationViewForm form) {
        return CDI.current().select(GetApplicationViewCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetApplicationViewsResult> getApplicationViews(UserVisitPK userVisitPK, GetApplicationViewsForm form) {
        return CDI.current().select(GetApplicationViewsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditApplicationViewResult> editApplicationView(UserVisitPK userVisitPK, EditApplicationViewForm form) {
        return CDI.current().select(EditApplicationViewCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteApplicationView(UserVisitPK userVisitPK, DeleteApplicationViewForm form) {
        return CDI.current().select(DeleteApplicationViewCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Application View Descriptions
    // --------------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createApplicationViewDescription(UserVisitPK userVisitPK, CreateApplicationViewDescriptionForm form) {
        return CDI.current().select(CreateApplicationViewDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetApplicationViewDescriptionResult> getApplicationViewDescription(UserVisitPK userVisitPK, GetApplicationViewDescriptionForm form) {
        return CDI.current().select(GetApplicationViewDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetApplicationViewDescriptionsResult> getApplicationViewDescriptions(UserVisitPK userVisitPK, GetApplicationViewDescriptionsForm form) {
        return CDI.current().select(GetApplicationViewDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditApplicationViewDescriptionResult> editApplicationViewDescription(UserVisitPK userVisitPK, EditApplicationViewDescriptionForm form) {
        return CDI.current().select(EditApplicationViewDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteApplicationViewDescription(UserVisitPK userVisitPK, DeleteApplicationViewDescriptionForm form) {
        return CDI.current().select(DeleteApplicationViewDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // --------------------------------------------------------------------------------
    //   Appearances
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateAppearanceResult> createAppearance(UserVisitPK userVisitPK, CreateAppearanceForm form) {
        return CDI.current().select(CreateAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceChoicesResult> getAppearanceChoices(UserVisitPK userVisitPK, GetAppearanceChoicesForm form) {
        return CDI.current().select(GetAppearanceChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceResult> getAppearance(UserVisitPK userVisitPK, GetAppearanceForm form) {
        return CDI.current().select(GetAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearancesResult> getAppearances(UserVisitPK userVisitPK, GetAppearancesForm form) {
        return CDI.current().select(GetAppearancesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultAppearance(UserVisitPK userVisitPK, SetDefaultAppearanceForm form) {
        return CDI.current().select(SetDefaultAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditAppearanceResult> editAppearance(UserVisitPK userVisitPK, EditAppearanceForm form) {
        return CDI.current().select(EditAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteAppearance(UserVisitPK userVisitPK, DeleteAppearanceForm form) {
        return CDI.current().select(DeleteAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Appearances Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createAppearanceDescription(UserVisitPK userVisitPK, CreateAppearanceDescriptionForm form) {
        return CDI.current().select(CreateAppearanceDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceDescriptionResult> getAppearanceDescription(UserVisitPK userVisitPK, GetAppearanceDescriptionForm form) {
        return CDI.current().select(GetAppearanceDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceDescriptionsResult> getAppearanceDescriptions(UserVisitPK userVisitPK, GetAppearanceDescriptionsForm form) {
        return CDI.current().select(GetAppearanceDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditAppearanceDescriptionResult> editAppearanceDescription(UserVisitPK userVisitPK, EditAppearanceDescriptionForm form) {
        return CDI.current().select(EditAppearanceDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteAppearanceDescription(UserVisitPK userVisitPK, DeleteAppearanceDescriptionForm form) {
        return CDI.current().select(DeleteAppearanceDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Appearances Text Decorations
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createAppearanceTextDecoration(UserVisitPK userVisitPK, CreateAppearanceTextDecorationForm form) {
        return CDI.current().select(CreateAppearanceTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceTextDecorationResult> getAppearanceTextDecoration(UserVisitPK userVisitPK, GetAppearanceTextDecorationForm form) {
        return CDI.current().select(GetAppearanceTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceTextDecorationsResult> getAppearanceTextDecorations(UserVisitPK userVisitPK, GetAppearanceTextDecorationsForm form) {
        return CDI.current().select(GetAppearanceTextDecorationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteAppearanceTextDecoration(UserVisitPK userVisitPK, DeleteAppearanceTextDecorationForm form) {
        return CDI.current().select(DeleteAppearanceTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Appearances Text Transformations
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createAppearanceTextTransformation(UserVisitPK userVisitPK, CreateAppearanceTextTransformationForm form) {
        return CDI.current().select(CreateAppearanceTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceTextTransformationResult> getAppearanceTextTransformation(UserVisitPK userVisitPK, GetAppearanceTextTransformationForm form) {
        return CDI.current().select(GetAppearanceTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetAppearanceTextTransformationsResult> getAppearanceTextTransformations(UserVisitPK userVisitPK, GetAppearanceTextTransformationsForm form) {
        return CDI.current().select(GetAppearanceTextTransformationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteAppearanceTextTransformation(UserVisitPK userVisitPK, DeleteAppearanceTextTransformationForm form) {
        return CDI.current().select(DeleteAppearanceTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Colors
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateColorResult> createColor(UserVisitPK userVisitPK, CreateColorForm form) {
        return CDI.current().select(CreateColorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetColorChoicesResult> getColorChoices(UserVisitPK userVisitPK, GetColorChoicesForm form) {
        return CDI.current().select(GetColorChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetColorResult> getColor(UserVisitPK userVisitPK, GetColorForm form) {
        return CDI.current().select(GetColorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetColorsResult> getColors(UserVisitPK userVisitPK, GetColorsForm form) {
        return CDI.current().select(GetColorsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultColor(UserVisitPK userVisitPK, SetDefaultColorForm form) {
        return CDI.current().select(SetDefaultColorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditColorResult> editColor(UserVisitPK userVisitPK, EditColorForm form) {
        return CDI.current().select(EditColorCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteColor(UserVisitPK userVisitPK, DeleteColorForm form) {
        return CDI.current().select(DeleteColorCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Color Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createColorDescription(UserVisitPK userVisitPK, CreateColorDescriptionForm form) {
        return CDI.current().select(CreateColorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetColorDescriptionResult> getColorDescription(UserVisitPK userVisitPK, GetColorDescriptionForm form) {
        return CDI.current().select(GetColorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetColorDescriptionsResult> getColorDescriptions(UserVisitPK userVisitPK, GetColorDescriptionsForm form) {
        return CDI.current().select(GetColorDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditColorDescriptionResult> editColorDescription(UserVisitPK userVisitPK, EditColorDescriptionForm form) {
        return CDI.current().select(EditColorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteColorDescription(UserVisitPK userVisitPK, DeleteColorDescriptionForm form) {
        return CDI.current().select(DeleteColorDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Font Styles
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateFontStyleResult> createFontStyle(UserVisitPK userVisitPK, CreateFontStyleForm form) {
        return CDI.current().select(CreateFontStyleCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontStyleChoicesResult> getFontStyleChoices(UserVisitPK userVisitPK, GetFontStyleChoicesForm form) {
        return CDI.current().select(GetFontStyleChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontStyleResult> getFontStyle(UserVisitPK userVisitPK, GetFontStyleForm form) {
        return CDI.current().select(GetFontStyleCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontStylesResult> getFontStyles(UserVisitPK userVisitPK, GetFontStylesForm form) {
        return CDI.current().select(GetFontStylesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultFontStyle(UserVisitPK userVisitPK, SetDefaultFontStyleForm form) {
        return CDI.current().select(SetDefaultFontStyleCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditFontStyleResult> editFontStyle(UserVisitPK userVisitPK, EditFontStyleForm form) {
        return CDI.current().select(EditFontStyleCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteFontStyle(UserVisitPK userVisitPK, DeleteFontStyleForm form) {
        return CDI.current().select(DeleteFontStyleCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Font Style Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createFontStyleDescription(UserVisitPK userVisitPK, CreateFontStyleDescriptionForm form) {
        return CDI.current().select(CreateFontStyleDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontStyleDescriptionResult> getFontStyleDescription(UserVisitPK userVisitPK, GetFontStyleDescriptionForm form) {
        return CDI.current().select(GetFontStyleDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontStyleDescriptionsResult> getFontStyleDescriptions(UserVisitPK userVisitPK, GetFontStyleDescriptionsForm form) {
        return CDI.current().select(GetFontStyleDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditFontStyleDescriptionResult> editFontStyleDescription(UserVisitPK userVisitPK, EditFontStyleDescriptionForm form) {
        return CDI.current().select(EditFontStyleDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteFontStyleDescription(UserVisitPK userVisitPK, DeleteFontStyleDescriptionForm form) {
        return CDI.current().select(DeleteFontStyleDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Font Weights
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateFontWeightResult> createFontWeight(UserVisitPK userVisitPK, CreateFontWeightForm form) {
        return CDI.current().select(CreateFontWeightCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontWeightChoicesResult> getFontWeightChoices(UserVisitPK userVisitPK, GetFontWeightChoicesForm form) {
        return CDI.current().select(GetFontWeightChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontWeightResult> getFontWeight(UserVisitPK userVisitPK, GetFontWeightForm form) {
        return CDI.current().select(GetFontWeightCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontWeightsResult> getFontWeights(UserVisitPK userVisitPK, GetFontWeightsForm form) {
        return CDI.current().select(GetFontWeightsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultFontWeight(UserVisitPK userVisitPK, SetDefaultFontWeightForm form) {
        return CDI.current().select(SetDefaultFontWeightCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditFontWeightResult> editFontWeight(UserVisitPK userVisitPK, EditFontWeightForm form) {
        return CDI.current().select(EditFontWeightCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteFontWeight(UserVisitPK userVisitPK, DeleteFontWeightForm form) {
        return CDI.current().select(DeleteFontWeightCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Font Weight Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createFontWeightDescription(UserVisitPK userVisitPK, CreateFontWeightDescriptionForm form) {
        return CDI.current().select(CreateFontWeightDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontWeightDescriptionResult> getFontWeightDescription(UserVisitPK userVisitPK, GetFontWeightDescriptionForm form) {
        return CDI.current().select(GetFontWeightDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetFontWeightDescriptionsResult> getFontWeightDescriptions(UserVisitPK userVisitPK, GetFontWeightDescriptionsForm form) {
        return CDI.current().select(GetFontWeightDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditFontWeightDescriptionResult> editFontWeightDescription(UserVisitPK userVisitPK, EditFontWeightDescriptionForm form) {
        return CDI.current().select(EditFontWeightDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteFontWeightDescription(UserVisitPK userVisitPK, DeleteFontWeightDescriptionForm form) {
        return CDI.current().select(DeleteFontWeightDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Text Decorations
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateTextDecorationResult> createTextDecoration(UserVisitPK userVisitPK, CreateTextDecorationForm form) {
        return CDI.current().select(CreateTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextDecorationChoicesResult> getTextDecorationChoices(UserVisitPK userVisitPK, GetTextDecorationChoicesForm form) {
        return CDI.current().select(GetTextDecorationChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextDecorationResult> getTextDecoration(UserVisitPK userVisitPK, GetTextDecorationForm form) {
        return CDI.current().select(GetTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextDecorationsResult> getTextDecorations(UserVisitPK userVisitPK, GetTextDecorationsForm form) {
        return CDI.current().select(GetTextDecorationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultTextDecoration(UserVisitPK userVisitPK, SetDefaultTextDecorationForm form) {
        return CDI.current().select(SetDefaultTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditTextDecorationResult> editTextDecoration(UserVisitPK userVisitPK, EditTextDecorationForm form) {
        return CDI.current().select(EditTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteTextDecoration(UserVisitPK userVisitPK, DeleteTextDecorationForm form) {
        return CDI.current().select(DeleteTextDecorationCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Text Decoration Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createTextDecorationDescription(UserVisitPK userVisitPK, CreateTextDecorationDescriptionForm form) {
        return CDI.current().select(CreateTextDecorationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextDecorationDescriptionResult> getTextDecorationDescription(UserVisitPK userVisitPK, GetTextDecorationDescriptionForm form) {
        return CDI.current().select(GetTextDecorationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextDecorationDescriptionsResult> getTextDecorationDescriptions(UserVisitPK userVisitPK, GetTextDecorationDescriptionsForm form) {
        return CDI.current().select(GetTextDecorationDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditTextDecorationDescriptionResult> editTextDecorationDescription(UserVisitPK userVisitPK, EditTextDecorationDescriptionForm form) {
        return CDI.current().select(EditTextDecorationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteTextDecorationDescription(UserVisitPK userVisitPK, DeleteTextDecorationDescriptionForm form) {
        return CDI.current().select(DeleteTextDecorationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Text Transformations
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<CreateTextTransformationResult> createTextTransformation(UserVisitPK userVisitPK, CreateTextTransformationForm form) {
        return CDI.current().select(CreateTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextTransformationChoicesResult> getTextTransformationChoices(UserVisitPK userVisitPK, GetTextTransformationChoicesForm form) {
        return CDI.current().select(GetTextTransformationChoicesCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextTransformationResult> getTextTransformation(UserVisitPK userVisitPK, GetTextTransformationForm form) {
        return CDI.current().select(GetTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextTransformationsResult> getTextTransformations(UserVisitPK userVisitPK, GetTextTransformationsForm form) {
        return CDI.current().select(GetTextTransformationsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> setDefaultTextTransformation(UserVisitPK userVisitPK, SetDefaultTextTransformationForm form) {
        return CDI.current().select(SetDefaultTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditTextTransformationResult> editTextTransformation(UserVisitPK userVisitPK, EditTextTransformationForm form) {
        return CDI.current().select(EditTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteTextTransformation(UserVisitPK userVisitPK, DeleteTextTransformationForm form) {
        return CDI.current().select(DeleteTextTransformationCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Text Transformation Descriptions
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createTextTransformationDescription(UserVisitPK userVisitPK, CreateTextTransformationDescriptionForm form) {
        return CDI.current().select(CreateTextTransformationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextTransformationDescriptionResult> getTextTransformationDescription(UserVisitPK userVisitPK, GetTextTransformationDescriptionForm form) {
        return CDI.current().select(GetTextTransformationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetTextTransformationDescriptionsResult> getTextTransformationDescriptions(UserVisitPK userVisitPK, GetTextTransformationDescriptionsForm form) {
        return CDI.current().select(GetTextTransformationDescriptionsCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditTextTransformationDescriptionResult> editTextTransformationDescription(UserVisitPK userVisitPK, EditTextTransformationDescriptionForm form) {
        return CDI.current().select(EditTextTransformationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteTextTransformationDescription(UserVisitPK userVisitPK, DeleteTextTransformationDescriptionForm form) {
        return CDI.current().select(DeleteTextTransformationDescriptionCommand.class).get().run(userVisitPK, form);
    }
    
    // --------------------------------------------------------------------------------
    //   Entity Appearances
    // --------------------------------------------------------------------------------
    
    @Override
    public CommandResult<VoidResult> createEntityAppearance(UserVisitPK userVisitPK, CreateEntityAppearanceForm form) {
        return CDI.current().select(CreateEntityAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<GetEntityAppearanceResult> getEntityAppearance(UserVisitPK userVisitPK, GetEntityAppearanceForm form) {
        return CDI.current().select(GetEntityAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<EditEntityAppearanceResult> editEntityAppearance(UserVisitPK userVisitPK, EditEntityAppearanceForm form) {
        return CDI.current().select(EditEntityAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    @Override
    public CommandResult<VoidResult> deleteEntityAppearance(UserVisitPK userVisitPK, DeleteEntityAppearanceForm form) {
        return CDI.current().select(DeleteEntityAppearanceCommand.class).get().run(userVisitPK, form);
    }
    
    // -------------------------------------------------------------------------
    //   Link Cardinalities
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateLinkCardinalityResult> createLinkCardinality(UserVisitPK userVisitPK, CreateLinkCardinalityForm form) {
        return CDI.current().select(CreateLinkCardinalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkCardinalitiesResult> getLinkCardinalities(UserVisitPK userVisitPK, GetLinkCardinalitiesForm form) {
        return CDI.current().select(GetLinkCardinalitiesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkCardinalityResult> getLinkCardinality(UserVisitPK userVisitPK, GetLinkCardinalityForm form) {
        return CDI.current().select(GetLinkCardinalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkCardinalityChoicesResult> getLinkCardinalityChoices(UserVisitPK userVisitPK, GetLinkCardinalityChoicesForm form) {
        return CDI.current().select(GetLinkCardinalityChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultLinkCardinality(UserVisitPK userVisitPK, SetDefaultLinkCardinalityForm form) {
        return CDI.current().select(SetDefaultLinkCardinalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditLinkCardinalityResult> editLinkCardinality(UserVisitPK userVisitPK, EditLinkCardinalityForm form) {
        return CDI.current().select(EditLinkCardinalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLinkCardinality(UserVisitPK userVisitPK, DeleteLinkCardinalityForm form) {
        return CDI.current().select(DeleteLinkCardinalityCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Link Cardinality Descriptions
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createLinkCardinalityDescription(UserVisitPK userVisitPK, CreateLinkCardinalityDescriptionForm form) {
        return CDI.current().select(CreateLinkCardinalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkCardinalityDescriptionResult> getLinkCardinalityDescription(UserVisitPK userVisitPK, GetLinkCardinalityDescriptionForm form) {
        return CDI.current().select(GetLinkCardinalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkCardinalityDescriptionsResult> getLinkCardinalityDescriptions(UserVisitPK userVisitPK, GetLinkCardinalityDescriptionsForm form) {
        return CDI.current().select(GetLinkCardinalityDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditLinkCardinalityDescriptionResult> editLinkCardinalityDescription(UserVisitPK userVisitPK, EditLinkCardinalityDescriptionForm form) {
        return CDI.current().select(EditLinkCardinalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLinkCardinalityDescription(UserVisitPK userVisitPK, DeleteLinkCardinalityDescriptionForm form) {
        return CDI.current().select(DeleteLinkCardinalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Link Directionalities
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateLinkDirectionalityResult> createLinkDirectionality(UserVisitPK userVisitPK, CreateLinkDirectionalityForm form) {
        return CDI.current().select(CreateLinkDirectionalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkDirectionalitiesResult> getLinkDirectionalities(UserVisitPK userVisitPK, GetLinkDirectionalitiesForm form) {
        return CDI.current().select(GetLinkDirectionalitiesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkDirectionalityResult> getLinkDirectionality(UserVisitPK userVisitPK, GetLinkDirectionalityForm form) {
        return CDI.current().select(GetLinkDirectionalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkDirectionalityChoicesResult> getLinkDirectionalityChoices(UserVisitPK userVisitPK, GetLinkDirectionalityChoicesForm form) {
        return CDI.current().select(GetLinkDirectionalityChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> setDefaultLinkDirectionality(UserVisitPK userVisitPK, SetDefaultLinkDirectionalityForm form) {
        return CDI.current().select(SetDefaultLinkDirectionalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditLinkDirectionalityResult> editLinkDirectionality(UserVisitPK userVisitPK, EditLinkDirectionalityForm form) {
        return CDI.current().select(EditLinkDirectionalityCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLinkDirectionality(UserVisitPK userVisitPK, DeleteLinkDirectionalityForm form) {
        return CDI.current().select(DeleteLinkDirectionalityCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Link Directionality Descriptions
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createLinkDirectionalityDescription(UserVisitPK userVisitPK, CreateLinkDirectionalityDescriptionForm form) {
        return CDI.current().select(CreateLinkDirectionalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkDirectionalityDescriptionResult> getLinkDirectionalityDescription(UserVisitPK userVisitPK, GetLinkDirectionalityDescriptionForm form) {
        return CDI.current().select(GetLinkDirectionalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkDirectionalityDescriptionsResult> getLinkDirectionalityDescriptions(UserVisitPK userVisitPK, GetLinkDirectionalityDescriptionsForm form) {
        return CDI.current().select(GetLinkDirectionalityDescriptionsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditLinkDirectionalityDescriptionResult> editLinkDirectionalityDescription(UserVisitPK userVisitPK, EditLinkDirectionalityDescriptionForm form) {
        return CDI.current().select(EditLinkDirectionalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLinkDirectionalityDescription(UserVisitPK userVisitPK, DeleteLinkDirectionalityDescriptionForm form) {
        return CDI.current().select(DeleteLinkDirectionalityDescriptionCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Link Types
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateLinkTypeResult> createLinkType(UserVisitPK userVisitPK, CreateLinkTypeForm form) {
        return CDI.current().select(CreateLinkTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkTypesResult> getLinkTypes(UserVisitPK userVisitPK, GetLinkTypesForm form) {
        return CDI.current().select(GetLinkTypesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkTypeResult> getLinkType(UserVisitPK userVisitPK, GetLinkTypeForm form) {
        return CDI.current().select(GetLinkTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkTypeChoicesResult> getLinkTypeChoices(UserVisitPK userVisitPK, GetLinkTypeChoicesForm form) {
        return CDI.current().select(GetLinkTypeChoicesCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditLinkTypeResult> editLinkType(UserVisitPK userVisitPK, EditLinkTypeForm form) {
        return CDI.current().select(EditLinkTypeCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLinkType(UserVisitPK userVisitPK, DeleteLinkTypeForm form) {
        return CDI.current().select(DeleteLinkTypeCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Link Type Translations
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<VoidResult> createLinkTypeTranslation(UserVisitPK userVisitPK, CreateLinkTypeTranslationForm form) {
        return CDI.current().select(CreateLinkTypeTranslationCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkTypeTranslationResult> getLinkTypeTranslation(UserVisitPK userVisitPK, GetLinkTypeTranslationForm form) {
        return CDI.current().select(GetLinkTypeTranslationCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkTypeTranslationsResult> getLinkTypeTranslations(UserVisitPK userVisitPK, GetLinkTypeTranslationsForm form) {
        return CDI.current().select(GetLinkTypeTranslationsCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<EditLinkTypeTranslationResult> editLinkTypeTranslation(UserVisitPK userVisitPK, EditLinkTypeTranslationForm form) {
        return CDI.current().select(EditLinkTypeTranslationCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLinkTypeTranslation(UserVisitPK userVisitPK, DeleteLinkTypeTranslationForm form) {
        return CDI.current().select(DeleteLinkTypeTranslationCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Links
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<CreateLinkResult> createLink(UserVisitPK userVisitPK, CreateLinkForm form) {
        return CDI.current().select(CreateLinkCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinkResult> getLink(UserVisitPK userVisitPK, GetLinkForm form) {
        return CDI.current().select(GetLinkCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<GetLinksResult> getLinks(UserVisitPK userVisitPK, GetLinksForm form) {
        return CDI.current().select(GetLinksCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<VoidResult> deleteLink(UserVisitPK userVisitPK, DeleteLinkForm form) {
        return CDI.current().select(DeleteLinkCommand.class).get().run(userVisitPK, form);
    }

    // -------------------------------------------------------------------------
    //   Utilities
    // -------------------------------------------------------------------------

    @Override
    public CommandResult<EncryptResult> encrypt(UserVisitPK userVisitPK, EncryptForm form) {
        return CDI.current().select(EncryptCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<DecryptResult> decrypt(UserVisitPK userVisitPK, DecryptForm form) {
        return CDI.current().select(DecryptCommand.class).get().run(userVisitPK, form);
    }

    @Override
    public CommandResult<ValidateResult> validate(UserVisitPK userVisitPK, ValidateForm form) {
        return CDI.current().select(ValidateCommand.class).get().run(userVisitPK, form);
    }

}
