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

package com.echothree.ui.cli.database.util.definition;

import java.io.IOException;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.ext.EntityResolver2;

public class CustomEntityResolver implements EntityResolver2 {

    private static final String DATABASE_DEFINITION_DTD = "/DatabaseDefinition.dtd";

    @Override
    public InputSource getExternalSubset(String name, String baseURI) {
        return null;
    }

    @Override
    public InputSource resolveEntity(String name, String publicId, String baseURI, String systemId)
            throws IOException, SAXException {
        // Use the literal system ID so XML resources in other directories can reference the bundled DTD.
        return resolveEntity(publicId, systemId);
    }

    @Override
    public InputSource resolveEntity(String publicId, String systemId)
            throws IOException, SAXException {
        // If we don't handle this special case there, the parser will attempt to retrieve the
        // DTD from a file instead of a resource.
        var resource = DatabaseDefinitionParser.class.getResource(DATABASE_DEFINITION_DTD);

        if(resource == null) {
            throw new SAXException("Database definition DTD resource not found: " + DATABASE_DEFINITION_DTD);
        }

        if(systemId != null && (systemId.equals("DatabaseDefinition.dtd") || systemId.equals(resource.toExternalForm()))) {

            var inputSource = new InputSource(resource.openStream());
            inputSource.setPublicId(publicId);
            inputSource.setSystemId(resource.toExternalForm());
            return inputSource;
        }

        throw new SAXException("External entity resolution is not permitted: " + systemId);
    }

}
