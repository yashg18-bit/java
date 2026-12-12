import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.lang.annotation.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * TOPIC 8: INTERMEDIATE JAVA
 */
public class Topic08_IntermediateJava {

    public static void main(String[] args) throws Exception {
        wrapperClasses();
        autoboxing();
        genericsDemo();
        enumsDemo();
        lambdas();
        functionalInterfaces();
        methodReferences();
        streamApi();
        optionalDemo();
        dateTimeApi();
        annotationsDemo();
        varargsDemo();
    }

    // 8.1 WRAPPER CLASSES: byte->Byte short->Short int->Integer long->Long float->Float
    //     double->Double char->Character boolean->Boolean
    static void wrapperClasses() {
        System.out.println("--- Wrappers ---");
        Integer i = Integer.valueOf(42);
        System.out.println(Integer.parseInt("123") + " " + Integer.toBinaryString(10) + " " + Integer.toHexString(255)
                + " " + Integer.MAX_VALUE + " " + Integer.compare(3, 5) + " " + Integer.bitCount(7));
        System.out.println(Double.parseDouble("2.5") + " " + Double.isNaN(0.0 / 0) + " " + Boolean.parseBoolean("true"));
        System.out.println(Integer.parseInt("1010", 2) + " " + Integer.toString(255, 16) + " " + Integer.sum(1, 2) + " " + Integer.max(4, 9));
        // Integer cache: -128..127 are cached
        Integer a = 127, b = 127, c = 128, d = 128;
        System.out.println((a == b) + " " + (c == d) + " " + c.equals(d));     // true false true -> use equals!
    }

    // 8.2 AUTOBOXING / UNBOXING
    static void autoboxing() {
        System.out.println("--- Autoboxing ---");
        Integer boxed = 10;               // autoboxing: int -> Integer
        int prim = boxed;                 // unboxing: Integer -> int
        List<Integer> list = new ArrayList<>();
        list.add(5);                      // boxing
        int x = list.get(0) + 1;          // unboxing
        // Integer nul = null; int bad = nul;   // NullPointerException on unboxing!
        // Collections can't hold primitives, only wrappers
    }

    // 8.3 GENERICS: type safety + reusability, checked at compile time -----
    static class Box<T> {                                  // generic class
        private T value;
        Box(T v) { value = v; }
        T get() { return value; }
    }
    static class Pair<K, V> {                              // multiple type params
        K key; V val;
        Pair(K k, V v) { key = k; val = v; }
        public String toString() { return key + "=" + val; }
    }
    static <T> void printArray(T[] arr) { for (T t : arr) System.out.print(t + " "); System.out.println(); }   // generic method
    static <T extends Comparable<T>> T maxOf(T a, T b) { return a.compareTo(b) > 0 ? a : b; }              // bounded type
    static double sum(List<? extends Number> list) { double s = 0; for (Number n : list) s += n.doubleValue(); return s; }  // upper wildcard
    static void addInts(List<? super Integer> list) { list.add(1); }                                        // lower wildcard
    static void genericsDemo() {
        System.out.println("--- Generics ---");
        Box<String> bs = new Box<>("hi"); Box<Integer> bi = new Box<>(5);
        System.out.println(bs.get() + bi.get() + " " + new Pair<>("age", 21));
        printArray(new Integer[]{1, 2, 3});
        System.out.println(maxOf(3, 9) + " " + maxOf("apple", "pear"));
        System.out.println(sum(List.of(1, 2.5, 3L)));
        List<Object> objs = new ArrayList<>(); addInts(objs);
        // Type erasure: generics removed at runtime. Can't do new T(), new T[], or primitives as T.
        // PECS: Producer Extends, Consumer Super
    }

