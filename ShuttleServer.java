


import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ShuttleServer {

    private static final Map<String, Shuttle> shuttles =
            new ConcurrentHashMap<>();

    private static Shuttle getShuttle(String route, String time) {

        String key = route + "|" + time;

        return shuttles.computeIfAbsent(
            key,
            k -> new Shuttle(route, time, 40)
        );
    }

    private static Map<String, String> readData(HttpExchange exchange)
            throws IOException {

        String body = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> data = new java.util.HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                data.put(
                    URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                );
            }
        }

        return data;
    }

    private static void send(HttpExchange exchange, int status,
                             String response) throws IOException {

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Methods", "GET, POST, OPTIONS"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Headers", "Content-Type"
        );

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String json(Shuttle shuttle) {

        StringBuilder list = new StringBuilder("[");

        var passengers = shuttle.getPassengers();

        for (int i = 0; i < passengers.size(); i++) {

            if (i > 0) {
                list.append(",");
            }

            list.append("\"")
                .append(passengers.get(i)
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\""))
                .append("\"");
        }

        list.append("]");

        return "{"
            + "\"totalSeats\":" + shuttle.getTotalSeats() + ","
            + "\"bookedSeats\":" + shuttle.getBookedSeats() + ","
            + "\"remainingSeats\":" + shuttle.getRemainingSeats() + ","
            + "\"passengers\":" + list
            + "}";
    }

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        // Get shuttle details
        server.createContext("/api/shuttle", exchange -> {

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                send(exchange, 204, "");
                return;
            }

            if (!exchange.getRequestMethod().equals("GET")) {
                send(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String query = exchange.getRequestURI().getRawQuery();

            if (query == null) {
                send(exchange, 400, "{\"error\":\"Missing route and time\"}");
                return;
            }

            Map<String, String> data = new java.util.HashMap<>();

            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);

                if (parts.length == 2) {
                    data.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    );
                }
            }

            String route = data.get("route");
            String time = data.get("time");

            if (route == null || time == null) {
                send(exchange, 400, "{\"error\":\"Missing route or time\"}");
                return;
            }

            Shuttle shuttle = getShuttle(route, time);

            send(exchange, 200, json(shuttle));
        });

        // Book a seat
        server.createContext("/api/book", exchange -> {

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                send(exchange, 204, "");
                return;
            }

            Map<String, String> data = readData(exchange);

            String route = data.get("route");
            String time = data.get("time");
            String name = data.get("name");

            if (route == null || time == null ||
                name == null || name.trim().isEmpty()) {

                send(exchange, 400, "{\"error\":\"Missing booking details\"}");
                return;
            }

            Shuttle shuttle = getShuttle(route, time);

            boolean success = shuttle.bookSeat(name.trim());

            if (success) {
                send(exchange, 200,
                    "{\"success\":true,\"message\":\"Booking confirmed!\"}");
            } else {
                send(exchange, 409,
                    "{\"success\":false,\"message\":\"No seats available!\"}");
            }
        });

        // Cancel a booking
        server.createContext("/api/cancel", exchange -> {

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                send(exchange, 204, "");
                return;
            }

            Map<String, String> data = readData(exchange);

            String route = data.get("route");
            String time = data.get("time");
            String name = data.get("name");

            if (route == null || time == null ||
                name == null || name.trim().isEmpty()) {

                send(exchange, 400, "{\"error\":\"Missing booking details\"}");
                return;
            }

            Shuttle shuttle = getShuttle(route, time);

            boolean success = shuttle.cancelBooking(name.trim());

            if (success) {
                send(exchange, 200,
                    "{\"success\":true,\"message\":\"Booking cancelled!\"}");
            } else {
                send(exchange, 404,
                    "{\"success\":false,\"message\":\"Passenger not found!\"}");
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("Campus Shuttle Server Started!");
        System.out.println("Server running at http://localhost:8080");
    }
}
