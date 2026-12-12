import java.util.*;
import java.util.function.Supplier;
import java.util.logging.*;

/**
 * TOPIC 12: PROFESSIONAL JAVA DEVELOPMENT
 * Runnable parts (clean code, SOLID, patterns, logging) are real code.
 * Tools needing external libs (JUnit, Mockito, Maven, Gradle) are shown as ready-to-copy snippets
 * in the comment blocks at the bottom of this file.
 */
public class Topic12_ProfessionalJava {

    public static void main(String[] args) {
        cleanCode();
        solid();
        designPatterns();
        debugging();
        logging();
    }

    // 12.1 CLEAN CODE -------------------------------------------------------
    static void cleanCode() {
        System.out.println("--- Clean Code ---");
        // 1. Meaningful names: calculateTotalPrice() not calc(); isEligible not flag
        // 2. Small functions doing ONE thing
        // 3. No magic numbers -> constants
        // 4. Avoid deep nesting -> guard clauses / early return
        // 5. DRY (Don't Repeat Yourself), KISS, YAGNI
        // 6. Comments explain WHY, not WHAT. Self-documenting code first.
        // 7. Immutability where possible; prefer composition over inheritance
        System.out.println(badDiscount(150, true) + " vs " + goodDiscount(150, true));
    }
    static double badDiscount(double a, boolean m) {                          // BAD: cryptic, nested, magic numbers
        if (a > 100) { if (m) { return a * 0.8; } else { return a * 0.9; } } else { return a; }
    }
    static final double MEMBER_DISCOUNT = 0.20, REGULAR_DISCOUNT = 0.10, DISCOUNT_THRESHOLD = 100;
    static double goodDiscount(double amount, boolean isMember) {            // GOOD: names + guard clause
        if (amount <= DISCOUNT_THRESHOLD) return amount;
        double rate = isMember ? MEMBER_DISCOUNT : REGULAR_DISCOUNT;
        return amount * (1 - rate);
    }

    // 12.2 SOLID PRINCIPLES ---------------------------------------------------
    static void solid() {
        System.out.println("--- SOLID ---");

        // S — Single Responsibility: one class, one reason to change
        //     Split Invoice(calc) / InvoicePrinter(print) / InvoiceRepository(save)
        Invoice inv = new Invoice(200);
        new InvoicePrinter().print(inv);

        // O — Open/Closed: open for extension, closed for modification (add classes, don't edit old code)
        List<Discount> ds = List.of(new NoDiscount(), new SeasonalDiscount());
        for (Discount d : ds) System.out.println(d.getClass().getSimpleName() + " -> " + d.apply(100));

        // L — Liskov Substitution: subclass must be usable wherever parent is, without breaking behaviour
        //     Bad: Square extends Rectangle (setWidth breaks expectation). Use a common Shape interface.
        List<Bird> birds = List.of(new Sparrow(), new Penguin());
        birds.forEach(Bird::eat);                                             // Penguin is NOT a FlyingBird -> no broken fly()
        new Sparrow().fly();

        // I — Interface Segregation: many small interfaces > one fat interface
        new Robot().work();                                                   // Robot doesn't need eat()

        // D — Dependency Inversion: depend on abstractions, inject dependencies
        NotificationService svc = new NotificationService(new SmsSender());   // swap with EmailSender freely / mock in tests
        svc.notifyUser("hi");
        new NotificationService(msg -> System.out.println("lambda sender: " + msg)).notifyUser("yo");
    }
    static class Invoice { double amount; Invoice(double a) { amount = a; } }
    static class InvoicePrinter { void print(Invoice i) { System.out.println("Invoice: " + i.amount); } }

    interface Discount { double apply(double price); }
    static class NoDiscount implements Discount { public double apply(double p) { return p; } }
    static class SeasonalDiscount implements Discount { public double apply(double p) { return p * 0.5; } }

    interface Bird { void eat(); }
    interface FlyingBird extends Bird { void fly(); }
    static class Sparrow implements FlyingBird { public void eat() { System.out.println("sparrow eats"); } public void fly() { System.out.println("sparrow flies"); } }
    static class Penguin implements Bird { public void eat() { System.out.println("penguin eats"); } }

    interface Workable { void work(); }
    interface Eatable { void eat(); }
    static class Robot implements Workable { public void work() { System.out.println("robot works"); } }

    interface MessageSender { void send(String m); }
    static class SmsSender implements MessageSender { public void send(String m) { System.out.println("SMS: " + m); } }
    static class NotificationService {
        private final MessageSender sender;                                   // constructor injection
        NotificationService(MessageSender s) { sender = s; }
        void notifyUser(String m) { sender.send(m); }
    }

