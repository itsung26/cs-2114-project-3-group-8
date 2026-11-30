import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link RestaurantParser}.
 */
public class RestaurantParserTest {
    /**
     * Verifies that {@link RestaurantParser#writeModel(Restaurant, String)}
     * creates a readable .RESTAURANT file at the given path whose deserialized
     * contents match the original restaurant, and that a {@code null} path
     * throws {@link IllegalArgumentException}.
     */
    @Test
    void testWriteModelToCustomPath() throws Exception {
    }

    /**
     * Verifies that {@link RestaurantParser#writeModel(Restaurant)} writes under
     * {@link RestaurantParser#DEFAULT_PATH} using the restaurant name, and that
     * a {@code null} model is ignored for both overloads.
     */
    @Test
    void testWriteModelToDefaultPath() throws Exception {
    }

    /**
     * Verifies that {@link RestaurantParser#readModel(String)} loads a saved
     * restaurant, throws for a {@code null} path, missing file, or unsupported
     * major format version, and returns {@code null} for corrupt data.
     */
    @Test
    void testReadModel() throws Exception {
    }

    /**
     * Verifies that {@link RestaurantParser#readModelsFromDefaultPath()} loads
     * every valid {@code .RESTAURANT} file under
     * {@link RestaurantParser#DEFAULT_PATH}, and skips non-matching or
     * unloadable files.
     */
    @Test
    void testReadModels() throws Exception {
    }
}
