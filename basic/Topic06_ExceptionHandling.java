import java.io.*;

/**
 * TOPIC 6: EXCEPTION HANDLING
 */
public class Topic06_ExceptionHandling {

    public static void main(String[] args) {
        fundamentals();
        checkedVsUnchecked();
        tryCatch();
        multipleCatch();
        finallyBlock();
        throwAndThrows();
        customExceptions();
        hierarchy();
        tryWithResources();
        bestPractices();
    }

    // 6.1 FUNDAMENTALS ----------------------------------------------------
    // Exception = event that disrupts normal flow. Without handling, program crashes.
    static void fundamentals() {
        System.out.println("--- Fundamentals ---");
        // int x = 5 / 0;                 // ArithmeticException -> crash if unhandled
        System.out.println("Exception info example:");
        try { Object o = null; o.toString(); }
        catch (NullPointerException e) {
            System.out.println(e.getMessage());           // message
            System.out.println(e);                        // class + message
            // e.printStackTrace();                       // full trace to stderr
        }
    }

    // 6.2 CHECKED vs UNCHECKED -------------------------------------------
    // CHECKED   : checked at compile time, MUST handle/declare (IOException, SQLException,
    //             FileNotFoundException, InterruptedException, ClassNotFoundException)
    // UNCHECKED : RuntimeException subclasses, no forced handling (NullPointerException,
    //             ArithmeticException, ArrayIndexOutOfBounds, ClassCastException,
    //             NumberFormatException, IllegalArgumentException)
    // ERROR     : serious JVM problems, don't catch (OutOfMemoryError, StackOverflowError)
    static void checkedVsUnchecked() {
        System.out.println("--- Checked vs Unchecked ---");
        try { new FileReader("missing.txt"); }                  // checked: compiler forces try/catch
        catch (FileNotFoundException e) { System.out.println("Checked: " + e.getMessage()); }
        try { int[] a = new int[2]; a[5] = 1; }                 // unchecked
        catch (ArrayIndexOutOfBoundsException e) { System.out.println("Unchecked: " + e.getMessage()); }
    }

