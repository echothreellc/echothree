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

package com.echothree.ui.cli.dataloader.util.data.handler.content;

import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.control.user.content.common.ContentService;
import com.echothree.control.user.content.common.form.ContentFormFactory;
import com.echothree.ui.cli.dataloader.util.data.InitialDataParser;
import com.echothree.ui.cli.dataloader.util.data.handler.BaseHandler;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public class ContentWebAddressHandler
        extends BaseHandler {

    ContentService contentService;
    String contentWebAddressName;
    
    /** Creates a new instance of ContentWebAddressHandler */
    public ContentWebAddressHandler(InitialDataParser initialDataParser, BaseHandler parentHandler, String contentWebAddressName)
            throws SAXException {
        super(initialDataParser, parentHandler);
        
        contentService = lookupService(ContentService.class, ContentUtil::getHome);
        
        this.contentWebAddressName = contentWebAddressName;
    }
    
    @Override
    public void startElement(String namespaceURI, String localName, String qName, Attributes attrs)
    throws SAXException {
        if(localName.equals("contentWebAddressDescription")) {
            var createContentWebAddressDescriptionForm = ContentFormFactory.getCreateContentWebAddressDescriptionForm();

            createContentWebAddressDescriptionForm.setContentWebAddressName(contentWebAddressName);
            createContentWebAddressDescriptionForm.set(getAttrsMap(attrs));

            checkCommandResult(createContentWebAddressDescriptionForm,
                    contentService.createContentWebAddressDescription(initialDataParser.getUserVisit(), createContentWebAddressDescriptionForm));
        } else if(localName.equals("contentWebAddressCorsPolicy")) {
            var createContentWebAddressCorsPolicyForm = ContentFormFactory.getCreateContentWebAddressCorsPolicyForm();

            createContentWebAddressCorsPolicyForm.set(getAttrsMap(attrs));
            createContentWebAddressCorsPolicyForm.setContentWebAddressName(contentWebAddressName);

            checkCommandResult(createContentWebAddressCorsPolicyForm,
                    contentService.createContentWebAddressCorsPolicy(initialDataParser.getUserVisit(), createContentWebAddressCorsPolicyForm));
        } else if(localName.equals("contentWebAddressServer")) {
            var createContentWebAddressServerForm = ContentFormFactory.getCreateContentWebAddressServerForm();

            createContentWebAddressServerForm.setContentWebAddressName(contentWebAddressName);
            createContentWebAddressServerForm.set(getAttrsMap(attrs));

            checkCommandResult(createContentWebAddressServerForm,
                    contentService.createContentWebAddressServer(initialDataParser.getUserVisit(), createContentWebAddressServerForm));
        }
    }
    
    @Override
    public void endElement(String namespaceURI, String localName, String qName)
    throws SAXException {
        if(localName.equals("contentWebAddress")) {
            initialDataParser.popHandler();
        }
    }
    
}
