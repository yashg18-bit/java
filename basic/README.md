# basic — Java Revision Notes (code-first)

One file per roadmap topic. Each file has every sub-topic as a section with short comments and runnable examples.

| # | File | Covers |
|---|------|--------|
| 1 | [Topic01_JavaFundamentals](Topic01_JavaFundamentals.java) | JDK/JRE/JVM, variables, types, casting, operators, I/O, conditionals, loops, break/continue, scope |
| 2 | [Topic02_MethodsAndRecursion](Topic02_MethodsAndRecursion.java) | methods, params/returns, overloading, pass-by-value, static, recursion |
| 3 | [Topic03_Arrays](Topic03_Arrays.java) | 1D/2D/jagged, traversal, searching, sorting, `Arrays` utility |
| 4 | [Topic04_Strings](Topic04_Strings.java) | pool, immutability, `==` vs `equals`, methods, StringBuilder/Buffer, Character |
| 5 | [Topic05_OOP](Topic05_OOP.java) | classes, constructors, this/static/final, 4 pillars, interfaces, modifiers, inner classes |
| 6 | [Topic06_ExceptionHandling](Topic06_ExceptionHandling.java) | try/catch/finally, throw/throws, custom, hierarchy, try-with-resources |
| 7 | [Topic07_Collections](Topic07_Collections.java) | List, Set, Map, Queue, Deque, iterators, Comparable/Comparator, HashMap internals |
| 8 | [Topic08_IntermediateJava](Topic08_IntermediateJava.java) | wrappers, generics, enums, lambdas, streams, Optional, date/time, annotations, varargs |
| 9 | [Topic09_FileHandling](Topic09_FileHandling.java) | File, readers/writers, buffered, byte streams, serialization, NIO |
| 10 | [Topic10_Multithreading](Topic10_Multithreading.java) | threads, sync, deadlock, locks, executors, CompletableFuture, JMM |
| 11 | [Topic11_JVMAndMemory](Topic11_JVMAndMemory.java) | JVM architecture, class loading, heap/stack, GC, leaks, JIT |
| 12 | [Topic12_ProfessionalJava](Topic12_ProfessionalJava.java) | clean code, SOLID, patterns, logging, JUnit/Mockito/Maven/Gradle/Git snippets |
| 13 | [Topic13_DatabaseAndBackend](Topic13_DatabaseAndBackend.java) | SQL, JDBC, pooling, sockets, HTTP/REST, JSON, DI/IoC |

## Run
```bash
./run.sh Topic01_JavaFundamentals     # compiles to /tmp/java-out and runs
# or
javac Topic07_Collections.java && java Topic07_Collections
```
Requires JDK 21 (some files use records, switch expressions, virtual threads).
