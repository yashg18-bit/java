/**
 * TOPIC 4: STRINGS
 */
public class Topic04_Strings {

    public static void main(String[] args) {
        creation();
        immutabilityAndPool();
        comparison();
        commonMethods();
        traversalAndManipulation();
        stringBuilderDemo();
        stringBufferDemo();
        characterClass();
    }

    // 4.1 STRING CREATION -------------------------------------------------
    static void creation() {
        System.out.println("--- Creation ---");
        String s1 = "Hello";                          // literal -> String Pool
        String s2 = new String("Hello");              // new object in heap
        char[] chars = {'J', 'a', 'v', 'a'};
        String s3 = new String(chars);                // from char[]
        String s4 = String.valueOf(123);              // from other types
        String s5 = "a" + 1 + 2;                      // "a12"  (concat)
        String s6 = 1 + 2 + "a";                      // "3a"   (left to right)
        String text = """
                Text block (Java 15+)
                  multi-line, keeps indentation
                """;
        System.out.println(s1 + s2 + s3 + s4 + s5 + s6);
        System.out.print(text);
    }

    // 4.2 + 4.3 IMMUTABILITY AND STRING POOL ------------------------------
    static void immutabilityAndPool() {
        System.out.println("--- Immutability & Pool ---");
        // Immutable: once created, content cannot change. Methods return NEW strings.
        String s = "java";
        s.toUpperCase();                              // result discarded!
        System.out.println(s);                        // java
        s = s.toUpperCase();                          // reassign reference to new String
        System.out.println(s);                        // JAVA
        // String Pool: JVM stores literals in a shared pool (inside heap) and reuses them
        String a = "pool", b = "pool";
        String c = new String("pool");
        System.out.println(a == b);                   // true  (same pooled object)
        System.out.println(a == c);                   // false (c is separate heap object)
        System.out.println(a == c.intern());          // true  (intern() returns pooled ref)
        String d = "po" + "ol";                       // compile-time constant -> pooled
        System.out.println(a == d);                   // true
        String e = "po"; String f = e + "ol";         // runtime concat -> new object
        System.out.println(a == f);                   // false
        // Why immutable? security, thread-safety, hashCode caching, pool sharing
    }

    // 4.4 COMPARISON (== vs equals) ---------------------------------------
    static void comparison() {
        System.out.println("--- Comparison ---");
        String a = "hello", b = new String("hello"), c = "HELLO";
        System.out.println(a == b);                   // false: compares references
        System.out.println(a.equals(b));              // true : compares content
        System.out.println(a.equals(c));              // false
        System.out.println(a.equalsIgnoreCase(c));    // true
        System.out.println("apple".compareTo("banana"));   // negative (a < b)
        System.out.println("b".compareTo("a"));            // positive
        System.out.println("a".compareTo("a"));            // 0
        System.out.println("Apple".compareToIgnoreCase("apple"));
        // Null-safe: put literal first
        String n = null;
        System.out.println("x".equals(n));            // false (n.equals("x") would NPE)
    }

    // 4.5 COMMON STRING METHODS -------------------------------------------
    static void commonMethods() {
        System.out.println("--- Common Methods ---");
        String s = "  Hello, Java World  ";
        System.out.println(s.length());
        System.out.println(s.trim() + "|" + s.strip() + "|");
        String t = s.trim();
        System.out.println(t.charAt(0));
        System.out.println(t.toUpperCase() + " " + t.toLowerCase());
        System.out.println(t.substring(7));                    // from index
        System.out.println(t.substring(0, 5));                 // [0,5)
        System.out.println(t.indexOf("Java") + " " + t.indexOf('z') + " " + t.lastIndexOf('o'));
        System.out.println(t.indexOf('o', 5));                 // search from index
        System.out.println(t.contains("Java") + " " + t.startsWith("Hello") + " " + t.endsWith("d"));
        System.out.println(t.replace('l', 'L') + " " + t.replace("Java", "Python"));
        System.out.println("a1b2c3".replaceAll("[0-9]", "#")); // regex
        System.out.println("a1b2c3".replaceFirst("[0-9]", "#"));
        System.out.println("".isEmpty() + " " + "   ".isBlank());
        String[] parts = "a,b,,c".split(",");                 // ["a","b","","c"]
        System.out.println(parts.length + " " + String.join("-", parts));
        System.out.println(String.join("|", "x", "y", "z"));
        System.out.println("ab".repeat(3));
        System.out.println("hello".concat(" there"));
        System.out.println(String.valueOf(3.5) + String.valueOf(true));
        char[] arr = "hello".toCharArray();
        System.out.println(arr.length);
        System.out.println("Hello".hashCode());
        System.out.println("a-b-c".chars().filter(ch -> ch == '-').count());
        System.out.println("line1\nline2".lines().count());
        System.out.println(String.format("%s is %d years", "Yash", 21));
        System.out.println("Hi".matches("[A-Z][a-z]+"));       // regex match
        // Escape sequences: \n \t \" \\ \'
        System.out.println("Tab\there \"quoted\" back\\slash");
    }