    // 6.3 TRY-CATCH -------------------------------------------------------
    static void tryCatch() {
        System.out.println("--- try-catch ---");
        try {
            int r = 10 / 0;                                     // exception thrown here
            System.out.println("never printed");
        } catch (ArithmeticException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        System.out.println("program continues");
        try { Integer.parseInt("abc"); }
        catch (NumberFormatException e) { System.out.println("Bad number: " + e.getMessage()); }
        try { "abc".charAt(10); }
        catch (StringIndexOutOfBoundsException e) { System.out.println("Bad index"); }
        try { Object s = "text"; Integer i = (Integer) s; }
        catch (ClassCastException e) { System.out.println("Bad cast"); }
        try { throw new IllegalArgumentException("age must be positive"); }
        catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
    }

    // 6.4 MULTIPLE CATCH --------------------------------------------------
    static void multipleCatch() {
        System.out.println("--- Multiple catch ---");
        String[] inputs = {"10", "abc", null, "0"};
        for (String in : inputs) {
            try {
                int n = Integer.parseInt(in);
                System.out.println(100 / n);
            } catch (NumberFormatException e) {                 // specific first
                System.out.println("NFE: " + in);
            } catch (ArithmeticException | NullPointerException e) {   // multi-catch (|)
                System.out.println("Multi-catch: " + e.getClass().getSimpleName());
            } catch (Exception e) {                             // general LAST (else compile error)
                System.out.println("Other: " + e);
            }
        }
    }

    // 6.5 FINALLY ---------------------------------------------------------
    // Always runs (cleanup), even with return/exception. Not run if System.exit() or JVM crash.
    static void finallyBlock() {
        System.out.println("--- finally ---");
        try { System.out.println("try"); int x = 1 / 0; }
        catch (Exception e) { System.out.println("catch"); }
        finally { System.out.println("finally always runs"); }
        System.out.println("tricky returns: " + tricky());      // 1 (finally runs, but try's return value is kept)
    }
    static int tricky() {
        try { return 1; }
        finally { System.out.println("finally before return"); }   // runs, but return 1 is kept
    }

    // 6.6 throw AND throws ------------------------------------------------
    // throw  : actually throws one exception object (inside method body)
    // throws : declares that a method MAY throw (in signature), caller must handle checked ones
    static void throwAndThrows() {
        System.out.println("--- throw & throws ---");
        try { checkAge(15); } catch (IllegalArgumentException e) { System.out.println("unchecked: " + e.getMessage()); }
        try { readFile("nofile.txt"); } catch (IOException e) { System.out.println("checked: " + e.getMessage()); }
        // Rethrow / wrapping cause
        try { wrap(); } catch (RuntimeException e) { System.out.println(e.getMessage() + " <- cause: " + e.getCause()); }
    }
    static void checkAge(int age) {
        if (age < 18) throw new IllegalArgumentException("Not eligible, age=" + age);
    }
    static void readFile(String path) throws IOException {        // declare, push responsibility to caller
        if (!new File(path).exists()) throw new FileNotFoundException(path + " not found");
    }
    static void wrap() {
        try { int x = 1 / 0; }
        catch (ArithmeticException e) { throw new RuntimeException("Wrapped failure", e); }   // exception chaining
    }

    // 6.7 CUSTOM EXCEPTIONS ----------------------------------------------
    static class InvalidAgeException extends Exception {          // CHECKED (extends Exception)
        public InvalidAgeException(String msg) { super(msg); }
    }
    static class InsufficientFundsException extends RuntimeException {   // UNCHECKED (extends RuntimeException)
        private final double shortBy;
        public InsufficientFundsException(String msg, double shortBy) { super(msg); this.shortBy = shortBy; }
        public double getShortBy() { return shortBy; }
    }
    static void validate(int age) throws InvalidAgeException {
        if (age < 0 || age > 120) throw new InvalidAgeException("Invalid age: " + age);
    }
    static void customExceptions() {
        System.out.println("--- Custom exceptions ---");
        try { validate(200); } catch (InvalidAgeException e) { System.out.println(e.getMessage()); }
        try { throw new InsufficientFundsException("Low balance", 250.0); }
        catch (InsufficientFundsException e) { System.out.println(e.getMessage() + " short by " + e.getShortBy()); }
    }

    // 6.8 EXCEPTION HIERARCHY --------------------------------------------
    // Object
    //  └─ Throwable
    //      ├─ Error                       (StackOverflowError, OutOfMemoryError)
    //      └─ Exception
    //          ├─ IOException ─ FileNotFoundException        (checked)
    //          ├─ SQLException, InterruptedException, ...    (checked)
    //          └─ RuntimeException                           (unchecked)
    //              ├─ NullPointerException
    //              ├─ ArithmeticException
    //              ├─ IllegalArgumentException ─ NumberFormatException
    //              ├─ IndexOutOfBoundsException ─ ArrayIndexOutOfBounds / StringIndexOutOfBounds
    //              └─ ClassCastException
    static void hierarchy() {
        System.out.println("--- Hierarchy ---");
        try { recurse(1); }
        catch (StackOverflowError e) { System.out.println("StackOverflowError is an Error: " + (e instanceof Error)); }
        Throwable t = new FileNotFoundException();
        System.out.println((t instanceof IOException) + " " + (t instanceof Exception) + " " + (t instanceof RuntimeException));
    }
    static void recurse(int n) { recurse(n + 1); }

    // 6.9 TRY-WITH-RESOURCES ---------------------------------------------
    // Resources implementing AutoCloseable are closed automatically (reverse order), no finally needed
    static class MyResource implements AutoCloseable {
        String name;
        MyResource(String name) { this.name = name; System.out.println("open " + name); }
        void use() { System.out.println("using " + name); }
        @Override public void close() { System.out.println("close " + name); }
    }
    static void tryWithResources() {
        System.out.println("--- try-with-resources ---");
        try (MyResource r1 = new MyResource("A"); MyResource r2 = new MyResource("B")) {
            r1.use(); r2.use();
            throw new RuntimeException("boom");
        } catch (RuntimeException e) {
            System.out.println("caught " + e.getMessage());            // closed B then A before this
        }
        try (BufferedReader br = new BufferedReader(new StringReader("line1\nline2"))) {
            System.out.println(br.readLine());
        } catch (IOException e) { e.printStackTrace(); }
    }

    // BEST PRACTICES ------------------------------------------------------
    static void bestPractices() {
        System.out.println("--- Best practices ---");
        // 1. Catch specific exceptions, not Exception/Throwable blindly
        // 2. Never leave catch block empty
        // 3. Don't use exceptions for normal flow control
        // 4. Clean up in finally / try-with-resources
        // 5. Log or rethrow with context (wrap with cause)
        // 6. Fail fast: validate arguments early
        // 7. Prefer unchecked for programming errors, checked for recoverable conditions
        // Stack trace info:
        try { Object o = null; o.hashCode(); }
        catch (Exception e) {
            StackTraceElement top = e.getStackTrace()[0];
            System.out.println("failed in " + top.getMethodName() + " line " + top.getLineNumber());
        }
    }
}