    // 12.3 DESIGN PATTERNS ------------------------------------------------------
    static void designPatterns() {
        System.out.println("--- Design Patterns ---");

        // CREATIONAL ----
        // Singleton: one instance (enum is the safest way)
        System.out.println(AppConfig.INSTANCE.name() + " same=" + (AppConfig.INSTANCE == AppConfig.valueOf("INSTANCE")));
        // Factory: hide object creation
        System.out.println(ShapeFactory.create("circle").draw() + " " + ShapeFactory.create("square").draw());
        // Builder: step-by-step creation of complex objects
        Pizza p = new Pizza.Builder("large").cheese(true).topping("olives").build();
        System.out.println(p);
        // Prototype: clone existing objects (Cloneable / copy constructors)

        // STRUCTURAL ----
        // Adapter: make incompatible interfaces work together
        MediaPlayer mp = new Mp3ToWavAdapter(new LegacyMp3());
        mp.play("song");
        // Decorator: add behaviour dynamically by wrapping
        Coffee c = new Milk(new Sugar(new SimpleCoffee()));
        System.out.println(c.desc() + " = " + c.cost());
        // Facade: simple interface over a complex subsystem. Proxy: placeholder controlling access.

        // BEHAVIORAL ----
        // Strategy: swap algorithms at runtime
        Cart cart = new Cart();
        cart.setStrategy(amt -> amt * 0.9);                                    // lambda = strategy
        System.out.println("strategy: " + cart.checkout(100));
        // Observer: publish/subscribe
        NewsAgency agency = new NewsAgency();
        agency.subscribe(n -> System.out.println("Sub1 got: " + n));
        agency.subscribe(n -> System.out.println("Sub2 got: " + n));
        agency.publish("Java 25 released");
        // Template Method: skeleton in base class, steps in subclasses
        new Tea().make(); new CoffeeDrink().make();
        // Others: Command, State, Chain of Responsibility, Iterator, Visitor, Mediator
    }

    enum AppConfig { INSTANCE; String url = "jdbc:demo"; }

    interface Shape { String draw(); }
    static class Circle implements Shape { public String draw() { return "()"; } }
    static class Square implements Shape { public String draw() { return "[]"; } }
    static class ShapeFactory {
        static Shape create(String type) {
            return switch (type) { case "circle" -> new Circle(); case "square" -> new Square(); default -> throw new IllegalArgumentException(type); };
        }
    }

    static class Pizza {
        private final String size; private final boolean cheese; private final List<String> toppings;
        private Pizza(Builder b) { size = b.size; cheese = b.cheese; toppings = b.toppings; }
        public String toString() { return "Pizza[" + size + ", cheese=" + cheese + ", " + toppings + "]"; }
        static class Builder {
            private final String size; private boolean cheese; private final List<String> toppings = new ArrayList<>();
            Builder(String size) { this.size = size; }
            Builder cheese(boolean c) { cheese = c; return this; }
            Builder topping(String t) { toppings.add(t); return this; }
            Pizza build() { return new Pizza(this); }
        }
    }

    interface MediaPlayer { void play(String f); }
    static class LegacyMp3 { void playMp3(String f) { System.out.println("playing mp3 " + f); } }
    static class Mp3ToWavAdapter implements MediaPlayer {
        private final LegacyMp3 legacy;
        Mp3ToWavAdapter(LegacyMp3 l) { legacy = l; }
        public void play(String f) { legacy.playMp3(f); }
    }

    interface Coffee { String desc(); double cost(); }
    static class SimpleCoffee implements Coffee { public String desc() { return "Coffee"; } public double cost() { return 2; } }
    static abstract class CoffeeDecorator implements Coffee { protected Coffee inner; CoffeeDecorator(Coffee c) { inner = c; } }
    static class Milk extends CoffeeDecorator { Milk(Coffee c) { super(c); } public String desc() { return inner.desc() + "+Milk"; } public double cost() { return inner.cost() + 0.5; } }
    static class Sugar extends CoffeeDecorator { Sugar(Coffee c) { super(c); } public String desc() { return inner.desc() + "+Sugar"; } public double cost() { return inner.cost() + 0.2; } }

    interface PricingStrategy { double apply(double amount); }
    static class Cart {
        PricingStrategy s = a -> a;
        void setStrategy(PricingStrategy s) { this.s = s; }
        double checkout(double amt) { return s.apply(amt); }
    }

