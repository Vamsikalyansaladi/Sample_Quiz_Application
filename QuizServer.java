package src;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QuizServer {
    private static final int PORT = 8080;
    private static final QuizService quizService = new QuizService();

    public static void main(String[] args) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            
            // Set up static files and API router
            server.createContext("/", new MainHandler());
            
            server.setExecutor(null); // default executor
            System.out.println("=================================================");
            System.out.println("  MindFlex Quiz Server started successfully!");
            System.out.println("  Access the application at: http://localhost:" + PORT);
            System.out.println("  Press Ctrl+C to stop the server.");
            System.out.println("=================================================");
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static class MainHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            // Enable CORS headers
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

            // Handle preflight requests
            if ("OPTIONS".equalsIgnoreCase(method)) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                // Route endpoints
                if ("GET".equalsIgnoreCase(method) && "/api/questions".equals(path)) {
                    handleGetQuestions(exchange);
                } else if ("POST".equalsIgnoreCase(method) && "/api/submit".equals(path)) {
                    handlePostSubmit(exchange);
                } else if ("GET".equalsIgnoreCase(method)) {
                    handleStaticFiles(exchange, path);
                } else {
                    sendError(exchange, 405, "Method Not Allowed");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange, 500, "Internal Server Error: " + e.getMessage());
            }
        }

        private void handleGetQuestions(HttpExchange exchange) throws IOException {
            List<Question> list = quizService.getQuestions();
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i).toJsonString());
                if (i < list.size() - 1) {
                    sb.append(",");
                }
            }
            sb.append("]");

            sendJson(exchange, sb.toString());
        }

        private void handlePostSubmit(HttpExchange exchange) throws IOException {
            // Read body
            InputStream is = exchange.getRequestBody();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
            }
            String body = bos.toString(StandardCharsets.UTF_8.name());

            // Simple parsing of JSON body e.g. {"questionId": 1, "selectedIndex": 2}
            int questionId = extractIntFromJson(body, "questionId");
            int selectedIndex = extractIntFromJson(body, "selectedIndex");

            if (questionId == -1 || selectedIndex == -1) {
                sendError(exchange, 400, "Bad Request: Missing or invalid JSON parameters");
                return;
            }

            Question q = quizService.getQuestionById(questionId);
            if (q == null) {
                sendError(exchange, 404, "Question Not Found");
                return;
            }

            boolean isCorrect = quizService.validateAnswer(questionId, selectedIndex);
            int correctIndex = q.getCorrectOptionIndex();

            String responseJson = String.format(
                "{\"correct\":%b,\"correctOptionIndex\":%d}",
                isCorrect,
                correctIndex
            );

            sendJson(exchange, responseJson);
        }

        private void handleStaticFiles(HttpExchange exchange, String path) throws IOException {
            // Default to index.html for root path
            if ("/".equals(path)) {
                path = "/index.html";
            }

            // Prevent path traversal vulnerability by checking canonical paths or keeping it simple:
            if (path.contains("..")) {
                sendError(exchange, 403, "Forbidden");
                return;
            }

            // Files are stored in the "public" directory
            File file = new File("public" + path);
            if (!file.exists() || file.isDirectory()) {
                sendError(exchange, 404, "File Not Found");
                return;
            }

            String contentType = getContentType(path);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());

            try (InputStream is = new FileInputStream(file);
                 OutputStream os = exchange.getResponseBody()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
        }

        private String getContentType(String path) {
            String lower = path.toLowerCase();
            if (lower.endsWith(".html")) return "text/html; charset=utf-8";
            if (lower.endsWith(".css")) return "text/css; charset=utf-8";
            if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
            if (lower.endsWith(".png")) return "image/png";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
            if (lower.endsWith(".ico")) return "image/x-icon";
            if (lower.endsWith(".json")) return "application/json; charset=utf-8";
            return "application/octet-stream";
        }

        private int extractIntFromJson(String json, String key) {
            String pattern = "\"" + key + "\"\\s*:\\s*(\\d+)";
            Pattern p = Pattern.compile(pattern);
            Matcher m = p.matcher(json);
            if (m.find()) {
                return Integer.parseInt(m.group(1));
            }
            return -1;
        }

        private void sendJson(HttpExchange exchange, String json) throws IOException {
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
            byte[] bytes = String.format("{\"error\":\"%s\"}", message).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}
