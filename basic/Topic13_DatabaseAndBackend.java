import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * TOPIC 13: DATABASE AND BACKEND FUNDAMENTALS
 * Runs with only the JDK. The JDBC part needs a driver jar on the classpath, so it is
 * guarded: it runs if a driver (e.g. H2/SQLite) is present, otherwise prints a hint.
 *   Example: java -cp ".:h2.jar" Topic13_DatabaseAndBackend   (jdbc:h2:mem:demo)
 */
public class Topic13_DatabaseAndBackend {

    public static void main(String[] args) throws Exception {
        sqlBasics();
        jdbc();
        connectionPooling();
        clientServer();
        httpAndRest();
        jsonDemo();
        dependencyInjection();
    }

    // 13.2 SQL BASICS (reference) -------------------------------------------------
    static void sqlBasics() {
        System.out.println("--- SQL cheat sheet ---");
        String sql = """
            -- DDL (structure)
            CREATE TABLE students (id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(50) NOT NULL,
                                   age INT, dept_id INT, FOREIGN KEY (dept_id) REFERENCES dept(id));
            ALTER TABLE students ADD email VARCHAR(100);   DROP TABLE students;
            -- DML (data)
            INSERT INTO students (name, age) VALUES ('Yash', 21);
            UPDATE students SET age = 22 WHERE id = 1;
            DELETE FROM students WHERE id = 1;
            -- DQL (query)
            SELECT name, age FROM students WHERE age >= 18 AND name LIKE 'Y%' ORDER BY age DESC LIMIT 10;
            SELECT dept_id, COUNT(*), AVG(age) FROM students GROUP BY dept_id HAVING COUNT(*) > 2;
            SELECT s.name, d.name FROM students s INNER JOIN dept d ON s.dept_id = d.id;   -- also LEFT/RIGHT/FULL JOIN
            SELECT * FROM students WHERE age > (SELECT AVG(age) FROM students);            -- subquery
            -- Constraints: PRIMARY KEY, FOREIGN KEY, UNIQUE, NOT NULL, CHECK, DEFAULT | Index: CREATE INDEX idx ON students(name);
            -- Transactions (ACID): BEGIN; ...; COMMIT; / ROLLBACK;
            """;
        System.out.println(sql.lines().count() + " lines of SQL reference (read the source!)");
    }

