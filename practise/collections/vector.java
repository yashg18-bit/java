import java.util.Vector;

public class vector {
    public static void main(String[] args) {
        Vector<Integer> vector = new Vector<>();
        vector.add(10);
        vector.add(20);
        vector.add(30);
        System.out.println("Vector elements: " + vector);   
        vector.remove(1); // removes the element at index 1
        System.out.println("After removing element at index 
        1: " + vector);
        vector.capacity()                   
; // returns the current capacity of the vecto
// capacity incerease option is also there in vector class
        vector.ensureCapacity(15); // ensures that the vector has at least the specified capacity
        System.out.println("Current capacity: " + vector.capacity());
        vector.trimToSize(); // trims the capacity of the vector to be the list's current size
        System.out.println("Capacity after trimToSize: " + vector.capacity());
        
    }
}
