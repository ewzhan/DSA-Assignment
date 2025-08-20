package adt;

/**
 * Generic Collection ADT - Combines AVL Tree and Sorted List
 * Following best practices with generic, reusable design
 * @author [Your Name]
 * @version 2.0
 * @param <T> the type of elements in this collection
 */

import java.io.Serializable;
import java.util.Comparator;

public class TreatmentCollectionADT<T> implements TreatmentCollectionInterface<T>, Serializable {
    
    private AVLTree<T> avlTree;           // For fast search operations
    private SortedList<T> chronologicalList;  // For ordered access
    private Comparator<T> primaryComparator;  // For AVL tree ordering
    private Comparator<T> chronologicalComparator; // For time-based ordering
    
    /**
     * Constructor with dual comparators
     * @param primaryComparator for AVL tree (e.g., by ID)
     * @param chronologicalComparator for sorted list (e.g., by date)
     */
    public TreatmentCollectionADT(Comparator<T> primaryComparator, 
                                  Comparator<T> chronologicalComparator) {
        this.primaryComparator = primaryComparator;
        this.chronologicalComparator = chronologicalComparator;
        this.avlTree = new AVLTree<>(primaryComparator);
        this.chronologicalList = new SortedList<>(chronologicalComparator);
    }
    
    /**
     * Constructor with single comparator (used for both structures)
     * @param comparator the comparator for ordering
     */
    public TreatmentCollectionADT(Comparator<T> comparator) {
        this(comparator, comparator);
    }
    
    /**
     * Default constructor for Comparable objects
     */
    public TreatmentCollectionADT() {
        this.avlTree = new AVLTree<>();
        this.chronologicalList = new SortedList<>();
    }
    
    // ==================== BASIC COLLECTION OPERATIONS ====================
    
    /**
     * Adds an entry to the collection
     * Adds to both AVL tree and sorted list
     * @param entry the entry to add
     * @return true if addition successful
     */
    @Override
    public boolean add(T entry) {
        if (entry == null) return false;
        
        boolean avlSuccess = avlTree.insert(entry);
        boolean listSuccess = chronologicalList.add(entry);
        
        // Ensure both structures remain synchronized
        if (avlSuccess != listSuccess) {
            // Rollback if one failed
            if (avlSuccess) {
                avlTree.remove(entry);
            } else {
                chronologicalList.remove(entry);
            }
            return false;
        }
        
        return avlSuccess;
    }
    
    /**
     * Removes an entry from the collection
     * Removes from both AVL tree and sorted list
     * @param entry the entry to remove
     * @return true if removal successful
     */
    @Override
    public boolean remove(T entry) {
        if (entry == null) return false;
        
        boolean avlSuccess = avlTree.remove(entry);
        boolean listSuccess = chronologicalList.remove(entry);
        
        // Both should succeed or both should fail for consistency
        return avlSuccess && listSuccess;
    }
    
