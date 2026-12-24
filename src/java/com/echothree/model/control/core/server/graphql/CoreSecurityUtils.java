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

package com.echothree.model.control.core.server.graphql;

import com.echothree.control.user.core.server.command.GetAppearanceCommand;
import com.echothree.control.user.core.server.command.GetAppearancesCommand;
import com.echothree.control.user.core.server.command.GetApplicationCommand;
import com.echothree.control.user.core.server.command.GetApplicationDescriptionCommand;
import com.echothree.control.user.core.server.command.GetApplicationDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUseCommand;
import com.echothree.control.user.core.server.command.GetApplicationViewCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUseDescriptionCommand;
import com.echothree.control.user.core.server.command.GetApplicationViewDescriptionCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUseDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetApplicationViewDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUsesCommand;
import com.echothree.control.user.core.server.command.GetApplicationViewsCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorsCommand;
import com.echothree.control.user.core.server.command.GetComponentCommand;
import com.echothree.control.user.core.server.command.GetComponentStageCommand;
import com.echothree.control.user.core.server.command.GetComponentsCommand;
import com.echothree.control.user.core.server.command.GetComponentVendorCommand;
import com.echothree.control.user.core.server.command.GetComponentVersionCommand;
import com.echothree.control.user.core.server.command.GetComponentVersionsCommand;
import com.echothree.control.user.core.server.command.GetEditorCommand;
import com.echothree.control.user.core.server.command.GetEditorDescriptionCommand;
import com.echothree.control.user.core.server.command.GetEditorDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetServerServiceCommand;
import com.echothree.control.user.core.server.command.GetServerServicesCommand;
import com.echothree.control.user.core.server.command.GetServerCommand;
import com.echothree.control.user.core.server.command.GetServerDescriptionCommand;
import com.echothree.control.user.core.server.command.GetServerDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasTypeCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasTypesCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeEntityAttributeGroupCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeEntityAttributeGroupsCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeGroupCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeGroupsCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTypeCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTypesCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTranslationsCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributesCommand;
import com.echothree.control.user.core.server.command.GetEntityInstanceCommand;
import com.echothree.control.user.core.server.command.GetEntityInstanceDescriptionCommand;
import com.echothree.control.user.core.server.command.GetEntityInstanceDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetEntityInstancesCommand;
import com.echothree.control.user.core.server.command.GetEntityIntegerRangeCommand;
import com.echothree.control.user.core.server.command.GetEntityIntegerRangesCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemTranslationsCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemsCommand;
import com.echothree.control.user.core.server.command.GetEntityLongRangeCommand;
import com.echothree.control.user.core.server.command.GetEntityLongRangesCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeTranslationsCommand;
import com.echothree.control.user.core.server.command.GetEntityTypesCommand;
import com.echothree.control.user.core.server.command.GetEventsCommand;
import com.echothree.control.user.core.server.command.GetLinkCardinalitiesCommand;
import com.echothree.control.user.core.server.command.GetLinkCardinalityCommand;
import com.echothree.control.user.core.server.command.GetLinkCommand;
import com.echothree.control.user.core.server.command.GetLinkDirectionalitiesCommand;
import com.echothree.control.user.core.server.command.GetLinkDirectionalityCommand;
import com.echothree.control.user.core.server.command.GetLinkTypeCommand;
import com.echothree.control.user.core.server.command.GetLinksCommand;
import com.echothree.control.user.core.server.command.GetLinkTypeTranslationCommand;
import com.echothree.control.user.core.server.command.GetLinkTypeTranslationsCommand;
import com.echothree.control.user.core.server.command.GetLinkTypesCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeFileExtensionCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeFileExtensionsCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeUsageTypeCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeUsageTypesCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeUsagesCommand;
import com.echothree.control.user.core.server.command.GetMimeTypesCommand;
import com.echothree.control.user.core.server.command.GetProtocolCommand;
import com.echothree.control.user.core.server.command.GetProtocolDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetProtocolDescriptionCommand;
import com.echothree.control.user.core.server.command.GetServiceCommand;
import com.echothree.control.user.core.server.command.GetServiceDescriptionCommand;
import com.echothree.control.user.core.server.command.GetServiceDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetServicesCommand;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import graphql.schema.DataFetchingEnvironment;

public interface CoreSecurityUtils {

