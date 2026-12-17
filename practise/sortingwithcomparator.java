
        package practise;

        import java.util.ArrayList;
        import java.util.Comparator;
        import java.util.List;

        record MovieTitle(String name, int year, double rating) {
 //modern java - automatically generates getters, equals, hashCode, and toString methods


        }
        public class sortingwithcomparator {
    
// compartor is used to make custom logics of sorting 
// ans like this is how i need to sort the followwing data
//default sorting order is the natural order of the data type
//comparable  is thenatural default sorting order of the data type
//Comparaotr is the externak rule 

    static  void main (){
        List<MovieTitle> titles = new ArrayList<>();
        titles.add(new MovieTitle("The Shawshank Redemption", 1994, 9.3));
        titles.add(new MovieTitle("The Godfather", 1972, 9.2));
        titles.add(new MovieTitle("The Dark Knight", 2008, 9.0));
        titles.add(new MovieTitle("Pulp Fiction", 1994, 8.9));
        titles.add(new MovieTitle("The Lord of the Rings: The Return of the King", 2003, 8.9));
//sort values based on the rating 
        titles.sort(Comparator.comparingDouble(MovieTitle::rating).reversed());
       System.out.println(titles);

//sort the values based on the realease year 
        titles.sort(Comparator.comparingDouble(MovieTitle::year).reversed()) ;
        System.out.println(titles);     
    }
}
