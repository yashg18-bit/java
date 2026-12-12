import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

/**
 * TOPIC 10: MULTITHREADING AND CONCURRENCY
 */
public class Topic10_Multithreading {

    public static void main(String[] args) throws Exception {
        processVsThread();
        threadLifecycle();
        creatingThreads();
        runnableAndCallable();
        threadMethods();
        synchronizationAndRace();
        deadlockDemo();
        locks();
        executorService();
        completableFuture();
        concurrentCollections();
        memoryModel();
    }

    // 10.1 PROCESS vs THREAD ----------------------------------------------
    // Process: independent program with its own memory.
    // Thread : lightweight unit inside a process; threads SHARE heap, have their OWN stack.
    // Concurrency = tasks interleaved | Parallelism = tasks truly simultaneous on multiple cores
    static void processVsThread() {
        System.out.println("--- Process vs Thread ---");
        System.out.println("Main thread: " + Thread.currentThread().getName() + ", cores=" + Runtime.getRuntime().availableProcessors());
    }

    // 10.2 THREAD LIFECYCLE -----------------------------------------------
    // NEW -> RUNNABLE -> (BLOCKED | WAITING | TIMED_WAITING) -> RUNNABLE -> TERMINATED
    static void threadLifecycle() throws Exception {
        System.out.println("--- Lifecycle ---");
        Thread t = new Thread(() -> { try { Thread.sleep(100); } catch (InterruptedException e) { } });
        System.out.println(t.getState());            // NEW
        t.start();
        System.out.println(t.getState());            // RUNNABLE
        Thread.sleep(30);
        System.out.println(t.getState());            // TIMED_WAITING
        t.join();
        System.out.println(t.getState());            // TERMINATED
    }

    // 10.3 CREATING THREADS ----------------------------------------------
    static class MyThread extends Thread {                           // way 1: extend Thread
        public void run() { System.out.println("extends Thread: " + getName()); }
    }
    static class MyTask implements Runnable {                        // way 2: implement Runnable (preferred)
        public void run() { System.out.println("implements Runnable: " + Thread.currentThread().getName()); }
    }
    static void creatingThreads() throws Exception {
        System.out.println("--- Creating Threads ---");
        Thread t1 = new MyThread();
        Thread t2 = new Thread(new MyTask(), "worker-2");
        Thread t3 = new Thread(() -> System.out.println("lambda: " + Thread.currentThread().getName()), "worker-3");
        t1.start(); t1.join(); t2.start(); t2.join(); t3.start(); t3.join();
        // start() creates a NEW thread and calls run(). Calling run() directly runs on the CURRENT thread!
        // Java 21: Thread.ofVirtual().start(() -> ...);  Thread.startVirtualThread(...)  (virtual threads)
        Thread v = Thread.ofVirtual().start(() -> System.out.println("virtual thread, isVirtual=" + Thread.currentThread().isVirtual()));
        v.join();
    }

    // 10.4 RUNNABLE vs CALLABLE ------------------------------------------
    // Runnable: run() void, no checked exception | Callable<V>: call() returns V, may throw
    static void runnableAndCallable() throws Exception {
        System.out.println("--- Runnable & Callable ---");
        Callable<Integer> task = () -> { Thread.sleep(50); return 6 * 7; };
        FutureTask<Integer> ft = new FutureTask<>(task);
        new Thread(ft).start();
        System.out.println("result=" + ft.get());                    // blocks until done
        ExecutorService ex = Executors.newSingleThreadExecutor();
        Future<String> f = ex.submit(() -> "from callable");
        System.out.println(f.get() + " done=" + f.isDone());
        ex.shutdown();
    }

