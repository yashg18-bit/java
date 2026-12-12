import java.util.*;

/**
 * TOPIC 7: JAVA COLLECTIONS FRAMEWORK
 *
 * Iterable
 *  └─ Collection
 *      ├─ List  (ordered, duplicates)  : ArrayList, LinkedList, Vector, Stack
 *      ├─ Set   (unique)               : HashSet, LinkedHashSet, TreeSet
 *      └─ Queue (FIFO)                 : PriorityQueue, ArrayDeque(Deque), LinkedList
 * Map (key->value, NOT a Collection)   : HashMap, LinkedHashMap, TreeMap, Hashtable
 */
public class Topic07_Collections {

    public static void main(String[] args) {
        listAndArrayList();
        linkedListDemo();
        setDemo();
        mapDemo();
        queueDemo();
        dequeDemo();
        stackDemo();
        iterators();
        comparableComparator();
        hashMapInternals();
        utilityMethods();
    }

    // 7.2 / 7.3 LIST + ARRAYLIST (dynamic array, fast get O(1), slow middle insert O(n)) ----
    static void listAndArrayList() {
        System.out.println("--- ArrayList ---");
        List<Integer> list = new ArrayList<>();
        list.add(10); list.add(20); list.add(30); list.add(1, 15);   // add at index
        System.out.println(list + " size=" + list.size());
        System.out.println(list.get(2) + " " + list.indexOf(30) + " " + list.contains(20));
        list.set(0, 5);
        list.remove(Integer.valueOf(20));            // remove by VALUE
        list.remove(0);                              // remove by INDEX
        System.out.println(list);
        list.addAll(Arrays.asList(7, 3, 9));
        Collections.sort(list);
        System.out.println(list + " sub=" + list.subList(1, 3));
        for (int x : list) System.out.print(x + " ");
        System.out.println();
        list.forEach(x -> System.out.print(x * 2 + " "));
        System.out.println();
        list.removeIf(x -> x > 10);
        System.out.println(list + " empty=" + list.isEmpty());
        List<String> fixed = List.of("a", "b");      // immutable
        Integer[] arr = list.toArray(new Integer[0]);
        list.clear();
    }

    // 7.4 LINKEDLIST (doubly linked: fast add/remove at ends, slow get) ----
    static void linkedListDemo() {
        System.out.println("--- LinkedList ---");
        LinkedList<String> ll = new LinkedList<>();
        ll.add("B"); ll.addFirst("A"); ll.addLast("C");
        System.out.println(ll + " first=" + ll.getFirst() + " last=" + ll.getLast());
        ll.removeFirst(); ll.removeLast();
        System.out.println(ll);
        // implements both List and Deque
    }

    // 7.5-7.8 SET: HASHSET (unordered, O(1)), LINKEDHASHSET (insertion order), TREESET (sorted, O(log n)) ----
    static void setDemo() {
        System.out.println("--- Sets ---");
        Set<Integer> hs = new HashSet<>(Arrays.asList(5, 1, 3, 1, 5));
        System.out.println("HashSet: " + hs + " add dup=" + hs.add(3));     // false
        Set<String> lhs = new LinkedHashSet<>(List.of("z", "a", "m"));
        System.out.println("LinkedHashSet: " + lhs);
        TreeSet<Integer> ts = new TreeSet<>(List.of(50, 10, 40, 20, 30));
        System.out.println("TreeSet: " + ts);
        System.out.println(ts.first() + " " + ts.last() + " floor(35)=" + ts.floor(35) + " ceiling(35)=" + ts.ceiling(35)
                + " lower(20)=" + ts.lower(20) + " higher(20)=" + ts.higher(20));
        System.out.println(ts.headSet(30) + " " + ts.tailSet(30) + " " + ts.subSet(20, 40) + " " + ts.descendingSet());
        // Set operations
        Set<Integer> a = new HashSet<>(List.of(1, 2, 3, 4)), b = new HashSet<>(List.of(3, 4, 5));
        Set<Integer> union = new HashSet<>(a); union.addAll(b);
        Set<Integer> inter = new HashSet<>(a); inter.retainAll(b);
        Set<Integer> diff = new HashSet<>(a); diff.removeAll(b);
        System.out.println(union + " " + inter + " " + diff);
        // Remove duplicates from list
        System.out.println(new ArrayList<>(new LinkedHashSet<>(List.of(1, 2, 2, 3, 1))));
    }

