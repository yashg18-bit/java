
public class optionalBigDecimal {
    //Optional: A container object which may or may not contain a non-null value.
    //BigDecimal: A class that provides operations for arithmetic, scale manipulation, rounding, comparison, hashing, and format conversion of decimal numbers.

    static void main() {
        java.util.Optional<java.math.BigDecimal> optionalValue = java.util.Optional.ofNullable(null);
        if (optionalValue.isPresent()) {
            System.out.println("Value is present: " + optionalValue.get());
        } else {
            System.out.println("Value is not present.");
        }
    }
}
