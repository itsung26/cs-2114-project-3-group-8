import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Handles saving and loading of {@link Restaurant} models in the
 * {@code .RESTAURANT} file format. Each file stores a UTF format-version
 * string followed by a serialized {@link Restaurant}. Load rejects files
 * whose major version differs from {@link #FORMAT_VERSION}.
 */
public class RestaurantParser {
    /**
     * Current {@code .RESTAURANT} format version written by
     * {@link #writeModel(Restaurant, String)}. Only the major component must
     * match on load.
     */
    public static final String FORMAT_VERSION = "1.0.0";

    /**
     * Relative directory used by {@link #writeModel(Restaurant)} and
     * {@link #readModelsFromDefaultPath()} for restaurant save files.
     */
    public static final String DEFAULT_PATH = "savedata/restaurants";

    /**
     * Serializes {@code model} to a new {@code .RESTAURANT} file at
     * {@code outPath}. The path may be relative or absolute and should
     * include the file name (for example,
     * {@code savedata/restaurants/test-restaurant.RESTAURANT}). Does nothing
     * when {@code model} is {@code null}.
     *
     * @param model the restaurant to write; ignored when {@code null}
     * @param outPath destination file path; must not be {@code null}
     * @throws IllegalArgumentException if {@code outPath} is {@code null}
     * @throws FileNotFoundException if the file cannot be created or opened
     * @throws IOException if an I/O error occurs while writing
     */
    public static void writeModel(Restaurant model, String outPath) throws IOException, FileNotFoundException {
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
        }
    }

    /**
     * Serializes {@code model} under {@link #DEFAULT_PATH} using the
     * restaurant name as the file base name
     * ({@code DEFAULT_PATH}/{@code name}.RESTAURANT). Does nothing when
     * {@code model} is {@code null}.
     *
     * @param model the restaurant to write; ignored when {@code null}
     * @throws IOException if an I/O error occurs while writing
     * @see #writeModel(Restaurant, String)
     */
    public static void writeModel(Restaurant model) throws IOException {
        if (model == null) {
            return;
        }

        String fileName = model.getName();

        writeModel(model, DEFAULT_PATH + "/" + fileName + ".RESTAURANT");
    }

    /**
     * Deserializes a {@link Restaurant} from the {@code .RESTAURANT} file at
     * {@code inPath}. The path may be relative or absolute (for example,
     * {@code savedata/restaurants/test-restaurant.RESTAURANT}). Rejects files
     * whose format major version does not match {@link #FORMAT_VERSION}.
     *
     * @param inPath source file path; must not be {@code null}
     * @return the loaded restaurant, or {@code null} if the file cannot be
     *         read or deserialized for a reason other than a missing file
     * @throws IllegalArgumentException if {@code inPath} is {@code null}, or
     *         if the file's format major version is unsupported
     * @throws FileNotFoundException if the file does not exist or cannot be
     *         opened
     */
    public static Restaurant readModel(String inPath) throws IOException {
        if (inPath == null) {
            throw new IllegalArgumentException("An input path must be provided.");
        }

        // Reject a mismatching major version.
        try (FileInputStream fileIn = new FileInputStream(inPath); ObjectInputStream in = new ObjectInputStream(fileIn)) {
            String version = in.readUTF();
            String majorVersion = version.split("\\.")[0];
            String formatMajorVersion = FORMAT_VERSION.split("\\.")[0];
            if (!formatMajorVersion.equals(majorVersion)) {
                throw new IllegalArgumentException("Unsupported .RESTAURANT format version: " + version);
            }
            
            return (Restaurant) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException(e);
        }
    }

    /**
     * Loads every {@code .RESTAURANT} file under {@link #DEFAULT_PATH}.
     * Non-files, non-{@code .RESTAURANT} names, and files that fail to load
     * are skipped. Returns an empty array when the directory is missing or
     * contains no loadable restaurants.
     *
     * @return the successfully loaded restaurants; never {@code null}
     * @see #readModel(String)
     */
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
            } catch (Exception e) {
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
