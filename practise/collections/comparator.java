import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

class comparator {
    public static void main(String[] args) {
        List<Integer> marks = new ArrayList<>();
        marks.add(85);
        marks.add(90);
        marks.add(75);

        List<String> words = new ArrayList<>(Arrays.asList("apple", "banana", "cherry"));
        words.sort(Comparator.naturalOrder()); // sorts the list in natural order

        // Use a custom comparator to sort marks in descending order.
        marks.sort(new CustomComparator());

        // Lambda expressions can also define custom sorting logic.
        marks.sort((a, b) -> Integer.compare(b, a));
        words.sort(Comparator.comparingInt(String::length)); // sorts by string length
    }

    static class CustomComparator implements Comparator<Integer> {
        @Override
        public int compare(Integer a, Integer b) {
            return Integer.compare(b, a); // sorts in descending order
        }
    }
    