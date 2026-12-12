import java.util.Arrays;

/**
 * TOPIC 2: METHODS AND RECURSION
 */
public class Topic02_MethodsAndRecursion {

    public static void main(String[] args) {
        // 2.1 DECLARATION & CALLING
        // syntax: accessModifier [static] returnType name(parameters) { body }
        greet();                                  // call
        greetUser("Yash");
        System.out.println("add = " + add(2, 3));

        // 2.2 PARAMETERS AND RETURN TYPES
        System.out.println("max = " + max(4, 9));
        System.out.println("isEven = " + isEven(10));
        System.out.println("avg = " + average(1, 2, 3, 4));   // varargs
        System.out.println("minMax = " + Arrays.toString(minMax(new int[]{5, 2, 9, 1})));

        // 2.3 METHOD OVERLOADING (same name, different params)
        System.out.println(multiply(2, 3));
        System.out.println(multiply(2.5, 3));
        System.out.println(multiply(2, 3, 4));
        System.out.println(multiply("ab", 3));

        // 2.4 PASS BY VALUE (Java is ALWAYS pass by value)
        int num = 10;
        changePrimitive(num);
        System.out.println("primitive after: " + num);       // 10 (unchanged)
        int[] arr = {1, 2, 3};
        changeArrayContent(arr);
        System.out.println("array content after: " + Arrays.toString(arr));  // [99,2,3] (object copy of REFERENCE)
        reassignArray(arr);
        System.out.println("array after reassign: " + Arrays.toString(arr)); // unchanged
        StringBuilder sb = new StringBuilder("Hi");
        sb.append("!!");     // modifies same object
        modifySb(sb);
        System.out.println(sb);
        int p = 1, q = 2;
        swapWrong(p, q);
        System.out.println("after failed swap: " + p + "," + q);   // 1,2

        // 2.5 STATIC METHODS
        System.out.println(Topic02_MethodsAndRecursion.square(5)); // via class
        System.out.println(Math.pow(2, 10));                       // built-in static
        Topic02_MethodsAndRecursion obj = new Topic02_MethodsAndRecursion();
        obj.instanceMethod();                                      // needs object
        // Static methods can't use 'this' or instance members directly

        // 2.6 RECURSION
        System.out.println("fact(5) = " + factorial(5));
        System.out.println("fib(10) = " + fibonacci(10));
        System.out.println("fibMemo(40) = " + fibMemo(40, new long[41]));
        System.out.println("sum(100) = " + sumTo(100));
        System.out.println("power(2,10) = " + power(2, 10));
        System.out.println("reverse = " + reverse("recursion"));
        System.out.println("palindrome = " + isPalindrome("madam", 0, 4));
        System.out.println("digitSum(1234) = " + digitSum(1234));
        System.out.println("gcd(48,18) = " + gcd(48, 18));
        System.out.print("countdown: "); countdown(5); System.out.println();
        System.out.print("hanoi(3): "); hanoi(3, 'A', 'C', 'B'); System.out.println();
        System.out.println("binarySearch = " + binarySearch(new int[]{1, 3, 5, 7, 9, 11}, 7, 0, 5));
        permutations("abc", "");
        // StackOverflowError happens if no base case / too deep
    }

    // ---- Basic methods ----
    static void greet() { System.out.println("Hello!"); }              // no params, no return
    static void greetUser(String name) { System.out.println("Hello " + name); }
    static int add(int a, int b) { return a + b; }                      // returns int
    static int max(int a, int b) { return (a > b) ? a : b; }
    static boolean isEven(int n) { return n % 2 == 0; }

    // Varargs: accepts 0..n ints, treated as array
    static double average(int... nums) {
        int sum = 0;
        for (int n : nums) sum += n;
        return (double) sum / nums.length;
    }
    // Returning multiple values via array
    static int[] minMax(int[] a) {
        int min = a[0], max = a[0];
        for (int v : a) { min = Math.min(min, v); max = Math.max(max, v); }
        return new int[]{min, max};
    }

    // ---- Overloading ----
    static int multiply(int a, int b) { return a * b; }
    static double multiply(double a, int b) { return a * b; }
    static int multiply(int a, int b, int c) { return a * b * c; }
    static String multiply(String s, int times) { return s.repeat(times); }
    // NOTE: changing ONLY return type is NOT overloading (compile error)

    // ---- Pass by value ----
    static void changePrimitive(int x) { x = 999; }                   // changes local copy
    static void changeArrayContent(int[] a) { a[0] = 99; }            // same object -> visible
    static void reassignArray(int[] a) { a = new int[]{7, 7, 7}; }    // only local ref changes
    static void modifySb(StringBuilder s) { s.append(" modified"); }
    static void swapWrong(int a, int b) { int t = a; a = b; b = t; }  // no effect outside

    // ---- Static vs instance ----
    static int square(int n) { return n * n; }
    void instanceMethod() { System.out.println("instance method, this=" + this.getClass().getSimpleName()); }

    // ---- Recursion ----
    // Needs: 1) base case  2) recursive call moving toward base case
    static int factorial(int n) {
        if (n <= 1) return 1;                    // base case
        return n * factorial(n - 1);
    }
    static int fibonacci(int n) {                // O(2^n) slow
        if (n <= 1) return n;
        return fibonacci(n - 1) + fibonacci(n - 2);
    }
    static long fibMemo(int n, long[] memo) {    // O(n) with memoization
        if (n <= 1) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }
    static int sumTo(int n) { return n == 0 ? 0 : n + sumTo(n - 1); }
    static int power(int b, int e) {
        if (e == 0) return 1;
        int half = power(b, e / 2);              // fast exponentiation O(log n)
        return (e % 2 == 0) ? half * half : half * half * b;
    }
    static String reverse(String s) {
        if (s.isEmpty()) return s;
        return reverse(s.substring(1)) + s.charAt(0);
    }
    static boolean isPalindrome(String s, int l, int r) {
        if (l >= r) return true;
        return s.charAt(l) == s.charAt(r) && isPalindrome(s, l + 1, r - 1);
    }
    static int digitSum(int n) { return n == 0 ? 0 : n % 10 + digitSum(n / 10); }
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static void countdown(int n) {
        if (n == 0) return;
        System.out.print(n + " ");
        countdown(n - 1);
    }
    static void hanoi(int n, char from, char to, char via) {
        if (n == 0) return;
        hanoi(n - 1, from, via, to);
        System.out.print(from + "->" + to + " ");
        hanoi(n - 1, via, to, from);
    }
    static int binarySearch(int[] a, int key, int lo, int hi) {
        if (lo > hi) return -1;
        int mid = (lo + hi) / 2;
        if (a[mid] == key) return mid;
        return a[mid] < key ? binarySearch(a, key, mid + 1, hi) : binarySearch(a, key, lo, mid - 1);
    }
    // Backtracking example
    static void permutations(String rest, String chosen) {
        if (rest.isEmpty()) { System.out.print(chosen + " "); return; }
        for (int i = 0; i < rest.length(); i++)
            permutations(rest.substring(0, i) + rest.substring(i + 1), chosen + rest.charAt(i));
        if (chosen.isEmpty()) System.out.println();
    }
}