    // 10.5 THREAD METHODS --------------------------------------------------
    static void threadMethods() throws Exception {
        System.out.println("--- Thread methods ---");
        Thread t = new Thread(() -> {
            try { Thread.sleep(5000); }                               // sleep: pause (keeps locks)
            catch (InterruptedException e) { System.out.println("interrupted!"); }
        }, "sleeper");
        t.setPriority(Thread.MAX_PRIORITY);                           // 1..10, only a hint
        t.setDaemon(false);                                           // daemon threads don't block JVM exit
        t.start();
        System.out.println(t.getName() + " alive=" + t.isAlive() + " id>0=" + (t.threadId() > 0));
        t.interrupt();                                                // politely request stop
        t.join();                                                     // wait for it to finish
        Thread.yield();                                               // hint: let others run
        // join(ms), isInterrupted(), Thread.interrupted(), setName(), currentThread()
        // wait()/notify()/notifyAll(): inter-thread communication (inside synchronized)
        producerConsumer();
    }
    static void producerConsumer() throws Exception {
        final LinkedList<Integer> buf = new LinkedList<>();
        final int CAP = 2;
        Thread prod = new Thread(() -> {
            for (int i = 1; i <= 4; i++) {
                synchronized (buf) {
                    while (buf.size() == CAP) try { buf.wait(); } catch (InterruptedException e) { }
                    buf.add(i); System.out.println("produced " + i);
                    buf.notifyAll();
                }
            }
        });
        Thread cons = new Thread(() -> {
            for (int i = 1; i <= 4; i++) {
                synchronized (buf) {
                    while (buf.isEmpty()) try { buf.wait(); } catch (InterruptedException e) { }
                    System.out.println("consumed " + buf.removeFirst());
                    buf.notifyAll();
                }
            }
        });
        prod.start(); cons.start(); prod.join(); cons.join();
    }

    // 10.6 SYNCHRONIZATION + 10.7 RACE CONDITIONS ---------------------------
    static class UnsafeCounter { int c; void inc() { c++; } }                       // c++ is read-modify-write: NOT atomic
    static class SafeCounter {
        private int c;
        synchronized void inc() { c++; }                                            // method lock (on 'this')
        int get() { return c; }
    }
    static class BlockCounter {
        private int c; private final Object lock = new Object();
        void inc() { synchronized (lock) { c++; } }                                 // block lock: smaller critical section
    }
    static class StaticSync { static int c; static synchronized void inc() { c++; } }   // locks on the Class object
    static void synchronizationAndRace() throws Exception {
        System.out.println("--- Synchronization & Race Condition ---");
        UnsafeCounter u = new UnsafeCounter(); SafeCounter s = new SafeCounter(); BlockCounter b = new BlockCounter();
        AtomicInteger atomic = new AtomicInteger(); LongAdder adder = new LongAdder();
        Runnable r = () -> { for (int i = 0; i < 50_000; i++) { u.inc(); s.inc(); b.inc(); atomic.incrementAndGet(); adder.increment(); } };
        Thread[] ts = new Thread[4];
        for (int i = 0; i < ts.length; i++) (ts[i] = new Thread(r)).start();
        for (Thread t : ts) t.join();
        System.out.println("expected 200000 | unsafe=" + u.c + " (race!) | synchronized=" + s.get()
                + " | block=" + b.c + " | atomic=" + atomic.get() + " | adder=" + adder.sum());
        // volatile: visibility only (no atomicity). AtomicX uses CAS (lock-free).
    }

    // 10.8 DEADLOCKS --------------------------------------------------------
    // Thread1 holds A wants B, Thread2 holds B wants A -> both wait forever.
    // Conditions: mutual exclusion, hold & wait, no preemption, circular wait.
    // Fix: always acquire locks in the SAME ORDER, use tryLock with timeout, avoid nested locks.
    static void deadlockDemo() throws Exception {
        System.out.println("--- Deadlock ---");
        Object A = new Object(), B = new Object();
        // BAD (would deadlock):  t1: lock A then B | t2: lock B then A
        // GOOD: same order for both
        Runnable ordered = () -> { synchronized (A) { synchronized (B) { System.out.println(Thread.currentThread().getName() + " got both locks"); } } };
        Thread t1 = new Thread(ordered, "T1"), t2 = new Thread(ordered, "T2");
        t1.start(); t2.start(); t1.join(); t2.join();
        // Related: livelock (threads keep reacting, no progress), starvation (thread never gets CPU)
        // Detect: jstack <pid>, ThreadMXBean.findDeadlockedThreads()
    }

