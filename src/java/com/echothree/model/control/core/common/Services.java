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

package com.echothree.model.control.core.common;

public enum Services {

    DomainTCP,
    DomainUDP,
    HTTP,
    HTTPS,
    FTP,
    SMTP,
    POP3,
    MySQL,
    Scale10001;

    public static boolean isCorsService(String serviceName) {
        return standardWebPort(serviceName) > 0;
    }

    public static int standardWebPort(String serviceName) {
        int port = -1;

        if(HTTP.name().equals(serviceName)) {
            port = 80;
        } else if(HTTPS.name().equals(serviceName)) {
            port = 443;
        }

        return port;
    }

}
