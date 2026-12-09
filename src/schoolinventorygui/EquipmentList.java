package schoolinventorygui;

import java.util.Comparator;

/**
 * Manually implemented singly linked list that stores Equipment objects.
 * Searching is done with linear search. Records stay in this list, not in a library collection.
 */
public class EquipmentList {

    /**
     * Node of the singly linked list.
     */
    private class Node {
        Equipment data;
        Node next;

        Node(Equipment data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public EquipmentList() {
        this.head = null;
        this.size = 0;
    }

    /**
     * Adds a new equipment record at the end of the list.
     */
    public void add(Equipment equipment) {
        Node newNode = new Node(equipment);

        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }

        size++;
    }

    /**
     * Linear search by Equipment ID. Returns the matching object or null.
     */
    public Equipment searchByID(String equipmentID) {
        Node current = head;

        while (current != null) {
            if (current.data.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                return current.data;
            }
            current = current.next;
        }

        return null;
    }

    public boolean containsID(String equipmentID) {
        return searchByID(equipmentID) != null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    /**
     * Removes every record. Used when a file is loaded in place of the current list.
     */
    public void clear() {
        head = null;
        size = 0;
    }

    public int size() {
        return size;
    }

    /**
     * Copies all equipment into a plain Java array for the table display.
     */
    public Equipment[] toArray() {
        Equipment[] records = new Equipment[size];
        Node current = head;
        int index = 0;

        while (current != null) {
            records[index] = current.data;
            index++;
            current = current.next;
        }

        return records;
    }

    /**
     * Reorders this list with insertion sort.
     *
     * @param ascending {@code true} for A to Z, {@code false} for Z to A
     * @return comparison count at index 0 and shift count at index 1
     */
    public long[] sort(Comparator<Equipment> comparator, boolean ascending) {
        if (comparator == null) {
            throw new IllegalArgumentException("A comparator is required.");
        }

        Equipment[] records = toArray();
        InsertionSort<Equipment> sorter = new InsertionSort<>();
        // POLYMORPHISM: same call, different behavior per class
        sorter.sort(records, comparator, ascending);
        rebuild(records);

        return new long[] {sorter.getComparisons(), sorter.getShifts()};
    }

    /**
     * Rebuilds the links so the list follows the sorted array order.
     */
    private void rebuild(Equipment[] records) {
        head = null;
        size = 0;
        Node tail = null;

        for (int i = 0; i < records.length; i++) {
            Node node = new Node(records[i]);
            if (head == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
            size++;
        }
    }
}
