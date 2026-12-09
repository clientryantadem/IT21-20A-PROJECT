package schoolinventorygui;

import java.util.Comparator;

/**
 * In-place, stable insertion sort.
 * Works with any type through a {@link Comparator}.
 */
public class InsertionSort<T> {

    private long comparisons;
    private long shifts;

    /**
     * Sorts {@code data} in place.
     *
     * @param ascending {@code true} for ascending order, {@code false} for descending
     * @throws IllegalArgumentException if {@code data} or {@code comparator} is null,
     *                                  or if the array contains a null element
     */
    public void sort(T[] data, Comparator<? super T> comparator, boolean ascending) {
        if (data == null) {
            throw new IllegalArgumentException("Cannot sort a null array.");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("A comparator is required.");
        }

        comparisons = 0;
        shifts = 0;

        Comparator<? super T> order = ascending ? comparator : comparator.reversed();

        for (int i = 1; i < data.length; i++) {
            // Pick the key: the next value that is not yet in the sorted section.
            T key = data[i];
            if (key == null) {
                throw new IllegalArgumentException("Cannot sort an array that contains null.");
            }

            int j = i - 1;

            // Shift elements that belong after the key one position to the right.
            while (j >= 0) {
                if (data[j] == null) {
                    throw new IllegalArgumentException("Cannot sort an array that contains null.");
                }
                comparisons++;
                if (order.compare(data[j], key) <= 0) {
                    break;
                }
                data[j + 1] = data[j];
                shifts++;
                j--;
            }

            // Insert the key into the opened position. Equal keys are not moved, so the sort stays stable.
            data[j + 1] = key;
        }
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getShifts() {
        return shifts;
    }

    /**
     * Compares equipment on one table column. Text is compared ignoring case.
     */
    public static Comparator<Equipment> equipmentFieldComparator(String field) {
        if (field == null) {
            throw new IllegalArgumentException("Sort field is required.");
        }

        return (left, right) -> {
            if (left == null || right == null) {
                throw new IllegalArgumentException("Equipment records cannot be null.");
            }
            String leftValue = fieldValue(left, field);
            String rightValue = fieldValue(right, field);
            return leftValue.compareToIgnoreCase(rightValue);
        };
    }

    private static String fieldValue(Equipment item, String field) {
        String value;
        switch (field) {
            case "Equipment ID":
                value = item.getEquipmentID();
                break;
            case "Equipment Name":
                value = item.getEquipmentName();
                break;
            case "Category":
                value = item.getCategory();
                break;
            case "Availability":
                value = item.getAvailability();
                break;
            case "Type":
                // POLYMORPHISM: same call, different behavior per class
                value = item.getType();
                break;
            default:
                throw new IllegalArgumentException("Unknown sort field: " + field);
        }
        return value == null ? "" : value;
    }

    /**
     * Small console check used when JUnit is not part of this project.
     * Run this file with Shift+F6.
     */
    public static void main(String[] args) {
        InsertionSort<Integer> sorter = new InsertionSort<>();

        Integer[] sample = {5, 2, 4, 1};
        sorter.sort(sample, Comparator.naturalOrder(), true);
        expect(new Integer[] {1, 2, 4, 5}, sample, "ascending [5, 2, 4, 1]");

        Integer[] descending = {5, 2, 4, 1};
        sorter.sort(descending, Comparator.naturalOrder(), false);
        expect(new Integer[] {5, 4, 2, 1}, descending, "descending [5, 2, 4, 1]");

        Integer[] empty = {};
        sorter.sort(empty, Comparator.naturalOrder(), true);
        expect(new Integer[] {}, empty, "empty array");

        Integer[] one = {7};
        sorter.sort(one, Comparator.naturalOrder(), true);
        expect(new Integer[] {7}, one, "one element");

        Integer[] duplicates = {3, 1, 3, 2};
        sorter.sort(duplicates, Comparator.naturalOrder(), true);
        expect(new Integer[] {1, 2, 3, 3}, duplicates, "duplicates");

        Integer[] alreadySorted = {1, 2, 3, 4};
        sorter.sort(alreadySorted, Comparator.naturalOrder(), true);
        expect(new Integer[] {1, 2, 3, 4}, alreadySorted, "already sorted");
        if (sorter.getShifts() != 0) {
            throw new IllegalStateException("Already sorted data should not shift.");
        }

        Integer[] reversed = {4, 3, 2, 1};
        sorter.sort(reversed, Comparator.naturalOrder(), true);
        expect(new Integer[] {1, 2, 3, 4}, reversed, "reverse sorted");

        boolean rejectedNull = false;
        try {
            sorter.sort(null, Comparator.naturalOrder(), true);
        } catch (IllegalArgumentException ex) {
            rejectedNull = true;
        }
        if (!rejectedNull) {
            throw new IllegalStateException("Null input should be rejected.");
        }

        Equipment[] records = {
            new ITEquipment("B2", "Printer", "Hardware", "Available", "HP"),
            new LaboratoryEquipment("A1", "Microscope", "Science", "Borrowed", "Chem Lab"),
            new ITEquipment("A1-b", "Laptop", "Hardware", "Available", "Dell")
        };
        InsertionSort<Equipment> equipmentSorter = new InsertionSort<>();
        equipmentSorter.sort(records, equipmentFieldComparator("Equipment Name"), true);
        if (!"Laptop".equals(records[0].getEquipmentName())
                || !"Microscope".equals(records[1].getEquipmentName())
                || !"Printer".equals(records[2].getEquipmentName())) {
            throw new IllegalStateException("Equipment name sort failed.");
        }

        System.out.println("Insertion sort checks passed.");
        System.out.println("Example [5, 2, 4, 1] ascending ends as [1, 2, 4, 5].");
        System.out.println("Comparisons on reverse-sorted [4, 3, 2, 1]: " + sorter.getComparisons());
        System.out.println("Shifts on reverse-sorted [4, 3, 2, 1]: " + sorter.getShifts());
    }

    private static void expect(Integer[] expected, Integer[] actual, String label) {
        if (expected.length != actual.length) {
            throw new IllegalStateException(label + " length mismatch.");
        }
        for (int i = 0; i < expected.length; i++) {
            if (!expected[i].equals(actual[i])) {
                throw new IllegalStateException(label + " failed at index " + i + ".");
            }
        }
        System.out.println("PASS: " + label);
    }
}
