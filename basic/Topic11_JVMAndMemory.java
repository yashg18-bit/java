import java.lang.management.ManagementFactory;
import java.lang.ref.WeakReference;
import java.util.*;

/**
 * TOPIC 11: JVM AND MEMORY MANAGEMENT
 * Run with flags to observe GC:  java -Xmx64m -Xlog:gc Topic11_JVMAndMemory
 */
public class Topic11_JVMAndMemory {

    public static void main(String[] args) throws Exception {
        jvmArchitecture();
        executionProcess();
        classLoading();
        stackAndHeap();
        garbageCollection();
        gcTypes();
        memoryLeaks();
        jitCompiler();
    }

    // 11.1 JVM ARCHITECTURE ------------------------------------------------
    //   .java --javac--> .class (bytecode) --> [ JVM ]
    //   JVM = ClassLoader Subsystem  +  Runtime Data Areas  +  Execution Engine
    //   Runtime Data Areas:
    //     Method Area / Metaspace : class metadata, static vars, constant pool (shared)
    //     Heap                    : all objects & arrays (shared, GC managed)
    //     Stack (per thread)      : frames with local vars, operand stack
    //     PC Register (per thread): address of current instruction
    //     Native Method Stack     : for native (C/C++) code
    //   Execution Engine: Interpreter + JIT Compiler + Garbage Collector
    //   JNI / Native libs bridge to OS.
    static void jvmArchitecture() {
        System.out.println("--- JVM info ---");
        Runtime rt = Runtime.getRuntime();
        System.out.println("Java " + System.getProperty("java.version") + " | " + System.getProperty("java.vm.name"));
        System.out.println("OS " + System.getProperty("os.name") + " | cores " + rt.availableProcessors());
        System.out.println("maxMemory=" + rt.maxMemory() / 1024 / 1024 + "MB total=" + rt.totalMemory() / 1024 / 1024
                + "MB free=" + rt.freeMemory() / 1024 / 1024 + "MB");
        System.out.println("heap: " + ManagementFactory.getMemoryMXBean().getHeapMemoryUsage());
    }

