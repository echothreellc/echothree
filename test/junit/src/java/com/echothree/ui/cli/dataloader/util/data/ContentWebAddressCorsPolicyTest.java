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

package com.echothree.ui.cli.dataloader.util.data;

import com.echothree.control.user.content.common.ContentRemote;
import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.control.user.content.common.form.CreateContentWebAddressCorsPolicyForm;
import com.echothree.model.control.core.common.Services;
import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.ui.cli.dataloader.util.data.handler.content.ContentWebAddressHandler;
import com.echothree.util.common.command.CommandResult;
import com.echothree.util.common.command.ExecutionResult;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.xml.parsers.SAXParserFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import static org.junit.jupiter.api.Assertions.*;

@Isolated("Temporarily replaces the cached ContentUtil remote for the dataloader")
class ContentWebAddressCorsPolicyTest {

    @Test
    void onlyHttpAndHttpsAreEligibleWithStandardSeedPorts() throws Exception {
        var corsServicePorts = new HashMap<String, String>();

        try(var seed = InitialDataParser.class.getResourceAsStream("/InitialServers.xml")) {
            assertNotNull(seed);
            SAXParserFactory.newNSInstance().newSAXParser().parse(seed, new DefaultHandler() {
                @Override
                public void startElement(String uri, String localName, String qName, Attributes attributes) {
                    if("service".equals(localName)) {
                        var serviceName = attributes.getValue("serviceName");

                        if(Services.isCorsService(serviceName)) {
                            corsServicePorts.put(serviceName, attributes.getValue("port"));
                        }
                    }
                }
            });
        }

        assertEquals(Map.of("HTTP", "80", "HTTPS", "443"), corsServicePorts);
        assertFalse(Services.isCorsService("UNKNOWN"));
    }

    @Test
    void loadsExplicitPoliciesForSeededAddresses() throws Exception {
        var approvals = new HashSet<String>();
        var dataLoaderUserVisitPK = new UserVisitPK(1L);
        var parser = new InitialDataParser("/InitialContent.xml") {
            @Override
            public UserVisitPK getUserVisit() {
                return dataLoaderUserVisitPK;
            }
        };
        var contentRemote = (ContentRemote)Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{ContentRemote.class}, (proxy, method, arguments) -> {
                    assertEquals("createContentWebAddressCorsPolicy", method.getName());
                    assertEquals(dataLoaderUserVisitPK, arguments[0]);
                    var form = (CreateContentWebAddressCorsPolicyForm)arguments[1];
                    assertEquals("HTTPS", form.getServiceName());
                    assertTrue(approvals.add(form.getContentWebAddressName()));
                    return new CommandResult<>(null, null, new ExecutionResult<>(null, null, null));
                });

        var cachedRemote = ContentUtil.class.getDeclaredField("cachedRemote");
        cachedRemote.setAccessible(true);
        var previousRemote = cachedRemote.get(null);

        try(var seed = InitialDataParser.class.getResourceAsStream("/InitialContent.xml")) {
            cachedRemote.set(null, contentRemote);
            assertNotNull(seed);
            SAXParserFactory.newNSInstance().newSAXParser().parse(seed, new DefaultHandler() {
                private ContentWebAddressHandler handler;

                @Override
                public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
                    switch(localName) {
                        case "contentWebAddress" -> handler = new ContentWebAddressHandler(parser, null,
                                attributes.getValue("contentWebAddressName"));
                        case "contentWebAddressCorsPolicy" -> {
                            assertNull(attributes.getValue("port"));
                            handler.startElement(uri, localName, qName, attributes);
                        }
                    }
                }
            });
        } finally {
            cachedRemote.set(null, previousRemote);
        }

        assertEquals(Set.of("localhost", "127.0.0.1"), approvals);
    }
}
