package adt;

/**
 * Sorted List ADT Implementation for Medical Treatment Module
 * Maintains elements in sorted order with efficient operations
 * @author [Your Name]
 * @version 1.0
 */

import java.io.Serializable;
import java.util.Comparator;

public class SortedList<T> implements ListInterface<T>, Serializable {
    
    private Node<T> head;
    private int size;
    private Comparator<T> comparator;
    
    // Node class for linked list implementation
    private static class Node<T> {
        T data;
        Node<T> next;
        
        public Node(T data) {
            this.data = data;
            this.next = null;
        }
        
        public Node(T data, Node<T> next) {
            this.data = data;
            this.next = next;
        }
    }
    
    // Constructor with custom comparator
    public SortedList(Comparator<T> comparator) {
        this.head = null;
        this.size = 0;
        this.comparator = comparator;
    }
    
    // Constructor for Comparable objects
    public SortedList() {
        this.head = null;
        this.size = 0;
        this.comparator = null;
    }
    
    /**
     * Add an element to the sorted list (maintains sorted order)
     * @param data the element to add
     * @return true if addition successful
     */
    public boolean add(T data) {
        if (data == null) return false;
        
        // Case 1: Empty list or insert at beginning
        if (head == null || compare(data, head.data) < 0) {
            head = new Node<>(data, head);
            size++;
            return true;
        }
        
        // Case 2: Find correct position to insert
        Node<T> current = head;
        while (current.next != null && compare(data, current.next.data) > 0) {
            current = current.next;
        }
        
        // Insert after current node
        current.next = new Node<>(data, current.next);
        size++;
        return true;
    }
    
    /**
     * Add element at specific position (must maintain sorted order)
     * @param position the position to add at (1-based indexing)
     * @param data the element to add
     * @return true if addition successful and maintains sorted order
     */
    public boolean add(int position, T data) {
        if (data == null || position < 1 || position > size + 1) {
            return false;
        }
        
        // Check if insertion at this position maintains sorted order
        T prevData = (position == 1) ? null : getEntry(position - 1);
        T nextData = (position > size) ? null : getEntry(position);
        
        boolean validPosition = true;
        if (prevData != null && compare(data, prevData) < 0) {
            validPosition = false;
        }
        if (nextData != null && compare(data, nextData) > 0) {
            validPosition = false;
        }
        
        if (!validPosition) {
            return false; // Would break sorted order
        }
        
        // Insert at position
        if (position == 1) {
            head = new Node<>(data, head);
        } else {
            Node<T> current = head;
            for (int i = 1; i < position - 1; i++) {
                current = current.next;
            }
            current.next = new Node<>(data, current.next);
        }
        
        size++;
        return true;
    }
    
    /**
     * Remove element at given position
     * @param position the position to remove from (1-based indexing)
     * @return the removed element, null if position invalid
     */
    public T remove(int position) {
        if (position < 1 || position > size || head == null) {
            return null;
        }
        
        T removedData;
        
        if (position == 1) {
            removedData = head.data;
            head = head.next;
        } else {
            Node<T> current = head;
            for (int i = 1; i < position - 1; i++) {
                current = current.next;
            }
            removedData = current.next.data;
            current.next = current.next.next;
        }
        
        size--;
        return removedData;
    }
    
    /**
     * Remove first occurrence of given element
     * @param data the element to remove
     * @return true if removal successful
     */
    public boolean remove(T data) {
        if (data == null || head == null) {
            return false;
        }
        
        // Case 1: Remove from head
        if (compare(data, head.data) == 0) {
            head = head.next;
            size--;
            return true;
        }
        
        // Case 2: Find and remove from middle/end
        Node<T> current = head;
        while (current.next != null && compare(data, current.next.data) != 0) {
            current = current.next;
        }
        
        if (current.next != null) {
            current.next = current.next.next;
            size--;
            return true;
        }
        
        return false;
    }
    
    /**
     * Get element at given position
     * @param position the position to get from (1-based indexing)
     * @return the element at position, null if position invalid
     */
    public T getEntry(int position) {
        if (position < 1 || position > size || head == null) {
            return null;
        }
        
        Node<T> current = head;
        for (int i = 1; i < position; i++) {
            current = current.next;
        }
        
        return current.data;
    }
    
