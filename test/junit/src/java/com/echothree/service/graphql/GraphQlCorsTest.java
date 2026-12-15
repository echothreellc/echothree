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

package com.echothree.service.graphql;

import com.echothree.model.data.user.common.pk.UserVisitPK;
import com.echothree.service.graphql.internal.HttpRequestHandler;
import com.echothree.view.client.web.WebConstants;
import com.echothree.view.client.web.util.CorsPolicyEvaluator;
import com.echothree.view.client.web.util.CorsPolicyEvaluator.Origin;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.naming.NamingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GraphQlCorsTest {

    private static final String ORIGIN = "https://shop.example.com";

    private final Map<String, List<String>> headers = new HashMap<>();
    private final Map<String, String> responseHeaders = new HashMap<>();
    private final UserVisitPK userVisitPK = new UserVisitPK(1001L);
    private String method = "POST";
    private int sessionReads;
    private int status = 200;
    private int dispatches;
    private int lookups;
    private Boolean approval = true;

    private long elapsedSeconds;
    private final CorsPolicyEvaluator.Lookup lookup = CorsPolicyEvaluator.Lookup.cached(origin -> {
        lookups++;
        if(approval == null) {
            throw new NamingException("Policy service unavailable");
        }
        return origin.equals(new Origin("https", "shop.example.com", 443)) && approval;
    }, () -> TimeUnit.SECONDS.toNanos(elapsedSeconds));

    private final CorsPolicyEvaluator cors = new CorsPolicyEvaluator(GraphQlServlet.CORS_METHODS,
            GraphQlServlet.CORS_HEADERS, lookup);

    private final GraphQlServlet servlet = new GraphQlServlet(cors) {
        @Override
        void dispatch(HttpServletRequest request, HttpServletResponse response, HttpRequestHandler handler) {
            dispatches++;
            try {
                handler.handle(request, response);
            } catch(Exception e) {
                throw new AssertionError(e);
            }
        }
    };

    private final HttpSession session = (HttpSession)Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{HttpSession.class}, (proxy, call, args) -> {
                assertEquals("getAttribute", call.getName());
                assertEquals(WebConstants.Session_USER_VISIT, args[0]);
                sessionReads++;
                return userVisitPK;
            });

    // Unexpected calls (including reading the body) fail the test.
    private final HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{HttpServletRequest.class}, (proxy, call, args) -> switch(call.getName()) {
                case "getHeaders" -> Collections.enumeration(headers.getOrDefault(args[0], List.of()));
                case "getMethod" -> method;
                case "getScheme" -> "https";
                case "getServerName" -> "api.example.com";
                case "getServerPort" -> 443;
                case "getSession" -> {
                    assertEquals(true, args[0]);
                    yield session;
                }
                case "getContentType" -> "text/plain";
                case "getPathInfo" -> "/";
                case "getParameter" -> null;
                default -> throw new AssertionError(call);
            });

    private final HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{HttpServletResponse.class}, (proxy, call, args) -> switch(call.getName()) {
                case "addHeader" -> responseHeaders.merge((String)args[0], (String)args[1], (left, right) -> left + ", " + right);
                case "setHeader" -> responseHeaders.put((String)args[0], (String)args[1]);
                case "setStatus" -> {
                    status = (Integer)args[0];
                    yield null;
                }
                default -> throw new AssertionError(call);
            });

    GraphQlCorsTest() {
        servlet.init(null);
        headers.put("Origin", List.of(ORIGIN));
        headers.put("Access-Control-Request-Method", List.of("POST"));
        headers.put("Access-Control-Request-Headers", List.of("content-type, IDEMPOTENCY-KEY"));
    }

    @Test
    void preflightDoesNotTouchSessionAndPreservesVary() {
        responseHeaders.put("Vary", "Accept-Encoding");
        method = "OPTIONS";
        servlet.doOptions(request, response);
        method = "POST";
        assertEquals(200, status);
        assertEquals("Accept-Encoding, Origin", responseHeaders.get("Vary"));
        assertEquals(ORIGIN, responseHeaders.get("Access-Control-Allow-Origin"));
        assertEquals("GET, POST", responseHeaders.get("Access-Control-Allow-Methods"));
        assertEquals("Content-Type, Idempotency-Key", responseHeaders.get("Access-Control-Allow-Headers"));
        assertEquals("300", responseHeaders.get("Access-Control-Max-Age"));
        assertEquals("true", responseHeaders.get("Access-Control-Allow-Credentials"));
        assertEquals(0, dispatches);
        assertEquals(0, sessionReads);
    }

    @Test
    void revokedApprovalStopsPostAfterWriteExpiryEvenWithRecentCacheHits() {
        method = "OPTIONS";
        servlet.doOptions(request, response);
        method = "POST";
        assertEquals("true", responseHeaders.get("Access-Control-Allow-Credentials"));
        responseHeaders.clear();
        approval = false;
        elapsedSeconds = 59;
        assertTrue(cors.evaluate(request, response));
        assertEquals(1, lookups);
        responseHeaders.clear();
        elapsedSeconds = 60;
        servlet.doPost(request, response);
        assertEquals(403, status);
        assertEquals(2, lookups);
        assertEquals(0, dispatches);
        assertEquals(0, sessionReads);
        assertEquals(Map.of("Vary", "Origin"), responseHeaders);
    }

    @Test
    void approvedRequestsReuseSessionVisitAndExposeErrors() {
        servlet.doPost(request, response);
        assertEquals(415, status);
        assertEquals(ORIGIN, responseHeaders.get("Access-Control-Allow-Origin"));
        assertEquals("true", responseHeaders.get("Access-Control-Allow-Credentials"));
        assertEquals(1, sessionReads);
        responseHeaders.clear();
        method = "GET";
        servlet.doGet(request, response);
        assertEquals(400, status);
        assertEquals(ORIGIN, responseHeaders.get("Access-Control-Allow-Origin"));
        assertEquals("true", responseHeaders.get("Access-Control-Allow-Credentials"));
        assertEquals(2, dispatches);
        assertEquals(2, sessionReads);
        assertSame(userVisitPK, servlet.getUserVisitPK(request));
    }

    @Test
    void rejectsMalformedOpaqueDuplicateAndMismatchedOrigins() {
        for(var value : List.of("null", "", "http://shop.example.com", ORIGIN + ":444", ORIGIN + ":443",
                ORIGIN + ":0", ORIGIN + ":65536", ORIGIN + "/", ORIGIN + "?x", ORIGIN + "#x", ORIGIN + ".other.com",
                "https://user@shop.example.com", "https://shop.example.com\r\n", "http://localhost", "https://127.0.0.1")) {
            headers.put("Origin", List.of(value));
            method = "POST";
            assertFalse(cors.evaluate(request, response), value);
            method = "OPTIONS";
            assertFalse(cors.evaluate(request, response), value);
        }
        method = "POST";
        headers.put("Origin", List.of(ORIGIN, ORIGIN));
        servlet.doPost(request, response);
        assertEquals(0, dispatches);
        assertEquals(0, sessionReads);
        assertFalse(responseHeaders.containsKey("Access-Control-Allow-Origin"));
        assertEquals(new Origin("http", "localhost", 5173), Origin.parse("http://localhost:5173"));
        assertEquals(new Origin("http", "localhost", 80), Origin.parse("http://localhost"));
    }

    @Test
    void preflightRequiresSupportedMethodsAndHeaders() {
        method = "OPTIONS";
        headers.put("Access-Control-Request-Headers", List.of("Content-Type", "X-Other"));
        assertFalse(cors.evaluate(request, response));
        headers.remove("Access-Control-Request-Headers");
        headers.put("Access-Control-Request-Method", List.of("PUT"));
        assertFalse(cors.evaluate(request, response));
        headers.remove("Access-Control-Request-Method");
        assertFalse(cors.evaluate(request, response));
        assertEquals(0, lookups);
        headers.put("Access-Control-Request-Method", List.of("GET"));
        assertTrue(cors.evaluate(request, response));
    }

    @Test
    void sameOriginAndMissingOriginKeepNormalSessionHandling() {
        headers.remove("Origin");
        assertTrue(cors.evaluate(request, response));
        headers.put("Origin", List.of("https://api.example.com"));
        assertTrue(cors.evaluate(request, response));
        assertFalse(responseHeaders.containsKey("Access-Control-Allow-Origin"));
        assertEquals(0, lookups);
    }

    @Test
    void unavailablePolicyServiceFailsClosed() {
        approval = null;
        servlet.doPost(request, response);
        assertEquals(403, status);
        assertEquals(0, dispatches);
        assertEquals(0, sessionReads);
        approval = true;
        assertTrue(cors.evaluate(request, response));
        assertEquals(2, lookups);
    }

    @Test
    void denialsExpireAndCacheKeysIncludeSchemeAndHost() {
        approval = false;
        assertFalse(cors.evaluate(request, response));
        approval = true;
        elapsedSeconds = 59;
        assertFalse(cors.evaluate(request, response));
        assertEquals(1, lookups);
        elapsedSeconds = 60;
        assertTrue(cors.evaluate(request, response));
        for(var origin : List.of("http://shop.example.com", "https://other.example.com", ORIGIN + ":8443")) {
            headers.put("Origin", List.of(origin));
            assertFalse(cors.evaluate(request, response));
        }
        assertEquals(4, lookups);
    }

    @Test
    void nonstandardCrossOriginPortsNeverReachPolicyLookup() {
        for(var value : List.of(ORIGIN + ":8443", "http://localhost:5173", "https://shop.example.com:80", "http://shop.example.com:443")) {
            headers.put("Origin", List.of(value));
            method = "POST";
            assertFalse(cors.evaluate(request, response), value);
            method = "OPTIONS";
            assertFalse(cors.evaluate(request, response), value);
        }
        assertEquals(0, lookups);
    }

    @Test
    void concurrentRequestsShareOneLoad() throws Exception {
        var loads = new AtomicInteger();
        var cached = CorsPolicyEvaluator.Lookup.cached(origin -> {
            loads.incrementAndGet();
            return true;
        }, () -> 0L);
        var origin = Origin.parse(ORIGIN);
        var start = new CyclicBarrier(8);
        var results = new ArrayList<Future<Boolean>>();

        try(var executor = Executors.newFixedThreadPool(start.getParties())) {
            for(var i = 0; i < start.getParties(); i++) {
                results.add(executor.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return cached.find(origin);
                }));
            }
            for(var result : results) {
                assertTrue(result.get(10, TimeUnit.SECONDS));
            }
        }
        assertEquals(1, loads.get());
    }

    @Test
    void servletsCanShareApprovalsWithDifferentMethodsAndHeaders() {
        var other = new CorsPolicyEvaluator(List.of("PUT"), List.of("If-Match"), lookup);
        method = "OPTIONS";
        headers.put("Access-Control-Request-Method", List.of("PUT"));
        assertFalse(other.evaluate(request, response));
        headers.put("Access-Control-Request-Headers", List.of("if-match"));

        assertFalse(cors.evaluate(request, response));
        responseHeaders.clear();
        assertTrue(other.evaluate(request, response));
        assertEquals("PUT", responseHeaders.get("Access-Control-Allow-Methods"));
        assertEquals("If-Match", responseHeaders.get("Access-Control-Allow-Headers"));
        assertEquals("PUT, OPTIONS", responseHeaders.get("Allow"));

        method = "PUT";
        assertTrue(other.evaluate(request, response));
        assertFalse(cors.evaluate(request, response));
        method = "POST";
        assertFalse(other.evaluate(request, response));
        assertTrue(cors.evaluate(request, response));

        assertEquals(1, lookups);
        approval = false;
        elapsedSeconds = 60;
        assertFalse(cors.evaluate(request, response));
        method = "PUT";
        assertFalse(other.evaluate(request, response));
        assertEquals(2, lookups);
    }
}