    interface Listener { void update(String news); }
    static class NewsAgency {
        private final List<Listener> subs = new ArrayList<>();
        void subscribe(Listener l) { subs.add(l); }
        void publish(String n) { subs.forEach(l -> l.update(n)); }
    }

    static abstract class Beverage {
        final void make() { boil(); brew(); pour(); System.out.println("---"); }   // template method (final)
        void boil() { System.out.println("boil water"); }
        abstract void brew();
        void pour() { System.out.println("pour in cup"); }
    }
    static class Tea extends Beverage { void brew() { System.out.println("steep tea"); } }
    static class CoffeeDrink extends Beverage { void brew() { System.out.println("drip coffee"); } }

    // 12.4 DEBUGGING ----------------------------------------------------------------
    static void debugging() {
        System.out.println("--- Debugging ---");
        // IDE debugger: breakpoint (click gutter), conditional breakpoint, step over/into/out, watch expressions,
        //               evaluate expression, inspect stack frames, exception breakpoint.
        // CLI debugger: javac -g File.java ; jdb File ; stop in File.main ; run ; next ; step ; print var ; where
        // Remote debug: java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -jar app.jar
        // Tools: jstack <pid> (thread dump), jmap (heap), jcmd, jconsole, VisualVM, Java Flight Recorder
        // Technique: reproduce -> isolate -> hypothesize -> verify. Read the stack trace from top (root cause is
        // usually the "Caused by:" at the bottom). Rubber-duck it. Use assertions (java -ea):
        int x = 5;
        assert x > 0 : "x must be positive";
        try { Integer.parseInt("zz"); }
        catch (NumberFormatException e) {
            StackTraceElement[] st = e.getStackTrace();
            System.out.println("Top of trace: " + st[0].getClassName() + "." + st[0].getMethodName());
        }
        System.out.println("Thread dump of current: " + Thread.currentThread());
    }

    // 12.5 LOGGING (java.util.logging; in real projects use SLF4J + Logback/Log4j2) ----
    private static final Logger LOG = Logger.getLogger(Topic12_ProfessionalJava.class.getName());
    static void logging() {
        System.out.println("--- Logging ---");
        // Levels (low->high): FINEST FINER FINE CONFIG INFO WARNING SEVERE   (SLF4J: TRACE DEBUG INFO WARN ERROR)
        LOG.setLevel(Level.ALL);
        LOG.info("application started");
        LOG.warning("disk almost full");
        LOG.log(Level.SEVERE, "something failed", new RuntimeException("demo"));
        LOG.fine("debug detail (hidden by default handler level INFO)");
        LOG.log(Level.INFO, "user {0} logged in", "yash");
        LOG.fine(() -> "lazy message evaluated only if enabled");
        // Why logging over System.out? levels, timestamps, files, rotation, configurable at runtime.
        // SLF4J usage: private static final Logger log = LoggerFactory.getLogger(MyClass.class);
        //              log.info("Order {} placed by {}", id, user);   // {} placeholders avoid string concat
        // Never log passwords / tokens / PII.
    }