    // 10.9 LOCKS (java.util.concurrent.locks) -----------------------------------
    static void locks() throws Exception {
        System.out.println("--- Locks ---");
        ReentrantLock lock = new ReentrantLock();
        int[] shared = {0};
        Runnable r = () -> {
            for (int i = 0; i < 10_000; i++) { lock.lock(); try { shared[0]++; } finally { lock.unlock(); } }   // ALWAYS unlock in finally
        };
        Thread a = new Thread(r), b = new Thread(r); a.start(); b.start(); a.join(); b.join();
        System.out.println("ReentrantLock count=" + shared[0]);
        if (lock.tryLock(100, TimeUnit.MILLISECONDS)) { try { System.out.println("tryLock acquired"); } finally { lock.unlock(); } }
        // ReadWriteLock: many readers OR one writer
        ReadWriteLock rw = new ReentrantReadWriteLock();
        rw.readLock().lock(); rw.readLock().unlock();
        rw.writeLock().lock(); rw.writeLock().unlock();
        // Condition (await/signal) is the Lock version of wait/notify. StampedLock: optimistic reads.
        // Semaphore, CountDownLatch, CyclicBarrier:
        CountDownLatch latch = new CountDownLatch(3);
        for (int i = 0; i < 3; i++) new Thread(latch::countDown).start();
        latch.await();
        System.out.println("latch released");
        Semaphore sem = new Semaphore(2);                              // max 2 concurrent permits
        sem.acquire(); sem.release();
    }

    // 10.10 EXECUTORSERVICE + 10.11 THREAD POOLS ---------------------------
    static void executorService() throws Exception {
        System.out.println("--- ExecutorService & Thread Pools ---");
        ExecutorService fixed = Executors.newFixedThreadPool(3);       // fixed N threads reused
        // newCachedThreadPool (grows as needed) | newSingleThreadExecutor | newScheduledThreadPool | newVirtualThreadPerTaskExecutor
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 1; i <= 5; i++) { final int n = i; futures.add(fixed.submit(() -> n * n)); }
        int sum = 0; for (Future<Integer> f : futures) sum += f.get();
        System.out.println("sum of squares=" + sum);
        List<Callable<String>> calls = List.of(() -> "a", () -> "b", () -> "c");
        for (Future<String> f : fixed.invokeAll(calls)) System.out.print(f.get() + " ");   // run all, wait for all
        System.out.println("| invokeAny=" + fixed.invokeAny(calls).length());
        fixed.shutdown();                                              // no new tasks, finish queued
        System.out.println("terminated=" + fixed.awaitTermination(2, TimeUnit.SECONDS));
        // shutdownNow(): interrupt running tasks

        ScheduledExecutorService sch = Executors.newScheduledThreadPool(1);
        ScheduledFuture<String> sf = sch.schedule(() -> "scheduled!", 100, TimeUnit.MILLISECONDS);
        System.out.println(sf.get());
        sch.shutdown();

        // Custom pool: core, max, keepAlive, queue, rejection policy
        ThreadPoolExecutor tpe = new ThreadPoolExecutor(2, 4, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(10),
                new ThreadPoolExecutor.CallerRunsPolicy());
        tpe.execute(() -> System.out.println("custom pool task"));
        tpe.shutdown(); tpe.awaitTermination(1, TimeUnit.SECONDS);

