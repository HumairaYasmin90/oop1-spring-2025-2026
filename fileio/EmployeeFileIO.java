package fileio;

import entity.Employee;

import java.io.*;

public class EmployeeFileIO {

    private static final String FILE_NAME = "fileio/database.txt";

    private static final String TEMP_FILE = "fileio/temp.txt";

    public static void createFileIfNotExists() throws IOException {
        File file = new File(FILE_NAME);

        if (!file.exists())
            file.createNewFile(); 
    }

    public static boolean idExists(String id) {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            // Read the file one line at a time until there are no more lines
            while ((line = br.readLine()) != null) {
                Employee s = Employee.fromLine(line); 

                // If parsing succeeded and the ID matches, the ID already exists
                if (s != null && s.getId().equals(id))
                    return true;
            }
        } catch (IOException ignored) {
            // If the file doesn't exist yet or can't be read, treat it as "no match"
        }
        return false; // No matching ID was found
    }

    public static int countRecords() {
        int count = 0; // Start the counter at zero

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (Employee.fromLine(line) != null)
                    count++; // Increment for each valid record
            }
        } catch (IOException ignored) {
            // File unreadable — return 0
        }
        return count; // Return the final count
    }

    public static void addEmployee(Employee s) throws IOException {
        // PrintWriter wraps BufferedWriter for convenient println() support.
        // FileWriter(FILE_NAME, true) opens the file in APPEND mode.
        try (PrintWriter pw = new PrintWriter(
                new BufferedWriter(new FileWriter(FILE_NAME, true)))) {
            pw.println(s.toLine()); // Write the CSV line followed by a newline character
        }
    }

    public static boolean updateEmployee(Employee s) throws IOException {
        File inputFile = new File(FILE_NAME); // Reference to the original data file
        File tempFile = new File(TEMP_FILE); // Reference to the temporary output file
        boolean found = false; // Track whether the target ID was located

        // Open the original file for reading AND the temp file for writing
        // simultaneously
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
                BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = br.readLine()) != null) {
                Employee existing = Employee.fromLine(line); // Parse each existing record

                // Check if this line belongs to the employee we want to update
                if (existing != null && existing.getId().equals(s.getId())) {
                    bw.write(s.toLine()); // Write the NEW (updated) data instead
                    found = true; // Mark that we found and replaced the record
                } else {
                    bw.write(line); // Write the original line unchanged
                }
                bw.newLine(); // Always write a newline after each record
            }
        }

        if (found) {
            // Replace the original file with the updated temp file
            if (!inputFile.delete() || !tempFile.renameTo(inputFile)) {
                throw new IOException("Could not finalize update."); // Rename failed
            }
        } else {
            // The ID was not found — discard the temp file, nothing changed
            tempFile.delete();
        }
        return found; // Inform the caller whether the update succeeded
    }

    public static boolean deleteEmployee(String id) throws IOException {
        File inputFile = new File(FILE_NAME); // Original data file
        File tempFile = new File(TEMP_FILE); // Temp file to hold surviving records
        boolean found = false; // Track whether the target record was found

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
                BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = br.readLine()) != null) {
                Employee existing = Employee.fromLine(line); // Parse the current line

                // If this record's ID matches the one to delete, skip writing it
                if (existing != null && existing.getId().equals(id)) {
                    found = true;
                    continue; // "continue" jumps to the next loop iteration, skipping bw.write
                }

                // Write every other record to the temp file (they survive the delete)
                bw.write(line);
                bw.newLine(); // Preserve the newline that separates records
            }
        }

        if (found) {
            // Replace the original file with the temp file (which no longer has the deleted
            // record)
            if (!inputFile.delete() || !tempFile.renameTo(inputFile)) {
                throw new IOException("Could not finalize delete."); // Rename failed
            }
        } else {
            // Nothing was deleted — discard the unused temp file
            tempFile.delete();
        }
        return found; // Let the caller know whether deletion actually happened
    }

    // =========================================================================
    // BULK RETRIEVAL
    // =========================================================================

    /**
     * Reads all valid employee records from the file and returns them as a 2D
     * Object array that can be loaded directly into a JTable.
     *
     * Array dimensions: [numberOfEmployee][4]
     * Column 0 = ID, Column 1 = Name, Column 2 = Designation, Column 3 = Salary
     *
     * Two-pass approach (no List/ArrayList used):
     * Pass 1 — countRecords() determines the exact number of rows needed.
     * Pass 2 — Read again to fill the pre-sized array.
     *
     * @return 2D Object array with one row per employee.
     */
    public static Object[][] getAllEmployee() {
        int total = countRecords(); // Pass 1: find out how many rows to allocate
        Object[][] rows = new Object[total][4]; // Allocate exactly the right size
        int idx = 0; // Index into the rows array

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            // Read until end-of-file or until the array is full (safety guard)
            while ((line = br.readLine()) != null && idx < total) {
                Employee s = Employee.fromLine(line); // Parse the CSV line

                if (s != null) { // Skip any malformed lines
                    Object[] row = s.toRow(); // Get the 4-element row array from Employee
                    rows[idx][0] = row[0]; // ID column
                    rows[idx][1] = row[1]; // Name column
                    rows[idx][2] = row[2]; // Designation column
                    rows[idx][3] = row[3]; // Salary column
                    idx++; // Move to the next row slot
                }
            }
        } catch (IOException ignored) {
            // Return whatever was collected so far (possibly an empty array)
        }
        return rows; // Return the fully populated 2D array
    }

    public static Object[][] searchEmployee(String keyword) {
        // Convert keyword to lowercase once so every comparison is case-insensitive
        String kw = keyword.toLowerCase();

        // --- Pass 1: Count matching records ---
        int matchCount = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                Employee s = Employee.fromLine(line); // Parse each line into a Employee

                if (s != null && (s.getId().toLowerCase().contains(kw)
                        || s.getName().toLowerCase().contains(kw))) {
                    matchCount++; // This employee is a match
                }
            }
        } catch (IOException ignored) {
            // If file is unreadable, matchCount stays 0 and we return an empty array
        }

        // --- Pass 2: Populate the results array ---
        Object[][] results = new Object[matchCount][4]; // Exactly sized for all matches
        int idx = 0; // Current position in the results array

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            // Read until end-of-file or until the array is full
            while ((line = br.readLine()) != null && idx < matchCount) {
                Employee s = Employee.fromLine(line); // Parse each line

                // Apply the same match condition as in Pass 1
                if (s != null && (s.getId().toLowerCase().contains(kw)
                        || s.getName().toLowerCase().contains(kw))) {
                    Object[] row = s.toRow(); // Convert matching Employee to a row
                    results[idx][0] = row[0]; // ID
                    results[idx][1] = row[1]; // Name
                    results[idx][2] = row[2]; // Designation
                    results[idx][3] = row[3]; // Salary
                    idx++; // Advance to the next result slot
                }
            }
        } catch (IOException ignored) {
            // Return whatever was collected so far
        }
        return results; // Return all matching employee rows
    }
}