    /* =====================================================================================
     * 12.6 JUNIT 5  (add dependency: org.junit.jupiter:junit-jupiter:5.10.x, scope test)
     * =====================================================================================
     *  import org.junit.jupiter.api.*;
     *  import static org.junit.jupiter.api.Assertions.*;
     *
     *  class CalculatorTest {
     *      Calculator calc;
     *      @BeforeAll static void initAll() { }                // once before all tests
     *      @BeforeEach void setUp() { calc = new Calculator(); }   // before each test
     *      @AfterEach void tearDown() { }
     *      @AfterAll static void tearDownAll() { }
     *
     *      @Test void addsTwoNumbers() { assertEquals(5, calc.add(2, 3)); }
     *      @Test void divideByZeroThrows() {
     *          assertThrows(ArithmeticException.class, () -> calc.divide(1, 0));
     *      }
     *      @Test @DisplayName("boolean checks") void checks() { assertTrue(calc.isEven(2)); assertFalse(calc.isEven(3)); assertNotNull(calc); }
     *      @ParameterizedTest @ValueSource(ints = {2, 4, 6}) void evenNumbers(int n) { assertTrue(calc.isEven(n)); }
     *      @Test @Disabled("not ready") void skipped() { }
     *      @Test void group() { assertAll(() -> assertEquals(1, 1), () -> assertEquals(2, 2)); }
     *  }
     *  Run: mvn test   |   gradle test
     *  Naming: methodName_state_expected. Arrange-Act-Assert pattern. Tests must be independent & fast.
     *
     * =====================================================================================
     * 12.7 MOCKITO  (org.mockito:mockito-core + mockito-junit-jupiter)
     * =====================================================================================
     *  @ExtendWith(MockitoExtension.class)
     *  class OrderServiceTest {
     *      @Mock PaymentGateway gateway;                       // fake dependency
     *      @InjectMocks OrderService service;                  // real class with mocks injected
     *
     *      @Test void placesOrder() {
     *          when(gateway.charge(100)).thenReturn(true);                 // stubbing
     *          assertTrue(service.placeOrder(100));
     *          verify(gateway, times(1)).charge(100);                      // verify interaction
     *          verify(gateway, never()).refund(anyInt());
     *      }
     *      @Test void failure() { when(gateway.charge(anyInt())).thenThrow(new RuntimeException("down")); }
     *  }
     *  Manual: PaymentGateway g = Mockito.mock(PaymentGateway.class);  Spy = partial mock: Mockito.spy(realObj)
     *  ArgumentCaptor<T> captures arguments. Mock only what you don't own / is slow (DB, network).
     *
     * =====================================================================================
     * 12.8 MAVEN  (pom.xml, build tool + dependency manager)
     * =====================================================================================
     *  Structure:  src/main/java  src/main/resources  src/test/java  pom.xml  target/
     *  <project>
     *    <modelVersion>4.0.0</modelVersion>
     *    <groupId>com.yash</groupId><artifactId>demo</artifactId><version>1.0.0</version>
     *    <properties><maven.compiler.source>21</maven.compiler.source><maven.compiler.target>21</maven.compiler.target></properties>
     *    <dependencies>
     *      <dependency>
     *        <groupId>org.junit.jupiter</groupId><artifactId>junit-jupiter</artifactId>
     *        <version>5.10.2</version><scope>test</scope>
     *      </dependency>
     *    </dependencies>
     *  </project>
     *  Commands: mvn archetype:generate | mvn clean | mvn compile | mvn test | mvn package | mvn install
     *            mvn clean install -DskipTests | mvn dependency:tree | mvn spring-boot:run
     *  Lifecycle: validate -> compile -> test -> package -> verify -> install -> deploy
     *  Repos: local ~/.m2, central repo.maven.apache.org
     *
     * =====================================================================================
     * 12.9 GRADLE  (build.gradle, Groovy/Kotlin DSL, faster incremental builds)
     * =====================================================================================
     *  plugins { id 'java'; id 'application' }
     *  repositories { mavenCentral() }
     *  dependencies {
     *      implementation 'com.google.guava:guava:33.0.0-jre'
     *      testImplementation 'org.junit.jupiter:junit-jupiter:5.10.2'
     *  }
     *  java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }
     *  application { mainClass = 'com.yash.Main' }
     *  test { useJUnitPlatform() }
     *  Commands: gradle init | gradle build | gradle test | gradle run | gradle clean | ./gradlew build (wrapper)
     *
     * =====================================================================================
     * 12.10 GIT AND GITHUB
     * =====================================================================================
     *  git init | git clone <url> | git status | git add . | git commit -m "msg"
     *  git branch feature-x | git checkout -b feature-x (or git switch -c) | git merge feature-x
     *  git pull --rebase | git push -u origin main | git log --oneline --graph
     *  git stash / stash pop | git diff | git restore <file> | git reset --soft HEAD~1 | git revert <sha>
     *  .gitignore for Java:  target/  build/  *.class  .idea/  *.iml  .gradle/  out/
     *  Flow: fork/branch -> commit small -> push -> Pull Request -> review -> merge.  Commit style: "feat: add login"
     *
     * =====================================================================================
     * 12.11 CODE DOCUMENTATION (Javadoc)  ->  javadoc -d docs MyClass.java
     * =====================================================================================
     */

    /**
     * Calculates the area of a circle.
     * <p>Uses the formula {@code PI * r * r}.</p>
     *
     * @param radius radius of the circle, must be non-negative
     * @return the area of the circle
     * @throws IllegalArgumentException if {@code radius} is negative
     * @see Math#PI
     * @since 1.0
     */
    static double circleArea(double radius) {
        if (radius < 0) throw new IllegalArgumentException("radius < 0");
        return Math.PI * radius * radius;
    }
    // Also: README.md (what/why/how to run), meaningful commit messages, ADRs, inline "why" comments, @deprecated notes.
}
