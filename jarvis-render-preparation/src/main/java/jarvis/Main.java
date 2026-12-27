package jarvis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.Executors;

public final class Main {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();
    private static final String KEY = System.getenv("XAI_API_KEY");
    private static final String MODEL = System.getenv().getOrDefault("XAI_MODEL", "grok-4.6");
    private static final String INSTRUCTIONS = """
            You are JARVIS, a helpful personal AI assistant.
            Give clear, accurate, age-appropriate answers. Explain uncertainty honestly.
            Help with studying, planning and creative projects. Ask for clarification when needed.
            You cannot control the user's computer or take external actions.
            """;

    public static void main(String[] args) throws Exception {
        if (KEY == null || KEY.isBlank())
            System.out.println("Study mode is available. Set XAI_API_KEY to enable Grok.");
        String portSetting = System.getenv("PORT");
        int port = portSetting == null ? 3000 : Integer.parseInt(portSetting);
        String host = portSetting == null ? "127.0.0.1" : "0.0.0.0";
        HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.createContext("/chat", Main::chat);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String resource = switch (path) {
                case "/" -> "jarvis-console.html";
                case "/manifest.webmanifest" -> "manifest.webmanifest";
                case "/sw.js" -> "sw.js";
                case "/icon-192.png" -> "icon-192.png";
                case "/icon-512.png" -> "icon-512.png";
                default -> null;
            };
            if (!exchange.getRequestMethod().equals("GET") || resource == null) {
                respond(exchange, 404, Map.of("error", "Not found"));
                return;
            }
            try (var in = Main.class.getResourceAsStream("/" + resource)) {
                if (in == null) { respond(exchange, 500, Map.of("error", "Console missing")); return; }
                byte[] page = in.readAllBytes();
                String type = resource.endsWith(".png") ? "image/png" :
                    resource.endsWith(".js") ? "text/javascript; charset=utf-8" :
                    resource.endsWith(".webmanifest") ? "application/manifest+json" : "text/html; charset=utf-8";
                exchange.getResponseHeaders().set("Content-Type", type);
                exchange.sendResponseHeaders(200, page.length);
                exchange.getResponseBody().write(page);
                exchange.close();
            }
        });
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("JARVIS is listening on port " + port);
    }

    private static void chat(HttpExchange exchange) throws IOException {
        if (KEY == null || KEY.isBlank()) {
            respond(exchange, 503, Map.of("error", "Grok is not configured"));
            return;
        }
        if (!exchange.getRequestMethod().equals("POST")) {
            respond(exchange, 405, Map.of("error", "Use POST"));
            return;
        }
        try {
            byte[] body = exchange.getRequestBody().readNBytes(1_000_001);
            if (body.length > 1_000_000) {
                respond(exchange, 413, Map.of("error", "Conversation is too large"));
                return;
            }
            JsonNode messages = JSON.readTree(body).path("messages");
            if (!messages.isArray() || messages.isEmpty()) {
                respond(exchange, 400, Map.of("error", "Messages are required"));
                return;
            }
            ObjectNode request = JSON.createObjectNode();
            request.put("model", MODEL);
            request.put("instructions", INSTRUCTIONS);
            request.put("store", false);
            ArrayNode input = request.putArray("input");
            for (JsonNode message : messages) {
                String role = message.path("role").asText();
                if ((!role.equals("user") && !role.equals("assistant")) ||
                    !message.path("content").isTextual()) {
                    respond(exchange, 400, Map.of("error", "Invalid message"));
                    return;
                }
                ObjectNode item = input.addObject();
                item.put("role", role);
                item.put("content", message.path("content").asText());
            }
            HttpRequest call = HttpRequest.newBuilder(URI.create("https://api.x.ai/v1/responses"))
                    .timeout(Duration.ofSeconds(90))
                    .header("Authorization", "Bearer " + KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(request)))
                    .build();
            HttpResponse<String> result = HTTP.send(call, HttpResponse.BodyHandlers.ofString());
            if (result.statusCode() / 100 != 2) {
                respond(exchange, 502, Map.of("error", "Grok returned HTTP " + result.statusCode()));
                return;
            }
            JsonNode response = JSON.readTree(result.body());
            StringBuilder reply = new StringBuilder();
            for (JsonNode output : response.path("output")) {
                for (JsonNode content : output.path("content")) {
                    if (content.path("type").asText().equals("output_text"))
                        reply.append(content.path("text").asText());
                }
            }
            if (reply.isEmpty()) {
                respond(exchange, 502, Map.of("error", "Grok returned no text"));
                return;
            }
            respond(exchange, 200, Map.of("reply", reply.toString()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            respond(exchange, 503, Map.of("error", "Request interrupted"));
        } catch (Exception e) {
            respond(exchange, 502, Map.of("error", "Unable to process the request"));
        }
    }

    private static void respond(HttpExchange exchange, int status, Object value) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(value);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