        try (var vexec = Executors.newVirtualThreadPerTaskExecutor()) {   // Java 21, auto-closes
            vexec.submit(() -> System.out.println("virtual executor task"));
        }
        // ForkJoinPool: divide & conquer (RecursiveTask), also backs parallel streams
        System.out.println("forkjoin sum=" + ForkJoinPool.commonPool().invoke(new SumTask(1, 1000)));
    }
    static class SumTask extends RecursiveTask<Long> {
        long lo, hi;
        SumTask(long l, long h) { lo = l; hi = h; }
        protected Long compute() {
            if (hi - lo <= 100) { long s = 0; for (long i = lo; i <= hi; i++) s += i; return s; }
            long mid = (lo + hi) / 2;
            SumTask left = new SumTask(lo, mid), right = new SumTask(mid + 1, hi);
            left.fork();
            return right.compute() + left.join();
        }
    }

    // 10.12 COMPLETABLEFUTURE (async pipelines) ----------------------------
    static void completableFuture() throws Exception {
        System.out.println("--- CompletableFuture ---");
        CompletableFuture<Integer> cf = CompletableFuture.supplyAsync(() -> 10)        // run async
                .thenApply(x -> x * 2)                                                  // transform
                .thenCombine(CompletableFuture.supplyAsync(() -> 5), Integer::sum);    // combine two
        System.out.println(cf.get());                                                   // 25
        CompletableFuture.supplyAsync(() -> "data").thenAccept(d -> System.out.println("got " + d)).get();
        CompletableFuture<String> a = CompletableFuture.supplyAsync(() -> "A"), b = CompletableFuture.supplyAsync(() -> "B");
        CompletableFuture.allOf(a, b).join();                                           // wait all (anyOf: first)
        System.out.println(a.join() + b.join());
        CompletableFuture<Integer> failing = CompletableFuture.supplyAsync(() -> { if (true) throw new RuntimeException("oops"); return 1; });
        System.out.println(failing.exceptionally(ex -> -1).get() + " " + failing.handle((v, ex) -> ex != null ? "failed" : "ok").get());
        System.out.println(CompletableFuture.supplyAsync(() -> 3).thenCompose(x -> CompletableFuture.supplyAsync(() -> x + 1)).get());   // flatMap
        // thenApplyAsync / thenRunAsync / orTimeout(1, SECONDS) / completeOnTimeout
    }

    // 10.13 CONCURRENT COLLECTIONS ------------------------------------------
    static void concurrentCollections() throws Exception {
        System.out.println("--- Concurrent Collections ---");
        ConcurrentHashMap<String, Integer> chm = new ConcurrentHashMap<>();
        Runnable r = () -> { for (int i = 0; i < 1000; i++) chm.merge("k", 1, Integer::sum); };   // atomic merge
        Thread a = new Thread(r), b = new Thread(r); a.start(); b.start(); a.join(); b.join();
        System.out.println("ConcurrentHashMap k=" + chm.get("k"));
        CopyOnWriteArrayList<Integer> cow = new CopyOnWriteArrayList<>(List.of(1, 2, 3));
        for (int x : cow) cow.add(x * 10);                              // no ConcurrentModificationException
        System.out.println(cow);
        BlockingQueue<Integer> bq = new LinkedBlockingQueue<>(2);       // put blocks when full, take blocks when empty
        new Thread(() -> { try { for (int i = 1; i <= 3; i++) bq.put(i); } catch (InterruptedException e) { } }).start();
        for (int i = 0; i < 3; i++) System.out.print("took " + bq.take() + " ");
        System.out.println();
        ConcurrentLinkedQueue<Integer> clq = new ConcurrentLinkedQueue<>(List.of(1, 2));
        Set<Integer> set = ConcurrentHashMap.newKeySet();
        // Also: ConcurrentSkipListMap (sorted), PriorityBlockingQueue, ArrayBlockingQueue, DelayQueue
        // Avoid: Hashtable/Vector (coarse lock), Collections.synchronizedXxx (compound ops not atomic)
    }

    // 10.14 JAVA MEMORY MODEL (JMM) ------------------------------------------
    static volatile boolean running = true;
    static void memoryModel() throws Exception {
        System.out.println("--- Java Memory Model ---");
        // Each thread may cache variables in CPU registers/caches -> other threads may not see updates.
        // JMM defines "happens-before" rules guaranteeing visibility & ordering:
        //   - unlock happens-before subsequent lock of same monitor
        //   - write to volatile happens-before subsequent read of it
        //   - Thread.start() happens-before actions in that thread; thread actions happen-before join() returns
        // volatile: visibility + no reordering around it, but NOT atomic (volatile int c; c++ is still unsafe)
        Thread worker = new Thread(() -> { long n = 0; while (running) n++; System.out.println("worker saw stop flag"); });
        worker.start();
        Thread.sleep(50);
        running = false;                                                // without volatile, worker might loop forever
        worker.join();
        // Safe publication: final fields, volatile, synchronized, static initializers, concurrent collections
        // Double-checked locking singleton needs volatile:
        System.out.println(Singleton.get() == Singleton.get());
        // ThreadLocal: per-thread copy of a variable
        ThreadLocal<Integer> tl = ThreadLocal.withInitial(() -> 0);
        tl.set(5);
        Thread t = new Thread(() -> System.out.println("other thread sees " + tl.get()));
        t.start(); t.join();
        System.out.println("main sees " + tl.get());
    }
    static class Singleton {
        private static volatile Singleton inst;
        private Singleton() { }
        static Singleton get() {
            if (inst == null) synchronized (Singleton.class) { if (inst == null) inst = new Singleton(); }
            return inst;
        }
    }
}
