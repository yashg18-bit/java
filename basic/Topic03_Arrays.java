import java.util.Arrays;
import java.util.Collections;

/**
 * TOPIC 3: ARRAYS
 */
public class Topic03_Arrays {

    public static void main(String[] args) {
        oneD();
        twoD();
        jagged();
        traversalAndManipulation();
        searching();
        sorting();
        utilityClass();
    }

    // 3.1 1D ARRAYS -------------------------------------------------------
    static void oneD() {
        System.out.println("--- 1D ---");
        int[] a = new int[5];                    // default values: 0 (null for objects, false for boolean)
        int[] b = {10, 20, 30, 40, 50};          // initializer
        int[] c = new int[]{1, 2, 3};
        String[] names = new String[3];          // [null, null, null]
        a[0] = 7;
        System.out.println(a[0] + " " + b.length + " " + c[c.length - 1] + " " + names[0]);
        // Index out of range -> ArrayIndexOutOfBoundsException
        // Arrays are objects: b2 = b copies the REFERENCE, not elements
        int[] ref = b;  ref[0] = 999;
        System.out.println(b[0]);                // 999
    }

    // 3.2 2D ARRAYS -------------------------------------------------------
    static void twoD() {
        System.out.println("--- 2D ---");
        int[][] m = new int[3][4];               // 3 rows, 4 cols
        int[][] g = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        System.out.println(g[1][2] + " rows=" + g.length + " cols=" + g[0].length);
        for (int i = 0; i < g.length; i++) {
            for (int j = 0; j < g[i].length; j++) System.out.print(g[i][j] + " ");
            System.out.println();
        }
        for (int[] row : g) System.out.println(Arrays.toString(row));   // for-each
        System.out.println(Arrays.deepToString(g));
        // Transpose
        int[][] t = new int[3][3];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) t[j][i] = g[i][j];
        System.out.println("transpose: " + Arrays.deepToString(t));
        // Diagonal sum
        int d = 0;
        for (int i = 0; i < 3; i++) d += g[i][i];
        System.out.println("diag sum=" + d);
        // Matrix multiplication
        int[][] A = {{1, 2}, {3, 4}}, B = {{5, 6}, {7, 8}}, R = new int[2][2];
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++)
            for (int k = 0; k < 2; k++) R[i][j] += A[i][k] * B[k][j];
        System.out.println("mult: " + Arrays.deepToString(R));
    }

    // 3.3 JAGGED ARRAYS (rows of different length) ------------------------
    static void jagged() {
        System.out.println("--- Jagged ---");
        int[][] j = new int[3][];                // only rows allocated
        j[0] = new int[1]; j[1] = new int[2]; j[2] = new int[3];
        int val = 1;
        for (int[] row : j) for (int i = 0; i < row.length; i++) row[i] = val++;
        System.out.println(Arrays.deepToString(j));
        int[][] tri = {{1}, {1, 1}, {1, 2, 1}, {1, 3, 3, 1}};  // Pascal's triangle
        for (int[] r : tri) System.out.println(Arrays.toString(r));
    }

    // 3.4 TRAVERSAL AND MANIPULATION --------------------------------------
    static void traversalAndManipulation() {
        System.out.println("--- Traversal & Manipulation ---");
        int[] a = {5, 3, 8, 1, 9, 2};
        // Sum, max, min
        int sum = 0, max = a[0], min = a[0];
        for (int v : a) { sum += v; max = Math.max(max, v); min = Math.min(min, v); }
        System.out.println(sum + " " + max + " " + min);
        // Reverse in-place (two pointers)
        int[] r = a.clone();
        for (int i = 0, j = r.length - 1; i < j; i++, j--) { int t = r[i]; r[i] = r[j]; r[j] = t; }
        System.out.println("reversed: " + Arrays.toString(r));
        // Swap two elements
        int t = a[0]; a[0] = a[1]; a[1] = t;
        // Second largest
        int first = Integer.MIN_VALUE, second = Integer.MIN_VALUE;
        for (int v : a) {
            if (v > first) { second = first; first = v; }
            else if (v > second && v != first) second = v;
        }
        System.out.println("second largest=" + second);
        // Rotate left by 1
        int[] rot = a.clone(); int f = rot[0];
        for (int i = 0; i < rot.length - 1; i++) rot[i] = rot[i + 1];
        rot[rot.length - 1] = f;
        System.out.println("rotated: " + Arrays.toString(rot));
        // Insert at index (manual shifting)
        int[] ins = new int[a.length + 1]; int idx = 2, newVal = 100;
        for (int i = 0, k = 0; i < ins.length; i++) ins[i] = (i == idx) ? newVal : a[k++];
        System.out.println("inserted: " + Arrays.toString(ins));
        // Delete at index
        int[] del = new int[a.length - 1];
        for (int i = 0, k = 0; i < a.length; i++) if (i != 2) del[k++] = a[i];
        System.out.println("deleted: " + Arrays.toString(del));
        // Frequency count (values 0..9)
        int[] data = {1, 2, 2, 3, 3, 3}; int[] freq = new int[10];
        for (int v : data) freq[v]++;
        System.out.println("freq of 3: " + freq[3]);
        // Prefix sum
        int[] pre = new int[a.length + 1];
        for (int i = 0; i < a.length; i++) pre[i + 1] = pre[i] + a[i];
        System.out.println("range sum[1..3]=" + (pre[4] - pre[1]));
        // Copying
        int[] copy1 = a.clone(), copy2 = new int[a.length];
        System.arraycopy(a, 0, copy2, 0, a.length);
    }

    // 3.5 SEARCHING -------------------------------------------------------
    static void searching() {
        System.out.println("--- Searching ---");
        int[] a = {2, 4, 6, 8, 10, 12};
        System.out.println("linear: " + linearSearch(a, 8));      // O(n)
        System.out.println("binary: " + binarySearch(a, 10));     // O(log n), SORTED only
    }
    static int linearSearch(int[] a, int key) {
        for (int i = 0; i < a.length; i++) if (a[i] == key) return i;
        return -1;
    }
    static int binarySearch(int[] a, int key) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;                // avoids overflow
            if (a[mid] == key) return mid;
            else if (a[mid] < key) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    // 3.6 SORTING ---------------------------------------------------------
    static void sorting() {
        System.out.println("--- Sorting ---");
        int[] a = {64, 25, 12, 22, 11};
        int[] b = a.clone(); bubble(b); System.out.println("bubble:    " + Arrays.toString(b));
        b = a.clone(); selection(b);    System.out.println("selection: " + Arrays.toString(b));
        b = a.clone(); insertion(b);    System.out.println("insertion: " + Arrays.toString(b));
        b = a.clone(); mergeSort(b, 0, b.length - 1); System.out.println("merge:     " + Arrays.toString(b));
        b = a.clone(); quickSort(b, 0, b.length - 1); System.out.println("quick:     " + Arrays.toString(b));
    }
    static void bubble(int[] a) {                         // O(n^2)
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++)
                if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; swapped = true; }
            if (!swapped) break;
        }
    }
    static void selection(int[] a) {                      // O(n^2)
        for (int i = 0; i < a.length - 1; i++) {
            int m = i;
            for (int j = i + 1; j < a.length; j++) if (a[j] < a[m]) m = j;
            int t = a[i]; a[i] = a[m]; a[m] = t;
        }
    }
    static void insertion(int[] a) {                      // O(n^2), good for nearly sorted
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }
    static void mergeSort(int[] a, int l, int r) {        // O(n log n)
        if (l >= r) return;
        int m = (l + r) / 2;
        mergeSort(a, l, m); mergeSort(a, m + 1, r);
        int[] tmp = new int[r - l + 1]; int i = l, j = m + 1, k = 0;
        while (i <= m && j <= r) tmp[k++] = a[i] <= a[j] ? a[i++] : a[j++];
        while (i <= m) tmp[k++] = a[i++];
        while (j <= r) tmp[k++] = a[j++];
        System.arraycopy(tmp, 0, a, l, tmp.length);
    }
    static void quickSort(int[] a, int lo, int hi) {      // avg O(n log n)
        if (lo >= hi) return;
        int pivot = a[hi], i = lo - 1;
        for (int j = lo; j < hi; j++) if (a[j] < pivot) { i++; int t = a[i]; a[i] = a[j]; a[j] = t; }
        int t = a[i + 1]; a[i + 1] = a[hi]; a[hi] = t;
        quickSort(a, lo, i); quickSort(a, i + 2, hi);
    }

    // 3.7 ARRAYS UTILITY CLASS (java.util.Arrays) -------------------------
    static void utilityClass() {
        System.out.println("--- Arrays utility ---");
        int[] a = {5, 2, 9, 1, 7};
        System.out.println(Arrays.toString(a));                  // print 1D
        Arrays.sort(a);                                          // ascending
        System.out.println("sort: " + Arrays.toString(a));
        Arrays.sort(a, 1, 4);                                    // sort range [1,4)
        System.out.println("binarySearch(7)=" + Arrays.binarySearch(a, 7));  // sorted only

        int[] f = new int[5];
        Arrays.fill(f, -1);                                      // fill all
        Arrays.fill(f, 1, 3, 8);                                 // fill range
        System.out.println("fill: " + Arrays.toString(f));

        int[] bigger = Arrays.copyOf(a, 8);                      // pads with 0
        int[] smaller = Arrays.copyOf(a, 3);                     // truncates
        int[] range = Arrays.copyOfRange(a, 1, 4);               // [1,4)
        System.out.println(Arrays.toString(bigger) + Arrays.toString(smaller) + Arrays.toString(range));

        System.out.println("equals: " + Arrays.equals(new int[]{1, 2}, new int[]{1, 2}));  // true ( == would be false)
        System.out.println("hashCode: " + Arrays.hashCode(new int[]{1, 2}));
        System.out.println("deepToString: " + Arrays.deepToString(new int[][]{{1}, {2, 3}}));
        System.out.println("deepEquals: " + Arrays.deepEquals(new int[][]{{1}}, new int[][]{{1}}));
        System.out.println("asList: " + Arrays.asList(1, 2, 3));
        System.out.println("stream sum: " + Arrays.stream(a).sum());
        System.out.println("mismatch: " + Arrays.mismatch(new int[]{1, 2, 3}, new int[]{1, 9, 3}));

        // Sorting objects / descending needs wrapper type (Integer[])
        Integer[] boxed = {3, 1, 2};
        Arrays.sort(boxed, Collections.reverseOrder());
        System.out.println("desc: " + Arrays.toString(boxed));
        String[] words = {"banana", "kiwi", "apple"};
        Arrays.sort(words);                                      // alphabetical
        System.out.println(Arrays.toString(words));
        Arrays.sort(words, (x, y) -> x.length() - y.length());   // custom comparator
        System.out.println(Arrays.toString(words));
    }
}
