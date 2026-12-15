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

package com.echothree.view.client.web.util;

import com.echothree.control.user.content.common.ContentUtil;
import com.echothree.model.control.core.common.Services;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.benmanes.caffeine.cache.Ticker;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_MAX_AGE;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS;
import static com.google.common.net.HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD;
import static com.google.common.net.HttpHeaders.ORIGIN;
import static com.google.common.net.HttpHeaders.VARY;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import javax.naming.NamingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import static javax.ws.rs.HttpMethod.OPTIONS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static org.wildfly.security.http.HttpConstants.HTTP;
import static org.wildfly.security.http.HttpConstants.HTTPS;

/** Checks shared Content Web Address approvals against a servlet's supported methods and headers. */
public final class CorsPolicyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(CorsPolicyEvaluator.class);
    private static final Lookup sharedLookup = Lookup.cached(CorsPolicyEvaluator::lookup, Ticker.systemTicker());

    private final List<String> methods;
    private final List<String> requestHeaders;
    private final Lookup lookup;

    @FunctionalInterface
    public interface Lookup {
        boolean find(Origin origin) throws NamingException;

        // Only the origin decision is shared. Check methods and headers on every request.
        static Lookup cached(Lookup source, Ticker ticker) {
            LoadingCache<Origin, Boolean> cache = Caffeine.newBuilder()
                    .maximumSize(1_000)
                    .expireAfterWrite(60, TimeUnit.SECONDS)
                    .ticker(ticker)
                    .build(source::find);

            return cache::get;
        }
    }

    public CorsPolicyEvaluator(List<String> methods, List<String> requestHeaders) {
        this(methods, requestHeaders, sharedLookup);
    }

    public CorsPolicyEvaluator(List<String> methods, List<String> requestHeaders, Lookup lookup) {
        this.methods = List.copyOf(methods);
        this.requestHeaders = List.copyOf(requestHeaders);
        this.lookup = lookup;
    }

    public record Origin(String scheme, String host, int port) {

        public static Origin parse(String value) {
            Origin origin = null;

            try {
                var uri = new URI(value);
                var scheme = uri.getScheme();
                var host = uri.getHost();
                var defaultPort = scheme == null ? -1 : Services.standardWebPort(scheme.toUpperCase(Locale.ROOT));
                var port = uri.getPort() == -1 ? defaultPort : uri.getPort();

                // Require the browser's canonical serialization, including omission of default ports.
                if((HTTPS.equals(scheme) || HTTP.equals(scheme)) && host != null && port > 0 && port <= 65535
                        && value.equals(scheme + "://" + host.toLowerCase(Locale.ROOT) + (port == defaultPort ? "" : ":" + port))) {
                    origin = new Origin(scheme, host, port);
                }
            } catch(URISyntaxException ignored) {
                // Invalid and opaque origins are never eligible.
            }

            return origin;
        }

        boolean hasStandardPort() {
            return port == Services.standardWebPort(scheme.toUpperCase(Locale.ROOT));
        }

        // Use the container's public request coordinates, never client-supplied forwarding headers.
        boolean sameOrigin(HttpServletRequest request) {
            return scheme.equals(request.getScheme()) && host.equalsIgnoreCase(request.getServerName()) && port == request.getServerPort();
        }
    }

    private static boolean lookup(Origin origin) throws NamingException {
        var service = ContentUtil.getHome();

        var form = service.getGetCorsPolicyForm();
        form.setContentWebAddressName(origin.host());
        form.setServiceName(origin.scheme().toUpperCase(Locale.ROOT));
        form.setPort(Integer.toString(origin.port()));

        var command = service.getCorsPolicy(form);

        // A failed load must not be cached as a definitive denial.
        if(command.hasErrors() || command.getResult() == null) {
            throw new IllegalStateException("Content service could not resolve the CORS policy");
        }

        return command.getResult().getAllowed();
    }

    private boolean supportedMethod(String method) {
        return methods.contains(method);
    }

    private boolean validPreflight(HttpServletRequest request) {
        var requestedMethods = Collections.list(request.getHeaders(ACCESS_CONTROL_REQUEST_METHOD));
        var valid = requestedMethods.size() == 1 && supportedMethod(requestedMethods.getFirst());

        for(var line : Collections.list(request.getHeaders(ACCESS_CONTROL_REQUEST_HEADERS))) {
            for(var header : line.split(",", -1)) {
                var name = header.trim();
                valid &= requestHeaders.stream().anyMatch(name::equalsIgnoreCase);
            }
        }

        return valid;
    }

    public boolean evaluate(HttpServletRequest request, HttpServletResponse response) {
        var options = OPTIONS.equals(request.getMethod());
        var origins = Collections.list(request.getHeaders(ORIGIN));
        var allowed = false;

        response.addHeader(VARY, ORIGIN);
        if(origins.isEmpty()) {
            allowed = true;
        } else if(origins.size() == 1) {
            var value = origins.getFirst();
            var origin = Origin.parse(value);

            if(origin != null && origin.sameOrigin(request)) {
                allowed = true;
            } else if(origin != null && origin.hasStandardPort() && (options ? validPreflight(request) : supportedMethod(request.getMethod()))) {
                try {
                    allowed = lookup.find(origin);
                } catch(NamingException | RuntimeException e) {
                    log.error("CORS policy lookup failed", e);
                }

                if(allowed) {
                    response.setHeader(ACCESS_CONTROL_ALLOW_ORIGIN, value);
                    response.setHeader(ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");

                    if(options) {
                        response.setHeader(ACCESS_CONTROL_ALLOW_METHODS, String.join(", ", methods));

                        if(!requestHeaders.isEmpty()) {
                            response.setHeader(ACCESS_CONTROL_ALLOW_HEADERS, String.join(", ", requestHeaders));
                        }

                        response.setHeader(ACCESS_CONTROL_MAX_AGE, "300"); // 5 minutes
                    }
                }
            }
        }

        if(!allowed) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        } else if(options) {
            response.setHeader("Allow", String.join(", ", methods) + ", " + OPTIONS);
        }

        return allowed;
    }
}
