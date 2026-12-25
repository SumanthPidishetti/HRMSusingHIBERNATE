package com.hibernate;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight built-in HTTP REST API & static frontend server for HRMS.
 * Connects the React frontend directly to Hibernate + MySQL.
 */
public class HrmsServer {

    private static HttpServer server;
    private static final EmployeeDAO DAO = new EmployeeDAO();

    public static void main(String[] args) throws IOException {
        int port = 8081;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        start(port);
        System.out.println("HRMS API Server running at http://localhost:" + port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            stop();
            HibernateUtil.shutdown();
        }));
    }

    public static synchronized void start(int port) throws IOException {
        if (server != null) return;
        server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/health", exchange -> {
            addCors(exchange);
            if (isOptions(exchange)) return;
            sendJson(exchange, 200, "{\"status\":\"ok\",\"service\":\"HRMS Hibernate API\"}");
        });

        server.createContext("/api/auth/login", HrmsServer::handleLogin);
        server.createContext("/api/auth/register", HrmsServer::handleRegister);
        server.createContext("/api/employees", HrmsServer::handleEmployees);
        server.createContext("/api/stats", HrmsServer::handleStats);
        server.createContext("/", HrmsServer::handleStatic);

        server.setExecutor(null);
        server.start();
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    private static void handleLogin(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if (isOptions(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.error("Method not allowed."));
            return;
        }
        try {
            Map<String, String> body = JsonUtil.parseObject(readBody(exchange));
            String eno = str(body, "eno").toUpperCase();
            String password = body.getOrDefault("password", "");
            if (eno.isEmpty() || password.isEmpty()) {
                sendJson(exchange, 400, JsonUtil.error("Employee ID and password are required."));
                return;
            }
            Employee emp = DAO.authenticate(eno, password);
            if (emp == null) {
                sendJson(exchange, 401, JsonUtil.error("Invalid employee ID or password."));
                return;
            }
            sendJson(exchange, 200, "{\"success\":true,\"user\":" + JsonUtil.toJson(emp) + "}");
        } catch (Exception e) {
            sendJson(exchange, 500, JsonUtil.error("Login error: " + e.getMessage()));
        }
    }

    private static void handleRegister(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if (isOptions(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.error("Method not allowed."));
            return;
        }
        try {
            Map<String, String> body = JsonUtil.parseObject(readBody(exchange));
            Employee emp = fromMap(body);
            if (!emp.getEno().matches("EMP\\d{3}")) {
                sendJson(exchange, 400, JsonUtil.error("Employee ID must match EMP000 format (e.g. EMP001)."));
                return;
            }
            if (emp.getPassword() == null || emp.getPassword().length() < 6) {
                sendJson(exchange, 400, JsonUtil.error("Password must be at least 6 characters."));
                return;
            }
            if (emp.getAge() < 18 || emp.getAge() > 65) {
                sendJson(exchange, 400, JsonUtil.error("Age must be between 18 and 65."));
                return;
            }
            if (!emp.getPhone().matches("\\d{10}")) {
                sendJson(exchange, 400, JsonUtil.error("Phone number must be exactly 10 digits."));
                return;
            }
            DAO.create(emp);
            sendJson(exchange, 201, "{\"success\":true,\"user\":" + JsonUtil.toJson(emp) + "}");
        } catch (IllegalStateException e) {
            sendJson(exchange, 409, JsonUtil.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, JsonUtil.error(e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 500, JsonUtil.error("Registration failed: " + e.getMessage()));
        }
    }

    private static void handleEmployees(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if (isOptions(exchange)) return;
        String method = exchange.getRequestMethod().toUpperCase();
        String path = exchange.getRequestURI().getPath();
        String id = path.length() > "/api/employees/".length()
                ? path.substring("/api/employees/".length()).trim().toUpperCase()
                : "";

        try {
            if ("GET".equals(method)) {
                if (id.isEmpty()) {
                    List<Employee> list = DAO.findAll();
                    sendJson(exchange, 200, "{\"employees\":" + JsonUtil.toJsonList(list) + "}");
                } else {
                    Employee emp = DAO.findById(id);
                    if (emp == null) {
                        sendJson(exchange, 404, JsonUtil.error("Employee not found: " + id));
                    } else {
                        sendJson(exchange, 200, "{\"employee\":" + JsonUtil.toJson(emp) + "}");
                    }
                }
            } else if ("POST".equals(method)) {
                handleRegister(exchange);
            } else if ("PUT".equals(method) && !id.isEmpty()) {
                Map<String, String> body = JsonUtil.parseObject(readBody(exchange));
                body.put("eno", id);
                Employee patch = fromMap(body);
                boolean hasPassword = !str(body, "password").isEmpty();
                Employee updated = DAO.update(patch, hasPassword);
                if (updated == null) {
                    sendJson(exchange, 404, JsonUtil.error("Employee not found: " + id));
                } else {
                    sendJson(exchange, 200, "{\"success\":true,\"employee\":" + JsonUtil.toJson(updated) + "}");
                }
            } else if ("DELETE".equals(method) && !id.isEmpty()) {
                boolean deleted = DAO.deleteById(id);
                if (!deleted) {
                    sendJson(exchange, 404, JsonUtil.error("Employee not found: " + id));
                } else {
                    sendJson(exchange, 200, "{\"success\":true}");
                }
            } else {
                sendJson(exchange, 405, JsonUtil.error("Unsupported method or missing ID."));
            }
        } catch (Exception e) {
            sendJson(exchange, 500, JsonUtil.error("Server error: " + e.getMessage()));
        }
    }

    private static void handleStats(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if (isOptions(exchange)) return;
        try {
            List<Employee> list = DAO.findAll();
            int total = list.size();
            int active = 0;
            double payroll = 0;
            Map<String, Integer> depts = new LinkedHashMap<>();
            for (Employee e : list) {
                if ("Active".equalsIgnoreCase(e.getStatus())) active++;
                payroll += e.getSalary();
                String d = e.getDepartment() == null ? "General" : e.getDepartment();
                depts.put(d, depts.getOrDefault(d, 0) + 1);
            }
            double avgSalary = total > 0 ? payroll / total : 0;
            StringBuilder deptJson = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Integer> entry : depts.entrySet()) {
                if (!first) deptJson.append(',');
                first = false;
                deptJson.append('"').append(JsonUtil.escape(entry.getKey())).append("\":").append(entry.getValue());
            }
            deptJson.append('}');
            String payload = String.format(
                    "{\"totalEmployees\":%d,\"activeEmployees\":%d,\"departments\":%s,\"totalPayroll\":%.2f,\"averageSalary\":%.2f}",
                    total, active, deptJson, payroll, avgSalary);
            sendJson(exchange, 200, payload);
        } catch (Exception e) {
            sendJson(exchange, 500, JsonUtil.error("Stats error: " + e.getMessage()));
        }
    }

    private static void handleStatic(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if (isOptions(exchange)) return;
        File distDir = new File("frontend/dist");
        if (!distDir.isDirectory()) {
            sendJson(exchange, 200,
                    "{\"service\":\"HRMS Hibernate API\",\"note\":\"Run npm run dev inside frontend/ or npm run build to serve UI here.\"}");
            return;
        }
        String reqPath = exchange.getRequestURI().getPath();
        if (reqPath.equals("/") || reqPath.isEmpty()) reqPath = "/index.html";
        File target = new File(distDir, reqPath);
        if (!target.getCanonicalPath().startsWith(distDir.getCanonicalPath()) || !target.isFile()) {
            target = new File(distDir, "index.html");
        }
        String contentType = guessContentType(target.getName());
        byte[] bytes = Files.readAllBytes(target.toPath());
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Employee fromMap(Map<String, String> m) {
        Employee e = new Employee();
        e.setEno(str(m, "eno").toUpperCase());
        e.setFirstName(str(m, "firstName"));
        e.setLastName(str(m, "lastName"));
        e.setRole(str(m, "role").isEmpty() ? "Employee" : str(m, "role"));
        e.setDepartment(str(m, "department").isEmpty() ? "General" : str(m, "department"));
        e.setStatus(str(m, "status").isEmpty() ? "Active" : str(m, "status"));
        e.setPassword(m.getOrDefault("password", ""));
        String age = str(m, "age");
        if (!age.isEmpty()) e.setAge(Integer.parseInt(age));
        e.setPhone(str(m, "phone"));
        String aadhaar = str(m, "aadhaar");
        if (!aadhaar.isEmpty()) e.setAadhaar(Long.parseLong(aadhaar));
        e.setPan(str(m, "pan").toUpperCase());
        e.setDesignation(str(m, "designation"));
        e.setEmail(str(m, "email"));
        e.setWorkEmail(str(m, "workEmail"));
        e.setBloodGroup(str(m, "bloodGroup"));
        e.setDOB(str(m, "dob"));
        e.setGender(str(m, "gender"));
        String salary = str(m, "salary");
        e.setSalary(salary.isEmpty() ? -1 : Double.parseDouble(salary));
        e.setAddress(m.get("address"));
        return e;
    }

    private static String str(Map<String, String> m, String key) {
        String v = m.get(key);
        return v == null ? "" : v.trim();
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            return bos.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Accept");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    }

    private static boolean isOptions(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String guessContentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=UTF-8";
        if (name.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (name.endsWith(".css")) return "text/css; charset=UTF-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }
}