    static boolean getHasApplicationAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationCommand.class);
    }

    static boolean getHasApplicationDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationDescriptionCommand.class);
    }

    static boolean getHasApplicationDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationDescriptionsCommand.class);
    }

    static boolean getHasApplicationEditorAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationEditorCommand.class);
    }

    static boolean getHasApplicationEditorUseAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationEditorUseCommand.class);
    }

    static boolean getHasApplicationEditorUseDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationEditorUseDescriptionCommand.class);
    }

    static boolean getHasApplicationEditorUseDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationEditorUseDescriptionsCommand.class);
    }

    public static boolean getHasApplicationViewAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationViewCommand.class);
    }

    static boolean getHasApplicationViewDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationViewDescriptionCommand.class);
    }

    static boolean getHasApplicationViewDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationViewDescriptionsCommand.class);
    }

    static boolean getHasApplicationEditorUsesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationEditorUsesCommand.class);
    }

    static boolean getHasApplicationViewsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationViewsCommand.class);
    }

    static boolean getHasApplicationEditorsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetApplicationEditorsCommand.class);
    }

    static boolean getHasEditorAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEditorCommand.class);
    }

    static boolean getHasEditorDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEditorDescriptionCommand.class);
    }

    static boolean getHasEditorDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEditorDescriptionsCommand.class);
    }

    static boolean getHasComponentAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetComponentCommand.class);
    }

    static boolean getHasComponentsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetComponentsCommand.class);
    }

    static boolean getHasComponentStageAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetComponentStageCommand.class);
    }

    static boolean getHasComponentVendorAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetComponentVendorCommand.class);
    }

    static boolean getHasComponentVersionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetComponentVersionCommand.class);
    }

    static boolean getHasComponentVersionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetComponentVersionsCommand.class);
    }

    static boolean getHasProtocolAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetProtocolCommand.class);
    }

    static boolean getHasProtocolDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetProtocolDescriptionCommand.class);
    }

    static boolean getHasProtocolDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetProtocolDescriptionsCommand.class);
    }

    static boolean getHasServiceAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServiceCommand.class);
    }

    static boolean getHasServicesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServicesCommand.class);
    }

    static boolean getHasServiceDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServiceDescriptionCommand.class);
    }

    static boolean getHasServiceDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServiceDescriptionsCommand.class);
    }

    static boolean getHasServerServiceAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServerServiceCommand.class);
    }

    static boolean getHasServerServicesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServerServicesCommand.class);
    }

    static boolean getHasServerAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServerCommand.class);
    }

    static boolean getHasServerDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServerDescriptionCommand.class);
    }

    static boolean getHasServerDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetServerDescriptionsCommand.class);
    }

    static boolean getHasEventsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEventsCommand.class);
    }

    static boolean getHasEntityInstanceAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityInstanceCommand.class);
    }

    static boolean getHasEntityInstancesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityInstancesCommand.class);
    }

    static boolean getHasEntityInstanceDescriptionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityInstanceDescriptionCommand.class);
    }

    static boolean getHasEntityInstanceDescriptionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityInstanceDescriptionsCommand.class);
    }

    static boolean getHasAppearanceAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetAppearanceCommand.class);
    }

    static boolean getHasAppearancesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetAppearancesCommand.class);
    }

    static boolean getHasEntityAliasTypeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAliasTypeCommand.class);
    }

    static boolean getHasEntityAliasTypesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAliasTypesCommand.class);
    }

    static boolean getHasEntityAliasAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAliasCommand.class);
    }

    static boolean getHasEntityAttributeTypeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeTypeCommand.class);
    }

    static boolean getHasEntityAttributeTypesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeTypesCommand.class);
    }

    static boolean getHasEntityAttributeGroupAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeGroupCommand.class);
    }

    static boolean getHasEntityAttributeGroupsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeGroupsCommand.class);
    }

    static boolean getHasEntityAttributeEntityAttributeGroupAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeEntityAttributeGroupCommand.class);
    }

    static boolean getHasEntityAttributeEntityAttributeGroupsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeEntityAttributeGroupsCommand.class);
    }

    static boolean getHasEntityAttributeTranslationAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeTranslationCommand.class);
    }

    static boolean getHasEntityAttributeTranslationsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeTranslationsCommand.class);
    }

    static boolean getHasEntityAttributeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributeCommand.class);
    }

    static boolean getHasEntityAttributesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityAttributesCommand.class);
    }

    static boolean getHasEntityTypeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityTypeCommand.class);
    }

    static boolean getHasEntityTypesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityTypesCommand.class);
    }

    static boolean getHasEntityTypeTranslationAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityTypeTranslationCommand.class);
    }

    static boolean getHasEntityTypeTranslationsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityTypeTranslationsCommand.class);
    }

    static boolean getHasEntityListItemTranslationAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityListItemTranslationCommand.class);
    }

    static boolean getHasEntityListItemTranslationsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityListItemTranslationsCommand.class);
    }

    static boolean getHasEntityListItemAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityListItemCommand.class);
    }

    static boolean getHasEntityListItemsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityListItemsCommand.class);
    }

    static boolean getHasEntityLongRangeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityLongRangeCommand.class);
    }

    static boolean getHasEntityLongRangesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityLongRangesCommand.class);
    }

    static boolean getHasEntityIntegerRangeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityIntegerRangeCommand.class);
    }

    static boolean getHasEntityIntegerRangesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetEntityIntegerRangesCommand.class);
    }

    static boolean getHasMimeTypeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeCommand.class);
    }

    static boolean getHasMimeTypesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypesCommand.class);
    }

    static boolean getHasMimeTypeFileExtensionAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeFileExtensionCommand.class);
    }

    static boolean getHasMimeTypeFileExtensionsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeFileExtensionsCommand.class);
    }

    static boolean getHasMimeTypeUsageTypeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeUsageTypeCommand.class);
    }

    static boolean getHasMimeTypeUsageTypesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeUsageTypesCommand.class);
    }

//    static boolean getHasMimeTypeUsageAccess(final DataFetchingEnvironment env) {
//        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeUsageCommand.class);
//    }

    static boolean getHasMimeTypeUsagesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetMimeTypeUsagesCommand.class);
    }

    static boolean getHasLinkCardinalityAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkCardinalityCommand.class);
    }

    static boolean getHasLinkCardinalitiesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkCardinalitiesCommand.class);
    }

    static boolean getHasLinkDirectionalityAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkDirectionalityCommand.class);
    }

    static boolean getHasLinkDirectionalitiesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkDirectionalitiesCommand.class);
    }

    static boolean getHasLinkAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkCommand.class);
    }

    static boolean getHasLinksAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinksCommand.class);
    }

    static boolean getHasLinkTypeAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkTypeCommand.class);
    }

    static boolean getHasLinkTypesAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkTypesCommand.class);
    }

    static boolean getHasLinkTypeTranslationAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkTypeTranslationCommand.class);
    }

    static boolean getHasLinkTypeTranslationsAccess(final DataFetchingEnvironment env) {
        return BaseGraphQl.getGraphQlExecutionContext(env).hasAccess(GetLinkTypeTranslationsCommand.class);
    }

}