    // 13.1 JDBC + 13.3 CONNECTIVITY + 13.4 PREPAREDSTATEMENT ----------------------
    // Steps: 1) load driver (auto since JDBC4)  2) DriverManager.getConnection  3) create Statement
    //        4) execute  5) process ResultSet  6) close (try-with-resources)
    static void jdbc() {
        System.out.println("--- JDBC ---");
        String url = "jdbc:h2:mem:demo";            // MySQL: jdbc:mysql://localhost:3306/db | Postgres: jdbc:postgresql://localhost:5432/db
        try (Connection con = DriverManager.getConnection(url, "sa", "")) {
            try (Statement st = con.createStatement()) {
                st.execute("CREATE TABLE students (id INT PRIMARY KEY, name VARCHAR(50), age INT)");
            }
            // PreparedStatement: precompiled, prevents SQL INJECTION, faster for repeats
            String ins = "INSERT INTO students (id, name, age) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(ins)) {
                ps.setInt(1, 1); ps.setString(2, "Yash"); ps.setInt(3, 21); ps.addBatch();
                ps.setInt(1, 2); ps.setString(2, "Amit"); ps.setInt(3, 25); ps.addBatch();
                System.out.println("batch inserted " + ps.executeBatch().length);
            }
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM students WHERE age > ?")) {
                ps.setInt(1, 20);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) System.out.println(rs.getInt("id") + " " + rs.getString("name") + " " + rs.getInt(3));
                }
            }
            // Transaction
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("UPDATE students SET age = age + 1 WHERE id = ?")) { ps.setInt(1, 1); ps.executeUpdate(); }
                con.commit();
            } catch (SQLException e) { con.rollback(); }
            // NEVER: "SELECT * FROM users WHERE name='" + input + "'"   <-- SQL injection ( ' OR '1'='1 )
        } catch (SQLException e) {
            System.out.println("(skipped: no JDBC driver on classpath -> " + e.getMessage() + ")");
        }
        // DAO pattern: StudentDao { save(), findById(), findAll(), update(), delete() } hides JDBC from business logic.
        // ORMs build on JDBC: JPA/Hibernate, Spring Data JPA, MyBatis, jOOQ.
    }

    // 13.5 CONNECTION POOLING ---------------------------------------------------------
    // Opening a DB connection is expensive (TCP + auth). A POOL keeps N open connections and lends them out.
    // Libraries: HikariCP (default in Spring Boot), c3p0, DBCP. Demo: tiny pool with BlockingQueue.
    static class SimplePool {
        private final BlockingQueue<String> pool;                       // String stands in for Connection
        SimplePool(int size) { pool = new ArrayBlockingQueue<>(size); for (int i = 1; i <= size; i++) pool.add("conn-" + i); }
        String borrow() throws InterruptedException { return pool.take(); }       // blocks if none free
        void release(String c) { pool.offer(c); }
    }
    static void connectionPooling() throws Exception {
        System.out.println("--- Connection Pool ---");
        SimplePool p = new SimplePool(2);
        String a = p.borrow(), b = p.borrow();
        System.out.println("borrowed " + a + ", " + b + " | free now: " + p.pool.size());
        p.release(a);
        System.out.println("released " + a + " | free now: " + p.pool.size());
        /* HikariCP:
           HikariConfig cfg = new HikariConfig();
           cfg.setJdbcUrl("jdbc:postgresql://localhost/db"); cfg.setUsername("u"); cfg.setPassword("p");
           cfg.setMaximumPoolSize(10); cfg.setMinimumIdle(2); cfg.setConnectionTimeout(30_000);
           try (HikariDataSource ds = new HikariDataSource(cfg); Connection c = ds.getConnection()) { ... }   // close() returns to pool */
    }

    // 13.6 CLIENT-SERVER ARCHITECTURE -------------------------------------------------
    // Client (browser/app) --request--> Server (app logic) --query--> Database ; response flows back.
    // Tiers: Presentation (UI) | Business/Service (logic) | Data (DB).  Typical backend layers:
    //        Controller (HTTP) -> Service (rules) -> Repository (DB access) -> Entity/Model
    // Stateless servers scale horizontally behind a load balancer. Sockets are the raw foundation:
    static void clientServer() throws Exception {
        System.out.println("--- Client-Server (raw sockets) ---");
        try (java.net.ServerSocket server = new java.net.ServerSocket(0)) {            // port 0 = any free port
            int port = server.getLocalPort();
            Thread t = new Thread(() -> {
                try (java.net.Socket s = server.accept();
                     var in = new java.io.BufferedReader(new java.io.InputStreamReader(s.getInputStream()));
                     var out = new java.io.PrintWriter(s.getOutputStream(), true)) {
                    out.println("echo: " + in.readLine());
                } catch (IOException ignored) { }
            });
            t.start();
            try (java.net.Socket client = new java.net.Socket("localhost", port);
                 var out = new java.io.PrintWriter(client.getOutputStream(), true);
                 var in = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream()))) {
                out.println("hello server");
                System.out.println(in.readLine());
            }
            t.join();
        }
    }

    // 13.7 HTTP/HTTPS + 13.8 REST APIs ---------------------------------------------------
    // HTTP request : METHOD /path HTTP/1.1 + headers + optional body.  Response: status + headers + body.
    // Methods: GET (read) POST (create) PUT (replace) PATCH (partial update) DELETE
    // Status : 200 OK, 201 Created, 204 No Content | 301/302 redirect | 400 Bad Request, 401 Unauthorized,
    //          403 Forbidden, 404 Not Found, 409 Conflict | 500 Server Error, 503 Unavailable
    // HTTPS = HTTP over TLS (encryption + server authentication via certificates, port 443)
    // REST: resources as nouns, stateless, JSON, proper verbs/status codes:
    //        GET /api/users  | GET /api/users/1 | POST /api/users | PUT /api/users/1 | DELETE /api/users/1
    static void httpAndRest() throws Exception {
        System.out.println("--- HTTP server + client (mini REST API) ---");
        Map<Integer, String> users = new ConcurrentHashMap<>(Map.of(1, "Yash", 2, "Amit"));
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/users", ex -> {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            String body = ""; int status = 200;
            if (method.equals("GET") && path.equals("/api/users")) {
                body = users.entrySet().stream().map(e -> "{\"id\":" + e.getKey() + ",\"name\":\"" + e.getValue() + "\"}")
                        .collect(java.util.stream.Collectors.joining(",", "[", "]"));
            } else if (method.equals("GET")) {
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                String name = users.get(id);
                if (name == null) { status = 404; body = "{\"error\":\"not found\"}"; } else body = "{\"id\":" + id + ",\"name\":\"" + name + "\"}";
            } else if (method.equals("POST")) {
                String name = new String(ex.getRequestBody().readAllBytes());
                int id = users.size() + 1; users.put(id, name);
                status = 201; body = "{\"id\":" + id + "}";
            }
            byte[] bytes = body.getBytes();
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        });
        server.start();
        String base = "http://localhost:" + server.getAddress().getPort() + "/api/users";

        HttpClient client = HttpClient.newHttpClient();                                   // Java 11+ client
        HttpResponse<String> r1 = client.send(HttpRequest.newBuilder(URI.create(base)).GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET all  -> " + r1.statusCode() + " " + r1.body());
        HttpResponse<String> r2 = client.send(HttpRequest.newBuilder(URI.create(base + "/1")).GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET one  -> " + r2.statusCode() + " " + r2.body());
        HttpResponse<String> r3 = client.send(HttpRequest.newBuilder(URI.create(base + "/99")).GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET miss -> " + r3.statusCode() + " " + r3.body());
        HttpResponse<String> r4 = client.send(HttpRequest.newBuilder(URI.create(base))
                .header("Content-Type", "text/plain").POST(HttpRequest.BodyPublishers.ofString("Zoya")).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST     -> " + r4.statusCode() + " " + r4.body() + " " + r4.headers().firstValue("content-type").orElse(""));
        server.stop(0);
        // Real projects: Spring Boot  @RestController @GetMapping("/users/{id}") public User get(@PathVariable int id)
    }

    // 13.9 JSON ----------------------------------------------------------------------------
    // JSON types: object {}, array [], string, number, true/false, null.
    // Real projects: Jackson (ObjectMapper), Gson. Mapping: POJO <-> JSON.
    //   ObjectMapper om = new ObjectMapper();
    //   String json = om.writeValueAsString(user);           // serialize
    //   User u = om.readValue(json, User.class);             // deserialize
    //   List<User> l = om.readValue(json, new TypeReference<List<User>>() {});
    //   Gson: new Gson().toJson(user) / fromJson(json, User.class)
    // Tiny hand-written serializer/parser to understand the format:
    static void jsonDemo() {
        System.out.println("--- JSON ---");
        record Person(String name, int age, List<String> skills) { }
        Person p = new Person("Yash", 21, List.of("Java", "SQL"));
        String json = "{\"name\":\"" + p.name() + "\",\"age\":" + p.age() + ",\"skills\":["
                + String.join(",", p.skills().stream().map(s -> "\"" + s + "\"").toList()) + "]}";
        System.out.println(json);
        // naive parse of flat values with regex
        var m = java.util.regex.Pattern.compile("\"(\\w+)\":(\"[^\"]*\"|\\d+)").matcher(json);
        while (m.find()) System.out.println("  key=" + m.group(1) + " value=" + m.group(2));
    }

    // 13.10 DEPENDENCY INJECTION + 13.11 INVERSION OF CONTROL ------------------------------------
    // IoC: control of creating/wiring objects moves from your code to a container/framework.
    // DI : the technique - dependencies are GIVEN to an object rather than created inside it.
    // Types: constructor (preferred), setter, field (@Autowired). Benefits: loose coupling, testability.
    interface UserRepository { String findName(int id); }
    static class DbUserRepository implements UserRepository { public String findName(int id) { return "db-user-" + id; } }
    static class FakeUserRepository implements UserRepository { public String findName(int id) { return "fake-user"; } }
    static class TightService {                                    // BAD: creates its own dependency (hard-wired)
        private final UserRepository repo = new DbUserRepository();
        String greet(int id) { return "Hi " + repo.findName(id); }
    }
    static class UserService {                                     // GOOD: dependency injected
        private final UserRepository repo;
        UserService(UserRepository repo) { this.repo = repo; }
        String greet(int id) { return "Hi " + repo.findName(id); }
    }
    // A mini IoC container: registry of suppliers, resolves beans by type
    static class MiniContainer {
        private final Map<Class<?>, java.util.function.Supplier<?>> beans = new HashMap<>();
        <T> void register(Class<T> type, java.util.function.Supplier<? extends T> s) { beans.put(type, s); }
        @SuppressWarnings("unchecked") <T> T get(Class<T> type) { return (T) beans.get(type).get(); }
    }
    static void dependencyInjection() {
        System.out.println("--- DI & IoC ---");
        System.out.println(new TightService().greet(1));
        System.out.println(new UserService(new DbUserRepository()).greet(1));        // production wiring
        System.out.println(new UserService(new FakeUserRepository()).greet(1));      // test wiring (no DB needed)
        MiniContainer c = new MiniContainer();                                       // container does the wiring
        c.register(UserRepository.class, DbUserRepository::new);
        c.register(UserService.class, () -> new UserService(c.get(UserRepository.class)));
        System.out.println(c.get(UserService.class).greet(7));
        /* Spring: 
             @Repository class DbUserRepository implements UserRepository {...}
             @Service    class UserService { private final UserRepository repo;
                                             UserService(UserRepository repo) { this.repo = repo; } }   // injected by container
             @RestController, @Component, @Configuration + @Bean, @Autowired, @Qualifier, @Scope("singleton"|"prototype")
           Container = ApplicationContext; "beans" are objects it manages. Hollywood principle: "Don't call us, we'll call you." */
    }
}
