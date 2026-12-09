package schoolinventorygui;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Saves and loads equipment records as lines in a text file.
 * Each line is: type|id|name|category|availability|extra
 */
public class EquipmentFileHandler {

    public static final String DEFAULT_FILE_NAME = "equipment.txt";

    /**
     * The file used when the program starts, in the folder NetBeans runs from.
     */
    public static File defaultFile() {
        return new File(DEFAULT_FILE_NAME);
    }

    /**
     * Writes every record in the list. An empty list leaves an empty data file.
     */
    public void save(EquipmentList list, File file) throws IOException {
        if (list == null) {
            throw new IllegalArgumentException("Equipment list is required.");
        }
        if (file == null) {
            throw new IllegalArgumentException("File is required.");
        }

        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create the folder for " + file.getAbsolutePath() + ".");
        }

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write("# type|id|name|category|availability|extra");
            writer.newLine();

            Equipment[] records = list.toArray();
            for (int i = 0; i < records.length; i++) {
                writer.write(toLine(records[i]));
                writer.newLine();
            }
        }
    }

    /**
     * Replaces the list with the records in the file.
     * The list is left unchanged if the file cannot be read.
     */
    public void load(EquipmentList list, File file) throws IOException {
        if (list == null) {
            throw new IllegalArgumentException("Equipment list is required.");
        }
        if (file == null) {
            throw new IllegalArgumentException("File is required.");
        }
        if (!file.exists()) {
            throw new IOException("File not found: " + file.getAbsolutePath());
        }

        EquipmentList loaded = new EquipmentList();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    Equipment item = fromLine(trimmed);
                    if (loaded.containsID(item.getEquipmentID())) {
                        throw new IOException("Duplicate Equipment ID \"" + item.getEquipmentID() + "\".");
                    }
                    loaded.add(item);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Line " + lineNumber + " is not a valid equipment record. " + ex.getMessage());
                }
            }
        }

        list.clear();
        Equipment[] records = loaded.toArray();
        for (int i = 0; i < records.length; i++) {
            list.add(records[i]);
        }
    }

    private String toLine(Equipment item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot save a null equipment record.");
        }

        String type;
        String extra;
        if (item instanceof ITEquipment) {
            type = "IT";
            extra = ((ITEquipment) item).getBrand();
        } else if (item instanceof LaboratoryEquipment) {
            type = "LAB";
            extra = ((LaboratoryEquipment) item).getLaboratoryName();
        } else {
            throw new IllegalArgumentException("Unsupported equipment type: " + item.getClass().getSimpleName());
        }

        return escape(type)
                + "|" + escape(item.getEquipmentID())
                + "|" + escape(item.getEquipmentName())
                + "|" + escape(item.getCategory())
                + "|" + escape(item.getAvailability())
                + "|" + escape(extra);
    }

    /**
     * Builds the matching subclass from one saved line.
     */
    private Equipment fromLine(String line) {
        String[] fields = splitFields(line);
        String type = fields[0];
        String id = fields[1];
        String name = fields[2];
        String category = fields[3];
        String availability = fields[4];
        String extra = fields[5];

        if (id.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Equipment ID and name are required.");
        }

        // POLYMORPHISM: same call, different behavior per class
        if ("IT".equals(type)) {
            return new ITEquipment(id, name, category, availability, extra);
        }
        if ("LAB".equals(type)) {
            return new LaboratoryEquipment(id, name, category, availability, extra);
        }
        throw new IllegalArgumentException("Unknown type \"" + type + "\".");
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private String[] splitFields(String line) {
        String[] fields = new String[6];
        int field = 0;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                char next = line.charAt(++i);
                current.append(next == 'n' ? '\n' : next);
            } else if (c == '|') {
                if (field >= fields.length - 1) {
                    throw new IllegalArgumentException("Too many values.");
                }
                fields[field] = current.toString();
                field++;
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (field != fields.length - 1) {
            throw new IllegalArgumentException("Expected type, id, name, category, availability, and extra value.");
        }
        fields[field] = current.toString();
        return fields;
    }

    /**
     * Console check for a save/load round trip. Run this file with Shift+F6.
     */
    public static void main(String[] args) throws IOException {
        EquipmentList original = new EquipmentList();
        original.add(new ITEquipment("B2", "Printer|HP", "Hardware", "Available", "HP"));
        original.add(new LaboratoryEquipment("A1", "Microscope", "Science", "Borrowed", "Chem Lab"));

        File file = File.createTempFile("equipment-check", ".txt");
        try {
            EquipmentFileHandler handler = new EquipmentFileHandler();
            handler.save(original, file);

            EquipmentList loaded = new EquipmentList();
            loaded.add(new ITEquipment("TEMP", "Discard", "Other", "Available", "None"));
            handler.load(loaded, file);

            if (loaded.size() != 2) {
                throw new IllegalStateException("Expected 2 records after load.");
            }
            Equipment first = loaded.toArray()[0];
            if (!(first instanceof ITEquipment) || !"Printer|HP".equals(first.getEquipmentName())) {
                throw new IllegalStateException("IT record was not restored.");
            }
            Equipment second = loaded.toArray()[1];
            if (!(second instanceof LaboratoryEquipment)
                    || !"Chem Lab".equals(((LaboratoryEquipment) second).getLaboratoryName())) {
                throw new IllegalStateException("Laboratory record was not restored.");
            }
            System.out.println("File handler checks passed.");
            System.out.println("Saved and loaded " + file.getAbsolutePath());
        } finally {
            if (!file.delete()) {
                System.out.println("Temporary file left at " + file.getAbsolutePath());
            }
        }
    }
}