    // 4.6 TRAVERSAL AND MANIPULATION --------------------------------------
    static void traversalAndManipulation() {
        System.out.println("--- Traversal & Manipulation ---");
        String s = "programming";
        // traverse by index
        for (int i = 0; i < s.length(); i++) System.out.print(s.charAt(i) + " ");
        System.out.println();
        for (char c : s.toCharArray()) System.out.print(c);
        System.out.println();
        // count vowels
        int v = 0;
        for (char c : s.toCharArray()) if ("aeiou".indexOf(c) != -1) v++;
        System.out.println("vowels=" + v);
        // reverse
        System.out.println(new StringBuilder(s).reverse());
        // palindrome check
        String p = "racecar"; boolean pal = true;
        for (int i = 0, j = p.length() - 1; i < j; i++, j--) if (p.charAt(i) != p.charAt(j)) { pal = false; break; }
        System.out.println("palindrome=" + pal);
        // character frequency
        int[] freq = new int[26];
        for (char c : s.toCharArray()) freq[c - 'a']++;
        for (int i = 0; i < 26; i++) if (freq[i] > 1) System.out.print((char) ('a' + i) + "=" + freq[i] + " ");
        System.out.println();
        // anagram check
        char[] x = "listen".toCharArray(), y = "silent".toCharArray();
        java.util.Arrays.sort(x); java.util.Arrays.sort(y);
        System.out.println("anagram=" + java.util.Arrays.equals(x, y));
        // reverse words
        String[] w = "I love Java".split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = w.length - 1; i >= 0; i--) sb.append(w[i]).append(i > 0 ? " " : "");
        System.out.println(sb);
        // remove duplicates (keeps order)
        StringBuilder uniq = new StringBuilder();
        for (char c : s.toCharArray()) if (uniq.indexOf(String.valueOf(c)) == -1) uniq.append(c);
        System.out.println(uniq);
        // toggle case
        StringBuilder tg = new StringBuilder();
        for (char c : "HeLLo".toCharArray())
            tg.append(Character.isUpperCase(c) ? Character.toLowerCase(c) : Character.toUpperCase(c));
        System.out.println(tg);
        // string compression: aaabb -> a3b2
        String in = "aaabbc"; StringBuilder comp = new StringBuilder();
        for (int i = 0; i < in.length(); ) {
            int j = i;
            while (j < in.length() && in.charAt(j) == in.charAt(i)) j++;
            comp.append(in.charAt(i)).append(j - i);
            i = j;
        }
        System.out.println(comp);
    }

    // 4.7 STRINGBUILDER (mutable, NOT thread-safe, fast) ------------------
    static void stringBuilderDemo() {
        System.out.println("--- StringBuilder ---");
        StringBuilder sb = new StringBuilder("Hello");
        sb.append(" World").append('!').append(2026);   // chaining
        sb.insert(0, ">> ");
        sb.replace(3, 8, "HELLO");
        sb.deleteCharAt(sb.length() - 1);
        sb.delete(0, 3);
        sb.setCharAt(0, 'J');
        System.out.println(sb + " len=" + sb.length() + " cap=" + sb.capacity());
        sb.reverse();
        System.out.println(sb + " idx=" + sb.indexOf("o"));
        sb.setLength(0);                               // clear
        // Why? Concatenating in loop with + creates many objects: O(n^2)
        long t = System.nanoTime();
        StringBuilder big = new StringBuilder();
        for (int i = 0; i < 10000; i++) big.append(i);
        System.out.println("built length " + big.length() + " in " + (System.nanoTime() - t) / 1000 + "us");
        String result = big.toString();                // convert back
    }

    // 4.8 STRINGBUFFER (mutable, THREAD-SAFE / synchronized, slower) ------
    static void stringBufferDemo() {
        System.out.println("--- StringBuffer ---");
        StringBuffer sbf = new StringBuffer("Java");
        sbf.append(" Rocks").insert(0, "I love ").reverse().reverse();
        System.out.println(sbf);
        // Same API as StringBuilder. Use StringBuffer only when multiple threads share it.
        // Summary: String=immutable | StringBuilder=mutable+fast | StringBuffer=mutable+synchronized
    }

    // 4.9 CHARACTER CLASS -------------------------------------------------
    static void characterClass() {
        System.out.println("--- Character ---");
        char c = 'a';
        System.out.println(Character.isLetter(c) + " " + Character.isDigit('5') + " " + Character.isLetterOrDigit('_'));
        System.out.println(Character.isUpperCase('A') + " " + Character.isLowerCase('A') + " " + Character.isWhitespace(' '));
        System.out.println(Character.toUpperCase(c) + " " + Character.toLowerCase('Z'));
        System.out.println(Character.getNumericValue('7') + " " + ('7' - '0'));   // char digit -> int
        System.out.println((char) ('a' + 2) + " " + (int) 'A');                   // ASCII math
        System.out.println(Character.toString(c) + Character.valueOf('x'));
        System.out.println(Character.MAX_VALUE + 0);
        System.out.println(Character.compare('a', 'b'));
        System.out.println(Character.isAlphabetic('k'));
        // Caesar cipher using ASCII
        StringBuilder enc = new StringBuilder();
        for (char ch : "abc xyz".toCharArray())
            enc.append(Character.isLetter(ch) ? (char) ((ch - 'a' + 3) % 26 + 'a') : ch);
        System.out.println(enc);
    }
}
