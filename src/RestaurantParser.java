import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Handles saving/loading of restaurant models to and from files in the .RESTAURANT file format.
 */
public class RestaurantParser {
    public static final String FORMAT_VERSION = "1.0.0";
    public static final String DEFAULT_PATH = "savedata/restaurants";

    // Writes the model to a new file at the specified path. Path can be either
    // relative or absolute. The name is expected to be provided by the path. For example,
    // an expected path would be savedata/restaurants/test-restaurant.RESTAURANT
    public static void writeModel(Restaurant model, String outPath) {
        if (model == null) {
            return;
        }

        if (outPath == null) {
            throw new IllegalArgumentException("An output path must be provided.");
        }

        try (FileOutputStream fileOut = new FileOutputStream(outPath);
                ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
            out.writeUTF(FORMAT_VERSION);
            out.writeObject(model);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Writes the model to a new file under the default relative savedata directory.
    public static void writeModel(Restaurant model) {
        if (model == null) {
            return;
        }

        String fileName = model.getName();

        writeModel(model, DEFAULT_PATH + "/" + fileName + ".RESTAURANT");
    }

    // Reads a model from a file at the specified path. Path can be either
    // relative or absolute. For example, an expected path would be
    // savedata/restaurants/test-restaurant.RESTAURANT
    public static Restaurant readModel(String inPath) throws FileNotFoundException {
        if (inPath == null) {
            throw new IllegalArgumentException("An input path must be provided.");
        }

        // Reject a mismatching major version.
        try (FileInputStream fileIn = new FileInputStream(inPath);
                ObjectInputStream in = new ObjectInputStream(fileIn)) {
            String version = in.readUTF();
            String majorVersion = version.split("\\.")[0];
            String formatMajorVersion = FORMAT_VERSION.split("\\.")[0];
            if (!formatMajorVersion.equals(majorVersion)) {
                throw new IllegalArgumentException(
                        "Unsupported .RESTAURANT format version: " + version);
            }
            return (Restaurant) in.readObject();
        } catch (FileNotFoundException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Reads every .RESTAURANT file under the default relative savedata directory
    // and returns the loaded models. Files that fail to load are skipped. If the
    // directory is missing or empty, returns an empty array.
    public static Restaurant[] readModelsFromDefaultPath() {
        File directory = new File(DEFAULT_PATH);
        File[] files = directory.listFiles();
        if (files == null || files.length == 0) {
            return new Restaurant[0];
        }

        Restaurant[] loaded = new Restaurant[files.length];
        int count = 0;
        for (File file : files) {
            if (!file.isFile() || !file.getName().endsWith(".RESTAURANT")) {
                continue;
            }
            try {
                Restaurant model = readModel(file.getPath());
                if (model != null) {
                    loaded[count] = model;
                    count++;
                }
            } catch (FileNotFoundException e) {
                // Skip missing/unreadable files.
            }
        }

        if (count == loaded.length) {
            return loaded;
        }

        Restaurant[] result = new Restaurant[count];
        for (int i = 0; i < count; i++) {
            result[i] = loaded[i];
        }
        return result;
    }
}
