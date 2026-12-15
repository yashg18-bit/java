import java.util.HashMap;
public class Map {
    
    HashMap<Integer, String> map = new HashMap<>();

    map.put(1, "One");
    map.put(2, "Two");
    map.put(3, "Three");
    System.out.println("Map elements: " + map);     

    String Student = map.get(2); // retrieves the value associated with key 2
    system.out.println(student); // prints "Two"
    String s = map.get(69);
    system.out.println(s); // prints "null" since key 69 does not exist in the map
    system.out.println(map.containsKey(1)); // returns true since key 1 exists in the map
    system.out.println(map.size()); // returns the number of key-value pairs in the map

    Set<Integer> keys = map.keySet(); // returns a set of all keys in the map
    for (Integer key : keys) {
        System.out.println("Key: " + key + ", Value: " + map.get(key
)); // prints each key-value pair in the map
    }
    System.out.println(map.entrySet()); // returns a set of all key-value pairs in the map
    for (Map.Entry<Integer, String> entry : map.entrySet()) {
        System.out.println("Key: " + entry.getKey() + ", Value: " + entry.getValue()); // prints each key-value pair in the map
    }
 
}
