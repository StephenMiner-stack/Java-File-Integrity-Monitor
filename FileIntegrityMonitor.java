import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class FileIntegrityMonitor {
    public static void main(String[] args) throws IOException {

        // Makes sure the user provides three command-line arguments.
        if (args.length != 3) {
            System.out.println("Usage: ");
            System.out.println("java FileIntegrityMonitor init <folder> <baseline>");
            System.out.println("java FileIntegrityMonitor scan <folder> <baseline>");
            return;
        }

        // Reads the command, monitored folder, and baseline location.
        String command = args[0];

        Path directory = Path.of(args[1]).toAbsolutePath().normalize();

        Path baseline = Path.of(args[2]).toAbsolutePath().normalize();

        // Checks whether the monitored folder exists.
        if (!Files.isDirectory(directory)) {
            System.out.println("Error: Directory does not exist. ");
            return;
        }

        // Displays the application title
        System.out.println("================================");
        System.out.println("   FILE INTEGRITY MONITOR");
        System.out.println("================================");

        // OPTION 1: Create an original file baseline.
        if (command.equalsIgnoreCase("init")) {

            // Scans the folder and calculates file hashes.
            Map<String, String> hashes =
                    scanDirectory(directory, baseline);

            // Saves the original file information
            saveBaseline(hashes, baseline);

            System.out.println("Baseline successfully created!");
            System.out.println("Files recorded: " + hashes.size());
        }

        // OPTION 2: Compare files against an existing baseline.
        else if (command.equalsIgnoreCase("scan")) {

            // Makes sure an original baseline exists.
            if (!Files.exists(baseline)) {
                System.out.println("Error: Baseline file not found. ");
                return;
            }

            // Loads the original file records.
            Map<String, String> original =
                    loadBaseline(baseline);

            // Scans the folder again to get current file records.
            Map<String, String> current =
                    scanDirectory(directory, baseline);

            // Compares original and current file information.
            compareFiles(original, current);
        }
        // Handles commands that are not recognized.
        else {
            System.out.println("Unknown command. Use init or scan. ");
        }

    }

    // Compares original file records against the current scan.
    private static void compareFiles(Map<String, String> original, Map<String, String> current) {

        // Creates counters for each file status.
        int unchanged = 0;
        int modified = 0;
        int added = 0;
        int missing = 0;

        System.out.println("\n Scanning directory ...\n");

        // Checks every file currently in the folder.
        for (String file: current.keySet()){

            // A file not in the original baseline is newly added.
            if(!original.containsKey(file)) {

                System.out.println("[ADDED]  " + file);
                added++;
            }

            // Compares the current hash against the original hash.
            else if (!original.get(file).equals(current.get(file))) {

                System.out.println("[MODIFIED]  " + file);
                modified++;
            }

            // If the hashes match, the file is unchanged
            else {
                System.out.println("[UNCHANGED]  " + file);
                unchanged++;
            }
        }

        // Checks for files that existed originally but are now missing
        for(String file: original.keySet())  {

            if (!current.containsKey(file)){

                System.out.println("[MISSING]  " + file);
                missing++;
            }
        }

        // Displays the final scan summary.
        System.out.println("\n================================");
        System.out.println("        SCAN SUMMARY");
        System.out.println("================================");

        System.out.println("Unchanged Files: " + unchanged);
        System.out.println("Modified Files:  "  + modified);
        System.out.println("Added Files:     "  + added);
        System.out.println("Missing Files:  "  + missing);

        // Warns the user if any file changes were detected
        if (modified > 0 || added > 0 || missing > 0) {
            System.out.println("\nWARNING: File changes detected!");
        } else{
            System.out.println("\nNo file changes detected.");
        }
    }

    // Loads the original file names and hashes from the baseline.
    private static Map<String, String> loadBaseline(Path baseline) throws IOException {

        // Creates a Map for the original file records.
        Map<String, String> hashes = new TreeMap<>();

        // Reads the baseline one line at a time.
        for (String line: Files.readAllLines(baseline)){

            // Separates the encoded name from the hash.
            String[] parts = line.split("\t", 2);


            // Makes sure the line contains both pieces of information.
            if (parts.length !=2 ) {
                throw new IOException("Invalid Baseline File. ");
            }

            // Decodes the original file name.
            String fileName = new String (
                    Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8
            );

            // Stores the original name and hash in the Map.
            hashes.put(fileName, parts[1]);
        }
        // Return the original records.
        return hashes;
    }


    // Saves the original file names and hashes to the baseline.
    public static void saveBaseline(Map<String, String> hashes, Path baseline)
            throws IOException {

        // Creates the baseline's parent folder if necessary.
        if (baseline.getParent() != null ){
            Files.createDirectories(baseline.getParent());
        }

        // Builds the text that will be saved in the baseline.
        StringBuilder content = new StringBuilder();

        // Processes every file name and hash.
        for(Map.Entry<String, String> entry : hashes.entrySet()) {

            // Encodes file names so they can be stored safely.
            String encodedName = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    entry.getKey().getBytes(StandardCharsets.UTF_8));

            // Stores the encoded name, a tab, and its hash
            content.append(encodedName)
                    .append("\t")
                    .append(entry.getValue())
                    .append(System.lineSeparator());
        }
        // Writes the information into the baseline file.
        Files.writeString(baseline, content.toString());
    }

    // Scans the directory and calculate a hash for every file.
    public static Map<String, String> scanDirectory(Path directory, Path baseline)
            throws IOException {

        // Creates a Map to store file names and their hashes.
        Map<String, String> hashes = new TreeMap<>();

        // Files.walk searches the folder and its subfolders.
        try (Stream<Path> files = Files.walk(directory)) {

            // Processes each item found in the directory.
            for (Path file : (Iterable<Path>) files::iterator) {

                // Only processes regular files, excluding the baseline.
                if (Files.isRegularFile(file)
                        && !file.toAbsolutePath().normalize().equals(baseline)) {

                    // Gets the file name relative to the monitored folder.
                    String fileName = directory.relativize(file).toString();

                    // Calculates the file's SHA-256 hash.
                    String hash = calculateHash(file);

                    // Stores the file and hash in the Map.
                    hashes.put(fileName, hash);

                }

            }
        }

        // Return all collected file information.
        return hashes;
    }

    //
    public static String calculateHash(Path file) {
        try {
                // Creates the SHA-256 hashing algorithm.
                MessageDigest digest =
                        MessageDigest.getInstance("SHA-256");

                // Opens the file for reading and automatically closes it.
                try (InputStream input = Files.newInputStream(file)) {

                    byte[] buffer = new byte[8192];
                    int bytesRead;

                    // Reads the file in chunks until the end is reached.
                    while ((bytesRead = input.read(buffer)) != -1) {

                        // Adds each chunk to the SHA-256 calculation.
                        digest.update(buffer, 0, bytesRead);
                    }

                } catch (IOException e) {

                    // Handles errors when reading the file.
                    throw new RuntimeException("Error reading file: " + file, e);
                }

                // Finishes calculating the hash after the entire file is read.
                byte[] hashBytes = digest.digest();

                // Creates a StringBuilder to store the hexadecimal hash.
                StringBuilder result = new StringBuilder();

                // Converts each byte of the hash into hexadecimal text.
                for (byte b : hashBytes) {
                    result.append(String.format("%02x", b & 0xff));
                }

                // Returns the completed SHA-256 hash.
                return result.toString();

            } catch (NoSuchAlgorithmException e) {

                // Handles errors when the SHA-256 algorithm is unavailable.
                throw new RuntimeException("SHA-256 algorithm not found.", e);
            }
        }

    }