    /**
     * Replace element at given position (must maintain sorted order)
     * @param position the position to replace at
     * @param newData the new element
     * @return true if replacement successful and maintains sorted order
     */
    public boolean replace(int position, T newData) {
        if (newData == null || position < 1 || position > size) {
            return false;
        }
        
        // Check if replacement maintains sorted order
        T prevData = (position == 1) ? null : getEntry(position - 1);
        T nextData = (position == size) ? null : getEntry(position + 1);
        
        boolean validReplacement = true;
        if (prevData != null && compare(newData, prevData) < 0) {
            validReplacement = false;
        }
        if (nextData != null && compare(newData, nextData) > 0) {
            validReplacement = false;
        }
        
        if (!validReplacement) {
            return false; // Would break sorted order
        }
        
        // Perform replacement
        Node<T> current = head;
        for (int i = 1; i < position; i++) {
            current = current.next;
        }
        current.data = newData;
        
        return true;
    }
    
    /**
     * Search for an element using binary search (since list is sorted)
     * @param data the element to search for
     * @return the position of element (1-based), 0 if not found
     */
    public int search(T data) {
        if (data == null) return 0;
        
        Node<T> current = head;
        int position = 1;
        
        while (current != null) {
            int comparison = compare(data, current.data);
            if (comparison == 0) {
                return position;
            } else if (comparison < 0) {
                break; // Element would be before current position
            }
            current = current.next;
            position++;
        }
        
        return 0; // Not found
    }
    
    /**
     * Check if list contains given element
     * @param data the element to check for
     * @return true if element exists
     */
    public boolean contains(T data) {
        return search(data) > 0;
    }
    
    /**
     * Get elements within a range
     * @param min minimum value (inclusive)
     * @param max maximum value (inclusive)
     * @return new SortedList containing elements in range
     */
    public SortedList<T> getRange(T min, T max) {
        SortedList<T> result = new SortedList<>(comparator);
        
        Node<T> current = head;
        while (current != null) {
            if (compare(current.data, min) >= 0 && compare(current.data, max) <= 0) {
                result.add(current.data);
            } else if (compare(current.data, max) > 0) {
                break; // No more elements in range due to sorted order
            }
            current = current.next;
        }
        
        return result;
    }
    
    /**
     * Get all elements as array
     * @return array containing all elements
     */
    @SuppressWarnings("unchecked")
    public T[] toArray() {
        if (isEmpty()) {
            return (T[]) new Object[0];
        }
        
        T[] array = (T[]) new Object[size];
        Node<T> current = head;
        for (int i = 0; i < size; i++) {
            array[i] = current.data;
            current = current.next;
        }
        
        return array;
    }
    
    /**
     * Get the first element
     * @return first element, null if list empty
     */
    public T getFirst() {
        return (head != null) ? head.data : null;
    }
    
    /**
     * Get the last element
     * @return last element, null if list empty
     */
    public T getLast() {
        if (head == null) return null;
        
        Node<T> current = head;
        while (current.next != null) {
            current = current.next;
        }
        return current.data;
    }
    
    /**
     * Clear all elements from the list
     */
    public void clear() {
        head = null;
        size = 0;
    }
    
    /**
     * Get the number of elements in the list
     * @return size of the list
     */
    public int getNumberOfEntries() {
        return size;
    }
    
    /**
     * Check if list is empty
     * @return true if list is empty
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Check if list is full (always false for linked implementation)
     * @return false
     */
    public boolean isFull() {
        return false;
    }
    
    // Utility method for comparison
    @SuppressWarnings("unchecked")
    private int compare(T a, T b) {
        if (comparator != null) {
            return comparator.compare(a, b);
        } else {
            return ((Comparable<T>) a).compareTo(b);
        }
    }
    
    @Override
    public String toString() {
        if (isEmpty()) {
            return "Sorted List is empty";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Sorted List (size: ").append(size).append(")\n");
        
        Node<T> current = head;
        while (current != null) {
            sb.append(current.data);
            if (current.next != null) {
                sb.append("\n");
            }
            current = current.next;
        }
        
        return sb.toString();
    }
}