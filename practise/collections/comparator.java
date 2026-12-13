List<Integors> marks = new ArrayList<>();
marks.add(85);
marks.add(90);
marks.add(75);

List<String> words =  ArrayList.<String>asList("apple", "banana", "cherry");
words,sort(Comparator.naturalOrder()); // sorts the list in natural order

// if we want any custom logic then we use custom logic with comparator 
// use of lamba exp or anonymous class to implement comparator interface
 class CustomComparator implements Comparator<Integer> {
    @Override
    public int compare(Integer a, Integer b) {
        return b - a; // sorts in descending order
    }

    //using lamba expression 
    list.sort((a, b) -> b - a); // sorts in descending order using lambda expression    
    words.sort((a, b) -> a.length() - b.length()); // sorts based on length of the string
    