    // 8.4 ENUMS ------------------------------------------------------------
    enum Day { MON, TUE, WED }
    enum Planet {
        MERCURY(3.3e23, 2.44e6), EARTH(5.97e24, 6.37e6);            // constants with fields
        private final double mass, radius;
        Planet(double m, double r) { mass = m; radius = r; }
        double gravity() { return 6.67e-11 * mass / (radius * radius); }
    }
    enum Op {
        ADD("+") { int apply(int a, int b) { return a + b; } },     // abstract method per constant
        MUL("*") { int apply(int a, int b) { return a * b; } };
        final String sym;
        Op(String s) { sym = s; }
        abstract int apply(int a, int b);
    }
    static void enumsDemo() {
        System.out.println("--- Enums ---");
        Day d = Day.TUE;
        System.out.println(d + " " + d.name() + " " + d.ordinal() + " " + Day.valueOf("WED") + " " + Arrays.toString(Day.values()));
        switch (d) { case MON -> System.out.println("Monday"); case TUE -> System.out.println("Tuesday"); default -> {} }
        System.out.printf("%.2f%n", Planet.EARTH.gravity());
        System.out.println(Op.ADD.apply(2, 3) + " " + Op.MUL.sym + Op.MUL.apply(2, 3));
        EnumMap<Day, String> em = new EnumMap<>(Day.class); em.put(Day.MON, "work");
        // Enums are implicitly final, can implement interfaces, constructors are private; great for singletons.
    }

    // 8.5 LAMBDA EXPRESSIONS: (params) -> expression | { statements }
    static void lambdas() {
        System.out.println("--- Lambdas ---");
        Runnable r = () -> System.out.println("run");
        r.run();
        Comparator<Integer> cmp = (a, b) -> b - a;
        BinaryOperator<Integer> add = (a, b) -> a + b;
        Function<Integer, Integer> sq = n -> { int res = n * n; return res; };
        System.out.println(add.apply(2, 3) + " " + sq.apply(4) + " " + cmp.compare(1, 2));
        int base = 10;                                        // captured variable must be effectively final
        Function<Integer, Integer> addBase = n -> n + base;
        System.out.println(addBase.apply(5));
        List<String> names = Arrays.asList("bob", "alice", "eve");
        names.sort((a, b) -> a.length() - b.length());
        names.forEach(n -> System.out.print(n + " "));
        System.out.println();
    }

    // 8.6 FUNCTIONAL INTERFACES (exactly one abstract method) -------------
    @FunctionalInterface interface Greeter { String greet(String n); }
    static void functionalInterfaces() {
        System.out.println("--- Functional Interfaces ---");
        Predicate<Integer> even = n -> n % 2 == 0;                 // T -> boolean
        Function<String, Integer> len = String::length;            // T -> R
        Consumer<String> printer = System.out::println;            // T -> void
        Supplier<Double> rnd = () -> 4.0;                          // () -> T
        BiFunction<Integer, Integer, Integer> mul = (a, b) -> a * b;
        UnaryOperator<String> up = String::toUpperCase;            // T -> T
        BinaryOperator<Integer> mx = Math::max;                    // (T,T) -> T
        System.out.println(even.test(4) + " " + len.apply("java") + " " + rnd.get() + " " + mul.apply(3, 4) + " " + up.apply("x") + " " + mx.apply(2, 8));
        printer.accept("consumed");
        // Composition
        Predicate<Integer> pos = n -> n > 0;
        System.out.println(even.and(pos).test(4) + " " + even.negate().test(4) + " " + even.or(pos).test(-3));
        Function<Integer, Integer> plus1 = n -> n + 1, times2 = n -> n * 2;
        System.out.println(plus1.andThen(times2).apply(3) + " " + plus1.compose(times2).apply(3));   // 8, 7
        Greeter g = n -> "Hello " + n;
        System.out.println(g.greet("Yash"));
    }

    // 8.7 METHOD REFERENCES: Class::staticMethod | obj::method | Class::instanceMethod | Class::new
    static void methodReferences() {
        System.out.println("--- Method References ---");
        List<String> l = List.of("b", "a", "c");
        l.forEach(System.out::print);                             // object::method
        System.out.println();
        Function<String, Integer> p = Integer::parseInt;          // static method
        Function<String, String> u = String::toUpperCase;         // unbound instance method
        Supplier<List<String>> mk = ArrayList::new;               // constructor
        Function<Integer, int[]> arrMk = int[]::new;              // array constructor
        System.out.println(p.apply("7") + u.apply("a") + mk.get() + arrMk.apply(2).length);
    }

