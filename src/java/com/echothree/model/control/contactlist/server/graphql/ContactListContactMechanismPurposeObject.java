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

package com.echothree.model.control.contactlist.server.graphql;

import com.echothree.model.control.contact.server.graphql.ContactMechanismPurposeObject;
import com.echothree.model.control.contact.server.graphql.ContactSecurityUtils;
import com.echothree.model.control.graphql.server.graphql.BaseEntityInstanceObject;
import com.echothree.model.data.contactlist.server.entity.ContactListContactMechanismPurpose;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.schema.DataFetchingEnvironment;

@GraphQLDescription("contact list contact mechanism purpose object")
@GraphQLName("ContactListContactMechanismPurpose")
public class ContactListContactMechanismPurposeObject
        extends BaseEntityInstanceObject {

    private final ContactListContactMechanismPurpose contactListContactMechanismPurpose; // Always Present

    public ContactListContactMechanismPurposeObject(ContactListContactMechanismPurpose contactListContactMechanismPurpose) {
        super(contactListContactMechanismPurpose.getPrimaryKey());

        this.contactListContactMechanismPurpose = contactListContactMechanismPurpose;
    }

    @GraphQLField
    @GraphQLDescription("contact list")
    public ContactListObject getContactList(final DataFetchingEnvironment env) {
        var contactList = contactListContactMechanismPurpose.getLastDetail().getContactList();

        return ContactListSecurityUtils.getHasContactListAccess(env) ? new ContactListObject(contactList) : null;
    }

    @GraphQLField
    @GraphQLDescription("contact mechanism purpose")
    public ContactMechanismPurposeObject getContactMechanismPurpose(final DataFetchingEnvironment env) {
        var contactMechanismPurpose = contactListContactMechanismPurpose.getLastDetail().getContactMechanismPurpose();

        return ContactSecurityUtils.getHasContactMechanismPurposeAccess(env) ? new ContactMechanismPurposeObject(contactMechanismPurpose) : null;
    }

    @GraphQLField
    @GraphQLDescription("is default")
    @GraphQLNonNull
    public boolean getIsDefault() {
        return contactListContactMechanismPurpose.getLastDetail().getIsDefault();
    }

    @GraphQLField
    @GraphQLDescription("sort order")
    @GraphQLNonNull
    public int getSortOrder() {
        return contactListContactMechanismPurpose.getLastDetail().getSortOrder();
    }

}