    /**
     * Updates an existing entry with new data
     * @param oldEntry the entry to replace
     * @param newEntry the new entry data
     * @return true if update successful
     */
    @Override
    public boolean replace(T oldEntry, T newEntry) {
        if (oldEntry == null || newEntry == null) {
            return false;
        }
        
        // Remove old entry and add new one
        if (remove(oldEntry)) {
            if (add(newEntry)) {
                return true;
            } else {
                // Rollback: re-add old entry if new one failed
                add(oldEntry);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Checks if the collection contains a specific entry
     * @param entry the entry to check
     * @return true if entry exists
     */
    @Override
    public boolean contains(T entry) {
        return avlTree.contains(entry);
    }
    
    /**
     * Searches for a specific entry using fast AVL tree search
     * @param entry the entry to search for
     * @return the entry if found, null otherwise
     */
    @Override
    public T getEntry(T entry) {
        return avlTree.search(entry);
    }
    
    // ==================== POSITIONAL ACCESS OPERATIONS ====================
    
    /**
     * Gets entry at specific position (chronologically)
     * @param position the position (1-based indexing)
     * @return the entry at position
     */
    @Override
    public T getEntryAt(int position) {
        return chronologicalList.getEntry(position);
    }
    
    /**
     * Gets the first entry chronologically
     * @return first entry, null if empty
     */
    @Override
    public T getFirst() {
        return chronologicalList.getFirst();
    }
    
    /**
     * Gets the last entry chronologically
     * @return last entry, null if empty
     */
    @Override
    public T getLast() {
        return chronologicalList.getLast();
    }
    
    // ==================== RANGE AND SUBSET OPERATIONS ====================
    
    /**
     * Gets entries within a specified range using AVL tree (fast range queries)
     * @param min minimum value (inclusive)
     * @param max maximum value (inclusive)
     * @return entries within the range
     */
    @Override
    public ListInterface<T> getRange(T min, T max) {
        SortedList<T> rangeResult = avlTree.getRange(min, max);
        return rangeResult;
    }
    
    /**
     * Gets recent entries (last n entries chronologically)
     * @param n number of recent entries to get
     * @return recent entries
     */
    @Override
    public ListInterface<T> getRecent(int n) {
        if (n <= 0 || isEmpty()) {
            return new SortedList<>(chronologicalComparator);
        }
        
        SortedList<T> recent = new SortedList<>(chronologicalComparator);
        int totalSize = getNumberOfEntries();
        int startPosition = Math.max(1, totalSize - n + 1);
        
        for (int i = startPosition; i <= totalSize; i++) {
            T entry = chronologicalList.getEntry(i);
            if (entry != null) {
                recent.add(entry);
            }
        }
        
        return recent;
    }
    
    /**
     * Gets a subset of entries between two positions (chronologically)
     * @param startPosition start position (1-based, inclusive)
     * @param endPosition end position (1-based, inclusive)
     * @return subset of entries
     */
    @Override
    public ListInterface<T> getSubset(int startPosition, int endPosition) {
        if (startPosition < 1 || endPosition < startPosition || startPosition > getNumberOfEntries()) {
            return new SortedList<>(chronologicalComparator);
        }
        
        SortedList<T> subset = new SortedList<>(chronologicalComparator);
        int actualEnd = Math.min(endPosition, getNumberOfEntries());
        
        for (int i = startPosition; i <= actualEnd; i++) {
            T entry = chronologicalList.getEntry(i);
            if (entry != null) {
                subset.add(entry);
            }
        }
        
        return subset;
    }
    
    // ==================== COLLECTION VIEW OPERATIONS ====================
    
    /**
     * Gets all entries in chronological order
     * @return chronologically ordered entries
     */
    @Override
    public ListInterface<T> getAllChronological() {
        // Return a copy to prevent external modification
        SortedList<T> copy = new SortedList<>(chronologicalComparator);
        T[] entries = chronologicalList.toArray();
        for (T entry : entries) {
            copy.add(entry);
        }
        return copy;
    }
    
    /**
     * Gets all entries in primary sort order (from AVL tree)
     * @return sorted entries
     */
    @Override
    public ListInterface<T> getAllSorted() {
        return avlTree.getAllSorted();
    }
    
    /**
     * Converts collection to array (chronologically ordered)
     * @return array of entries
     */
    @Override
    public T[] toArray() {
        return chronologicalList.toArray();
    }
    
    // ==================== COLLECTION STATE OPERATIONS ====================
    
    /**
     * Gets the number of entries in the collection
     * @return number of entries
     */
    @Override
    public int getNumberOfEntries() {
        return avlTree.size(); // Should be same as chronologicalList.getNumberOfEntries()
    }
    
    /**
     * Checks if the collection is empty
     * @return true if no entries exist
     */
    @Override
    public boolean isEmpty() {
        return avlTree.isEmpty();
    }
    
    /**
     * Checks if the collection is full (always false for dynamic structures)
     * @return false
     */
    @Override
    public boolean isFull() {
        return false;
    }
    
    /**
     * Clears all entries from the collection
     */
    @Override
    public void clear() {
        avlTree.clear();
        chronologicalList.clear();
    }
    
    // ==================== UTILITY OPERATIONS ====================
    
    /**
     * Validates data integrity between AVL tree and sorted list
     * @return true if both structures are synchronized
     */
    @Override
    public boolean validateIntegrity() {
        return avlTree.size() == chronologicalList.getNumberOfEntries();
    }
    
    /**
     * Gets statistics about the collection
     * @return string containing collection statistics
     */
    @Override
    public String getStatistics() {
        return String.format(
            "Collection Statistics:\n" +
            "Total Entries: %d\n" +
            "AVL Tree Size: %d\n" +
            "Chronological List Size: %d\n" +
            "Is Empty: %s\n" +
            "Integrity Valid: %s\n",
            getNumberOfEntries(),
            avlTree.size(),
            chronologicalList.getNumberOfEntries(),
            isEmpty(),
            validateIntegrity()
        );
    }
    
    // ==================== ADDITIONAL UTILITY METHODS ====================
    
    /**
     * Gets entries within chronological range
     * @param min minimum value (inclusive) 
     * @param max maximum value (inclusive)
     * @return entries within the chronological range
     */
    public ListInterface<T> getChronologicalRange(T min, T max) {
        return chronologicalList.getRange(min, max);
    }
    
    /**
     * Find entries by custom predicate
     * Note: This performs linear search through chronological list
     * @param predicate the condition to match
     * @return list of matching entries
     */
    public ListInterface<T> findEntries(EntryPredicate<T> predicate) {
        SortedList<T> matches = new SortedList<>(chronologicalComparator);
        
        T[] allEntries = chronologicalList.toArray();
        for (T entry : allEntries) {
            if (predicate.test(entry)) {
                matches.add(entry);
            }
        }
        
        return matches;
    }
    
    /**
     * Functional interface for entry filtering
     */
    @FunctionalInterface
    public interface EntryPredicate<T> {
        boolean test(T entry);
    }
    
    /**
     * Merge another collection into this one
     * @param other the other collection to merge
     * @return number of entries successfully merged
     */
    public int mergeCollection(TreatmentCollectionADT<T> other) {
        if (other == null || other.isEmpty()) {
            return 0;
        }
        
        int mergedCount = 0;
        T[] otherEntries = other.toArray();
        
        for (T entry : otherEntries) {
            if (add(entry)) {
                mergedCount++;
            }
        }
        
        return mergedCount;
    }
    
    @Override
    public String toString() {
        if (isEmpty()) {
            return "Collection is empty";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Collection (").append(getNumberOfEntries()).append(" entries)\n");
        sb.append("=== Chronological Order ===\n");
        sb.append(chronologicalList.toString());
        sb.append("\n=== Integrity Check ===\n");
        sb.append("Synchronized: ").append(validateIntegrity());
        
        return sb.toString();
    }
}