    // 8.8 STREAM API (source -> intermediate ops (lazy) -> terminal op) ---
    record Emp(String name, String dept, double salary, int age) { }
    static void streamApi() {
        System.out.println("--- Streams ---");
        List<Integer> nums = List.of(5, 2, 8, 1, 9, 2, 7);
        System.out.println(nums.stream().filter(n -> n % 2 == 1).map(n -> n * n).collect(Collectors.toList()));
        System.out.println(nums.stream().sorted().distinct().toList());
        System.out.println(nums.stream().sorted(Comparator.reverseOrder()).limit(3).toList() + " skip2=" + nums.stream().skip(5).toList());
        System.out.println(nums.stream().mapToInt(Integer::intValue).sum() + " " + nums.stream().reduce(0, Integer::sum)
                + " " + nums.stream().max(Integer::compare).get() + " " + nums.stream().count());
        System.out.println(nums.stream().mapToInt(i -> i).summaryStatistics());
        System.out.println(nums.stream().mapToInt(i -> i).average().orElse(0));
        System.out.println(nums.stream().anyMatch(n -> n > 8) + " " + nums.stream().allMatch(n -> n > 0) + " " + nums.stream().noneMatch(n -> n > 10));
        System.out.println(nums.stream().findFirst().get());
        System.out.println(IntStream.rangeClosed(1, 5).boxed().toList() + " " + IntStream.range(0, 5).sum());
        System.out.println(Stream.of("a", "b", "c").collect(Collectors.joining(",", "[", "]")));
        System.out.println(Stream.iterate(1, x -> x * 2).limit(6).toList());
        System.out.println(Stream.of(List.of(1, 2), List.of(3)).flatMap(List::stream).toList());   // flatMap
        System.out.println("hello".chars().mapToObj(c -> (char) c).toList());
        nums.stream().peek(x -> {}).forEach(x -> {});

        List<Emp> emps = List.of(new Emp("A", "IT", 50000, 25), new Emp("B", "IT", 70000, 35),
                new Emp("C", "HR", 40000, 28), new Emp("D", "HR", 45000, 40));
        System.out.println(emps.stream().collect(Collectors.groupingBy(Emp::dept)).keySet());
        System.out.println(emps.stream().collect(Collectors.groupingBy(Emp::dept, Collectors.counting())));
        System.out.println(emps.stream().collect(Collectors.groupingBy(Emp::dept, Collectors.averagingDouble(Emp::salary))));
        System.out.println(emps.stream().collect(Collectors.partitioningBy(e -> e.age() > 30, Collectors.mapping(Emp::name, Collectors.toList()))));
        System.out.println(emps.stream().collect(Collectors.toMap(Emp::name, Emp::salary)));
        System.out.println(emps.stream().max(Comparator.comparingDouble(Emp::salary)).get());
        System.out.println(emps.stream().sorted(Comparator.comparing(Emp::dept).thenComparing(Emp::salary, Comparator.reverseOrder())).map(Emp::name).toList());
        System.out.println(emps.stream().mapToDouble(Emp::salary).sum());
        // Parallel: emps.parallelStream() — only for big CPU-bound data. Streams can't be reused after a terminal op.
    }

    // 8.9 OPTIONAL (avoid null checks) ------------------------------------
    static void optionalDemo() {
        System.out.println("--- Optional ---");
        Optional<String> full = Optional.of("data"), empty = Optional.empty(), maybe = Optional.ofNullable(null);
        System.out.println(full.isPresent() + " " + empty.isEmpty() + " " + full.get());
        System.out.println(maybe.orElse("default") + " " + maybe.orElseGet(() -> "computed"));
        full.ifPresent(v -> System.out.println("has " + v));
        full.ifPresentOrElse(v -> System.out.println("yes"), () -> System.out.println("no"));
        System.out.println(full.map(String::toUpperCase).filter(s -> s.startsWith("D")).orElse("none"));
        try { empty.orElseThrow(() -> new IllegalStateException("missing")); } catch (IllegalStateException e) { System.out.println(e.getMessage()); }
        // Use as return type. Don't use for fields/params. Don't call get() without isPresent().
    }