    // 11.9 JAVA EXECUTION PROCESS ------------------------------------------
    // 1. Write Hello.java  2. javac -> Hello.class (bytecode, platform independent)
    // 3. java Hello: JVM starts -> ClassLoader loads, links (verify, prepare, resolve), initializes
    // 4. main() frame pushed on stack  5. Interpreter runs bytecode; hot code JIT-compiled to native
    // 6. GC reclaims unreachable objects  7. JVM exits when all non-daemon threads finish
    // Inspect bytecode: javap -c -p Topic11_JVMAndMemory
    static void executionProcess() {
        System.out.println("--- Execution process (see comments) ---");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> System.out.println("[shutdown hook] JVM exiting")));
    }

    // 11.2 + 11.3 CLASS LOADING & CLASSLOADER -------------------------------
    // Phases: Loading -> Linking (Verification, Preparation, Resolution) -> Initialization
    // Hierarchy (parent delegation): Bootstrap (java.base, native) -> Platform -> Application (classpath)
    // A loader first asks its PARENT; only loads itself if parent can't (prevents overriding java.lang.String)
    static class Lazy { static { System.out.println("  Lazy class initialized"); } static int X = 5; }
    static void classLoading() throws Exception {
        System.out.println("--- Class loading ---");
        System.out.println("String loader      : " + String.class.getClassLoader());                    // null = Bootstrap
        System.out.println("Platform (java.sql): " + java.sql.Driver.class.getClassLoader());
        ClassLoader app = Topic11_JVMAndMemory.class.getClassLoader();
        System.out.println("App loader         : " + app.getClass().getSimpleName() + " <- parent: " + app.getParent().getName());
        System.out.println("Before touching Lazy...");
        System.out.println("X=" + Lazy.X);                                                              // triggers init (lazy)
        Class<?> c = Class.forName("java.util.ArrayList");                                              // dynamic loading
        Object list = c.getDeclaredConstructor().newInstance();                                         // reflection
        System.out.println(c.getName() + " " + list);
        // Triggers of init: new, static member access, Class.forName, subclass init
        // Custom ClassLoader: extend ClassLoader, override findClass() (plugins, hot reload, app servers)
    }

    // 11.4 STACK AND HEAP ---------------------------------------------------
    static class Obj { int v = 1; }
    static void stackAndHeap() {
        System.out.println("--- Stack & Heap ---");
        // STACK: per thread, stores frames (locals, primitives, REFERENCES). LIFO, fast, auto freed on return.
        //        Overflows -> StackOverflowError (deep recursion). Size: -Xss512k
        // HEAP : shared, stores objects. GC managed. Overflows -> OutOfMemoryError. Size: -Xms -Xmx
        int a = 5;                         // 'a' on stack
        Obj o = new Obj();                 // reference 'o' on stack -> object on heap
        Obj o2 = o;                        // both refs -> same heap object
        o2.v = 99;
        System.out.println(o.v);
        String s1 = "lit";                 // String pool (inside heap)
        String s2 = new String("lit");     // separate heap object
        // Heap layout: Young Gen (Eden + S0 + S1) | Old Gen (tenured) ; Metaspace is native memory
        // Escape analysis: JIT may allocate non-escaping objects on stack / eliminate them
        try { depth(0); } catch (StackOverflowError e) { System.out.println("StackOverflowError reached depth > 1000: " + (maxDepth > 1000)); }
    }
    static int maxDepth = 0;
    static void depth(int n) { maxDepth = n; depth(n + 1); }

    // 11.5 GARBAGE COLLECTION -------------------------------------------------
    // GC frees objects that are UNREACHABLE from GC roots (stack locals, static fields, active threads, JNI).
    // Generational idea: most objects die young.
    //   new -> Eden -> Minor GC -> survivor (S0/S1, age++) -> after threshold promoted to Old Gen -> Major/Full GC
    // Algorithms: Mark -> Sweep -> Compact (or Copying for young gen)
    // Reference types: Strong (normal) | Soft (cleared when memory low, caches) | Weak (cleared next GC) | Phantom
    static void garbageCollection() throws Exception {
        System.out.println("--- Garbage Collection ---");
        Object strong = new Object();
        WeakReference<Object> weak = new WeakReference<>(new Object());
        System.out.println("weak before gc: " + (weak.get() != null));
        System.gc();                                                    // only a REQUEST (hint)
        Thread.sleep(100);
        System.out.println("weak after gc : " + (weak.get() != null));  // usually false
        Object x = new Object();
        x = null;                                                       // now eligible for GC
        // finalize() is deprecated/removed-in-future: use try-with-resources or java.lang.ref.Cleaner
        Runtime rt = Runtime.getRuntime();
        long before = rt.totalMemory() - rt.freeMemory();
        List<byte[]> junk = new ArrayList<>();
        for (int i = 0; i < 50; i++) junk.add(new byte[1_000_000]);
        long during = rt.totalMemory() - rt.freeMemory();
        junk = null; System.gc(); Thread.sleep(100);
        long after = rt.totalMemory() - rt.freeMemory();
        System.out.println("used MB before/during/after: " + before / 1_000_000 + "/" + during / 1_000_000 + "/" + after / 1_000_000);
        ManagementFactory.getGarbageCollectorMXBeans().forEach(gc ->
                System.out.println("collector " + gc.getName() + " runs=" + gc.getCollectionCount()));
    }

    // 11.6 GARBAGE COLLECTOR TYPES ---------------------------------------------
    // Serial   (-XX:+UseSerialGC)    : single thread, small apps / containers
    // Parallel (-XX:+UseParallelGC)  : multi-thread, max THROUGHPUT (Java 8 default)
    // G1       (-XX:+UseG1GC)        : region based, balanced, predictable pauses (DEFAULT since Java 9)
    // ZGC      (-XX:+UseZGC)         : ultra low latency (<1ms pauses), huge heaps, generational in 21+
    // Shenandoah (-XX:+UseShenandoahGC): low pause, concurrent compaction
    // Epsilon  (-XX:+UseEpsilonGC)   : no-op GC (benchmarks)
    // Useful flags: -Xms256m -Xmx1g -Xss1m -Xlog:gc* -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError
    static void gcTypes() {
        System.out.println("--- GC types: this JVM uses ---");
        ManagementFactory.getGarbageCollectorMXBeans().forEach(gc -> System.out.println("  " + gc.getName()));
    }

    // 11.7 MEMORY LEAKS ---------------------------------------------------------
    // Leak = objects no longer needed but still REACHABLE, so GC can't free them -> OutOfMemoryError
    static final List<Object> STATIC_CACHE = new ArrayList<>();              // grows forever = leak
    static class BadKey { int id; BadKey(int i) { id = i; } }                // no equals/hashCode -> duplicates pile up
    static void memoryLeaks() {
        System.out.println("--- Memory leaks ---");
        // Common causes:
        //  1. static collections that only grow          2. unclosed resources (streams, connections)
        //  3. listeners / callbacks never unregistered   4. ThreadLocal not removed in thread pools
        //  5. inner classes holding outer ref            6. keys without equals/hashCode in HashMap
        //  7. unbounded caches (use LRU / WeakHashMap / Caffeine)
        Map<BadKey, String> leaky = new HashMap<>();
        for (int i = 0; i < 3; i++) leaky.put(new BadKey(1), "same logical key");
        System.out.println("leaky map size (expected 1): " + leaky.size());
        // Fix: bounded LRU cache using LinkedHashMap
        Map<Integer, String> lru = new LinkedHashMap<>(16, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<Integer, String> e) { return size() > 2; }
        };
        lru.put(1, "a"); lru.put(2, "b"); lru.get(1); lru.put(3, "c");
        System.out.println("LRU keeps: " + lru.keySet());                    // [1, 3]
        WeakHashMap<Object, String> weakMap = new WeakHashMap<>();           // entry vanishes when key unreferenced
        weakMap.put(new Object(), "temp");
        System.gc();
        System.out.println("weakMap after gc size=" + weakMap.size());
        // Diagnose: jmap -histo <pid> | jcmd <pid> GC.heap_dump | VisualVM | Eclipse MAT | JFR
        // Provoke: while(true) STATIC_CACHE.add(new byte[1_000_000]);  -> java.lang.OutOfMemoryError: Java heap space
    }

    // 11.8 JIT COMPILER -----------------------------------------------------------
    // JVM starts by INTERPRETING bytecode. Methods called often ("hot") are compiled to native code at runtime.
    // Tiered compilation: C1 (quick, light optimizations) -> C2 (slow, heavy optimizations).
    // Optimizations: inlining, loop unrolling, dead-code elimination, escape analysis, branch prediction.
    // Flags: -XX:+PrintCompilation, -Xint (interpreter only), -XX:TieredStopAtLevel=1
    // Why Java "warms up": early iterations are slower. Benchmark with JMH, not a simple loop.
    static void jitCompiler() {
        System.out.println("--- JIT warm-up demo ---");
        for (int round = 1; round <= 4; round++) {
            long t = System.nanoTime();
            long sum = 0;
            for (int i = 0; i < 5_000_000; i++) sum += hot(i);
            System.out.println("round " + round + ": " + (System.nanoTime() - t) / 1000 + " us (sum=" + sum + ")");
        }
    }
    static int hot(int x) { return (x ^ (x >>> 3)) & 7; }
}
