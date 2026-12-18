package practise;
import java.util.List;
import java.util.Set;

record netflixtitle(
    String name,
    String genre,
    int rating,
    boolean alreadyWatched,
    int runtimeInMinutes
) {}


public class StreamApi {
    //Stream API: A feature introduced in Java 8 that allows for functional-style operations on streams of elements, such as filtering, mapping, and reducing.

    public static void main(String[] args) {
        List<netflixtitle> netflixTitles = List.of(
            new netflixtitle("Stranger Things", "Sci-Fi", 9, true, 50),
            new netflixtitle("The Witcher", "Fantasy", 8, false, 60),
            new netflixtitle("Breaking Bad", "Crime", 10, true, 47),
            new netflixtitle("Money Heist", "Thriller", 9, false, 70)
        );
        Set<String> movieNightGeneres = Set.of("Sci-Fi", "Thriller");

        netflixTitles
            .stream()
            //selection pipeline
            .filter(title -> movieNightGeneres.contains(title.genre()))
            .filter(title -> title.rating() >= 8)
            .filter(title -> !title.alreadyWatched())
            .sorted((title1, title2) -> Integer.compare(title2.rating(), title1.rating()))
            .map(title -> title.name() + " (" + title.genre() + ") - Rating: " + title.rating())
            .forEach(title -> System.out.println("Recommended: " + title));
    }
}