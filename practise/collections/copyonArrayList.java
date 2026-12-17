
import java.util.concurrent.CopyOnWriteArrayList;

public class copyonArrayList {
    public static void main(String[] args) {
        CopyOnWriteArrayList<Integer> cowList = new CopyOnWriteArrayList<>();
        cowList.add(1);
        cowList.add(2);
        cowList.add(3);
        System.out.println("CopyOnWriteArrayList elements: " + cowList);

        // Iterating over the list
        for (Integer num : cowList) {
            System.out.println(num);
        }

        // Modifying the list while iterating
        for (Integer num : cowList) {
            if (num == 2) {
                cowList.remove(num); // This will not throw ConcurrentModificationException
            }
        }
        System.out.println("After removing element 2: " + cowList);
    }
}
