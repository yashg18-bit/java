import java.util.Scanner;

/**
 * TOPIC 1: JAVA FUNDAMENTALS
 * Run: javac Topic01_JavaFundamentals.java && java Topic01_JavaFundamentals
 */
public class Topic01_JavaFundamentals {

    // 1.11 VARIABLE SCOPE -------------------------------------------------
    static int classLevel = 100;          // static/class variable: lives as long as the class
    int instanceLevel = 50;               // instance variable: lives with the object

    // 1.1 INTRODUCTION: JDK = JRE + dev tools (javac), JRE = JVM + libraries,
    // JVM runs bytecode (.class). Flow: .java --javac--> .class --JVM--> output

    // 1.2 PROGRAM STRUCTURE: class -> main method (entry point)
    // public: JVM can call it | static: no object needed | void: returns nothing
    public static void main(String[] args) {
        variablesAndConstants();
        dataTypes();
        typeCasting();
        operators();
        inputOutput();
        conditionals();
        loops();
        breakContinue();
        scopeDemo();
    }

    // 1.3 VARIABLES AND CONSTANTS ----------------------------------------
    static void variablesAndConstants() {
        System.out.println("\n--- Variables & Constants ---");
        int age = 21;                     // declaration + initialization
        int a, b = 5, c;                  // multiple declarations
        a = 10; c = a + b;
        final double PI = 3.14159;        // constant: cannot be reassigned
        // PI = 3;                        // COMPILE ERROR
        var inferred = "Java 10+ type inference";   // var: type inferred
        System.out.println(age + " " + c + " " + PI + " " + inferred);
    }

    // 1.4 DATA TYPES ------------------------------------------------------
    static void dataTypes() {
        System.out.println("\n--- Data Types ---");
        // Primitive types (8)
        byte by = 127;                    // 8-bit  (-128..127)
        short sh = 32000;                 // 16-bit
        int in = 2_000_000_000;           // 32-bit (underscore for readability)
        long lo = 9_000_000_000L;         // 64-bit (needs L)
        float fl = 3.14f;                 // 32-bit (needs f)
        double db = 3.14159265359;        // 64-bit (default decimal)
        char ch = 'A';                    // 16-bit unicode
        boolean flag = true;              // true / false
        System.out.println(by + " " + sh + " " + in + " " + lo);
        System.out.println(fl + " " + db + " " + ch + " " + flag);
        System.out.println("int range: " + Integer.MIN_VALUE + " to " + Integer.MAX_VALUE);
        System.out.println("char + 1 = " + (char) (ch + 1) + ", as int = " + (int) ch);

        // Non-primitive (reference) types
        String s = "Hello";               // String is a class
        int[] arr = {1, 2, 3};            // arrays are objects
        System.out.println(s + " " + arr.length);
    }

    // 1.5 TYPE CASTING AND CONVERSION ------------------------------------
    static void typeCasting() {
        System.out.println("\n--- Type Casting ---");
        // Widening (implicit, automatic, safe): byte->short->int->long->float->double
        int i = 100;
        long l = i;
        double d = i;
        System.out.println(l + " " + d);

        // Narrowing (explicit, may lose data)
        double pi = 9.99;
        int truncated = (int) pi;         // 9 (decimal dropped, NOT rounded)
        int overflow = (int) 3_000_000_000L;   // overflows!
        byte bt = (byte) 130;             // wraps to -126
        System.out.println(truncated + " " + overflow + " " + bt);

        // String <-> number conversions
        int fromStr = Integer.parseInt("123");
        double dFromStr = Double.parseDouble("4.56");
        String toStr = String.valueOf(789);
        String toStr2 = Integer.toString(10);
        System.out.println(fromStr + dFromStr + toStr + toStr2);

        // Integer division gotcha
        System.out.println(5 / 2 + " vs " + 5 / 2.0 + " vs " + (double) 5 / 2);
    }

    // 1.6 OPERATORS -------------------------------------------------------
    static void operators() {
        System.out.println("\n--- Operators ---");
        int x = 10, y = 3;
        // Arithmetic
        System.out.println(x + y + " " + (x - y) + " " + x * y + " " + x / y + " " + x % y);
        // Relational (result is boolean)
        System.out.println((x > y) + " " + (x == y) + " " + (x != y) + " " + (x <= y));
        // Logical
        System.out.println((x > 5 && y > 5) + " " + (x > 5 || y > 5) + " " + !(x > 5));
        // Unary: ++ -- (pre vs post)
        int p = 5;
        System.out.println(p++ + " " + p);     // 5 6  (use then increment)
        System.out.println(++p + " " + p);     // 7 7  (increment then use)
        // Assignment / compound
        int z = 10;
        z += 5; z -= 3; z *= 2; z /= 4; z %= 4;
        System.out.println("z = " + z);
        // Ternary
        String res = (x > y) ? "x bigger" : "y bigger";
        System.out.println(res);
        // Bitwise: & | ^ ~ << >> >>>
        System.out.println((5 & 3) + " " + (5 | 3) + " " + (5 ^ 3) + " " + (~5));
        System.out.println((5 << 1) + " " + (20 >> 2) + " " + (-20 >>> 28));
        // instanceof
        Object o = "text";
        System.out.println(o instanceof String);
    }

