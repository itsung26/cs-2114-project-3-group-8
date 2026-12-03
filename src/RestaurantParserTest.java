import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link RestaurantParser}.
 */
public class RestaurantParserTest {
    private final List<File> filesToDelete = new ArrayList<>();

    @BeforeEach
    void setUp() {
        filesToDelete.clear();
    }

    @AfterEach
    void tearDown() {
        for (File file : filesToDelete) {
            file.delete();
        }
        filesToDelete.clear();
    }

    private File testFile(String name) {
        File file = new File(RestaurantParser.DEFAULT_PATH, name);
        filesToDelete.add(file);
        return file;
    }

    /** Custom-path write round-trips; null path throws. */
    @Test
    void testWriteModelToCustomPath() throws Exception {
        Restaurant restaurant = new Restaurant("ParserCustom", 2);
        restaurant.addPartyToWaitlist(new Party("Smith", 4));
        File outFile = testFile("ParserCustom.RESTAURANT");

        RestaurantParser.writeModel(restaurant, outFile.getPath());

        assertTrue(outFile.isFile());
        assertEquals(restaurant, RestaurantParser.readModel(outFile.getPath()));

        try {
            RestaurantParser.writeModel(restaurant, null);
            assertTrue(false);
        }
        catch (IllegalArgumentException e) {
            assertTrue(true);
        }
    }

    /** Default-path write uses restaurant name; null models are ignored. */
    @Test
    void testWriteModelToDefaultPath() throws Exception {
        String name = "ParserDefaultUnitTest";
        File saved = testFile(name + ".RESTAURANT");

        RestaurantParser.writeModel(null);
        RestaurantParser.writeModel(null, saved.getPath());
        assertFalse(saved.exists());

        Restaurant restaurant = new Restaurant(name, 2);
        restaurant.addPartyToWaitlist(new Party("Jones", 2));
        RestaurantParser.writeModel(restaurant);

        assertTrue(saved.isFile());
        assertEquals(restaurant, RestaurantParser.readModel(saved.getPath()));
    }

    /** readModel loads saves; rejects null path, missing file, and bad major version. */
    @Test
    void testReadModel() throws Exception {
        Restaurant restaurant = new Restaurant("ParserRead", 3);
        restaurant.addPartyToWaitlist(new Party("Lee", 3));
        File saveFile = testFile("ParserRead.RESTAURANT");
        RestaurantParser.writeModel(restaurant, saveFile.getPath());

        assertEquals(restaurant, RestaurantParser.readModel(saveFile.getPath()));

        try {
            RestaurantParser.readModel(null);
            assertTrue(false);
        }
        catch (IllegalArgumentException e) {
            assertTrue(true);
        }
        try {
            RestaurantParser.readModel(new File(RestaurantParser.DEFAULT_PATH, "missing.RESTAURANT").getPath());
            assertTrue(false);
        }
        catch (FileNotFoundException e) {
            assertTrue(true);
        }

        File badVersionFile = testFile("ParserBadVersion.RESTAURANT");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(badVersionFile))) {
            out.writeUTF("2.0.0");
            out.writeObject(restaurant);
        }
        try {
            RestaurantParser.readModel(badVersionFile.getPath());
            assertTrue(false);
        }
        catch (IllegalArgumentException e) {
            assertTrue(true);
        }

        File corruptFile = testFile("ParserCorrupt.RESTAURANT");
        Files.writeString(corruptFile.toPath(), "not a restaurant file");
        try {
            RestaurantParser.readModel(corruptFile.getPath());
            assertTrue(false);
        }
        catch (IOException e) {
            assertTrue(true);
        }
    }

    /** Default-path load picks up valid .RESTAURANT files and skips others. */
    @Test
    void testReadModels() throws Exception {
        String validName = "ParserReadModelsValid";
        File validFile = testFile(validName + ".RESTAURANT");
        File skipTxt = testFile("ParserReadModelsSkip.txt");
        File corruptFile = testFile("ParserReadModelsCorrupt.RESTAURANT");

        Restaurant restaurant = new Restaurant(validName, 2);
        restaurant.addPartyToWaitlist(new Party("Kim", 5));
        RestaurantParser.writeModel(restaurant);

        Files.writeString(skipTxt.toPath(), "ignore me");
        Files.writeString(corruptFile.toPath(), "corrupt");

        Restaurant[] loaded = RestaurantParser.readModelsFromDefaultPath();
        assertTrue(containsRestaurant(loaded, restaurant));
        assertFalse(containsName(loaded, "ParserReadModelsCorrupt"));
        assertTrue(validFile.isFile());
    }

    private static boolean containsRestaurant(Restaurant[] restaurants, Restaurant expected) {
        for (Restaurant restaurant : restaurants) {
            if (expected.equals(restaurant)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsName(Restaurant[] restaurants, String name) {
        for (Restaurant restaurant : restaurants) {
            if (name.equals(restaurant.getName())) {
                return true;
            }
        }
        return false;
    }
}
