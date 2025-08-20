package adt;

/**
 * Generic Collection ADT Interface following best practices
 * @author [Your Name]
 * @version 1.0
 * @param <T> the type of elements in this collection
 */
public interface TreatmentCollectionInterface<T> {
    
    // Basic collection operations
    /**
     * Adds a new entry to the collection.
     * @param entry the entry to add
     * @return true if addition is successful
     */
    boolean add(T entry);
    
    /**
     * Removes an entry from the collection.
     * @param entry the entry to remove
     * @return true if removal is successful
     */
    boolean remove(T entry);
    
    /**
     * Updates an existing entry with new data.
     * @param oldEntry the entry to replace
     * @param newEntry the new entry data
     * @return true if update is successful
     */
    boolean replace(T oldEntry, T newEntry);
    
    /**
     * Checks if the collection contains a specific entry.
     * @param entry the entry to check
     * @return true if entry exists
     */
    boolean contains(T entry);
    
    /**
     * Searches for a specific entry.
     * @param entry the entry to search for
     * @return the entry if found, null otherwise
     */
    T getEntry(T entry);
    
    // Positional access operations
    /**
     * Gets the entry at a specific position (1-based indexing).
     * @param position the position of the entry
     * @return the entry at the given position, or null if invalid
     */
    T getEntryAt(int position);
    
    /**
     * Gets the first entry in the collection.
     * @return first entry, or null if empty
     */
    T getFirst();
    
    /**
     * Gets the last entry in the collection.
     * @return last entry, or null if empty
     */
    T getLast();
    
    // Range and subset operations
    /**
     * Gets all entries within a specified range.
     * @param min minimum value (inclusive)
     * @param max maximum value (inclusive)
     * @return a list of entries within the range
     */
    ListInterface<T> getRange(T min, T max);
    
    /**
     * Gets the most recent n entries.
     * @param n number of entries to retrieve
     * @return a list of recent entries
     */
    ListInterface<T> getRecent(int n);
    
    /**
     * Gets a subset of entries between positions.
     * @param startPosition start position (inclusive)
     * @param endPosition end position (inclusive)
     * @return a list of entries between the positions
     */
    ListInterface<T> getSubset(int startPosition, int endPosition);
    
    // Collection view operations
    /**
     * Gets all entries in chronological order.
     * @return a list of entries in chronological order
     */
    ListInterface<T> getAllChronological();
    
    /**
     * Gets all entries in sorted order.
     * @return a list of sorted entries
     */
    ListInterface<T> getAllSorted();
    
    /**
     * Converts the collection to an array.
     * @return an array of entries
     */
    T[] toArray();
    
    // Collection state operations
    /**
     * Gets the number of entries in the collection.
     * @return number of entries
     */
    int getNumberOfEntries();
    
    /**
     * Checks if the collection is empty.
     * @return true if empty
     */
    boolean isEmpty();
    
    /**
     * Checks if the collection is full.
     * @return true if full
     */
    boolean isFull();
    
    /**
     * Clears all entries from the collection.
     */
    void clear();
    
    // Utility operations
    /**
     * Validates data integrity.
     * @return true if data is consistent
     */
    boolean validateIntegrity();
    
    /**
     * Gets collection statistics.
     * @return statistics string
     */
    String getStatistics();
}