    // 1.7 INPUT AND OUTPUT ------------------------------------------------
    static void inputOutput() {
        System.out.println("\n--- Input/Output ---");
        System.out.print("print: no newline, ");
        System.out.println("println: newline");
        System.out.printf("printf: %d | %.2f | %s | %c | %b%n", 42, 3.14159, "text", 'Z', true);
        System.out.printf("padded: [%5d] [%-5d] [%05d]%n", 42, 42, 42);
        System.out.println(String.format("format: %08.3f", 3.14159));

        // Input with Scanner (uncomment to try interactively)
        /*
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter age: ");
        int age = sc.nextInt();
        double d = sc.nextDouble();
        char c = sc.next().charAt(0);
        System.out.println(name + " " + age);
        sc.close();
        */
        // Demo with a string source so the file runs without typing
        Scanner sc = new Scanner("Yash 21 5.5");
        System.out.println(sc.next() + " " + sc.nextInt() + " " + sc.nextDouble());
        // TIP: after nextInt(), call sc.nextLine() to consume leftover newline
    }

    // 1.8 CONDITIONAL STATEMENTS -----------------------------------------
    static void conditionals() {
        System.out.println("\n--- Conditionals ---");
        int marks = 72;
        // if / else if / else
        if (marks >= 90) System.out.println("A");
        else if (marks >= 70) System.out.println("B");
        else System.out.println("C");

        // nested if
        int age = 20; boolean hasId = true;
        if (age >= 18) {
            if (hasId) System.out.println("Allowed");
        }

        // switch (classic, needs break, fall-through otherwise)
        int day = 3;
        switch (day) {
            case 1: System.out.println("Mon"); break;
            case 2: System.out.println("Tue"); break;
            case 3: System.out.println("Wed"); break;
            default: System.out.println("Other");
        }
        // fall-through example
        switch (2) {
            case 1: case 2: case 3: System.out.println("Weekday-ish"); break;
        }
        // Modern switch expression (Java 14+): no break, returns value
        String name = switch (day) {
            case 1, 7 -> "Weekend";
            case 2, 3, 4, 5, 6 -> "Weekday";
            default -> "Invalid";
        };
        System.out.println(name);
    }

    // 1.9 LOOPS -----------------------------------------------------------
    static void loops() {
        System.out.println("\n--- Loops ---");
        // for
        for (int i = 1; i <= 5; i++) System.out.print(i + " ");
        System.out.println();
        // while (check first)
        int n = 5;
        while (n > 0) { System.out.print(n + " "); n--; }
        System.out.println();
        // do-while (runs at least once)
        int k = 10;
        do { System.out.print("once:" + k + " "); k++; } while (k < 5);
        System.out.println();
        // for-each
        int[] nums = {10, 20, 30};
        for (int v : nums) System.out.print(v + " ");
        System.out.println();
        // nested loops: pattern
        for (int i = 1; i <= 4; i++) {
            for (int j = 1; j <= i; j++) System.out.print("* ");
            System.out.println();
        }
        // infinite loop pattern (exit with break)
        int count = 0;
        for (;;) { if (++count == 3) break; }
        System.out.println("count=" + count);
    }

    // 1.10 BREAK AND CONTINUE --------------------------------------------
    static void breakContinue() {
        System.out.println("\n--- Break & Continue ---");
        for (int i = 1; i <= 10; i++) {
            if (i == 3) continue;         // skip this iteration
            if (i == 7) break;            // exit loop
            System.out.print(i + " ");
        }
        System.out.println();
        // Labeled break: exit outer loop
        outer:
        for (int i = 1; i <= 3; i++) {
            for (int j = 1; j <= 3; j++) {
                if (i * j == 4) break outer;
                System.out.print(i + "" + j + " ");
            }
        }
        System.out.println();
        // Labeled continue
        outer2:
        for (int i = 1; i <= 3; i++) {
            for (int j = 1; j <= 3; j++) {
                if (j == 2) continue outer2;
                System.out.print(i + "" + j + " ");
            }
        }
        System.out.println();
    }

    // 1.11 VARIABLE SCOPE -------------------------------------------------
    static void scopeDemo() {
        System.out.println("\n--- Scope ---");
        int local = 1;                    // local: visible only in this method
        {
            int block = 2;                // block scope
            System.out.println(local + block);
        }
        // System.out.println(block);     // ERROR: out of scope
        for (int i = 0; i < 1; i++) { }   // i exists only inside the loop
        System.out.println(classLevel);                       // static var
        System.out.println(new Topic01_JavaFundamentals().instanceLevel);  // instance var
        // Shadowing: local hides class variable
        int classLevel = 5;
        System.out.println(classLevel + " vs " + Topic01_JavaFundamentals.classLevel);
    }
}
