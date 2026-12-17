package com.carrental.web;

import com.carrental.model.AdditionalService;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import com.carrental.repository.RentalRepository;
import com.carrental.repository.RepositoryFactory;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.PricingService;
import com.carrental.service.RentalService;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WebApp {

                private static final AtomicInteger BOOKING_SEQ = new AtomicInteger(1001);

                public static void main(String[] args) throws IOException {
                                int port = resolvePort(args);
                                String jdbcUrl = resolveJdbcUrl();

                                var repos = RepositoryFactory.jdbc(jdbcUrl);
                                VehicleRepository vehicleRepo = repos.vehicles();
                                RentalRepository rentalRepo = repos.rentals();
                                seedFleet(vehicleRepo);
                                syncBookingSequence(rentalRepo);

                                PricingService pricingService = new PricingService(new DailyPricingStrategy());
                                RentalService rentalService = new RentalService(rentalRepo, pricingService);

                                HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
                                server.setExecutor(Executors.newCachedThreadPool());

                                server.createContext("/", exchange -> {
                                                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                                                                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                                                                return;
                                                }
                                                try (InputStream is = WebApp.class.getResourceAsStream("/web/index.html")) {
                                                                if (is == null) {
                                                                                sendText(exchange, 404, "Web UI resource not found.");
                                                                                return;
                                                                }
                                                                byte[] html = is.readAllBytes();
                                                                Headers h = exchange.getResponseHeaders();
                                                                h.set("Content-Type", "text/html; charset=UTF-8");
                                                                h.set("Cache-Control", "no-store");
                                                                exchange.sendResponseHeaders(200, html.length);
                                                                try (OutputStream os = exchange.getResponseBody()) {
                                                                                os.write(html);
                                                                }
                                                }
                                });

                                server.createContext("/img/", exchange -> {
                                                String name = exchange.getRequestURI().getPath().substring("/img/".length());
                                                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod()) || name.isEmpty() || name.contains("..") || name.contains("/")) {
                                                                sendText(exchange, 404, "Not found.");
                                                                return;
                                                }
                                                try (InputStream is = WebApp.class.getResourceAsStream("/web/img/" + name)) {
                                                                if (is == null) {
                                                                                sendText(exchange, 404, "Not found.");
                                                                                return;
                                                                }
                                                                byte[] data = is.readAllBytes();
                                                                String type = name.endsWith(".png") ? "image/png" : name.endsWith(".webp") ? "image/webp" : "image/jpeg";
                                                                Headers h = exchange.getResponseHeaders();
                                                                h.set("Content-Type", type);
                                                                h.set("Cache-Control", "public, max-age=86400");
                                                                exchange.sendResponseHeaders(200, data.length);
                                                                try (OutputStream os = exchange.getResponseBody()) {
                                                                                os.write(data);
                                                                }
                                                }
                                });

                                server.createContext("/api/state", exchange -> {
                                                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                                                                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                                                                return;
                                                }
                                                try {
                                                                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                                                                LocalDate pickup = query.containsKey("pickup") && !query.get("pickup").isBlank()
                                                                                                ? LocalDate.parse(query.get("pickup"))
                                                                                                : LocalDate.now().plusDays(1);
                                                                LocalDate returnDate = query.containsKey("returnDate") && !query.get("returnDate").isBlank()
                                                                                                ? LocalDate.parse(query.get("returnDate"))
                                                                                                : pickup.plusDays(3);

                                                                List<Vehicle> allVehicles = vehicleRepo.findAll();
                                                                List<Rental> allRentals = rentalRepo.findAll();

                                                                StringBuilder sb = new StringBuilder();
                                                                sb.append("{\"pickup\":\"").append(escape(pickup.toString())).append("\",");
                                                                sb.append("\"returnDate\":\"").append(escape(returnDate.toString())).append("\",");
                                                                sb.append("\"vehicles\":[");
                                                                for (int i = 0; i < allVehicles.size(); i++) {
                                                                                if (i > 0) sb.append(",");
                                                                                Vehicle v = allVehicles.get(i);
                                                                                boolean availableForDates = returnDate.isAfter(pickup)
                                                                                                                && rentalService.isAvailable(v, pickup, returnDate);
                                                                                sb.append("{")
                                                                                                                .append("\"id\":\"").append(escape(v.getId())).append("\",")
                                                                                                                .append("\"licensePlate\":\"").append(escape(v.getLicensePlate())).append("\",")
                                                                                                                .append("\"brand\":\"").append(escape(v.getBrand())).append("\",")
                                                                                                                .append("\"model\":\"").append(escape(v.getModel())).append("\",")
                                                                                                                .append("\"year\":").append(v.getYear()).append(",")
                                                                                                                .append("\"dailyRate\":").append(v.getDailyRate().toPlainString()).append(",")
                                                                                                                .append("\"availableForDates\":").append(availableForDates)
                                                                                                                .append("}");
                                                                }
                                                                sb.append("],\"rentals\":[");
                                                                for (int i = 0; i < allRentals.size(); i++) {
                                                                                if (i > 0) sb.append(",");
                                                                                Rental r = allRentals.get(i);
                                                                                sb.append("{")
                                                                                                                .append("\"id\":\"").append(escape(r.getId())).append("\",")
                                                                                                                .append("\"customerName\":\"").append(escape(r.getCustomer().getFullName())).append("\",")
                                                                                                                .append("\"customerEmail\":\"").append(escape(r.getCustomer().getEmail())).append("\",")
                                                                                                                .append("\"vehicleId\":\"").append(escape(r.getVehicle().getId())).append("\",")
                                                                                                                .append("\"vehicleLabel\":\"").append(escape(r.getVehicle().getBrand() + " " + r.getVehicle().getModel() + " (" + r.getVehicle().getLicensePlate() + ")")).append("\",")
                                                                                                                .append("\"pickupDate\":\"").append(escape(r.getPickupDate().toString())).append("\",")
                                                                                                                .append("\"returnDate\":\"").append(escape(r.getReturnDate().toString())).append("\",")
                                                                                                                .append("\"days\":").append(r.getRentalDays()).append(",")
                                                                                                                .append("\"totalPrice\":").append(r.getTotalPrice().toPlainString()).append(",")
                                                                                                                .append("\"status\":\"").append(escape(r.getStatus())).append("\"")
                                                                                                                .append("}");
                                                                }
                                                                sb.append("]}");
                                                                sendJson(exchange, 200, sb.toString());
                                                } catch (Exception ex) {
                                                                sendJson(exchange, 400, "{\"error\":\"" + escape(ex.getMessage()) + "\"}");
                                                }
                                });

                                server.createContext("/api/quote", exchange -> {
                                                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                                                                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                                                                return;
                                                }
                                                try {
                                                                Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
                                                                String vehicleId = q.getOrDefault("vehicleId", "");
                                                                LocalDate pickup = LocalDate.parse(q.get("pickup"));
                                                                LocalDate returnDate = LocalDate.parse(q.get("returnDate"));
                                                                Set<AdditionalService> addOns = parseAddOnsCsv(q.getOrDefault("addOns", ""));

                                                                Vehicle vehicle = vehicleRepo.findById(vehicleId)
                                                                                                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));

                                                                Customer previewCustomer = new Customer(
                                                                                                "PREVIEW", "Preview Driver", "preview@example.com", "0000000000", 26, 5
                                                                );
                                                                Rental previewRental = new Rental("QUOTE", previewCustomer, vehicle, pickup, returnDate);
                                                                BigDecimal basePrice = pricingService.calculatePrice(previewRental);
                                                                BigDecimal totalPrice = pricingService.calculateTotal(previewRental, addOns);
                                                                long days = ChronoUnit.DAYS.between(pickup, returnDate);

                                                                String json = "{\"days\":" + days
                                                                                                + ",\"basePrice\":" + basePrice.toPlainString()
                                                                                                + ",\"totalPrice\":" + totalPrice.toPlainString() + "}";
                                                                sendJson(exchange, 200, json);
                                                } catch (Exception ex) {
                                                                sendJson(exchange, 400, "{\"error\":\"" + escape(ex.getMessage()) + "\"}");
                                                }
                                });

                                server.createContext("/api/rentals", exchange -> {
                                                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                                                                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                                                                return;
                                                }
                                                try {
                                                                String body = readBody(exchange);
                                                                String vehicleId = extractJsonString(body, "vehicleId");
                                                                String fullName = extractJsonString(body, "fullName").trim();
                                                                String email = extractJsonString(body, "email").trim();
                                                                String phone = extractJsonString(body, "phone").trim();
                                                                int age = extractJsonInt(body, "age", 0);
                                                                int licenseYears = extractJsonInt(body, "licenseYears", 0);
                                                                LocalDate pickup = LocalDate.parse(extractJsonString(body, "pickupDate"));
                                                                LocalDate returnDate = LocalDate.parse(extractJsonString(body, "returnDate"));
                                                                Set<AdditionalService> addOns = extractAddOnsArray(body);

                                                                if (fullName.isEmpty()) {
                                                                                throw new IllegalArgumentException("Full name is required.");
                                                                }
                                                                if (email.isEmpty()) {
                                                                                throw new IllegalArgumentException("Email address is required.");
                                                                }
                                                                if (phone.isEmpty()) {
                                                                                throw new IllegalArgumentException("Phone number is required.");
                                                                }

                                                                Vehicle vehicle = vehicleRepo.findById(vehicleId)
                                                                                                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));

                                                                String customerId = "DRV-" + BOOKING_SEQ.get();
                                                                Customer customer = new Customer(customerId, fullName, email, phone, age, licenseYears);

                                                                String rentalId = "BK-" + BOOKING_SEQ.getAndIncrement();
                                                                Rental created = rentalService.createRental(rentalId, customer, vehicle, pickup, returnDate);
                                                                BigDecimal total = pricingService.calculateTotal(created, addOns);
                                                                Rental confirmed = created.withTotalPrice(total).withStatus("CONFIRMED");
                                                                rentalRepo.save(confirmed);

                                                                String json = "{\"id\":\"" + escape(confirmed.getId()) + "\","
                                                                                                + "\"status\":\"" + escape(confirmed.getStatus()) + "\","
                                                                                                + "\"totalPrice\":" + confirmed.getTotalPrice().toPlainString() + "}";
                                                                sendJson(exchange, 201, json);
                                                } catch (Exception ex) {
                                                                sendJson(exchange, 400, "{\"error\":\"" + escape(ex.getMessage()) + "\"}");
                                                }
                                });

                                server.createContext("/api/rentals/cancel", exchange -> {
                                                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                                                                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                                                                return;
                                                }
                                                try {
                                                                String body = readBody(exchange);
                                                                String rentalId = extractJsonString(body, "rentalId");
                                                                Rental cancelled = rentalService.cancelRental(rentalId);
                                                                sendJson(exchange, 200, "{\"id\":\"" + escape(cancelled.getId()) + "\",\"status\":\"" + escape(cancelled.getStatus()) + "\"}");
                                                } catch (Exception ex) {
                                                                sendJson(exchange, 400, "{\"error\":\"" + escape(ex.getMessage()) + "\"}");
                                                }
                                });

                                server.createContext("/api/rentals/return", exchange -> {
                                                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                                                                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                                                                return;
                                                }
                                                try {
                                                                String body = readBody(exchange);
                                                                String rentalId = extractJsonString(body, "rentalId");
                                                                LocalDate actualReturnDate = LocalDate.parse(extractJsonString(body, "actualReturnDate"));
                                                                Rental returned = rentalService.returnRental(rentalId, actualReturnDate);
                                                                String json = "{\"id\":\"" + escape(returned.getId()) + "\","
                                                                                                + "\"status\":\"" + escape(returned.getStatus()) + "\","
                                                                                                + "\"totalPrice\":" + returned.getTotalPrice().toPlainString() + "}";
                                                                sendJson(exchange, 200, json);
                                                } catch (Exception ex) {
                                                                sendJson(exchange, 400, "{\"error\":\"" + escape(ex.getMessage()) + "\"}");
                                                }
                                });

                                server.start();
                                System.out.println("ApexDrive Portal running at http://localhost:" + port + "/");
                                System.out.println("JDBC URL: " + jdbcUrl);
                }

                private static void syncBookingSequence(RentalRepository repo) {
                                int max = 1000;
                                for (Rental r : repo.findAll()) {
                                                String id = r.getId();
                                                if (id != null && id.startsWith("BK-")) {
                                                                try {
                                                                                int num = Integer.parseInt(id.substring(3).trim());
                                                                                if (num > max) max = num;
                                                                } catch (NumberFormatException ignored) {
                                                                }
                                                }
                                }
                                BOOKING_SEQ.set(max + 1);
                }

                private static int resolvePort(String[] args) {
                                String envPort = System.getenv("PORT");
                                if (envPort != null && !envPort.isBlank()) {
                                                try {
                                                                return Integer.parseInt(envPort.trim());
                                                } catch (NumberFormatException ignored) {
                                                }
                                }
                                if (args.length > 0) {
                                                try {
                                                                return Integer.parseInt(args[0].trim());
                                                } catch (NumberFormatException ignored) {
                                                }
                                }
                                return 8080;
                }

                private static String resolveJdbcUrl() {
                                String customDbPath = System.getenv("DB_PATH");
                                Path dbFile;
                                if (customDbPath != null && !customDbPath.isBlank()) {
                                                dbFile = Path.of(customDbPath.trim()).toAbsolutePath();
                                } else {
                                                dbFile = Path.of(System.getProperty("java.io.tmpdir"), "car-rental-web", "car-rental")
                                                                                .toAbsolutePath();
                                }
                                try {
                                                if (dbFile.getParent() != null) {
                                                                Files.createDirectories(dbFile.getParent());
                                                }
                                } catch (IOException ignored) {
                                }
                                String normalized = dbFile.toString().replace('\\', '/');
                                return "jdbc:h2:file:" + normalized;
                }

                private static void seedFleet(VehicleRepository repo) {
                                List<Vehicle> defaultVehicles = List.of(
                                                                new Vehicle("V001", "34 MRC 201", "Mercedes-Benz", "C200 AMG", 2024, new BigDecimal("3600.00"), true),
                                                                new Vehicle("V002", "34 MRC 500", "Mercedes-Benz", "GLC 220d 4MATIC", 2024, new BigDecimal("4400.00"), true),
                                                                new Vehicle("V003", "34 MRC 800", "Mercedes-Benz", "E200 Exclusive", 2024, new BigDecimal("4800.00"), true),
                                                                new Vehicle("V004", "34 BMW 320", "BMW", "320i M Sport", 2024, new BigDecimal("3550.00"), true),
                                                                new Vehicle("V005", "34 BMW 520", "BMW", "520i Executive", 2024, new BigDecimal("4500.00"), true),
                                                                new Vehicle("V006", "34 BMW X30", "BMW", "X3 xDrive30i", 2023, new BigDecimal("4150.00"), true),
                                                                new Vehicle("V007", "34 AUD 040", "Audi", "A4 Avant S-Line", 2024, new BigDecimal("3300.00"), true),
                                                                new Vehicle("V008", "34 AUD 005", "Audi", "Q5 Quattro", 2024, new BigDecimal("4250.00"), true),
                                                                new Vehicle("V009", "34 AUD 007", "Audi", "A6 Limousine", 2024, new BigDecimal("4700.00"), true),
                                                                new Vehicle("V010", "34 PRC 911", "Porsche", "Macan T", 2024, new BigDecimal("6200.00"), true),
                                                                new Vehicle("V011", "34 VW 881", "Volkswagen", "Golf 8 R-Line", 2024, new BigDecimal("2100.00"), true),
                                                                new Vehicle("V012", "34 VW 902", "Volkswagen", "Passat Variant", 2023, new BigDecimal("2450.00"), true),
                                                                new Vehicle("V013", "35 TOY 114", "Toyota", "Corolla Hybrid", 2024, new BigDecimal("1750.00"), true),
                                                                new Vehicle("V014", "35 HON 219", "Honda", "Civic Elegance", 2024, new BigDecimal("1850.00"), true),
                                                                new Vehicle("V015", "06 HYU 307", "Hyundai", "Tucson Elite", 2024, new BigDecimal("2350.00"), true)
                                );
                                for (Vehicle v : defaultVehicles) {
                                                if (repo.findById(v.getId()).isEmpty()) {
                                                                repo.save(v);
                                                }
                                }
                }

                private static Set<AdditionalService> parseAddOnsCsv(String csv) {
                                Set<AdditionalService> set = EnumSet.noneOf(AdditionalService.class);
                                if (csv == null || csv.isBlank()) {
                                                return set;
                                }
                                for (String part : csv.split(",")) {
                                                String trimmed = part.trim();
                                                if (!trimmed.isEmpty()) {
                                                                set.add(AdditionalService.valueOf(trimmed));
                                                }
                                }
                                return set;
                }

                private static Set<AdditionalService> extractAddOnsArray(String json) {
                                Set<AdditionalService> set = EnumSet.noneOf(AdditionalService.class);
                                Matcher m = Pattern.compile("\"addOns\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL).matcher(json);
                                if (m.find()) {
                                                Matcher itemMatcher = Pattern.compile("\"([A-Z_]+)\"").matcher(m.group(1));
                                                while (itemMatcher.find()) {
                                                                set.add(AdditionalService.valueOf(itemMatcher.group(1)));
                                                }
                                }
                                return set;
                }

                private static String extractJsonString(String json, String key) {
                                Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
                                return m.find() ? unescapeJson(m.group(1)) : "";
                }

                private static int extractJsonInt(String json, String key, int defaultValue) {
                                Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)").matcher(json);
                                if (m.find()) {
                                                return Integer.parseInt(m.group(1));
                                }
                                return defaultValue;
                }

                private static String unescapeJson(String s) {
                                return s.replace("\\\"", "\"")
                                                                .replace("\\\\", "\\")
                                                                .replace("\\n", "\n")
                                                                .replace("\\r", "\r");
                }

                private static Map<String, String> parseQuery(String rawQuery) {
                                Map<String, String> map = new LinkedHashMap<>();
                                if (rawQuery == null || rawQuery.isBlank()) {
                                                return map;
                                }
                                for (String pair : rawQuery.split("&")) {
                                                int idx = pair.indexOf('=');
                                                if (idx > 0) {
                                                                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                                                                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                                                                map.put(k, v);
                                                }
                                }
                                return map;
                }

                private static String readBody(HttpExchange exchange) throws IOException {
                                try (InputStream is = exchange.getRequestBody()) {
                                                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
                                }
                }

                private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
                                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                                Headers h = exchange.getResponseHeaders();
                                h.set("Content-Type", "application/json; charset=UTF-8");
                                h.set("Cache-Control", "no-store");
                                exchange.sendResponseHeaders(status, bytes.length);
                                try (OutputStream os = exchange.getResponseBody()) {
                                                os.write(bytes);
                                }
                }

                private static void sendText(HttpExchange exchange, int status, String text) throws IOException {
                                byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
                                Headers h = exchange.getResponseHeaders();
                                h.set("Content-Type", "text/plain; charset=UTF-8");
                                exchange.sendResponseHeaders(status, bytes.length);
                                try (OutputStream os = exchange.getResponseBody()) {
                                                os.write(bytes);
                                }
                }

                private static String escape(String s) {
                                if (s == null) return "";
                                return s.replace("\\", "\\\\")
                                                                .replace("\"", "\\\"")
                                                                .replace("\n", "\\n")
                                                                .replace("\r", "\\r");
                }
}
