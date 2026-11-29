import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for {@link RestaurantParser}.
 */
public class RestaurantParserTest {
    @TempDir
    File tempDir;

    /**
     * Verifies that {@link RestaurantParser#writeModel(Restaurant, String)}
     * creates a readable .RESTAURANT file at the given path whose deserialized
     * contents match the original restaurant, and that a {@code null} path
     * throws {@link IllegalArgumentException}.
     */
    @Test
    void testWriteModelToCustomPath() throws Exception {
        Restaurant restaurant = new Restaurant("CustomPathCafe", 3);
        restaurant.addPartyToWaitlist(new Party("Smith", 4));
        restaurant.addPartyToWaitlist(new Party("Jones", 2));

        File outFile = new File(tempDir, "CustomPathCafe.RESTAURANT");
        RestaurantParser.writeModel(restaurant, outFile.getAbsolutePath());

        assertTrue(outFile.exists());
        assertTrue(outFile.length() > 0);

        Restaurant loaded = RestaurantParser.readModel(outFile.getAbsolutePath());
        assertRestaurantEquals(restaurant, loaded);

        assertThrows(IllegalArgumentException.class,
                () -> RestaurantParser.writeModel(restaurant, null));
    }

    /**
     * Verifies that {@link RestaurantParser#writeModel(Restaurant)} writes under
     * {@link RestaurantParser#DEFAULT_PATH} using the restaurant name, and that
     * a {@code null} model is ignored for both overloads.
     */
    @Test
    void testWriteModelToDefaultPath() throws Exception {
        String uniqueName = "DefaultPathCafe-" + System.nanoTime();
        Restaurant restaurant = new Restaurant(uniqueName, 2);
        restaurant.addPartyToWaitlist(new Party("Lee", 3));

        File outFile = new File(
                RestaurantParser.DEFAULT_PATH,
                uniqueName + ".RESTAURANT");

        try {
            RestaurantParser.writeModel(restaurant);

            assertTrue(outFile.exists());
            assertTrue(outFile.length() > 0);

            Restaurant loaded = RestaurantParser.readModel(outFile.getAbsolutePath());
            assertRestaurantEquals(restaurant, loaded);

            long lengthBefore = outFile.length();
            RestaurantParser.writeModel(null);
            RestaurantParser.writeModel(null, outFile.getAbsolutePath());
            assertEquals(lengthBefore, outFile.length());
        } finally {
            deleteIfExists(outFile);
        }
    }

    /**
     * Verifies that {@link RestaurantParser#readModel(String)} loads a saved
     * restaurant, throws for a {@code null} or missing path, and returns
     * {@code null} for corrupt data or an unsupported major format version.
     */
    @Test
    void testReadModel() throws Exception {
        Restaurant restaurant = new Restaurant("ReadModelCafe", 2);
        restaurant.addPartyToWaitlist(new Party("Smith", 4));

        File outFile = new File(tempDir, "ReadModelCafe.RESTAURANT");
        RestaurantParser.writeModel(restaurant, outFile.getAbsolutePath());

        Restaurant loaded = RestaurantParser.readModel(outFile.getAbsolutePath());
        assertRestaurantEquals(restaurant, loaded);

        assertThrows(IllegalArgumentException.class, () -> RestaurantParser.readModel(null));
        assertThrows(FileNotFoundException.class,
                () -> RestaurantParser.readModel(new File(tempDir, "missing.RESTAURANT").getAbsolutePath()));

        File corruptFile = new File(tempDir, "corrupt.RESTAURANT");
        try (FileOutputStream out = new FileOutputStream(corruptFile)) {
            out.write(new byte[] { 1, 2, 3, 4 });
        }
        assertNull(RestaurantParser.readModel(corruptFile.getAbsolutePath()));

        File badVersionFile = new File(tempDir, "bad-version.RESTAURANT");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(badVersionFile))) {
            out.writeUTF("99.0.0");
            out.writeObject(restaurant);
        }
        assertNull(RestaurantParser.readModel(badVersionFile.getAbsolutePath()));
    }

    /**
     * Verifies that {@link RestaurantParser#readModelsFromDefaultPath()} loads every valid
     * .RESTAURANT file under {@link RestaurantParser#DEFAULT_PATH}, and skips
     * non-matching or unloadable files.
     */
    @Test
    void testReadModels() throws Exception {
        String firstName = "ReadModelsA-" + System.nanoTime();
        String secondName = "ReadModelsB-" + System.nanoTime();
        Restaurant first = new Restaurant(firstName, 2);
        Restaurant second = new Restaurant(secondName, 3);
        first.addPartyToWaitlist(new Party("Ada", 2));
        second.addPartyToWaitlist(new Party("Bea", 4));

        File firstFile = new File(RestaurantParser.DEFAULT_PATH, firstName + ".RESTAURANT");
        File secondFile = new File(RestaurantParser.DEFAULT_PATH, secondName + ".RESTAURANT");
        File junkFile = new File(RestaurantParser.DEFAULT_PATH, "ReadModelsJunk-" + System.nanoTime() + ".txt");
        File badFile = new File(RestaurantParser.DEFAULT_PATH, "ReadModelsBad-" + System.nanoTime() + ".RESTAURANT");

        try {
            RestaurantParser.writeModel(first);
            RestaurantParser.writeModel(second);

            try (FileOutputStream out = new FileOutputStream(junkFile)) {
                out.write("not a restaurant".getBytes());
            }
            try (FileOutputStream out = new FileOutputStream(badFile)) {
                out.write(new byte[] { 9, 9, 9 });
            }

            Restaurant[] models = RestaurantParser.readModelsFromDefaultPath();
            assertNotNull(models);
            assertTrue(containsRestaurant(models, first));
            assertTrue(containsRestaurant(models, second));
            assertFalse(containsRestaurant(models, null));
        } finally {
            deleteIfExists(firstFile);
            deleteIfExists(secondFile);
            deleteIfExists(junkFile);
            deleteIfExists(badFile);
        }
    }

    private static boolean containsRestaurant(Restaurant[] models, Restaurant expected) {
        if (expected == null) {
            for (Restaurant model : models) {
                if (model == null) {
                    return true;
                }
            }
            return false;
        }

        for (Restaurant model : models) {
            if (expected.equals(model)) {
                return true;
            }
        }
        return false;
    }

    private static void deleteIfExists(File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }

    private static void assertRestaurantEquals(Restaurant expected, Restaurant actual) {
        assertEquals(expected, actual);
        assertFalse(actual.getTables()[0].isOccupied());
    }
}