    // 7.9-7.12 MAP: HASHMAP, LINKEDHASHMAP, TREEMAP ---------------------
    static void mapDemo() {
        System.out.println("--- Maps ---");
        Map<String, Integer> map = new HashMap<>();
        map.put("apple", 3); map.put("banana", 5); map.put("cherry", 7);
        map.put("apple", 10);                                  // overwrite
        System.out.println(map + " " + map.get("banana") + " " + map.get("zzz"));
        System.out.println(map.getOrDefault("zzz", 0) + " " + map.containsKey("apple") + " " + map.containsValue(7));
        map.putIfAbsent("date", 1);
        map.remove("date");
        // Traversal
        for (String k : map.keySet()) System.out.print(k + " ");
        for (int v : map.values()) System.out.print(v + " ");
        System.out.println();
        for (Map.Entry<String, Integer> e : map.entrySet()) System.out.print(e.getKey() + "=" + e.getValue() + " ");
        System.out.println();
        map.forEach((k, v) -> System.out.print(k + ":" + v + " "));
        System.out.println();
        // Frequency counting (very common!)
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : "mississippi".toCharArray()) freq.put(c, freq.getOrDefault(c, 0) + 1);
        System.out.println(freq);
        Map<Character, Integer> f2 = new HashMap<>();
        for (char c : "banana".toCharArray()) f2.merge(c, 1, Integer::sum);
        System.out.println(f2);
        // compute / computeIfAbsent (grouping)
        Map<Integer, List<String>> byLen = new HashMap<>();
        for (String w : List.of("hi", "yo", "hey", "java")) byLen.computeIfAbsent(w.length(), k -> new ArrayList<>()).add(w);
        System.out.println(byLen);
        // LinkedHashMap: insertion order
        Map<String, Integer> lhm = new LinkedHashMap<>();
        lhm.put("z", 1); lhm.put("a", 2);
        System.out.println("LinkedHashMap: " + lhm);
        // TreeMap: sorted by key
        TreeMap<Integer, String> tm = new TreeMap<>(Map.of(3, "c", 1, "a", 2, "b"));
        System.out.println("TreeMap: " + tm + " first=" + tm.firstKey() + " last=" + tm.lastEntry()
                + " floorKey(5)=" + tm.floorKey(5) + " ceilingKey(0)=" + tm.ceilingKey(0) + " head=" + tm.headMap(3));
        // Sort map by value
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(map.entrySet());
        entries.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        System.out.println(entries);
        // HashMap allows 1 null key; Hashtable/TreeMap don't
    }

    // 7.13-7.14 QUEUE, PRIORITYQUEUE ------------------------------------
    static void queueDemo() {
        System.out.println("--- Queue ---");
        Queue<Integer> q = new LinkedList<>();
        q.offer(1); q.offer(2); q.offer(3);                    // add (false on fail) vs add (exception)
        System.out.println(q.peek() + " " + q.poll() + " " + q);   // peek=look, poll=remove head
        // PriorityQueue: min-heap by default, poll() gives smallest. O(log n) add/poll
        PriorityQueue<Integer> minHeap = new PriorityQueue<>(List.of(5, 1, 8, 3));
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        maxHeap.addAll(List.of(5, 1, 8, 3));
        System.out.println(minHeap.poll() + " " + maxHeap.poll());
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> x[1] - y[1]);   // custom: by 2nd element
        pq.add(new int[]{1, 9}); pq.add(new int[]{2, 3});
        System.out.println(pq.poll()[0]);
        // Top-K pattern: keep min-heap of size k
        PriorityQueue<Integer> topK = new PriorityQueue<>();
        for (int v : new int[]{4, 9, 2, 7, 5}) { topK.add(v); if (topK.size() > 3) topK.poll(); }
        System.out.println("top3: " + topK);
    }

    // 7.15 DEQUE (double-ended) -----------------------------------------
    static void dequeDemo() {
        System.out.println("--- Deque ---");
        Deque<Integer> dq = new ArrayDeque<>();                // faster than LinkedList, no nulls
        dq.addFirst(2); dq.addFirst(1); dq.addLast(3);
        System.out.println(dq + " " + dq.peekFirst() + " " + dq.peekLast());
        dq.pollFirst(); dq.pollLast();
        System.out.println(dq);
        // As STACK: push/pop/peek (preferred over Stack class)
        Deque<Integer> st = new ArrayDeque<>();
        st.push(1); st.push(2);
        System.out.println(st.pop() + " " + st.peek());
        // Sliding window maximum uses monotonic deque
    }

    // 7.16 STACK (legacy, LIFO) -----------------------------------------
    static void stackDemo() {
        System.out.println("--- Stack ---");
        Stack<Character> s = new Stack<>();
        s.push('a'); s.push('b');
        System.out.println(s.peek() + " " + s.pop() + " " + s.empty() + " " + s.search('a'));
        // Balanced parentheses
        System.out.println(balanced("{[()]}") + " " + balanced("{[(])}"));
    }
    static boolean balanced(String str) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : str.toCharArray()) {
            if ("({[".indexOf(c) >= 0) st.push(c);
            else {
                if (st.isEmpty()) return false;
                char o = st.pop();
                if ((c == ')' && o != '(') || (c == ']' && o != '[') || (c == '}' && o != '{')) return false;
            }
        }
        return st.isEmpty();
    }

    // 7.17 ITERATOR AND LISTITERATOR ------------------------------------
    static void iterators() {
        System.out.println("--- Iterators ---");
        List<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        Iterator<Integer> it = list.iterator();
        while (it.hasNext()) if (it.next() % 2 == 0) it.remove();     // SAFE removal during loop
        System.out.println(list);
        // for (int x : list) list.remove(x);       // ConcurrentModificationException!
        ListIterator<Integer> li = list.listIterator();                 // bidirectional, can add/set
        while (li.hasNext()) { int v = li.next(); li.set(v * 10); if (v == 3) li.add(99); }
        while (li.hasPrevious()) System.out.print(li.previous() + " ");
        System.out.println();
        // fail-fast (ArrayList/HashMap) vs fail-safe (CopyOnWriteArrayList, ConcurrentHashMap)
    }

    // 7.18 COMPARABLE vs COMPARATOR -------------------------------------
    static class Person implements Comparable<Person> {
        String name; int age;
        Person(String n, int a) { name = n; age = a; }
        @Override public int compareTo(Person o) { return Integer.compare(age, o.age); }   // natural order
        public String toString() { return name + "(" + age + ")"; }
    }
    static void comparableComparator() {
        System.out.println("--- Comparable / Comparator ---");
        List<Person> ps = new ArrayList<>(List.of(new Person("Yash", 21), new Person("Amit", 25), new Person("Zoya", 19)));
        Collections.sort(ps);                                            // uses compareTo (age)
        System.out.println(ps);
        ps.sort(Comparator.comparing(p -> p.name));                      // by name
        System.out.println(ps);
        ps.sort(Comparator.comparingInt((Person p) -> p.age).reversed()); // age desc
        System.out.println(ps);
        ps.sort(Comparator.comparing((Person p) -> p.name.length()).thenComparing(p -> p.name));  // chained
        System.out.println(ps);
        TreeSet<Person> sorted = new TreeSet<>(Comparator.comparing(p -> p.name));
        sorted.addAll(ps);
        System.out.println(sorted);
        // Comparable = ONE natural order inside class | Comparator = many external orders
    }

    // 7.19 INTERNAL WORKING OF HASHMAP & HASHSET ------------------------
    static void hashMapInternals() {
        System.out.println("--- HashMap internals (demo of concepts) ---");
        /*
         * HashMap = array of buckets (Node<K,V>[] table), default capacity 16, load factor 0.75.
         * put(k,v):
         *   1. hash = k.hashCode() ^ (hash >>> 16)           (spreads bits)
         *   2. index = hash & (capacity - 1)                  (which bucket)
         *   3. empty bucket -> store Node
         *      collision    -> walk chain: equals() true => replace value, else append
         *   4. chain length >= 8 and capacity >= 64 -> bucket becomes Red-Black Tree (O(log n))
         *   5. size > capacity * 0.75 -> resize (double capacity) and rehash
         * get(k): same hash/index, then equals() along the chain. Average O(1).
         * Contract: equal objects MUST have equal hashCodes. Override both together.
         * HashSet = HashMap internally: element is the key, dummy constant object is the value.
         * Keys should be immutable (changing a key breaks lookup).
         */
        Map<Key, String> m = new HashMap<>();
        m.put(new Key(1), "one");
        System.out.println(m.get(new Key(1)));                           // works because equals+hashCode
        Map<BadKey, String> bad = new HashMap<>();
        bad.put(new BadKey(1), "one");
        System.out.println(bad.get(new BadKey(1)));                      // null: no equals/hashCode
        System.out.println("hash of 'a'=" + "a".hashCode() + ", index in 16 buckets=" + (("a".hashCode() ^ ("a".hashCode() >>> 16)) & 15));
    }
    static class Key {
        int id; Key(int id) { this.id = id; }
        @Override public boolean equals(Object o) { return o instanceof Key k && k.id == id; }
        @Override public int hashCode() { return Integer.hashCode(id); }
    }
    static class BadKey { int id; BadKey(int id) { this.id = id; } }

    // COLLECTIONS UTILITY CLASS -----------------------------------------
    static void utilityMethods() {
        System.out.println("--- Collections utility ---");
        List<Integer> l = new ArrayList<>(List.of(4, 2, 9, 1));
        Collections.sort(l); System.out.println(l);
        Collections.reverse(l); System.out.println(l);
        Collections.shuffle(l);
        System.out.println(Collections.max(l) + " " + Collections.min(l) + " " + Collections.frequency(l, 9));
        Collections.swap(l, 0, 1);
        Collections.sort(l);
        System.out.println(Collections.binarySearch(l, 4));
        List<Integer> ro = Collections.unmodifiableList(l);
        List<Integer> sync = Collections.synchronizedList(new ArrayList<>());
        System.out.println(Collections.nCopies(3, "x") + " " + Collections.emptyList());
        // Complexity cheat-sheet:
        // ArrayList get O(1) add O(1)* insert O(n) | LinkedList get O(n) addFirst O(1)
        // HashSet/HashMap O(1) | TreeSet/TreeMap O(log n) | PriorityQueue add/poll O(log n)
    }
}
