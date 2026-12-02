
package com.sharon.distributedcache;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.Locale;

public class DashboardServer {

    private static final UnifiedCacheManager cache =
            new UnifiedCacheManager(new ResizableSetIndex());

    private static final IntegratedSessionService sessions =
            new IntegratedSessionService();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/api/status",
                DashboardServer::handleStatus);

        server.createContext("/api/cache",
                DashboardServer::handleCache);

        server.createContext("/api/sessions",
                DashboardServer::handleSessions);

        server.createContext("/api/tests",
                DashboardServer::handleTests);

        server.createContext("/",
                DashboardServer::handleHome);

        server.setExecutor(Executors.newFixedThreadPool(8));

        server.start();

        System.out.println("==================================");
        System.out.println("DISTRIBUTED CACHE DASHBOARD SERVER");
        System.out.println("==================================");
        System.out.println("Server running at:");
        System.out.println("http://localhost:8080");
    }

    // 1. SERVER STATUS

    private static void handleStatus(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");
            return;
        }

        String response = """
                {
                    "server": "running",
                    "activeSessions": %d,
                    "message": "Cache dashboard API is ready"
                }
                """.formatted(sessions.getActiveSessionCount());

        sendResponse(exchange, 200, response);
    }

    // 2. CACHE OPERATIONS

    private static void handleCache(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        Map<String, String> params = getParameters(exchange);

        String key = params.get("key");

        if ("POST".equals(method)) {

            String value = params.get("value");

            if (key == null || key.isBlank()
                    || value == null) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Key and value are required\"}");
                return;
            }

            cache.put(key, value);

            sendResponse(exchange, 200,
                    "{\"message\":\"Record stored successfully\"}");

        } else if ("GET".equals(method)) {

            if (key == null || key.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Key is required\"}");
                return;
            }

            String value = cache.get(key);

            if (value == null) {

                sendResponse(exchange, 404,
                        "{\"error\":\"Record not found\"}");
                return;
            }

            String response = "{\"key\":\"" + escape(key)
                    + "\",\"value\":\"" + escape(value) + "\"}";

            sendResponse(exchange, 200, response);

        } else if ("DELETE".equals(method)) {

            if (key == null || key.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Key is required\"}");
                return;
            }

            boolean existed = cache.contains(key);

            if (existed) {
                cache.remove(key);
            }

            sendResponse(exchange, 200,
                    "{\"deleted\":" + existed + "}");

        } else {

            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");
        }
    }

    // 3. SESSION MANAGEMENT

    private static void handleSessions(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        Map<String, String> params = getParameters(exchange);

        if ("POST".equals(method)) {

            String userId = params.get("userId");
            String username = params.get("username");

            if (userId == null || userId.isBlank()
                    || username == null || username.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"User ID and username are required\"}");
                return;
            }

            Session session =
                    sessions.createSession(userId, username);

            String response =
                    "{\"sessionId\":\""
                    + escape(session.getSessionId())
                    + "\",\"username\":\""
                    + escape(username) + "\"}";

            sendResponse(exchange, 200, response);

        } else if ("GET".equals(method)) {

            String sessionId = params.get("sessionId");

            if (sessionId == null || sessionId.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Session ID is required\"}");
                return;
            }

            boolean valid =
                    sessions.validateSession(sessionId);

            String response =
                    "{\"sessionId\":\""
                    + escape(sessionId)
                    + "\",\"valid\":" + valid + "}";

            sendResponse(exchange, 200, response);

        } else if ("DELETE".equals(method)) {

            String sessionId = params.get("sessionId");

            if (sessionId == null || sessionId.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Session ID is required\"}");
                return;
            }

            boolean loggedOut =
                    sessions.logout(sessionId);

            sendResponse(exchange, 200,
                    "{\"logoutSuccessful\":" + loggedOut + "}");

        } else {

            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");
        }
    }

    // 4. ALGORITHM TEST EXECUTION API

    private static void handleTests(HttpExchange exchange)
            throws IOException {

        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Use POST to run a test\"}");
            return;
        }

        Map<String, String> params = getParameters(exchange);
        String testName = params.get("test");

        if (testName == null || testName.isBlank()) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Test name is required\"}");
            return;
        }

        long started = System.nanoTime();
        DashboardTestRunner.TestResult result =
                DashboardTestRunner.runTest(testName);
        long durationMs = (System.nanoTime() - started) / 1_000_000;

        String output = result.output == null ? "" : result.output;
        // Keep browser responses manageable while preserving the final result.
        if (output.length() > 30000) {
            output = "[Earlier output omitted]\n"
                    + output.substring(output.length() - 30000);
        }

        String response = "{\"test\":\"" + escapeJson(testName)
                + "\",\"success\":" + result.success
                + ",\"durationMs\":" + durationMs
                + ",\"output\":\"" + escapeJson(output) + "\"}";

        sendResponse(exchange, result.success ? 200 : 500, response);
    }

    // 5. DASHBOARD USER INTERFACE

    private static void handleHome(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");
            return;
        }

        String html = """
                <!DOCTYPE html>
                <html lang="en">

                <head>

                    <meta charset="UTF-8">

                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">

                    <title>Distributed Cache Dashboard</title>

                    <style>

                        * {
                            box-sizing: border-box;
                        }

                        body {
                            margin: 0;
                            font-family: Arial, sans-serif;
                            background: #0b1020;
                            color: #e5e7eb;
                        }

                        header {
                            padding: 22px 35px;
                            background: #111a2e;
                            border-bottom: 1px solid #26334d;
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                        }

                        header h2 {
                            margin: 0;
                            color: white;
                        }

                        .status {
                            color: #4ade80;
                            font-size: 14px;
                        }

                        main {
                            padding: 30px;
                            max-width: 1250px;
                            margin: auto;
                        }

                        .welcome {
                            margin-bottom: 25px;
                        }

                        .welcome p {
                            color: #94a3b8;
                        }

                        .cards {
                            display: grid;
                            grid-template-columns:
                                repeat(auto-fit, minmax(220px, 1fr));
                            gap: 18px;
                            margin-bottom: 30px;
                        }

                        .card, .panel {
                            background: #151f33;
                            border: 1px solid #26334d;
                            border-radius: 12px;
                            padding: 22px;
                        }

                        .card p {
                            color: #94a3b8;
                            margin: 0 0 12px;
                        }

                        .card h2 {
                            margin: 0;
                            font-size: 28px;
                        }

                        .section-title {
                            margin: 30px 0 15px;
                        }

                        .operations {
                            display: grid;
                            grid-template-columns:
                                repeat(auto-fit, minmax(280px, 1fr));
                            gap: 20px;
                        }

                        label {
                            display: block;
                            margin: 14px 0 7px;
                            color: #cbd5e1;
                            font-size: 14px;
                        }

                        input {
                            width: 100%;
                            padding: 12px;
                            border-radius: 7px;
                            border: 1px solid #334155;
                            background: #0b1426;
                            color: white;
                            outline: none;
                        }

                        input:focus {
                            border-color: #818cf8;
                        }

                        button {
                            margin-top: 15px;
                            padding: 11px 17px;
                            border: none;
                            border-radius: 7px;
                            background: #6366f1;
                            color: white;
                            cursor: pointer;
                            font-weight: bold;
                        }

                        button:hover {
                            background: #4f46e5;
                        }

                        .result {
                            margin-top: 15px;
                            padding: 12px;
                            background: #0b1426;
                            border-radius: 7px;
                            color: #a5b4fc;
                            overflow-wrap: anywhere;
                            min-height: 42px;
                        }

                        .footer {
                            text-align: center;
                            padding: 25px;
                            color: #64748b;
                        }

                        .benchmark-row { display:grid; grid-template-columns:150px 1fr 110px; gap:12px; align-items:center; margin:13px 0; font-size:13px; }
                        .benchmark-track { height:14px; background:#26334d; border-radius:20px; overflow:hidden; }
                        .benchmark-bar { height:100%; background:linear-gradient(90deg,#6366f1,#22c55e); border-radius:20px; }
                        .test-running { color:#fbbf24 !important; }
                        .test-passed { color:#4ade80 !important; }
                        .test-failed { color:#f87171 !important; }
                        #testOutput { line-height:1.5; }

                        @media(max-width: 600px) {

                            main {
                                padding: 18px;
                            }

                            header {
                                padding: 18px;
                            }
                        }

                    </style>

                </head>

                <body>

                    <header>

                        <h2>Distributed Cache</h2>

                        <span class="status" id="connectionStatus">
                            ● Connecting...
                        </span>

                    </header>

                    <main>

                        <div class="welcome">

                            <h1>Dashboard Overview</h1>

                            <p>
                                Monitor your in-memory cache
                                and session management system.
                            </p>

                        </div>

                        <div class="cards">

                            <div class="card">
                                <p>Backend Status</p>
                                <h2 id="serverStatus">Checking...</h2>
                            </div>

                            <div class="card">
                                <p>Active Sessions</p>
                                <h2 id="activeSessions">0</h2>
                            </div>

                            <div class="card">
                                <p>Cache Operations</p>
                                <h2 id="cacheOperations">0</h2>
                            </div>

                            <div class="card">
                                <p>Selected Hash Set</p>
                                <h2 style="font-size:20px">Resizable</h2>
                            </div>

                        </div>

                        <h2 class="section-title">
                            Cache Management
                        </h2>

                        <div class="operations">

                            <div class="panel">

                                <h3>Store Key-Value</h3>

                                <label>Key</label>
                                <input id="cacheKey"
                                       placeholder="Example: user101">

                                <label>Value</label>
                                <input id="cacheValue"
                                       placeholder="Example: Sharon">

                                <button onclick="storeCache()">
                                    Store Record
                                </button>

                                <div class="result" id="storeResult">
                                    Waiting for operation...
                                </div>

                            </div>

                            <div class="panel">

                                <h3>Retrieve Record</h3>

                                <label>Enter Key</label>
                                <input id="searchKey"
                                       placeholder="Example: user101">

                                <button onclick="getCache()">
                                    Retrieve
                                </button>

                                <div class="result" id="getResult">
                                    Search result will appear here.
                                </div>

                            </div>

                            <div class="panel">

                                <h3>Delete Record</h3>

                                <label>Enter Key</label>
                                <input id="deleteKey"
                                       placeholder="Example: user101">

                                <button onclick="deleteCache()">
                                    Delete Record
                                </button>

                                <div class="result" id="deleteResult">
                                    Deletion status will appear here.
                                </div>

                            </div>

                        </div>

                        <h2 class="section-title">
                            Session Management
                        </h2>

                        <div class="operations">

                            <div class="panel">

                                <h3>Create Session</h3>

                                <label>User ID</label>
                                <input id="userId"
                                       placeholder="Example: 101">

                                <label>Username</label>
                                <input id="username"
                                       placeholder="Example: Sharon">

                                <button onclick="createSession()">
                                    Create Session
                                </button>

                                <div class="result" id="sessionResult">
                                    Session details will appear here.
                                </div>

                            </div>

                            <div class="panel">

                                <h3>Validate Session</h3>

                                <label>Session ID</label>
                                <input id="validateId"
                                       placeholder="Enter session ID">

                                <button onclick="validateSession()">
                                    Validate
                                </button>

                                <div class="result" id="validateResult">
                                    Validation status will appear here.
                                </div>

                            </div>

                            <div class="panel">

                                <h3>Logout Session</h3>

                                <label>Session ID</label>
                                <input id="logoutId"
                                       placeholder="Enter session ID">

                                <button onclick="logoutSession()">
                                    Logout
                                </button>

                                <div class="result" id="logoutResult">
                                    Logout status will appear here.
                                </div>

                            </div>

                        </div>

                        <h2 class="section-title">Algorithm Performance &amp; Testing</h2>

                        <div class="cards">
                            <div class="card">
                                <p>Concurrency Test</p>
                                <h2 style="font-size:20px" id="concurrencyStatus">Not run</h2>
                                <button onclick="runAlgorithmTest('concurrency')">Run Concurrency Test</button>
                            </div>
                            <div class="card">
                                <p>Performance Benchmark</p>
                                <h2 style="font-size:20px" id="performanceStatus">Not run</h2>
                                <button onclick="runAlgorithmTest('performance')">Run Performance Benchmark</button>
                            </div>
                            <div class="card">
                                <p>SQLite Persistence</p>
                                <h2 style="font-size:20px" id="persistenceStatus">Not run</h2>
                                <button onclick="runAlgorithmTest('persistence')">Run Persistence Test</button>
                            </div>
                        </div>

                        <div class="panel" style="margin-bottom:20px">
                            <h3>Latest Performance Comparison</h3>
                            <p style="color:#94a3b8">The graph updates only after a fresh benchmark completes successfully.</p>
                            <div id="benchmarkChart" class="result">Run the performance benchmark to display measured throughput.</div>
                        </div>

                        <div class="panel" style="margin-bottom:30px">
                            <h3>Test Output &amp; Execution Details</h3>
                            <div id="testSummary" class="result">No test has been executed from the dashboard yet.</div>
                            <pre id="testOutput" style="white-space:pre-wrap;overflow-wrap:anywhere;max-height:420px;overflow:auto;background:#080e1b;color:#cbd5e1;padding:15px;border-radius:8px;font-size:12px">Test logs will appear here.</pre>
                        </div>

                        <div class="footer">
                            M.Tech Mini Project |
                            Distributed In-Memory Cache and Session Store
                        </div>

                    </main>

                    <script>

                        let operationCount = 0;

                        function updateCount() {
                            operationCount++;

                            document.getElementById(
                                "cacheOperations"
                            ).textContent = operationCount;
                        }

                        async function refreshStatus() {

                            try {

                                const response =
                                    await fetch("/api/status");

                                if (!response.ok) {
                                    throw new Error("Server unavailable");
                                }

                                const data = await response.json();

                                document.getElementById(
                                    "serverStatus"
                                ).textContent = data.server;

                                document.getElementById(
                                    "activeSessions"
                                ).textContent = data.activeSessions;

                                document.getElementById(
                                    "connectionStatus"
                                ).textContent = "● Backend Connected";

                            } catch (error) {

                                document.getElementById(
                                    "serverStatus"
                                ).textContent = "Offline";

                                document.getElementById(
                                    "connectionStatus"
                                ).textContent = "● Disconnected";
                            }
                        }

                        async function sendRequest(
                                url, method, values) {

                            const options = {
                                method: method
                            };

                            if (method === "POST") {

                                options.headers = {
                                    "Content-Type":
                                    "application/x-www-form-urlencoded"
                                };

                                options.body =
                                    new URLSearchParams(values);
                            }

                            const response =
                                await fetch(url, options);

                            const data = await response.json();

                            if (!response.ok) {
                                const error = new Error(
                                    data.error || "Request failed"
                                );
                                error.output = data.output || "";
                                throw error;
                            }

                            return data;
                        }

                        async function storeCache() {

                            try {

                                const key = document.getElementById(
                                    "cacheKey"
                                ).value.trim();

                                const value = document.getElementById(
                                    "cacheValue"
                                ).value;

                                if (!key || !value) {
                                    throw new Error(
                                        "Enter both key and value."
                                    );
                                }

                                const data = await sendRequest(
                                    "/api/cache",
                                    "POST",
                                    {key, value}
                                );

                                document.getElementById(
                                    "storeResult"
                                ).textContent = data.message;

                                updateCount();

                            } catch (error) {

                                document.getElementById(
                                    "storeResult"
                                ).textContent = error.message;
                            }
                        }

                        async function getCache() {

                            try {

                                const key = document.getElementById(
                                    "searchKey"
                                ).value.trim();

                                if (!key) {
                                    throw new Error("Enter a key.");
                                }

                                const data = await sendRequest(
                                    "/api/cache?key=" +
                                    encodeURIComponent(key),
                                    "GET"
                                );

                                document.getElementById(
                                    "getResult"
                                ).textContent =
                                    data.key + " = " + data.value;

                                updateCount();

                            } catch (error) {

                                document.getElementById(
                                    "getResult"
                                ).textContent = error.message;
                            }
                        }

                        async function deleteCache() {

                            try {

                                const key = document.getElementById(
                                    "deleteKey"
                                ).value.trim();

                                if (!key) {
                                    throw new Error("Enter a key.");
                                }

                                const data = await sendRequest(
                                    "/api/cache?key=" +
                                    encodeURIComponent(key),
                                    "DELETE"
                                );

                                document.getElementById(
                                    "deleteResult"
                                ).textContent =
                                    data.deleted
                                    ? "Record deleted successfully."
                                    : "Record was not found.";

                                updateCount();
                                await refreshStatus();

                            } catch (error) {

                                document.getElementById(
                                    "deleteResult"
                                ).textContent = error.message;
                            }
                        }

                        async function createSession() {

                            try {

                                const userId = document.getElementById(
                                    "userId"
                                ).value.trim();

                                const username = document.getElementById(
                                    "username"
                                ).value.trim();

                                if (!userId || !username) {
                                    throw new Error(
                                        "Enter user ID and username."
                                    );
                                }

                                const data = await sendRequest(
                                    "/api/sessions",
                                    "POST",
                                    {userId, username}
                                );

                                document.getElementById(
                                    "sessionResult"
                                ).textContent =
                                    "Session ID: " + data.sessionId;

                                document.getElementById(
                                    "validateId"
                                ).value = data.sessionId;

                                document.getElementById(
                                    "logoutId"
                                ).value = data.sessionId;

                                await refreshStatus();

                            } catch (error) {

                                document.getElementById(
                                    "sessionResult"
                                ).textContent = error.message;
                            }
                        }

                        async function validateSession() {

                            try {

                                const id = document.getElementById(
                                    "validateId"
                                ).value.trim();

                                if (!id) {
                                    throw new Error(
                                        "Enter a session ID."
                                    );
                                }

                                const data = await sendRequest(
                                    "/api/sessions?sessionId=" +
                                    encodeURIComponent(id),
                                    "GET"
                                );

                                document.getElementById(
                                    "validateResult"
                                ).textContent =
                                    data.valid
                                    ? "Session is VALID."
                                    : "Session is INVALID.";

                            } catch (error) {

                                document.getElementById(
                                    "validateResult"
                                ).textContent = error.message;
                            }
                        }

                        async function logoutSession() {

                            try {

                                const id = document.getElementById(
                                    "logoutId"
                                ).value.trim();

                                if (!id) {
                                    throw new Error(
                                        "Enter a session ID."
                                    );
                                }

                                const data = await sendRequest(
                                    "/api/sessions?sessionId=" +
                                    encodeURIComponent(id),
                                    "DELETE"
                                );

                                document.getElementById(
                                    "logoutResult"
                                ).textContent =
                                    data.logoutSuccessful
                                    ? "Logout successful."
                                    : "Session could not be logged out.";

                                await refreshStatus();

                            } catch (error) {

                                document.getElementById(
                                    "logoutResult"
                                ).textContent = error.message;
                            }
                        }

                        function setTestStatus(test, text, state) {
                            const element = document.getElementById(test + "Status");
                            element.textContent = text;
                            element.className = state || "";
                        }

                        function updateBenchmarkChart(output) {
                            const names = [
                                ["FINE-GRAINED HASH SET", "Fine-Grained"],
                                ["JAVA CONCURRENTHASHMAP", "ConcurrentHashMap"],
                                ["RESIZABLE HASH SET", "Resizable"],
                                ["CAS-BASED HASH SET", "CAS-Based"]
                            ];
                            const values = [];
                            for (const item of names) {
                                const start = output.indexOf(item[0]);
                                if (start < 0) continue;
                                const section = output.substring(start);
                                const match = section.match(
    new RegExp("Average throughput:[ ]*([0-9,]+)[ ]*operations/sec", "i")
);
                                if (match) values.push({name:item[1], value:Number(match[1].replace(/,/g,""))});
                            }
                            if (values.length === 0) {
                                document.getElementById("benchmarkChart").textContent =
                                    "Benchmark completed, but throughput values could not be parsed. See test output below.";
                                return;
                            }
                            const max = Math.max(...values.map(v => v.value));
                            document.getElementById("benchmarkChart").innerHTML = values.map(v =>
                                `<div class="benchmark-row"><strong>${v.name}</strong><div class="benchmark-track"><div class="benchmark-bar" style="width:${(v.value/max*100).toFixed(1)}%"></div></div><span>${v.value.toLocaleString()} ops/s</span></div>`
                            ).join("");
                        }

                        async function runAlgorithmTest(test) {
                            const labels = {
                                concurrency: "Concurrency Test",
                                performance: "Performance Benchmark",
                                persistence: "Persistence Test"
                            };
                            setTestStatus(test, "Running...", "test-running");
                            document.getElementById("testSummary").textContent =
                                labels[test] + " is running on the Java backend. Please wait...";
                            document.getElementById("testOutput").textContent =
                                "Executing actual Java test. Do not close the dashboard.";
                            try {
                                const data = await sendRequest(
                                    "/api/tests", "POST", {test}
                                );
                                setTestStatus(test, "PASSED", "test-passed");
                                document.getElementById("testSummary").textContent =
                                    labels[test] + " PASSED | Backend execution time: " + data.durationMs + " ms";
                                document.getElementById("testOutput").textContent = data.output;
                                if (test === "performance") updateBenchmarkChart(data.output);
                            } catch (error) {
                                setTestStatus(test, "FAILED", "test-failed");
                                document.getElementById("testSummary").textContent =
                                    labels[test] + " FAILED: " + error.message;
                                document.getElementById("testOutput").textContent =
                                    error.output || (error.message + "\\nCheck the Java server terminal for details.");
                            }
                        }

                        refreshStatus();

                        setInterval(refreshStatus, 5000);

                    </script>

                </body>
                </html>
                """;

        exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8"
        );

        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(200, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    // 5. READ URL PARAMETERS AND FORM DATA

    private static Map<String, String> getParameters(
            HttpExchange exchange) throws IOException {

        String data;

        if ("GET".equals(exchange.getRequestMethod())
                || "DELETE".equals(exchange.getRequestMethod())) {

            data = exchange.getRequestURI().getRawQuery();

        } else {

            data = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        Map<String, String> params = new HashMap<>();

        if (data == null || data.isEmpty()) {
            return params;
        }

        for (String pair : data.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(
                            parts[1], StandardCharsets.UTF_8
                    )
                    : "";

            params.put(key, value);
        }

        return params;
    }

    // 6. SEND JSON RESPONSE

    private static void sendResponse(
            HttpExchange exchange,
            int status,
            String response) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
        );

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    // 7. ESCAPE JSON CONTENT

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // 8. ESCAPE JSON SPECIAL CHARACTERS

    private static String escape(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
