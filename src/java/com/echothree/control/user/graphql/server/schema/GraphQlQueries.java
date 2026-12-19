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

package com.echothree.control.user.graphql.server.schema;

import com.echothree.control.user.accounting.common.AccountingUtil;
import com.echothree.control.user.accounting.server.command.GetCurrenciesCommand;
import com.echothree.control.user.accounting.server.command.GetCurrencyCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountCategoriesCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountCategoryCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountClassCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountClassesCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountTypeCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountTypesCommand;
import com.echothree.control.user.accounting.server.command.GetGlAccountsCommand;
import com.echothree.control.user.accounting.server.command.GetGlResourceTypeCommand;
import com.echothree.control.user.accounting.server.command.GetGlResourceTypesCommand;
import com.echothree.control.user.accounting.server.command.GetItemAccountingCategoriesCommand;
import com.echothree.control.user.accounting.server.command.GetItemAccountingCategoryCommand;
import com.echothree.control.user.accounting.server.command.GetSymbolPositionCommand;
import com.echothree.control.user.accounting.server.command.GetSymbolPositionsCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionEntityRoleTypeCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionEntityRoleTypesCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionGlAccountCategoriesCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionGlAccountCategoryCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionGroupCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionGroupsCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionTimeTypeCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionTimeTypesCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionTypeCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionTypesCommand;
import com.echothree.control.user.accounting.server.command.GetTransactionsCommand;
import com.echothree.control.user.campaign.common.CampaignUtil;
import com.echothree.control.user.campaign.server.command.GetCampaignCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignContentCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignContentsCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignMediumCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignMediumsCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignSourceCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignSourcesCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignTermCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignTermsCommand;
import com.echothree.control.user.campaign.server.command.GetCampaignsCommand;
import com.echothree.control.user.cancellationpolicy.common.CancellationPolicyUtil;
import com.echothree.control.user.cancellationpolicy.server.command.GetCancellationKindCommand;
import com.echothree.control.user.cancellationpolicy.server.command.GetCancellationKindsCommand;
import com.echothree.control.user.cancellationpolicy.server.command.GetCancellationPoliciesCommand;
import com.echothree.control.user.cancellationpolicy.server.command.GetCancellationPolicyCommand;
import com.echothree.control.user.chain.common.ChainUtil;
import com.echothree.control.user.chain.server.command.GetChainActionCommand;
import com.echothree.control.user.chain.server.command.GetChainActionSetCommand;
import com.echothree.control.user.chain.server.command.GetChainActionSetsCommand;
import com.echothree.control.user.chain.server.command.GetChainActionTypeCommand;
import com.echothree.control.user.chain.server.command.GetChainActionTypesCommand;
import com.echothree.control.user.chain.server.command.GetChainActionsCommand;
import com.echothree.control.user.chain.server.command.GetChainCommand;
import com.echothree.control.user.chain.server.command.GetChainEntityRoleTypeCommand;
import com.echothree.control.user.chain.server.command.GetChainEntityRoleTypesCommand;
import com.echothree.control.user.chain.server.command.GetChainInstanceCommand;
import com.echothree.control.user.chain.server.command.GetChainInstancesCommand;
import com.echothree.control.user.chain.server.command.GetChainKindCommand;
import com.echothree.control.user.chain.server.command.GetChainKindsCommand;
import com.echothree.control.user.chain.server.command.GetChainTypeCommand;
import com.echothree.control.user.chain.server.command.GetChainTypesCommand;
import com.echothree.control.user.chain.server.command.GetChainsCommand;
import com.echothree.control.user.contact.common.ContactUtil;
import com.echothree.control.user.contact.server.command.GetContactMechanismPurposeCommand;
import com.echothree.control.user.contact.server.command.GetContactMechanismPurposesCommand;
import com.echothree.control.user.contactlist.common.ContactListUtil;
import com.echothree.control.user.contactlist.server.command.GetContactListCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListContactMechanismPurposeCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListContactMechanismPurposesCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListFrequenciesCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListFrequencyCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListGroupCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListGroupsCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListTypeCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListTypesCommand;
import com.echothree.control.user.contactlist.server.command.GetContactListsCommand;
import com.echothree.control.user.contactlist.server.command.GetCustomerTypeContactListCommand;
import com.echothree.control.user.contactlist.server.command.GetCustomerTypeContactListGroupCommand;
import com.echothree.control.user.contactlist.server.command.GetCustomerTypeContactListGroupsCommand;
import com.echothree.control.user.contactlist.server.command.GetCustomerTypeContactListsCommand;
import com.echothree.control.user.contactlist.server.command.GetPartyContactListCommand;
import com.echothree.control.user.contactlist.server.command.GetPartyContactListsCommand;
import com.echothree.control.user.contactlist.server.command.GetPartyTypeContactListCommand;
import com.echothree.control.user.contactlist.server.command.GetPartyTypeContactListGroupCommand;
import com.echothree.control.user.contactlist.server.command.GetPartyTypeContactListGroupsCommand;
import com.echothree.control.user.contactlist.server.command.GetPartyTypeContactListsCommand;
import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.control.user.content.server.command.GetContentCatalogCommand;
import com.echothree.control.user.content.server.command.GetContentCatalogItemCommand;
import com.echothree.control.user.content.server.command.GetContentCatalogItemsCommand;
import com.echothree.control.user.content.server.command.GetContentCatalogsCommand;
import com.echothree.control.user.content.server.command.GetContentCategoriesCommand;
import com.echothree.control.user.content.server.command.GetContentCategoryCommand;
import com.echothree.control.user.content.server.command.GetContentCategoryItemCommand;
import com.echothree.control.user.content.server.command.GetContentCategoryItemsCommand;
import com.echothree.control.user.content.server.command.GetContentCollectionCommand;
import com.echothree.control.user.content.server.command.GetContentCollectionsCommand;
import com.echothree.control.user.content.server.command.GetContentPageAreaCommand;
import com.echothree.control.user.content.server.command.GetContentPageAreaTypeCommand;
import com.echothree.control.user.content.server.command.GetContentPageAreaTypesCommand;
import com.echothree.control.user.content.server.command.GetContentPageAreasCommand;
import com.echothree.control.user.content.server.command.GetContentPageCommand;
import com.echothree.control.user.content.server.command.GetContentPageLayoutAreaCommand;
import com.echothree.control.user.content.server.command.GetContentPageLayoutAreasCommand;
import com.echothree.control.user.content.server.command.GetContentPageLayoutCommand;
import com.echothree.control.user.content.server.command.GetContentPageLayoutsCommand;
import com.echothree.control.user.content.server.command.GetContentPagesCommand;
import com.echothree.control.user.content.server.command.GetContentSectionCommand;
import com.echothree.control.user.content.server.command.GetContentSectionsCommand;
import com.echothree.control.user.content.server.command.GetContentWebAddressCommand;
import com.echothree.control.user.content.server.command.GetContentWebAddressCorsPoliciesCommand;
import com.echothree.control.user.content.server.command.GetContentWebAddressServersCommand;
import com.echothree.control.user.content.server.command.GetContentWebAddressCorsPolicyCommand;
import com.echothree.control.user.content.server.command.GetContentWebAddressServerCommand;
import com.echothree.control.user.content.server.command.GetContentWebAddressesCommand;
import com.echothree.control.user.core.common.CoreUtil;
import com.echothree.control.user.core.server.command.GetAppearanceCommand;
import com.echothree.control.user.core.server.command.GetAppearancesCommand;
import com.echothree.control.user.core.server.command.GetApplicationCommand;
import com.echothree.control.user.core.server.command.GetApplicationDescriptionCommand;
import com.echothree.control.user.core.server.command.GetApplicationDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUseCommand;
import com.echothree.control.user.core.server.command.GetApplicationViewCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUseDescriptionCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUseDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorUsesCommand;
import com.echothree.control.user.core.server.command.GetApplicationViewsCommand;
import com.echothree.control.user.core.server.command.GetApplicationEditorsCommand;
import com.echothree.control.user.core.server.command.GetApplicationsCommand;
import com.echothree.control.user.core.server.command.GetColorCommand;
import com.echothree.control.user.core.server.command.GetColorsCommand;
import com.echothree.control.user.core.server.command.GetComponentCommand;
import com.echothree.control.user.core.server.command.GetComponentsCommand;
import com.echothree.control.user.core.server.command.GetComponentStageCommand;
import com.echothree.control.user.core.server.command.GetComponentStagesCommand;
import com.echothree.control.user.core.server.command.GetComponentVersionCommand;
import com.echothree.control.user.core.server.command.GetComponentVersionsCommand;
import com.echothree.control.user.core.server.command.GetComponentVendorCommand;
import com.echothree.control.user.core.server.command.GetComponentVendorsCommand;
import com.echothree.control.user.core.server.command.GetEditorCommand;
import com.echothree.control.user.core.server.command.GetEditorDescriptionCommand;
import com.echothree.control.user.core.server.command.GetEditorDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetEditorsCommand;
import com.echothree.control.user.core.server.command.GetServerCommand;
import com.echothree.control.user.core.server.command.GetServerServiceCommand;
import com.echothree.control.user.core.server.command.GetProtocolCommand;
import com.echothree.control.user.core.server.command.GetServiceCommand;
import com.echothree.control.user.core.server.command.GetServerDescriptionCommand;
import com.echothree.control.user.core.server.command.GetProtocolDescriptionCommand;
import com.echothree.control.user.core.server.command.GetServiceDescriptionCommand;
import com.echothree.control.user.core.server.command.GetServerDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetServerServicesCommand;
import com.echothree.control.user.core.server.command.GetProtocolDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetServiceDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetServersCommand;
import com.echothree.control.user.core.server.command.GetProtocolsCommand;
import com.echothree.control.user.core.server.command.GetServicesCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasTypeCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasTypesCommand;
import com.echothree.control.user.core.server.command.GetEntityAliasesCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeEntityAttributeGroupCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeEntityAttributeGroupsCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeGroupCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeGroupsCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTypeCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTypesCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributeTranslationsCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemsCommand;
import com.echothree.control.user.core.server.command.GetEntityListItemTranslationsCommand;
import com.echothree.control.user.core.server.command.GetEntityAttributesCommand;
import com.echothree.control.user.core.server.command.GetEntityInstanceCommand;
import com.echothree.control.user.core.server.command.GetEntityInstanceDescriptionCommand;
import com.echothree.control.user.core.server.command.GetEntityInstanceDescriptionsCommand;
import com.echothree.control.user.core.server.command.GetEntityInstancesCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeTranslationCommand;
import com.echothree.control.user.core.server.command.GetEntityTypesCommand;
import com.echothree.control.user.core.server.command.GetEntityTypeTranslationsCommand;
import com.echothree.control.user.core.server.command.GetEventTypeCommand;
import com.echothree.control.user.core.server.command.GetEventTypesCommand;
import com.echothree.control.user.core.server.command.GetEventsCommand;
import com.echothree.control.user.core.server.command.GetFontStyleCommand;
import com.echothree.control.user.core.server.command.GetFontStylesCommand;
import com.echothree.control.user.core.server.command.GetFontWeightCommand;
import com.echothree.control.user.core.server.command.GetFontWeightsCommand;
import com.echothree.control.user.core.server.command.GetLinkCardinalitiesCommand;
import com.echothree.control.user.core.server.command.GetLinkCardinalityCommand;
import com.echothree.control.user.core.server.command.GetLinkDirectionalitiesCommand;
import com.echothree.control.user.core.server.command.GetLinkDirectionalityCommand;
import com.echothree.control.user.core.server.command.GetLinkCommand;
import com.echothree.control.user.core.server.command.GetLinksCommand;
import com.echothree.control.user.core.server.command.GetLinkTypeCommand;
import com.echothree.control.user.core.server.command.GetLinkTypeTranslationCommand;
import com.echothree.control.user.core.server.command.GetLinkTypeTranslationsCommand;
import com.echothree.control.user.core.server.command.GetLinkTypesCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeFileExtensionCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeFileExtensionsCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeUsageTypeCommand;
import com.echothree.control.user.core.server.command.GetMimeTypeUsageTypesCommand;
import com.echothree.control.user.core.server.command.GetMimeTypesCommand;
import com.echothree.control.user.core.server.command.GetTextDecorationCommand;
import com.echothree.control.user.core.server.command.GetTextDecorationsCommand;
import com.echothree.control.user.core.server.command.GetTextTransformationCommand;
import com.echothree.control.user.core.server.command.GetTextTransformationsCommand;
import com.echothree.control.user.customer.common.CustomerUtil;
import com.echothree.control.user.customer.server.command.GetCustomerCommand;
import com.echothree.control.user.customer.server.command.GetCustomerTypeCommand;
import com.echothree.control.user.customer.server.command.GetCustomerTypePaymentMethodCommand;
import com.echothree.control.user.customer.server.command.GetCustomerTypePaymentMethodsCommand;
import com.echothree.control.user.customer.server.command.GetCustomerTypeShippingMethodCommand;
import com.echothree.control.user.customer.server.command.GetCustomerTypeShippingMethodsCommand;
import com.echothree.control.user.customer.server.command.GetCustomerTypesCommand;
import com.echothree.control.user.customer.server.command.GetCustomersCommand;
import com.echothree.control.user.employee.common.EmployeeUtil;
import com.echothree.control.user.employee.server.command.GetEmployeeCommand;
import com.echothree.control.user.employee.server.command.GetEmployeesCommand;
import com.echothree.control.user.filter.common.FilterUtil;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentAmountCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentAmountsCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentFixedAmountCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentFixedAmountsCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentPercentCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentPercentsCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentSourceCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentSourcesCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentTypeCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentTypesCommand;
import com.echothree.control.user.filter.server.command.GetFilterAdjustmentsCommand;
import com.echothree.control.user.filter.server.command.GetFilterCommand;
import com.echothree.control.user.filter.server.command.GetFilterEntranceStepCommand;
import com.echothree.control.user.filter.server.command.GetFilterEntranceStepsCommand;
import com.echothree.control.user.filter.server.command.GetFilterKindCommand;
import com.echothree.control.user.filter.server.command.GetFilterKindsCommand;
import com.echothree.control.user.filter.server.command.GetFilterStepCommand;
import com.echothree.control.user.filter.server.command.GetFilterStepDestinationCommand;
import com.echothree.control.user.filter.server.command.GetFilterStepDestinationsCommand;
import com.echothree.control.user.filter.server.command.GetFilterStepElementCommand;
import com.echothree.control.user.filter.server.command.GetFilterStepElementsCommand;
import com.echothree.control.user.filter.server.command.GetFilterStepsCommand;
import com.echothree.control.user.filter.server.command.GetFilterTypeCommand;
import com.echothree.control.user.filter.server.command.GetFilterTypesCommand;
import com.echothree.control.user.filter.server.command.GetFiltersCommand;
import com.echothree.control.user.geo.common.GeoUtil;
import com.echothree.control.user.geo.server.command.GetCitiesCommand;
import com.echothree.control.user.geo.server.command.GetCityCommand;
import com.echothree.control.user.geo.server.command.GetCountiesCommand;
import com.echothree.control.user.geo.server.command.GetCountriesCommand;
import com.echothree.control.user.geo.server.command.GetCountryCommand;
import com.echothree.control.user.geo.server.command.GetCountyCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeAliasCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeAliasTypeCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeAliasTypesCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeAliasesCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeCurrenciesCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeCurrencyCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeDateTimeFormatCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeDateTimeFormatsCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeLanguageCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeLanguagesCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeScopeCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeScopesCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeTimeZoneCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeTimeZonesCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeTypeCommand;
import com.echothree.control.user.geo.server.command.GetGeoCodeTypesCommand;
import com.echothree.control.user.geo.server.command.GetStateCommand;
import com.echothree.control.user.geo.server.command.GetStatesCommand;
import com.echothree.control.user.geo.server.command.GetZipCodeCommand;
import com.echothree.control.user.geo.server.command.GetZipCodesCommand;
import com.echothree.control.user.inventory.common.InventoryUtil;
import com.echothree.control.user.inventory.server.command.GetAllocationPrioritiesCommand;
import com.echothree.control.user.inventory.server.command.GetAllocationPriorityCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryAdjustmentTypeCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryAdjustmentTypesCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryBucketTypeCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryBucketTypesCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryConditionCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryConditionsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryCostingMethodCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryCostingMethodsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryCostingPoolCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryCostingPoolsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryDispositionAdjustmentCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryDispositionAdjustmentsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryDispositionCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryDispositionsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLayerBucketCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLayerBucketsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLayerCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLayersCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLocationBucketCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLocationBucketsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLocationCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLocationGroupCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLocationGroupsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryLocationsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionReasonCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionReasonsCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionRoleTypeCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionRoleTypesCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionTimeTypeCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionTimeTypesCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionTypeCommand;
import com.echothree.control.user.inventory.server.command.GetInventoryTransactionTypesCommand;
import com.echothree.control.user.inventory.server.command.GetLotCommand;
import com.echothree.control.user.inventory.server.command.GetLotsCommand;
import com.echothree.control.user.inventory.server.command.GetPartyBucketCommand;
import com.echothree.control.user.inventory.server.command.GetPartyBucketsCommand;
import com.echothree.control.user.inventory.server.command.GetPartyInventoryCostingMethodCommand;
import com.echothree.control.user.inventory.server.command.GetPartyInventoryCostingMethodsCommand;
import com.echothree.control.user.item.common.ItemUtil;
import com.echothree.control.user.item.server.command.GetItemAliasChecksumTypeCommand;
import com.echothree.control.user.item.server.command.GetItemAliasChecksumTypesCommand;
import com.echothree.control.user.item.server.command.GetItemAliasCommand;
import com.echothree.control.user.item.server.command.GetItemAliasTypeCommand;
import com.echothree.control.user.item.server.command.GetItemAliasTypesCommand;
import com.echothree.control.user.item.server.command.GetItemAliasesCommand;
import com.echothree.control.user.item.server.command.GetItemCategoriesCommand;
import com.echothree.control.user.item.server.command.GetItemCategoryCommand;
import com.echothree.control.user.item.server.command.GetItemCommand;
import com.echothree.control.user.item.server.command.GetItemDeliveryTypeCommand;
import com.echothree.control.user.item.server.command.GetItemDeliveryTypesCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionTypeCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionTypeUseCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionTypeUseTypeCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionTypeUseTypesCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionTypeUsesCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionTypesCommand;
import com.echothree.control.user.item.server.command.GetItemDescriptionsCommand;
import com.echothree.control.user.item.server.command.GetItemImageTypeCommand;
import com.echothree.control.user.item.server.command.GetItemImageTypesCommand;
import com.echothree.control.user.item.server.command.GetItemInventoryTypeCommand;
import com.echothree.control.user.item.server.command.GetItemInventoryTypesCommand;
import com.echothree.control.user.item.server.command.GetItemPriceCommand;
import com.echothree.control.user.item.server.command.GetItemPriceTypeCommand;
import com.echothree.control.user.item.server.command.GetItemPriceTypesCommand;
import com.echothree.control.user.item.server.command.GetItemPricesCommand;
import com.echothree.control.user.item.server.command.GetItemTypeCommand;
import com.echothree.control.user.item.server.command.GetItemTypesCommand;
import com.echothree.control.user.item.server.command.GetItemUnitOfMeasureTypeCommand;
import com.echothree.control.user.item.server.command.GetItemUnitOfMeasureTypesCommand;
import com.echothree.control.user.item.server.command.GetItemUseTypeCommand;
import com.echothree.control.user.item.server.command.GetItemUseTypesCommand;
import com.echothree.control.user.item.server.command.GetItemVolumeTypeCommand;
import com.echothree.control.user.item.server.command.GetItemVolumeTypesCommand;
import com.echothree.control.user.item.server.command.GetItemWeightTypeCommand;
import com.echothree.control.user.item.server.command.GetItemWeightTypesCommand;
import com.echothree.control.user.item.server.command.GetItemsCommand;
import com.echothree.control.user.item.server.command.GetRelatedItemCommand;
import com.echothree.control.user.item.server.command.GetRelatedItemTypeCommand;
import com.echothree.control.user.item.server.command.GetRelatedItemTypesCommand;
import com.echothree.control.user.item.server.command.GetRelatedItemsCommand;
import com.echothree.control.user.offer.common.OfferUtil;
import com.echothree.control.user.offer.server.command.GetOfferCommand;
import com.echothree.control.user.offer.server.command.GetOfferCustomerTypeCommand;
import com.echothree.control.user.offer.server.command.GetOfferCustomerTypesCommand;
import com.echothree.control.user.offer.server.command.GetOfferItemCommand;
import com.echothree.control.user.offer.server.command.GetOfferItemPriceCommand;
import com.echothree.control.user.offer.server.command.GetOfferItemPricesCommand;
import com.echothree.control.user.offer.server.command.GetOfferItemsCommand;
import com.echothree.control.user.offer.server.command.GetOfferNameElementCommand;
import com.echothree.control.user.offer.server.command.GetOfferNameElementsCommand;
import com.echothree.control.user.offer.server.command.GetOfferUseCommand;
import com.echothree.control.user.offer.server.command.GetOfferUsesCommand;
import com.echothree.control.user.offer.server.command.GetOffersCommand;
import com.echothree.control.user.offer.server.command.GetUseCommand;
import com.echothree.control.user.offer.server.command.GetUseNameElementCommand;
import com.echothree.control.user.offer.server.command.GetUseNameElementsCommand;
import com.echothree.control.user.offer.server.command.GetUseTypeCommand;
import com.echothree.control.user.offer.server.command.GetUseTypesCommand;
import com.echothree.control.user.offer.server.command.GetUsesCommand;
import com.echothree.control.user.order.common.OrderUtil;
import com.echothree.control.user.order.server.command.GetOrderPrioritiesCommand;
import com.echothree.control.user.order.server.command.GetOrderPriorityCommand;
import com.echothree.control.user.order.server.command.GetOrderTimeTypeCommand;
import com.echothree.control.user.order.server.command.GetOrderTimeTypesCommand;
import com.echothree.control.user.order.server.command.GetOrderTypeCommand;
import com.echothree.control.user.order.server.command.GetOrderTypesCommand;
import com.echothree.control.user.party.common.PartyUtil;
import com.echothree.control.user.party.server.command.GetCompaniesCommand;
import com.echothree.control.user.party.server.command.GetCompanyCommand;
import com.echothree.control.user.party.server.command.GetDateTimeFormatCommand;
import com.echothree.control.user.party.server.command.GetDateTimeFormatsCommand;
import com.echothree.control.user.party.server.command.GetDepartmentCommand;
import com.echothree.control.user.party.server.command.GetDepartmentsCommand;
import com.echothree.control.user.party.server.command.GetDivisionCommand;
import com.echothree.control.user.party.server.command.GetDivisionsCommand;
import com.echothree.control.user.party.server.command.GetLanguageCommand;
import com.echothree.control.user.party.server.command.GetLanguagesCommand;
import com.echothree.control.user.party.server.command.GetNameSuffixesCommand;
import com.echothree.control.user.party.server.command.GetPartiesCommand;
import com.echothree.control.user.party.server.command.GetPartyAliasCommand;
import com.echothree.control.user.party.server.command.GetPartyAliasTypeCommand;
import com.echothree.control.user.party.server.command.GetPartyAliasTypesCommand;
import com.echothree.control.user.party.server.command.GetPartyAliasesCommand;
import com.echothree.control.user.party.server.command.GetPartyApplicationEditorUseCommand;
import com.echothree.control.user.party.server.command.GetPartyApplicationEditorUsesCommand;
import com.echothree.control.user.party.server.command.GetPartyCommand;
import com.echothree.control.user.party.server.command.GetPartyApplicationViewCameraPreferenceCommand;
import com.echothree.control.user.party.server.command.GetPartyApplicationViewCameraCommand;
import com.echothree.control.user.party.server.command.GetPartyEntityInstancePositionCommand;
import com.echothree.control.user.party.server.command.GetPartyApplicationViewCameraPreferencesCommand;
import com.echothree.control.user.party.server.command.GetPartyApplicationViewCamerasCommand;
import com.echothree.control.user.party.server.command.GetPartyEntityInstancePositionsCommand;
import com.echothree.control.user.party.server.command.GetPartyEntityTypeCommand;
import com.echothree.control.user.party.server.command.GetPartyEntityTypesCommand;
import com.echothree.control.user.party.server.command.GetPartyTypeCommand;
import com.echothree.control.user.party.server.command.GetPartyTypesCommand;
import com.echothree.control.user.party.server.command.GetPersonalTitlesCommand;
import com.echothree.control.user.party.server.command.GetRoleTypeCommand;
import com.echothree.control.user.party.server.command.GetRoleTypesCommand;
import com.echothree.control.user.party.server.command.GetTimeZoneCommand;
import com.echothree.control.user.party.server.command.GetTimeZonesCommand;
import com.echothree.control.user.payment.common.PaymentUtil;
import com.echothree.control.user.payment.server.command.GetPaymentMethodCommand;
import com.echothree.control.user.payment.server.command.GetPaymentMethodTypeCommand;
import com.echothree.control.user.payment.server.command.GetPaymentMethodTypesCommand;
import com.echothree.control.user.payment.server.command.GetPaymentMethodsCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorActionTypeCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorActionTypesCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorResultCodeCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorResultCodesCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorTransactionCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorTransactionsCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorTypeCodeCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorTypeCodeTypeCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorTypeCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorTypesCommand;
import com.echothree.control.user.payment.server.command.GetPaymentProcessorsCommand;
import com.echothree.control.user.period.common.PeriodUtil;
import com.echothree.control.user.period.server.command.GetFiscalPeriodCommand;
import com.echothree.control.user.period.server.command.GetFiscalPeriodsCommand;
import com.echothree.control.user.period.server.command.GetPeriodKindCommand;
import com.echothree.control.user.period.server.command.GetPeriodKindsCommand;
import com.echothree.control.user.period.server.command.GetPeriodTypeCommand;
import com.echothree.control.user.period.server.command.GetPeriodTypesCommand;
import com.echothree.control.user.queue.common.QueueUtil;
import com.echothree.control.user.queue.server.command.GetQueueTypeCommand;
import com.echothree.control.user.queue.server.command.GetQueueTypesCommand;
import com.echothree.control.user.returnpolicy.common.ReturnPolicyUtil;
import com.echothree.control.user.returnpolicy.server.command.GetReturnKindCommand;
import com.echothree.control.user.returnpolicy.server.command.GetReturnKindsCommand;
import com.echothree.control.user.returnpolicy.server.command.GetReturnPoliciesCommand;
import com.echothree.control.user.returnpolicy.server.command.GetReturnPolicyCommand;
import com.echothree.control.user.search.common.SearchUtil;
import com.echothree.control.user.search.server.command.GetComponentVendorResultsCommand;
import com.echothree.control.user.search.server.command.GetContentCatalogItemResultsCommand;
import com.echothree.control.user.search.server.command.GetContentCatalogResultsCommand;
import com.echothree.control.user.search.server.command.GetContentCategoryResultsCommand;
import com.echothree.control.user.search.server.command.GetCustomerResultsCommand;
import com.echothree.control.user.search.server.command.GetEmployeeResultsCommand;
import com.echothree.control.user.search.server.command.GetEntityAliasTypeResultsCommand;
import com.echothree.control.user.search.server.command.GetEntityAttributeGroupResultsCommand;
import com.echothree.control.user.search.server.command.GetEntityAttributeResultsCommand;
import com.echothree.control.user.search.server.command.GetEntityListItemResultsCommand;
import com.echothree.control.user.search.server.command.GetEntityTypeResultsCommand;
import com.echothree.control.user.search.server.command.GetItemResultsCommand;
import com.echothree.control.user.search.server.command.GetSearchCheckSpellingActionTypeCommand;
import com.echothree.control.user.search.server.command.GetSearchCheckSpellingActionTypesCommand;
import com.echothree.control.user.search.server.command.GetSearchDefaultOperatorCommand;
import com.echothree.control.user.search.server.command.GetSearchDefaultOperatorsCommand;
import com.echothree.control.user.search.server.command.GetSearchKindCommand;
import com.echothree.control.user.search.server.command.GetSearchKindsCommand;
import com.echothree.control.user.search.server.command.GetSearchResultActionTypeCommand;
import com.echothree.control.user.search.server.command.GetSearchResultActionTypesCommand;
import com.echothree.control.user.search.server.command.GetSearchSortDirectionCommand;
import com.echothree.control.user.search.server.command.GetSearchSortDirectionsCommand;
import com.echothree.control.user.search.server.command.GetSearchSortOrderCommand;
import com.echothree.control.user.search.server.command.GetSearchSortOrdersCommand;
import com.echothree.control.user.search.server.command.GetSearchTypeCommand;
import com.echothree.control.user.search.server.command.GetSearchTypesCommand;
import com.echothree.control.user.search.server.command.GetSearchUseTypeCommand;
import com.echothree.control.user.search.server.command.GetSearchUseTypesCommand;
import com.echothree.control.user.search.server.command.GetShippingMethodResultsCommand;
import com.echothree.control.user.search.server.command.GetVendorResultsCommand;
import com.echothree.control.user.search.server.command.GetWarehouseResultsCommand;
import com.echothree.control.user.security.common.SecurityUtil;
import com.echothree.control.user.security.server.command.GetSecurityRoleCommand;
import com.echothree.control.user.security.server.command.GetSecurityRoleGroupCommand;
import com.echothree.control.user.security.server.command.GetSecurityRoleGroupsCommand;
import com.echothree.control.user.security.server.command.GetSecurityRolesCommand;
import com.echothree.control.user.selector.common.SelectorUtil;
import com.echothree.control.user.selector.server.command.GetSelectorCommand;
import com.echothree.control.user.selector.server.command.GetSelectorKindCommand;
import com.echothree.control.user.selector.server.command.GetSelectorKindsCommand;
import com.echothree.control.user.selector.server.command.GetSelectorTypeCommand;
import com.echothree.control.user.selector.server.command.GetSelectorTypesCommand;
import com.echothree.control.user.selector.server.command.GetSelectorsCommand;
import com.echothree.control.user.sequence.common.SequenceUtil;
import com.echothree.control.user.sequence.server.command.GetSequenceChecksumTypeCommand;
import com.echothree.control.user.sequence.server.command.GetSequenceChecksumTypesCommand;
import com.echothree.control.user.sequence.server.command.GetSequenceCommand;
import com.echothree.control.user.sequence.server.command.GetSequenceEncoderTypeCommand;
import com.echothree.control.user.sequence.server.command.GetSequenceEncoderTypesCommand;
import com.echothree.control.user.sequence.server.command.GetSequenceTypeCommand;
import com.echothree.control.user.sequence.server.command.GetSequenceTypesCommand;
import com.echothree.control.user.sequence.server.command.GetSequencesCommand;
import com.echothree.control.user.shipment.common.ShipmentUtil;
import com.echothree.control.user.shipment.server.command.GetFreeOnBoardCommand;
import com.echothree.control.user.shipment.server.command.GetFreeOnBoardsCommand;
import com.echothree.control.user.shipping.common.ShippingUtil;
import com.echothree.control.user.shipping.server.command.GetShippingMethodCommand;
import com.echothree.control.user.shipping.server.command.GetShippingMethodsCommand;
import com.echothree.control.user.subscription.common.SubscriptionUtil;
import com.echothree.control.user.subscription.server.command.GetSubscriptionCommand;
import com.echothree.control.user.subscription.server.command.GetSubscriptionKindCommand;
import com.echothree.control.user.subscription.server.command.GetSubscriptionKindsCommand;
import com.echothree.control.user.subscription.server.command.GetSubscriptionTypeCommand;
import com.echothree.control.user.subscription.server.command.GetSubscriptionTypesCommand;
import com.echothree.control.user.subscription.server.command.GetSubscriptionsCommand;
import com.echothree.control.user.tag.common.TagUtil;
import com.echothree.control.user.tag.server.command.GetEntityTagCommand;
import com.echothree.control.user.tag.server.command.GetEntityTagsCommand;
import com.echothree.control.user.tag.server.command.GetTagCommand;
import com.echothree.control.user.tag.server.command.GetTagScopeCommand;
import com.echothree.control.user.tag.server.command.GetTagScopeEntityTypeCommand;
import com.echothree.control.user.tag.server.command.GetTagScopeEntityTypesCommand;
import com.echothree.control.user.tag.server.command.GetTagScopesCommand;
import com.echothree.control.user.tag.server.command.GetTagsCommand;
import com.echothree.control.user.term.common.TermUtil;
import com.echothree.control.user.term.server.command.GetTermCommand;
import com.echothree.control.user.term.server.command.GetTermTypeCommand;
import com.echothree.control.user.term.server.command.GetTermTypesCommand;
import com.echothree.control.user.term.server.command.GetTermsCommand;
import com.echothree.control.user.uom.common.UomUtil;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureKindCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureKindUseCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureKindUseTypeCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureKindUseTypesCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureKindUsesCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureKindsCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureTypeCommand;
import com.echothree.control.user.uom.server.command.GetUnitOfMeasureTypesCommand;
import com.echothree.control.user.user.common.UserUtil;
import com.echothree.control.user.user.server.command.GetRecoveryQuestionCommand;
import com.echothree.control.user.user.server.command.GetRecoveryQuestionsCommand;
import com.echothree.control.user.user.server.command.GetUserLoginCommand;
import com.echothree.control.user.user.server.command.GetUserVisitGroupCommand;
import com.echothree.control.user.user.server.command.GetUserVisitGroupsCommand;
import com.echothree.control.user.vendor.common.VendorUtil;
import com.echothree.control.user.vendor.server.command.GetItemPurchasingCategoriesCommand;
import com.echothree.control.user.vendor.server.command.GetItemPurchasingCategoryCommand;
import com.echothree.control.user.vendor.server.command.GetVendorCommand;
import com.echothree.control.user.vendor.server.command.GetVendorItemCommand;
import com.echothree.control.user.vendor.server.command.GetVendorItemCostCommand;
import com.echothree.control.user.vendor.server.command.GetVendorItemCostsCommand;
import com.echothree.control.user.vendor.server.command.GetVendorItemsCommand;
import com.echothree.control.user.vendor.server.command.GetVendorTypeCommand;
import com.echothree.control.user.vendor.server.command.GetVendorTypesCommand;
import com.echothree.control.user.vendor.server.command.GetVendorsCommand;
import com.echothree.control.user.warehouse.common.WarehouseUtil;
import com.echothree.control.user.warehouse.server.command.GetLocationCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationNameElementCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationNameElementsCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationTypeCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationTypesCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationUseTypeCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationUseTypesCommand;
import com.echothree.control.user.warehouse.server.command.GetLocationsCommand;
import com.echothree.control.user.warehouse.server.command.GetWarehouseCommand;
import com.echothree.control.user.warehouse.server.command.GetWarehouseTypeCommand;
import com.echothree.control.user.warehouse.server.command.GetWarehouseTypesCommand;
import com.echothree.control.user.warehouse.server.command.GetWarehousesCommand;
import com.echothree.control.user.wishlist.common.WishlistUtil;
import com.echothree.control.user.wishlist.server.command.GetWishlistPrioritiesCommand;
import com.echothree.control.user.wishlist.server.command.GetWishlistPriorityCommand;
import com.echothree.control.user.wishlist.server.command.GetWishlistTypeCommand;
import com.echothree.control.user.wishlist.server.command.GetWishlistTypesCommand;
import com.echothree.control.user.workflow.common.WorkflowUtil;
import com.echothree.control.user.workflow.server.command.GetWorkflowCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationPartyTypeCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationPartyTypesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationSecurityRoleCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationSecurityRolesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationSelectorCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationSelectorsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationStepCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationStepsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowDestinationsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntityStatusesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntityTypeCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntityTypesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntrancePartyTypeCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntrancePartyTypesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceSecurityRoleCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceSecurityRolesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceSelectorCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceSelectorsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceStepCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntranceStepsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowEntrancesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowSelectorKindCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowSelectorKindsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowStepCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowStepTypeCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowStepTypesCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowStepsCommand;
import com.echothree.control.user.workflow.server.command.GetWorkflowsCommand;
import com.echothree.model.control.accounting.server.graphql.CurrencyObject;
import com.echothree.model.control.accounting.server.graphql.GlAccountCategoryObject;
import com.echothree.model.control.accounting.server.graphql.GlAccountClassObject;
import com.echothree.model.control.accounting.server.graphql.GlAccountObject;
import com.echothree.model.control.accounting.server.graphql.GlAccountTypeObject;
import com.echothree.model.control.accounting.server.graphql.GlResourceTypeObject;
import com.echothree.model.control.accounting.server.graphql.ItemAccountingCategoryObject;
import com.echothree.model.control.accounting.server.graphql.SymbolPositionObject;
import com.echothree.model.control.accounting.server.graphql.TransactionEntityRoleTypeObject;
import com.echothree.model.control.accounting.server.graphql.TransactionGlAccountCategoryObject;
import com.echothree.model.control.accounting.server.graphql.TransactionGroupObject;
import com.echothree.model.control.accounting.server.graphql.TransactionObject;
import com.echothree.model.control.accounting.server.graphql.TransactionTimeTypeObject;
import com.echothree.model.control.accounting.server.graphql.TransactionTypeObject;
import com.echothree.model.control.campaign.server.graphql.CampaignContentObject;
import com.echothree.model.control.campaign.server.graphql.CampaignMediumObject;
import com.echothree.model.control.campaign.server.graphql.CampaignObject;
import com.echothree.model.control.campaign.server.graphql.CampaignSourceObject;
import com.echothree.model.control.campaign.server.graphql.CampaignTermObject;
import com.echothree.model.control.cancellationpolicy.server.graphql.CancellationKindObject;
import com.echothree.model.control.cancellationpolicy.server.graphql.CancellationPolicyObject;
import com.echothree.model.control.chain.server.graphql.ChainActionObject;
import com.echothree.model.control.chain.server.graphql.ChainActionSetObject;
import com.echothree.model.control.chain.server.graphql.ChainActionTypeObject;
import com.echothree.model.control.chain.server.graphql.ChainEntityRoleTypeObject;
import com.echothree.model.control.chain.server.graphql.ChainInstanceObject;
import com.echothree.model.control.chain.server.graphql.ChainKindObject;
import com.echothree.model.control.chain.server.graphql.ChainObject;
import com.echothree.model.control.chain.server.graphql.ChainTypeObject;
import com.echothree.model.control.contact.server.graphql.ContactMechanismPurposeObject;
import com.echothree.model.control.contactlist.server.graphql.ContactListContactMechanismPurposeObject;
import com.echothree.model.control.contactlist.server.graphql.ContactListFrequencyObject;
import com.echothree.model.control.contactlist.server.graphql.ContactListGroupObject;
import com.echothree.model.control.contactlist.server.graphql.ContactListObject;
import com.echothree.model.control.contactlist.server.graphql.ContactListTypeObject;
import com.echothree.model.control.contactlist.server.graphql.CustomerTypeContactListGroupObject;
import com.echothree.model.control.contactlist.server.graphql.CustomerTypeContactListObject;
import com.echothree.model.control.contactlist.server.graphql.PartyContactListObject;
import com.echothree.model.control.contactlist.server.graphql.PartyTypeContactListGroupObject;
import com.echothree.model.control.contactlist.server.graphql.PartyTypeContactListObject;
import com.echothree.model.control.content.server.graphql.ContentCatalogItemObject;
import com.echothree.model.control.content.server.graphql.ContentCatalogObject;
import com.echothree.model.control.content.server.graphql.ContentCategoryItemObject;
import com.echothree.model.control.content.server.graphql.ContentCategoryObject;
import com.echothree.model.control.content.server.graphql.ContentCollectionObject;
import com.echothree.model.control.content.server.graphql.ContentPageAreaObject;
import com.echothree.model.control.content.server.graphql.ContentPageAreaTypeObject;
import com.echothree.model.control.content.server.graphql.ContentPageLayoutAreaObject;
import com.echothree.model.control.content.server.graphql.ContentPageLayoutObject;
import com.echothree.model.control.content.server.graphql.ContentPageObject;
import com.echothree.model.control.content.server.graphql.ContentSectionObject;
import com.echothree.model.control.content.server.graphql.ContentWebAddressObject;
import com.echothree.model.control.content.server.graphql.ContentWebAddressCorsPolicyObject;
import com.echothree.model.control.content.server.graphql.ContentWebAddressServerObject;
import com.echothree.model.control.core.server.graphql.AppearanceObject;
import com.echothree.model.control.core.server.graphql.ApplicationDescriptionObject;
import com.echothree.model.control.core.server.graphql.ApplicationEditorObject;
import com.echothree.model.control.core.server.graphql.ApplicationEditorUseObject;
import com.echothree.model.control.core.server.graphql.ApplicationViewObject;
import com.echothree.model.control.core.server.graphql.ApplicationEditorUseDescriptionObject;
import com.echothree.model.control.core.server.graphql.ApplicationObject;
import com.echothree.model.control.core.server.graphql.ColorObject;
import com.echothree.model.control.core.server.graphql.ComponentObject;
import com.echothree.model.control.core.server.graphql.ComponentStageObject;
import com.echothree.model.control.core.server.graphql.ComponentVendorObject;
import com.echothree.model.control.core.server.graphql.ComponentVersionObject;
import com.echothree.model.control.core.server.graphql.EditorDescriptionObject;
import com.echothree.model.control.core.server.graphql.EditorObject;
import com.echothree.model.control.core.server.graphql.ServerDescriptionObject;
import com.echothree.model.control.core.server.graphql.ProtocolDescriptionObject;
import com.echothree.model.control.core.server.graphql.ServiceDescriptionObject;
import com.echothree.model.control.core.server.graphql.ServerObject;
import com.echothree.model.control.core.server.graphql.ServerServiceObject;
import com.echothree.model.control.core.server.graphql.ProtocolObject;
import com.echothree.model.control.core.server.graphql.ServiceObject;
import com.echothree.model.control.core.server.graphql.EntityAliasObject;
import com.echothree.model.control.core.server.graphql.EntityAliasTypeObject;
import com.echothree.model.control.core.server.graphql.EntityAttributeEntityAttributeGroupObject;
import com.echothree.model.control.core.server.graphql.EntityAttributeGroupObject;
import com.echothree.model.control.core.server.graphql.EntityAttributeObject;
import com.echothree.model.control.core.server.graphql.EntityAttributeTranslationObject;
import com.echothree.model.control.core.server.graphql.EntityListItemObject;
import com.echothree.model.control.core.server.graphql.EntityListItemTranslationObject;
import com.echothree.model.control.core.server.graphql.EntityAttributeTypeObject;
import com.echothree.model.control.core.server.graphql.EntityInstanceDescriptionObject;
import com.echothree.model.control.core.server.graphql.EntityInstanceObject;
import com.echothree.model.control.core.server.graphql.EntityTypeObject;
import com.echothree.model.control.core.server.graphql.EntityTypeTranslationObject;
import com.echothree.model.control.core.server.graphql.EventObject;
import com.echothree.model.control.core.server.graphql.EventTypeObject;
import com.echothree.model.control.core.server.graphql.FontStyleObject;
import com.echothree.model.control.core.server.graphql.FontWeightObject;
import com.echothree.model.control.core.server.graphql.LinkCardinalityObject;
import com.echothree.model.control.core.server.graphql.LinkDirectionalityObject;
import com.echothree.model.control.core.server.graphql.LinkObject;
import com.echothree.model.control.core.server.graphql.LinkTypeObject;
import com.echothree.model.control.core.server.graphql.LinkTypeTranslationObject;
import com.echothree.model.control.core.server.graphql.MimeTypeFileExtensionObject;
import com.echothree.model.control.core.server.graphql.MimeTypeObject;
import com.echothree.model.control.core.server.graphql.MimeTypeUsageTypeObject;
import com.echothree.model.control.core.server.graphql.TextDecorationObject;
import com.echothree.model.control.core.server.graphql.TextTransformationObject;
import com.echothree.model.control.customer.server.graphql.CustomerObject;
import com.echothree.model.control.customer.server.graphql.CustomerTypeObject;
import com.echothree.model.control.customer.server.graphql.CustomerTypePaymentMethodObject;
import com.echothree.model.control.customer.server.graphql.CustomerTypeShippingMethodObject;
import com.echothree.model.control.employee.server.graphql.EmployeeObject;
import com.echothree.model.control.filter.server.graphql.FilterAdjustmentAmountObject;
import com.echothree.model.control.filter.server.graphql.FilterAdjustmentFixedAmountObject;
import com.echothree.model.control.filter.server.graphql.FilterAdjustmentObject;
import com.echothree.model.control.filter.server.graphql.FilterAdjustmentPercentObject;
import com.echothree.model.control.filter.server.graphql.FilterAdjustmentSourceObject;
import com.echothree.model.control.filter.server.graphql.FilterAdjustmentTypeObject;
import com.echothree.model.control.filter.server.graphql.FilterEntranceStepObject;
import com.echothree.model.control.filter.server.graphql.FilterKindObject;
import com.echothree.model.control.filter.server.graphql.FilterObject;
import com.echothree.model.control.filter.server.graphql.FilterStepDestinationObject;
import com.echothree.model.control.filter.server.graphql.FilterStepElementObject;
import com.echothree.model.control.filter.server.graphql.FilterStepObject;
import com.echothree.model.control.filter.server.graphql.FilterTypeObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeAliasObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeAliasTypeObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeCurrencyObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeDateTimeFormatObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeLanguageObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeScopeObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeTimeZoneObject;
import com.echothree.model.control.geo.server.graphql.GeoCodeTypeObject;
import com.echothree.model.control.graphql.server.graphql.count.Connections;
import com.echothree.model.control.graphql.server.graphql.count.CountedObjects;
import com.echothree.model.control.graphql.server.graphql.count.CountingDataConnectionFetcher;
import com.echothree.model.control.graphql.server.graphql.count.CountingPaginatedData;
import com.echothree.model.control.graphql.server.util.BaseGraphQl;
import com.echothree.model.data.core.common.LinkCardinalityConstants;
import com.echothree.model.data.core.common.LinkDirectionalityConstants;
import com.echothree.model.data.core.common.LinkConstants;
import com.echothree.model.data.core.common.LinkTypeConstants;
import com.echothree.model.data.core.common.LinkTypeTranslationConstants;
import com.echothree.model.data.core.server.entity.LinkCardinality;
import com.echothree.model.data.core.server.entity.LinkDirectionality;
import com.echothree.model.data.core.server.entity.Link;
import com.echothree.model.data.core.server.entity.LinkType;
import com.echothree.model.data.core.server.entity.LinkTypeTranslation;
import static com.echothree.model.control.graphql.server.util.BaseGraphQl.getUserVisitPK;
import com.echothree.model.control.graphql.server.util.count.ObjectLimiter;
import com.echothree.model.control.inventory.server.graphql.AllocationPriorityObject;
import com.echothree.model.control.inventory.server.graphql.InventoryAdjustmentTypeObject;
import com.echothree.model.control.inventory.server.graphql.InventoryBucketTypeObject;
import com.echothree.model.control.inventory.server.graphql.InventoryConditionObject;
import com.echothree.model.control.inventory.server.graphql.InventoryCostingMethodObject;
import com.echothree.model.control.inventory.server.graphql.InventoryCostingPoolObject;
import com.echothree.model.control.inventory.server.graphql.InventoryDispositionAdjustmentObject;
import com.echothree.model.control.inventory.server.graphql.InventoryDispositionObject;
import com.echothree.model.control.inventory.server.graphql.InventoryLayerBucketObject;
import com.echothree.model.control.inventory.server.graphql.InventoryLayerObject;
import com.echothree.model.control.inventory.server.graphql.InventoryLocationBucketObject;
import com.echothree.model.control.inventory.server.graphql.InventoryLocationGroupObject;
import com.echothree.model.control.inventory.server.graphql.InventoryLocationObject;
import com.echothree.model.control.inventory.server.graphql.InventoryTransactionReasonObject;
import com.echothree.model.control.inventory.server.graphql.InventoryTransactionRoleTypeObject;
import com.echothree.model.control.inventory.server.graphql.InventoryTransactionTimeTypeObject;
import com.echothree.model.control.inventory.server.graphql.InventoryTransactionTypeObject;
import com.echothree.model.control.inventory.server.graphql.LotObject;
import com.echothree.model.control.inventory.server.graphql.PartyBucketObject;
import com.echothree.model.control.inventory.server.graphql.PartyInventoryCostingMethodObject;
import com.echothree.model.control.item.server.graphql.ItemAliasChecksumTypeObject;
import com.echothree.model.control.item.server.graphql.ItemAliasObject;
import com.echothree.model.control.item.server.graphql.ItemAliasTypeObject;
import com.echothree.model.control.item.server.graphql.ItemCategoryObject;
import com.echothree.model.control.item.server.graphql.ItemDeliveryTypeObject;
import com.echothree.model.control.item.server.graphql.ItemDescriptionObject;
import com.echothree.model.control.item.server.graphql.ItemDescriptionTypeObject;
import com.echothree.model.control.item.server.graphql.ItemDescriptionTypeUseObject;
import com.echothree.model.control.item.server.graphql.ItemDescriptionTypeUseTypeObject;
import com.echothree.model.control.item.server.graphql.ItemImageTypeObject;
import com.echothree.model.control.item.server.graphql.ItemInventoryTypeObject;
import com.echothree.model.control.item.server.graphql.ItemObject;
import com.echothree.model.control.item.server.graphql.ItemPriceObject;
import com.echothree.model.control.item.server.graphql.ItemPriceTypeObject;
import com.echothree.model.control.item.server.graphql.ItemTypeObject;
import com.echothree.model.control.item.server.graphql.ItemUnitOfMeasureTypeObject;
import com.echothree.model.control.item.server.graphql.ItemUseTypeObject;
import com.echothree.model.control.item.server.graphql.ItemVolumeTypeObject;
import com.echothree.model.control.item.server.graphql.ItemWeightTypeObject;
import com.echothree.model.control.item.server.graphql.RelatedItemObject;
import com.echothree.model.control.item.server.graphql.RelatedItemTypeObject;
import com.echothree.model.control.offer.server.graphql.OfferCustomerTypeObject;
import com.echothree.model.control.offer.server.graphql.OfferItemObject;
import com.echothree.model.control.offer.server.graphql.OfferItemPriceObject;
import com.echothree.model.control.offer.server.graphql.OfferNameElementObject;
import com.echothree.model.control.offer.server.graphql.OfferObject;
import com.echothree.model.control.offer.server.graphql.OfferUseObject;
import com.echothree.model.control.offer.server.graphql.UseNameElementObject;
import com.echothree.model.control.offer.server.graphql.UseObject;
import com.echothree.model.control.offer.server.graphql.UseTypeObject;
import com.echothree.model.control.order.server.graphql.OrderPriorityObject;
import com.echothree.model.control.order.server.graphql.OrderTimeTypeObject;
import com.echothree.model.control.order.server.graphql.OrderTypeObject;
import com.echothree.model.control.party.server.graphql.CompanyObject;
import com.echothree.model.control.party.server.graphql.DateTimeFormatObject;
import com.echothree.model.control.party.server.graphql.DepartmentObject;
import com.echothree.model.control.party.server.graphql.DivisionObject;
import com.echothree.model.control.party.server.graphql.LanguageObject;
import com.echothree.model.control.party.server.graphql.NameSuffixObject;
import com.echothree.model.control.party.server.graphql.PartyAliasObject;
import com.echothree.model.control.party.server.graphql.PartyAliasTypeObject;
import com.echothree.model.control.party.server.graphql.PartyEntityTypeObject;
import com.echothree.model.control.party.server.graphql.PartyApplicationEditorUseObject;
import com.echothree.model.control.party.server.graphql.PartyApplicationViewCameraObject;
import com.echothree.model.control.party.server.graphql.PartyApplicationViewCameraPreferenceObject;
import com.echothree.model.control.party.server.graphql.PartyEntityInstancePositionObject;
import com.echothree.model.control.party.server.graphql.PartyObject;
import com.echothree.model.control.party.server.graphql.PartyTypeObject;
import com.echothree.model.control.party.server.graphql.PersonalTitleObject;
import com.echothree.model.control.party.server.graphql.RoleTypeObject;
import com.echothree.model.control.party.server.graphql.TimeZoneObject;
import com.echothree.model.control.payment.server.graphql.PaymentMethodObject;
import com.echothree.model.control.payment.server.graphql.PaymentMethodTypeObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorActionTypeObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorResultCodeObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorTransactionObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorTypeCodeObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorTypeCodeTypeObject;
import com.echothree.model.control.payment.server.graphql.PaymentProcessorTypeObject;
import com.echothree.model.control.period.server.graphql.FiscalPeriodObject;
import com.echothree.model.control.period.server.graphql.PeriodKindObject;
import com.echothree.model.control.period.server.graphql.PeriodTypeObject;
import com.echothree.model.control.queue.server.graphql.QueueTypeObject;
import com.echothree.model.control.returnpolicy.server.graphql.ReturnKindObject;
import com.echothree.model.control.returnpolicy.server.graphql.ReturnPolicyObject;
import com.echothree.model.control.search.server.control.SearchControl;
import com.echothree.model.control.search.server.graphql.CheckItemSpellingObject;
import com.echothree.model.control.search.server.graphql.ComponentVendorResultsObject;
import com.echothree.model.control.search.server.graphql.ContentCatalogItemResultsObject;
import com.echothree.model.control.search.server.graphql.ContentCatalogResultsObject;
import com.echothree.model.control.search.server.graphql.ContentCategoryResultsObject;
import com.echothree.model.control.search.server.graphql.CustomerResultsObject;
import com.echothree.model.control.search.server.graphql.EmployeeResultsObject;
import com.echothree.model.control.search.server.graphql.EntityAliasTypeResultsObject;
import com.echothree.model.control.search.server.graphql.EntityAttributeGroupResultsObject;
import com.echothree.model.control.search.server.graphql.EntityAttributeResultsObject;
import com.echothree.model.control.search.server.graphql.EntityListItemResultsObject;
import com.echothree.model.control.search.server.graphql.EntityTypeResultsObject;
import com.echothree.model.control.search.server.graphql.ItemResultsObject;
import com.echothree.model.control.search.server.graphql.SearchCheckSpellingActionTypeObject;
import com.echothree.model.control.search.server.graphql.SearchDefaultOperatorObject;
import com.echothree.model.control.search.server.graphql.SearchKindObject;
import com.echothree.model.control.search.server.graphql.SearchResultActionTypeObject;
import com.echothree.model.control.search.server.graphql.SearchSortDirectionObject;
import com.echothree.model.control.search.server.graphql.SearchSortOrderObject;
import com.echothree.model.control.search.server.graphql.SearchTypeObject;
import com.echothree.model.control.search.server.graphql.SearchUseTypeObject;
import com.echothree.model.control.search.server.graphql.ShippingMethodResultsObject;
import com.echothree.model.control.search.server.graphql.VendorResultsObject;
import com.echothree.model.control.search.server.graphql.WarehouseResultsObject;
import com.echothree.model.control.security.server.graphql.SecurityRoleGroupObject;
import com.echothree.model.control.security.server.graphql.SecurityRoleObject;
import com.echothree.model.control.selector.server.graphql.SelectorKindObject;
import com.echothree.model.control.selector.server.graphql.SelectorObject;
import com.echothree.model.control.selector.server.graphql.SelectorTypeObject;
import com.echothree.model.control.sequence.server.graphql.GetSequenceValueResultObject;
import com.echothree.model.control.sequence.server.graphql.SequenceChecksumTypeObject;
import com.echothree.model.control.sequence.server.graphql.SequenceEncoderTypeObject;
import com.echothree.model.control.sequence.server.graphql.SequenceObject;
import com.echothree.model.control.sequence.server.graphql.SequenceTypeObject;
import com.echothree.model.control.shipment.server.graphql.FreeOnBoardObject;
import com.echothree.model.control.shipping.server.control.ShippingControl;
import com.echothree.model.control.shipping.server.graphql.ShippingMethodObject;
import com.echothree.model.control.subscription.server.graphql.SubscriptionKindObject;
import com.echothree.model.control.subscription.server.graphql.SubscriptionObject;
import com.echothree.model.control.subscription.server.graphql.SubscriptionTypeObject;
import com.echothree.model.control.tag.server.graphql.EntityTagObject;
import com.echothree.model.control.tag.server.graphql.TagObject;
import com.echothree.model.control.tag.server.graphql.TagScopeEntityTypeObject;
import com.echothree.model.control.tag.server.graphql.TagScopeObject;
import com.echothree.model.control.term.server.graphql.TermObject;
import com.echothree.model.control.term.server.graphql.TermTypeObject;
import com.echothree.model.control.uom.server.graphql.UnitOfMeasureKindObject;
import com.echothree.model.control.uom.server.graphql.UnitOfMeasureKindUseObject;
import com.echothree.model.control.uom.server.graphql.UnitOfMeasureKindUseTypeObject;
import com.echothree.model.control.uom.server.graphql.UnitOfMeasureTypeObject;
import com.echothree.model.control.user.server.graphql.RecoveryQuestionObject;
import com.echothree.model.control.user.server.graphql.UserLoginObject;
import com.echothree.model.control.user.server.graphql.UserSessionObject;
import com.echothree.model.control.user.server.graphql.UserVisitGroupObject;
import com.echothree.model.control.user.server.graphql.UserVisitObject;
import com.echothree.model.control.vendor.server.graphql.ItemPurchasingCategoryObject;
import com.echothree.model.control.vendor.server.graphql.VendorItemCostObject;
import com.echothree.model.control.vendor.server.graphql.VendorItemObject;
import com.echothree.model.control.vendor.server.graphql.VendorObject;
import com.echothree.model.control.vendor.server.graphql.VendorTypeObject;
import com.echothree.model.control.warehouse.server.graphql.LocationNameElementObject;
import com.echothree.model.control.warehouse.server.graphql.LocationObject;
import com.echothree.model.control.warehouse.server.graphql.LocationTypeObject;
import com.echothree.model.control.warehouse.server.graphql.LocationUseTypeObject;
import com.echothree.model.control.warehouse.server.graphql.WarehouseObject;
import com.echothree.model.control.warehouse.server.graphql.WarehouseTypeObject;
import com.echothree.model.control.wishlist.server.graphql.WishlistPriorityObject;
import com.echothree.model.control.wishlist.server.graphql.WishlistTypeObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowDestinationObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowDestinationPartyTypeObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowDestinationSecurityRoleObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowDestinationSelectorObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowDestinationStepObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntityStatusObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntityTypeObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntranceObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntrancePartyTypeObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntranceSecurityRoleObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntranceSelectorObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowEntranceStepObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowSelectorKindObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowStepObject;
import com.echothree.model.control.workflow.server.graphql.WorkflowStepTypeObject;
import com.echothree.model.data.accounting.common.CurrencyConstants;
import com.echothree.model.data.accounting.common.GlAccountCategoryConstants;
import com.echothree.model.data.accounting.common.GlAccountClassConstants;
import com.echothree.model.data.accounting.common.GlAccountConstants;
import com.echothree.model.data.accounting.common.GlAccountTypeConstants;
import com.echothree.model.data.accounting.common.GlResourceTypeConstants;
import com.echothree.model.data.accounting.common.ItemAccountingCategoryConstants;
import com.echothree.model.data.accounting.common.SymbolPositionConstants;
import com.echothree.model.data.accounting.common.TransactionConstants;
import com.echothree.model.data.accounting.common.TransactionEntityRoleTypeConstants;
import com.echothree.model.data.accounting.common.TransactionGlAccountCategoryConstants;
import com.echothree.model.data.accounting.common.TransactionGroupConstants;
import com.echothree.model.data.accounting.common.TransactionTimeTypeConstants;
import com.echothree.model.data.accounting.common.TransactionTypeConstants;
import com.echothree.model.data.accounting.server.entity.Currency;
import com.echothree.model.data.accounting.server.entity.GlAccount;
import com.echothree.model.data.accounting.server.entity.GlAccountCategory;
import com.echothree.model.data.accounting.server.entity.GlAccountClass;
import com.echothree.model.data.accounting.server.entity.GlAccountType;
import com.echothree.model.data.accounting.server.entity.GlResourceType;
import com.echothree.model.data.accounting.server.entity.ItemAccountingCategory;
import com.echothree.model.data.accounting.server.entity.SymbolPosition;
import com.echothree.model.data.accounting.server.entity.Transaction;
import com.echothree.model.data.accounting.server.entity.TransactionEntityRoleType;
import com.echothree.model.data.accounting.server.entity.TransactionGlAccountCategory;
import com.echothree.model.data.accounting.server.entity.TransactionGroup;
import com.echothree.model.data.accounting.server.entity.TransactionTimeType;
import com.echothree.model.data.accounting.server.entity.TransactionType;
import com.echothree.model.data.campaign.common.CampaignConstants;
import com.echothree.model.data.campaign.common.CampaignContentConstants;
import com.echothree.model.data.campaign.common.CampaignMediumConstants;
import com.echothree.model.data.campaign.common.CampaignSourceConstants;
import com.echothree.model.data.campaign.common.CampaignTermConstants;
import com.echothree.model.data.campaign.server.entity.Campaign;
import com.echothree.model.data.campaign.server.entity.CampaignContent;
import com.echothree.model.data.campaign.server.entity.CampaignMedium;
import com.echothree.model.data.campaign.server.entity.CampaignSource;
import com.echothree.model.data.campaign.server.entity.CampaignTerm;
import com.echothree.model.data.cancellationpolicy.common.CancellationKindConstants;
import com.echothree.model.data.cancellationpolicy.common.CancellationPolicyConstants;
import com.echothree.model.data.cancellationpolicy.server.entity.CancellationKind;
import com.echothree.model.data.cancellationpolicy.server.entity.CancellationPolicy;
import com.echothree.model.data.chain.common.ChainActionConstants;
import com.echothree.model.data.chain.common.ChainActionSetConstants;
import com.echothree.model.data.chain.common.ChainActionTypeConstants;
import com.echothree.model.data.chain.common.ChainConstants;
import com.echothree.model.data.chain.common.ChainEntityRoleTypeConstants;
import com.echothree.model.data.chain.common.ChainInstanceConstants;
import com.echothree.model.data.chain.common.ChainKindConstants;
import com.echothree.model.data.chain.common.ChainTypeConstants;
import com.echothree.model.data.chain.server.entity.Chain;
import com.echothree.model.data.chain.server.entity.ChainAction;
import com.echothree.model.data.chain.server.entity.ChainActionSet;
import com.echothree.model.data.chain.server.entity.ChainActionType;
import com.echothree.model.data.chain.server.entity.ChainEntityRoleType;
import com.echothree.model.data.chain.server.entity.ChainInstance;
import com.echothree.model.data.chain.server.entity.ChainKind;
import com.echothree.model.data.chain.server.entity.ChainType;
import com.echothree.model.data.contact.common.ContactMechanismPurposeConstants;
import com.echothree.model.data.contact.server.entity.ContactMechanismPurpose;
import com.echothree.model.data.contactlist.common.ContactListConstants;
import com.echothree.model.data.contactlist.common.ContactListContactMechanismPurposeConstants;
import com.echothree.model.data.contactlist.common.ContactListFrequencyConstants;
import com.echothree.model.data.contactlist.common.ContactListGroupConstants;
import com.echothree.model.data.contactlist.common.ContactListTypeConstants;
import com.echothree.model.data.contactlist.common.CustomerTypeContactListConstants;
import com.echothree.model.data.contactlist.common.CustomerTypeContactListGroupConstants;
import com.echothree.model.data.contactlist.common.PartyContactListConstants;
import com.echothree.model.data.contactlist.common.PartyTypeContactListConstants;
import com.echothree.model.data.contactlist.common.PartyTypeContactListGroupConstants;
import com.echothree.model.data.contactlist.server.entity.ContactList;
import com.echothree.model.data.contactlist.server.entity.ContactListContactMechanismPurpose;
import com.echothree.model.data.contactlist.server.entity.ContactListFrequency;
import com.echothree.model.data.contactlist.server.entity.ContactListGroup;
import com.echothree.model.data.contactlist.server.entity.ContactListType;
import com.echothree.model.data.contactlist.server.entity.CustomerTypeContactList;
import com.echothree.model.data.contactlist.server.entity.CustomerTypeContactListGroup;
import com.echothree.model.data.contactlist.server.entity.PartyContactList;
import com.echothree.model.data.contactlist.server.entity.PartyTypeContactList;
import com.echothree.model.data.contactlist.server.entity.PartyTypeContactListGroup;
import com.echothree.model.data.content.common.ContentCatalogConstants;
import com.echothree.model.data.content.common.ContentCatalogItemConstants;
import com.echothree.model.data.content.common.ContentCategoryConstants;
import com.echothree.model.data.content.common.ContentCategoryItemConstants;
import com.echothree.model.data.content.common.ContentCollectionConstants;
import com.echothree.model.data.content.common.ContentPageAreaConstants;
import com.echothree.model.data.content.common.ContentPageAreaTypeConstants;
import com.echothree.model.data.content.common.ContentPageConstants;
import com.echothree.model.data.content.common.ContentPageLayoutAreaConstants;
import com.echothree.model.data.content.common.ContentPageLayoutConstants;
import com.echothree.model.data.content.common.ContentSectionConstants;
import com.echothree.model.data.content.common.ContentWebAddressConstants;
import com.echothree.model.data.content.common.ContentWebAddressCorsPolicyConstants;
import com.echothree.model.data.content.common.ContentWebAddressServerConstants;
import com.echothree.model.data.content.server.entity.ContentCatalog;
import com.echothree.model.data.content.server.entity.ContentCatalogItem;
import com.echothree.model.data.content.server.entity.ContentCategory;
import com.echothree.model.data.content.server.entity.ContentCategoryItem;
import com.echothree.model.data.content.server.entity.ContentCollection;
import com.echothree.model.data.content.server.entity.ContentPage;
import com.echothree.model.data.content.server.entity.ContentPageArea;
import com.echothree.model.data.content.server.entity.ContentPageAreaType;
import com.echothree.model.data.content.server.entity.ContentPageLayout;
import com.echothree.model.data.content.server.entity.ContentPageLayoutArea;
import com.echothree.model.data.content.server.entity.ContentSection;
import com.echothree.model.data.content.server.entity.ContentWebAddress;
import com.echothree.model.data.content.server.entity.ContentWebAddressCorsPolicy;
import com.echothree.model.data.content.server.entity.ContentWebAddressServer;
import com.echothree.model.data.core.common.AppearanceConstants;
import com.echothree.model.data.core.common.ApplicationConstants;
import com.echothree.model.data.core.common.ApplicationDescriptionConstants;
import com.echothree.model.data.core.common.ApplicationEditorConstants;
import com.echothree.model.data.core.common.ApplicationEditorUseConstants;
import com.echothree.model.data.core.common.ApplicationViewConstants;
import com.echothree.model.data.core.common.ApplicationEditorUseDescriptionConstants;
import com.echothree.model.data.core.common.ColorConstants;
import com.echothree.model.data.core.common.ComponentConstants;
import com.echothree.model.data.core.common.ComponentStageConstants;
import com.echothree.model.data.core.common.ComponentVendorConstants;
import com.echothree.model.data.core.common.ComponentVersionConstants;
import com.echothree.model.data.core.common.EditorConstants;
import com.echothree.model.data.core.common.EditorDescriptionConstants;
import com.echothree.model.data.core.common.ServerConstants;
import com.echothree.model.data.core.common.ServerServiceConstants;
import com.echothree.model.data.core.common.ProtocolConstants;
import com.echothree.model.data.core.common.ServiceConstants;
import com.echothree.model.data.core.common.ServerDescriptionConstants;
import com.echothree.model.data.core.common.ProtocolDescriptionConstants;
import com.echothree.model.data.core.common.ServiceDescriptionConstants;
import com.echothree.model.data.core.common.EntityAliasConstants;
import com.echothree.model.data.core.common.EntityAliasTypeConstants;
import com.echothree.model.data.core.common.EntityAttributeConstants;
import com.echothree.model.data.core.common.EntityAttributeTranslationConstants;
import com.echothree.model.data.core.common.EntityListItemConstants;
import com.echothree.model.data.core.common.EntityListItemTranslationConstants;
import com.echothree.model.data.core.common.EntityAttributeEntityAttributeGroupConstants;
import com.echothree.model.data.core.common.EntityAttributeGroupConstants;
import com.echothree.model.data.core.common.EntityAttributeTypeConstants;
import com.echothree.model.data.core.common.EntityInstanceConstants;
import com.echothree.model.data.core.common.EntityInstanceDescriptionConstants;
import com.echothree.model.data.core.common.EntityTypeConstants;
import com.echothree.model.data.core.common.EntityTypeTranslationConstants;
import com.echothree.model.data.core.common.EventConstants;
import com.echothree.model.data.core.common.EventTypeConstants;
import com.echothree.model.data.core.common.FontStyleConstants;
import com.echothree.model.data.core.common.FontWeightConstants;
import com.echothree.model.data.core.common.MimeTypeConstants;
import com.echothree.model.data.core.common.MimeTypeFileExtensionConstants;
import com.echothree.model.data.core.common.TextDecorationConstants;
import com.echothree.model.data.core.common.TextTransformationConstants;
import com.echothree.model.data.core.server.entity.Appearance;
import com.echothree.model.data.core.server.entity.Application;
import com.echothree.model.data.core.server.entity.ApplicationDescription;
import com.echothree.model.data.core.server.entity.ApplicationEditor;
import com.echothree.model.data.core.server.entity.ApplicationEditorUse;
import com.echothree.model.data.core.server.entity.ApplicationView;
import com.echothree.model.data.core.server.entity.ApplicationEditorUseDescription;
import com.echothree.model.data.core.server.entity.Color;
import com.echothree.model.data.core.server.entity.Component;
import com.echothree.model.data.core.server.entity.ComponentStage;
import com.echothree.model.data.core.server.entity.ComponentVendor;
import com.echothree.model.data.core.server.entity.ComponentVersion;
import com.echothree.model.data.core.server.entity.Editor;
import com.echothree.model.data.core.server.entity.EditorDescription;
import com.echothree.model.data.core.server.entity.Server;
import com.echothree.model.data.core.server.entity.ServerService;
import com.echothree.model.data.core.server.entity.Protocol;
import com.echothree.model.data.core.server.entity.Service;
import com.echothree.model.data.core.server.entity.ServerDescription;
import com.echothree.model.data.core.server.entity.ProtocolDescription;
import com.echothree.model.data.core.server.entity.ServiceDescription;
import com.echothree.model.data.core.server.entity.EntityAlias;
import com.echothree.model.data.core.server.entity.EntityAliasType;
import com.echothree.model.data.core.server.entity.EntityAttribute;
import com.echothree.model.data.core.server.entity.EntityAttributeTranslation;
import com.echothree.model.data.core.server.entity.EntityListItem;
import com.echothree.model.data.core.server.entity.EntityListItemTranslation;
import com.echothree.model.data.core.server.entity.EntityAttributeEntityAttributeGroup;
import com.echothree.model.data.core.server.entity.EntityAttributeGroup;
import com.echothree.model.data.core.server.entity.EntityAttributeType;
import com.echothree.model.data.core.server.entity.EntityInstance;
import com.echothree.model.data.core.server.entity.EntityInstanceDescription;
import com.echothree.model.data.core.server.entity.EntityType;
import com.echothree.model.data.core.server.entity.EntityTypeTranslation;
import com.echothree.model.data.core.server.entity.EventType;
import com.echothree.model.data.core.server.entity.FontStyle;
import com.echothree.model.data.core.server.entity.FontWeight;
import com.echothree.model.data.core.server.entity.MimeType;
import com.echothree.model.data.core.server.entity.MimeTypeFileExtension;
import com.echothree.model.data.core.server.entity.MimeTypeUsageType;
import com.echothree.model.data.core.server.entity.TextDecoration;
import com.echothree.model.data.core.server.entity.TextTransformation;
import com.echothree.model.data.customer.common.CustomerConstants;
import com.echothree.model.data.customer.common.CustomerTypeConstants;
import com.echothree.model.data.customer.common.CustomerTypePaymentMethodConstants;
import com.echothree.model.data.customer.common.CustomerTypeShippingMethodConstants;
import com.echothree.model.data.customer.server.entity.Customer;
import com.echothree.model.data.customer.server.entity.CustomerType;
import com.echothree.model.data.customer.server.entity.CustomerTypePaymentMethod;
import com.echothree.model.data.customer.server.entity.CustomerTypeShippingMethod;
import com.echothree.model.data.employee.common.PartyEmployeeConstants;
import com.echothree.model.data.employee.server.entity.PartyEmployee;
import com.echothree.model.data.filter.common.FilterAdjustmentTypeConstants;
import com.echothree.model.data.filter.common.FilterConstants;
import com.echothree.model.data.filter.common.FilterEntranceStepConstants;
import com.echothree.model.data.filter.common.FilterKindConstants;
import com.echothree.model.data.filter.common.FilterStepConstants;
import com.echothree.model.data.filter.common.FilterStepDestinationConstants;
import com.echothree.model.data.filter.common.FilterStepElementConstants;
import com.echothree.model.data.filter.common.FilterTypeConstants;
import com.echothree.model.data.filter.server.entity.Filter;
import com.echothree.model.data.filter.server.entity.FilterAdjustment;
import com.echothree.model.data.filter.server.entity.FilterAdjustmentAmount;
import com.echothree.model.data.filter.server.entity.FilterAdjustmentFixedAmount;
import com.echothree.model.data.filter.server.entity.FilterAdjustmentPercent;
import com.echothree.model.data.filter.server.entity.FilterAdjustmentSource;
import com.echothree.model.data.filter.server.entity.FilterAdjustmentType;
import com.echothree.model.data.filter.server.entity.FilterEntranceStep;
import com.echothree.model.data.filter.server.entity.FilterKind;
import com.echothree.model.data.filter.server.entity.FilterStep;
import com.echothree.model.data.filter.server.entity.FilterStepDestination;
import com.echothree.model.data.filter.server.entity.FilterStepElement;
import com.echothree.model.data.filter.server.entity.FilterType;
import com.echothree.model.data.geo.common.GeoCodeAliasConstants;
import com.echothree.model.data.geo.common.GeoCodeAliasTypeConstants;
import com.echothree.model.data.geo.common.GeoCodeConstants;
import com.echothree.model.data.geo.common.GeoCodeCurrencyConstants;
import com.echothree.model.data.geo.common.GeoCodeDateTimeFormatConstants;
import com.echothree.model.data.geo.common.GeoCodeLanguageConstants;
import com.echothree.model.data.geo.common.GeoCodeScopeConstants;
import com.echothree.model.data.geo.common.GeoCodeTimeZoneConstants;
import com.echothree.model.data.geo.common.GeoCodeTypeConstants;
import com.echothree.model.data.geo.server.entity.GeoCode;
import com.echothree.model.data.geo.server.entity.GeoCodeAlias;
import com.echothree.model.data.geo.server.entity.GeoCodeAliasType;
import com.echothree.model.data.geo.server.entity.GeoCodeCurrency;
import com.echothree.model.data.geo.server.entity.GeoCodeDateTimeFormat;
import com.echothree.model.data.geo.server.entity.GeoCodeLanguage;
import com.echothree.model.data.geo.server.entity.GeoCodeScope;
import com.echothree.model.data.geo.server.entity.GeoCodeTimeZone;
import com.echothree.model.data.geo.server.entity.GeoCodeType;
import com.echothree.model.data.inventory.common.AllocationPriorityConstants;
import com.echothree.model.data.inventory.common.InventoryAdjustmentTypeConstants;
import com.echothree.model.data.inventory.common.InventoryBucketTypeConstants;
import com.echothree.model.data.inventory.common.InventoryConditionConstants;
import com.echothree.model.data.inventory.common.InventoryCostingMethodConstants;
import com.echothree.model.data.inventory.common.InventoryCostingPoolConstants;
import com.echothree.model.data.inventory.common.InventoryDispositionAdjustmentConstants;
import com.echothree.model.data.inventory.common.InventoryDispositionConstants;
import com.echothree.model.data.inventory.common.InventoryLayerBucketConstants;
import com.echothree.model.data.inventory.common.InventoryLayerConstants;
import com.echothree.model.data.inventory.common.InventoryLocationBucketConstants;
import com.echothree.model.data.inventory.common.InventoryLocationConstants;
import com.echothree.model.data.inventory.common.InventoryLocationGroupConstants;
import com.echothree.model.data.inventory.common.InventoryTransactionReasonConstants;
import com.echothree.model.data.inventory.common.InventoryTransactionRoleTypeConstants;
import com.echothree.model.data.inventory.common.InventoryTransactionTimeTypeConstants;
import com.echothree.model.data.inventory.common.InventoryTransactionTypeConstants;
import com.echothree.model.data.inventory.common.LotConstants;
import com.echothree.model.data.inventory.common.PartyBucketConstants;
import com.echothree.model.data.inventory.common.PartyInventoryCostingMethodConstants;
import com.echothree.model.data.inventory.server.entity.AllocationPriority;
import com.echothree.model.data.inventory.server.entity.InventoryAdjustmentType;
import com.echothree.model.data.inventory.server.entity.InventoryBucketType;
import com.echothree.model.data.inventory.server.entity.InventoryCondition;
import com.echothree.model.data.inventory.server.entity.InventoryCostingMethod;
import com.echothree.model.data.inventory.server.entity.InventoryCostingPool;
import com.echothree.model.data.inventory.server.entity.InventoryDisposition;
import com.echothree.model.data.inventory.server.entity.InventoryDispositionAdjustment;
import com.echothree.model.data.inventory.server.entity.InventoryLayer;
import com.echothree.model.data.inventory.server.entity.InventoryLayerBucket;
import com.echothree.model.data.inventory.server.entity.InventoryLocation;
import com.echothree.model.data.inventory.server.entity.InventoryLocationBucket;
import com.echothree.model.data.inventory.server.entity.InventoryLocationGroup;
import com.echothree.model.data.inventory.server.entity.InventoryTransactionReason;
import com.echothree.model.data.inventory.server.entity.InventoryTransactionRoleType;
import com.echothree.model.data.inventory.server.entity.InventoryTransactionTimeType;
import com.echothree.model.data.inventory.server.entity.InventoryTransactionType;
import com.echothree.model.data.inventory.server.entity.Lot;
import com.echothree.model.data.inventory.server.entity.PartyBucket;
import com.echothree.model.data.inventory.server.entity.PartyInventoryCostingMethod;
import com.echothree.model.data.item.common.ItemAliasChecksumTypeConstants;
import com.echothree.model.data.item.common.ItemAliasConstants;
import com.echothree.model.data.item.common.ItemAliasTypeConstants;
import com.echothree.model.data.item.common.ItemCategoryConstants;
import com.echothree.model.data.item.common.ItemConstants;
import com.echothree.model.data.item.common.ItemDeliveryTypeConstants;
import com.echothree.model.data.item.common.ItemDescriptionConstants;
import com.echothree.model.data.item.common.ItemDescriptionTypeConstants;
import com.echothree.model.data.item.common.ItemDescriptionTypeUseTypeConstants;
import com.echothree.model.data.item.common.ItemImageTypeConstants;
import com.echothree.model.data.item.common.ItemInventoryTypeConstants;
import com.echothree.model.data.item.common.ItemPriceConstants;
import com.echothree.model.data.item.common.ItemPriceTypeConstants;
import com.echothree.model.data.item.common.ItemTypeConstants;
import com.echothree.model.data.item.common.ItemUnitOfMeasureTypeConstants;
import com.echothree.model.data.item.common.ItemUseTypeConstants;
import com.echothree.model.data.item.common.ItemVolumeTypeConstants;
import com.echothree.model.data.item.common.ItemWeightTypeConstants;
import com.echothree.model.data.item.common.RelatedItemConstants;
import com.echothree.model.data.item.common.RelatedItemTypeConstants;
import com.echothree.model.data.item.server.entity.Item;
import com.echothree.model.data.item.server.entity.ItemAlias;
import com.echothree.model.data.item.server.entity.ItemAliasChecksumType;
import com.echothree.model.data.item.server.entity.ItemAliasType;
import com.echothree.model.data.item.server.entity.ItemCategory;
import com.echothree.model.data.item.server.entity.ItemDeliveryType;
import com.echothree.model.data.item.server.entity.ItemDescription;
import com.echothree.model.data.item.server.entity.ItemDescriptionType;
import com.echothree.model.data.item.server.entity.ItemDescriptionTypeUse;
import com.echothree.model.data.item.server.entity.ItemDescriptionTypeUseType;
import com.echothree.model.data.item.server.entity.ItemImageType;
import com.echothree.model.data.item.server.entity.ItemInventoryType;
import com.echothree.model.data.item.server.entity.ItemPrice;
import com.echothree.model.data.item.server.entity.ItemPriceType;
import com.echothree.model.data.item.server.entity.ItemType;
import com.echothree.model.data.item.server.entity.ItemUnitOfMeasureType;
import com.echothree.model.data.item.server.entity.ItemUseType;
import com.echothree.model.data.item.server.entity.ItemVolumeType;
import com.echothree.model.data.item.server.entity.ItemWeightType;
import com.echothree.model.data.item.server.entity.RelatedItem;
import com.echothree.model.data.item.server.entity.RelatedItemType;
import com.echothree.model.data.offer.common.OfferConstants;
import com.echothree.model.data.offer.common.OfferCustomerTypeConstants;
import com.echothree.model.data.offer.common.OfferItemConstants;
import com.echothree.model.data.offer.common.OfferItemPriceConstants;
import com.echothree.model.data.offer.common.OfferNameElementConstants;
import com.echothree.model.data.offer.common.UseConstants;
import com.echothree.model.data.offer.common.UseNameElementConstants;
import com.echothree.model.data.offer.common.UseTypeConstants;
import com.echothree.model.data.offer.server.entity.Offer;
import com.echothree.model.data.offer.server.entity.OfferCustomerType;
import com.echothree.model.data.offer.server.entity.OfferItem;
import com.echothree.model.data.offer.server.entity.OfferItemPrice;
import com.echothree.model.data.offer.server.entity.OfferNameElement;
import com.echothree.model.data.offer.server.entity.OfferUse;
import com.echothree.model.data.offer.server.entity.Use;
import com.echothree.model.data.offer.server.entity.UseNameElement;
import com.echothree.model.data.offer.server.entity.UseType;
import com.echothree.model.data.order.common.OrderPriorityConstants;
import com.echothree.model.data.order.common.OrderTimeTypeConstants;
import com.echothree.model.data.order.common.OrderTypeConstants;
import com.echothree.model.data.order.server.entity.OrderPriority;
import com.echothree.model.data.order.server.entity.OrderTimeType;
import com.echothree.model.data.order.server.entity.OrderType;
import com.echothree.model.data.party.common.DateTimeFormatConstants;
import com.echothree.model.data.party.common.LanguageConstants;
import com.echothree.model.data.party.common.NameSuffixConstants;
import com.echothree.model.data.party.common.PartyAliasTypeConstants;
import com.echothree.model.data.party.common.PartyCompanyConstants;
import com.echothree.model.data.party.common.PartyApplicationEditorUseConstants;
import com.echothree.model.data.party.common.PartyConstants;
import com.echothree.model.data.party.common.PartyDepartmentConstants;
import com.echothree.model.data.party.common.PartyDivisionConstants;
import com.echothree.model.data.party.common.PartyApplicationViewCameraConstants;
import com.echothree.model.data.party.common.PartyApplicationViewCameraPreferenceConstants;
import com.echothree.model.data.party.common.PartyEntityInstancePositionConstants;
import com.echothree.model.data.party.common.PartyEntityTypeConstants;
import com.echothree.model.data.party.common.PartyTypeConstants;
import com.echothree.model.data.party.common.PersonalTitleConstants;
import com.echothree.model.data.party.common.RoleTypeConstants;
import com.echothree.model.data.party.common.TimeZoneConstants;
import com.echothree.model.data.party.server.entity.DateTimeFormat;
import com.echothree.model.data.party.server.entity.Language;
import com.echothree.model.data.party.server.entity.PartyApplicationEditorUse;
import com.echothree.model.data.party.server.entity.Party;
import com.echothree.model.data.party.server.entity.PartyAlias;
import com.echothree.model.data.party.server.entity.PartyAliasType;
import com.echothree.model.data.party.server.entity.PartyCompany;
import com.echothree.model.data.party.server.entity.PartyDepartment;
import com.echothree.model.data.party.server.entity.PartyDivision;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCamera;
import com.echothree.model.data.party.server.entity.PartyApplicationViewCameraPreference;
import com.echothree.model.data.party.server.entity.PartyEntityInstancePosition;
import com.echothree.model.data.party.server.entity.PartyEntityType;
import com.echothree.model.data.party.server.entity.PartyType;
import com.echothree.model.data.party.server.entity.RoleType;
import com.echothree.model.data.party.server.entity.TimeZone;
import com.echothree.model.data.payment.common.PaymentMethodConstants;
import com.echothree.model.data.payment.common.PaymentMethodTypeConstants;
import com.echothree.model.data.payment.common.PaymentProcessorActionTypeConstants;
import com.echothree.model.data.payment.common.PaymentProcessorConstants;
import com.echothree.model.data.payment.common.PaymentProcessorResultCodeConstants;
import com.echothree.model.data.payment.common.PaymentProcessorTransactionConstants;
import com.echothree.model.data.payment.common.PaymentProcessorTypeConstants;
import com.echothree.model.data.payment.server.entity.PaymentMethod;
import com.echothree.model.data.payment.server.entity.PaymentMethodType;
import com.echothree.model.data.payment.server.entity.PaymentProcessor;
import com.echothree.model.data.payment.server.entity.PaymentProcessorActionType;
import com.echothree.model.data.payment.server.entity.PaymentProcessorResultCode;
import com.echothree.model.data.payment.server.entity.PaymentProcessorTransaction;
import com.echothree.model.data.payment.server.entity.PaymentProcessorType;
import com.echothree.model.data.payment.server.entity.PaymentProcessorTypeCode;
import com.echothree.model.data.payment.server.entity.PaymentProcessorTypeCodeType;
import com.echothree.model.data.period.common.PeriodConstants;
import com.echothree.model.data.period.common.PeriodKindConstants;
import com.echothree.model.data.period.common.PeriodTypeConstants;
import com.echothree.model.data.period.server.entity.PeriodKind;
import com.echothree.model.data.period.server.entity.PeriodType;
import com.echothree.model.data.queue.common.QueueTypeConstants;
import com.echothree.model.data.queue.server.entity.QueueType;
import com.echothree.model.data.returnpolicy.common.ReturnKindConstants;
import com.echothree.model.data.returnpolicy.common.ReturnPolicyConstants;
import com.echothree.model.data.returnpolicy.server.entity.ReturnKind;
import com.echothree.model.data.returnpolicy.server.entity.ReturnPolicy;
import com.echothree.model.data.search.common.SearchCheckSpellingActionTypeConstants;
import com.echothree.model.data.search.common.SearchDefaultOperatorConstants;
import com.echothree.model.data.search.common.SearchKindConstants;
import com.echothree.model.data.search.common.SearchResultActionTypeConstants;
import com.echothree.model.data.search.common.SearchSortDirectionConstants;
import com.echothree.model.data.search.common.SearchSortOrderConstants;
import com.echothree.model.data.search.common.SearchTypeConstants;
import com.echothree.model.data.search.common.SearchUseTypeConstants;
import com.echothree.model.data.search.server.entity.SearchCheckSpellingActionType;
import com.echothree.model.data.search.server.entity.SearchDefaultOperator;
import com.echothree.model.data.search.server.entity.SearchKind;
import com.echothree.model.data.search.server.entity.SearchResultActionType;
import com.echothree.model.data.search.server.entity.SearchSortDirection;
import com.echothree.model.data.search.server.entity.SearchSortOrder;
import com.echothree.model.data.search.server.entity.SearchType;
import com.echothree.model.data.search.server.entity.SearchUseType;
import com.echothree.model.data.security.common.SecurityRoleConstants;
import com.echothree.model.data.security.common.SecurityRoleGroupConstants;
import com.echothree.model.data.security.server.entity.SecurityRole;
import com.echothree.model.data.security.server.entity.SecurityRoleGroup;
import com.echothree.model.data.selector.common.SelectorKindConstants;
import com.echothree.model.data.selector.common.SelectorTypeConstants;
import com.echothree.model.data.selector.server.entity.Selector;
import com.echothree.model.data.selector.server.entity.SelectorKind;
import com.echothree.model.data.selector.server.entity.SelectorType;
import com.echothree.model.data.sequence.common.SequenceChecksumTypeConstants;
import com.echothree.model.data.sequence.common.SequenceConstants;
import com.echothree.model.data.sequence.common.SequenceEncoderTypeConstants;
import com.echothree.model.data.sequence.common.SequenceTypeConstants;
import com.echothree.model.data.sequence.server.entity.Sequence;
import com.echothree.model.data.sequence.server.entity.SequenceChecksumType;
import com.echothree.model.data.sequence.server.entity.SequenceEncoderType;
import com.echothree.model.data.sequence.server.entity.SequenceType;
import com.echothree.model.data.shipment.common.FreeOnBoardConstants;
import com.echothree.model.data.shipment.server.entity.FreeOnBoard;
import com.echothree.model.data.shipping.common.ShippingMethodConstants;
import com.echothree.model.data.shipping.server.entity.ShippingMethod;
import com.echothree.model.data.subscription.common.SubscriptionConstants;
import com.echothree.model.data.subscription.common.SubscriptionKindConstants;
import com.echothree.model.data.subscription.common.SubscriptionTypeConstants;
import com.echothree.model.data.subscription.server.entity.Subscription;
import com.echothree.model.data.subscription.server.entity.SubscriptionKind;
import com.echothree.model.data.subscription.server.entity.SubscriptionType;
import com.echothree.model.data.tag.common.EntityTagConstants;
import com.echothree.model.data.tag.common.TagConstants;
import com.echothree.model.data.tag.common.TagScopeConstants;
import com.echothree.model.data.tag.common.TagScopeEntityTypeConstants;
import com.echothree.model.data.tag.server.entity.EntityTag;
import com.echothree.model.data.tag.server.entity.Tag;
import com.echothree.model.data.tag.server.entity.TagScope;
import com.echothree.model.data.tag.server.entity.TagScopeEntityType;
import com.echothree.model.data.term.common.TermConstants;
import com.echothree.model.data.term.common.TermTypeConstants;
import com.echothree.model.data.term.server.entity.Term;
import com.echothree.model.data.term.server.entity.TermType;
import com.echothree.model.data.uom.common.UnitOfMeasureKindConstants;
import com.echothree.model.data.uom.common.UnitOfMeasureKindUseConstants;
import com.echothree.model.data.uom.common.UnitOfMeasureKindUseTypeConstants;
import com.echothree.model.data.uom.common.UnitOfMeasureTypeConstants;
import com.echothree.model.data.uom.server.entity.UnitOfMeasureKind;
import com.echothree.model.data.uom.server.entity.UnitOfMeasureKindUse;
import com.echothree.model.data.uom.server.entity.UnitOfMeasureKindUseType;
import com.echothree.model.data.uom.server.entity.UnitOfMeasureType;
import com.echothree.model.data.user.common.RecoveryQuestionConstants;
import com.echothree.model.data.user.common.UserVisitGroupConstants;
import com.echothree.model.data.user.server.entity.RecoveryQuestion;
import com.echothree.model.data.user.server.entity.UserLogin;
import com.echothree.model.data.user.server.entity.UserVisitGroup;
import com.echothree.model.data.vendor.common.ItemPurchasingCategoryConstants;
import com.echothree.model.data.vendor.common.VendorConstants;
import com.echothree.model.data.vendor.common.VendorItemConstants;
import com.echothree.model.data.vendor.common.VendorItemCostConstants;
import com.echothree.model.data.vendor.common.VendorTypeConstants;
import com.echothree.model.data.vendor.server.entity.ItemPurchasingCategory;
import com.echothree.model.data.vendor.server.entity.Vendor;
import com.echothree.model.data.vendor.server.entity.VendorItem;
import com.echothree.model.data.vendor.server.entity.VendorItemCost;
import com.echothree.model.data.vendor.server.entity.VendorType;
import com.echothree.model.data.warehouse.common.LocationConstants;
import com.echothree.model.data.warehouse.common.LocationNameElementConstants;
import com.echothree.model.data.warehouse.common.LocationTypeConstants;
import com.echothree.model.data.warehouse.common.LocationUseTypeConstants;
import com.echothree.model.data.warehouse.common.WarehouseConstants;
import com.echothree.model.data.warehouse.common.WarehouseTypeConstants;
import com.echothree.model.data.warehouse.server.entity.Location;
import com.echothree.model.data.warehouse.server.entity.LocationNameElement;
import com.echothree.model.data.warehouse.server.entity.LocationType;
import com.echothree.model.data.warehouse.server.entity.LocationUseType;
import com.echothree.model.data.warehouse.server.entity.Warehouse;
import com.echothree.model.data.warehouse.server.entity.WarehouseType;
import com.echothree.model.data.wishlist.common.WishlistPriorityConstants;
import com.echothree.model.data.wishlist.common.WishlistTypeConstants;
import com.echothree.model.data.wishlist.server.entity.WishlistPriority;
import com.echothree.model.data.wishlist.server.entity.WishlistType;
import com.echothree.model.data.workflow.common.WorkflowConstants;
import com.echothree.model.data.workflow.common.WorkflowDestinationConstants;
import com.echothree.model.data.workflow.common.WorkflowDestinationPartyTypeConstants;
import com.echothree.model.data.workflow.common.WorkflowDestinationSecurityRoleConstants;
import com.echothree.model.data.workflow.common.WorkflowDestinationSelectorConstants;
import com.echothree.model.data.workflow.common.WorkflowDestinationStepConstants;
import com.echothree.model.data.workflow.common.WorkflowEntityStatusConstants;
import com.echothree.model.data.workflow.common.WorkflowEntityTypeConstants;
import com.echothree.model.data.workflow.common.WorkflowEntranceConstants;
import com.echothree.model.data.workflow.common.WorkflowEntrancePartyTypeConstants;
import com.echothree.model.data.workflow.common.WorkflowEntranceSecurityRoleConstants;
import com.echothree.model.data.workflow.common.WorkflowEntranceSelectorConstants;
import com.echothree.model.data.workflow.common.WorkflowEntranceStepConstants;
import com.echothree.model.data.workflow.common.WorkflowSelectorKindConstants;
import com.echothree.model.data.workflow.common.WorkflowStepConstants;
import com.echothree.model.data.workflow.common.WorkflowStepTypeConstants;
import com.echothree.model.data.workflow.server.entity.Workflow;
import com.echothree.model.data.workflow.server.entity.WorkflowDestination;
import com.echothree.model.data.workflow.server.entity.WorkflowDestinationPartyType;
import com.echothree.model.data.workflow.server.entity.WorkflowDestinationSecurityRole;
import com.echothree.model.data.workflow.server.entity.WorkflowDestinationSelector;
import com.echothree.model.data.workflow.server.entity.WorkflowDestinationStep;
import com.echothree.model.data.workflow.server.entity.WorkflowEntityType;
import com.echothree.model.data.workflow.server.entity.WorkflowEntrance;
import com.echothree.model.data.workflow.server.entity.WorkflowEntrancePartyType;
import com.echothree.model.data.workflow.server.entity.WorkflowEntranceSecurityRole;
import com.echothree.model.data.workflow.server.entity.WorkflowEntranceSelector;
import com.echothree.model.data.workflow.server.entity.WorkflowEntranceStep;
import com.echothree.model.data.workflow.server.entity.WorkflowSelectorKind;
import com.echothree.model.data.workflow.server.entity.WorkflowStep;
import com.echothree.model.data.workflow.server.entity.WorkflowStepType;
import com.echothree.util.server.persistence.Session;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLID;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.connection.GraphQLConnection;
import graphql.schema.DataFetchingEnvironment;
import java.util.ArrayList;
import java.util.Collection;
import static java.util.Collections.emptyList;
import java.util.stream.Collectors;
import javax.enterprise.inject.spi.CDI;
import javax.naming.NamingException;

@GraphQLName("query")
public interface GraphQlQueries {

    @GraphQLField
    @GraphQLName("searchKind")
    static SearchKindObject searchKind(final DataFetchingEnvironment env,
            @GraphQLName("searchKindName") final String searchKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchKind searchKind;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchKindForm();

            commandForm.setSearchKindName(searchKindName);
            commandForm.setUuid(id);

            searchKind = CDI.current().select(GetSearchKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchKind == null ? null : new SearchKindObject(searchKind);
    }

    @GraphQLField
    @GraphQLName("searchKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchKindObject> searchKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<SearchKindObject> data;

        try {
            var searchControl = Session.getModelController(SearchControl.class);
            var totalCount = searchControl.countSearchKinds();

            try(var objectLimiter = new ObjectLimiter(env, SearchKindConstants.COMPONENT_VENDOR_NAME, SearchKindConstants.ENTITY_TYPE_NAME, totalCount)) {
                var commandForm = SearchUtil.getHome().getGetSearchKindsForm();
                var entities = CDI.current().select(GetSearchKindsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                if(entities == null) {
                    data = Connections.emptyConnection();
                } else {
                    var searchKinds = entities.stream().map(SearchKindObject::new).collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchType")
    static SearchTypeObject searchType(final DataFetchingEnvironment env,
            @GraphQLName("searchKindName") final String searchKindName,
            @GraphQLName("searchTypeName") final String searchTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchType searchType;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchTypeForm();

            commandForm.setSearchKindName(searchKindName);
            commandForm.setSearchTypeName(searchTypeName);
            commandForm.setUuid(id);

            searchType = CDI.current().select(GetSearchTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchType == null ? null : new SearchTypeObject(searchType);
    }

    @GraphQLField
    @GraphQLName("searchTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchTypeObject> searchTypes(final DataFetchingEnvironment env,
            @GraphQLName("searchKindName") @GraphQLNonNull final String searchKindName) {
        CountingPaginatedData<SearchTypeObject> data;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchTypesForm();
            var command = CDI.current().select(GetSearchTypesCommand.class).get();

            commandForm.setSearchKindName(searchKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SearchTypeConstants.COMPONENT_VENDOR_NAME, SearchTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var searchTypes = entities.stream()
                            .map(SearchTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchSortOrder")
    static SearchSortOrderObject searchSortOrder(final DataFetchingEnvironment env,
            @GraphQLName("searchKindName") final String searchKindName,
            @GraphQLName("searchSortOrderName") final String searchSortOrderName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchSortOrder searchSortOrder;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchSortOrderForm();

            commandForm.setSearchKindName(searchKindName);
            commandForm.setSearchSortOrderName(searchSortOrderName);
            commandForm.setUuid(id);

            searchSortOrder = CDI.current().select(GetSearchSortOrderCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchSortOrder == null ? null : new SearchSortOrderObject(searchSortOrder);
    }

    @GraphQLField
    @GraphQLName("searchSortOrders")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchSortOrderObject> searchSortOrders(final DataFetchingEnvironment env,
            @GraphQLName("searchKindName") @GraphQLNonNull final String searchKindName) {
        CountingPaginatedData<SearchSortOrderObject> data;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchSortOrdersForm();
            var command = CDI.current().select(GetSearchSortOrdersCommand.class).get();

            commandForm.setSearchKindName(searchKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SearchSortOrderConstants.COMPONENT_VENDOR_NAME, SearchSortOrderConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var searchSortOrders = entities.stream()
                            .map(SearchSortOrderObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchSortOrders);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchUseType")
    static SearchUseTypeObject searchUseType(final DataFetchingEnvironment env,
            @GraphQLName("searchUseTypeName") final String searchUseTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchUseType searchUseType;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchUseTypeForm();

            commandForm.setSearchUseTypeName(searchUseTypeName);
            commandForm.setUuid(id);

            searchUseType = CDI.current().select(GetSearchUseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchUseType == null ? null : new SearchUseTypeObject(searchUseType);
    }

    @GraphQLField
    @GraphQLName("searchUseTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchUseTypeObject> searchUseTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<SearchUseTypeObject> data;

        try {
            var searchControl = Session.getModelController(SearchControl.class);
            var totalCount = searchControl.countSearchUseTypes();

            try(var objectLimiter = new ObjectLimiter(env, SearchUseTypeConstants.COMPONENT_VENDOR_NAME, SearchUseTypeConstants.ENTITY_TYPE_NAME, totalCount)) {
                var commandForm = SearchUtil.getHome().getGetSearchUseTypesForm();
                var entities = CDI.current().select(GetSearchUseTypesCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                if(entities == null) {
                    data = Connections.emptyConnection();
                } else {
                    var searchUseTypes = entities.stream().map(SearchUseTypeObject::new).collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchUseTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchDefaultOperator")
    static SearchDefaultOperatorObject searchDefaultOperator(final DataFetchingEnvironment env,
            @GraphQLName("searchDefaultOperatorName") final String searchDefaultOperatorName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchDefaultOperator searchDefaultOperator;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchDefaultOperatorForm();

            commandForm.setSearchDefaultOperatorName(searchDefaultOperatorName);
            commandForm.setUuid(id);

            searchDefaultOperator = CDI.current().select(GetSearchDefaultOperatorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchDefaultOperator == null ? null : new SearchDefaultOperatorObject(searchDefaultOperator);
    }

    @GraphQLField
    @GraphQLName("searchDefaultOperators")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchDefaultOperatorObject> searchDefaultOperators(final DataFetchingEnvironment env) {
        CountingPaginatedData<SearchDefaultOperatorObject> data;

        try {
            var searchControl = Session.getModelController(SearchControl.class);
            var totalCount = searchControl.countSearchDefaultOperators();

            try(var objectLimiter = new ObjectLimiter(env, SearchDefaultOperatorConstants.COMPONENT_VENDOR_NAME, SearchDefaultOperatorConstants.ENTITY_TYPE_NAME, totalCount)) {
                var commandForm = SearchUtil.getHome().getGetSearchDefaultOperatorsForm();
                var entities = CDI.current().select(GetSearchDefaultOperatorsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                if(entities == null) {
                    data = Connections.emptyConnection();
                } else {
                    var searchDefaultOperators = entities.stream().map(SearchDefaultOperatorObject::new).collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchDefaultOperators);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchSortDirection")
    static SearchSortDirectionObject searchSortDirection(final DataFetchingEnvironment env,
            @GraphQLName("searchSortDirectionName") final String searchSortDirectionName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchSortDirection searchSortDirection;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchSortDirectionForm();

            commandForm.setSearchSortDirectionName(searchSortDirectionName);
            commandForm.setUuid(id);

            searchSortDirection = CDI.current().select(GetSearchSortDirectionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchSortDirection == null ? null : new SearchSortDirectionObject(searchSortDirection);
    }

    @GraphQLField
    @GraphQLName("searchSortDirections")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchSortDirectionObject> searchSortDirections(final DataFetchingEnvironment env) {
        CountingPaginatedData<SearchSortDirectionObject> data;

        try {
            var searchControl = Session.getModelController(SearchControl.class);
            var totalCount = searchControl.countSearchSortDirections();

            try(var objectLimiter = new ObjectLimiter(env, SearchSortDirectionConstants.COMPONENT_VENDOR_NAME, SearchSortDirectionConstants.ENTITY_TYPE_NAME, totalCount)) {
                var commandForm = SearchUtil.getHome().getGetSearchSortDirectionsForm();
                var entities = CDI.current().select(GetSearchSortDirectionsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                if(entities == null) {
                    data = Connections.emptyConnection();
                } else {
                    var searchSortDirections = entities.stream().map(SearchSortDirectionObject::new).collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchSortDirections);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchResultActionType")
    static SearchResultActionTypeObject searchResultActionType(final DataFetchingEnvironment env,
            @GraphQLName("searchResultActionTypeName") final String searchResultActionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchResultActionType searchResultActionType;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchResultActionTypeForm();

            commandForm.setSearchResultActionTypeName(searchResultActionTypeName);
            commandForm.setUuid(id);

            searchResultActionType = CDI.current().select(GetSearchResultActionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchResultActionType == null ? null : new SearchResultActionTypeObject(searchResultActionType);
    }

    @GraphQLField
    @GraphQLName("searchResultActionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchResultActionTypeObject> searchResultActionTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<SearchResultActionTypeObject> data;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchResultActionTypesForm();
            var command = CDI.current().select(GetSearchResultActionTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SearchResultActionTypeConstants.COMPONENT_VENDOR_NAME, SearchResultActionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var searchResultActionTypes = entities.stream()
                            .map(SearchResultActionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchResultActionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("searchCheckSpellingActionType")
    static SearchCheckSpellingActionTypeObject searchCheckSpellingActionType(final DataFetchingEnvironment env,
            @GraphQLName("searchCheckSpellingActionTypeName") final String searchCheckSpellingActionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SearchCheckSpellingActionType searchCheckSpellingActionType;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchCheckSpellingActionTypeForm();

            commandForm.setSearchCheckSpellingActionTypeName(searchCheckSpellingActionTypeName);
            commandForm.setUuid(id);

            searchCheckSpellingActionType = CDI.current().select(GetSearchCheckSpellingActionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return searchCheckSpellingActionType == null ? null : new SearchCheckSpellingActionTypeObject(searchCheckSpellingActionType);
    }

    @GraphQLField
    @GraphQLName("searchCheckSpellingActionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SearchCheckSpellingActionTypeObject> searchCheckSpellingActionTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<SearchCheckSpellingActionTypeObject> data;

        try {
            var commandForm = SearchUtil.getHome().getGetSearchCheckSpellingActionTypesForm();
            var command = CDI.current().select(GetSearchCheckSpellingActionTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SearchCheckSpellingActionTypeConstants.COMPONENT_VENDOR_NAME, SearchCheckSpellingActionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var searchCheckSpellingActionTypes = entities.stream()
                            .map(SearchCheckSpellingActionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, searchCheckSpellingActionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflow")
    static WorkflowObject workflow(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName,
            @GraphQLName("id") @GraphQLID final String id) {
        Workflow workflow;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setUuid(id);

            workflow = CDI.current().select(GetWorkflowCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflow == null ? null : new WorkflowObject(workflow);
    }

    @GraphQLField
    @GraphQLName("workflows")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowObject> workflows(final DataFetchingEnvironment env,
            @GraphQLName("selectorKindName") final String selectorKindName) {
        CountingPaginatedData<WorkflowObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowsForm();
            var command = CDI.current().select(GetWorkflowsCommand.class).get();

            commandForm.setSelectorKindName(selectorKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowConstants.COMPONENT_VENDOR_NAME, WorkflowConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflows = entities.stream()
                            .map(WorkflowObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflows);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }
    
    @GraphQLField
    @GraphQLName("workflowEntityType")
    static WorkflowEntityTypeObject workflowEntityType(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName) {
        WorkflowEntityType workflowEntityType;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntityTypeForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            workflowEntityType = CDI.current().select(GetWorkflowEntityTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowEntityType == null ? null : new WorkflowEntityTypeObject(workflowEntityType);
    }

    @GraphQLField
    @GraphQLName("workflowEntityTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntityTypeObject> workflowEntityTypes(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName) {
        CountingPaginatedData<WorkflowEntityTypeObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntityTypesForm();
            var command = CDI.current().select(GetWorkflowEntityTypesCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntityTypeConstants.COMPONENT_VENDOR_NAME, WorkflowEntityTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntityTypes = entities.stream()
                            .map(WorkflowEntityTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntityTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowSelectorKind")
    static WorkflowSelectorKindObject workflowSelectorKind(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("selectorKindName") @GraphQLNonNull final String selectorKindName) {
        WorkflowSelectorKind workflowSelectorKind;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowSelectorKindForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setSelectorKindName(selectorKindName);

            workflowSelectorKind = CDI.current().select(GetWorkflowSelectorKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowSelectorKind == null ? null : new WorkflowSelectorKindObject(workflowSelectorKind);
    }

    @GraphQLField
    @GraphQLName("workflowSelectorKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowSelectorKindObject> workflowSelectorKinds(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName,
            @GraphQLName("selectorKindName") final String selectorKindName) {
        CountingPaginatedData<WorkflowSelectorKindObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowSelectorKindsForm();
            var command = CDI.current().select(GetWorkflowSelectorKindsCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setSelectorKindName(selectorKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowSelectorKindConstants.COMPONENT_VENDOR_NAME, WorkflowSelectorKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowSelectorKinds = entities.stream()
                            .map(WorkflowSelectorKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowSelectorKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowEntityStatuses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntityStatusObject> workflowEntityStatuses(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName) {
        CountingPaginatedData<WorkflowEntityStatusObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntityStatusesForm();
            var command = CDI.current().select(GetWorkflowEntityStatusesCommand.class).get();

            commandForm.setWorkflowName(workflowName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntityStatusConstants.COMPONENT_VENDOR_NAME, WorkflowEntityStatusConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntityStatuses = entities.stream()
                            .map(WorkflowEntityStatusObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntityStatuses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowStep")
    static WorkflowStepObject workflowStep(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName,
            @GraphQLName("workflowStepName") final String workflowStepName,
            @GraphQLName("id") @GraphQLID final String id) {
        WorkflowStep workflowStep;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowStepForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setUuid(id);

            workflowStep = CDI.current().select(GetWorkflowStepCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowStep == null ? null : new WorkflowStepObject(workflowStep);
    }

    @GraphQLField
    @GraphQLName("workflowSteps")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowStepObject> workflowSteps(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName) {
        CountingPaginatedData<WorkflowStepObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowStepsForm();
            var command = CDI.current().select(GetWorkflowStepsCommand.class).get();

            commandForm.setWorkflowName(workflowName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowStepConstants.COMPONENT_VENDOR_NAME, WorkflowStepConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowSteps = entities.stream()
                            .map(WorkflowStepObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowSteps);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }
    
    @GraphQLField
    @GraphQLName("workflowDestination")
    static WorkflowDestinationObject workflowDestination(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName,
            @GraphQLName("workflowStepName") final String workflowStepName,
            @GraphQLName("workflowDestinationName") final String workflowDestinationName,
            @GraphQLName("id") @GraphQLID final String id) {
        WorkflowDestination workflowDestination;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);
            commandForm.setUuid(id);

            workflowDestination = CDI.current().select(GetWorkflowDestinationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowDestination == null ? null : new WorkflowDestinationObject(workflowDestination);
    }

    @GraphQLField
    @GraphQLName("workflowDestinations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowDestinationObject> workflowDestinations(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName) {
        CountingPaginatedData<WorkflowDestinationObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationsForm();
            var command = CDI.current().select(GetWorkflowDestinationsCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowDestinationConstants.COMPONENT_VENDOR_NAME, WorkflowDestinationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowDestinations = entities.stream()
                            .map(WorkflowDestinationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowDestinations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowDestinationStep")
    static WorkflowDestinationStepObject workflowDestinationStep(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName,
            @GraphQLName("destinationWorkflowName") @GraphQLNonNull final String destinationWorkflowName,
            @GraphQLName("destinationWorkflowStepName") @GraphQLNonNull final String destinationWorkflowStepName) {
        WorkflowDestinationStep workflowDestinationStep;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationStepForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);
            commandForm.setDestinationWorkflowName(destinationWorkflowName);
            commandForm.setDestinationWorkflowStepName(destinationWorkflowStepName);

            workflowDestinationStep = CDI.current().select(GetWorkflowDestinationStepCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowDestinationStep == null ? null : new WorkflowDestinationStepObject(workflowDestinationStep);
    }

    @GraphQLField
    @GraphQLName("workflowDestinationSteps")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowDestinationStepObject> workflowDestinationSteps(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName) {
        CountingPaginatedData<WorkflowDestinationStepObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationStepsForm();
            var command = CDI.current().select(GetWorkflowDestinationStepsCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowDestinationStepConstants.COMPONENT_VENDOR_NAME, WorkflowDestinationStepConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowDestinationSteps = entities.stream()
                            .map(WorkflowDestinationStepObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowDestinationSteps);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowDestinationPartyType")
    static WorkflowDestinationPartyTypeObject workflowDestinationPartyType(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName) {
        WorkflowDestinationPartyType workflowDestinationPartyType;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationPartyTypeForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);
            commandForm.setPartyTypeName(partyTypeName);

            workflowDestinationPartyType = CDI.current().select(GetWorkflowDestinationPartyTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowDestinationPartyType == null ? null : new WorkflowDestinationPartyTypeObject(workflowDestinationPartyType);
    }

    @GraphQLField
    @GraphQLName("workflowDestinationPartyTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowDestinationPartyTypeObject> workflowDestinationPartyTypes(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName) {
        CountingPaginatedData<WorkflowDestinationPartyTypeObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationPartyTypesForm();
            var command = CDI.current().select(GetWorkflowDestinationPartyTypesCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowDestinationPartyTypeConstants.COMPONENT_VENDOR_NAME, WorkflowDestinationPartyTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowDestinationPartyTypes = entities.stream()
                            .map(WorkflowDestinationPartyTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowDestinationPartyTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowDestinationSecurityRole")
    static WorkflowDestinationSecurityRoleObject workflowDestinationSecurityRole(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName,
            @GraphQLName("securityRoleName") @GraphQLNonNull final String securityRoleName) {
        WorkflowDestinationSecurityRole workflowDestinationSecurityRole;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationSecurityRoleForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);
            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setSecurityRoleName(securityRoleName);

            workflowDestinationSecurityRole = CDI.current().select(GetWorkflowDestinationSecurityRoleCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowDestinationSecurityRole == null ? null : new WorkflowDestinationSecurityRoleObject(workflowDestinationSecurityRole);
    }

    @GraphQLField
    @GraphQLName("workflowDestinationSecurityRoles")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowDestinationSecurityRoleObject> workflowDestinationSecurityRoles(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName) {
        CountingPaginatedData<WorkflowDestinationSecurityRoleObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationSecurityRolesForm();
            var command = CDI.current().select(GetWorkflowDestinationSecurityRolesCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);
            commandForm.setPartyTypeName(partyTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowDestinationSecurityRoleConstants.COMPONENT_VENDOR_NAME, WorkflowDestinationSecurityRoleConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowDestinationSecurityRoles = entities.stream()
                            .map(WorkflowDestinationSecurityRoleObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowDestinationSecurityRoles);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowDestinationSelector")
    static WorkflowDestinationSelectorObject workflowDestinationSelector(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName,
            @GraphQLName("selectorName") @GraphQLNonNull final String selectorName) {
        WorkflowDestinationSelector workflowDestinationSelector;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationSelectorForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);
            commandForm.setSelectorName(selectorName);

            workflowDestinationSelector = CDI.current().select(GetWorkflowDestinationSelectorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowDestinationSelector == null ? null : new WorkflowDestinationSelectorObject(workflowDestinationSelector);
    }

    @GraphQLField
    @GraphQLName("workflowDestinationSelectors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowDestinationSelectorObject> workflowDestinationSelectors(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowStepName") @GraphQLNonNull final String workflowStepName,
            @GraphQLName("workflowDestinationName") @GraphQLNonNull final String workflowDestinationName) {
        CountingPaginatedData<WorkflowDestinationSelectorObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowDestinationSelectorsForm();
            var command = CDI.current().select(GetWorkflowDestinationSelectorsCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowStepName(workflowStepName);
            commandForm.setWorkflowDestinationName(workflowDestinationName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowDestinationSelectorConstants.COMPONENT_VENDOR_NAME, WorkflowDestinationSelectorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowDestinationSelectors = entities.stream()
                            .map(WorkflowDestinationSelectorObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowDestinationSelectors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowEntrance")
    static WorkflowEntranceObject workflowEntrance(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName,
            @GraphQLName("workflowEntranceName") final String workflowEntranceName,
            @GraphQLName("id") @GraphQLID final String id) {
        WorkflowEntrance workflowEntrance;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);
            commandForm.setUuid(id);

            workflowEntrance = CDI.current().select(GetWorkflowEntranceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowEntrance == null ? null : new WorkflowEntranceObject(workflowEntrance);
    }

    @GraphQLField
    @GraphQLName("workflowEntrances")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntranceObject> workflowEntrances(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") final String workflowName) {
        CountingPaginatedData<WorkflowEntranceObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntrancesForm();
            var command = CDI.current().select(GetWorkflowEntrancesCommand.class).get();

            commandForm.setWorkflowName(workflowName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntranceConstants.COMPONENT_VENDOR_NAME, WorkflowEntranceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntrances = entities.stream()
                            .map(WorkflowEntranceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntrances);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowEntranceStep")
    static WorkflowEntranceStepObject workflowEntranceStep(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName,
            @GraphQLName("entranceWorkflowName") @GraphQLNonNull final String entranceWorkflowName,
            @GraphQLName("entranceWorkflowStepName") @GraphQLNonNull final String entranceWorkflowStepName) {
        WorkflowEntranceStep workflowEntranceStep;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceStepForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);
            commandForm.setEntranceWorkflowName(entranceWorkflowName);
            commandForm.setEntranceWorkflowStepName(entranceWorkflowStepName);

            workflowEntranceStep = CDI.current().select(GetWorkflowEntranceStepCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowEntranceStep == null ? null : new WorkflowEntranceStepObject(workflowEntranceStep);
    }

    @GraphQLField
    @GraphQLName("workflowEntranceSteps")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntranceStepObject> workflowEntranceSteps(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName) {
        CountingPaginatedData<WorkflowEntranceStepObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceStepsForm();
            var command = CDI.current().select(GetWorkflowEntranceStepsCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntranceStepConstants.COMPONENT_VENDOR_NAME, WorkflowEntranceStepConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntranceSteps = entities.stream()
                            .map(WorkflowEntranceStepObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntranceSteps);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowEntrancePartyType")
    static WorkflowEntrancePartyTypeObject workflowEntrancePartyType(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName) {
        WorkflowEntrancePartyType workflowEntrancePartyType;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntrancePartyTypeForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);
            commandForm.setPartyTypeName(partyTypeName);

            workflowEntrancePartyType = CDI.current().select(GetWorkflowEntrancePartyTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowEntrancePartyType == null ? null : new WorkflowEntrancePartyTypeObject(workflowEntrancePartyType);
    }

    @GraphQLField
    @GraphQLName("workflowEntrancePartyTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntrancePartyTypeObject> workflowEntrancePartyTypes(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName) {
        CountingPaginatedData<WorkflowEntrancePartyTypeObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntrancePartyTypesForm();
            var command = CDI.current().select(GetWorkflowEntrancePartyTypesCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntrancePartyTypeConstants.COMPONENT_VENDOR_NAME, WorkflowEntrancePartyTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntrancePartyTypes = entities.stream()
                            .map(WorkflowEntrancePartyTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntrancePartyTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowEntranceSecurityRole")
    static WorkflowEntranceSecurityRoleObject workflowEntranceSecurityRole(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName,
            @GraphQLName("securityRoleName") @GraphQLNonNull final String securityRoleName) {
        WorkflowEntranceSecurityRole workflowEntranceSecurityRole;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceSecurityRoleForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);
            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setSecurityRoleName(securityRoleName);

            workflowEntranceSecurityRole = CDI.current().select(GetWorkflowEntranceSecurityRoleCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowEntranceSecurityRole == null ? null : new WorkflowEntranceSecurityRoleObject(workflowEntranceSecurityRole);
    }

    @GraphQLField
    @GraphQLName("workflowEntranceSecurityRoles")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntranceSecurityRoleObject> workflowEntranceSecurityRoles(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName) {
        CountingPaginatedData<WorkflowEntranceSecurityRoleObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceSecurityRolesForm();
            var command = CDI.current().select(GetWorkflowEntranceSecurityRolesCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);
            commandForm.setPartyTypeName(partyTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntranceSecurityRoleConstants.COMPONENT_VENDOR_NAME, WorkflowEntranceSecurityRoleConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntranceSecurityRoles = entities.stream()
                            .map(WorkflowEntranceSecurityRoleObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntranceSecurityRoles);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowEntranceSelector")
    static WorkflowEntranceSelectorObject workflowEntranceSelector(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName,
            @GraphQLName("selectorName") @GraphQLNonNull final String selectorName) {
        WorkflowEntranceSelector workflowEntranceSelector;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceSelectorForm();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);
            commandForm.setSelectorName(selectorName);

            workflowEntranceSelector = CDI.current().select(GetWorkflowEntranceSelectorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowEntranceSelector == null ? null : new WorkflowEntranceSelectorObject(workflowEntranceSelector);
    }

    @GraphQLField
    @GraphQLName("workflowEntranceSelectors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowEntranceSelectorObject> workflowEntranceSelectors(final DataFetchingEnvironment env,
            @GraphQLName("workflowName") @GraphQLNonNull final String workflowName,
            @GraphQLName("workflowEntranceName") @GraphQLNonNull final String workflowEntranceName) {
        CountingPaginatedData<WorkflowEntranceSelectorObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowEntranceSelectorsForm();
            var command = CDI.current().select(GetWorkflowEntranceSelectorsCommand.class).get();

            commandForm.setWorkflowName(workflowName);
            commandForm.setWorkflowEntranceName(workflowEntranceName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowEntranceSelectorConstants.COMPONENT_VENDOR_NAME, WorkflowEntranceSelectorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowEntranceSelectors = entities.stream()
                            .map(WorkflowEntranceSelectorObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowEntranceSelectors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("workflowStepType")
    static WorkflowStepTypeObject workflowStepType(final DataFetchingEnvironment env,
            @GraphQLName("workflowStepTypeName") final String workflowStepTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        WorkflowStepType workflowStepType;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowStepTypeForm();

            commandForm.setWorkflowStepTypeName(workflowStepTypeName);
            commandForm.setUuid(id);

            workflowStepType = CDI.current().select(GetWorkflowStepTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return workflowStepType == null ? null : new WorkflowStepTypeObject(workflowStepType);
    }

    @GraphQLField
    @GraphQLName("workflowStepTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WorkflowStepTypeObject> workflowStepTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<WorkflowStepTypeObject> data;

        try {
            var commandForm = WorkflowUtil.getHome().getGetWorkflowStepTypesForm();
            var command = CDI.current().select(GetWorkflowStepTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WorkflowStepTypeConstants.COMPONENT_VENDOR_NAME, WorkflowStepTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var workflowStepTypes = entities.stream()
                            .map(WorkflowStepTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, workflowStepTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("sequence")
    static SequenceObject sequence(final DataFetchingEnvironment env,
            @GraphQLName("sequenceTypeName") final String sequenceTypeName,
            @GraphQLName("sequenceName") final String sequenceName,
            @GraphQLName("id") @GraphQLID final String id) {
        Sequence sequence;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceForm();

            commandForm.setSequenceTypeName(sequenceTypeName);
            commandForm.setSequenceName(sequenceName);
            commandForm.setUuid(id);

            sequence = CDI.current().select(GetSequenceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return sequence == null ? null : new SequenceObject(sequence);
    }

    @GraphQLField
    @GraphQLName("sequenceValue")
    static GetSequenceValueResultObject sequenceValue(final DataFetchingEnvironment env,
            @GraphQLName("sequenceTypeName") final String sequenceTypeName,
            @GraphQLName("sequenceName") final String sequenceName,
            @GraphQLName("id") @GraphQLID final String id) {
        GetSequenceValueResultObject result = null;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceValueForm();

            commandForm.setSequenceTypeName(sequenceTypeName);
            commandForm.setSequenceName(sequenceName);
            commandForm.setUuid(id);

            var commandResult = SequenceUtil.getHome().getSequenceValue(BaseGraphQl.getUserVisitPK(env), commandForm);

            if(!commandResult.hasErrors()) {
                result = new GetSequenceValueResultObject(commandResult.getExecutionResult().getResult());
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return result;
    }

    @GraphQLField
    @GraphQLName("sequences")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SequenceObject> sequences(final DataFetchingEnvironment env,
            @GraphQLName("sequenceTypeName") @GraphQLNonNull final String sequenceTypeName) {
        CountingPaginatedData<SequenceObject> data;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequencesForm();
            var command = CDI.current().select(GetSequencesCommand.class).get();

            commandForm.setSequenceTypeName(sequenceTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SequenceConstants.COMPONENT_VENDOR_NAME, SequenceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var sequences = entities.stream()
                            .map(SequenceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, sequences);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("sequenceType")
    static SequenceTypeObject sequenceType(final DataFetchingEnvironment env,
            @GraphQLName("sequenceTypeName") final String sequenceTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SequenceType sequenceType;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceTypeForm();

            commandForm.setSequenceTypeName(sequenceTypeName);
            commandForm.setUuid(id);

            sequenceType = CDI.current().select(GetSequenceTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return sequenceType == null ? null : new SequenceTypeObject(sequenceType);
    }

    @GraphQLField
    @GraphQLName("sequenceTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SequenceTypeObject> sequenceTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<SequenceTypeObject> data;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceTypesForm();
            var command = CDI.current().select(GetSequenceTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SequenceTypeConstants.COMPONENT_VENDOR_NAME, SequenceTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var sequenceTypes = entities.stream()
                            .map(SequenceTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, sequenceTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("sequenceChecksumType")
    static SequenceChecksumTypeObject sequenceChecksumType(final DataFetchingEnvironment env,
            @GraphQLName("sequenceChecksumTypeName") @GraphQLNonNull final String sequenceChecksumTypeName) {
        SequenceChecksumType sequenceChecksumType;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceChecksumTypeForm();

            commandForm.setSequenceChecksumTypeName(sequenceChecksumTypeName);

            sequenceChecksumType = CDI.current().select(GetSequenceChecksumTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return sequenceChecksumType == null ? null : new SequenceChecksumTypeObject(sequenceChecksumType);
    }

    @GraphQLField
    @GraphQLName("sequenceChecksumTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SequenceChecksumTypeObject> sequenceChecksumTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<SequenceChecksumTypeObject> data;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceChecksumTypesForm();
            var command = CDI.current().select(GetSequenceChecksumTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SequenceChecksumTypeConstants.COMPONENT_VENDOR_NAME, SequenceChecksumTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var sequenceChecksumTypes = entities.stream()
                            .map(SequenceChecksumTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, sequenceChecksumTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("sequenceEncoderType")
    static SequenceEncoderTypeObject sequenceEncoderType(final DataFetchingEnvironment env,
            @GraphQLName("sequenceEncoderTypeName") @GraphQLNonNull final String sequenceEncoderTypeName) {
        SequenceEncoderType sequenceEncoderType;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceEncoderTypeForm();

            commandForm.setSequenceEncoderTypeName(sequenceEncoderTypeName);

            sequenceEncoderType = CDI.current().select(GetSequenceEncoderTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return sequenceEncoderType == null ? null : new SequenceEncoderTypeObject(sequenceEncoderType);
    }

    @GraphQLField
    @GraphQLName("sequenceEncoderTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SequenceEncoderTypeObject> sequenceEncoderTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<SequenceEncoderTypeObject> data;

        try {
            var commandForm = SequenceUtil.getHome().getGetSequenceEncoderTypesForm();
            var command = CDI.current().select(GetSequenceEncoderTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SequenceEncoderTypeConstants.COMPONENT_VENDOR_NAME, SequenceEncoderTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var sequenceEncoderTypes = entities.stream()
                            .map(SequenceEncoderTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, sequenceEncoderTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("selectorKind")
    static SelectorKindObject selectorKind(final DataFetchingEnvironment env,
            @GraphQLName("selectorKindName") final String selectorKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        SelectorKind selectorKind;

        try {
            var commandForm = SelectorUtil.getHome().getGetSelectorKindForm();

            commandForm.setSelectorKindName(selectorKindName);
            commandForm.setUuid(id);

            selectorKind = CDI.current().select(GetSelectorKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return selectorKind == null ? null : new SelectorKindObject(selectorKind);
    }

    @GraphQLField
    @GraphQLName("selectorKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SelectorKindObject> selectorKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<SelectorKindObject> data;

        try {
            var commandForm = SelectorUtil.getHome().getGetSelectorKindsForm();
            var command = CDI.current().select(GetSelectorKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SelectorKindConstants.COMPONENT_VENDOR_NAME, SelectorKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var selectorKinds = entities.stream()
                            .map(SelectorKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, selectorKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }
    
    @GraphQLField
    @GraphQLName("selectorType")
    static SelectorTypeObject selectorType(final DataFetchingEnvironment env,
            @GraphQLName("selectorKindName") final String selectorKindName,
            @GraphQLName("selectorTypeName") final String selectorTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SelectorType selectorType;

        try {
            var commandForm = SelectorUtil.getHome().getGetSelectorTypeForm();

            commandForm.setSelectorKindName(selectorKindName);
            commandForm.setSelectorTypeName(selectorTypeName);
            commandForm.setUuid(id);

            selectorType = CDI.current().select(GetSelectorTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return selectorType == null ? null : new SelectorTypeObject(selectorType);
    }

    @GraphQLField
    @GraphQLName("selectorTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SelectorTypeObject> selectorTypes(final DataFetchingEnvironment env,
            @GraphQLName("selectorKindName") @GraphQLNonNull final String selectorKindName) {
        CountingPaginatedData<SelectorTypeObject> data;

        try {
            var commandForm = SelectorUtil.getHome().getGetSelectorTypesForm();
            var command = CDI.current().select(GetSelectorTypesCommand.class).get();

            commandForm.setSelectorKindName(selectorKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SelectorTypeConstants.COMPONENT_VENDOR_NAME, SelectorTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var selectorTypes = entities.stream()
                            .map(SelectorTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, selectorTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("selector")
    static SelectorObject selector(final DataFetchingEnvironment env,
            @GraphQLName("selectorKindName") final String selectorKindName,
            @GraphQLName("selectorTypeName") final String selectorTypeName,
            @GraphQLName("selectorName") final String selectorName,
            @GraphQLName("id") @GraphQLID final String id) {
        Selector selector;

        try {
            var commandForm = SelectorUtil.getHome().getGetSelectorForm();

            commandForm.setSelectorKindName(selectorKindName);
            commandForm.setSelectorTypeName(selectorTypeName);
            commandForm.setSelectorName(selectorName);
            commandForm.setUuid(id);

            selector = CDI.current().select(GetSelectorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return selector == null ? null : new SelectorObject(selector);
    }

    @GraphQLField
    @GraphQLName("selectors")
    static Collection<SelectorObject> selectors(final DataFetchingEnvironment env,
            @GraphQLName("selectorKindName") @GraphQLNonNull final String selectorKindName,
            @GraphQLName("selectorTypeName") @GraphQLNonNull final String selectorTypeName) {
        Collection<Selector> selectors;
        Collection<SelectorObject> selectorObjects;

        try {
            var commandForm = SelectorUtil.getHome().getGetSelectorsForm();

            commandForm.setSelectorKindName(selectorKindName);
            commandForm.setSelectorTypeName(selectorTypeName);

            selectors = CDI.current().select(GetSelectorsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        if(selectors == null) {
            selectorObjects = emptyList();
        } else {
            selectorObjects = new ArrayList<>(selectors.size());

            selectors.stream()
                    .map(SelectorObject::new)
                    .forEachOrdered(selectorObjects::add);
        }

        return selectorObjects;
    }

    @GraphQLField
    @GraphQLName("filterKind")
    static FilterKindObject filterKind(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") final String filterKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        FilterKind filterKind;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterKindForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setUuid(id);

            filterKind = CDI.current().select(GetFilterKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterKind == null ? null : new FilterKindObject(filterKind);
    }

    @GraphQLField
    @GraphQLName("filterKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterKindObject> filterKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<FilterKindObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterKindsForm();
            var command = CDI.current().select(GetFilterKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterKindConstants.COMPONENT_VENDOR_NAME, FilterKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterKinds = entities.stream()
                            .map(FilterKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterType")
    static FilterTypeObject filterType(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") final String filterKindName,
            @GraphQLName("filterTypeName") final String filterTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        FilterType filterType;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterTypeForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setUuid(id);

            filterType = CDI.current().select(GetFilterTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterType == null ? null : new FilterTypeObject(filterType);
    }

    @GraphQLField
    @GraphQLName("filterTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterTypeObject> filterTypes(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName) {
        CountingPaginatedData<FilterTypeObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterTypesForm();
            var command = CDI.current().select(GetFilterTypesCommand.class).get();

            commandForm.setFilterKindName(filterKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterTypeConstants.COMPONENT_VENDOR_NAME, FilterTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterTypes = entities.stream()
                            .map(FilterTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filter")
    static FilterObject filter(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") final String filterKindName,
            @GraphQLName("filterTypeName") final String filterTypeName,
            @GraphQLName("filterName") final String filterName,
            @GraphQLName("id") @GraphQLID final String id) {
        Filter filter;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setUuid(id);

            filter = CDI.current().select(GetFilterCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filter == null ? null : new FilterObject(filter);
    }

    @GraphQLField
    @GraphQLName("filters")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterObject> filters(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName) {
        CountingPaginatedData<FilterObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFiltersForm();
            var command = CDI.current().select(GetFiltersCommand.class).get();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterConstants.COMPONENT_VENDOR_NAME, FilterConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filters = entities.stream()
                            .map(FilterObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filters);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterEntranceStep")
    static FilterEntranceStepObject filterEntranceStep(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName,
            @GraphQLName("filterName") @GraphQLNonNull final String filterName,
            @GraphQLName("filterStepName") @GraphQLNonNull final String filterStepName) {
        FilterEntranceStep filterEntranceStep;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterEntranceStepForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setFilterStepName(filterStepName);

            filterEntranceStep = CDI.current().select(GetFilterEntranceStepCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterEntranceStep == null ? null : new FilterEntranceStepObject(filterEntranceStep);
    }

    @GraphQLField
    @GraphQLName("filterEntranceSteps")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterEntranceStepObject> filterEntranceSteps(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName,
            @GraphQLName("filterName") @GraphQLNonNull final String filterName) {
        CountingPaginatedData<FilterEntranceStepObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterEntranceStepsForm();
            var command = CDI.current().select(GetFilterEntranceStepsCommand.class).get();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterEntranceStepConstants.COMPONENT_VENDOR_NAME, FilterEntranceStepConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterEntranceSteps = entities.stream()
                            .map(FilterEntranceStepObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterEntranceSteps);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterStep")
    static FilterStepObject filterStep(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") final String filterKindName,
            @GraphQLName("filterTypeName") final String filterTypeName,
            @GraphQLName("filterName") final String filterName,
            @GraphQLName("filterStepName") final String filterStepName,
            @GraphQLName("id") @GraphQLID final String id) {
        FilterStep filterStep;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterStepForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setFilterStepName(filterStepName);
            commandForm.setUuid(id);

            filterStep = CDI.current().select(GetFilterStepCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterStep == null ? null : new FilterStepObject(filterStep);
    }

    @GraphQLField
    @GraphQLName("filterSteps")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterStepObject> filterSteps(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName,
            @GraphQLName("filterName") @GraphQLNonNull final String filterName) {
        CountingPaginatedData<FilterStepObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterStepsForm();
            var command = CDI.current().select(GetFilterStepsCommand.class).get();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterStepConstants.COMPONENT_VENDOR_NAME, FilterStepConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterSteps = entities.stream()
                            .map(FilterStepObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterSteps);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterStepElement")
    static FilterStepElementObject filterStepElement(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") final String filterKindName,
            @GraphQLName("filterTypeName") final String filterTypeName,
            @GraphQLName("filterName") final String filterName,
            @GraphQLName("filterStepName") final String filterStepName,
            @GraphQLName("filterStepElementName") final String filterStepElementName,
            @GraphQLName("id") @GraphQLID final String id) {
        FilterStepElement filterStepElement;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterStepElementForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setFilterStepName(filterStepName);
            commandForm.setFilterStepElementName(filterStepElementName);
            commandForm.setUuid(id);

            filterStepElement = CDI.current().select(GetFilterStepElementCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterStepElement == null ? null : new FilterStepElementObject(filterStepElement);
    }

    @GraphQLField
    @GraphQLName("filterStepElements")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterStepElementObject> filterStepElements(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName,
            @GraphQLName("filterName") @GraphQLNonNull final String filterName,
            @GraphQLName("filterStepName") @GraphQLNonNull final String filterStepName) {
        CountingPaginatedData<FilterStepElementObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterStepElementsForm();
            var command = CDI.current().select(GetFilterStepElementsCommand.class).get();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setFilterStepName(filterStepName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterStepElementConstants.COMPONENT_VENDOR_NAME, FilterStepElementConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterStepElements = entities.stream()
                            .map(FilterStepElementObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterStepElements);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterStepDestination")
    static FilterStepDestinationObject filterStepDestination(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName,
            @GraphQLName("filterName") @GraphQLNonNull final String filterName,
            @GraphQLName("fromFilterStepName") @GraphQLNonNull final String fromFilterStepName,
            @GraphQLName("toFilterStepName") @GraphQLNonNull final String toFilterStepName) {
        FilterStepDestination filterStepDestination;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterStepDestinationForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setFromFilterStepName(fromFilterStepName);
            commandForm.setToFilterStepName(toFilterStepName);

            filterStepDestination = CDI.current().select(GetFilterStepDestinationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterStepDestination == null ? null : new FilterStepDestinationObject(filterStepDestination);
    }

    @GraphQLField
    @GraphQLName("filterStepDestinations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterStepDestinationObject> filterStepDestinations(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterTypeName") @GraphQLNonNull final String filterTypeName,
            @GraphQLName("filterName") @GraphQLNonNull final String filterName,
            @GraphQLName("fromFilterStepName") final String fromFilterStepName,
            @GraphQLName("toFilterStepName") final String toFilterStepName) {
        CountingPaginatedData<FilterStepDestinationObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterStepDestinationsForm();
            var command = CDI.current().select(GetFilterStepDestinationsCommand.class).get();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterTypeName(filterTypeName);
            commandForm.setFilterName(filterName);
            commandForm.setFromFilterStepName(fromFilterStepName);
            commandForm.setToFilterStepName(toFilterStepName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterStepDestinationConstants.COMPONENT_VENDOR_NAME, FilterStepDestinationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterStepDestinations = entities.stream()
                            .map(FilterStepDestinationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterStepDestinations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentSource")
    static FilterAdjustmentSourceObject filterAdjustmentSource(final DataFetchingEnvironment env,
            @GraphQLName("filterAdjustmentSourceName") @GraphQLNonNull final String filterAdjustmentSourceName) {
        FilterAdjustmentSource filterAdjustmentSource;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentSourceForm();

            commandForm.setFilterAdjustmentSourceName(filterAdjustmentSourceName);

            filterAdjustmentSource = CDI.current().select(GetFilterAdjustmentSourceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterAdjustmentSource == null ? null : new FilterAdjustmentSourceObject(filterAdjustmentSource);
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentSources")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterAdjustmentSourceObject> filterAdjustmentSources(final DataFetchingEnvironment env) {
        CountingPaginatedData<FilterAdjustmentSourceObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentSourcesForm();
            var command = CDI.current().select(GetFilterAdjustmentSourcesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, com.echothree.model.data.filter.common.FilterAdjustmentSourceConstants.COMPONENT_VENDOR_NAME, com.echothree.model.data.filter.common.FilterAdjustmentSourceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterAdjustmentSources = entities.stream()
                            .map(FilterAdjustmentSourceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterAdjustmentSources);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentType")
    static FilterAdjustmentTypeObject filterAdjustmentType(final DataFetchingEnvironment env,
            @GraphQLName("filterAdjustmentTypeName") @GraphQLNonNull final String filterAdjustmentTypeName) {
        FilterAdjustmentType filterAdjustmentType;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentTypeForm();

            commandForm.setFilterAdjustmentTypeName(filterAdjustmentTypeName);

            filterAdjustmentType = CDI.current().select(GetFilterAdjustmentTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterAdjustmentType == null ? null : new FilterAdjustmentTypeObject(filterAdjustmentType);
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FilterAdjustmentTypeObject> filterAdjustmentTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<FilterAdjustmentTypeObject> data;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentTypesForm();
            var command = CDI.current().select(GetFilterAdjustmentTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FilterAdjustmentTypeConstants.COMPONENT_VENDOR_NAME, FilterAdjustmentTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var filterAdjustmentTypes = entities.stream()
                            .map(FilterAdjustmentTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, filterAdjustmentTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("filterAdjustment")
    static FilterAdjustmentObject filterAdjustment(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") final String filterKindName,
            @GraphQLName("filterAdjustmentName") final String filterAdjustmentName,
            @GraphQLName("id") @GraphQLID final String id) {
        FilterAdjustment filterAdjustment;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);
            commandForm.setUuid(id);

            filterAdjustment = CDI.current().select(GetFilterAdjustmentCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterAdjustment == null ? null : new FilterAdjustmentObject(filterAdjustment);
    }

    @GraphQLField
    @GraphQLName("filterAdjustments")
    static Collection<FilterAdjustmentObject> filterAdjustments(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName) {
        Collection<FilterAdjustment> filterAdjustments;
        Collection<FilterAdjustmentObject> filterAdjustmentObjects;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentsForm();

            commandForm.setFilterKindName(filterKindName);

            filterAdjustments = CDI.current().select(GetFilterAdjustmentsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        if(filterAdjustments == null) {
            filterAdjustmentObjects = emptyList();
        } else {
            filterAdjustmentObjects = new ArrayList<>(filterAdjustments.size());

            filterAdjustments.stream()
                    .map(FilterAdjustmentObject::new)
                    .forEachOrdered(filterAdjustmentObjects::add);
        }

        return filterAdjustmentObjects;
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentAmount")
    static FilterAdjustmentAmountObject filterAdjustmentAmount(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterAdjustmentName") @GraphQLNonNull final String filterAdjustmentName,
            @GraphQLName("unitOfMeasureName") final String unitOfMeasureName,
            @GraphQLName("unitOfMeasureKindName") final String unitOfMeasureKindName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") @GraphQLNonNull final String currencyIsoName) {
        FilterAdjustmentAmount filterAdjustmentAmount;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentAmountForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);
            commandForm.setUnitOfMeasureName(unitOfMeasureName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            filterAdjustmentAmount = CDI.current().select(GetFilterAdjustmentAmountCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterAdjustmentAmount == null ? null : new FilterAdjustmentAmountObject(filterAdjustmentAmount);
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentAmounts")
    static Collection<FilterAdjustmentAmountObject> filterAdjustmentAmounts(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterAdjustmentName") @GraphQLNonNull final String filterAdjustmentName) {
        Collection<FilterAdjustmentAmount> filterAdjustmentAmounts;
        Collection<FilterAdjustmentAmountObject> filterAdjustmentAmountObjects;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentAmountsForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);

            filterAdjustmentAmounts = CDI.current().select(GetFilterAdjustmentAmountsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        if(filterAdjustmentAmounts == null) {
            filterAdjustmentAmountObjects = emptyList();
        } else {
            filterAdjustmentAmountObjects = new ArrayList<>(filterAdjustmentAmounts.size());

            filterAdjustmentAmounts.stream()
                    .map(FilterAdjustmentAmountObject::new)
                    .forEachOrdered(filterAdjustmentAmountObjects::add);
        }

        return filterAdjustmentAmountObjects;
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentFixedAmount")
    static FilterAdjustmentFixedAmountObject filterAdjustmentFixedAmount(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterAdjustmentName") @GraphQLNonNull final String filterAdjustmentName,
            @GraphQLName("unitOfMeasureName") final String unitOfMeasureName,
            @GraphQLName("unitOfMeasureKindName") final String unitOfMeasureKindName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") @GraphQLNonNull final String currencyIsoName) {
        FilterAdjustmentFixedAmount filterAdjustmentFixedAmount;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentFixedAmountForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);
            commandForm.setUnitOfMeasureName(unitOfMeasureName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            filterAdjustmentFixedAmount = CDI.current().select(GetFilterAdjustmentFixedAmountCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterAdjustmentFixedAmount == null ? null : new FilterAdjustmentFixedAmountObject(filterAdjustmentFixedAmount);
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentFixedAmounts")
    static Collection<FilterAdjustmentFixedAmountObject> filterAdjustmentFixedAmounts(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterAdjustmentName") @GraphQLNonNull final String filterAdjustmentName) {
        Collection<FilterAdjustmentFixedAmount> filterAdjustmentFixedAmounts;
        Collection<FilterAdjustmentFixedAmountObject> filterAdjustmentFixedAmountObjects;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentFixedAmountsForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);

            filterAdjustmentFixedAmounts = CDI.current().select(GetFilterAdjustmentFixedAmountsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        if(filterAdjustmentFixedAmounts == null) {
            filterAdjustmentFixedAmountObjects = emptyList();
        } else {
            filterAdjustmentFixedAmountObjects = new ArrayList<>(filterAdjustmentFixedAmounts.size());

            filterAdjustmentFixedAmounts.stream()
                    .map(FilterAdjustmentFixedAmountObject::new)
                    .forEachOrdered(filterAdjustmentFixedAmountObjects::add);
        }

        return filterAdjustmentFixedAmountObjects;
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentPercent")
    static FilterAdjustmentPercentObject filterAdjustmentPercent(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterAdjustmentName") @GraphQLNonNull final String filterAdjustmentName,
            @GraphQLName("unitOfMeasureName") final String unitOfMeasureName,
            @GraphQLName("unitOfMeasureKindName") final String unitOfMeasureKindName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") @GraphQLNonNull final String currencyIsoName) {
        FilterAdjustmentPercent filterAdjustmentPercent;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentPercentForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);
            commandForm.setUnitOfMeasureName(unitOfMeasureName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            filterAdjustmentPercent = CDI.current().select(GetFilterAdjustmentPercentCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return filterAdjustmentPercent == null ? null : new FilterAdjustmentPercentObject(filterAdjustmentPercent);
    }

    @GraphQLField
    @GraphQLName("filterAdjustmentPercents")
    static Collection<FilterAdjustmentPercentObject> filterAdjustmentPercents(final DataFetchingEnvironment env,
            @GraphQLName("filterKindName") @GraphQLNonNull final String filterKindName,
            @GraphQLName("filterAdjustmentName") @GraphQLNonNull final String filterAdjustmentName) {
        Collection<FilterAdjustmentPercent> filterAdjustmentPercents;
        Collection<FilterAdjustmentPercentObject> filterAdjustmentPercentObjects;

        try {
            var commandForm = FilterUtil.getHome().getGetFilterAdjustmentPercentsForm();

            commandForm.setFilterKindName(filterKindName);
            commandForm.setFilterAdjustmentName(filterAdjustmentName);

            filterAdjustmentPercents = CDI.current().select(GetFilterAdjustmentPercentsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        if(filterAdjustmentPercents == null) {
            filterAdjustmentPercentObjects = emptyList();
        } else {
            filterAdjustmentPercentObjects = new ArrayList<>(filterAdjustmentPercents.size());

            filterAdjustmentPercents.stream()
                    .map(FilterAdjustmentPercentObject::new)
                    .forEachOrdered(filterAdjustmentPercentObjects::add);
        }

        return filterAdjustmentPercentObjects;
    }

    @GraphQLField
    @GraphQLName("offerUse")
    static OfferUseObject offerUse(final DataFetchingEnvironment env,
            @GraphQLName("offerName") @GraphQLNonNull final String offerName,
            @GraphQLName("useName") @GraphQLNonNull final String useName) {
        OfferUse offerUse;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferUseForm();

            commandForm.setOfferName(offerName);
            commandForm.setUseName(useName);

            offerUse = CDI.current().select(GetOfferUseCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return offerUse == null ? null : new OfferUseObject(offerUse);
    }

    @GraphQLField
    @GraphQLName("offerUses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OfferUseObject> offerUses(final DataFetchingEnvironment env,
            @GraphQLName("offerName") final String offerName,
            @GraphQLName("useName") final String useName) {
        CountingPaginatedData<OfferUseObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferUsesForm();

            commandForm.setOfferName(offerName);
            commandForm.setUseName(useName);

            var command = CDI.current().select(GetOfferUsesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OfferConstants.COMPONENT_VENDOR_NAME, OfferConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var offerUses = entities.stream()
                            .map(OfferUseObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, offerUses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("offer")
    static OfferObject offer(final DataFetchingEnvironment env,
            @GraphQLName("offerName") final String offerName,
            @GraphQLName("id") @GraphQLID final String id) {
        Offer offer;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferForm();

            commandForm.setOfferName(offerName);
            commandForm.setUuid(id);

            offer = CDI.current().select(GetOfferCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return offer == null ? null : new OfferObject(offer);
    }

    @GraphQLField
    @GraphQLName("offers")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OfferObject> offers(final DataFetchingEnvironment env) {
        CountingPaginatedData<OfferObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetOffersForm();
            var command = CDI.current().select(GetOffersCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OfferConstants.COMPONENT_VENDOR_NAME, OfferConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var offers = entities.stream()
                            .map(OfferObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, offers);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }
    
    @GraphQLField
    @GraphQLName("offerItem")
    static OfferItemObject offerItem(final DataFetchingEnvironment env,
            @GraphQLName("offerName") final String offerName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("id") @GraphQLID final String id) {
        OfferItem offerItem;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferItemForm();

            commandForm.setOfferName(offerName);
            commandForm.setItemName(itemName);
            commandForm.setUuid(id);

            offerItem = CDI.current().select(GetOfferItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return offerItem == null ? null : new OfferItemObject(offerItem);
    }

    @GraphQLField
    @GraphQLName("offerItems")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OfferItemObject> offerItems(final DataFetchingEnvironment env,
            @GraphQLName("offerName") @GraphQLNonNull final String offerName) {
        CountingPaginatedData<OfferItemObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferItemsForm();
            var command = CDI.current().select(GetOfferItemsCommand.class).get();

            commandForm.setOfferName(offerName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OfferItemConstants.COMPONENT_VENDOR_NAME, OfferItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var offerItemObjects = entities.stream()
                            .map(OfferItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, offerItemObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("offerItemPrice")
    static OfferItemPriceObject offerItemPrice(final DataFetchingEnvironment env,
            @GraphQLName("offerName") @GraphQLNonNull final String offerName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("inventoryConditionName") @GraphQLNonNull final String inventoryConditionName,
            @GraphQLName("unitOfMeasureTypeName") @GraphQLNonNull final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") @GraphQLNonNull final String currencyIsoName) {
        OfferItemPrice offerItemPrice;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferItemPriceForm();

            commandForm.setOfferName(offerName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            offerItemPrice = CDI.current().select(GetOfferItemPriceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return offerItemPrice == null ? null : new OfferItemPriceObject(offerItemPrice);
    }

    @GraphQLField
    @GraphQLName("offerItemPrices")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OfferItemPriceObject> offerItemPrices(final DataFetchingEnvironment env,
            @GraphQLName("offerName") @GraphQLNonNull final String offerName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName) {
        CountingPaginatedData<OfferItemPriceObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferItemPricesForm();
            var command = CDI.current().select(GetOfferItemPricesCommand.class).get();

            commandForm.setOfferName(offerName);
            commandForm.setItemName(itemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OfferItemPriceConstants.COMPONENT_VENDOR_NAME, OfferItemPriceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var offerItemPrices = entities.stream()
                            .map(OfferItemPriceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, offerItemPrices);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("offerCustomerType")
    static OfferCustomerTypeObject offerCustomerType(final DataFetchingEnvironment env,
            @GraphQLName("offerName") @GraphQLNonNull final String offerName,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName) {
        OfferCustomerType offerCustomerType;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferCustomerTypeForm();

            commandForm.setOfferName(offerName);
            commandForm.setCustomerTypeName(customerTypeName);

            offerCustomerType = CDI.current().select(GetOfferCustomerTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return offerCustomerType == null ? null : new OfferCustomerTypeObject(offerCustomerType);
    }

    @GraphQLField
    @GraphQLName("offerCustomerTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OfferCustomerTypeObject> offerCustomerTypes(final DataFetchingEnvironment env,
            @GraphQLName("offerName") final String offerName,
            @GraphQLName("customerTypeName") final String customerTypeName) {
        CountingPaginatedData<OfferCustomerTypeObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferCustomerTypesForm();
            var command = CDI.current().select(GetOfferCustomerTypesCommand.class).get();

            commandForm.setOfferName(offerName);
            commandForm.setCustomerTypeName(customerTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OfferCustomerTypeConstants.COMPONENT_VENDOR_NAME, OfferCustomerTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var offerCustomerTypeObjects = entities.stream()
                            .map(OfferCustomerTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, offerCustomerTypeObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("use")
    static UseObject use(final DataFetchingEnvironment env,
            @GraphQLName("useName") final String useName,
            @GraphQLName("id") @GraphQLID final String id) {
        Use use;

        try {
            var commandForm = OfferUtil.getHome().getGetUseForm();

            commandForm.setUseName(useName);
            commandForm.setUuid(id);

            use = CDI.current().select(GetUseCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return use == null ? null : new UseObject(use);
    }

    @GraphQLField
    @GraphQLName("uses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UseObject> uses(final DataFetchingEnvironment env) {
        CountingPaginatedData<UseObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetUsesForm();
            var command = CDI.current().select(GetUsesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UseConstants.COMPONENT_VENDOR_NAME, UseConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var uses = entities.stream()
                            .map(UseObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, uses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("offerNameElement")
    static OfferNameElementObject offerNameElement(final DataFetchingEnvironment env,
            @GraphQLName("offerNameElementName") final String offerNameElementName,
            @GraphQLName("id") @GraphQLID final String id) {
        OfferNameElement offerNameElement;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferNameElementForm();

            commandForm.setOfferNameElementName(offerNameElementName);
            commandForm.setUuid(id);

            offerNameElement = CDI.current().select(GetOfferNameElementCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return offerNameElement == null ? null : new OfferNameElementObject(offerNameElement);
    }

    @GraphQLField
    @GraphQLName("offerNameElements")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OfferNameElementObject> offerNameElements(final DataFetchingEnvironment env) {
        CountingPaginatedData<OfferNameElementObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetOfferNameElementsForm();
            var command = CDI.current().select(GetOfferNameElementsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OfferNameElementConstants.COMPONENT_VENDOR_NAME, OfferNameElementConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var offerNameElementObjects = entities.stream()
                            .map(OfferNameElementObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, offerNameElementObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("useNameElement")
    static UseNameElementObject useNameElement(final DataFetchingEnvironment env,
            @GraphQLName("useNameElementName") final String useNameElementName,
            @GraphQLName("id") @GraphQLID final String id) {
        UseNameElement useNameElement;

        try {
            var commandForm = OfferUtil.getHome().getGetUseNameElementForm();

            commandForm.setUseNameElementName(useNameElementName);
            commandForm.setUuid(id);

            useNameElement = CDI.current().select(GetUseNameElementCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return useNameElement == null ? null : new UseNameElementObject(useNameElement);
    }

    @GraphQLField
    @GraphQLName("useNameElements")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UseNameElementObject> useNameElements(final DataFetchingEnvironment env) {
        CountingPaginatedData<UseNameElementObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetUseNameElementsForm();
            var command = CDI.current().select(GetUseNameElementsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UseNameElementConstants.COMPONENT_VENDOR_NAME, UseNameElementConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var useNameElementObjects = entities.stream()
                            .map(UseNameElementObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, useNameElementObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("useType")
    static UseTypeObject useType(final DataFetchingEnvironment env,
            @GraphQLName("useTypeName") final String useTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        UseType useType;

        try {
            var commandForm = OfferUtil.getHome().getGetUseTypeForm();

            commandForm.setUseTypeName(useTypeName);
            commandForm.setUuid(id);

            useType = CDI.current().select(GetUseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return useType == null ? null : new UseTypeObject(useType);
    }

    @GraphQLField
    @GraphQLName("useTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UseTypeObject> useTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<UseTypeObject> data;

        try {
            var commandForm = OfferUtil.getHome().getGetUseTypesForm();
            var command = CDI.current().select(GetUseTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UseTypeConstants.COMPONENT_VENDOR_NAME, UseTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var useTypes = entities.stream()
                            .map(UseTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, useTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("freeOnBoard")
    static FreeOnBoardObject freeOnBoard(final DataFetchingEnvironment env,
            @GraphQLName("freeOnBoardName") final String freeOnBoardName,
            @GraphQLName("id") @GraphQLID final String id) {
        FreeOnBoard freeOnBoard;

        try {
            var commandForm = ShipmentUtil.getHome().getGetFreeOnBoardForm();

            commandForm.setFreeOnBoardName(freeOnBoardName);
            commandForm.setUuid(id);

            freeOnBoard = CDI.current().select(GetFreeOnBoardCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return freeOnBoard == null ? null : new FreeOnBoardObject(freeOnBoard);
    }

    @GraphQLField
    @GraphQLName("freeOnBoards")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FreeOnBoardObject> freeOnBoards(final DataFetchingEnvironment env) {
        CountingPaginatedData<FreeOnBoardObject> data;

        try {
            var commandForm = ShipmentUtil.getHome().getGetFreeOnBoardsForm();
            var command = CDI.current().select(GetFreeOnBoardsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FreeOnBoardConstants.COMPONENT_VENDOR_NAME, FreeOnBoardConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var freeOnBoards = entities.stream()
                            .map(FreeOnBoardObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, freeOnBoards);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentProcessorTypeCodeType")
    static PaymentProcessorTypeCodeTypeObject paymentProcessorTypeCodeType(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorTypeName") final String paymentProcessorTypeName,
            @GraphQLName("paymentProcessorTypeCodeTypeName") final String paymentProcessorTypeCodeTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessorTypeCodeType paymentProcessorTypeCodeType;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorTypeCodeTypeForm();

            commandForm.setPaymentProcessorTypeName(paymentProcessorTypeName);
            commandForm.setPaymentProcessorTypeCodeTypeName(paymentProcessorTypeCodeTypeName);
            commandForm.setUuid(id);

            paymentProcessorTypeCodeType = CDI.current().select(GetPaymentProcessorTypeCodeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessorTypeCodeType == null ? null : new PaymentProcessorTypeCodeTypeObject(paymentProcessorTypeCodeType);
    }

    @GraphQLField
    @GraphQLName("paymentProcessorTypeCode")
    static PaymentProcessorTypeCodeObject paymentProcessorTypeCode(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorTypeName") final String paymentProcessorTypeName,
            @GraphQLName("paymentProcessorTypeCodeTypeName") final String paymentProcessorTypeCodeTypeName,
            @GraphQLName("paymentProcessorTypeCodeName") final String paymentProcessorTypeCodeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessorTypeCode paymentProcessorTypeCode;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorTypeCodeForm();

            commandForm.setPaymentProcessorTypeName(paymentProcessorTypeName);
            commandForm.setPaymentProcessorTypeCodeTypeName(paymentProcessorTypeCodeTypeName);
            commandForm.setPaymentProcessorTypeCodeName(paymentProcessorTypeCodeName);
            commandForm.setUuid(id);

            paymentProcessorTypeCode = CDI.current().select(GetPaymentProcessorTypeCodeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessorTypeCode == null ? null : new PaymentProcessorTypeCodeObject(paymentProcessorTypeCode);
    }

    @GraphQLField
    @GraphQLName("paymentProcessorTransaction")
    static PaymentProcessorTransactionObject paymentProcessorTransaction(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorTransactionName") final String paymentProcessorTransactionName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessorTransaction paymentProcessorTransaction;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorTransactionForm();

            commandForm.setPaymentProcessorTransactionName(paymentProcessorTransactionName);
            commandForm.setUuid(id);

            paymentProcessorTransaction = CDI.current().select(GetPaymentProcessorTransactionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessorTransaction == null ? null : new PaymentProcessorTransactionObject(paymentProcessorTransaction);
    }

    @GraphQLField
    @GraphQLName("paymentProcessorTransactions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentProcessorTransactionObject> paymentProcessorTransactions(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentProcessorTransactionObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorTransactionsForm();
            var command = CDI.current().select(GetPaymentProcessorTransactionsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentProcessorTransactionConstants.COMPONENT_VENDOR_NAME, PaymentProcessorTransactionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var paymentProcessorTransactions = entities.stream()
                            .map(PaymentProcessorTransactionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, paymentProcessorTransactions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentProcessor")
    static PaymentProcessorObject paymentProcessor(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorName") final String paymentProcessorName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessor paymentProcessor;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorForm();

            commandForm.setPaymentProcessorName(paymentProcessorName);
            commandForm.setUuid(id);

            paymentProcessor = CDI.current().select(GetPaymentProcessorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessor == null ? null : new PaymentProcessorObject(paymentProcessor);
    }

    @GraphQLField
    @GraphQLName("paymentProcessors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentProcessorObject> paymentProcessors(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentProcessorObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorsForm();
            var command = CDI.current().select(GetPaymentProcessorsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentProcessorConstants.COMPONENT_VENDOR_NAME, PaymentProcessorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var paymentProcessors = entities.stream()
                            .map(PaymentProcessorObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, paymentProcessors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentProcessorType")
    static PaymentProcessorTypeObject paymentProcessorType(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorTypeName") final String paymentProcessorTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessorType paymentProcessorType;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorTypeForm();

            commandForm.setPaymentProcessorTypeName(paymentProcessorTypeName);
            commandForm.setUuid(id);

            paymentProcessorType = CDI.current().select(GetPaymentProcessorTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessorType == null ? null : new PaymentProcessorTypeObject(paymentProcessorType);
    }

    @GraphQLField
    @GraphQLName("paymentProcessorTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentProcessorTypeObject> paymentProcessorTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentProcessorTypeObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorTypesForm();
            var command = CDI.current().select(GetPaymentProcessorTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentProcessorTypeConstants.COMPONENT_VENDOR_NAME, PaymentProcessorTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var paymentProcessorTypes = entities.stream()
                            .map(PaymentProcessorTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, paymentProcessorTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentMethodType")
    static PaymentMethodTypeObject paymentMethodType(final DataFetchingEnvironment env,
            @GraphQLName("paymentMethodTypeName") final String paymentMethodTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentMethodType paymentMethodType;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentMethodTypeForm();

            commandForm.setPaymentMethodTypeName(paymentMethodTypeName);
            commandForm.setUuid(id);

            paymentMethodType = CDI.current().select(GetPaymentMethodTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentMethodType == null ? null : new PaymentMethodTypeObject(paymentMethodType);
    }

    @GraphQLField
    @GraphQLName("paymentMethodTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentMethodTypeObject> paymentMethodTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentMethodTypeObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentMethodTypesForm();
            var command = CDI.current().select(GetPaymentMethodTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentMethodTypeConstants.COMPONENT_VENDOR_NAME, PaymentMethodTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var paymentMethodTypes = entities.stream()
                            .map(PaymentMethodTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, paymentMethodTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentMethod")
    static PaymentMethodObject paymentMethod(final DataFetchingEnvironment env,
            @GraphQLName("paymentMethodName") final String paymentMethodName) {
        PaymentMethod paymentMethod;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentMethodForm();

            commandForm.setPaymentMethodName(paymentMethodName);

            paymentMethod = CDI.current().select(GetPaymentMethodCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentMethod == null ? null : new PaymentMethodObject(paymentMethod);
    }

    @GraphQLField
    @GraphQLName("paymentMethods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentMethodObject> paymentMethods(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentMethodObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentMethodsForm();
            var command = CDI.current().select(GetPaymentMethodsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentMethodConstants.COMPONENT_VENDOR_NAME, PaymentMethodConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var paymentMethods = entities.stream()
                            .map(PaymentMethodObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, paymentMethods);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentProcessorResultCode")
    static PaymentProcessorResultCodeObject paymentProcessorResultCode(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorResultCodeName") final String paymentProcessorResultCodeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessorResultCode paymentProcessorResultCode;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorResultCodeForm();

            commandForm.setPaymentProcessorResultCodeName(paymentProcessorResultCodeName);
            commandForm.setUuid(id);

            paymentProcessorResultCode = CDI.current().select(GetPaymentProcessorResultCodeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessorResultCode == null ? null : new PaymentProcessorResultCodeObject(paymentProcessorResultCode);
    }

    @GraphQLField
    @GraphQLName("paymentProcessorResultCodes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentProcessorResultCodeObject> paymentProcessorResultCodes(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentProcessorResultCodeObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorResultCodesForm();
            var command = CDI.current().select(GetPaymentProcessorResultCodesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentProcessorResultCodeConstants.COMPONENT_VENDOR_NAME, PaymentProcessorResultCodeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var objects = entities.stream()
                            .map(PaymentProcessorResultCodeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, objects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("paymentProcessorActionType")
    static PaymentProcessorActionTypeObject paymentProcessorActionType(final DataFetchingEnvironment env,
            @GraphQLName("paymentProcessorActionTypeName") final String paymentProcessorActionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PaymentProcessorActionType paymentProcessorActionType;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorActionTypeForm();

            commandForm.setPaymentProcessorActionTypeName(paymentProcessorActionTypeName);
            commandForm.setUuid(id);

            paymentProcessorActionType = CDI.current().select(GetPaymentProcessorActionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return paymentProcessorActionType == null ? null : new PaymentProcessorActionTypeObject(paymentProcessorActionType);
    }

    @GraphQLField
    @GraphQLName("paymentProcessorActionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PaymentProcessorActionTypeObject> paymentProcessorActionTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<PaymentProcessorActionTypeObject> data;

        try {
            var commandForm = PaymentUtil.getHome().getGetPaymentProcessorActionTypesForm();
            var command = CDI.current().select(GetPaymentProcessorActionTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PaymentProcessorActionTypeConstants.COMPONENT_VENDOR_NAME, PaymentProcessorActionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var objects = entities.stream()
                            .map(PaymentProcessorActionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, objects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("appearance")
    static AppearanceObject appearance(final DataFetchingEnvironment env,
            @GraphQLName("appearanceName") final String appearanceName,
            @GraphQLName("id") @GraphQLID final String id) {
        Appearance appearance;

        try {
            var commandForm = CoreUtil.getHome().getGetAppearanceForm();

            commandForm.setAppearanceName(appearanceName);
            commandForm.setUuid(id);

            appearance = CDI.current().select(GetAppearanceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return appearance == null ? null : new AppearanceObject(appearance);
    }

    @GraphQLField
    @GraphQLName("appearances")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<AppearanceObject> appearances(final DataFetchingEnvironment env) {
        CountingPaginatedData<AppearanceObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetAppearancesForm();
            var command = CDI.current().select(GetAppearancesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, AppearanceConstants.COMPONENT_VENDOR_NAME, AppearanceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var appearances = entities.stream()
                            .map(AppearanceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, appearances);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("eventType")
    static EventTypeObject eventType(final DataFetchingEnvironment env,
            @GraphQLName("eventTypeName") final String eventTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        EventType eventType;

        try {
            var commandForm = CoreUtil.getHome().getGetEventTypeForm();

            commandForm.setEventTypeName(eventTypeName);
            commandForm.setUuid(id);

            eventType = CDI.current().select(GetEventTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return eventType == null ? null : new EventTypeObject(eventType);
    }

    @GraphQLField
    @GraphQLName("eventTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EventTypeObject> eventTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<EventTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEventTypesForm();
            var command = CDI.current().select(GetEventTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EventTypeConstants.COMPONENT_VENDOR_NAME, EventTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var eventTypes = entities.stream()
                            .map(EventTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, eventTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("events")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EventObject> events(final DataFetchingEnvironment env,
            @GraphQLName("id") final String id,
            @GraphQLName("createdById") final String createdById) {
        CountingPaginatedData<EventObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEventsForm();
            var command = CDI.current().select(GetEventsCommand.class).get();

            commandForm.setUuid(id);
            commandForm.setCreatedByUuid(createdById);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EventConstants.COMPONENT_VENDOR_NAME, EventConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var events = entities.stream()
                            .map(EventObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, events);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityAliasType")
    static EntityAliasTypeObject entityAliasType(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAliasTypeName") final String entityAliasTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        EntityAliasType entityAliasType;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAliasTypeForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAliasTypeName(entityAliasTypeName);
            commandForm.setUuid(id);

            entityAliasType = CDI.current().select(GetEntityAliasTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAliasType == null ? null : new EntityAliasTypeObject(entityAliasType, null);
    }

    @GraphQLField
    @GraphQLName("entityAliasTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAliasTypeObject> entityAliasTypes(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        CountingPaginatedData<EntityAliasTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAliasTypesForm();
            var command = CDI.current().select(GetEntityAliasTypesCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setUuid(id);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAliasTypeConstants.COMPONENT_VENDOR_NAME, EntityAliasTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAliasTypes = entities.stream()
                            .map(entityAliasType -> new EntityAliasTypeObject(entityAliasType, null))
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityAlias")
    static EntityAliasObject entityAlias(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAliasTypeName") final String entityAliasTypeName,
            @GraphQLName("id") @GraphQLID final String id,
            @GraphQLName("alias") @GraphQLNonNull final String alias) {
        EntityAlias entityAlias;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAliasForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAliasTypeName(entityAliasTypeName);
            commandForm.setUuid(id);
            commandForm.setAlias(alias);

            entityAlias = CDI.current().select(GetEntityAliasCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAlias == null ? null : new EntityAliasObject(entityAlias);
    }

    @GraphQLField
    @GraphQLName("entityAliases")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAliasObject> entityAliases(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAliasTypeName") final String entityAliasTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        CountingPaginatedData<EntityAliasObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAliasesForm();
            var command = CDI.current().select(GetEntityAliasesCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAliasTypeName(entityAliasTypeName);
            commandForm.setUuid(id);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAliasConstants.COMPONENT_VENDOR_NAME, EntityAliasConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAliases = entities.stream()
                            .map(EntityAliasObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAliases);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }


    @GraphQLField
    @GraphQLName("entityAttributeGroup")
    static EntityAttributeGroupObject entityAttributeGroup(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAttributeGroupName") final String entityAttributeGroupName,
            @GraphQLName("id") @GraphQLID final String id) {
        EntityAttributeGroup entityAttributeGroup;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeGroupForm();
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            commandForm.setEntityAttributeGroupName(entityAttributeGroupName);
            commandForm.setUuid(id);

            entityAttributeGroup = CDI.current().select(GetEntityAttributeGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttributeGroup == null ? null : new EntityAttributeGroupObject(entityAttributeGroup, null);
    }

    @GraphQLField
    @GraphQLName("entityAttributeGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAttributeGroupObject> entityAttributeGroups(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName) {
        CountingPaginatedData<EntityAttributeGroupObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeGroupsForm();
            var command = CDI.current().select(GetEntityAttributeGroupsCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAttributeGroupConstants.COMPONENT_VENDOR_NAME, EntityAttributeGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAttributeGroups = entities.stream()
                            .map(entityAttributeGroup -> new EntityAttributeGroupObject(entityAttributeGroup, null))
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAttributeGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityAttribute")
    static EntityAttributeObject entityAttribute(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAttributeName") final String entityAttributeName,
            @GraphQLName("id") @GraphQLID final String id) {
        EntityAttribute entityAttribute;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setUuid(id);

            entityAttribute = CDI.current().select(GetEntityAttributeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttribute == null ? null : new EntityAttributeObject(entityAttribute, null);
    }

    @GraphQLField
    @GraphQLName("entityAttributes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAttributeObject> entityAttributes(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAttributeTypeNames") final String entityAttributeTypeNames,
            @GraphQLName("id") @GraphQLID final String id) {
        CountingPaginatedData<EntityAttributeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributesForm();
            var command = CDI.current().select(GetEntityAttributesCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeTypeNames(entityAttributeTypeNames);
            commandForm.setUuid(id);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAttributeConstants.COMPONENT_VENDOR_NAME, EntityAttributeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAttributes = entities.stream()
                            .map(entityAttribute -> new EntityAttributeObject(entityAttribute, null))
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAttributes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityAttributeTranslation")
    static EntityAttributeTranslationObject entityAttributeTranslation(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("entityAttributeName") @GraphQLNonNull final String entityAttributeName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        EntityAttributeTranslation entityAttributeTranslation;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeTranslationForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setLanguageIsoName(languageIsoName);

            entityAttributeTranslation = CDI.current().select(GetEntityAttributeTranslationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttributeTranslation == null ? null : new EntityAttributeTranslationObject(entityAttributeTranslation);
    }

    @GraphQLField
    @GraphQLName("entityAttributeTranslations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAttributeTranslationObject> entityAttributeTranslations(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("entityAttributeName") @GraphQLNonNull final String entityAttributeName) {
        CountingPaginatedData<EntityAttributeTranslationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeTranslationsForm();
            var command = CDI.current().select(GetEntityAttributeTranslationsCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAttributeTranslationConstants.COMPONENT_VENDOR_NAME, EntityAttributeTranslationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAttributeTranslations = entities.stream()
                            .map(EntityAttributeTranslationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAttributeTranslations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityAttributeEntityAttributeGroup")
    static EntityAttributeEntityAttributeGroupObject entityAttributeEntityAttributeGroup(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("entityAttributeName") @GraphQLNonNull final String entityAttributeName,
            @GraphQLName("entityAttributeGroupName") @GraphQLNonNull final String entityAttributeGroupName) {
        EntityAttributeEntityAttributeGroup entityAttributeEntityAttributeGroup;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeEntityAttributeGroupForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setEntityAttributeGroupName(entityAttributeGroupName);

            entityAttributeEntityAttributeGroup = CDI.current().select(GetEntityAttributeEntityAttributeGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttributeEntityAttributeGroup == null ? null : new EntityAttributeEntityAttributeGroupObject(entityAttributeEntityAttributeGroup);
    }

    @GraphQLField
    @GraphQLName("entityAttributeEntityAttributeGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAttributeEntityAttributeGroupObject> entityAttributeEntityAttributeGroups(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("entityAttributeName") final String entityAttributeName,
            @GraphQLName("entityAttributeGroupName") final String entityAttributeGroupName) {
        CountingPaginatedData<EntityAttributeEntityAttributeGroupObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeEntityAttributeGroupsForm();
            var command = CDI.current().select(GetEntityAttributeEntityAttributeGroupsCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setEntityAttributeGroupName(entityAttributeGroupName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAttributeEntityAttributeGroupConstants.COMPONENT_VENDOR_NAME, EntityAttributeEntityAttributeGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAttributeEntityAttributeGroups = entities.stream()
                            .map(EntityAttributeEntityAttributeGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAttributeEntityAttributeGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityInstance")
    static EntityInstanceObject entityInstance(final DataFetchingEnvironment env,
            @GraphQLName("id") @GraphQLID @GraphQLNonNull final String id) {
        EntityInstance entityInstance;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityInstanceForm();

            commandForm.setUuid(id);

            entityInstance = CDI.current().select(GetEntityInstanceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityInstance == null ? null : new EntityInstanceObject(entityInstance);
    }

    @GraphQLField
    @GraphQLName("entityInstances")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityInstanceObject> entityInstances(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName) {
        CountingPaginatedData<EntityInstanceObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityInstancesForm();
            var command = CDI.current().select(GetEntityInstancesCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityInstanceConstants.COMPONENT_VENDOR_NAME, EntityInstanceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityInstances = entities.stream()
                            .map(EntityInstanceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityInstances);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityInstanceDescription")
    static EntityInstanceDescriptionObject entityInstanceDescription(final DataFetchingEnvironment env,
            @GraphQLName("id") @GraphQLID @GraphQLNonNull final String id,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        EntityInstanceDescription entityInstanceDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityInstanceDescriptionForm();

            commandForm.setUuid(id);
            commandForm.setLanguageIsoName(languageIsoName);

            entityInstanceDescription = CDI.current().select(GetEntityInstanceDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityInstanceDescription == null ? null : new EntityInstanceDescriptionObject(entityInstanceDescription);
    }

    @GraphQLField
    @GraphQLName("entityInstanceDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityInstanceDescriptionObject> entityInstanceDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("id") @GraphQLID final String id,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<EntityInstanceDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityInstanceDescriptionsForm();
            var command = CDI.current().select(GetEntityInstanceDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setUuid(id);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityInstanceDescriptionConstants.COMPONENT_VENDOR_NAME,
                        EntityInstanceDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entityInstanceDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(EntityInstanceDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, entityInstanceDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityType")
    static EntityTypeObject entityType(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        EntityType entityType;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityTypeForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setUuid(id);

            entityType = CDI.current().select(GetEntityTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityType == null ? null : new EntityTypeObject(entityType);
    }

    @GraphQLField
    @GraphQLName("entityTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityTypeObject> entityTypes(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName) {
        CountingPaginatedData<EntityTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityTypesForm();
            var command = CDI.current().select(GetEntityTypesCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityTypeConstants.COMPONENT_VENDOR_NAME, EntityTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityTypes = entities.stream()
                            .map(EntityTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityTypeTranslation")
    static EntityTypeTranslationObject entityTypeTranslation(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        EntityTypeTranslation entityTypeTranslation;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityTypeTranslationForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setLanguageIsoName(languageIsoName);

            entityTypeTranslation = CDI.current().select(GetEntityTypeTranslationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityTypeTranslation == null ? null : new EntityTypeTranslationObject(entityTypeTranslation);
    }

    @GraphQLField
    @GraphQLName("entityTypeTranslations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityTypeTranslationObject> entityTypeTranslations(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName) {
        CountingPaginatedData<EntityTypeTranslationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityTypeTranslationsForm();
            var command = CDI.current().select(GetEntityTypeTranslationsCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityTypeTranslationConstants.COMPONENT_VENDOR_NAME, EntityTypeTranslationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityTypeTranslations = entities.stream()
                            .map(EntityTypeTranslationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityTypeTranslations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("application")
    static ApplicationObject application(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("id") @GraphQLID final String id) {
        Application application;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setUuid(id);

            application = CDI.current().select(GetApplicationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return application == null ? null : new ApplicationObject(application);
    }

    @GraphQLField
    @GraphQLName("applications")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ApplicationObject> applications(final DataFetchingEnvironment env) {
        CountingPaginatedData<ApplicationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationsForm();
            var command = CDI.current().select(GetApplicationsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ApplicationConstants.COMPONENT_VENDOR_NAME,
                        ApplicationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var applications = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ApplicationObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, applications);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("applicationDescription")
    static ApplicationDescriptionObject applicationDescription(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        ApplicationDescription applicationDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationDescriptionForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setLanguageIsoName(languageIsoName);

            applicationDescription = CDI.current().select(GetApplicationDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return applicationDescription == null ? null : new ApplicationDescriptionObject(applicationDescription);
    }

    @GraphQLField
    @GraphQLName("applicationDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ApplicationDescriptionObject> applicationDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<ApplicationDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationDescriptionsForm();
            var command = CDI.current().select(GetApplicationDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setApplicationName(applicationName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ApplicationDescriptionConstants.COMPONENT_VENDOR_NAME,
                        ApplicationDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var applicationDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ApplicationDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, applicationDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("applicationEditor")
    static ApplicationEditorObject applicationEditor(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("editorName") final String editorName,
            @GraphQLName("id") @GraphQLID final String id) {
        ApplicationEditor applicationEditor;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationEditorForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setEditorName(editorName);
            commandForm.setUuid(id);

            applicationEditor = CDI.current().select(GetApplicationEditorCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return applicationEditor == null ? null : new ApplicationEditorObject(applicationEditor);
    }

    @GraphQLField
    @GraphQLName("applicationEditors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ApplicationEditorObject> applicationEditors(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("editorName") final String editorName) {
        CountingPaginatedData<ApplicationEditorObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationEditorsForm();
            var command = CDI.current().select(GetApplicationEditorsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setApplicationName(applicationName);
            commandForm.setEditorName(editorName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorConstants.COMPONENT_VENDOR_NAME,
                        ApplicationEditorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var applicationEditors = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ApplicationEditorObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, applicationEditors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("applicationEditorUse")
    static ApplicationEditorUseObject applicationEditorUse(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationEditorUseName") final String applicationEditorUseName,
            @GraphQLName("id") @GraphQLID final String id) {
        ApplicationEditorUse applicationEditorUse;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationEditorUseForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationEditorUseName(applicationEditorUseName);
            commandForm.setUuid(id);

            applicationEditorUse = CDI.current().select(GetApplicationEditorUseCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return applicationEditorUse == null ? null : new ApplicationEditorUseObject(applicationEditorUse);
    }

    @GraphQLField
    @GraphQLName("applicationEditorUseDescription")
    static ApplicationEditorUseDescriptionObject applicationEditorUseDescription(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("applicationEditorUseName") @GraphQLNonNull final String applicationEditorUseName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        ApplicationEditorUseDescription applicationEditorUseDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationEditorUseDescriptionForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationEditorUseName(applicationEditorUseName);
            commandForm.setLanguageIsoName(languageIsoName);

            applicationEditorUseDescription = CDI.current().select(GetApplicationEditorUseDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return applicationEditorUseDescription == null ? null : new ApplicationEditorUseDescriptionObject(applicationEditorUseDescription);
    }

    @GraphQLField
    @GraphQLName("applicationEditorUseDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ApplicationEditorUseDescriptionObject> applicationEditorUseDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationEditorUseName") final String applicationEditorUseName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<ApplicationEditorUseDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationEditorUseDescriptionsForm();
            var command = CDI.current().select(GetApplicationEditorUseDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationEditorUseName(applicationEditorUseName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorUseDescriptionConstants.COMPONENT_VENDOR_NAME,
                        ApplicationEditorUseDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var applicationEditorUseDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ApplicationEditorUseDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, applicationEditorUseDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("applicationEditorUses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ApplicationEditorUseObject> applicationEditorUses(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("defaultEditorName") final String defaultEditorName) {
        CountingPaginatedData<ApplicationEditorUseObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationEditorUsesForm();
            var command = CDI.current().select(GetApplicationEditorUsesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setApplicationName(applicationName);
            commandForm.setDefaultEditorName(defaultEditorName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ApplicationEditorUseConstants.COMPONENT_VENDOR_NAME,
                        ApplicationEditorUseConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var applicationEditorUses = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ApplicationEditorUseObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, applicationEditorUses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("applicationView")
    static ApplicationViewObject applicationView(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationViewName") final String applicationViewName,
            @GraphQLName("id") @GraphQLID final String id) {
        ApplicationView applicationView;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationViewForm();

            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationViewName(applicationViewName);
            commandForm.setUuid(id);

            applicationView = CDI.current().select(GetApplicationViewCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return applicationView == null ? null : new ApplicationViewObject(applicationView);
    }

    @GraphQLField
    @GraphQLName("applicationViews")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ApplicationViewObject> applicationViews(final DataFetchingEnvironment env,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName) {
        CountingPaginatedData<ApplicationViewObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetApplicationViewsForm();
            var command = CDI.current().select(GetApplicationViewsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setApplicationName(applicationName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ApplicationViewConstants.COMPONENT_VENDOR_NAME,
                        ApplicationViewConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var applicationViews = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ApplicationViewObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, applicationViews);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("editor")
    static EditorObject editor(final DataFetchingEnvironment env,
            @GraphQLName("editorName") final String editorName,
            @GraphQLName("id") @GraphQLID final String id) {
        Editor editor;

        try {
            var commandForm = CoreUtil.getHome().getGetEditorForm();

            commandForm.setEditorName(editorName);
            commandForm.setUuid(id);

            editor = CDI.current().select(GetEditorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return editor == null ? null : new EditorObject(editor);
    }

    @GraphQLField
    @GraphQLName("editors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EditorObject> editors(final DataFetchingEnvironment env) {
        CountingPaginatedData<EditorObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEditorsForm();
            var command = CDI.current().select(GetEditorsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EditorConstants.COMPONENT_VENDOR_NAME,
                        EditorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var editors = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(EditorObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, editors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("editorDescription")
    static EditorDescriptionObject editorDescription(final DataFetchingEnvironment env,
            @GraphQLName("editorName") @GraphQLNonNull final String editorName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        EditorDescription editorDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetEditorDescriptionForm();

            commandForm.setEditorName(editorName);
            commandForm.setLanguageIsoName(languageIsoName);

            editorDescription = CDI.current().select(GetEditorDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return editorDescription == null ? null : new EditorDescriptionObject(editorDescription);
    }

    @GraphQLField
    @GraphQLName("editorDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EditorDescriptionObject> editorDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("editorName") final String editorName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<EditorDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEditorDescriptionsForm();
            var command = CDI.current().select(GetEditorDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setEditorName(editorName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EditorDescriptionConstants.COMPONENT_VENDOR_NAME,
                        EditorDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var editorDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(EditorDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, editorDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("protocol")
    static ProtocolObject protocol(final DataFetchingEnvironment env,
            @GraphQLName("protocolName") final String protocolName,
            @GraphQLName("id") @GraphQLID final String id) {
        Protocol protocol;

        try {
            var commandForm = CoreUtil.getHome().getGetProtocolForm();

            commandForm.setProtocolName(protocolName);
            commandForm.setUuid(id);

            protocol = CDI.current().select(GetProtocolCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return protocol == null ? null : new ProtocolObject(protocol);
    }

    @GraphQLField
    @GraphQLName("protocols")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ProtocolObject> protocols(final DataFetchingEnvironment env) {
        CountingPaginatedData<ProtocolObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetProtocolsForm();
            var command = CDI.current().select(GetProtocolsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ProtocolConstants.COMPONENT_VENDOR_NAME,
                        ProtocolConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var protocols = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ProtocolObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, protocols);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("protocolDescription")
    static ProtocolDescriptionObject protocolDescription(final DataFetchingEnvironment env,
            @GraphQLName("protocolName") @GraphQLNonNull final String protocolName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        ProtocolDescription protocolDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetProtocolDescriptionForm();

            commandForm.setProtocolName(protocolName);
            commandForm.setLanguageIsoName(languageIsoName);

            protocolDescription = CDI.current().select(GetProtocolDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return protocolDescription == null ? null : new ProtocolDescriptionObject(protocolDescription);
    }

    @GraphQLField
    @GraphQLName("protocolDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ProtocolDescriptionObject> protocolDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("protocolName") final String protocolName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<ProtocolDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetProtocolDescriptionsForm();
            var command = CDI.current().select(GetProtocolDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setProtocolName(protocolName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ProtocolDescriptionConstants.COMPONENT_VENDOR_NAME,
                        ProtocolDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var protocolDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ProtocolDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, protocolDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("service")
    static ServiceObject service(final DataFetchingEnvironment env,
            @GraphQLName("serviceName") final String serviceName,
            @GraphQLName("id") @GraphQLID final String id) {
        Service service;

        try {
            var commandForm = CoreUtil.getHome().getGetServiceForm();

            commandForm.setServiceName(serviceName);
            commandForm.setUuid(id);

            service = CDI.current().select(GetServiceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return service == null ? null : new ServiceObject(service);
    }

    @GraphQLField
    @GraphQLName("services")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ServiceObject> services(final DataFetchingEnvironment env,
            @GraphQLName("protocolName") final String protocolName) {
        CountingPaginatedData<ServiceObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetServicesForm();
            commandForm.setProtocolName(protocolName);
            var command = CDI.current().select(GetServicesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ServiceConstants.COMPONENT_VENDOR_NAME,
                        ServiceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var services = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ServiceObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, services);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("serviceDescription")
    static ServiceDescriptionObject serviceDescription(final DataFetchingEnvironment env,
            @GraphQLName("serviceName") @GraphQLNonNull final String serviceName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        ServiceDescription serviceDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetServiceDescriptionForm();

            commandForm.setServiceName(serviceName);
            commandForm.setLanguageIsoName(languageIsoName);

            serviceDescription = CDI.current().select(GetServiceDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return serviceDescription == null ? null : new ServiceDescriptionObject(serviceDescription);
    }

    @GraphQLField
    @GraphQLName("serviceDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ServiceDescriptionObject> serviceDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("serviceName") final String serviceName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<ServiceDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetServiceDescriptionsForm();
            var command = CDI.current().select(GetServiceDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setServiceName(serviceName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ServiceDescriptionConstants.COMPONENT_VENDOR_NAME,
                        ServiceDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var serviceDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ServiceDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, serviceDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("serverService")
    static ServerServiceObject serverService(final DataFetchingEnvironment env,
            @GraphQLName("serverName") @GraphQLNonNull final String serverName,
            @GraphQLName("serviceName") @GraphQLNonNull final String serviceName) {
        ServerService serverService;

        try {
            var commandForm = CoreUtil.getHome().getGetServerServiceForm();

            commandForm.setServerName(serverName);
            commandForm.setServiceName(serviceName);

            serverService = CDI.current().select(GetServerServiceCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch(NamingException ex) {
            throw new RuntimeException(ex);
        }

        return serverService == null ? null : new ServerServiceObject(serverService);
    }

    @GraphQLField
    @GraphQLName("serverServices")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ServerServiceObject> serverServices(final DataFetchingEnvironment env,
            @GraphQLName("serverName") final String serverName,
            @GraphQLName("serviceName") final String serviceName) {
        CountingPaginatedData<ServerServiceObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetServerServicesForm();
            var command = CDI.current().select(GetServerServicesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setServerName(serverName);
            commandForm.setServiceName(serviceName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null || totalEntities == 0) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ServerServiceConstants.COMPONENT_VENDOR_NAME,
                        ServerServiceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var serverServices = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ServerServiceObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, serverServices);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("server")
    static ServerObject server(final DataFetchingEnvironment env,
            @GraphQLName("serverName") final String serverName,
            @GraphQLName("id") @GraphQLID final String id) {
        Server server;

        try {
            var commandForm = CoreUtil.getHome().getGetServerForm();

            commandForm.setServerName(serverName);
            commandForm.setUuid(id);

            server = CDI.current().select(GetServerCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return server == null ? null : new ServerObject(server);
    }

    @GraphQLField
    @GraphQLName("servers")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ServerObject> servers(final DataFetchingEnvironment env) {
        CountingPaginatedData<ServerObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetServersForm();
            var command = CDI.current().select(GetServersCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ServerConstants.COMPONENT_VENDOR_NAME,
                        ServerConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var servers = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ServerObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, servers);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("serverDescription")
    static ServerDescriptionObject serverDescription(final DataFetchingEnvironment env,
            @GraphQLName("serverName") @GraphQLNonNull final String serverName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        ServerDescription serverDescription;

        try {
            var commandForm = CoreUtil.getHome().getGetServerDescriptionForm();

            commandForm.setServerName(serverName);
            commandForm.setLanguageIsoName(languageIsoName);

            serverDescription = CDI.current().select(GetServerDescriptionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return serverDescription == null ? null : new ServerDescriptionObject(serverDescription);
    }

    @GraphQLField
    @GraphQLName("serverDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ServerDescriptionObject> serverDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("serverName") final String serverName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<ServerDescriptionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetServerDescriptionsForm();
            var command = CDI.current().select(GetServerDescriptionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setServerName(serverName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ServerDescriptionConstants.COMPONENT_VENDOR_NAME,
                        ServerDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var serverDescriptions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ServerDescriptionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, serverDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("component")
    static ComponentObject component(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("componentName") final String componentName,
            @GraphQLName("id") @GraphQLID final String id) {
        Component component;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setComponentName(componentName);
            commandForm.setUuid(id);

            component = CDI.current().select(GetComponentCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return component == null ? null : new ComponentObject(component);
    }

    @GraphQLField
    @GraphQLName("components")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ComponentObject> components(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName) {
        CountingPaginatedData<ComponentObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentsForm();
            var command = CDI.current().select(GetComponentsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setComponentVendorName(componentVendorName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ComponentConstants.COMPONENT_VENDOR_NAME,
                        ComponentConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var components = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ComponentObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, components);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("componentStage")
    static ComponentStageObject componentStage(final DataFetchingEnvironment env,
            @GraphQLName("componentStageName") final String componentStageName,
            @GraphQLName("id") @GraphQLID final String id) {
        ComponentStage componentStage;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentStageForm();

            commandForm.setComponentStageName(componentStageName);
            commandForm.setUuid(id);

            componentStage = CDI.current().select(GetComponentStageCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return componentStage == null ? null : new ComponentStageObject(componentStage);
    }

    @GraphQLField
    @GraphQLName("componentStages")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ComponentStageObject> componentStages(final DataFetchingEnvironment env) {
        CountingPaginatedData<ComponentStageObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentStagesForm();
            var command = CDI.current().select(GetComponentStagesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ComponentStageConstants.COMPONENT_VENDOR_NAME,
                        ComponentStageConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var componentStages = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ComponentStageObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, componentStages);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("componentVersion")
    static ComponentVersionObject componentVersion(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("componentName") @GraphQLNonNull final String componentName) {
        ComponentVersion componentVersion;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentVersionForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setComponentName(componentName);

            componentVersion = CDI.current().select(GetComponentVersionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return componentVersion == null ? null : new ComponentVersionObject(componentVersion);
    }

    @GraphQLField
    @GraphQLName("componentVersions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ComponentVersionObject> componentVersions(final DataFetchingEnvironment env,
            @GraphQLName("componentStageName") final String componentStageName) {
        CountingPaginatedData<ComponentVersionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentVersionsForm();
            var command = CDI.current().select(GetComponentVersionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setComponentStageName(componentStageName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ComponentVersionConstants.COMPONENT_VENDOR_NAME,
                        ComponentVersionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var componentVersions = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ComponentVersionObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, componentVersions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("componentVendor")
    static ComponentVendorObject componentVendor(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("id") @GraphQLID final String id) {
        ComponentVendor componentVendor;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentVendorForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setUuid(id);

            componentVendor = CDI.current().select(GetComponentVendorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return componentVendor == null ? null : new ComponentVendorObject(componentVendor);
    }

    @GraphQLField
    @GraphQLName("componentVendors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ComponentVendorObject> componentVendors(final DataFetchingEnvironment env) {
        CountingPaginatedData<ComponentVendorObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetComponentVendorsForm();
            var command = CDI.current().select(GetComponentVendorsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ComponentVendorConstants.COMPONENT_VENDOR_NAME, ComponentVendorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var componentVendors = entities.stream()
                            .map(ComponentVendorObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, componentVendors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryCondition")
    static InventoryConditionObject inventoryCondition(final DataFetchingEnvironment env,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryCondition inventoryCondition;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryConditionForm();

            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUuid(id);

            inventoryCondition = CDI.current().select(GetInventoryConditionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryCondition == null ? null : new InventoryConditionObject(inventoryCondition);
    }

    @GraphQLField
    @GraphQLName("inventoryConditions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryConditionObject> inventoryConditions(final DataFetchingEnvironment env) {
        CountingPaginatedData<InventoryConditionObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryConditionsForm();
            var command = CDI.current().select(GetInventoryConditionsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryConditionConstants.COMPONENT_VENDOR_NAME, InventoryConditionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryConditions = entities.stream()
                            .map(InventoryConditionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryConditions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("allocationPriority")
    static AllocationPriorityObject allocationPriority(final DataFetchingEnvironment env,
            @GraphQLName("allocationPriorityName") final String allocationPriorityName,
            @GraphQLName("id") @GraphQLID final String id) {
        AllocationPriority allocationPriority;

        try {
            var commandForm = InventoryUtil.getHome().getGetAllocationPriorityForm();

            commandForm.setAllocationPriorityName(allocationPriorityName);
            commandForm.setUuid(id);

            allocationPriority = CDI.current().select(GetAllocationPriorityCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return allocationPriority == null ? null : new AllocationPriorityObject(allocationPriority);
    }

    @GraphQLField
    @GraphQLName("allocationPriorities")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<AllocationPriorityObject> allocationPriorities(final DataFetchingEnvironment env) {
        CountingPaginatedData<AllocationPriorityObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetAllocationPrioritiesForm();
            var command = CDI.current().select(GetAllocationPrioritiesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, AllocationPriorityConstants.COMPONENT_VENDOR_NAME, AllocationPriorityConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var allocationPriorities = entities.stream()
                            .map(AllocationPriorityObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, allocationPriorities);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionType")
    static InventoryTransactionTypeObject inventoryTransactionType(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryTransactionType inventoryTransactionType;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionTypeForm();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setUuid(id);

            inventoryTransactionType = CDI.current().select(GetInventoryTransactionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryTransactionType == null ? null : new InventoryTransactionTypeObject(inventoryTransactionType);
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryTransactionTypeObject> inventoryTransactionTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<InventoryTransactionTypeObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionTypesForm();
            var command = CDI.current().select(GetInventoryTransactionTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryTransactionTypeConstants.COMPONENT_VENDOR_NAME, InventoryTransactionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryTransactionTypes = entities.stream()
                            .map(InventoryTransactionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryTransactionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionTimeType")
    static InventoryTransactionTimeTypeObject inventoryTransactionTimeType(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("inventoryTransactionTimeTypeName") final String inventoryTransactionTimeTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryTransactionTimeType inventoryTransactionTimeType;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionTimeTypeForm();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryTransactionTimeTypeName(inventoryTransactionTimeTypeName);
            commandForm.setUuid(id);

            inventoryTransactionTimeType = 
                    CDI.current().select(GetInventoryTransactionTimeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryTransactionTimeType == null ? null : new InventoryTransactionTimeTypeObject(inventoryTransactionTimeType);
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionTimeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryTransactionTimeTypeObject> inventoryTransactionTimeTypes(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") @GraphQLNonNull final String inventoryTransactionTypeName) {
        CountingPaginatedData<InventoryTransactionTimeTypeObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionTimeTypesForm();
            var command = CDI.current().select(GetInventoryTransactionTimeTypesCommand.class).get();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryTransactionTimeTypeConstants.COMPONENT_VENDOR_NAME,
                        InventoryTransactionTimeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryTransactionTimeTypes = entities.stream()
                            .map(InventoryTransactionTimeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryTransactionTimeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryDisposition")
    static InventoryDispositionObject inventoryDisposition(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("inventoryDispositionName") final String inventoryDispositionName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryDisposition inventoryDisposition;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryDispositionForm();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryDispositionName(inventoryDispositionName);
            commandForm.setUuid(id);

            inventoryDisposition = 
                    CDI.current().select(GetInventoryDispositionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryDisposition == null ? null : new InventoryDispositionObject(inventoryDisposition);
    }

    @GraphQLField
    @GraphQLName("inventoryDispositions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryDispositionObject> inventoryDispositions(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") @GraphQLNonNull final String inventoryTransactionTypeName) {
        CountingPaginatedData<InventoryDispositionObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryDispositionsForm();
            var command = CDI.current().select(GetInventoryDispositionsCommand.class).get();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryDispositionConstants.COMPONENT_VENDOR_NAME,
                        InventoryDispositionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryDispositions = entities.stream()
                            .map(InventoryDispositionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryDispositions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryDispositionAdjustment")
    static InventoryDispositionAdjustmentObject inventoryDispositionAdjustment(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("inventoryDispositionName") final String inventoryDispositionName,
            @GraphQLName("inventoryDispositionAdjustmentName") final String inventoryDispositionAdjustmentName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryDispositionAdjustment inventoryDispositionAdjustment;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryDispositionAdjustmentForm();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryDispositionName(inventoryDispositionName);
            commandForm.setInventoryDispositionAdjustmentName(inventoryDispositionAdjustmentName);
            commandForm.setUuid(id);

            inventoryDispositionAdjustment =
                    CDI.current().select(GetInventoryDispositionAdjustmentCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryDispositionAdjustment == null ? null : new InventoryDispositionAdjustmentObject(inventoryDispositionAdjustment);
    }

    @GraphQLField
    @GraphQLName("inventoryDispositionAdjustments")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryDispositionAdjustmentObject> inventoryDispositionAdjustments(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") @GraphQLNonNull final String inventoryTransactionTypeName,
            @GraphQLName("inventoryDispositionName") @GraphQLNonNull final String inventoryDispositionName) {
        CountingPaginatedData<InventoryDispositionAdjustmentObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryDispositionAdjustmentsForm();
            var command = CDI.current().select(GetInventoryDispositionAdjustmentsCommand.class).get();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryDispositionName(inventoryDispositionName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryDispositionAdjustmentConstants.COMPONENT_VENDOR_NAME,
                        InventoryDispositionAdjustmentConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryDispositionAdjustments = entities.stream()
                            .map(InventoryDispositionAdjustmentObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryDispositionAdjustments);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionReason")
    static InventoryTransactionReasonObject inventoryTransactionReason(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("inventoryTransactionReasonName") final String inventoryTransactionReasonName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryTransactionReason inventoryTransactionReason;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionReasonForm();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryTransactionReasonName(inventoryTransactionReasonName);
            commandForm.setUuid(id);

            inventoryTransactionReason = 
                    CDI.current().select(GetInventoryTransactionReasonCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryTransactionReason == null ? null : new InventoryTransactionReasonObject(inventoryTransactionReason);
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionReasons")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryTransactionReasonObject> inventoryTransactionReasons(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") @GraphQLNonNull final String inventoryTransactionTypeName) {
        CountingPaginatedData<InventoryTransactionReasonObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionReasonsForm();
            var command = CDI.current().select(GetInventoryTransactionReasonsCommand.class).get();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryTransactionReasonConstants.COMPONENT_VENDOR_NAME,
                        InventoryTransactionReasonConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryTransactionReasons = entities.stream()
                            .map(InventoryTransactionReasonObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryTransactionReasons);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionRoleType")
    static InventoryTransactionRoleTypeObject inventoryTransactionRoleType(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("inventoryTransactionRoleTypeName") final String inventoryTransactionRoleTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryTransactionRoleType inventoryTransactionRoleType;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionRoleTypeForm();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryTransactionRoleTypeName(inventoryTransactionRoleTypeName);
            commandForm.setUuid(id);

            inventoryTransactionRoleType = 
                    CDI.current().select(GetInventoryTransactionRoleTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryTransactionRoleType == null ? null : new InventoryTransactionRoleTypeObject(inventoryTransactionRoleType);
    }

    @GraphQLField
    @GraphQLName("inventoryTransactionRoleTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryTransactionRoleTypeObject> inventoryTransactionRoleTypes(final DataFetchingEnvironment env,
            @GraphQLName("inventoryTransactionTypeName") @GraphQLNonNull final String inventoryTransactionTypeName) {
        CountingPaginatedData<InventoryTransactionRoleTypeObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryTransactionRoleTypesForm();
            var command = CDI.current().select(GetInventoryTransactionRoleTypesCommand.class).get();

            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryTransactionRoleTypeConstants.COMPONENT_VENDOR_NAME,
                        InventoryTransactionRoleTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryTransactionRoleTypes = entities.stream()
                            .map(InventoryTransactionRoleTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryTransactionRoleTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryAdjustmentType")
    static InventoryAdjustmentTypeObject inventoryAdjustmentType(final DataFetchingEnvironment env,
            @GraphQLName("inventoryAdjustmentTypeName") final String inventoryAdjustmentTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryAdjustmentType inventoryAdjustmentType;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryAdjustmentTypeForm();

            commandForm.setInventoryAdjustmentTypeName(inventoryAdjustmentTypeName);
            commandForm.setUuid(id);

            inventoryAdjustmentType = CDI.current().select(GetInventoryAdjustmentTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryAdjustmentType == null ? null : new InventoryAdjustmentTypeObject(inventoryAdjustmentType);
    }

    @GraphQLField
    @GraphQLName("inventoryAdjustmentTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryAdjustmentTypeObject> inventoryAdjustmentTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<InventoryAdjustmentTypeObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryAdjustmentTypesForm();
            var command = CDI.current().select(GetInventoryAdjustmentTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryAdjustmentTypeConstants.COMPONENT_VENDOR_NAME, InventoryAdjustmentTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryAdjustmentTypes = entities.stream()
                            .map(InventoryAdjustmentTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryAdjustmentTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryCostingMethod")
    static InventoryCostingMethodObject inventoryCostingMethod(final DataFetchingEnvironment env,
            @GraphQLName("inventoryCostingMethodName") final String inventoryCostingMethodName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryCostingMethod inventoryCostingMethod;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryCostingMethodForm();

            commandForm.setInventoryCostingMethodName(inventoryCostingMethodName);
            commandForm.setUuid(id);

            inventoryCostingMethod = CDI.current().select(GetInventoryCostingMethodCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryCostingMethod == null ? null : new InventoryCostingMethodObject(inventoryCostingMethod);
    }

    @GraphQLField
    @GraphQLName("inventoryCostingMethods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryCostingMethodObject> inventoryCostingMethods(final DataFetchingEnvironment env) {
        CountingPaginatedData<InventoryCostingMethodObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryCostingMethodsForm();
            var command = CDI.current().select(GetInventoryCostingMethodsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryCostingMethodConstants.COMPONENT_VENDOR_NAME, InventoryCostingMethodConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryCostingMethods = entities.stream()
                            .map(InventoryCostingMethodObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryCostingMethods);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyInventoryCostingMethod")
    static PartyInventoryCostingMethodObject partyInventoryCostingMethod(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyInventoryCostingMethod partyInventoryCostingMethod;

        try {
            var commandForm = InventoryUtil.getHome().getGetPartyInventoryCostingMethodForm();

            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            partyInventoryCostingMethod = CDI.current().select(GetPartyInventoryCostingMethodCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyInventoryCostingMethod == null ? null
                : new PartyInventoryCostingMethodObject(partyInventoryCostingMethod);
    }

    @GraphQLField
    @GraphQLName("partyInventoryCostingMethods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyInventoryCostingMethodObject> partyInventoryCostingMethods(
            final DataFetchingEnvironment env,
            @GraphQLName("inventoryCostingMethodName") final String inventoryCostingMethodName,
            @GraphQLName("id") @GraphQLID final String id) {
        CountingPaginatedData<PartyInventoryCostingMethodObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetPartyInventoryCostingMethodsForm();
            var command = CDI.current().select(GetPartyInventoryCostingMethodsCommand.class).get();

            commandForm.setInventoryCostingMethodName(inventoryCostingMethodName);
            commandForm.setUuid(id);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env,
                        PartyInventoryCostingMethodConstants.COMPONENT_VENDOR_NAME,
                        PartyInventoryCostingMethodConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var partyInventoryCostingMethods = entities.stream()
                            .map(PartyInventoryCostingMethodObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyInventoryCostingMethods);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryBucketType")
    static InventoryBucketTypeObject inventoryBucketType(final DataFetchingEnvironment env,
            @GraphQLName("inventoryBucketTypeName") final String inventoryBucketTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryBucketType inventoryBucketType;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryBucketTypeForm();

            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);
            commandForm.setUuid(id);

            inventoryBucketType = CDI.current().select(GetInventoryBucketTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryBucketType == null ? null : new InventoryBucketTypeObject(inventoryBucketType);
    }

    @GraphQLField
    @GraphQLName("inventoryBucketTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryBucketTypeObject> inventoryBucketTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<InventoryBucketTypeObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryBucketTypesForm();
            var command = CDI.current().select(GetInventoryBucketTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryBucketTypeConstants.COMPONENT_VENDOR_NAME, InventoryBucketTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryBucketTypes = entities.stream()
                            .map(InventoryBucketTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryBucketTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyBucket")
    static PartyBucketObject partyBucket(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("unitOfMeasureTypeName") @GraphQLNonNull final String unitOfMeasureTypeName,
            @GraphQLName("inventoryConditionName") @GraphQLNonNull final String inventoryConditionName,
            @GraphQLName("inventoryBucketTypeName") @GraphQLNonNull final String inventoryBucketTypeName) {
        PartyBucket partyBucket;

        try {
            var commandForm = InventoryUtil.getHome().getGetPartyBucketForm();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setWarehouseName(warehouseName);
            commandForm.setItemName(itemName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);

            partyBucket = CDI.current().select(GetPartyBucketCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyBucket == null ? null : new PartyBucketObject(partyBucket);
    }

    @GraphQLField
    @GraphQLName("partyBuckets")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyBucketObject> partyBuckets(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("unitOfMeasureKindName") final String unitOfMeasureKindName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("inventoryBucketTypeName") final String inventoryBucketTypeName) {
        CountingPaginatedData<PartyBucketObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetPartyBucketsForm();
            var command = CDI.current().select(GetPartyBucketsCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setWarehouseName(warehouseName);
            commandForm.setItemName(itemName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyBucketConstants.COMPONENT_VENDOR_NAME,
                        PartyBucketConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var partyBuckets = entities.stream()
                            .map(PartyBucketObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyBuckets);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryCostingPool")
    static InventoryCostingPoolObject inventoryCostingPool(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryCostingPool inventoryCostingPool;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryCostingPoolForm();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUuid(id);

            inventoryCostingPool = CDI.current().select(GetInventoryCostingPoolCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryCostingPool == null ? null : new InventoryCostingPoolObject(inventoryCostingPool);
    }

    @GraphQLField
    @GraphQLName("inventoryCostingPools")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryCostingPoolObject> inventoryCostingPools(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName) {
        CountingPaginatedData<InventoryCostingPoolObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryCostingPoolsForm();
            var command = CDI.current().select(GetInventoryCostingPoolsCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryCostingPoolConstants.COMPONENT_VENDOR_NAME,
                        InventoryCostingPoolConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var inventoryCostingPools = entities.stream()
                            .map(InventoryCostingPoolObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryCostingPools);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryLayer")
    static InventoryLayerObject inventoryLayer(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("inventoryLayerSequence") final String inventoryLayerSequence,
            @GraphQLName("id") @GraphQLID final String id) {
        InventoryLayer inventoryLayer;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLayerForm();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setInventoryLayerSequence(inventoryLayerSequence);
            commandForm.setUuid(id);

            inventoryLayer = CDI.current().select(GetInventoryLayerCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryLayer == null ? null : new InventoryLayerObject(inventoryLayer);
    }

    @GraphQLField
    @GraphQLName("inventoryLayers")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryLayerObject> inventoryLayers(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("inventoryTransactionTypeName") final String inventoryTransactionTypeName,
            @GraphQLName("inventoryTransactionName") final String inventoryTransactionName,
            @GraphQLName("inventoryTransactionLineSequence") final String inventoryTransactionLineSequence) {
        CountingPaginatedData<InventoryLayerObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLayersForm();
            var command = CDI.current().select(GetInventoryLayersCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setInventoryTransactionTypeName(inventoryTransactionTypeName);
            commandForm.setInventoryTransactionName(inventoryTransactionName);
            commandForm.setInventoryTransactionLineSequence(inventoryTransactionLineSequence);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryLayerConstants.COMPONENT_VENDOR_NAME,
                        InventoryLayerConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var inventoryLayers = entities.stream()
                            .map(InventoryLayerObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryLayers);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("lot")
    static LotObject lot(final DataFetchingEnvironment env,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("lotIdentifier") final String lotIdentifier,
            @GraphQLName("id") @GraphQLID final String id) {
        Lot lot;

        try {
            var commandForm = InventoryUtil.getHome().getGetLotForm();

            commandForm.setItemName(itemName);
            commandForm.setLotIdentifier(lotIdentifier);
            commandForm.setUuid(id);

            lot = CDI.current().select(GetLotCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return lot == null ? null : new LotObject(lot);
    }

    @GraphQLField
    @GraphQLName("lots")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LotObject> lots(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName) {
        CountingPaginatedData<LotObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetLotsForm();
            var command = CDI.current().select(GetLotsCommand.class).get();

            commandForm.setItemName(itemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LotConstants.COMPONENT_VENDOR_NAME, LotConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var lots = entities.stream()
                            .map(LotObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, lots);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentPageLayout")
    static ContentPageLayoutObject contentPageLayout(final DataFetchingEnvironment env,
            @GraphQLName("contentPageLayoutName") final String contentPageLayoutName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContentPageLayout contentPageLayout;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageLayoutForm();

            commandForm.setContentPageLayoutName(contentPageLayoutName);
            commandForm.setUuid(id);

            contentPageLayout = CDI.current().select(GetContentPageLayoutCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentPageLayout == null ? null : new ContentPageLayoutObject(contentPageLayout);
    }

    @GraphQLField
    @GraphQLName("contentPageLayouts")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentPageLayoutObject> contentPageLayouts(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContentPageLayoutObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageLayoutsForm();
            var command = CDI.current().select(GetContentPageLayoutsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentPageLayoutConstants.COMPONENT_VENDOR_NAME, ContentPageLayoutConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentPageLayouts = entities.stream()
                            .map(ContentPageLayoutObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentPageLayouts);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentPageLayoutArea")
    static ContentPageLayoutAreaObject contentPageLayoutArea(final DataFetchingEnvironment env,
            @GraphQLName("contentCollectionName") @GraphQLNonNull final String contentCollectionName,
            @GraphQLName("contentSectionName") @GraphQLNonNull final String contentSectionName,
            @GraphQLName("contentPageName") @GraphQLNonNull final String contentPageName,
            @GraphQLName("sortOrder") @GraphQLNonNull final String sortOrder) {
        ContentPageLayoutArea contentPageLayoutArea;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageLayoutAreaForm();

            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setContentPageName(contentPageName);
            commandForm.setSortOrder(sortOrder);

            contentPageLayoutArea = CDI.current().select(GetContentPageLayoutAreaCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentPageLayoutArea == null ? null : new ContentPageLayoutAreaObject(contentPageLayoutArea);
    }

    @GraphQLField
    @GraphQLName("contentPageLayoutAreas")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentPageLayoutAreaObject> contentPageLayoutAreas(final DataFetchingEnvironment env,
            @GraphQLName("contentCollectionName") @GraphQLNonNull final String contentCollectionName,
            @GraphQLName("contentSectionName") @GraphQLNonNull final String contentSectionName,
            @GraphQLName("contentPageName") @GraphQLNonNull final String contentPageName) {
        CountingPaginatedData<ContentPageLayoutAreaObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageLayoutAreasForm();
            var command = CDI.current().select(GetContentPageLayoutAreasCommand.class).get();


            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setContentPageName(contentPageName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentPageLayoutAreaConstants.COMPONENT_VENDOR_NAME, ContentPageLayoutAreaConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentPageLayoutAreas = entities.stream()
                            .map(ContentPageLayoutAreaObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentPageLayoutAreas);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentPageAreaType")
    static ContentPageAreaTypeObject contentPageAreaType(final DataFetchingEnvironment env,
            @GraphQLName("contentPageAreaTypeName") final String contentPageAreaTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContentPageAreaType contentPageAreaType;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageAreaTypeForm();

            commandForm.setContentPageAreaTypeName(contentPageAreaTypeName);
            commandForm.setUuid(id);

            contentPageAreaType = CDI.current().select(GetContentPageAreaTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentPageAreaType == null ? null : new ContentPageAreaTypeObject(contentPageAreaType);
    }

    @GraphQLField
    @GraphQLName("contentPageAreaTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentPageAreaTypeObject> contentPageAreaTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContentPageAreaTypeObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageAreaTypesForm();
            var command = CDI.current().select(GetContentPageAreaTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentPageAreaTypeConstants.COMPONENT_VENDOR_NAME, ContentPageAreaTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentPageAreaTypes = entities.stream()
                            .map(ContentPageAreaTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentPageAreaTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentWebAddress")
    static ContentWebAddressObject contentWebAddress(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") @GraphQLNonNull final String contentWebAddressName) {
        ContentWebAddress contentWebAddress;

        try {
            var commandForm = ContentUtil.getHome().getGetContentWebAddressForm();

            commandForm.setContentWebAddressName(contentWebAddressName);

            contentWebAddress = CDI.current().select(GetContentWebAddressCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentWebAddress == null ? null : new ContentWebAddressObject(contentWebAddress);
    }

    @GraphQLField
    @GraphQLName("contentWebAddresses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentWebAddressObject> contentWebAddresses(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContentWebAddressObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentWebAddressesForm();
            var command = CDI.current().select(GetContentWebAddressesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentWebAddressConstants.COMPONENT_VENDOR_NAME, ContentWebAddressConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentWebAddresses = entities.stream()
                            .map(ContentWebAddressObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentWebAddresses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentWebAddressServer")
    static ContentWebAddressServerObject contentWebAddressServer(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") @GraphQLNonNull final String contentWebAddressName,
            @GraphQLName("serverName") @GraphQLNonNull final String serverName) {
        ContentWebAddressServer contentWebAddressServer;

        try {
            var commandForm = ContentUtil.getHome().getGetContentWebAddressServerForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setServerName(serverName);

            contentWebAddressServer = CDI.current().select(GetContentWebAddressServerCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch(NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentWebAddressServer == null ? null : new ContentWebAddressServerObject(contentWebAddressServer);
    }

    @GraphQLField
    @GraphQLName("contentWebAddressServers")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentWebAddressServerObject> contentWebAddressServers(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("serverName") final String serverName) {
        CountingPaginatedData<ContentWebAddressServerObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentWebAddressServersForm();
            var command = CDI.current().select(GetContentWebAddressServersCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setServerName(serverName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null || totalEntities == 0) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentWebAddressServerConstants.COMPONENT_VENDOR_NAME,
                        ContentWebAddressServerConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var contentWebAddressServers = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(ContentWebAddressServerObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, contentWebAddressServers);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentWebAddressCorsPolicy")
    static ContentWebAddressCorsPolicyObject contentWebAddressCorsPolicy(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") @GraphQLNonNull final String contentWebAddressName,
            @GraphQLName("serviceName") @GraphQLNonNull final String serviceName) {
        ContentWebAddressCorsPolicy contentWebAddressCorsPolicy;

        try {
            var commandForm = ContentUtil.getHome().getGetContentWebAddressCorsPolicyForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setServiceName(serviceName);

            contentWebAddressCorsPolicy = CDI.current().select(GetContentWebAddressCorsPolicyCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch(NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentWebAddressCorsPolicy == null ? null : new ContentWebAddressCorsPolicyObject(contentWebAddressCorsPolicy);
    }

    @GraphQLField
    @GraphQLName("contentWebAddressCorsPolicies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentWebAddressCorsPolicyObject> contentWebAddressCorsPolicies(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") @GraphQLNonNull final String contentWebAddressName) {
        CountingPaginatedData<ContentWebAddressCorsPolicyObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentWebAddressCorsPoliciesForm();
            var command = CDI.current().select(GetContentWebAddressCorsPoliciesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setContentWebAddressName(contentWebAddressName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null || totalEntities == 0) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentWebAddressCorsPolicyConstants.COMPONENT_VENDOR_NAME,
                        ContentWebAddressCorsPolicyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(userVisitPK, commandForm);

                    var contentWebAddressCorsPolicies = entities.stream()
                            .map(ContentWebAddressCorsPolicyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentWebAddressCorsPolicies);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentCollection")
    static ContentCollectionObject contentCollection(final DataFetchingEnvironment env,
            @GraphQLName("contentCollectionName") final String contentCollectionName) {
        ContentCollection contentCollection;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCollectionForm();

            commandForm.setContentCollectionName(contentCollectionName);

            contentCollection = CDI.current().select(GetContentCollectionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCollection == null ? null : new ContentCollectionObject(contentCollection);
    }

    @GraphQLField
    @GraphQLName("contentCollections")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentCollectionObject> contentCollections(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContentCollectionObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCollectionsForm();
            var command = CDI.current().select(GetContentCollectionsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentCollectionConstants.COMPONENT_VENDOR_NAME, ContentCollectionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentCollections = entities.stream()
                            .map(ContentCollectionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentCollections);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }
    
    @GraphQLField
    @GraphQLName("contentSection")
    static ContentSectionObject contentSection(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentSectionName") final String contentSectionName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        ContentSection contentSection;

        try {
            var commandForm = ContentUtil.getHome().getGetContentSectionForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            contentSection = CDI.current().select(GetContentSectionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentSection == null ? null : new ContentSectionObject(contentSection);
    }

    @GraphQLField
    @GraphQLName("contentSections")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentSectionObject> contentSections(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("parentContentSectionName") final String parentContentSectionName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        CountingPaginatedData<ContentSectionObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentSectionsForm();
            var command = CDI.current().select(GetContentSectionsCommand.class).get();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setParentContentSectionName(parentContentSectionName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentSectionConstants.COMPONENT_VENDOR_NAME, ContentSectionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentSections = entities.stream()
                            .map(ContentSectionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentSections);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentPage")
    static ContentPageObject contentPage(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentSectionName") final String contentSectionName,
            @GraphQLName("contentPageName") final String contentPageName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        ContentPage contentPage;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setContentPageName(contentPageName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            contentPage = CDI.current().select(GetContentPageCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentPage == null ? null : new ContentPageObject(contentPage);
    }

    @GraphQLField
    @GraphQLName("contentPages")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentPageObject> contentPages(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentSectionName") final String contentSectionName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        CountingPaginatedData<ContentPageObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPagesForm();
            var command = CDI.current().select(GetContentPagesCommand.class).get();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentPageConstants.COMPONENT_VENDOR_NAME, ContentPageConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentPages = entities.stream()
                            .map(ContentPageObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentPages);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentPageArea")
    static ContentPageAreaObject contentPageArea(final DataFetchingEnvironment env,
            @GraphQLName("contentCollectionName") @GraphQLNonNull final String contentCollectionName,
            @GraphQLName("contentSectionName") @GraphQLNonNull final String contentSectionName,
            @GraphQLName("contentPageName") @GraphQLNonNull final String contentPageName,
            @GraphQLName("sortOrder") @GraphQLNonNull final String sortOrder,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        ContentPageArea contentPageArea;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageAreaForm();

            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setContentPageName(contentPageName);
            commandForm.setSortOrder(sortOrder);
            commandForm.setLanguageIsoName(languageIsoName);

            contentPageArea = CDI.current().select(GetContentPageAreaCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentPageArea == null ? null : new ContentPageAreaObject(contentPageArea);
    }

    @GraphQLField
    @GraphQLName("contentPageAreas")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentPageAreaObject> contentPageAreas(final DataFetchingEnvironment env,
            @GraphQLName("contentCollectionName") @GraphQLNonNull final String contentCollectionName,
            @GraphQLName("contentSectionName") @GraphQLNonNull final String contentSectionName,
            @GraphQLName("contentPageName") @GraphQLNonNull final String contentPageName) {
        CountingPaginatedData<ContentPageAreaObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentPageAreasForm();
            var command = CDI.current().select(GetContentPageAreasCommand.class).get();


            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentSectionName(contentSectionName);
            commandForm.setContentPageName(contentPageName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentPageAreaConstants.COMPONENT_VENDOR_NAME, ContentPageAreaConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentPageAreas = entities.stream()
                            .map(ContentPageAreaObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentPageAreas);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }


    @GraphQLField
    @GraphQLName("contentCatalog")
    static ContentCatalogObject contentCatalog(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        ContentCatalog contentCatalog;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCatalogForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            contentCatalog = CDI.current().select(GetContentCatalogCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCatalog == null ? null : new ContentCatalogObject(contentCatalog);
    }

    @GraphQLField
    @GraphQLName("contentCatalogs")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentCatalogObject> contentCatalogs(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        CountingPaginatedData<ContentCatalogObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCatalogsForm();
            var command = CDI.current().select(GetContentCatalogsCommand.class).get();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentCatalogConstants.COMPONENT_VENDOR_NAME, ContentCatalogConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentCatalogs = entities.stream()
                            .map(ContentCatalogObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentCatalogs);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentCatalogItem")
    static ContentCatalogItemObject contentCatalogItem(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") final String currencyIsoName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        ContentCatalogItem contentCatalogItem;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCatalogItemForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            contentCatalogItem = CDI.current().select(GetContentCatalogItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCatalogItem == null ? null : new ContentCatalogItemObject(contentCatalogItem);
    }

    @GraphQLField
    @GraphQLName("contentCatalogItems")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentCatalogItemObject> contentCatalogItems(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        CountingPaginatedData<ContentCatalogItemObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCatalogItemsForm();
            var command = CDI.current().select(GetContentCatalogItemsCommand.class).get();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentCatalogItemConstants.COMPONENT_VENDOR_NAME, ContentCatalogItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentCatalogItems = entities.stream()
                            .map(ContentCatalogItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentCatalogItems);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentCategory")
    static ContentCategoryObject contentCategory(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("contentCategoryName") final String contentCategoryName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        ContentCategory contentCategory;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCategoryForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setContentCategoryName(contentCategoryName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            contentCategory = CDI.current().select(GetContentCategoryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCategory == null ? null : new ContentCategoryObject(contentCategory);
    }

    @GraphQLField
    @GraphQLName("contentCategories")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentCategoryObject> contentCategories(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("parentContentCategoryName") final String parentContentCategoryName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        CountingPaginatedData<ContentCategoryObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCategoriesForm();
            var command = CDI.current().select(GetContentCategoriesCommand.class).get();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setParentContentCategoryName(parentContentCategoryName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentCategoryConstants.COMPONENT_VENDOR_NAME, ContentCategoryConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentCategories = entities.stream()
                            .map(ContentCategoryObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentCategories);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contentCategoryItem")
    static ContentCategoryItemObject contentCategoryItem(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("contentCategoryName") final String contentCategoryName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") final String currencyIsoName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        ContentCategoryItem contentCategoryItem;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCategoryItemForm();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setContentCategoryName(contentCategoryName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            contentCategoryItem = CDI.current().select(GetContentCategoryItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCategoryItem == null ? null : new ContentCategoryItemObject(contentCategoryItem);
    }

    @GraphQLField
    @GraphQLName("contentCategoryItems")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContentCategoryItemObject> contentCategoryItems(final DataFetchingEnvironment env,
            @GraphQLName("contentWebAddressName") final String contentWebAddressName,
            @GraphQLName("contentCollectionName") final String contentCollectionName,
            @GraphQLName("contentCatalogName") final String contentCatalogName,
            @GraphQLName("contentCategoryName") final String contentCategoryName,
            @GraphQLName("associateProgramName") final String associateProgramName,
            @GraphQLName("associateName") final String associateName,
            @GraphQLName("associatePartyContactMechanismName") final String associatePartyContactMechanismName) {
        CountingPaginatedData<ContentCategoryItemObject> data;

        try {
            var commandForm = ContentUtil.getHome().getGetContentCategoryItemsForm();
            var command = CDI.current().select(GetContentCategoryItemsCommand.class).get();

            commandForm.setContentWebAddressName(contentWebAddressName);
            commandForm.setContentCollectionName(contentCollectionName);
            commandForm.setContentCatalogName(contentCatalogName);
            commandForm.setContentCategoryName(contentCategoryName);
            commandForm.setAssociateProgramName(associateProgramName);
            commandForm.setAssociateName(associateName);
            commandForm.setAssociatePartyContactMechanismName(associatePartyContactMechanismName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContentCategoryItemConstants.COMPONENT_VENDOR_NAME, ContentCategoryItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contentCategoryItems = entities.stream()
                            .map(ContentCategoryItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contentCategoryItems);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("mimeTypeFileExtension")
    static MimeTypeFileExtensionObject mimeTypeFileExtension(final DataFetchingEnvironment env,
            @GraphQLName("fileExtension") @GraphQLNonNull final String fileExtension) {
        MimeTypeFileExtension mimeTypeFileExtension;

        try {
            var commandForm = CoreUtil.getHome().getGetMimeTypeFileExtensionForm();

            commandForm.setFileExtension(fileExtension);

            mimeTypeFileExtension = CDI.current().select(GetMimeTypeFileExtensionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return mimeTypeFileExtension == null ? null : new MimeTypeFileExtensionObject(mimeTypeFileExtension);
    }

    @GraphQLField
    @GraphQLName("mimeTypeFileExtensions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<MimeTypeFileExtensionObject> mimeTypeFileExtensions(final DataFetchingEnvironment env) {
        CountingPaginatedData<MimeTypeFileExtensionObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetMimeTypeFileExtensionsForm();
            var command = CDI.current().select(GetMimeTypeFileExtensionsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, MimeTypeFileExtensionConstants.COMPONENT_VENDOR_NAME, MimeTypeFileExtensionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var mimeTypeFileExtensionObjects = entities.stream().map(MimeTypeFileExtensionObject::new).collect(Collectors.toList());

                    data = new CountedObjects<>(objectLimiter, mimeTypeFileExtensionObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("mimeTypeUsageType")
    static MimeTypeUsageTypeObject mimeTypeUsageType(final DataFetchingEnvironment env,
            @GraphQLName("mimeTypeUsageTypeName") @GraphQLNonNull final String mimeTypeUsageTypeName) {
        MimeTypeUsageType mimeTypeUsageType;

        try {
            var commandForm = CoreUtil.getHome().getGetMimeTypeUsageTypeForm();

            commandForm.setMimeTypeUsageTypeName(mimeTypeUsageTypeName);

            mimeTypeUsageType = CDI.current().select(GetMimeTypeUsageTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return mimeTypeUsageType == null ? null : new MimeTypeUsageTypeObject(mimeTypeUsageType);
    }

    @GraphQLField
    @GraphQLName("mimeTypeUsageTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<MimeTypeUsageTypeObject> mimeTypeUsageTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<MimeTypeUsageTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetMimeTypeUsageTypesForm();
            var command = CDI.current().select(GetMimeTypeUsageTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, com.echothree.model.data.core.common.MimeTypeUsageTypeConstants.COMPONENT_VENDOR_NAME, com.echothree.model.data.core.common.MimeTypeUsageTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var mimeTypeUsageTypes = entities.stream()
                            .map(MimeTypeUsageTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, mimeTypeUsageTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("mimeType")
    static MimeTypeObject mimeType(final DataFetchingEnvironment env,
            @GraphQLName("mimeTypeName") @GraphQLNonNull final String mimeTypeName) {
        MimeType mimeType;

        try {
            var commandForm = CoreUtil.getHome().getGetMimeTypeForm();

            commandForm.setMimeTypeName(mimeTypeName);

            mimeType = CDI.current().select(GetMimeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return mimeType == null ? null : new MimeTypeObject(mimeType);
    }

    @GraphQLField
    @GraphQLName("mimeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<MimeTypeObject> mimeTypes(final DataFetchingEnvironment env,
            @GraphQLName("mimeTypeUsageTypeName") final String mimeTypeUsageTypeName) {
        CountingPaginatedData<MimeTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetMimeTypesForm();
            var command = CDI.current().select(GetMimeTypesCommand.class).get();

            commandForm.setMimeTypeUsageTypeName(mimeTypeUsageTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, MimeTypeConstants.COMPONENT_VENDOR_NAME, MimeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var mimeTypes = entities.stream()
                            .map(MimeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, mimeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("queueType")
    static QueueTypeObject queueType(final DataFetchingEnvironment env,
            @GraphQLName("queueTypeName") @GraphQLNonNull final String queueTypeName) {
        QueueType queueType;

        try {
            var commandForm = QueueUtil.getHome().getGetQueueTypeForm();

            commandForm.setQueueTypeName(queueTypeName);

            queueType = CDI.current().select(GetQueueTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return queueType == null ? null : new QueueTypeObject(queueType);
    }

    @GraphQLField
    @GraphQLName("queueTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<QueueTypeObject> queueTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<QueueTypeObject> data;

        try {
            var commandForm = QueueUtil.getHome().getGetQueueTypesForm();
            var command = CDI.current().select(GetQueueTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, QueueTypeConstants.COMPONENT_VENDOR_NAME, QueueTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var queueTypes = entities.stream()
                            .map(QueueTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, queueTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureKindUse")
    static UnitOfMeasureKindUseObject unitOfMeasureKindUse(final DataFetchingEnvironment env,
            @GraphQLName("unitOfMeasureKindUseTypeName") @GraphQLNonNull final String unitOfMeasureKindUseTypeName,
            @GraphQLName("unitOfMeasureKindName") @GraphQLNonNull final String unitOfMeasureKindName) {
        UnitOfMeasureKindUse unitOfMeasureKindUse;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureKindUseForm();

            commandForm.setUnitOfMeasureKindUseTypeName(unitOfMeasureKindUseTypeName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);

            unitOfMeasureKindUse = CDI.current().select(GetUnitOfMeasureKindUseCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return unitOfMeasureKindUse == null ? null : new UnitOfMeasureKindUseObject(unitOfMeasureKindUse);
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureKindUses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UnitOfMeasureKindUseObject> unitOfMeasureKindUses(final DataFetchingEnvironment env,
            @GraphQLName("unitOfMeasureKindUseTypeName") final String unitOfMeasureKindUseTypeName,
            @GraphQLName("unitOfMeasureKindName") final String unitOfMeasureKindName) {
        CountingPaginatedData<UnitOfMeasureKindUseObject> data;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureKindUsesForm();
            var command = CDI.current().select(GetUnitOfMeasureKindUsesCommand.class).get();

            commandForm.setUnitOfMeasureKindUseTypeName(unitOfMeasureKindUseTypeName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UnitOfMeasureKindUseConstants.COMPONENT_VENDOR_NAME, UnitOfMeasureKindUseConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var unitOfMeasureKindUses = entities.stream()
                            .map(UnitOfMeasureKindUseObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, unitOfMeasureKindUses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureType")
    static UnitOfMeasureTypeObject unitOfMeasureType(final DataFetchingEnvironment env,
            @GraphQLName("unitOfMeasureKindName") @GraphQLNonNull final String unitOfMeasureKindName,
            @GraphQLName("unitOfMeasureTypeName") @GraphQLNonNull final String unitOfMeasureTypeName) {
        UnitOfMeasureType unitOfMeasureType;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureTypeForm();

            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);

            unitOfMeasureType = CDI.current().select(GetUnitOfMeasureTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return unitOfMeasureType == null ? null : new UnitOfMeasureTypeObject(unitOfMeasureType);
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UnitOfMeasureTypeObject> unitOfMeasureTypes(final DataFetchingEnvironment env,
            @GraphQLName("unitOfMeasureKindName") @GraphQLNonNull final String unitOfMeasureKindName) {
        CountingPaginatedData<UnitOfMeasureTypeObject> data;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureTypesForm();
            var command = CDI.current().select(GetUnitOfMeasureTypesCommand.class).get();

            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UnitOfMeasureTypeConstants.COMPONENT_VENDOR_NAME, UnitOfMeasureTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var unitOfMeasureTypes = entities.stream()
                            .map(UnitOfMeasureTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, unitOfMeasureTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureKind")
    static UnitOfMeasureKindObject unitOfMeasureKind(final DataFetchingEnvironment env,
            @GraphQLName("unitOfMeasureKindName") @GraphQLNonNull final String unitOfMeasureKindName) {
        UnitOfMeasureKind unitOfMeasureKind;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureKindForm();

            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);

            unitOfMeasureKind = CDI.current().select(GetUnitOfMeasureKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return unitOfMeasureKind == null ? null : new UnitOfMeasureKindObject(unitOfMeasureKind);
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UnitOfMeasureKindObject> unitOfMeasureKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<UnitOfMeasureKindObject> data;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureKindsForm();
            var command = CDI.current().select(GetUnitOfMeasureKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UnitOfMeasureKindConstants.COMPONENT_VENDOR_NAME, UnitOfMeasureKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var unitOfMeasureKinds = entities.stream()
                            .map(UnitOfMeasureKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, unitOfMeasureKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureKindUseType")
    static UnitOfMeasureKindUseTypeObject unitOfMeasureKindUseType(final DataFetchingEnvironment env,
            @GraphQLName("unitOfMeasureKindUseTypeName") @GraphQLNonNull final String unitOfMeasureKindUseTypeName) {
        UnitOfMeasureKindUseType unitOfMeasureKindUseType;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureKindUseTypeForm();

            commandForm.setUnitOfMeasureKindUseTypeName(unitOfMeasureKindUseTypeName);

            unitOfMeasureKindUseType = CDI.current().select(GetUnitOfMeasureKindUseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return unitOfMeasureKindUseType == null ? null : new UnitOfMeasureKindUseTypeObject(unitOfMeasureKindUseType);
    }

    @GraphQLField
    @GraphQLName("unitOfMeasureKindUseTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UnitOfMeasureKindUseTypeObject> unitOfMeasureKindUseTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<UnitOfMeasureKindUseTypeObject> data;

        try {
            var commandForm = UomUtil.getHome().getGetUnitOfMeasureKindUseTypesForm();
            var command = CDI.current().select(GetUnitOfMeasureKindUseTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UnitOfMeasureKindUseTypeConstants.COMPONENT_VENDOR_NAME, UnitOfMeasureKindUseTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var objects = entities.stream()
                            .map(UnitOfMeasureKindUseTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, objects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityAttributeType")
    static EntityAttributeTypeObject entityAttributeType(final DataFetchingEnvironment env,
            @GraphQLName("entityAttributeTypeName") @GraphQLNonNull final String entityAttributeTypeName) {
        EntityAttributeType entityAttributeType;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeTypeForm();

            commandForm.setEntityAttributeTypeName(entityAttributeTypeName);

            entityAttributeType = CDI.current().select(GetEntityAttributeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttributeType == null ? null : new EntityAttributeTypeObject(entityAttributeType);
    }

    @GraphQLField
    @GraphQLName("entityAttributeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityAttributeTypeObject> entityAttributeTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<EntityAttributeTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityAttributeTypesForm();
            var command = CDI.current().select(GetEntityAttributeTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityAttributeTypeConstants.COMPONENT_VENDOR_NAME, EntityAttributeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityAttributeTypes = entities.stream()
                            .map(EntityAttributeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityAttributeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("componentVendorResults")
    static ComponentVendorResultsObject componentVendorResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        ComponentVendorResultsObject componentVendorResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetComponentVendorResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetComponentVendorResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                componentVendorResultsObject = new ComponentVendorResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return componentVendorResultsObject;
    }

    @GraphQLField
    @GraphQLName("entityTypeResults")
    static EntityTypeResultsObject entityTypeResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        EntityTypeResultsObject entityTypeResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetEntityTypeResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetEntityTypeResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                entityTypeResultsObject = new EntityTypeResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityTypeResultsObject;
    }

    @GraphQLField
    @GraphQLName("entityAliasTypeResults")
    static EntityAliasTypeResultsObject entityAliasTypeResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        EntityAliasTypeResultsObject entityAliasTypeResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetEntityAliasTypeResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetEntityAliasTypeResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                entityAliasTypeResultsObject = new EntityAliasTypeResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAliasTypeResultsObject;
    }

    @GraphQLField
    @GraphQLName("entityAttributeGroupResults")
    static EntityAttributeGroupResultsObject entityAttributeGroupResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        EntityAttributeGroupResultsObject entityAttributeGroupResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetEntityAttributeGroupResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetEntityAttributeGroupResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                entityAttributeGroupResultsObject = new EntityAttributeGroupResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttributeGroupResultsObject;
    }

    @GraphQLField
    @GraphQLName("entityAttributeResults")
    static EntityAttributeResultsObject entityAttributeResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        EntityAttributeResultsObject entityAttributeResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetEntityAttributeResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetEntityAttributeResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                entityAttributeResultsObject = new EntityAttributeResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityAttributeResultsObject;
    }

    @GraphQLField
    @GraphQLName("entityListItem")
    static EntityListItemObject entityListItem(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAttributeName") final String entityAttributeName,
            @GraphQLName("entityListItemName") final String entityListItemName,
            @GraphQLName("id") @GraphQLID final String id) {
        EntityListItem entityListItem;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityListItemForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setEntityListItemName(entityListItemName);
            commandForm.setUuid(id);

            entityListItem = CDI.current().select(GetEntityListItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityListItem == null ? null : new EntityListItemObject(entityListItem);
    }

    @GraphQLField
    @GraphQLName("entityListItems")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityListItemObject> entityListItems(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName,
            @GraphQLName("entityAttributeName") final String entityAttributeName,
            @GraphQLName("id") @GraphQLID final String id) {
        CountingPaginatedData<EntityListItemObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityListItemsForm();
            var command = CDI.current().select(GetEntityListItemsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setUuid(id);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityListItemConstants.COMPONENT_VENDOR_NAME, EntityListItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(userVisitPK, commandForm);

                    var entityListItems = entities.stream()
                            .map(EntityListItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityListItems);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityListItemTranslation")
    static EntityListItemTranslationObject entityListItemTranslation(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("entityAttributeName") @GraphQLNonNull final String entityAttributeName,
            @GraphQLName("entityListItemName") @GraphQLNonNull final String entityListItemName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        EntityListItemTranslation entityListItemTranslation;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityListItemTranslationForm();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setEntityListItemName(entityListItemName);
            commandForm.setLanguageIsoName(languageIsoName);

            entityListItemTranslation = CDI.current().select(GetEntityListItemTranslationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityListItemTranslation == null ? null : new EntityListItemTranslationObject(entityListItemTranslation);
    }

    @GraphQLField
    @GraphQLName("entityListItemTranslations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityListItemTranslationObject> entityListItemTranslations(final DataFetchingEnvironment env,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName,
            @GraphQLName("entityAttributeName") @GraphQLNonNull final String entityAttributeName,
            @GraphQLName("entityListItemName") @GraphQLNonNull final String entityListItemName) {
        CountingPaginatedData<EntityListItemTranslationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetEntityListItemTranslationsForm();
            var command = CDI.current().select(GetEntityListItemTranslationsCommand.class).get();

            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);
            commandForm.setEntityAttributeName(entityAttributeName);
            commandForm.setEntityListItemName(entityListItemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityListItemTranslationConstants.COMPONENT_VENDOR_NAME, EntityListItemTranslationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityListItemTranslations = entities.stream()
                            .map(EntityListItemTranslationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityListItemTranslations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityListItemResults")
    static EntityListItemResultsObject entityListItemResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        EntityListItemResultsObject entityListItemResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetEntityListItemResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetEntityListItemResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                entityListItemResultsObject = new EntityListItemResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityListItemResultsObject;
    }

    @GraphQLField
    @GraphQLName("customerResults")
    static CustomerResultsObject customerResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        CustomerResultsObject customerResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetCustomerResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetCustomerResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                customerResultsObject = new CustomerResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customerResultsObject;
    }

    @GraphQLField
    @GraphQLName("employeeResults")
    static EmployeeResultsObject employeeResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        EmployeeResultsObject employeeResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetEmployeeResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetEmployeeResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                employeeResultsObject = new EmployeeResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return employeeResultsObject;
    }

    @GraphQLField
    @GraphQLName("itemResults")
    static ItemResultsObject itemResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        ItemResultsObject itemResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetItemResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetItemResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                itemResultsObject = new ItemResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemResultsObject;
    }

    @GraphQLField
    @GraphQLName("checkItemSpelling")
    static CheckItemSpellingObject checkItemSpelling(final DataFetchingEnvironment env,
            @GraphQLName("languageIsoName") final String languageIsoName,
            @GraphQLName("searchDefaultOperatorName") final String searchDefaultOperatorName,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName,
            @GraphQLName("q") final String q) {
        var checkItemSpellingObject = new CheckItemSpellingObject();

        try {
            var commandForm = SearchUtil.getHome().getCheckItemSpellingForm();

            commandForm.setLanguageIsoName(languageIsoName);
            commandForm.setSearchDefaultOperatorName(searchDefaultOperatorName);
            commandForm.setSearchTypeName(searchTypeName);
            commandForm.setQ(q);

            var commandResult = SearchUtil.getHome().checkItemSpelling(getUserVisitPK(env), commandForm);
            checkItemSpellingObject.setCommandResult(commandResult);
            checkItemSpellingObject.setResult(commandResult.hasErrors() ? null : commandResult.getExecutionResult().getResult());
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return checkItemSpellingObject;
    }

    @GraphQLField
    @GraphQLName("vendorResults")
    static VendorResultsObject vendorResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        VendorResultsObject vendorResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetVendorResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetVendorResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                vendorResultsObject = new VendorResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return vendorResultsObject;
    }

    @GraphQLField
    @GraphQLName("shippingMethodResults")
    static ShippingMethodResultsObject shippingMethodResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        ShippingMethodResultsObject shippingMethodResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetShippingMethodResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetShippingMethodResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                shippingMethodResultsObject = new ShippingMethodResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return shippingMethodResultsObject;
    }

    @GraphQLField
    @GraphQLName("warehouseResults")
    static WarehouseResultsObject warehouseResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        WarehouseResultsObject warehouseResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetWarehouseResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetWarehouseResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                warehouseResultsObject = new WarehouseResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return warehouseResultsObject;
    }

    @GraphQLField
    @GraphQLName("contentCatalogResults")
    static ContentCatalogResultsObject contentCatalogResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        ContentCatalogResultsObject contentCatalogResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetContentCatalogResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetContentCatalogResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                contentCatalogResultsObject = new ContentCatalogResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCatalogResultsObject;
    }

    @GraphQLField
    @GraphQLName("contentCatalogItemResults")
    static ContentCatalogItemResultsObject contentCatalogItemResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        ContentCatalogItemResultsObject contentCatalogItemResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetContentCatalogItemResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetContentCatalogItemResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                contentCatalogItemResultsObject = new ContentCatalogItemResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCatalogItemResultsObject;
    }

    @GraphQLField
    @GraphQLName("contentCategoryResults")
    static ContentCategoryResultsObject contentCategoryResults(final DataFetchingEnvironment env,
            @GraphQLName("searchTypeName") @GraphQLNonNull final String searchTypeName) {
        ContentCategoryResultsObject contentCategoryResultsObject = null;

        try {
            var commandForm = SearchUtil.getHome().getGetContentCategoryResultsForm();

            commandForm.setSearchTypeName(searchTypeName);

            if(CDI.current().select(GetContentCategoryResultsCommand.class).get().canQueryByGraphQl(getUserVisitPK(env), commandForm)) {
                contentCategoryResultsObject = new ContentCategoryResultsObject(commandForm);
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contentCategoryResultsObject;
    }

    @GraphQLField
    @GraphQLName("color")
    static ColorObject color(final DataFetchingEnvironment env,
            @GraphQLName("colorName") final String colorName,
            @GraphQLName("id") @GraphQLID final String id) {
        Color color;

        try {
            var commandForm = CoreUtil.getHome().getGetColorForm();

            commandForm.setColorName(colorName);
            commandForm.setUuid(id);

            color = CDI.current().select(GetColorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return color == null ? null : new ColorObject(color);
    }

    @GraphQLField
    @GraphQLName("colors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ColorObject> colors(final DataFetchingEnvironment env) {
        CountingPaginatedData<ColorObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetColorsForm();
            var command = CDI.current().select(GetColorsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ColorConstants.COMPONENT_VENDOR_NAME, ColorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var colors = entities.stream()
                            .map(ColorObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, colors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("fontStyle")
    static FontStyleObject fontStyle(final DataFetchingEnvironment env,
            @GraphQLName("fontStyleName") final String fontStyleName,
            @GraphQLName("id") @GraphQLID final String id) {
        FontStyle fontStyle;

        try {
            var commandForm = CoreUtil.getHome().getGetFontStyleForm();

            commandForm.setFontStyleName(fontStyleName);
            commandForm.setUuid(id);

            fontStyle = CDI.current().select(GetFontStyleCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return fontStyle == null ? null : new FontStyleObject(fontStyle);
    }

    @GraphQLField
    @GraphQLName("fontStyles")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FontStyleObject> fontStyles(final DataFetchingEnvironment env) {
        CountingPaginatedData<FontStyleObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetFontStylesForm();
            var command = CDI.current().select(GetFontStylesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FontStyleConstants.COMPONENT_VENDOR_NAME, FontStyleConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var fontStyles = entities.stream()
                            .map(FontStyleObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, fontStyles);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("fontWeight")
    static FontWeightObject fontWeight(final DataFetchingEnvironment env,
            @GraphQLName("fontWeightName") final String fontWeightName,
            @GraphQLName("id") @GraphQLID final String id) {
        FontWeight fontWeight;

        try {
            var commandForm = CoreUtil.getHome().getGetFontWeightForm();

            commandForm.setFontWeightName(fontWeightName);
            commandForm.setUuid(id);

            fontWeight = CDI.current().select(GetFontWeightCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return fontWeight == null ? null : new FontWeightObject(fontWeight);
    }

    @GraphQLField
    @GraphQLName("fontWeights")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FontWeightObject> fontWeights(final DataFetchingEnvironment env) {
        CountingPaginatedData<FontWeightObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetFontWeightsForm();
            var command = CDI.current().select(GetFontWeightsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, FontWeightConstants.COMPONENT_VENDOR_NAME, FontWeightConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var fontWeights = entities.stream()
                            .map(FontWeightObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, fontWeights);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("textDecoration")
    static TextDecorationObject textDecoration(final DataFetchingEnvironment env,
            @GraphQLName("textDecorationName") final String textDecorationName,
            @GraphQLName("id") @GraphQLID final String id) {
        TextDecoration textDecoration;

        try {
            var commandForm = CoreUtil.getHome().getGetTextDecorationForm();

            commandForm.setTextDecorationName(textDecorationName);
            commandForm.setUuid(id);

            textDecoration = CDI.current().select(GetTextDecorationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return textDecoration == null ? null : new TextDecorationObject(textDecoration);
    }

    @GraphQLField
    @GraphQLName("textDecorations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TextDecorationObject> textDecorations(final DataFetchingEnvironment env) {
        CountingPaginatedData<TextDecorationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetTextDecorationsForm();
            var command = CDI.current().select(GetTextDecorationsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TextDecorationConstants.COMPONENT_VENDOR_NAME, TextDecorationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var textDecorations = entities.stream()
                            .map(TextDecorationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, textDecorations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("textTransformation")
    static TextTransformationObject textTransformation(final DataFetchingEnvironment env,
            @GraphQLName("textTransformationName") final String textTransformationName,
            @GraphQLName("id") @GraphQLID final String id) {
        TextTransformation textTransformation;

        try {
            var commandForm = CoreUtil.getHome().getGetTextTransformationForm();

            commandForm.setTextTransformationName(textTransformationName);
            commandForm.setUuid(id);

            textTransformation = CDI.current().select(GetTextTransformationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return textTransformation == null ? null : new TextTransformationObject(textTransformation);
    }

    @GraphQLField
    @GraphQLName("textTransformations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TextTransformationObject> textTransformations(final DataFetchingEnvironment env) {
        CountingPaginatedData<TextTransformationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetTextTransformationsForm();
            var command = CDI.current().select(GetTextTransformationsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TextTransformationConstants.COMPONENT_VENDOR_NAME, TextTransformationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var textTransformations = entities.stream()
                            .map(TextTransformationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, textTransformations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("userLogin")
    static UserLoginObject userLogin(final DataFetchingEnvironment env,
            @GraphQLName("username") final String username,
            @GraphQLName("id") @GraphQLID final String id) {
        UserLogin userLogin;

        try {
            var commandForm = UserUtil.getHome().getGetUserLoginForm();

            commandForm.setUsername(username);
            commandForm.setUuid(id);

            var getUserLoginCommand = CDI.current().select(GetUserLoginCommand.class).get();
            userLogin = getUserLoginCommand.getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return userLogin == null ? null : new UserLoginObject(userLogin);
    }

    @GraphQLField
    @GraphQLName("recoveryQuestion")
    static RecoveryQuestionObject recoveryQuestion(final DataFetchingEnvironment env,
            @GraphQLName("recoveryQuestionName") final String recoveryQuestionName,
            @GraphQLName("id") @GraphQLID final String id,
            @GraphQLName("username") final String username) {
        RecoveryQuestion recoveryQuestion;

        try {
            var commandForm = UserUtil.getHome().getGetRecoveryQuestionForm();

            commandForm.setRecoveryQuestionName(recoveryQuestionName);
            commandForm.setUuid(id);
            commandForm.setUsername(username);

            recoveryQuestion = CDI.current().select(GetRecoveryQuestionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return recoveryQuestion == null ? null : new RecoveryQuestionObject(recoveryQuestion);
    }

    @GraphQLField
    @GraphQLName("recoveryQuestions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<RecoveryQuestionObject> recoveryQuestions(final DataFetchingEnvironment env) {
        CountingPaginatedData<RecoveryQuestionObject> data;

        try {
            var commandForm = UserUtil.getHome().getGetRecoveryQuestionsForm();
            var command = CDI.current().select(GetRecoveryQuestionsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, RecoveryQuestionConstants.COMPONENT_VENDOR_NAME, RecoveryQuestionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var recoveryQuestions = entities.stream()
                            .map(RecoveryQuestionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, recoveryQuestions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("userSession")
    static UserSessionObject userSession(final DataFetchingEnvironment env) {
        var userSession = BaseGraphQl.getUserSession(env);

        return userSession == null ? null : new UserSessionObject(userSession);
    }

    @GraphQLField
    @GraphQLName("userVisitGroup")
    static UserVisitGroupObject userVisitGroup(final DataFetchingEnvironment env,
            @GraphQLName("userVisitGroupName") final String userVisitGroupName,
            @GraphQLName("id") @GraphQLID final String id) {
        UserVisitGroup userVisitGroup;

        try {
            var commandForm = UserUtil.getHome().getGetUserVisitGroupForm();

            commandForm.setUserVisitGroupName(userVisitGroupName);
            commandForm.setUuid(id);

            userVisitGroup = CDI.current().select(GetUserVisitGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return userVisitGroup == null ? null : new UserVisitGroupObject(userVisitGroup);
    }

    @GraphQLField
    @GraphQLName("userVisitGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<UserVisitGroupObject> userVisitGroups(final DataFetchingEnvironment env) {
        CountingPaginatedData<UserVisitGroupObject> data;

        try {
            var commandForm = UserUtil.getHome().getGetUserVisitGroupsForm();
            var command = CDI.current().select(GetUserVisitGroupsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, UserVisitGroupConstants.COMPONENT_VENDOR_NAME, UserVisitGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var userVisitGroups = entities.stream()
                            .map(UserVisitGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, userVisitGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("userVisit")
    static UserVisitObject userVisit(final DataFetchingEnvironment env) {
        var userVisit = BaseGraphQl.getUserVisit(env);

        return userVisit == null ? null : new UserVisitObject(userVisit);
    }

    @GraphQLField
    @GraphQLName("symbolPosition")
    static SymbolPositionObject symbolPosition(final DataFetchingEnvironment env,
            @GraphQLName("symbolPositionName") final String symbolPositionName,
            @GraphQLName("id") @GraphQLID final String id) {
        SymbolPosition symbolPosition;

        try {
            var commandForm = AccountingUtil.getHome().getGetSymbolPositionForm();

            commandForm.setSymbolPositionName(symbolPositionName);
            commandForm.setUuid(id);

            symbolPosition = CDI.current().select(GetSymbolPositionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return symbolPosition == null ? null : new SymbolPositionObject(symbolPosition);
    }

    @GraphQLField
    @GraphQLName("symbolPositions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SymbolPositionObject> symbolPositions(final DataFetchingEnvironment env) {
        CountingPaginatedData<SymbolPositionObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetSymbolPositionsForm();
            var command = CDI.current().select(GetSymbolPositionsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SymbolPositionConstants.COMPONENT_VENDOR_NAME, SymbolPositionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var symbolPositions = entities.stream()
                            .map(SymbolPositionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, symbolPositions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("currency")
    static CurrencyObject currency(final DataFetchingEnvironment env,
            @GraphQLName("currencyIsoName") final String currencyIsoName,
            @GraphQLName("id") @GraphQLID final String id) {
        Currency currency;

        try {
            var commandForm = AccountingUtil.getHome().getGetCurrencyForm();

            commandForm.setCurrencyIsoName(currencyIsoName);
            commandForm.setUuid(id);

            currency = CDI.current().select(GetCurrencyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return currency == null ? null : new CurrencyObject(currency);
    }

    @GraphQLField
    @GraphQLName("currencies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CurrencyObject> currencies(final DataFetchingEnvironment env) {
        CountingPaginatedData<CurrencyObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetCurrenciesForm();
            var command = CDI.current().select(GetCurrenciesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CurrencyConstants.COMPONENT_VENDOR_NAME, CurrencyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var currencies = entities.stream()
                            .map(CurrencyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, currencies);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("language")
    static LanguageObject language(final DataFetchingEnvironment env,
            @GraphQLName("languageIsoName") final String languageIsoName,
            @GraphQLName("id") @GraphQLID final String id) {
        Language language;

        try {
            var commandForm = PartyUtil.getHome().getGetLanguageForm();

            commandForm.setLanguageIsoName(languageIsoName);
            commandForm.setUuid(id);

            language = CDI.current().select(GetLanguageCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return language == null ? null : new LanguageObject(language);
    }

    @GraphQLField
    @GraphQLName("languages")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LanguageObject> languages(final DataFetchingEnvironment env) {
        CountingPaginatedData<LanguageObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetLanguagesForm();
            var command = CDI.current().select(GetLanguagesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LanguageConstants.COMPONENT_VENDOR_NAME, LanguageConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var languages = entities.stream()
                            .map(LanguageObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, languages);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("dateTimeFormat")
    static DateTimeFormatObject dateTimeFormat(final DataFetchingEnvironment env,
            @GraphQLName("dateTimeFormatName") final String dateTimeFormatName,
            @GraphQLName("id") @GraphQLID final String id) {
        DateTimeFormat dateTimeFormat;

        try {
            var commandForm = PartyUtil.getHome().getGetDateTimeFormatForm();

            commandForm.setDateTimeFormatName(dateTimeFormatName);
            commandForm.setUuid(id);

            dateTimeFormat = CDI.current().select(GetDateTimeFormatCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return dateTimeFormat == null ? null : new DateTimeFormatObject(dateTimeFormat);
    }

    @GraphQLField
    @GraphQLName("dateTimeFormats")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<DateTimeFormatObject> dateTimeFormats(final DataFetchingEnvironment env) {
        CountingPaginatedData<DateTimeFormatObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetDateTimeFormatsForm();
            var command = CDI.current().select(GetDateTimeFormatsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, DateTimeFormatConstants.COMPONENT_VENDOR_NAME, DateTimeFormatConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var dateTimeFormats = entities.stream()
                            .map(DateTimeFormatObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, dateTimeFormats);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("timeZone")
    static TimeZoneObject timeZone(final DataFetchingEnvironment env,
            @GraphQLName("javaTimeZoneName") final String javaTimeZoneName,
            @GraphQLName("id") @GraphQLID final String id) {
        TimeZone timeZone;

        try {
            var commandForm = PartyUtil.getHome().getGetTimeZoneForm();

            commandForm.setJavaTimeZoneName(javaTimeZoneName);
            commandForm.setUuid(id);

            timeZone = CDI.current().select(GetTimeZoneCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return timeZone == null ? null : new TimeZoneObject(timeZone);
    }

    @GraphQLField
    @GraphQLName("timeZones")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TimeZoneObject> timeZones(final DataFetchingEnvironment env) {
        CountingPaginatedData<TimeZoneObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetTimeZonesForm();
            var command = CDI.current().select(GetTimeZonesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TimeZoneConstants.COMPONENT_VENDOR_NAME, TimeZoneConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var timeZones = entities.stream()
                            .map(TimeZoneObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, timeZones);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("customerType")
    static CustomerTypeObject customerType(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") final String customerTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        CustomerType customerType;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerTypeForm();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setUuid(id);

            customerType = CDI.current().select(GetCustomerTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customerType == null ? null : new CustomerTypeObject(customerType);
    }

    @GraphQLField
    @GraphQLName("customerTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CustomerTypeObject> customerTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<CustomerTypeObject> data;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerTypesForm();
            var command = CDI.current().select(GetCustomerTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CustomerTypeConstants.COMPONENT_VENDOR_NAME, CustomerTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var customerTypes = entities.stream()
                            .map(CustomerTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, customerTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("customerTypePaymentMethod")
    static CustomerTypePaymentMethodObject customerTypePaymentMethod(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName,
            @GraphQLName("paymentMethodName") @GraphQLNonNull final String paymentMethodName) {
        CustomerTypePaymentMethod customerTypePaymentMethod;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerTypePaymentMethodForm();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setPaymentMethodName(paymentMethodName);


            customerTypePaymentMethod = CDI.current().select(GetCustomerTypePaymentMethodCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customerTypePaymentMethod == null ? null : new CustomerTypePaymentMethodObject(customerTypePaymentMethod);
    }

    @GraphQLField
    @GraphQLName("customerTypePaymentMethods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CustomerTypePaymentMethodObject> customerTypePaymentMethods(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName) {
        CountingPaginatedData<CustomerTypePaymentMethodObject> data;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerTypePaymentMethodsForm();
            var command = CDI.current().select(GetCustomerTypePaymentMethodsCommand.class).get();

            commandForm.setCustomerTypeName(customerTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CustomerTypePaymentMethodConstants.COMPONENT_VENDOR_NAME, CustomerTypePaymentMethodConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var customerTypePaymentMethods = entities.stream()
                            .map(CustomerTypePaymentMethodObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, customerTypePaymentMethods);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("customerTypeShippingMethod")
    static CustomerTypeShippingMethodObject customerTypeShippingMethod(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName,
            @GraphQLName("shippingMethodName") @GraphQLNonNull final String shippingMethodName) {
        CustomerTypeShippingMethod customerTypeShippingMethod;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerTypeShippingMethodForm();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setShippingMethodName(shippingMethodName);


            customerTypeShippingMethod = CDI.current().select(GetCustomerTypeShippingMethodCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customerTypeShippingMethod == null ? null : new CustomerTypeShippingMethodObject(customerTypeShippingMethod);
    }

    @GraphQLField
    @GraphQLName("customerTypeShippingMethods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CustomerTypeShippingMethodObject> customerTypeShippingMethods(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName) {
        CountingPaginatedData<CustomerTypeShippingMethodObject> data;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerTypeShippingMethodsForm();
            var command = CDI.current().select(GetCustomerTypeShippingMethodsCommand.class).get();

            commandForm.setCustomerTypeName(customerTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CustomerTypeShippingMethodConstants.COMPONENT_VENDOR_NAME, CustomerTypeShippingMethodConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var customerTypeShippingMethods = entities.stream()
                            .map(CustomerTypeShippingMethodObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, customerTypeShippingMethods);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("customer")
    static CustomerObject customer(final DataFetchingEnvironment env,
            @GraphQLName("customerName") final String customerName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        Customer customer;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomerForm();

            commandForm.setCustomerName(customerName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            customer = CDI.current().select(GetCustomerCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customer == null ? null : new CustomerObject(customer);
    }

    @GraphQLField
    @GraphQLName("customers")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CustomerObject> customers(final DataFetchingEnvironment env) {
        CountingPaginatedData<CustomerObject> data;

        try {
            var commandForm = CustomerUtil.getHome().getGetCustomersForm();
            var command = CDI.current().select(GetCustomersCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CustomerConstants.COMPONENT_VENDOR_NAME, CustomerConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var customers = entities.stream()
                            .map(CustomerObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, customers);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("employee")
    static EmployeeObject employee(final DataFetchingEnvironment env,
            @GraphQLName("employeeName") final String employeeName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyEmployee partyEmployee;

        try {
            var commandForm = EmployeeUtil.getHome().getGetEmployeeForm();

            commandForm.setEmployeeName(employeeName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            partyEmployee = CDI.current().select(GetEmployeeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyEmployee == null ? null : new EmployeeObject(partyEmployee);
    }

    @GraphQLField
    @GraphQLName("employees")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EmployeeObject> employees(final DataFetchingEnvironment env) {
        CountingPaginatedData<EmployeeObject> data;

        try {
            var commandForm = EmployeeUtil.getHome().getGetEmployeesForm();
            var command = CDI.current().select(GetEmployeesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyEmployeeConstants.COMPONENT_VENDOR_NAME, PartyEmployeeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var employees = entities.stream()
                            .map(EmployeeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, employees);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("vendorType")
    static VendorTypeObject vendorType(final DataFetchingEnvironment env,
            @GraphQLName("vendorTypeName") final String vendorTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        VendorType vendorType;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorTypeForm();

            commandForm.setVendorTypeName(vendorTypeName);
            commandForm.setUuid(id);

            vendorType = CDI.current().select(GetVendorTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return vendorType == null ? null : new VendorTypeObject(vendorType);
    }

    @GraphQLField
    @GraphQLName("vendorTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<VendorTypeObject> vendorTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<VendorTypeObject> data;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorTypesForm();
            var command = CDI.current().select(GetVendorTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, VendorTypeConstants.COMPONENT_VENDOR_NAME, VendorTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var vendorTypes = entities.stream()
                            .map(VendorTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, vendorTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("vendor")
    static VendorObject vendor(final DataFetchingEnvironment env,
            @GraphQLName("vendorName") final String vendorName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        Vendor vendor;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorForm();

            commandForm.setVendorName(vendorName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            vendor = CDI.current().select(GetVendorCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return vendor == null ? null : new VendorObject(vendor);
    }

    @GraphQLField
    @GraphQLName("vendors")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<VendorObject> vendors(final DataFetchingEnvironment env) {
        CountingPaginatedData<VendorObject> data;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorsForm();
            var command = CDI.current().select(GetVendorsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, VendorConstants.COMPONENT_VENDOR_NAME, VendorConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var vendors = entities.stream()
                            .map(VendorObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, vendors);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("vendorItem")
    static VendorItemObject vendorItem(final DataFetchingEnvironment env,
            @GraphQLName("vendorName") final String vendorName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("vendorItemName") final String vendorItemName,
            @GraphQLName("id") @GraphQLID final String id) {
        VendorItem vendorItem;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorItemForm();

            commandForm.setVendorName(vendorName);
            commandForm.setPartyName(partyName);
            commandForm.setVendorItemName(vendorItemName);
            commandForm.setUuid(id);

            vendorItem = CDI.current().select(GetVendorItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return vendorItem == null ? null : new VendorItemObject(vendorItem);
    }

    @GraphQLField
    @GraphQLName("vendorItems")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<VendorItemObject> vendorItems(final DataFetchingEnvironment env,
            @GraphQLName("vendorName") final String vendorName,
            @GraphQLName("itemName") final String itemName) {
        CountingPaginatedData<VendorItemObject> data;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorItemsForm();
            var command = CDI.current().select(GetVendorItemsCommand.class).get();

            commandForm.setVendorName(vendorName);
            commandForm.setItemName(itemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, VendorItemConstants.COMPONENT_VENDOR_NAME, VendorItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var vendorItems = entities.stream()
                            .map(VendorItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, vendorItems);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("vendorItemCost")
    static VendorItemCostObject vendorItemCost(final DataFetchingEnvironment env,
            @GraphQLName("vendorName") final String vendorName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("vendorItemName") @GraphQLNonNull final String vendorItemName,
            @GraphQLName("inventoryConditionName") @GraphQLNonNull final String inventoryConditionName,
            @GraphQLName("unitOfMeasureTypeName") @GraphQLNonNull final String unitOfMeasureTypeName) {
        VendorItemCost vendorItemCost;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorItemCostForm();

            commandForm.setVendorName(vendorName);
            commandForm.setPartyName(partyName);
            commandForm.setVendorItemName(vendorItemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);

            vendorItemCost = CDI.current().select(GetVendorItemCostCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return vendorItemCost == null ? null : new VendorItemCostObject(vendorItemCost);
    }

    @GraphQLField
    @GraphQLName("vendorItemCosts")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<VendorItemCostObject> vendorItemCosts(final DataFetchingEnvironment env,
            @GraphQLName("vendorName") @GraphQLNonNull final String vendorName,
            @GraphQLName("vendorItemName") @GraphQLNonNull final String vendorItemName) {
        CountingPaginatedData<VendorItemCostObject> data;

        try {
            var commandForm = VendorUtil.getHome().getGetVendorItemCostsForm();

            commandForm.setVendorName(vendorName);
            commandForm.setVendorItemName(vendorItemName);

            var command = CDI.current().select(GetVendorItemCostsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, VendorItemCostConstants.COMPONENT_VENDOR_NAME, VendorItemCostConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var vendorItemCosts = entities.stream()
                            .map(VendorItemCostObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, vendorItemCosts);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("roleType")
    static RoleTypeObject roleType(final DataFetchingEnvironment env,
            @GraphQLName("roleTypeName") final String roleTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        RoleType roleType;

        try {
            var commandForm = PartyUtil.getHome().getGetRoleTypeForm();

            commandForm.setRoleTypeName(roleTypeName);
            commandForm.setUuid(id);

            roleType = CDI.current().select(GetRoleTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return roleType == null ? null : new RoleTypeObject(roleType);
    }

    @GraphQLField
    @GraphQLName("roleTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<RoleTypeObject> roleTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<RoleTypeObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetRoleTypesForm();
            var command = CDI.current().select(GetRoleTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, RoleTypeConstants.COMPONENT_VENDOR_NAME, RoleTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var roleTypes = entities.stream()
                            .map(RoleTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, roleTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyType")
    static PartyTypeObject partyType(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") final String partyTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyType partyType;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyTypeForm();

            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setUuid(id);

            partyType = CDI.current().select(GetPartyTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyType == null ? null : new PartyTypeObject(partyType);
    }

    @GraphQLField
    @GraphQLName("partyTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyTypeObject> partyTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyTypeObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyTypesForm();
            var command = CDI.current().select(GetPartyTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyTypeConstants.COMPONENT_VENDOR_NAME, PartyTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var partyTypes = entities.stream()
                            .map(PartyTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyAliasType")
    static PartyAliasTypeObject partyAliasType(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") final String partyTypeName,
            @GraphQLName("partyAliasTypeName") final String partyAliasTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyAliasType partyAliasType;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyAliasTypeForm();

            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setPartyAliasTypeName(partyAliasTypeName);
            commandForm.setUuid(id);

            partyAliasType = CDI.current().select(GetPartyAliasTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyAliasType == null ? null : new PartyAliasTypeObject(partyAliasType);
    }

    @GraphQLField
    @GraphQLName("partyAliasTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyAliasTypeObject> partyAliasTypes(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName) {
        CountingPaginatedData<PartyAliasTypeObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyAliasTypesForm();
            var command = CDI.current().select(GetPartyAliasTypesCommand.class).get();

            commandForm.setPartyTypeName(partyTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyAliasTypeConstants.COMPONENT_VENDOR_NAME, PartyAliasTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var partyAliasTypes = entities.stream()
                            .map(PartyAliasTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyAlias")
    static PartyAliasObject partyAlias(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("partyTypeName") final String partyTypeName,
            @GraphQLName("partyAliasTypeName") final String partyAliasTypeName,
            @GraphQLName("alias") final String alias) {
        PartyAlias partyAlias;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyAliasForm();

            commandForm.setPartyName(partyName);
            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setPartyAliasTypeName(partyAliasTypeName);
            commandForm.setAlias(alias);

            partyAlias = CDI.current().select(GetPartyAliasCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyAlias == null ? null : new PartyAliasObject(partyAlias);
    }

    @GraphQLField
    @GraphQLName("partyAliases")
    static Collection<PartyAliasObject> partyAliases(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("partyTypeName") final String partyTypeName,
            @GraphQLName("partyAliasTypeName") final String partyAliasTypeName) {
        Collection<PartyAlias> partyAliases;
        Collection<PartyAliasObject> partyAliasObjects;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyAliasesForm();

            commandForm.setPartyName(partyName);
            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setPartyAliasTypeName(partyAliasTypeName);

            partyAliases = CDI.current().select(GetPartyAliasesCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        if(partyAliases == null) {
            partyAliasObjects = emptyList();
        } else {
            partyAliasObjects = new ArrayList<>(partyAliases.size());

            partyAliases.stream()
                    .map(PartyAliasObject::new)
                    .forEachOrdered(partyAliasObjects::add);
        }

        return partyAliasObjects;
    }

    @GraphQLField
    @GraphQLName("party")
    static PartyObject party(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        Party party;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyForm();

            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            party = CDI.current().select(GetPartyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return party == null ? null : new PartyObject(party);
    }

    @GraphQLField
    @GraphQLName("parties")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyObject> parties(final DataFetchingEnvironment env) {
        CountingPaginatedData<PartyObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartiesForm();
            var command = CDI.current().select(GetPartiesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyConstants.COMPONENT_VENDOR_NAME, PartyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var parties = entities.stream()
                            .map(PartyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, parties);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyApplicationEditorUse")
    static PartyApplicationEditorUseObject partyApplicationEditorUse(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationEditorUseName") final String applicationEditorUseName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyApplicationEditorUse partyApplicationEditorUse;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationEditorUseForm();

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationEditorUseName(applicationEditorUseName);
            commandForm.setUuid(id);

            partyApplicationEditorUse = CDI.current().select(GetPartyApplicationEditorUseCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyApplicationEditorUse == null ? null : new PartyApplicationEditorUseObject(partyApplicationEditorUse);
    }

    @GraphQLField
    @GraphQLName("partyApplicationEditorUses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyApplicationEditorUseObject> partyApplicationEditorUses(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationEditorUseName") final String applicationEditorUseName,
            @GraphQLName("editorName") final String editorName) {
        CountingPaginatedData<PartyApplicationEditorUseObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationEditorUsesForm();
            var command = CDI.current().select(GetPartyApplicationEditorUsesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationEditorUseName(applicationEditorUseName);
            commandForm.setEditorName(editorName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyApplicationEditorUseConstants.COMPONENT_VENDOR_NAME,
                        PartyApplicationEditorUseConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var partyApplicationEditorUses = command.getEntitiesForGraphQl(userVisitPK, commandForm).stream()
                            .map(PartyApplicationEditorUseObject::new)
                            .toList();

                    data = new CountedObjects<>(objectLimiter, partyApplicationEditorUses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("company")
    static CompanyObject company(final DataFetchingEnvironment env,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyCompany company;

        try {
            var commandForm = PartyUtil.getHome().getGetCompanyForm();

            commandForm.setCompanyName(companyName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            company = CDI.current().select(GetCompanyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return company == null ? null : new CompanyObject(company);
    }

    @GraphQLField
    @GraphQLName("companies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CompanyObject> companies(final DataFetchingEnvironment env) {
        CountingPaginatedData<CompanyObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetCompaniesForm();
            var command = CDI.current().select(GetCompaniesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyCompanyConstants.COMPONENT_VENDOR_NAME, PartyCompanyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var companies = entities.stream()
                            .map(CompanyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, companies);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("division")
    static DivisionObject division(final DataFetchingEnvironment env,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("divisionName") final String divisionName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyDivision division;

        try {
            var commandForm = PartyUtil.getHome().getGetDivisionForm();

            commandForm.setCompanyName(companyName);
            commandForm.setDivisionName(divisionName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            division = CDI.current().select(GetDivisionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return division == null ? null : new DivisionObject(division);
    }

    @GraphQLField
    @GraphQLName("divisions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<DivisionObject> divisions(final DataFetchingEnvironment env,
            @GraphQLName("companyName") @GraphQLNonNull final String companyName) {
        CountingPaginatedData<DivisionObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetDivisionsForm();
            var command = CDI.current().select(GetDivisionsCommand.class).get();

            commandForm.setCompanyName(companyName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyDivisionConstants.COMPONENT_VENDOR_NAME, PartyDivisionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var divisions = entities.stream()
                            .map(DivisionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, divisions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("department")
    static DepartmentObject department(final DataFetchingEnvironment env,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("divisionName") final String divisionName,
            @GraphQLName("departmentName") final String departmentName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyDepartment department;

        try {
            var commandForm = PartyUtil.getHome().getGetDepartmentForm();

            commandForm.setCompanyName(companyName);
            commandForm.setDivisionName(divisionName);
            commandForm.setDepartmentName(departmentName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            department = CDI.current().select(GetDepartmentCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return department == null ? null : new DepartmentObject(department);
    }

    @GraphQLField
    @GraphQLName("departments")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<DepartmentObject> departments(final DataFetchingEnvironment env,
            @GraphQLName("companyName") @GraphQLNonNull final String companyName,
            @GraphQLName("divisionName") final String divisionName) {
        CountingPaginatedData<DepartmentObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetDepartmentsForm();
            var command = CDI.current().select(GetDepartmentsCommand.class).get();

            commandForm.setCompanyName(companyName);
            commandForm.setDivisionName(divisionName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyDepartmentConstants.COMPONENT_VENDOR_NAME, PartyDepartmentConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var departments = entities.stream()
                            .map(DepartmentObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, departments);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("warehouseType")
    static WarehouseTypeObject warehouseType(final DataFetchingEnvironment env,
            @GraphQLName("warehouseTypeName") final String warehouseTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        WarehouseType warehouseType;

        try {
            var commandForm = WarehouseUtil.getHome().getGetWarehouseTypeForm();

            commandForm.setWarehouseTypeName(warehouseTypeName);
            commandForm.setUuid(id);

            warehouseType = CDI.current().select(GetWarehouseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return warehouseType == null ? null : new WarehouseTypeObject(warehouseType);
    }

    @GraphQLField
    @GraphQLName("warehouseTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WarehouseTypeObject> warehouseTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<WarehouseTypeObject> data;

        try {
            var commandForm = WarehouseUtil.getHome().getGetWarehouseTypesForm();
            var command = CDI.current().select(GetWarehouseTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WarehouseTypeConstants.COMPONENT_VENDOR_NAME, WarehouseTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var warehouseTypes = entities.stream()
                            .map(WarehouseTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, warehouseTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("warehouse")
    static WarehouseObject warehouse(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("id") @GraphQLID final String id) {
        Warehouse warehouse;

        try {
            var commandForm = WarehouseUtil.getHome().getGetWarehouseForm();

            commandForm.setWarehouseName(warehouseName);
            commandForm.setPartyName(partyName);
            commandForm.setUuid(id);

            warehouse = CDI.current().select(GetWarehouseCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return warehouse == null ? null : new WarehouseObject(warehouse);
    }

    @GraphQLField
    @GraphQLName("warehouses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WarehouseObject> warehouses(final DataFetchingEnvironment env) {
        CountingPaginatedData<WarehouseObject> data;

        try {
            var commandForm = WarehouseUtil.getHome().getGetWarehousesForm();
            var command = CDI.current().select(GetWarehousesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WarehouseConstants.COMPONENT_VENDOR_NAME, WarehouseConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var warehouses = entities.stream()
                            .map(WarehouseObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, warehouses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("locationUseType")
    static LocationUseTypeObject locationUseType(final DataFetchingEnvironment env,
            @GraphQLName("locationUseTypeName") final String locationUseTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        LocationUseType locationUseType;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationUseTypeForm();

            commandForm.setLocationUseTypeName(locationUseTypeName);
            commandForm.setUuid(id);

            locationUseType = CDI.current().select(GetLocationUseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return locationUseType == null ? null : new LocationUseTypeObject(locationUseType);
    }

    @GraphQLField
    @GraphQLName("locationUseTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LocationUseTypeObject> locationUseTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<LocationUseTypeObject> data;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationUseTypesForm();
            var command = CDI.current().select(GetLocationUseTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LocationUseTypeConstants.COMPONENT_VENDOR_NAME, LocationUseTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var locationUseTypes = entities.stream()
                            .map(LocationUseTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, locationUseTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryLocation")
    static InventoryLocationObject inventoryLocation(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationName") @GraphQLNonNull final String locationName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName) {
        InventoryLocation inventoryLocation;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLocationForm();

            commandForm.setPartyName(partyName);
            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationName(locationName);
            commandForm.setItemName(itemName);

            inventoryLocation = CDI.current().select(GetInventoryLocationCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryLocation == null ? null : new InventoryLocationObject(inventoryLocation);
    }

    @GraphQLField
    @GraphQLName("inventoryLocations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryLocationObject> inventoryLocations(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationName") final String locationName,
            @GraphQLName("ownerPartyName") final String ownerPartyName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("unitOfMeasureKindName") final String unitOfMeasureKindName,
            @GraphQLName("unitOfMeasureTypeName") final String unitOfMeasureTypeName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName) {
        CountingPaginatedData<InventoryLocationObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLocationsForm();
            var command = CDI.current().select(GetInventoryLocationsCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationName(locationName);
            commandForm.setOwnerPartyName(ownerPartyName);
            commandForm.setItemName(itemName);
            commandForm.setUnitOfMeasureKindName(unitOfMeasureKindName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setInventoryConditionName(inventoryConditionName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryLocationConstants.COMPONENT_VENDOR_NAME,
                        InventoryLocationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var inventoryLocations = entities.stream()
                            .map(InventoryLocationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryLocations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryLayerBucket")
    static InventoryLayerBucketObject inventoryLayerBucket(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("inventoryConditionName") @GraphQLNonNull final String inventoryConditionName,
            @GraphQLName("inventoryLayerSequence") @GraphQLNonNull final String inventoryLayerSequence,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("inventoryBucketTypeName") @GraphQLNonNull final String inventoryBucketTypeName) {
        InventoryLayerBucket inventoryLayerBucket;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLayerBucketForm();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryLayerSequence(inventoryLayerSequence);
            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);

            inventoryLayerBucket = CDI.current().select(GetInventoryLayerBucketCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryLayerBucket == null ? null : new InventoryLayerBucketObject(inventoryLayerBucket);
    }

    @GraphQLField
    @GraphQLName("inventoryLayerBuckets")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryLayerBucketObject> inventoryLayerBuckets(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("companyName") final String companyName,
            @GraphQLName("inventoryConditionName") final String inventoryConditionName,
            @GraphQLName("inventoryLayerSequence") final String inventoryLayerSequence,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("inventoryBucketTypeName") final String inventoryBucketTypeName) {
        CountingPaginatedData<InventoryLayerBucketObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLayerBucketsForm();
            var command = CDI.current().select(GetInventoryLayerBucketsCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setCompanyName(companyName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryLayerSequence(inventoryLayerSequence);
            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryLayerBucketConstants.COMPONENT_VENDOR_NAME,
                        InventoryLayerBucketConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var inventoryLayerBuckets = entities.stream()
                            .map(InventoryLayerBucketObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryLayerBuckets);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryLocationBucket")
    static InventoryLocationBucketObject inventoryLocationBucket(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationName") @GraphQLNonNull final String locationName,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("inventoryBucketTypeName") @GraphQLNonNull final String inventoryBucketTypeName) {
        InventoryLocationBucket inventoryLocationBucket;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLocationBucketForm();

            commandForm.setPartyName(partyName);
            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationName(locationName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);

            inventoryLocationBucket = CDI.current().select(GetInventoryLocationBucketCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryLocationBucket == null ? null : new InventoryLocationBucketObject(inventoryLocationBucket);
    }

    @GraphQLField
    @GraphQLName("inventoryLocationBuckets")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryLocationBucketObject> inventoryLocationBuckets(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationName") final String locationName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("inventoryBucketTypeName") final String inventoryBucketTypeName) {
        CountingPaginatedData<InventoryLocationBucketObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLocationBucketsForm();
            var command = CDI.current().select(GetInventoryLocationBucketsCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationName(locationName);
            commandForm.setItemName(itemName);
            commandForm.setInventoryBucketTypeName(inventoryBucketTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryLocationBucketConstants.COMPONENT_VENDOR_NAME,
                        InventoryLocationBucketConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var inventoryLocationBuckets = entities.stream()
                            .map(InventoryLocationBucketObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryLocationBuckets);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("inventoryLocationGroup")
    static InventoryLocationGroupObject inventoryLocationGroup(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("inventoryLocationGroupName") final String inventoryLocationGroupName) {
        InventoryLocationGroup inventoryLocationGroup;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLocationGroupForm();

            commandForm.setWarehouseName(warehouseName);
            commandForm.setInventoryLocationGroupName(inventoryLocationGroupName);

            inventoryLocationGroup = CDI.current().select(GetInventoryLocationGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return inventoryLocationGroup == null ? null : new InventoryLocationGroupObject(inventoryLocationGroup);
    }

    @GraphQLField
    @GraphQLName("inventoryLocationGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<InventoryLocationGroupObject> inventoryLocationGroups(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName) {
        CountingPaginatedData<InventoryLocationGroupObject> data;

        try {
            var commandForm = InventoryUtil.getHome().getGetInventoryLocationGroupsForm();
            var command = CDI.current().select(GetInventoryLocationGroupsCommand.class).get();

            commandForm.setWarehouseName(warehouseName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, InventoryLocationGroupConstants.COMPONENT_VENDOR_NAME, InventoryLocationGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var inventoryLocationGroups = entities.stream()
                            .map(InventoryLocationGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, inventoryLocationGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("locationType")
    static LocationTypeObject locationType(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationTypeName") final String locationTypeName) {
        LocationType locationType;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationTypeForm();

            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationTypeName(locationTypeName);

            locationType = CDI.current().select(GetLocationTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return locationType == null ? null : new LocationTypeObject(locationType);
    }

    @GraphQLField
    @GraphQLName("locationTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LocationTypeObject> locationTypes(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName) {
        CountingPaginatedData<LocationTypeObject> data;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationTypesForm();
            var command = CDI.current().select(GetLocationTypesCommand.class).get();

            commandForm.setWarehouseName(warehouseName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LocationTypeConstants.COMPONENT_VENDOR_NAME, LocationTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var locationTypes = entities.stream()
                            .map(LocationTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, locationTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("locationNameElement")
    static LocationNameElementObject locationNameElement(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationTypeName") final String locationTypeName,
            @GraphQLName("locationNameElementName") final String locationNameElementName) {
        LocationNameElement locationNameElement;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationNameElementForm();

            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationTypeName(locationTypeName);
            commandForm.setLocationNameElementName(locationNameElementName);

            locationNameElement = CDI.current().select(GetLocationNameElementCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return locationNameElement == null ? null : new LocationNameElementObject(locationNameElement);
    }

    @GraphQLField
    @GraphQLName("locationNameElements")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LocationNameElementObject> locationNameElements(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationTypeName") final String locationTypeName) {
        CountingPaginatedData<LocationNameElementObject> data;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationNameElementsForm();
            var command = CDI.current().select(GetLocationNameElementsCommand.class).get();

            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationTypeName(locationTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LocationNameElementConstants.COMPONENT_VENDOR_NAME, LocationNameElementConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var locationNameElements = entities.stream()
                            .map(LocationNameElementObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, locationNameElements);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("location")
    static LocationObject location(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName,
            @GraphQLName("locationName") final String locationName) {
        Location location;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationForm();

            commandForm.setWarehouseName(warehouseName);
            commandForm.setLocationName(locationName);

            location = CDI.current().select(GetLocationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return location == null ? null : new LocationObject(location);
    }

    @GraphQLField
    @GraphQLName("locations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LocationObject> locations(final DataFetchingEnvironment env,
            @GraphQLName("warehouseName") final String warehouseName) {
        CountingPaginatedData<LocationObject> data;

        try {
            var commandForm = WarehouseUtil.getHome().getGetLocationsForm();
            var command = CDI.current().select(GetLocationsCommand.class).get();

            commandForm.setWarehouseName(warehouseName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LocationConstants.COMPONENT_VENDOR_NAME, LocationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var locations = entities.stream()
                            .map(LocationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, locations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("cancellationKind")
    static CancellationKindObject cancellationKind(final DataFetchingEnvironment env,
            @GraphQLName("cancellationKindName") final String cancellationKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        CancellationKind cancellationKind;

        try {
            var commandForm = CancellationPolicyUtil.getHome().getGetCancellationKindForm();

            commandForm.setCancellationKindName(cancellationKindName);
            commandForm.setUuid(id);

            cancellationKind = CDI.current().select(GetCancellationKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return cancellationKind == null ? null : new CancellationKindObject(cancellationKind);
    }

    @GraphQLField
    @GraphQLName("cancellationKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CancellationKindObject> cancellationKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<CancellationKindObject> data;

        try {
            var commandForm = CancellationPolicyUtil.getHome().getGetCancellationKindsForm();
            var command = CDI.current().select(GetCancellationKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CancellationKindConstants.COMPONENT_VENDOR_NAME, CancellationKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var cancellationKinds = entities.stream()
                            .map(CancellationKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, cancellationKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("cancellationPolicy")
    static CancellationPolicyObject cancellationPolicy(final DataFetchingEnvironment env,
            @GraphQLName("cancellationKindName") final String cancellationKindName,
            @GraphQLName("cancellationPolicyName") final String cancellationPolicyName,
            @GraphQLName("id") @GraphQLID final String id) {
        CancellationPolicy cancellationPolicy;

        try {
            var commandForm = CancellationPolicyUtil.getHome().getGetCancellationPolicyForm();

            commandForm.setCancellationKindName(cancellationKindName);
            commandForm.setCancellationPolicyName(cancellationPolicyName);
            commandForm.setUuid(id);

            cancellationPolicy = CDI.current().select(GetCancellationPolicyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return cancellationPolicy == null ? null : new CancellationPolicyObject(cancellationPolicy);
    }

    @GraphQLField
    @GraphQLName("cancellationPolicies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CancellationPolicyObject> cancellationPolicies(final DataFetchingEnvironment env,
            @GraphQLName("cancellationKindName") final String cancellationKindName) {
        CountingPaginatedData<CancellationPolicyObject> data;

        try {
            var commandForm = CancellationPolicyUtil.getHome().getGetCancellationPoliciesForm();
            var command = CDI.current().select(GetCancellationPoliciesCommand.class).get();

            commandForm.setCancellationKindName(cancellationKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CancellationPolicyConstants.COMPONENT_VENDOR_NAME, CancellationPolicyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var cancellationPolicies = entities.stream()
                            .map(CancellationPolicyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, cancellationPolicies);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("returnKind")
    static ReturnKindObject returnKind(final DataFetchingEnvironment env,
            @GraphQLName("returnKindName") final String returnKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        ReturnKind returnKind;

        try {
            var commandForm = ReturnPolicyUtil.getHome().getGetReturnKindForm();

            commandForm.setReturnKindName(returnKindName);
            commandForm.setUuid(id);

            returnKind = CDI.current().select(GetReturnKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return returnKind == null ? null : new ReturnKindObject(returnKind);
    }

    @GraphQLField
    @GraphQLName("returnKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ReturnKindObject> returnKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<ReturnKindObject> data;

        try {
            var commandForm = ReturnPolicyUtil.getHome().getGetReturnKindsForm();
            var command = CDI.current().select(GetReturnKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ReturnKindConstants.COMPONENT_VENDOR_NAME, ReturnKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var returnKinds = entities.stream()
                            .map(ReturnKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, returnKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("returnPolicy")
    static ReturnPolicyObject returnPolicy(final DataFetchingEnvironment env,
            @GraphQLName("returnKindName") final String returnKindName,
            @GraphQLName("returnPolicyName") final String returnPolicyName,
            @GraphQLName("id") @GraphQLID final String id) {
        ReturnPolicy returnPolicy;

        try {
            var commandForm = ReturnPolicyUtil.getHome().getGetReturnPolicyForm();

            commandForm.setReturnKindName(returnKindName);
            commandForm.setReturnPolicyName(returnPolicyName);
            commandForm.setUuid(id);

            returnPolicy = CDI.current().select(GetReturnPolicyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return returnPolicy == null ? null : new ReturnPolicyObject(returnPolicy);
    }

    @GraphQLField
    @GraphQLName("returnPolicies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ReturnPolicyObject> returnPolicies(final DataFetchingEnvironment env,
            @GraphQLName("returnKindName") final String returnKindName) {
        CountingPaginatedData<ReturnPolicyObject> data;

        try {
            var commandForm = ReturnPolicyUtil.getHome().getGetReturnPoliciesForm();
            var command = CDI.current().select(GetReturnPoliciesCommand.class).get();

            commandForm.setReturnKindName(returnKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ReturnPolicyConstants.COMPONENT_VENDOR_NAME, ReturnPolicyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var returnPolicies = entities.stream()
                            .map(ReturnPolicyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, returnPolicies);
                }
            }
        } catch(NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("item")
    static ItemObject item(final DataFetchingEnvironment env,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("itemNameOrAlias") final String itemNameOrAlias,
            @GraphQLName("id") @GraphQLID final String id) {
        Item item;

        try {
            var commandForm = ItemUtil.getHome().getGetItemForm();

            commandForm.setItemName(itemName);
            commandForm.setItemNameOrAlias(itemNameOrAlias);
            commandForm.setUuid(id);

            item = CDI.current().select(GetItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return item == null ? null : new ItemObject(item);
    }

    @GraphQLField
    @GraphQLName("items")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemObject> items(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemsForm();
            var command = CDI.current().select(GetItemsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemConstants.COMPONENT_VENDOR_NAME, ItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var items = entities.stream()
                            .map(ItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, items);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemUnitOfMeasureType")
    static ItemUnitOfMeasureTypeObject itemUnitOfMeasureType(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("unitOfMeasureTypeName") @GraphQLNonNull final String unitOfMeasureTypeName) {
        ItemUnitOfMeasureType itemUnitOfMeasureType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemUnitOfMeasureTypeForm();

            commandForm.setItemName(itemName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);

            itemUnitOfMeasureType = CDI.current().select(GetItemUnitOfMeasureTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemUnitOfMeasureType == null ? null : new ItemUnitOfMeasureTypeObject(itemUnitOfMeasureType);
    }

    @GraphQLField
    @GraphQLName("itemUnitOfMeasureTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemUnitOfMeasureTypeObject> itemUnitOfMeasureTypes(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName) {
        CountingPaginatedData<ItemUnitOfMeasureTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemUnitOfMeasureTypesForm();
            var command = CDI.current().select(GetItemUnitOfMeasureTypesCommand.class).get();

            commandForm.setItemName(itemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemUnitOfMeasureTypeConstants.COMPONENT_VENDOR_NAME, ItemUnitOfMeasureTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemUnitOfMeasureTypeObjects = entities.stream()
                            .map(ItemUnitOfMeasureTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemUnitOfMeasureTypeObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }


    @GraphQLField
    @GraphQLName("itemDescription")
    static ItemDescriptionObject itemDescription(final DataFetchingEnvironment env,
            @GraphQLName("itemDescriptionTypeName") final String itemDescriptionTypeName,
            @GraphQLName("itemName") final String itemName,
            @GraphQLName("languageIsoName") final String languageIsoName,
            @GraphQLName("id") @GraphQLID final String id,
            @GraphQLName("referrer") final String referrer) {
        ItemDescription itemDescription;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionForm();

            commandForm.setItemDescriptionTypeName(itemDescriptionTypeName);
            commandForm.setItemName(itemName);
            commandForm.setLanguageIsoName(languageIsoName);
            commandForm.setUuid(id);
            commandForm.setReferrer(referrer);

            itemDescription = CDI.current().select(GetItemDescriptionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemDescription == null ? null : new ItemDescriptionObject(itemDescription);
    }

    @GraphQLField
    @GraphQLName("itemDescriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemDescriptionObject> itemDescriptions(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("itemDescriptionTypeUseTypeName") final String itemDescriptionTypeUseTypeName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<ItemDescriptionObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionsForm();
            var command = CDI.current().select(GetItemDescriptionsCommand.class).get();

            commandForm.setItemName(itemName);
            commandForm.setItemDescriptionTypeUseTypeName(itemDescriptionTypeUseTypeName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemDescriptionConstants.COMPONENT_VENDOR_NAME, ItemDescriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var limitOffset = objectLimiter.getLimitOffset();
                    var limitCount = objectLimiter.getLimitCount();

                    Collection<ItemDescription> limitedEntities;
                    if(itemDescriptionTypeUseTypeName != null) {
                        // A Limit must be manually applied.
                        limitedEntities = entities.stream()
                                .skip(limitOffset)
                                .limit(limitCount)
                                .toList();
                    } else {
                        // A Limit was applied in the SQL Query.
                        limitedEntities = entities;
                    }

                    var itemDescriptions = limitedEntities.stream()
                            .skip(limitOffset)
                            .limit(limitCount)
                            .map(ItemDescriptionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(limitedEntities.size())));

                    data = new CountedObjects<>(objectLimiter, itemDescriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemType")
    static ItemTypeObject itemType(final DataFetchingEnvironment env,
            @GraphQLName("itemTypeName") final String itemTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemType itemType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemTypeForm();

            commandForm.setItemTypeName(itemTypeName);
            commandForm.setUuid(id);

            itemType = CDI.current().select(GetItemTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemType == null ? null : new ItemTypeObject(itemType);
    }

    @GraphQLField
    @GraphQLName("itemTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemTypeObject> itemTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemTypesForm();
            var command = CDI.current().select(GetItemTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemTypeConstants.COMPONENT_VENDOR_NAME, ItemTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemTypes = entities.stream()
                            .map(ItemTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemUseType")
    static ItemUseTypeObject itemUseType(final DataFetchingEnvironment env,
            @GraphQLName("itemUseTypeName") final String itemUseTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemUseType itemUseType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemUseTypeForm();

            commandForm.setItemUseTypeName(itemUseTypeName);
            commandForm.setUuid(id);

            itemUseType = CDI.current().select(GetItemUseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemUseType == null ? null : new ItemUseTypeObject(itemUseType);
    }

    @GraphQLField
    @GraphQLName("itemUseTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemUseTypeObject> itemUseTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemUseTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemUseTypesForm();
            var command = CDI.current().select(GetItemUseTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemUseTypeConstants.COMPONENT_VENDOR_NAME, ItemUseTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemUseTypes = entities.stream()
                            .map(ItemUseTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemUseTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemPriceType")
    static ItemPriceTypeObject itemPriceType(final DataFetchingEnvironment env,
            @GraphQLName("itemPriceTypeName") final String itemPriceTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemPriceType itemPriceType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemPriceTypeForm();

            commandForm.setItemPriceTypeName(itemPriceTypeName);
            commandForm.setUuid(id);

            itemPriceType = CDI.current().select(GetItemPriceTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemPriceType == null ? null : new ItemPriceTypeObject(itemPriceType);
    }

    @GraphQLField
    @GraphQLName("itemPriceTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemPriceTypeObject> itemPriceTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemPriceTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemPriceTypesForm();
            var command = CDI.current().select(GetItemPriceTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemPriceTypeConstants.COMPONENT_VENDOR_NAME, ItemPriceTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemPriceTypes = entities.stream()
                            .map(ItemPriceTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemPriceTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemDeliveryType")
    static ItemDeliveryTypeObject itemDeliveryType(final DataFetchingEnvironment env,
            @GraphQLName("itemDeliveryTypeName") final String itemDeliveryTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemDeliveryType itemDeliveryType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDeliveryTypeForm();

            commandForm.setItemDeliveryTypeName(itemDeliveryTypeName);
            commandForm.setUuid(id);

            itemDeliveryType = CDI.current().select(GetItemDeliveryTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemDeliveryType == null ? null : new ItemDeliveryTypeObject(itemDeliveryType);
    }

    @GraphQLField
    @GraphQLName("itemDeliveryTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemDeliveryTypeObject> itemDeliveryTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemDeliveryTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDeliveryTypesForm();
            var command = CDI.current().select(GetItemDeliveryTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemDeliveryTypeConstants.COMPONENT_VENDOR_NAME, ItemDeliveryTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemDeliveryTypes = entities.stream()
                            .map(ItemDeliveryTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemDeliveryTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemInventoryType")
    static ItemInventoryTypeObject itemInventoryType(final DataFetchingEnvironment env,
            @GraphQLName("itemInventoryTypeName") final String itemInventoryTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemInventoryType itemInventoryType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemInventoryTypeForm();

            commandForm.setItemInventoryTypeName(itemInventoryTypeName);
            commandForm.setUuid(id);

            itemInventoryType = CDI.current().select(GetItemInventoryTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemInventoryType == null ? null : new ItemInventoryTypeObject(itemInventoryType);
    }

    @GraphQLField
    @GraphQLName("itemInventoryTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemInventoryTypeObject> itemInventoryTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemInventoryTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemInventoryTypesForm();
            var command = CDI.current().select(GetItemInventoryTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemInventoryTypeConstants.COMPONENT_VENDOR_NAME, ItemInventoryTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemInventoryTypes = entities.stream()
                            .map(ItemInventoryTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemInventoryTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemPrice")
    static ItemPriceObject itemPrice(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName,
            @GraphQLName("inventoryConditionName") @GraphQLNonNull final String inventoryConditionName,
            @GraphQLName("unitOfMeasureTypeName") @GraphQLNonNull final String unitOfMeasureTypeName,
            @GraphQLName("currencyIsoName") @GraphQLNonNull final String currencyIsoName) {
        ItemPrice itemPrice;

        try {
            var commandForm = ItemUtil.getHome().getGetItemPriceForm();

            commandForm.setItemName(itemName);
            commandForm.setInventoryConditionName(inventoryConditionName);
            commandForm.setUnitOfMeasureTypeName(unitOfMeasureTypeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            itemPrice = CDI.current().select(GetItemPriceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemPrice == null ? null : new ItemPriceObject(itemPrice);
    }

    @GraphQLField
    @GraphQLName("itemPrices")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemPriceObject> itemPrices(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName) {
        CountingPaginatedData<ItemPriceObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemPricesForm();
            var command = CDI.current().select(GetItemPricesCommand.class).get();

            commandForm.setItemName(itemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemPriceConstants.COMPONENT_VENDOR_NAME, ItemPriceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemPriceObjects = entities.stream()
                            .map(ItemPriceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemPriceObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemAliasChecksumType")
    static ItemAliasChecksumTypeObject itemAliasChecksumType(final DataFetchingEnvironment env,
            @GraphQLName("itemAliasChecksumTypeName") final String itemAliasChecksumTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemAliasChecksumType itemAliasChecksumType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemAliasChecksumTypeForm();

            commandForm.setItemAliasChecksumTypeName(itemAliasChecksumTypeName);
            commandForm.setUuid(id);

            itemAliasChecksumType = CDI.current().select(GetItemAliasChecksumTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemAliasChecksumType == null ? null : new ItemAliasChecksumTypeObject(itemAliasChecksumType);
    }

    @GraphQLField
    @GraphQLName("itemAliasChecksumTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemAliasChecksumTypeObject> itemAliasChecksumTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemAliasChecksumTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemAliasChecksumTypesForm();
            var command = CDI.current().select(GetItemAliasChecksumTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemAliasChecksumTypeConstants.COMPONENT_VENDOR_NAME, ItemAliasChecksumTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemAliasChecksumTypes = entities.stream()
                            .map(ItemAliasChecksumTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemAliasChecksumTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemAlias")
    static ItemAliasObject itemAlias(final DataFetchingEnvironment env,
            @GraphQLName("alias") @GraphQLNonNull final String alias) {
        ItemAlias itemAlias;

        try {
            var commandForm = ItemUtil.getHome().getGetItemAliasForm();

            commandForm.setAlias(alias);

            itemAlias = CDI.current().select(GetItemAliasCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemAlias == null ? null : new ItemAliasObject(itemAlias);
    }

    @GraphQLField
    @GraphQLName("itemAliases")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemAliasObject> itemAliases(final DataFetchingEnvironment env,
            @GraphQLName("itemName") @GraphQLNonNull final String itemName) {
        CountingPaginatedData<ItemAliasObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemAliasesForm();
            var command = CDI.current().select(GetItemAliasesCommand.class).get();

            commandForm.setItemName(itemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemAliasConstants.COMPONENT_VENDOR_NAME, ItemAliasConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemAliasObjects = entities.stream()
                            .map(ItemAliasObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemAliasObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemCategory")
    static ItemCategoryObject itemCategory(final DataFetchingEnvironment env,
            @GraphQLName("itemCategoryName") final String itemCategoryName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemCategory itemCategory;

        try {
            var commandForm = ItemUtil.getHome().getGetItemCategoryForm();

            commandForm.setItemCategoryName(itemCategoryName);
            commandForm.setUuid(id);

            itemCategory = CDI.current().select(GetItemCategoryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemCategory == null ? null : new ItemCategoryObject(itemCategory);
    }

    @GraphQLField
    @GraphQLName("itemCategories")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemCategoryObject> itemCategories(final DataFetchingEnvironment env,
            @GraphQLName("parentItemCategoryName") final String parentItemCategoryName) {
        CountingPaginatedData<ItemCategoryObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemCategoriesForm();
            var command = CDI.current().select(GetItemCategoriesCommand.class).get();

            commandForm.setParentItemCategoryName(parentItemCategoryName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemCategoryConstants.COMPONENT_VENDOR_NAME, ItemCategoryConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemCategories = entities.stream()
                            .map(ItemCategoryObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemCategories);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemAccountingCategory")
    static ItemAccountingCategoryObject itemAccountingCategory(final DataFetchingEnvironment env,
            @GraphQLName("itemAccountingCategoryName") final String itemAccountingCategoryName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemAccountingCategory itemAccountingCategory;

        try {
            var commandForm = AccountingUtil.getHome().getGetItemAccountingCategoryForm();

            commandForm.setItemAccountingCategoryName(itemAccountingCategoryName);
            commandForm.setUuid(id);

            itemAccountingCategory = CDI.current().select(GetItemAccountingCategoryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemAccountingCategory == null ? null : new ItemAccountingCategoryObject(itemAccountingCategory);
    }

    @GraphQLField
    @GraphQLName("itemAccountingCategories")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemAccountingCategoryObject> itemAccountingCategories(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemAccountingCategoryObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetItemAccountingCategoriesForm();
            var command = CDI.current().select(GetItemAccountingCategoriesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemAccountingCategoryConstants.COMPONENT_VENDOR_NAME, ItemAccountingCategoryConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemAccountingCategories = entities.stream()
                            .map(ItemAccountingCategoryObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemAccountingCategories);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("glAccount")
    static GlAccountObject glAccount(final DataFetchingEnvironment env,
            @GraphQLName("glAccountName") final String glAccountName,
            @GraphQLName("id") @GraphQLID final String id) {
        GlAccount glAccount;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountForm();

            commandForm.setGlAccountName(glAccountName);
            commandForm.setUuid(id);

            glAccount = CDI.current().select(GetGlAccountCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return glAccount == null ? null : new GlAccountObject(glAccount);
    }

    @GraphQLField
    @GraphQLName("glAccounts")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GlAccountObject> glAccounts(final DataFetchingEnvironment env,
            @GraphQLName("glAccountCategoryName") final String glAccountCategoryName) {
        CountingPaginatedData<GlAccountObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountsForm();
            var command = CDI.current().select(GetGlAccountsCommand.class).get();

            commandForm.setGlAccountCategoryName(glAccountCategoryName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GlAccountConstants.COMPONENT_VENDOR_NAME, GlAccountConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var glAccounts = entities.stream()
                            .map(GlAccountObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, glAccounts);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("glAccountType")
    static GlAccountTypeObject glAccountType(final DataFetchingEnvironment env,
            @GraphQLName("glAccountTypeName") final String glAccountTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        GlAccountType glAccountType;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountTypeForm();

            commandForm.setGlAccountTypeName(glAccountTypeName);
            commandForm.setUuid(id);

            glAccountType = CDI.current().select(GetGlAccountTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return glAccountType == null ? null : new GlAccountTypeObject(glAccountType);
    }

    @GraphQLField
    @GraphQLName("glAccountTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GlAccountTypeObject> glAccountTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<GlAccountTypeObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountTypesForm();
            var command = CDI.current().select(GetGlAccountTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GlAccountTypeConstants.COMPONENT_VENDOR_NAME, GlAccountTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var glAccountTypes = entities.stream()
                            .map(GlAccountTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, glAccountTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("glAccountClass")
    static GlAccountClassObject glAccountClass(final DataFetchingEnvironment env,
            @GraphQLName("glAccountClassName") final String glAccountClassName,
            @GraphQLName("id") @GraphQLID final String id) {
        GlAccountClass glAccountClass;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountClassForm();

            commandForm.setGlAccountClassName(glAccountClassName);
            commandForm.setUuid(id);

            glAccountClass = CDI.current().select(GetGlAccountClassCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return glAccountClass == null ? null : new GlAccountClassObject(glAccountClass);
    }

    @GraphQLField
    @GraphQLName("glAccountClasses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GlAccountClassObject> glAccountClasses(final DataFetchingEnvironment env) {
        CountingPaginatedData<GlAccountClassObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountClassesForm();
            var command = CDI.current().select(GetGlAccountClassesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GlAccountClassConstants.COMPONENT_VENDOR_NAME, GlAccountClassConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var glAccountClasses = entities.stream()
                            .map(GlAccountClassObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, glAccountClasses);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("glAccountCategory")
    static GlAccountCategoryObject glAccountCategory(final DataFetchingEnvironment env,
            @GraphQLName("glAccountCategoryName") final String glAccountCategoryName,
            @GraphQLName("id") @GraphQLID final String id) {
        GlAccountCategory glAccountCategory;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountCategoryForm();

            commandForm.setGlAccountCategoryName(glAccountCategoryName);
            commandForm.setUuid(id);

            glAccountCategory = CDI.current().select(GetGlAccountCategoryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return glAccountCategory == null ? null : new GlAccountCategoryObject(glAccountCategory);
    }

    @GraphQLField
    @GraphQLName("glAccountCategories")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GlAccountCategoryObject> glAccountCategories(final DataFetchingEnvironment env) {
        CountingPaginatedData<GlAccountCategoryObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlAccountCategoriesForm();
            var command = CDI.current().select(GetGlAccountCategoriesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GlAccountCategoryConstants.COMPONENT_VENDOR_NAME, GlAccountCategoryConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var glAccountCategories = entities.stream()
                            .map(GlAccountCategoryObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, glAccountCategories);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("glResourceType")
    static GlResourceTypeObject glResourceType(final DataFetchingEnvironment env,
            @GraphQLName("glResourceTypeName") final String glResourceTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        GlResourceType glResourceType;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlResourceTypeForm();

            commandForm.setGlResourceTypeName(glResourceTypeName);
            commandForm.setUuid(id);

            glResourceType = CDI.current().select(GetGlResourceTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return glResourceType == null ? null : new GlResourceTypeObject(glResourceType);
    }

    @GraphQLField
    @GraphQLName("glResourceTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GlResourceTypeObject> glResourceTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<GlResourceTypeObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetGlResourceTypesForm();
            var command = CDI.current().select(GetGlResourceTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GlResourceTypeConstants.COMPONENT_VENDOR_NAME, GlResourceTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var glResourceTypes = entities.stream()
                            .map(GlResourceTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, glResourceTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemPurchasingCategory")
    static ItemPurchasingCategoryObject itemPurchasingCategory(final DataFetchingEnvironment env,
            @GraphQLName("itemPurchasingCategoryName") final String itemPurchasingCategoryName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemPurchasingCategory itemPurchasingCategory;

        try {
            var commandForm = VendorUtil.getHome().getGetItemPurchasingCategoryForm();

            commandForm.setItemPurchasingCategoryName(itemPurchasingCategoryName);
            commandForm.setUuid(id);

            itemPurchasingCategory = CDI.current().select(GetItemPurchasingCategoryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemPurchasingCategory == null ? null : new ItemPurchasingCategoryObject(itemPurchasingCategory);
    }

    @GraphQLField
    @GraphQLName("itemPurchasingCategories")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemPurchasingCategoryObject> itemPurchasingCategories(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemPurchasingCategoryObject> data;

        try {
            var commandForm = VendorUtil.getHome().getGetItemPurchasingCategoriesForm();
            var command = CDI.current().select(GetItemPurchasingCategoriesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemPurchasingCategoryConstants.COMPONENT_VENDOR_NAME, ItemPurchasingCategoryConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemPurchasingCategories = entities.stream()
                            .map(ItemPurchasingCategoryObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemPurchasingCategories);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemDescriptionType")
    static ItemDescriptionTypeObject itemDescriptionType(final DataFetchingEnvironment env,
            @GraphQLName("itemDescriptionTypeName") final String itemDescriptionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemDescriptionType itemDescriptionType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionTypeForm();

            commandForm.setItemDescriptionTypeName(itemDescriptionTypeName);
            commandForm.setUuid(id);

            itemDescriptionType = CDI.current().select(GetItemDescriptionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemDescriptionType == null ? null : new ItemDescriptionTypeObject(itemDescriptionType);
    }

    @GraphQLField
    @GraphQLName("itemDescriptionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemDescriptionTypeObject> itemDescriptionTypes(final DataFetchingEnvironment env,
            @GraphQLName("parentItemDescriptionTypeName") final String parentItemDescriptionTypeName) {
        CountingPaginatedData<ItemDescriptionTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionTypesForm();
            var command = CDI.current().select(GetItemDescriptionTypesCommand.class).get();

            commandForm.setParentItemDescriptionTypeName(parentItemDescriptionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemDescriptionTypeConstants.COMPONENT_VENDOR_NAME, ItemDescriptionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemDescriptionTypes = entities.stream()
                            .map(ItemDescriptionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemDescriptionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemImageType")
    static ItemImageTypeObject itemImageType(final DataFetchingEnvironment env,
            @GraphQLName("itemImageTypeName") final String itemImageTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemImageType itemImageType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemImageTypeForm();

            commandForm.setItemImageTypeName(itemImageTypeName);
            commandForm.setUuid(id);

            itemImageType = CDI.current().select(GetItemImageTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemImageType == null ? null : new ItemImageTypeObject(itemImageType);
    }

    @GraphQLField
    @GraphQLName("itemImageTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemImageTypeObject> itemImageTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemImageTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemImageTypesForm();
            var command = CDI.current().select(GetItemImageTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemImageTypeConstants.COMPONENT_VENDOR_NAME, ItemImageTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemImageTypes = entities.stream()
                            .map(ItemImageTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemImageTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemDescriptionTypeUseType")
    static ItemDescriptionTypeUseTypeObject itemDescriptionTypeUseType(final DataFetchingEnvironment env,
            @GraphQLName("itemDescriptionTypeUseTypeName") final String itemDescriptionTypeUseTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemDescriptionTypeUseType itemDescriptionTypeUseType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionTypeUseTypeForm();

            commandForm.setItemDescriptionTypeUseTypeName(itemDescriptionTypeUseTypeName);
            commandForm.setUuid(id);

            itemDescriptionTypeUseType = CDI.current().select(GetItemDescriptionTypeUseTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemDescriptionTypeUseType == null ? null : new ItemDescriptionTypeUseTypeObject(itemDescriptionTypeUseType);
    }

    @GraphQLField
    @GraphQLName("itemDescriptionTypeUseTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemDescriptionTypeUseTypeObject> itemDescriptionTypeUseTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemDescriptionTypeUseTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionTypeUseTypesForm();
            var command = CDI.current().select(GetItemDescriptionTypeUseTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemDescriptionTypeUseTypeConstants.COMPONENT_VENDOR_NAME, ItemDescriptionTypeUseTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemDescriptionTypeUseTypes = entities.stream()
                            .map(ItemDescriptionTypeUseTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemDescriptionTypeUseTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemDescriptionTypeUse")
    static ItemDescriptionTypeUseObject itemDescriptionTypeUse(final DataFetchingEnvironment env,
            @GraphQLName("itemDescriptionTypeUseTypeName") @GraphQLNonNull final String itemDescriptionTypeUseTypeName,
            @GraphQLName("itemDescriptionTypeName") @GraphQLNonNull final String itemDescriptionTypeName) {
        ItemDescriptionTypeUse itemDescriptionTypeUse;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionTypeUseForm();

            commandForm.setItemDescriptionTypeUseTypeName(itemDescriptionTypeUseTypeName);
            commandForm.setItemDescriptionTypeName(itemDescriptionTypeName);

            itemDescriptionTypeUse = CDI.current().select(GetItemDescriptionTypeUseCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemDescriptionTypeUse == null ? null : new ItemDescriptionTypeUseObject(itemDescriptionTypeUse);
    }

    @GraphQLField
    @GraphQLName("itemDescriptionTypeUses")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemDescriptionTypeUseObject> itemDescriptionTypeUses(final DataFetchingEnvironment env,
            @GraphQLName("itemDescriptionTypeUseTypeName") final String itemDescriptionTypeUseTypeName,
            @GraphQLName("itemDescriptionTypeName") final String itemDescriptionTypeName) {
        CountingPaginatedData<ItemDescriptionTypeUseObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemDescriptionTypeUsesForm();
            var command = CDI.current().select(GetItemDescriptionTypeUsesCommand.class).get();

            commandForm.setItemDescriptionTypeUseTypeName(itemDescriptionTypeUseTypeName);
            commandForm.setItemDescriptionTypeName(itemDescriptionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, com.echothree.model.data.item.common.ItemDescriptionTypeUseConstants.COMPONENT_VENDOR_NAME, com.echothree.model.data.item.common.ItemDescriptionTypeUseConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var objects = entities.stream()
                            .map(ItemDescriptionTypeUseObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, objects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemAliasType")
    static ItemAliasTypeObject itemAliasType(final DataFetchingEnvironment env,
            @GraphQLName("itemAliasTypeName") final String itemAliasTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemAliasType itemAliasType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemAliasTypeForm();

            commandForm.setItemAliasTypeName(itemAliasTypeName);
            commandForm.setUuid(id);

            itemAliasType = CDI.current().select(GetItemAliasTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemAliasType == null ? null : new ItemAliasTypeObject(itemAliasType);
    }

    @GraphQLField
    @GraphQLName("itemAliasTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemAliasTypeObject> itemAliasTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemAliasTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemAliasTypesForm();
            var command = CDI.current().select(GetItemAliasTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemAliasTypeConstants.COMPONENT_VENDOR_NAME, ItemAliasTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemAliasTypes = entities.stream()
                            .map(ItemAliasTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemWeightType")
    static ItemWeightTypeObject itemWeightType(final DataFetchingEnvironment env,
            @GraphQLName("itemWeightTypeName") final String itemWeightTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemWeightType itemWeightType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemWeightTypeForm();

            commandForm.setItemWeightTypeName(itemWeightTypeName);
            commandForm.setUuid(id);

            itemWeightType = CDI.current().select(GetItemWeightTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemWeightType == null ? null : new ItemWeightTypeObject(itemWeightType);
    }

    @GraphQLField
    @GraphQLName("itemWeightTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemWeightTypeObject> itemWeightTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemWeightTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemWeightTypesForm();
            var command = CDI.current().select(GetItemWeightTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemWeightTypeConstants.COMPONENT_VENDOR_NAME, ItemWeightTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemWeightTypes = entities.stream()
                            .map(ItemWeightTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemWeightTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("itemVolumeType")
    static ItemVolumeTypeObject itemVolumeType(final DataFetchingEnvironment env,
            @GraphQLName("itemVolumeTypeName") final String itemVolumeTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ItemVolumeType itemVolumeType;

        try {
            var commandForm = ItemUtil.getHome().getGetItemVolumeTypeForm();

            commandForm.setItemVolumeTypeName(itemVolumeTypeName);
            commandForm.setUuid(id);

            itemVolumeType = CDI.current().select(GetItemVolumeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return itemVolumeType == null ? null : new ItemVolumeTypeObject(itemVolumeType);
    }

    @GraphQLField
    @GraphQLName("itemVolumeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ItemVolumeTypeObject> itemVolumeTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ItemVolumeTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetItemVolumeTypesForm();
            var command = CDI.current().select(GetItemVolumeTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ItemVolumeTypeConstants.COMPONENT_VENDOR_NAME, ItemVolumeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var itemVolumeTypes = entities.stream()
                            .map(ItemVolumeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, itemVolumeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("relatedItemType")
    static RelatedItemTypeObject relatedItemType(final DataFetchingEnvironment env,
            @GraphQLName("relatedItemTypeName") final String relatedItemTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        RelatedItemType relatedItemType;

        try {
            var commandForm = ItemUtil.getHome().getGetRelatedItemTypeForm();

            commandForm.setRelatedItemTypeName(relatedItemTypeName);
            commandForm.setUuid(id);

            relatedItemType = CDI.current().select(GetRelatedItemTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return relatedItemType == null ? null : new RelatedItemTypeObject(relatedItemType, null);
    }

    @GraphQLField
    @GraphQLName("relatedItemTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<RelatedItemTypeObject> relatedItemTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<RelatedItemTypeObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetRelatedItemTypesForm();
            var command = CDI.current().select(GetRelatedItemTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, RelatedItemTypeConstants.COMPONENT_VENDOR_NAME, RelatedItemTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var relatedItemTypes = entities.stream()
                            .map((RelatedItemType relatedItemType) -> new RelatedItemTypeObject(relatedItemType, null))
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, relatedItemTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("relatedItem")
    static RelatedItemObject relatedItem(final DataFetchingEnvironment env,
            @GraphQLName("relatedItemTypeName") @GraphQLNonNull final String relatedItemTypeName,
            @GraphQLName("fromItemName") @GraphQLNonNull final String fromItemName,
            @GraphQLName("toItemName") @GraphQLNonNull final String toItemName) {
        RelatedItem relatedItem;

        try {
            var commandForm = ItemUtil.getHome().getGetRelatedItemForm();

            commandForm.setRelatedItemTypeName(relatedItemTypeName);
            commandForm.setFromItemName(fromItemName);
            commandForm.setToItemName(toItemName);

            relatedItem = CDI.current().select(GetRelatedItemCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return relatedItem == null ? null : new RelatedItemObject(relatedItem);
    }

    @GraphQLField
    @GraphQLName("relatedItems")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<RelatedItemObject> relatedItems(final DataFetchingEnvironment env,
            @GraphQLName("relatedItemTypeName") final String relatedItemTypeName,
            @GraphQLName("fromItemName") final String fromItemName,
            @GraphQLName("toItemName") final String toItemName) {
        CountingPaginatedData<RelatedItemObject> data;

        try {
            var commandForm = ItemUtil.getHome().getGetRelatedItemsForm();
            var command = CDI.current().select(GetRelatedItemsCommand.class).get();

            commandForm.setRelatedItemTypeName(relatedItemTypeName);
            commandForm.setFromItemName(fromItemName);
            commandForm.setToItemName(toItemName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, RelatedItemConstants.COMPONENT_VENDOR_NAME, RelatedItemConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var relatedItemObjects = entities.stream()
                            .map(RelatedItemObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, relatedItemObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("orderType")
    static OrderTypeObject orderType(final DataFetchingEnvironment env,
            @GraphQLName("orderTypeName") final String orderTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        OrderType orderType;

        try {
            var commandForm = OrderUtil.getHome().getGetOrderTypeForm();

            commandForm.setOrderTypeName(orderTypeName);
            commandForm.setUuid(id);

            orderType = CDI.current().select(GetOrderTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return orderType == null ? null : new OrderTypeObject(orderType);
    }

    @GraphQLField
    @GraphQLName("orderTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OrderTypeObject> orderTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<OrderTypeObject> data;

        try {
            var commandForm = OrderUtil.getHome().getGetOrderTypesForm();
            var command = CDI.current().select(GetOrderTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OrderTypeConstants.COMPONENT_VENDOR_NAME, OrderTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var orderTypes = entities.stream()
                            .map(OrderTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, orderTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("orderPriority")
    static OrderPriorityObject orderPriority(final DataFetchingEnvironment env,
            @GraphQLName("orderTypeName") final String orderTypeName,
            @GraphQLName("orderPriorityName") final String orderPriorityName,
            @GraphQLName("id") @GraphQLID final String id) {
        OrderPriority orderPriority;

        try {
            var commandForm = OrderUtil.getHome().getGetOrderPriorityForm();

            commandForm.setOrderTypeName(orderTypeName);
            commandForm.setOrderPriorityName(orderPriorityName);
            commandForm.setUuid(id);

            orderPriority = CDI.current().select(GetOrderPriorityCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return orderPriority == null ? null : new OrderPriorityObject(orderPriority);
    }

    @GraphQLField
    @GraphQLName("orderPriorities")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OrderPriorityObject> orderPriorities(final DataFetchingEnvironment env,
            @GraphQLName("orderTypeName") final String orderTypeName) {
        CountingPaginatedData<OrderPriorityObject> data;

        try {
            var commandForm = OrderUtil.getHome().getGetOrderPrioritiesForm();
            var command = CDI.current().select(GetOrderPrioritiesCommand.class).get();

            commandForm.setOrderTypeName(orderTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OrderPriorityConstants.COMPONENT_VENDOR_NAME, OrderPriorityConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var orderPriorities = entities.stream()
                            .map(OrderPriorityObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, orderPriorities);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("orderTimeType")
    static OrderTimeTypeObject orderTimeType(final DataFetchingEnvironment env,
            @GraphQLName("orderTypeName") final String orderTypeName,
            @GraphQLName("orderTimeTypeName") final String orderTimeTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        OrderTimeType orderTimeType;

        try {
            var commandForm = OrderUtil.getHome().getGetOrderTimeTypeForm();

            commandForm.setOrderTypeName(orderTypeName);
            commandForm.setOrderTimeTypeName(orderTimeTypeName);
            commandForm.setUuid(id);

            orderTimeType = CDI.current().select(GetOrderTimeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return orderTimeType == null ? null : new OrderTimeTypeObject(orderTimeType);
    }

    @GraphQLField
    @GraphQLName("orderTimeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<OrderTimeTypeObject> orderTimeTypes(final DataFetchingEnvironment env,
            @GraphQLName("orderTypeName") final String orderTypeName) {
        CountingPaginatedData<OrderTimeTypeObject> data;

        try {
            var commandForm = OrderUtil.getHome().getGetOrderTimeTypesForm();
            var command = CDI.current().select(GetOrderTimeTypesCommand.class).get();

            commandForm.setOrderTypeName(orderTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, OrderTimeTypeConstants.COMPONENT_VENDOR_NAME, OrderTimeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var orderTimeTypes = entities.stream()
                            .map(OrderTimeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, orderTimeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("wishlistType")
    static WishlistTypeObject wishlistType(final DataFetchingEnvironment env,
            @GraphQLName("wishlistTypeName") final String wishlistTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        WishlistType wishlistType;

        try {
            var commandForm = WishlistUtil.getHome().getGetWishlistTypeForm();

            commandForm.setWishlistTypeName(wishlistTypeName);
            commandForm.setUuid(id);

            wishlistType = CDI.current().select(GetWishlistTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return wishlistType == null ? null : new WishlistTypeObject(wishlistType);
    }

    @GraphQLField
    @GraphQLName("wishlistTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WishlistTypeObject> wishlistTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<WishlistTypeObject> data;

        try {
            var commandForm = WishlistUtil.getHome().getGetWishlistTypesForm();
            var command = CDI.current().select(GetWishlistTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WishlistTypeConstants.COMPONENT_VENDOR_NAME, WishlistTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var wishlistTypes = entities.stream()
                            .map(WishlistTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, wishlistTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("wishlistPriority")
    static WishlistPriorityObject wishlistPriority(final DataFetchingEnvironment env,
            @GraphQLName("wishlistTypeName") final String wishlistTypeName,
            @GraphQLName("wishlistPriorityName") final String wishlistPriorityName,
            @GraphQLName("id") @GraphQLID final String id) {
        WishlistPriority wishlistPriority;

        try {
            var commandForm = WishlistUtil.getHome().getGetWishlistPriorityForm();

            commandForm.setWishlistTypeName(wishlistTypeName);
            commandForm.setWishlistPriorityName(wishlistPriorityName);
            commandForm.setUuid(id);

            wishlistPriority = CDI.current().select(GetWishlistPriorityCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return wishlistPriority == null ? null : new WishlistPriorityObject(wishlistPriority);
    }

    @GraphQLField
    @GraphQLName("wishlistPriorities")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<WishlistPriorityObject> wishlistPriorities(final DataFetchingEnvironment env,
            @GraphQLName("wishlistTypeName") @GraphQLNonNull final String wishlistTypeName) {
        CountingPaginatedData<WishlistPriorityObject> data;

        try {
            var commandForm = WishlistUtil.getHome().getGetWishlistPrioritiesForm();
            var command = CDI.current().select(GetWishlistPrioritiesCommand.class).get();

            commandForm.setWishlistTypeName(wishlistTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, WishlistPriorityConstants.COMPONENT_VENDOR_NAME, WishlistPriorityConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var wishlistPriorities = entities.stream()
                            .map(WishlistPriorityObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, wishlistPriorities);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("termType")
    static TermTypeObject termType(final DataFetchingEnvironment env,
            @GraphQLName("termTypeName") final String termTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        TermType termType;

        try {
            var commandForm = TermUtil.getHome().getGetTermTypeForm();

            commandForm.setTermTypeName(termTypeName);
            commandForm.setUuid(id);

            termType = CDI.current().select(GetTermTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return termType == null ? null : new TermTypeObject(termType);
    }

    @GraphQLField
    @GraphQLName("termTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TermTypeObject> termTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<TermTypeObject> data;

        try {
            var commandForm = TermUtil.getHome().getGetTermTypesForm();
            var command = CDI.current().select(GetTermTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TermTypeConstants.COMPONENT_VENDOR_NAME, TermTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var termTypes = entities.stream()
                            .map(TermTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, termTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("term")
    static TermObject term(final DataFetchingEnvironment env,
            @GraphQLName("termName") final String termName,
            @GraphQLName("id") @GraphQLID final String id) {
        Term term;

        try {
            var commandForm = TermUtil.getHome().getGetTermForm();

            commandForm.setTermName(termName);
            commandForm.setUuid(id);

            term = CDI.current().select(GetTermCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return term == null ? null : new TermObject(term);
    }

    @GraphQLField
    @GraphQLName("terms")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TermObject> terms(final DataFetchingEnvironment env) {
        CountingPaginatedData<TermObject> data;

        try {
            var commandForm = TermUtil.getHome().getGetTermsForm();
            var command = CDI.current().select(GetTermsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TermConstants.COMPONENT_VENDOR_NAME, TermConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var terms = entities.stream()
                            .map(TermObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, terms);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("securityRoleGroup")
    static SecurityRoleGroupObject securityRoleGroup(final DataFetchingEnvironment env,
            @GraphQLName("securityRoleGroupName") final String securityRoleGroupName,
            @GraphQLName("id") @GraphQLID final String id) {
        SecurityRoleGroup securityRoleGroup;

        try {
            var commandForm = SecurityUtil.getHome().getGetSecurityRoleGroupForm();

            commandForm.setSecurityRoleGroupName(securityRoleGroupName);
            commandForm.setUuid(id);

            securityRoleGroup = CDI.current().select(GetSecurityRoleGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return securityRoleGroup == null ? null : new SecurityRoleGroupObject(securityRoleGroup);
    }

    @GraphQLField
    @GraphQLName("securityRoleGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SecurityRoleGroupObject> securityRoleGroups(final DataFetchingEnvironment env,
            @GraphQLName("parentSecurityRoleGroupName") final String parentSecurityRoleGroupName) {
        CountingPaginatedData<SecurityRoleGroupObject> data;

        try {
            var commandForm = SecurityUtil.getHome().getGetSecurityRoleGroupsForm();
            var command = CDI.current().select(GetSecurityRoleGroupsCommand.class).get();

            commandForm.setParentSecurityRoleGroupName(parentSecurityRoleGroupName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SecurityRoleGroupConstants.COMPONENT_VENDOR_NAME, SecurityRoleGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var securityRoleGroups = entities.stream()
                            .map(SecurityRoleGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, securityRoleGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("securityRole")
    static SecurityRoleObject securityRole(final DataFetchingEnvironment env,
            @GraphQLName("securityRoleGroupName") final String securityRoleGroupName,
            @GraphQLName("securityRoleName") final String securityRoleName,
            @GraphQLName("id") @GraphQLID final String id) {
        SecurityRole securityRole;

        try {
            var commandForm = SecurityUtil.getHome().getGetSecurityRoleForm();

            commandForm.setSecurityRoleGroupName(securityRoleGroupName);
            commandForm.setSecurityRoleName(securityRoleName);
            commandForm.setUuid(id);

            securityRole = CDI.current().select(GetSecurityRoleCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return securityRole == null ? null : new SecurityRoleObject(securityRole);
    }

    @GraphQLField
    @GraphQLName("securityRoles")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SecurityRoleObject> securityRoles(final DataFetchingEnvironment env,
            @GraphQLName("securityRoleGroupName") @GraphQLNonNull final String securityRoleGroupName) {
        CountingPaginatedData<SecurityRoleObject> data;

        try {
            var commandForm = SecurityUtil.getHome().getGetSecurityRolesForm();
            var command = CDI.current().select(GetSecurityRolesCommand.class).get();

            commandForm.setSecurityRoleGroupName(securityRoleGroupName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SecurityRoleConstants.COMPONENT_VENDOR_NAME, SecurityRoleConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var securityRoles = entities.stream()
                            .map(SecurityRoleObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, securityRoles);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("personalTitles")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PersonalTitleObject> personalTitles(final DataFetchingEnvironment env) {
        CountingPaginatedData<PersonalTitleObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPersonalTitlesForm();
            var command = CDI.current().select(GetPersonalTitlesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PersonalTitleConstants.COMPONENT_VENDOR_NAME, PersonalTitleConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var personalTitles = entities.stream()
                            .map(PersonalTitleObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, personalTitles);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("nameSuffixes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<NameSuffixObject> nameSuffixes(final DataFetchingEnvironment env) {
        CountingPaginatedData<NameSuffixObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetNameSuffixesForm();
            var command = CDI.current().select(GetNameSuffixesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, NameSuffixConstants.COMPONENT_VENDOR_NAME, NameSuffixConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var nameSuffixes = entities.stream()
                            .map(NameSuffixObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, nameSuffixes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("tagScope")
    static TagScopeObject tagScope(final DataFetchingEnvironment env,
            @GraphQLName("tagScopeName") final String tagScopeName,
            @GraphQLName("id") @GraphQLID final String id) {
        TagScope tagScope;

        try {
            var commandForm = TagUtil.getHome().getGetTagScopeForm();

            commandForm.setTagScopeName(tagScopeName);
            commandForm.setUuid(id);

            tagScope = CDI.current().select(GetTagScopeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return tagScope == null ? null : new TagScopeObject(tagScope, null);
    }

    @GraphQLField
    @GraphQLName("tagScopes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TagScopeObject> tagScopes(final DataFetchingEnvironment env) {
        CountingPaginatedData<TagScopeObject> data;

        try {
            var commandForm = TagUtil.getHome().getGetTagScopesForm();
            var command = CDI.current().select(GetTagScopesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TagScopeConstants.COMPONENT_VENDOR_NAME, TagScopeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var tagScopes = entities.stream()
                            .map(TagScopeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, tagScopes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("tagScopeEntityType")
    static TagScopeEntityTypeObject tagScopeEntityType(final DataFetchingEnvironment env,
            @GraphQLName("tagScopeName") @GraphQLNonNull final String tagScopeName,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName) {
        TagScopeEntityType tagScopeEntityType;

        try {
            var commandForm = TagUtil.getHome().getGetTagScopeEntityTypeForm();

            commandForm.setTagScopeName(tagScopeName);
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            tagScopeEntityType = CDI.current().select(GetTagScopeEntityTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return tagScopeEntityType == null ? null : new TagScopeEntityTypeObject(tagScopeEntityType);
    }

    @GraphQLField
    @GraphQLName("tagScopeEntityTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TagScopeEntityTypeObject> tagScopeEntityTypes(final DataFetchingEnvironment env,
            @GraphQLName("tagScopeName") final String tagScopeName,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName) {
        try {
            var commandForm = TagUtil.getHome().getGetTagScopeEntityTypesForm();
            var command = CDI.current().select(GetTagScopeEntityTypesCommand.class).get();

            commandForm.setTagScopeName(tagScopeName);
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                return Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TagScopeEntityTypeConstants.COMPONENT_VENDOR_NAME, TagScopeEntityTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    return new CountedObjects<>(objectLimiter, entities.stream().map(TagScopeEntityTypeObject::new).collect(Collectors.toCollection(() -> new ArrayList<>(entities.size()))));
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }
    }

    @GraphQLField
    @GraphQLName("tag")
    static TagObject tag(final DataFetchingEnvironment env,
            @GraphQLName("tagScopeName") final String tagScopeName,
            @GraphQLName("tagName") final String tagName,
            @GraphQLName("id") @GraphQLID final String id) {
        Tag tag;

        try {
            var commandForm = TagUtil.getHome().getGetTagForm();

            commandForm.setTagScopeName(tagScopeName);
            commandForm.setTagName(tagName);
            commandForm.setUuid(id);

            tag = CDI.current().select(GetTagCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return tag == null ? null : new TagObject(tag);
    }

    @GraphQLField
    @GraphQLName("tags")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TagObject> tags(final DataFetchingEnvironment env,
            @GraphQLName("tagScopeName") @GraphQLNonNull final String tagScopeName) {
        CountingPaginatedData<TagObject> data;

        try {
            var commandForm = TagUtil.getHome().getGetTagsForm();
            var command = CDI.current().select(GetTagsCommand.class).get();

            commandForm.setTagScopeName(tagScopeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TagConstants.COMPONENT_VENDOR_NAME, TagConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var tagObjects = entities.stream()
                            .map(TagObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, tagObjects);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("entityTag")
    static EntityTagObject entityTag(final DataFetchingEnvironment env,
            @GraphQLName("id") @GraphQLNonNull final String id,
            @GraphQLName("tagScopeName") @GraphQLNonNull final String tagScopeName,
            @GraphQLName("tagName") @GraphQLNonNull final String tagName) {
        EntityTag entityTag;

        try {
            var commandForm = TagUtil.getHome().getGetEntityTagForm();

            commandForm.setUuid(id);
            commandForm.setTagScopeName(tagScopeName);
            commandForm.setTagName(tagName);

            entityTag = CDI.current().select(GetEntityTagCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return entityTag == null ? null : new EntityTagObject(entityTag);
    }

    @GraphQLField
    @GraphQLName("entityTags")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<EntityTagObject> entityTags(final DataFetchingEnvironment env,
            @GraphQLName("id") final String id,
            @GraphQLName("tagScopeName") final String tagScopeName,
            @GraphQLName("tagName") final String tagName) {
        CountingPaginatedData<EntityTagObject> data;

        try {
            var commandForm = TagUtil.getHome().getGetEntityTagsForm();
            var command = CDI.current().select(GetEntityTagsCommand.class).get();

            commandForm.setUuid(id);
            commandForm.setTagScopeName(tagScopeName);
            commandForm.setTagName(tagName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, EntityTagConstants.COMPONENT_VENDOR_NAME, EntityTagConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var entityTags = entities.stream()
                            .map(EntityTagObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, entityTags);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeType")
    static GeoCodeTypeObject geoCodeType(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeTypeName") final String geoCodeTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        GeoCodeType geoCodeType;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeTypeForm();

            commandForm.setGeoCodeTypeName(geoCodeTypeName);
            commandForm.setUuid(id);

            geoCodeType = CDI.current().select(GetGeoCodeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeType == null ? null : new GeoCodeTypeObject(geoCodeType);
    }

    @GraphQLField
    @GraphQLName("geoCodeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeTypeObject> geoCodeTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<GeoCodeTypeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeTypesForm();
            var command = CDI.current().select(GetGeoCodeTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeTypeConstants.COMPONENT_VENDOR_NAME, GeoCodeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeTypes = entities.stream()
                            .map(GeoCodeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeAliasType")
    static GeoCodeAliasTypeObject geoCodeAliasType(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeTypeName") @GraphQLNonNull final String geoCodeTypeName,
            @GraphQLName("geoCodeAliasTypeName") @GraphQLNonNull final String geoCodeAliasTypeName) {
        GeoCodeAliasType geoCodeAliasType;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeAliasTypeForm();

            commandForm.setGeoCodeTypeName(geoCodeTypeName);
            commandForm.setGeoCodeAliasTypeName(geoCodeAliasTypeName);

            geoCodeAliasType = CDI.current().select(GetGeoCodeAliasTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeAliasType == null ? null : new GeoCodeAliasTypeObject(geoCodeAliasType);
    }

    @GraphQLField
    @GraphQLName("geoCodeAliasTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeAliasTypeObject> geoCodeAliasTypes(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeTypeName") @GraphQLNonNull final String geoCodeTypeName) {
        CountingPaginatedData<GeoCodeAliasTypeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeAliasTypesForm();
            var command = CDI.current().select(GetGeoCodeAliasTypesCommand.class).get();

            commandForm.setGeoCodeTypeName(geoCodeTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeAliasTypeConstants.COMPONENT_VENDOR_NAME, GeoCodeAliasTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliasTypes = entities.stream()
                            .map(GeoCodeAliasTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeScope")
    static GeoCodeScopeObject geoCodeScope(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeScopeName") final String geoCodeScopeName,
            @GraphQLName("id") @GraphQLID final String id) {
        GeoCodeScope geoCodeScope;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeScopeForm();

            commandForm.setGeoCodeScopeName(geoCodeScopeName);
            commandForm.setUuid(id);

            geoCodeScope = CDI.current().select(GetGeoCodeScopeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeScope == null ? null : new GeoCodeScopeObject(geoCodeScope);
    }

    @GraphQLField
    @GraphQLName("geoCodeScopes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeScopeObject> geoCodeScopes(final DataFetchingEnvironment env) {
        CountingPaginatedData<GeoCodeScopeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeScopesForm();
            var command = CDI.current().select(GetGeoCodeScopesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeScopeConstants.COMPONENT_VENDOR_NAME, GeoCodeScopeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeScopes = entities.stream()
                            .map(GeoCodeScopeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeScopes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCode")
    static GeoCodeObject geoCode(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") final String geoCodeName,
            @GraphQLName("id") @GraphQLID final String id) {
        GeoCode geoCode;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setUuid(id);

            geoCode = CDI.current().select(GetGeoCodeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCode == null ? null : new GeoCodeObject(geoCode);
    }

    @GraphQLField
    @GraphQLName("geoCodeAlias")
    static GeoCodeAliasObject geoCodeAlias(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") @GraphQLNonNull final String geoCodeName,
            @GraphQLName("geoCodeAliasTypeName") @GraphQLNonNull final String geoCodeAliasTypeName) {
        GeoCodeAlias geoCodeAlias;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeAliasForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setGeoCodeAliasTypeName(geoCodeAliasTypeName);

            geoCodeAlias = CDI.current().select(GetGeoCodeAliasCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeAlias == null ? null : new GeoCodeAliasObject(geoCodeAlias);
    }

    @GraphQLField
    @GraphQLName("geoCodeAliases")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeAliasObject> geoCodeAliases(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") @GraphQLNonNull final String geoCodeName) {
        CountingPaginatedData<GeoCodeAliasObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeAliasesForm();
            var command = CDI.current().select(GetGeoCodeAliasesCommand.class).get();

            commandForm.setGeoCodeName(geoCodeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeAliasConstants.COMPONENT_VENDOR_NAME, GeoCodeAliasConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliass = entities.stream()
                            .map(GeoCodeAliasObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliass);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeLanguage")
    static GeoCodeLanguageObject geoCodeLanguage(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") @GraphQLNonNull final String geoCodeName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        GeoCodeLanguage geoCodeLanguage;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeLanguageForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setLanguageIsoName(languageIsoName);

            geoCodeLanguage = CDI.current().select(GetGeoCodeLanguageCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeLanguage == null ? null : new GeoCodeLanguageObject(geoCodeLanguage);
    }

    @GraphQLField
    @GraphQLName("geoCodeLanguages")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeLanguageObject> geoCodeLanguages(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") final String geoCodeName,
            @GraphQLName("languageIsoName") final String languageIsoName) {
        CountingPaginatedData<GeoCodeLanguageObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeLanguagesForm();
            var command = CDI.current().select(GetGeoCodeLanguagesCommand.class).get();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setLanguageIsoName(languageIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeLanguageConstants.COMPONENT_VENDOR_NAME, GeoCodeLanguageConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionTypes = entities.stream()
                            .map(GeoCodeLanguageObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeCurrency")
    static GeoCodeCurrencyObject geoCodeCurrency(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") @GraphQLNonNull final String geoCodeName,
            @GraphQLName("currencyIsoName") @GraphQLNonNull final String currencyIsoName) {
        GeoCodeCurrency geoCodeCurrency;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeCurrencyForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            geoCodeCurrency = CDI.current().select(GetGeoCodeCurrencyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeCurrency == null ? null : new GeoCodeCurrencyObject(geoCodeCurrency);
    }

    @GraphQLField
    @GraphQLName("geoCodeCurrencies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeCurrencyObject> geoCodeCurrencies(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") final String geoCodeName,
            @GraphQLName("currencyIsoName") final String currencyIsoName) {
        CountingPaginatedData<GeoCodeCurrencyObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeCurrenciesForm();
            var command = CDI.current().select(GetGeoCodeCurrenciesCommand.class).get();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setCurrencyIsoName(currencyIsoName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeCurrencyConstants.COMPONENT_VENDOR_NAME, GeoCodeCurrencyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionTypes = entities.stream()
                            .map(GeoCodeCurrencyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeTimeZone")
    static GeoCodeTimeZoneObject geoCodeTimeZone(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") @GraphQLNonNull final String geoCodeName,
            @GraphQLName("javaTimeZoneName") @GraphQLNonNull final String javaTimeZoneName) {
        GeoCodeTimeZone geoCodeTimeZone;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeTimeZoneForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setJavaTimeZoneName(javaTimeZoneName);

            geoCodeTimeZone = CDI.current().select(GetGeoCodeTimeZoneCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeTimeZone == null ? null : new GeoCodeTimeZoneObject(geoCodeTimeZone);
    }

    @GraphQLField
    @GraphQLName("geoCodeTimeZones")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeTimeZoneObject> geoCodeTimeZones(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") final String geoCodeName,
            @GraphQLName("javaTimeZoneName") final String javaTimeZoneName) {
        CountingPaginatedData<GeoCodeTimeZoneObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeTimeZonesForm();
            var command = CDI.current().select(GetGeoCodeTimeZonesCommand.class).get();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setJavaTimeZoneName(javaTimeZoneName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeTimeZoneConstants.COMPONENT_VENDOR_NAME, GeoCodeTimeZoneConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionTypes = entities.stream()
                            .map(GeoCodeTimeZoneObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("geoCodeDateTimeFormat")
    static GeoCodeDateTimeFormatObject geoCodeDateTimeFormat(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") @GraphQLNonNull final String geoCodeName,
            @GraphQLName("dateTimeFormatName") @GraphQLNonNull final String dateTimeFormatName) {
        GeoCodeDateTimeFormat geoCodeDateTimeFormat;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeDateTimeFormatForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setDateTimeFormatName(dateTimeFormatName);

            geoCodeDateTimeFormat = CDI.current().select(GetGeoCodeDateTimeFormatCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCodeDateTimeFormat == null ? null : new GeoCodeDateTimeFormatObject(geoCodeDateTimeFormat);
    }

    @GraphQLField
    @GraphQLName("geoCodeDateTimeFormats")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeDateTimeFormatObject> geoCodeDateTimeFormats(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") final String geoCodeName,
            @GraphQLName("dateTimeFormatName") final String dateTimeFormatName) {
        CountingPaginatedData<GeoCodeDateTimeFormatObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetGeoCodeDateTimeFormatsForm();
            var command = CDI.current().select(GetGeoCodeDateTimeFormatsCommand.class).get();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setDateTimeFormatName(dateTimeFormatName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeDateTimeFormatConstants.COMPONENT_VENDOR_NAME, GeoCodeDateTimeFormatConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionTypes = entities.stream()
                            .map(GeoCodeDateTimeFormatObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("country")
    static GeoCodeObject country(final DataFetchingEnvironment env,
            @GraphQLName("geoCodeName") final String geoCodeName,
            @GraphQLName("countryName") final String countryName,
            @GraphQLName("iso3Number") final String iso3Number,
            @GraphQLName("iso3Letter") final String iso3Letter,
            @GraphQLName("iso2Letter") final String iso2Letter,
            @GraphQLName("alias") final String alias) {
        GeoCode geoCode;

        try {
            var commandForm = GeoUtil.getHome().getGetCountryForm();

            commandForm.setGeoCodeName(geoCodeName);
            commandForm.setCountryName(countryName);
            commandForm.setIso3Number(iso3Number);
            commandForm.setIso3Letter(iso3Letter);
            commandForm.setIso2Letter(iso2Letter);
            commandForm.setAlias(alias);

            geoCode = CDI.current().select(GetCountryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCode == null ? null : new GeoCodeObject(geoCode);
    }

    @GraphQLField
    @GraphQLName("countries")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeObject> countries(final DataFetchingEnvironment env) {
        CountingPaginatedData<GeoCodeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetCountriesForm();
            var command = CDI.current().select(GetCountriesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeConstants.COMPONENT_VENDOR_NAME, GeoCodeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliasTypes = entities.stream()
                            .map(GeoCodeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("zipCode")
    static GeoCodeObject zipCode(final DataFetchingEnvironment env,
            @GraphQLName("countryGeoCodeName") @GraphQLNonNull final String countryGeoCodeName,
            @GraphQLName("zipCodeName") @GraphQLNonNull final String zipCodeName) {
        GeoCode geoCode;

        try {
            var commandForm = GeoUtil.getHome().getGetZipCodeForm();

            commandForm.setCountryGeoCodeName(countryGeoCodeName);
            commandForm.setZipCodeName(zipCodeName);

            geoCode = CDI.current().select(GetZipCodeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCode == null ? null : new GeoCodeObject(geoCode);
    }

    @GraphQLField
    @GraphQLName("zipCodes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeObject> zipCodes(final DataFetchingEnvironment env,
            @GraphQLName("countryName") @GraphQLNonNull final String countryName) {
        CountingPaginatedData<GeoCodeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetZipCodesForm();
            var command = CDI.current().select(GetZipCodesCommand.class).get();

            commandForm.setCountryName(countryName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeConstants.COMPONENT_VENDOR_NAME, GeoCodeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliasTypes = entities.stream()
                            .map(GeoCodeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("state")
    static GeoCodeObject state(final DataFetchingEnvironment env,
            @GraphQLName("countryGeoCodeName") @GraphQLNonNull final String countryGeoCodeName,
            @GraphQLName("stateName") final String stateName,
            @GraphQLName("postal2Letter") final String postal2Letter) {
        GeoCode geoCode;

        try {
            var commandForm = GeoUtil.getHome().getGetStateForm();

            commandForm.setCountryGeoCodeName(countryGeoCodeName);
            commandForm.setStateName(stateName);
            commandForm.setPostal2Letter(postal2Letter);

            geoCode = CDI.current().select(GetStateCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCode == null ? null : new GeoCodeObject(geoCode);
    }

    @GraphQLField
    @GraphQLName("states")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeObject> states(final DataFetchingEnvironment env,
            @GraphQLName("countryName") @GraphQLNonNull final String countryName) {
        CountingPaginatedData<GeoCodeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetStatesForm();
            var command = CDI.current().select(GetStatesCommand.class).get();

            commandForm.setCountryName(countryName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeConstants.COMPONENT_VENDOR_NAME, GeoCodeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliasTypes = entities.stream()
                            .map(GeoCodeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("county")
    static GeoCodeObject county(final DataFetchingEnvironment env,
            @GraphQLName("stateGeoCodeName") @GraphQLNonNull final String stateGeoCodeName,
            @GraphQLName("countyName") final String countyName,
            @GraphQLName("countyNumber") final String countyNumber) {
        GeoCode geoCode;

        try {
            var commandForm = GeoUtil.getHome().getGetCountyForm();

            commandForm.setStateGeoCodeName(stateGeoCodeName);
            commandForm.setCountyName(countyName);
            commandForm.setCountyNumber(countyNumber);

            geoCode = CDI.current().select(GetCountyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCode == null ? null : new GeoCodeObject(geoCode);
    }

    @GraphQLField
    @GraphQLName("counties")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeObject> counties(final DataFetchingEnvironment env,
            @GraphQLName("countryName") @GraphQLNonNull final String countryName,
            @GraphQLName("stateName") @GraphQLNonNull final String stateName) {
        CountingPaginatedData<GeoCodeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetCountiesForm();
            var command = CDI.current().select(GetCountiesCommand.class).get();

            commandForm.setCountryName(countryName);
            commandForm.setStateName(stateName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeConstants.COMPONENT_VENDOR_NAME, GeoCodeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliasTypes = entities.stream()
                            .map(GeoCodeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("city")
    static GeoCodeObject city(final DataFetchingEnvironment env,
            @GraphQLName("stateGeoCodeName") @GraphQLNonNull final String stateGeoCodeName,
            @GraphQLName("cityName") @GraphQLNonNull final String cityName) {
        GeoCode geoCode;

        try {
            var commandForm = GeoUtil.getHome().getGetCityForm();

            commandForm.setStateGeoCodeName(stateGeoCodeName);
            commandForm.setCityName(cityName);

            geoCode = CDI.current().select(GetCityCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return geoCode == null ? null : new GeoCodeObject(geoCode);
    }

    @GraphQLField
    @GraphQLName("cities")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<GeoCodeObject> cities(final DataFetchingEnvironment env,
            @GraphQLName("countryName") @GraphQLNonNull final String countryName,
            @GraphQLName("stateName") @GraphQLNonNull final String stateName) {
        CountingPaginatedData<GeoCodeObject> data;

        try {
            var commandForm = GeoUtil.getHome().getGetCitiesForm();
            var command = CDI.current().select(GetCitiesCommand.class).get();

            commandForm.setCountryName(countryName);
            commandForm.setStateName(stateName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, GeoCodeConstants.COMPONENT_VENDOR_NAME, GeoCodeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var geoCodeAliasTypes = entities.stream()
                            .map(GeoCodeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, geoCodeAliasTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("shippingMethod")
    static ShippingMethodObject shippingMethod(final DataFetchingEnvironment env,
            @GraphQLName("shippingMethodName") final String shippingMethodName,
            @GraphQLName("id") @GraphQLID final String id) {
        ShippingMethod shippingMethod;

        try {
            var commandForm = ShippingUtil.getHome().getGetShippingMethodForm();

            commandForm.setShippingMethodName(shippingMethodName);
            commandForm.setUuid(id);

            shippingMethod = CDI.current().select(GetShippingMethodCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return shippingMethod == null ? null : new ShippingMethodObject(shippingMethod);
    }

    @GraphQLField
    @GraphQLName("shippingMethods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ShippingMethodObject> shippingMethods(final DataFetchingEnvironment env) {
        CountingPaginatedData<ShippingMethodObject> data;

        try {
            var shippingControl = Session.getModelController(ShippingControl.class);
            var totalCount = shippingControl.countShippingMethods();

            try(var objectLimiter = new ObjectLimiter(env, ShippingMethodConstants.COMPONENT_VENDOR_NAME, ShippingMethodConstants.ENTITY_TYPE_NAME, totalCount)) {
                var commandForm = ShippingUtil.getHome().getGetShippingMethodsForm();
                var entities = CDI.current().select(GetShippingMethodsCommand.class).get().getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                if(entities == null) {
                    data = Connections.emptyConnection();
                } else {
                    var shippingMethods = entities.stream().map(ShippingMethodObject::new).collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, shippingMethods);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("transactionTimeType")
    static TransactionTimeTypeObject transactionTimeType(final DataFetchingEnvironment env,
            @GraphQLName("transactionTimeTypeName") final String transactionTimeTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        TransactionTimeType transactionTimeType;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionTimeTypeForm();

            commandForm.setTransactionTimeTypeName(transactionTimeTypeName);
            commandForm.setUuid(id);

            transactionTimeType = CDI.current().select(GetTransactionTimeTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return transactionTimeType == null ? null : new TransactionTimeTypeObject(transactionTimeType);
    }

    @GraphQLField
    @GraphQLName("transactionTimeTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TransactionTimeTypeObject> transactionTimeTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<TransactionTimeTypeObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionTimeTypesForm();
            var command = CDI.current().select(GetTransactionTimeTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TransactionTimeTypeConstants.COMPONENT_VENDOR_NAME, TransactionTimeTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionTimeTypes = entities.stream()
                            .map(TransactionTimeTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionTimeTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("transactionType")
    static TransactionTypeObject transactionType(final DataFetchingEnvironment env,
            @GraphQLName("transactionTypeName") final String transactionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        TransactionType transactionType;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionTypeForm();

            commandForm.setTransactionTypeName(transactionTypeName);
            commandForm.setUuid(id);

            transactionType = CDI.current().select(GetTransactionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return transactionType == null ? null : new TransactionTypeObject(transactionType);
    }

    @GraphQLField
    @GraphQLName("transactionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TransactionTypeObject> transactionTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<TransactionTypeObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionTypesForm();
            var command = CDI.current().select(GetTransactionTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TransactionTypeConstants.COMPONENT_VENDOR_NAME, TransactionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionTypes = entities.stream()
                            .map(TransactionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("transactionGlAccountCategory")
    static TransactionGlAccountCategoryObject transactionGlAccountCategory(final DataFetchingEnvironment env,
            @GraphQLName("transactionTypeName") final String transactionTypeName,
            @GraphQLName("transactionGlAccountCategoryName") final String transactionGlAccountCategoryName,
            @GraphQLName("id") @GraphQLID final String id) {
        TransactionGlAccountCategory transactionGlAccountCategory;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionGlAccountCategoryForm();

            commandForm.setTransactionTypeName(transactionTypeName);
            commandForm.setTransactionGlAccountCategoryName(transactionGlAccountCategoryName);
            commandForm.setUuid(id);

            transactionGlAccountCategory = CDI.current().select(GetTransactionGlAccountCategoryCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return transactionGlAccountCategory == null ? null : new TransactionGlAccountCategoryObject(transactionGlAccountCategory);
    }

    @GraphQLField
    @GraphQLName("transactionGlAccountCategories")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TransactionGlAccountCategoryObject> transactionGlAccountCategories(final DataFetchingEnvironment env,
            @GraphQLName("transactionTypeName") final String transactionTypeName) {
        CountingPaginatedData<TransactionGlAccountCategoryObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionGlAccountCategoriesForm();
            var command = CDI.current().select(GetTransactionGlAccountCategoriesCommand.class).get();

            commandForm.setTransactionTypeName(transactionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TransactionGlAccountCategoryConstants.COMPONENT_VENDOR_NAME, TransactionGlAccountCategoryConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionGlAccountCategories = entities.stream()
                            .map(TransactionGlAccountCategoryObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionGlAccountCategories);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("transactionEntityRoleType")
    static TransactionEntityRoleTypeObject transactionEntityRoleType(final DataFetchingEnvironment env,
            @GraphQLName("transactionTypeName") final String transactionTypeName,
            @GraphQLName("transactionEntityRoleTypeName") final String transactionEntityRoleTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        TransactionEntityRoleType transactionEntityRoleType;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionEntityRoleTypeForm();

            commandForm.setTransactionTypeName(transactionTypeName);
            commandForm.setTransactionEntityRoleTypeName(transactionEntityRoleTypeName);
            commandForm.setUuid(id);

            transactionEntityRoleType = CDI.current().select(GetTransactionEntityRoleTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return transactionEntityRoleType == null ? null : new TransactionEntityRoleTypeObject(transactionEntityRoleType);
    }

    @GraphQLField
    @GraphQLName("transactionEntityRoleTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TransactionEntityRoleTypeObject> transactionEntityRoleTypes(final DataFetchingEnvironment env,
            @GraphQLName("transactionTypeName") final String transactionTypeName) {
        CountingPaginatedData<TransactionEntityRoleTypeObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionEntityRoleTypesForm();
            var command = CDI.current().select(GetTransactionEntityRoleTypesCommand.class).get();

            commandForm.setTransactionTypeName(transactionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TransactionEntityRoleTypeConstants.COMPONENT_VENDOR_NAME, TransactionEntityRoleTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionEntityRoleTypes = entities.stream()
                            .map(TransactionEntityRoleTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionEntityRoleTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("transactionGroup")
    static TransactionGroupObject transactionGroup(final DataFetchingEnvironment env,
            @GraphQLName("transactionGroupName") final String transactionGroupName,
            @GraphQLName("id") @GraphQLID final String id) {
        TransactionGroup transactionGroup;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionGroupForm();

            commandForm.setTransactionGroupName(transactionGroupName);
            commandForm.setUuid(id);

            transactionGroup = CDI.current().select(GetTransactionGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return transactionGroup == null ? null : new TransactionGroupObject(transactionGroup);
    }

    @GraphQLField
    @GraphQLName("transactionGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TransactionGroupObject> transactionGroups(final DataFetchingEnvironment env) {
        CountingPaginatedData<TransactionGroupObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionGroupsForm();
            var command = CDI.current().select(GetTransactionGroupsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TransactionGroupConstants.COMPONENT_VENDOR_NAME, TransactionGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactionGroups = entities.stream()
                            .map(TransactionGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactionGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("transaction")
    static TransactionObject transaction(final DataFetchingEnvironment env,
            @GraphQLName("transactionName") final String transactionName,
            @GraphQLName("id") @GraphQLID final String id) {
        Transaction transaction;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionForm();

            commandForm.setTransactionName(transactionName);
            commandForm.setUuid(id);

            transaction = CDI.current().select(GetTransactionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return transaction == null ? null : new TransactionObject(transaction);
    }

    @GraphQLField
    @GraphQLName("transactions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<TransactionObject> transactions(final DataFetchingEnvironment env,
            @GraphQLName("transactionGroupName") final String transactionGroupName) {
        CountingPaginatedData<TransactionObject> data;

        try {
            var commandForm = AccountingUtil.getHome().getGetTransactionsForm();
            var command = CDI.current().select(GetTransactionsCommand.class).get();

            commandForm.setTransactionGroupName(transactionGroupName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, TransactionConstants.COMPONENT_VENDOR_NAME, TransactionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var transactions = entities.stream()
                            .map(TransactionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, transactions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("campaign")
    static CampaignObject campaign(final DataFetchingEnvironment env,
            @GraphQLName("campaignName") final String campaignName,
            @GraphQLName("id") @GraphQLID final String id) {
        Campaign campaign;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignForm();

            commandForm.setCampaignName(campaignName);
            commandForm.setUuid(id);

            campaign = CDI.current().select(GetCampaignCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return campaign == null ? null : new CampaignObject(campaign);
    }

    @GraphQLField
    @GraphQLName("campaigns")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CampaignObject> campaigns(final DataFetchingEnvironment env) {
        CountingPaginatedData<CampaignObject> data;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignsForm();
            var command = CDI.current().select(GetCampaignsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CampaignConstants.COMPONENT_VENDOR_NAME, CampaignConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var campaigns = entities.stream()
                            .map(CampaignObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, campaigns);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("campaignContent")
    static CampaignContentObject campaignContent(final DataFetchingEnvironment env,
            @GraphQLName("campaignContentName") final String campaignContentName,
            @GraphQLName("id") @GraphQLID final String id) {
        CampaignContent campaignContent;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignContentForm();

            commandForm.setCampaignContentName(campaignContentName);
            commandForm.setUuid(id);

            campaignContent = CDI.current().select(GetCampaignContentCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return campaignContent == null ? null : new CampaignContentObject(campaignContent);
    }

    @GraphQLField
    @GraphQLName("campaignContents")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CampaignContentObject> campaignContents(final DataFetchingEnvironment env) {
        CountingPaginatedData<CampaignContentObject> data;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignContentsForm();
            var command = CDI.current().select(GetCampaignContentsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CampaignContentConstants.COMPONENT_VENDOR_NAME, CampaignContentConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var campaignContents = entities.stream()
                            .map(CampaignContentObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, campaignContents);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("campaignMedium")
    static CampaignMediumObject campaignMedium(final DataFetchingEnvironment env,
            @GraphQLName("campaignMediumName") final String campaignMediumName,
            @GraphQLName("id") @GraphQLID final String id) {
        CampaignMedium campaignMedium;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignMediumForm();

            commandForm.setCampaignMediumName(campaignMediumName);
            commandForm.setUuid(id);

            campaignMedium = CDI.current().select(GetCampaignMediumCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return campaignMedium == null ? null : new CampaignMediumObject(campaignMedium);
    }

    @GraphQLField
    @GraphQLName("campaignMediums")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CampaignMediumObject> campaignMediums(final DataFetchingEnvironment env) {
        CountingPaginatedData<CampaignMediumObject> data;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignMediumsForm();
            var command = CDI.current().select(GetCampaignMediumsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CampaignMediumConstants.COMPONENT_VENDOR_NAME, CampaignMediumConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var campaignMediums = entities.stream()
                            .map(CampaignMediumObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, campaignMediums);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("campaignTerm")
    static CampaignTermObject campaignTerm(final DataFetchingEnvironment env,
            @GraphQLName("campaignTermName") final String campaignTermName,
            @GraphQLName("id") @GraphQLID final String id) {
        CampaignTerm campaignTerm;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignTermForm();

            commandForm.setCampaignTermName(campaignTermName);
            commandForm.setUuid(id);

            campaignTerm = CDI.current().select(GetCampaignTermCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return campaignTerm == null ? null : new CampaignTermObject(campaignTerm);
    }

    @GraphQLField
    @GraphQLName("campaignTerms")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CampaignTermObject> campaignTerms(final DataFetchingEnvironment env) {
        CountingPaginatedData<CampaignTermObject> data;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignTermsForm();
            var command = CDI.current().select(GetCampaignTermsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CampaignTermConstants.COMPONENT_VENDOR_NAME, CampaignTermConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var campaignTerms = entities.stream()
                            .map(CampaignTermObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, campaignTerms);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("campaignSource")
    static CampaignSourceObject campaignSource(final DataFetchingEnvironment env,
            @GraphQLName("campaignSourceName") final String campaignSourceName,
            @GraphQLName("id") @GraphQLID final String id) {
        CampaignSource campaignSource;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignSourceForm();

            commandForm.setCampaignSourceName(campaignSourceName);
            commandForm.setUuid(id);

            campaignSource = CDI.current().select(GetCampaignSourceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return campaignSource == null ? null : new CampaignSourceObject(campaignSource);
    }

    @GraphQLField
    @GraphQLName("campaignSources")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CampaignSourceObject> campaignSources(final DataFetchingEnvironment env) {
        CountingPaginatedData<CampaignSourceObject> data;

        try {
            var commandForm = CampaignUtil.getHome().getGetCampaignSourcesForm();
            var command = CDI.current().select(GetCampaignSourcesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CampaignSourceConstants.COMPONENT_VENDOR_NAME, CampaignSourceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var campaignSources = entities.stream()
                            .map(CampaignSourceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, campaignSources);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("subscriptionKind")
    static SubscriptionKindObject subscriptionKind(final DataFetchingEnvironment env,
            @GraphQLName("subscriptionKindName") final String subscriptionKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        SubscriptionKind subscriptionKind;

        try {
            var commandForm = SubscriptionUtil.getHome().getGetSubscriptionKindForm();

            commandForm.setSubscriptionKindName(subscriptionKindName);
            commandForm.setUuid(id);

            subscriptionKind = CDI.current().select(GetSubscriptionKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return subscriptionKind == null ? null : new SubscriptionKindObject(subscriptionKind);
    }

    @GraphQLField
    @GraphQLName("subscriptionKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SubscriptionKindObject> subscriptionKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<SubscriptionKindObject> data;

        try {
            var commandForm = SubscriptionUtil.getHome().getGetSubscriptionKindsForm();
            var command = CDI.current().select(GetSubscriptionKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SubscriptionKindConstants.COMPONENT_VENDOR_NAME, SubscriptionKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var subscriptionKinds = entities.stream()
                            .map(SubscriptionKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, subscriptionKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("subscriptionType")
    static SubscriptionTypeObject subscriptionType(final DataFetchingEnvironment env,
            @GraphQLName("subscriptionKindName") final String subscriptionKindName,
            @GraphQLName("subscriptionTypeName") final String subscriptionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        SubscriptionType subscriptionType;

        try {
            var commandForm = SubscriptionUtil.getHome().getGetSubscriptionTypeForm();

            commandForm.setSubscriptionKindName(subscriptionKindName);
            commandForm.setSubscriptionTypeName(subscriptionTypeName);
            commandForm.setUuid(id);

            subscriptionType = CDI.current().select(GetSubscriptionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return subscriptionType == null ? null : new SubscriptionTypeObject(subscriptionType);
    }

    @GraphQLField
    @GraphQLName("subscriptionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SubscriptionTypeObject> subscriptionTypes(final DataFetchingEnvironment env,
            @GraphQLName("subscriptionKindName") @GraphQLNonNull final String subscriptionKindName) {
        CountingPaginatedData<SubscriptionTypeObject> data;

        try {
            var commandForm = SubscriptionUtil.getHome().getGetSubscriptionTypesForm();
            var command = CDI.current().select(GetSubscriptionTypesCommand.class).get();

            commandForm.setSubscriptionKindName(subscriptionKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SubscriptionTypeConstants.COMPONENT_VENDOR_NAME, SubscriptionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var subscriptionTypes = entities.stream()
                            .map(SubscriptionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, subscriptionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("subscription")
    static SubscriptionObject subscription(final DataFetchingEnvironment env,
            @GraphQLName("subscriptionName") final String subscriptionName,
            @GraphQLName("id") @GraphQLID final String id) {
        Subscription subscription;

        try {
            var commandForm = SubscriptionUtil.getHome().getGetSubscriptionForm();

            commandForm.setSubscriptionName(subscriptionName);
            commandForm.setUuid(id);

            subscription = CDI.current().select(GetSubscriptionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return subscription == null ? null : new SubscriptionObject(subscription);
    }

    @GraphQLField
    @GraphQLName("subscriptions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<SubscriptionObject> subscriptions(final DataFetchingEnvironment env,
            @GraphQLName("subscriptionKindName") @GraphQLNonNull final String subscriptionKindName,
            @GraphQLName("subscriptionTypeName") @GraphQLNonNull final String subscriptionTypeName) {
        CountingPaginatedData<SubscriptionObject> data;

        try {
            var commandForm = SubscriptionUtil.getHome().getGetSubscriptionsForm();
            var command = CDI.current().select(GetSubscriptionsCommand.class).get();

            commandForm.setSubscriptionKindName(subscriptionKindName);
            commandForm.setSubscriptionTypeName(subscriptionTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, SubscriptionConstants.COMPONENT_VENDOR_NAME, SubscriptionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var subscriptions = entities.stream()
                            .map(SubscriptionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, subscriptions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainKind")
    static ChainKindObject chainKind(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainKind chainKind;

        try {
            var commandForm = ChainUtil.getHome().getGetChainKindForm();

            commandForm.setChainKindName(chainKindName);
            commandForm.setUuid(id);

            chainKind = CDI.current().select(GetChainKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainKind == null ? null : new ChainKindObject(chainKind);
    }

    @GraphQLField
    @GraphQLName("chainKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainKindObject> chainKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<ChainKindObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainKindsForm();
            var command = CDI.current().select(GetChainKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainKindConstants.COMPONENT_VENDOR_NAME, ChainKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainKinds = entities.stream()
                            .map(ChainKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainType")
    static ChainTypeObject chainType(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("chainTypeName") final String chainTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainType chainType;

        try {
            var commandForm = ChainUtil.getHome().getGetChainTypeForm();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setUuid(id);

            chainType = CDI.current().select(GetChainTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainType == null ? null : new ChainTypeObject(chainType);
    }

    @GraphQLField
    @GraphQLName("chainTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainTypeObject> chainTypes(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") @GraphQLNonNull final String chainKindName) {
        CountingPaginatedData<ChainTypeObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainTypesForm();
            var command = CDI.current().select(GetChainTypesCommand.class).get();

            commandForm.setChainKindName(chainKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainTypeConstants.COMPONENT_VENDOR_NAME, ChainTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainTypes = entities.stream()
                            .map(ChainTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chain")
    static ChainObject chain(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("chainTypeName") final String chainTypeName,
            @GraphQLName("chainName") final String chainName,
            @GraphQLName("id") @GraphQLID final String id) {
        Chain chain;

        try {
            var commandForm = ChainUtil.getHome().getGetChainForm();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainName(chainName);
            commandForm.setUuid(id);

            chain = CDI.current().select(GetChainCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chain == null ? null : new ChainObject(chain);
    }

    @GraphQLField
    @GraphQLName("chains")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainObject> chains(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") @GraphQLNonNull final String chainKindName,
            @GraphQLName("chainTypeName") @GraphQLNonNull final String chainTypeName) {
        CountingPaginatedData<ChainObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainsForm();
            var command = CDI.current().select(GetChainsCommand.class).get();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainConstants.COMPONENT_VENDOR_NAME, ChainConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chains = entities.stream()
                            .map(ChainObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chains);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainActionSet")
    static ChainActionSetObject chainActionSet(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("chainTypeName") final String chainTypeName,
            @GraphQLName("chainName") final String chainName,
            @GraphQLName("chainActionSetName") final String chainActionSetName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainActionSet chainActionSet;

        try {
            var commandForm = ChainUtil.getHome().getGetChainActionSetForm();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainName(chainName);
            commandForm.setChainActionSetName(chainActionSetName);
            commandForm.setUuid(id);

            chainActionSet = CDI.current().select(GetChainActionSetCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainActionSet == null ? null : new ChainActionSetObject(chainActionSet);
    }

    @GraphQLField
    @GraphQLName("chainActionSets")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainActionSetObject> chainActionSets(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") @GraphQLNonNull final String chainKindName,
            @GraphQLName("chainTypeName") @GraphQLNonNull final String chainTypeName,
            @GraphQLName("chainName") @GraphQLNonNull final String chainName) {
        CountingPaginatedData<ChainActionSetObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainActionSetsForm();
            var command = CDI.current().select(GetChainActionSetsCommand.class).get();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainName(chainName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainActionSetConstants.COMPONENT_VENDOR_NAME, ChainActionSetConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainActionSets = entities.stream()
                            .map(ChainActionSetObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainActionSets);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainActionType")
    static ChainActionTypeObject chainActionType(final DataFetchingEnvironment env,
            @GraphQLName("chainActionTypeName") final String chainActionTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainActionType chainActionType;

        try {
            var commandForm = ChainUtil.getHome().getGetChainActionTypeForm();

            commandForm.setChainActionTypeName(chainActionTypeName);
            commandForm.setUuid(id);

            chainActionType = CDI.current().select(GetChainActionTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainActionType == null ? null : new ChainActionTypeObject(chainActionType);
    }

    @GraphQLField
    @GraphQLName("chainActionTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainActionTypeObject> chainActionTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ChainActionTypeObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainActionTypesForm();
            var command = CDI.current().select(GetChainActionTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainActionTypeConstants.COMPONENT_VENDOR_NAME, ChainActionTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainActionTypes = entities.stream()
                            .map(ChainActionTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainActionTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainEntityTypeRole")
    static ChainEntityRoleTypeObject chainEntityTypeRole(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("chainTypeName") final String chainTypeName,
            @GraphQLName("chainEntityRoleTypeName") final String chainEntityRoleTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainEntityRoleType chainEntityRoleType;

        try {
            var commandForm = ChainUtil.getHome().getGetChainEntityRoleTypeForm();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainEntityRoleTypeName(chainEntityRoleTypeName);
            commandForm.setUuid(id);

            chainEntityRoleType = CDI.current().select(GetChainEntityRoleTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainEntityRoleType == null ? null : new ChainEntityRoleTypeObject(chainEntityRoleType);
    }

    @GraphQLField
    @GraphQLName("chainEntityTypeRoles")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainEntityRoleTypeObject> chainEntityTypeRoles(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") @GraphQLNonNull final String chainKindName,
            @GraphQLName("chainTypeName") @GraphQLNonNull final String chainTypeName) {
        CountingPaginatedData<ChainEntityRoleTypeObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainEntityRoleTypesForm();
            var command = CDI.current().select(GetChainEntityRoleTypesCommand.class).get();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainEntityRoleTypeConstants.COMPONENT_VENDOR_NAME, ChainEntityRoleTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainEntityTypeRoles = entities.stream()
                            .map(ChainEntityRoleTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainEntityTypeRoles);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainAction")
    static ChainActionObject chainAction(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("chainTypeName") final String chainTypeName,
            @GraphQLName("chainName") final String chainName,
            @GraphQLName("chainActionSetName") final String chainActionSetName,
            @GraphQLName("chainActionName") final String chainActionName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainAction chainAction;

        try {
            var commandForm = ChainUtil.getHome().getGetChainActionForm();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainName(chainName);
            commandForm.setChainActionSetName(chainActionSetName);
            commandForm.setChainActionName(chainActionName);
            commandForm.setUuid(id);

            chainAction = CDI.current().select(GetChainActionCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainAction == null ? null : new ChainActionObject(chainAction);
    }

    @GraphQLField
    @GraphQLName("chainActions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainActionObject> chainActions(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") @GraphQLNonNull final String chainKindName,
            @GraphQLName("chainTypeName") @GraphQLNonNull final String chainTypeName,
            @GraphQLName("chainName") @GraphQLNonNull final String chainName,
            @GraphQLName("chainActionSetName") @GraphQLNonNull final String chainActionSetName) {
        CountingPaginatedData<ChainActionObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainActionsForm();
            var command = CDI.current().select(GetChainActionsCommand.class).get();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainName(chainName);
            commandForm.setChainActionSetName(chainActionSetName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainActionConstants.COMPONENT_VENDOR_NAME, ChainActionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainActions = entities.stream()
                            .map(ChainActionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainActions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("chainInstance")
    static ChainInstanceObject chainInstance(final DataFetchingEnvironment env,
            @GraphQLName("chainInstanceName") final String chainInstanceName,
            @GraphQLName("id") @GraphQLID final String id) {
        ChainInstance chainInstance;

        try {
            var commandForm = ChainUtil.getHome().getGetChainInstanceForm();

            commandForm.setChainInstanceName(chainInstanceName);
            commandForm.setUuid(id);

            chainInstance = CDI.current().select(GetChainInstanceCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return chainInstance == null ? null : new ChainInstanceObject(chainInstance);
    }

    @GraphQLField
    @GraphQLName("chainInstances")
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ChainInstanceObject> chainInstances(final DataFetchingEnvironment env,
            @GraphQLName("chainKindName") final String chainKindName,
            @GraphQLName("chainTypeName") final String chainTypeName,
            @GraphQLName("chainName") final String chainName) {
        CountingPaginatedData<ChainInstanceObject> data;

        try {
            var commandForm = ChainUtil.getHome().getGetChainInstancesForm();
            var command = CDI.current().select(GetChainInstancesCommand.class).get();

            commandForm.setChainKindName(chainKindName);
            commandForm.setChainTypeName(chainTypeName);
            commandForm.setChainName(chainName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ChainInstanceConstants.COMPONENT_VENDOR_NAME, ChainInstanceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var chainInstances = entities.stream()
                            .map(ChainInstanceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, chainInstances);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }


    @GraphQLField
    @GraphQLName("contactListFrequency")
    static ContactListFrequencyObject contactListFrequency(final DataFetchingEnvironment env,
            @GraphQLName("contactListFrequencyName") final String contactListFrequencyName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContactListFrequency contactListFrequency;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListFrequencyForm();

            commandForm.setContactListFrequencyName(contactListFrequencyName);
            commandForm.setUuid(id);

            contactListFrequency = CDI.current().select(GetContactListFrequencyCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contactListFrequency == null ? null : new ContactListFrequencyObject(contactListFrequency);
    }

    @GraphQLField
    @GraphQLName("contactListFrequencies")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContactListFrequencyObject> contactListFrequencies(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContactListFrequencyObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListFrequenciesForm();
            var command = CDI.current().select(GetContactListFrequenciesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContactListFrequencyConstants.COMPONENT_VENDOR_NAME, ContactListFrequencyConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contactListFrequencies = entities.stream()
                            .map(ContactListFrequencyObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contactListFrequencies);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contactMechanismPurpose")
    static ContactMechanismPurposeObject contactMechanismPurpose(final DataFetchingEnvironment env,
            @GraphQLName("contactMechanismPurposeName") final String contactMechanismPurposeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContactMechanismPurpose contactMechanismPurpose;

        try {
            var commandForm = ContactUtil.getHome().getGetContactMechanismPurposeForm();

            commandForm.setContactMechanismPurposeName(contactMechanismPurposeName);
            commandForm.setUuid(id);

            contactMechanismPurpose = CDI.current().select(GetContactMechanismPurposeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contactMechanismPurpose == null ? null : new ContactMechanismPurposeObject(contactMechanismPurpose);
    }

    @GraphQLField
    @GraphQLName("contactMechanismPurposes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContactMechanismPurposeObject> contactMechanismPurposes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContactMechanismPurposeObject> data;

        try {
            var commandForm = ContactUtil.getHome().getGetContactMechanismPurposesForm();
            var command = CDI.current().select(GetContactMechanismPurposesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContactMechanismPurposeConstants.COMPONENT_VENDOR_NAME, ContactMechanismPurposeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contactMechanismPurposes = entities.stream()
                            .map(ContactMechanismPurposeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contactMechanismPurposes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contactListGroup")
    static ContactListGroupObject contactListGroup(final DataFetchingEnvironment env,
            @GraphQLName("contactListGroupName") final String contactListGroupName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContactListGroup contactListGroup;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListGroupForm();

            commandForm.setContactListGroupName(contactListGroupName);
            commandForm.setUuid(id);

            contactListGroup = CDI.current().select(GetContactListGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contactListGroup == null ? null : new ContactListGroupObject(contactListGroup);
    }

    @GraphQLField
    @GraphQLName("contactListGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContactListGroupObject> contactListGroups(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContactListGroupObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListGroupsForm();
            var command = CDI.current().select(GetContactListGroupsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContactListGroupConstants.COMPONENT_VENDOR_NAME, ContactListGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contactListGroups = entities.stream()
                            .map(ContactListGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contactListGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("customerTypeContactListGroup")
    static CustomerTypeContactListGroupObject customerTypeContactListGroup(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName,
            @GraphQLName("contactListGroupName") @GraphQLNonNull final String contactListGroupName) {
        CustomerTypeContactListGroup customerTypeContactListGroup;

        try {
            var commandForm = ContactListUtil.getHome().getGetCustomerTypeContactListGroupForm();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setContactListGroupName(contactListGroupName);

            customerTypeContactListGroup = CDI.current().select(GetCustomerTypeContactListGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customerTypeContactListGroup == null ? null : new CustomerTypeContactListGroupObject(customerTypeContactListGroup);
    }

    @GraphQLField
    @GraphQLName("customerTypeContactListGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CustomerTypeContactListGroupObject> customerTypeContactListGroups(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") final String customerTypeName,
            @GraphQLName("contactListGroupName") final String contactListGroupName) {
        CountingPaginatedData<CustomerTypeContactListGroupObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetCustomerTypeContactListGroupsForm();
            var command = CDI.current().select(GetCustomerTypeContactListGroupsCommand.class).get();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setContactListGroupName(contactListGroupName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CustomerTypeContactListGroupConstants.COMPONENT_VENDOR_NAME, CustomerTypeContactListGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var customerTypeContactListGroups = entities.stream()
                            .map(CustomerTypeContactListGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, customerTypeContactListGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyTypeContactListGroup")
    static PartyTypeContactListGroupObject partyTypeContactListGroup(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName,
            @GraphQLName("contactListGroupName") @GraphQLNonNull final String contactListGroupName) {
        PartyTypeContactListGroup partyTypeContactListGroup;

        try {
            var commandForm = ContactListUtil.getHome().getGetPartyTypeContactListGroupForm();

            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setContactListGroupName(contactListGroupName);

            partyTypeContactListGroup = CDI.current().select(GetPartyTypeContactListGroupCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyTypeContactListGroup == null ? null : new PartyTypeContactListGroupObject(partyTypeContactListGroup);
    }

    @GraphQLField
    @GraphQLName("partyTypeContactListGroups")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyTypeContactListGroupObject> partyTypeContactListGroups(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") final String partyTypeName,
            @GraphQLName("contactListGroupName") final String contactListGroupName) {
        CountingPaginatedData<PartyTypeContactListGroupObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetPartyTypeContactListGroupsForm();
            var command = CDI.current().select(GetPartyTypeContactListGroupsCommand.class).get();

            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setContactListGroupName(contactListGroupName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyTypeContactListGroupConstants.COMPONENT_VENDOR_NAME, PartyTypeContactListGroupConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var partyTypeContactListGroups = entities.stream()
                            .map(PartyTypeContactListGroupObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyTypeContactListGroups);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contactListType")
    static ContactListTypeObject contactListType(final DataFetchingEnvironment env,
            @GraphQLName("contactListTypeName") final String contactListTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContactListType contactListType;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListTypeForm();

            commandForm.setContactListTypeName(contactListTypeName);
            commandForm.setUuid(id);

            contactListType = CDI.current().select(GetContactListTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contactListType == null ? null : new ContactListTypeObject(contactListType);
    }

    @GraphQLField
    @GraphQLName("contactListTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContactListTypeObject> contactListTypes(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContactListTypeObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListTypesForm();
            var command = CDI.current().select(GetContactListTypesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContactListTypeConstants.COMPONENT_VENDOR_NAME, ContactListTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contactListTypes = entities.stream()
                            .map(ContactListTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contactListTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contactList")
    static ContactListObject contactList(final DataFetchingEnvironment env,
            @GraphQLName("contactListName") final String contactListName,
            @GraphQLName("id") @GraphQLID final String id) {
        ContactList contactList;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListForm();

            commandForm.setContactListName(contactListName);
            commandForm.setUuid(id);

            contactList = CDI.current().select(GetContactListCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contactList == null ? null : new ContactListObject(contactList);
    }

    @GraphQLField
    @GraphQLName("contactLists")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContactListObject> contactLists(final DataFetchingEnvironment env) {
        CountingPaginatedData<ContactListObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListsForm();
            var command = CDI.current().select(GetContactListsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContactListConstants.COMPONENT_VENDOR_NAME, ContactListConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contactLists = entities.stream()
                            .map(ContactListObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contactLists);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("customerTypeContactList")
    static CustomerTypeContactListObject customerTypeContactList(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") @GraphQLNonNull final String customerTypeName,
            @GraphQLName("contactListName") @GraphQLNonNull final String contactListName) {
        CustomerTypeContactList customerTypeContactList;

        try {
            var commandForm = ContactListUtil.getHome().getGetCustomerTypeContactListForm();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setContactListName(contactListName);

            customerTypeContactList = CDI.current().select(GetCustomerTypeContactListCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return customerTypeContactList == null ? null : new CustomerTypeContactListObject(customerTypeContactList);
    }

    @GraphQLField
    @GraphQLName("customerTypeContactLists")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<CustomerTypeContactListObject> customerTypeContactLists(final DataFetchingEnvironment env,
            @GraphQLName("customerTypeName") final String customerTypeName,
            @GraphQLName("contactListName") final String contactListName) {
        CountingPaginatedData<CustomerTypeContactListObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetCustomerTypeContactListsForm();
            var command = CDI.current().select(GetCustomerTypeContactListsCommand.class).get();

            commandForm.setCustomerTypeName(customerTypeName);
            commandForm.setContactListName(contactListName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, CustomerTypeContactListConstants.COMPONENT_VENDOR_NAME, CustomerTypeContactListConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var customerTypeContactLists = entities.stream()
                            .map(CustomerTypeContactListObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, customerTypeContactLists);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyTypeContactList")
    static PartyTypeContactListObject partyTypeContactList(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") @GraphQLNonNull final String partyTypeName,
            @GraphQLName("contactListName") @GraphQLNonNull final String contactListName) {
        PartyTypeContactList partyTypeContactList;

        try {
            var commandForm = ContactListUtil.getHome().getGetPartyTypeContactListForm();

            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setContactListName(contactListName);

            partyTypeContactList = CDI.current().select(GetPartyTypeContactListCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyTypeContactList == null ? null : new PartyTypeContactListObject(partyTypeContactList);
    }

    @GraphQLField
    @GraphQLName("partyTypeContactLists")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyTypeContactListObject> partyTypeContactLists(final DataFetchingEnvironment env,
            @GraphQLName("partyTypeName") final String partyTypeName,
            @GraphQLName("contactListName") final String contactListName) {
        CountingPaginatedData<PartyTypeContactListObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetPartyTypeContactListsForm();
            var command = CDI.current().select(GetPartyTypeContactListsCommand.class).get();

            commandForm.setPartyTypeName(partyTypeName);
            commandForm.setContactListName(contactListName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyTypeContactListConstants.COMPONENT_VENDOR_NAME, PartyTypeContactListConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var partyTypeContactLists = entities.stream()
                            .map(PartyTypeContactListObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyTypeContactLists);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyContactList")
    static PartyContactListObject partyContactList(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("contactListName") final String contactListName,
            @GraphQLName("id") @GraphQLID final String id) {
        PartyContactList partyContactList;

        try {
            var commandForm = ContactListUtil.getHome().getGetPartyContactListForm();

            commandForm.setPartyName(partyName);
            commandForm.setContactListName(contactListName);
            commandForm.setUuid(id);

            partyContactList = CDI.current().select(GetPartyContactListCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyContactList == null ? null : new PartyContactListObject(partyContactList);
    }

    @GraphQLField
    @GraphQLName("partyContactLists")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyContactListObject> partyContactLists(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("contactListName") final String contactListName) {
        CountingPaginatedData<PartyContactListObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetPartyContactListsForm();
            var command = CDI.current().select(GetPartyContactListsCommand.class).get();

            commandForm.setPartyName(partyName);
            commandForm.setContactListName(contactListName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyContactListConstants.COMPONENT_VENDOR_NAME, PartyContactListConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var partyContactLists = entities.stream()
                            .map(PartyContactListObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyContactLists);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("contactListContactMechanismPurpose")
    static ContactListContactMechanismPurposeObject contactListContactMechanismPurpose(final DataFetchingEnvironment env,
            @GraphQLName("contactListName") final String contactListName,
            @GraphQLName("contactMechanismPurposeName") final String contactMechanismPurposeName) {
        ContactListContactMechanismPurpose contactListContactMechanismPurpose = null;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListContactMechanismPurposeForm();

            commandForm.setContactListName(contactListName);
            commandForm.setContactMechanismPurposeName(contactMechanismPurposeName);

            contactListContactMechanismPurpose = CDI.current().select(GetContactListContactMechanismPurposeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return contactListContactMechanismPurpose == null ? null : new ContactListContactMechanismPurposeObject(contactListContactMechanismPurpose);
    }

    @GraphQLField
    @GraphQLName("contactListContactMechanismPurposes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<ContactListContactMechanismPurposeObject> contactListContactMechanismPurposes(final DataFetchingEnvironment env,
            @GraphQLName("contactListName") final String contactListName) {
        CountingPaginatedData<ContactListContactMechanismPurposeObject> data;

        try {
            var commandForm = ContactListUtil.getHome().getGetContactListContactMechanismPurposesForm();
            var command = CDI.current().select(GetContactListContactMechanismPurposesCommand.class).get();

            commandForm.setContactListName(contactListName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, ContactListContactMechanismPurposeConstants.COMPONENT_VENDOR_NAME, ContactListContactMechanismPurposeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var contactListContactMechanismPurposes = entities.stream()
                            .map(ContactListContactMechanismPurposeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, contactListContactMechanismPurposes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("periodKind")
    static PeriodKindObject periodKind(final DataFetchingEnvironment env,
            @GraphQLName("periodKindName") final String periodKindName,
            @GraphQLName("id") @GraphQLID final String id) {
        PeriodKind periodKind;

        try {
            var commandForm = PeriodUtil.getHome().getGetPeriodKindForm();

            commandForm.setPeriodKindName(periodKindName);
            commandForm.setUuid(id);

            periodKind = CDI.current().select(GetPeriodKindCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return periodKind == null ? null : new PeriodKindObject(periodKind);
    }

    @GraphQLField
    @GraphQLName("periodKinds")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PeriodKindObject> periodKinds(final DataFetchingEnvironment env) {
        CountingPaginatedData<PeriodKindObject> data;

        try {
            var commandForm = PeriodUtil.getHome().getGetPeriodKindsForm();
            var command = CDI.current().select(GetPeriodKindsCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PeriodKindConstants.COMPONENT_VENDOR_NAME, PeriodKindConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var periodKinds = entities.stream()
                            .map(PeriodKindObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, periodKinds);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("periodType")
    static PeriodTypeObject periodType(final DataFetchingEnvironment env,
            @GraphQLName("periodKindName") final String periodKindName,
            @GraphQLName("periodTypeName") final String periodTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        PeriodType periodType;

        try {
            var commandForm = PeriodUtil.getHome().getGetPeriodTypeForm();

            commandForm.setPeriodKindName(periodKindName);
            commandForm.setPeriodTypeName(periodTypeName);
            commandForm.setUuid(id);

            periodType = CDI.current().select(GetPeriodTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return periodType == null ? null : new PeriodTypeObject(periodType);
    }

    @GraphQLField
    @GraphQLName("periodTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PeriodTypeObject> periodTypes(final DataFetchingEnvironment env,
            @GraphQLName("periodKindName") @GraphQLNonNull final String periodKindName) {
        CountingPaginatedData<PeriodTypeObject> data;

        try {
            var commandForm = PeriodUtil.getHome().getGetPeriodTypesForm();
            var command = CDI.current().select(GetPeriodTypesCommand.class).get();

            commandForm.setPeriodKindName(periodKindName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PeriodTypeConstants.COMPONENT_VENDOR_NAME, PeriodTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var periodTypes = entities.stream()
                            .map(PeriodTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, periodTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("fiscalPeriod")
    static FiscalPeriodObject fiscalPeriod(final DataFetchingEnvironment env,
            @GraphQLName("periodName") final String periodName,
            @GraphQLName("id") @GraphQLID final String id) {
        try {
            var form = PeriodUtil.getHome().getGetFiscalPeriodForm();

            form.setPeriodName(periodName);
            form.setUuid(id);

            var period = CDI.current().select(GetFiscalPeriodCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), form);

            return period == null ? null : new FiscalPeriodObject(period);
        } catch(NamingException ex) {
            throw new RuntimeException(ex);
        }
    }

    @GraphQLField
    @GraphQLName("fiscalPeriods")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<FiscalPeriodObject> fiscalPeriods(final DataFetchingEnvironment env,
            @GraphQLName("parentPeriodName") final String parentPeriodName,
            @GraphQLName("periodTypeName") final String periodTypeName) {
        CountingPaginatedData<FiscalPeriodObject> data = null;

        try {
            var form = PeriodUtil.getHome().getGetFiscalPeriodsForm();
            var command = CDI.current().select(GetFiscalPeriodsCommand.class).get();

            form.setParentPeriodName(parentPeriodName);
            form.setPeriodTypeName(periodTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), form);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PeriodConstants.COMPONENT_VENDOR_NAME,
                        PeriodConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), form);

                    var fiscalPeriodObjects = entities.stream().map(FiscalPeriodObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    return new CountedObjects<>(objectLimiter, fiscalPeriodObjects);
                }
            }
        } catch(NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }


    @GraphQLField
    @GraphQLName("linkCardinality")
    static LinkCardinalityObject linkCardinality(final DataFetchingEnvironment env,
            @GraphQLName("linkCardinalityName") final String linkCardinalityName,
            @GraphQLName("id") @GraphQLID final String id) {
        LinkCardinality linkCardinality;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkCardinalityForm();

            commandForm.setLinkCardinalityName(linkCardinalityName);
            commandForm.setUuid(id);

            linkCardinality = CDI.current().select(GetLinkCardinalityCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return linkCardinality == null ? null : new LinkCardinalityObject(linkCardinality);
    }

    @GraphQLField
    @GraphQLName("linkCardinalities")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LinkCardinalityObject> linkCardinalities(final DataFetchingEnvironment env) {
        CountingPaginatedData<LinkCardinalityObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkCardinalitiesForm();
            var command = CDI.current().select(GetLinkCardinalitiesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LinkCardinalityConstants.COMPONENT_VENDOR_NAME, LinkCardinalityConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var linkCardinalities = entities.stream()
                            .map(LinkCardinalityObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, linkCardinalities);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("linkDirectionality")
    static LinkDirectionalityObject linkDirectionality(final DataFetchingEnvironment env,
            @GraphQLName("linkDirectionalityName") final String linkDirectionalityName,
            @GraphQLName("id") @GraphQLID final String id) {
        LinkDirectionality linkDirectionality;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkDirectionalityForm();

            commandForm.setLinkDirectionalityName(linkDirectionalityName);
            commandForm.setUuid(id);

            linkDirectionality = CDI.current().select(GetLinkDirectionalityCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return linkDirectionality == null ? null : new LinkDirectionalityObject(linkDirectionality);
    }

    @GraphQLField
    @GraphQLName("linkDirectionalities")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LinkDirectionalityObject> linkDirectionalities(final DataFetchingEnvironment env) {
        CountingPaginatedData<LinkDirectionalityObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkDirectionalitiesForm();
            var command = CDI.current().select(GetLinkDirectionalitiesCommand.class).get();

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LinkDirectionalityConstants.COMPONENT_VENDOR_NAME, LinkDirectionalityConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var linkDirectionalities = entities.stream()
                            .map(LinkDirectionalityObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, linkDirectionalities);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("link")
    static LinkObject link(final DataFetchingEnvironment env,
            @GraphQLName("linkTypeName") @GraphQLNonNull final String linkTypeName,
            @GraphQLName("sourceId") @GraphQLNonNull @GraphQLID final String sourceId,
            @GraphQLName("targetId") @GraphQLNonNull @GraphQLID final String targetId) {
        Link link;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkForm();

            commandForm.setLinkTypeName(linkTypeName);
            commandForm.setSourceUuid(sourceId);
            commandForm.setTargetUuid(targetId);

            link = CDI.current().select(GetLinkCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return link == null ? null : new LinkObject(link);
    }

    @GraphQLField
    @GraphQLName("links")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LinkObject> links(final DataFetchingEnvironment env,
            @GraphQLName("linkTypeName") final String linkTypeName,
            @GraphQLName("sourceId") @GraphQLID final String sourceId,
            @GraphQLName("targetId") @GraphQLID final String targetId) {
        CountingPaginatedData<LinkObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetLinksForm();
            var command = CDI.current().select(GetLinksCommand.class).get();

            commandForm.setLinkTypeName(linkTypeName);
            commandForm.setSourceUuid(sourceId);
            commandForm.setTargetUuid(targetId);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LinkConstants.COMPONENT_VENDOR_NAME, LinkConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);
                    var links = entities.stream()
                            .map(LinkObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, links);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("linkType")
    static LinkTypeObject linkType(final DataFetchingEnvironment env,
            @GraphQLName("linkTypeName") final String linkTypeName,
            @GraphQLName("id") @GraphQLID final String id) {
        LinkType linkType;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkTypeForm();

            commandForm.setLinkTypeName(linkTypeName);
            commandForm.setUuid(id);

            linkType = CDI.current().select(GetLinkTypeCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return linkType == null ? null : new LinkTypeObject(linkType);
    }

    @GraphQLField
    @GraphQLName("linkTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LinkTypeObject> linkTypes(final DataFetchingEnvironment env,
            @GraphQLName("parentLinkTypeName") final String parentLinkTypeName,
            @GraphQLName("sourceComponentVendorName") final String sourceComponentVendorName,
            @GraphQLName("sourceEntityTypeName") final String sourceEntityTypeName,
            @GraphQLName("targetComponentVendorName") final String targetComponentVendorName,
            @GraphQLName("targetEntityTypeName") final String targetEntityTypeName,
            @GraphQLName("linkCardinalityName") final String linkCardinalityName,
            @GraphQLName("linkDirectionalityName") final String linkDirectionalityName,
            @GraphQLName("inverseLinkTypeName") final String inverseLinkTypeName) {
        CountingPaginatedData<LinkTypeObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkTypesForm();
            var command = CDI.current().select(GetLinkTypesCommand.class).get();

            commandForm.setParentLinkTypeName(parentLinkTypeName);
            commandForm.setSourceComponentVendorName(sourceComponentVendorName);
            commandForm.setSourceEntityTypeName(sourceEntityTypeName);
            commandForm.setTargetComponentVendorName(targetComponentVendorName);
            commandForm.setTargetEntityTypeName(targetEntityTypeName);
            commandForm.setLinkCardinalityName(linkCardinalityName);
            commandForm.setLinkDirectionalityName(linkDirectionalityName);
            commandForm.setInverseLinkTypeName(inverseLinkTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LinkTypeConstants.COMPONENT_VENDOR_NAME, LinkTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var linkTypes = entities.stream()
                            .map(LinkTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, linkTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("linkTypeTranslation")
    static LinkTypeTranslationObject linkTypeTranslation(final DataFetchingEnvironment env,
            @GraphQLName("linkTypeName") @GraphQLNonNull final String linkTypeName,
            @GraphQLName("languageIsoName") @GraphQLNonNull final String languageIsoName) {
        LinkTypeTranslation linkTypeTranslation;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkTypeTranslationForm();

            commandForm.setLinkTypeName(linkTypeName);
            commandForm.setLanguageIsoName(languageIsoName);

            linkTypeTranslation = CDI.current().select(GetLinkTypeTranslationCommand.class).get().getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return linkTypeTranslation == null ? null : new LinkTypeTranslationObject(linkTypeTranslation);
    }

    @GraphQLField
    @GraphQLName("linkTypeTranslations")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<LinkTypeTranslationObject> linkTypeTranslations(final DataFetchingEnvironment env,
            @GraphQLName("linkTypeName") @GraphQLNonNull final String linkTypeName) {
        CountingPaginatedData<LinkTypeTranslationObject> data;

        try {
            var commandForm = CoreUtil.getHome().getGetLinkTypeTranslationsForm();
            var command = CDI.current().select(GetLinkTypeTranslationsCommand.class).get();

            commandForm.setLinkTypeName(linkTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(getUserVisitPK(env), commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, LinkTypeTranslationConstants.COMPONENT_VENDOR_NAME, LinkTypeTranslationConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(getUserVisitPK(env), commandForm);

                    var linkTypeTranslations = entities.stream()
                            .map(LinkTypeTranslationObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, linkTypeTranslations);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyEntityInstancePosition")
    static PartyEntityInstancePositionObject partyEntityInstancePosition(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("entityInstanceId") @GraphQLID @GraphQLNonNull final String entityInstanceId) {
        PartyEntityInstancePosition partyEntityInstancePosition;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyEntityInstancePositionForm();

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setUuid(entityInstanceId);

            partyEntityInstancePosition = CDI.current().select(GetPartyEntityInstancePositionCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyEntityInstancePosition == null ? null : new PartyEntityInstancePositionObject(partyEntityInstancePosition);
    }

    @GraphQLField
    @GraphQLName("partyEntityInstancePositions")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyEntityInstancePositionObject> partyEntityInstancePositions(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("entityInstanceId") @GraphQLID final String entityInstanceId) {
        CountingPaginatedData<PartyEntityInstancePositionObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyEntityInstancePositionsForm();
            var command = CDI.current().select(GetPartyEntityInstancePositionsCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setUuid(entityInstanceId);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyEntityInstancePositionConstants.COMPONENT_VENDOR_NAME,
                        PartyEntityInstancePositionConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(userVisitPK, commandForm);
                    var partyEntityInstancePositions = entities.stream()
                            .map(PartyEntityInstancePositionObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyEntityInstancePositions);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyApplicationViewCamera")
    static PartyApplicationViewCameraObject partyApplicationViewCamera(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("applicationViewName") @GraphQLNonNull final String applicationViewName,
            @GraphQLName("contextId") @GraphQLID final String contextEntityInstanceId) {
        PartyApplicationViewCamera partyApplicationViewCamera;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationViewCameraForm();

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationViewName(applicationViewName);
            commandForm.setContextUuid(contextEntityInstanceId);

            partyApplicationViewCamera = CDI.current().select(GetPartyApplicationViewCameraCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyApplicationViewCamera == null ? null : new PartyApplicationViewCameraObject(partyApplicationViewCamera);
    }

    @GraphQLField
    @GraphQLName("partyApplicationViewCameras")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyApplicationViewCameraObject> partyApplicationViewCameras(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationViewName") final String applicationViewName,
            @GraphQLName("contextId") @GraphQLID final String contextEntityInstanceId) {
        CountingPaginatedData<PartyApplicationViewCameraObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationViewCamerasForm();
            var command = CDI.current().select(GetPartyApplicationViewCamerasCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationViewName(applicationViewName);
            commandForm.setContextUuid(contextEntityInstanceId);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyApplicationViewCameraConstants.COMPONENT_VENDOR_NAME,
                        PartyApplicationViewCameraConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(userVisitPK, commandForm);
                    var partyApplicationViewCameras = entities.stream()
                            .map(PartyApplicationViewCameraObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyApplicationViewCameras);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyApplicationViewCameraPreference")
    static PartyApplicationViewCameraPreferenceObject partyApplicationViewCameraPreference(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") @GraphQLNonNull final String applicationName,
            @GraphQLName("applicationViewName") @GraphQLNonNull final String applicationViewName,
            @GraphQLName("contextId") @GraphQLID final String contextEntityInstanceId) {
        PartyApplicationViewCameraPreference partyApplicationViewCameraPreference;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationViewCameraPreferenceForm();

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationViewName(applicationViewName);
            commandForm.setUuid(contextEntityInstanceId);

            partyApplicationViewCameraPreference = CDI.current().select(GetPartyApplicationViewCameraPreferenceCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyApplicationViewCameraPreference == null ? null : new PartyApplicationViewCameraPreferenceObject(partyApplicationViewCameraPreference);
    }

    @GraphQLField
    @GraphQLName("partyApplicationViewCameraPreferences")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyApplicationViewCameraPreferenceObject> partyApplicationViewCameraPreferences(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("applicationName") final String applicationName,
            @GraphQLName("applicationViewName") final String applicationViewName,
            @GraphQLName("contextId") @GraphQLID final String contextEntityInstanceId) {
        CountingPaginatedData<PartyApplicationViewCameraPreferenceObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyApplicationViewCameraPreferencesForm();
            var command = CDI.current().select(GetPartyApplicationViewCameraPreferencesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setPartyName(partyName);
            commandForm.setApplicationName(applicationName);
            commandForm.setApplicationViewName(applicationViewName);
            commandForm.setUuid(contextEntityInstanceId);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyApplicationViewCameraPreferenceConstants.COMPONENT_VENDOR_NAME,
                        PartyApplicationViewCameraPreferenceConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(userVisitPK, commandForm);
                    var partyApplicationViewCameraPreferences = entities.stream()
                            .map(PartyApplicationViewCameraPreferenceObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyApplicationViewCameraPreferences);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

    @GraphQLField
    @GraphQLName("partyEntityType")
    @GraphQLDescription("Gets a party's entity type preference. If partyName is omitted, creates a missing preference for the caller"
            + " with both confirmation flags enabled.")
    static PartyEntityTypeObject partyEntityType(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("componentVendorName") @GraphQLNonNull final String componentVendorName,
            @GraphQLName("entityTypeName") @GraphQLNonNull final String entityTypeName) {
        PartyEntityType partyEntityType;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyEntityTypeForm();

            commandForm.setPartyName(partyName);
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            partyEntityType = CDI.current().select(GetPartyEntityTypeCommand.class).get()
                    .getEntityForGraphQl(getUserVisitPK(env), commandForm);
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return partyEntityType == null ? null : new PartyEntityTypeObject(partyEntityType);
    }

    @GraphQLField
    @GraphQLName("partyEntityTypes")
    @GraphQLNonNull
    @GraphQLConnection(connectionFetcher = CountingDataConnectionFetcher.class)
    static CountingPaginatedData<PartyEntityTypeObject> partyEntityTypes(final DataFetchingEnvironment env,
            @GraphQLName("partyName") final String partyName,
            @GraphQLName("componentVendorName") final String componentVendorName,
            @GraphQLName("entityTypeName") final String entityTypeName) {
        CountingPaginatedData<PartyEntityTypeObject> data;

        try {
            var commandForm = PartyUtil.getHome().getGetPartyEntityTypesForm();
            var command = CDI.current().select(GetPartyEntityTypesCommand.class).get();
            var userVisitPK = getUserVisitPK(env);

            commandForm.setPartyName(partyName);
            commandForm.setComponentVendorName(componentVendorName);
            commandForm.setEntityTypeName(entityTypeName);

            var totalEntities = command.getTotalEntitiesForGraphQl(userVisitPK, commandForm);
            if(totalEntities == null) {
                data = Connections.emptyConnection();
            } else {
                try(var objectLimiter = new ObjectLimiter(env, PartyEntityTypeConstants.COMPONENT_VENDOR_NAME,
                        PartyEntityTypeConstants.ENTITY_TYPE_NAME, totalEntities)) {
                    var entities = command.getEntitiesForGraphQl(userVisitPK, commandForm);
                    var partyEntityTypes = entities.stream()
                            .map(PartyEntityTypeObject::new)
                            .collect(Collectors.toCollection(() -> new ArrayList<>(entities.size())));

                    data = new CountedObjects<>(objectLimiter, partyEntityTypes);
                }
            }
        } catch (NamingException ex) {
            throw new RuntimeException(ex);
        }

        return data;
    }

}