    // 8.10 DATE AND TIME API (java.time) — immutable & thread-safe --------
    static void dateTimeApi() {
        System.out.println("--- Date & Time ---");
        LocalDate date = LocalDate.of(2026, 12, 25);
        LocalTime time = LocalTime.of(14, 30, 15);
        LocalDateTime dt = LocalDateTime.of(date, time);
        System.out.println(date + " " + time + " " + dt);
        System.out.println(LocalDate.now().getClass().getSimpleName() + " " + date.getDayOfWeek() + " " + date.getMonth() + " " + date.getDayOfYear() + " leap=" + date.isLeapYear());
        System.out.println(date.plusDays(10) + " " + date.minusMonths(2) + " " + date.plusYears(1) + " " + date.withDayOfMonth(1));
        System.out.println(date.isBefore(LocalDate.of(2027, 1, 1)) + " " + date.isAfter(LocalDate.of(2020, 1, 1)));
        System.out.println(ChronoUnit.DAYS.between(LocalDate.of(2026, 1, 1), date));
        Period p = Period.between(LocalDate.of(2000, 5, 15), date);
        System.out.println(p.getYears() + "y " + p.getMonths() + "m " + p.getDays() + "d");
        Duration du = Duration.ofMinutes(135);
        System.out.println(du + " " + du.toHours() + "h " + du.toMinutesPart() + "m");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String s = dt.format(f);
        System.out.println(s + " " + LocalDate.parse("2026-02-14") + " " + LocalDateTime.parse("25/12/2026 14:30", f));
        ZonedDateTime z = ZonedDateTime.of(dt, ZoneId.of("Asia/Kolkata"));
        System.out.println(z.withZoneSameInstant(ZoneId.of("UTC")));
        Instant now = Instant.now();                                  // machine timestamp
        System.out.println(now.toEpochMilli() > 0);
        System.out.println(YearMonth.of(2026, 2).lengthOfMonth());
    }

    // 8.11 ANNOTATIONS ----------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)                               // keep at runtime for reflection
    @Target({ElementType.METHOD, ElementType.TYPE})
    @interface MyInfo { String author() default "yash"; int version() default 1; }

    @MyInfo(author = "Yash", version = 2)
    static class Annotated {
        @Deprecated void old() { }                                    // built-in: @Override @Deprecated @SuppressWarnings @FunctionalInterface @SafeVarargs
        @MyInfo void tagged() { }
    }
    static void annotationsDemo() throws Exception {
        System.out.println("--- Annotations ---");
        MyInfo info = Annotated.class.getAnnotation(MyInfo.class);    // reflection reads it
        System.out.println(info.author() + " v" + info.version());
        System.out.println(Annotated.class.getDeclaredMethod("tagged").isAnnotationPresent(MyInfo.class));
        // Frameworks (Spring, JUnit, Lombok) rely heavily on annotations: @Test @Autowired @Entity ...
    }

    // 8.12 VARARGS --------------------------------------------------------
    static int total(String label, int... nums) {                    // must be LAST param; only one per method
        int s = 0; for (int n : nums) s += n;
        System.out.print(label + " (" + nums.length + " args) = ");
        return s;
    }
    static void varargsDemo() {
        System.out.println("--- Varargs ---");
        System.out.println(total("none"));
        System.out.println(total("three", 1, 2, 3));
        System.out.println(total("array", new int[]{4, 5}));
        System.out.println(String.format("%s-%s", "a", "b") + " " + Arrays.asList(1, 2, 3) + " " + List.of(1, 2));   // JDK varargs examples
    }
}
