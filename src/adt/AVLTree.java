package adt;

/**
 * AVL Tree ADT Implementation for Medical Treatment Module
 * Self-balancing binary search tree with O(log n) operations
 * @author [Your Name]
 * @version 1.0
 */

import java.io.Serializable;
import java.util.Comparator;

public class AVLTree<T> implements Serializable {
    
    private AVLNode<T> root;
    private int size;
    private Comparator<T> comparator;
    
    // AVL Node class
    private static class AVLNode<T> {
        T data;
        AVLNode<T> left;
        AVLNode<T> right;
        int height;
        
        public AVLNode(T data) {
            this.data = data;
            this.height = 1;
            this.left = null;
            this.right = null;
        }
    }
    
    // Constructor with custom comparator
    public AVLTree(Comparator<T> comparator) {
        this.root = null;
        this.size = 0;
        this.comparator = comparator;
    }
    
    // Constructor for Comparable objects
    public AVLTree() {
        this.root = null;
        this.size = 0;
        this.comparator = null;
    }
    
    /**
     * Insert a new element into the AVL tree
     * @param data the element to insert
     * @return true if insertion successful
     */
    public boolean insert(T data) {
        if (data == null) return false;
        
        int oldSize = size;
        root = insertHelper(root, data);
        return size > oldSize;
    }
    
    private AVLNode<T> insertHelper(AVLNode<T> node, T data) {
        // Standard BST insertion
        if (node == null) {
            size++;
            return new AVLNode<>(data);
        }
        
        int comparison = compare(data, node.data);
        if (comparison < 0) {
            node.left = insertHelper(node.left, data);
        } else if (comparison > 0) {
            node.right = insertHelper(node.right, data);
        } else {
            return node; // Duplicate not allowed
        }
        
        // Update height
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        
        // Get balance factor
        int balance = getBalance(node);
        
        // Perform rotations if unbalanced
        // Left Left Case
        if (balance > 1 && compare(data, node.left.data) < 0) {
            return rightRotate(node);
        }
        
        // Right Right Case
        if (balance < -1 && compare(data, node.right.data) > 0) {
            return leftRotate(node);
        }
        
        // Left Right Case
        if (balance > 1 && compare(data, node.left.data) > 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        
        // Right Left Case
        if (balance < -1 && compare(data, node.right.data) < 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        
        return node;
    }
    
    /**
     * Search for an element in the AVL tree
     * @param data the element to search for
     * @return the element if found, null otherwise
     */
    public T search(T data) {
        return searchHelper(root, data);
    }
    
    private T searchHelper(AVLNode<T> node, T data) {
        if (node == null) return null;
        
        int comparison = compare(data, node.data);
        if (comparison == 0) {
            return node.data;
        } else if (comparison < 0) {
            return searchHelper(node.left, data);
        } else {
            return searchHelper(node.right, data);
        }
    }
    
    /**
     * Remove an element from the AVL tree
     * @param data the element to remove
     * @return true if removal successful
     */
    public boolean remove(T data) {
        if (data == null || root == null) return false;
        
        int oldSize = size;
        root = removeHelper(root, data);
        return size < oldSize;
    }
    
    private AVLNode<T> removeHelper(AVLNode<T> node, T data) {
        if (node == null) return null;
        
        int comparison = compare(data, node.data);
        if (comparison < 0) {
            node.left = removeHelper(node.left, data);
        } else if (comparison > 0) {
            node.right = removeHelper(node.right, data);
        } else {
            // Node to be deleted found
            size--;
            
            if (node.left == null || node.right == null) {
                AVLNode<T> temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    return null;
                } else {
                    return temp;
                }
            } else {
                // Node with two children
                AVLNode<T> temp = getMinValueNode(node.right);
                node.data = temp.data;
                node.right = removeHelper(node.right, temp.data);
                size++; // Compensate for extra decrement in recursive call
            }
        }
        
        // Update height
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        
        // Get balance factor
        int balance = getBalance(node);
        
        // Perform rotations if unbalanced
        // Left Left Case
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }
        
        // Left Right Case
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        
        // Right Right Case
        if (balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }
        
        // Right Left Case
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        
        return node;
    }
    
    /**
     * Get all elements in sorted order (in-order traversal)
     * @return SortedList containing all elements in sorted order
     */
    public SortedList<T> getAllSorted() {
        SortedList<T> sortedList = new SortedList<>(comparator);
        inOrderTraversal(root, sortedList);
        return sortedList;
    }
    
    private void inOrderTraversal(AVLNode<T> node, SortedList<T> list) {
        if (node != null) {
            inOrderTraversal(node.left, list);
            list.add(node.data);
            inOrderTraversal(node.right, list);
        }
    }
    
    /**
     * Get elements within a range (for range queries)
     * @param min minimum value (inclusive)
     * @param max maximum value (inclusive)
     * @return SortedList containing elements in range
     */
    public SortedList<T> getRange(T min, T max) {
        SortedList<T> result = new SortedList<>(comparator);
        getRangeHelper(root, min, max, result);
        return result;
    }
    
    private void getRangeHelper(AVLNode<T> node, T min, T max, SortedList<T> result) {
        if (node == null) return;
        
        if (compare(node.data, min) >= 0 && compare(node.data, max) <= 0) {
            result.add(node.data);
        }
        
        if (compare(node.data, min) > 0) {
            getRangeHelper(node.left, min, max, result);
        }
        
        if (compare(node.data, max) < 0) {
            getRangeHelper(node.right, min, max, result);
        }
    }
    
    /**
     * Check if tree contains an element
     * @param data the element to check
     * @return true if element exists
     */
    public boolean contains(T data) {
        return search(data) != null;
    }
    
    /**
     * Get the number of elements in the tree
     * @return size of the tree
     */
    public int size() {
        return size;
    }
    
    /**
     * Check if tree is empty
     * @return true if tree is empty
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Clear all elements from the tree
     */
    public void clear() {
        root = null;
        size = 0;
    }
    
    // Utility methods
    private int getHeight(AVLNode<T> node) {
        return (node == null) ? 0 : node.height;
    }
    
    private int getBalance(AVLNode<T> node) {
        return (node == null) ? 0 : getHeight(node.left) - getHeight(node.right);
    }
    
    private AVLNode<T> rightRotate(AVLNode<T> y) {
        AVLNode<T> x = y.left;
        AVLNode<T> T2 = x.right;
        
        // Perform rotation
        x.right = y;
        y.left = T2;
        
        // Update heights
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        
        return x;
    }
    
    private AVLNode<T> leftRotate(AVLNode<T> x) {
        AVLNode<T> y = x.right;
        AVLNode<T> T2 = y.left;
        
        // Perform rotation
        y.left = x;
        x.right = T2;
        
        // Update heights
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        
        return y;
    }
    
    private AVLNode<T> getMinValueNode(AVLNode<T> node) {
        AVLNode<T> current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }
    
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
            return "AVL Tree is empty";
        }
        return "AVL Tree (size: " + size + ")\n" + getAllSorted().toString();
    }
}