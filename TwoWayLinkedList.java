import java.util.ListIterator;
import java.util.NoSuchElementException;

// MyList interface (same as before)
interface MyList<E> extends java.lang.Iterable<E> {
    /** Add a new element at the specified index in this list */
    public void add(int index, E e);

    /** Add a new element at the end of this list */
    public boolean add(E e);

    /** Clear the list */
    public void clear();

    /** Return true if this list contains the element */
    public boolean contains(Object e);

    /** Return the element from this list at the specified index */
    public E get(int index);

    /** Return the index of the first matching element in this list.
     *  Return -1 if no match. */
    public int indexOf(Object e);

    /** Return true if this list contains no elements */
    public boolean isEmpty();

    /** Return the index of the last matching element in this list
     *  Return -1 if no match. */
    public int lastIndexOf(E e);

    /** Remove the element at the specified position in this list
     *  Shift any subsequent elements to the left.
     *  Return the element that was removed from the list. */
    public E remove(int index);

    /** Remove the first occurrence of the element e from this list.
     *  Shift any subsequent elements to the left.
     *  Return true if the element was removed. */
    public boolean remove(Object e);

    /** Replace the element at the specified position in this list
     *  with the specified element and returns the new set. */
    public E set(int index, E e);

    /** Return the number of elements in this list */
    public int size();
}

// Doubly Linked List Implementation
public class TwoWayLinkedList<E> implements MyList<E> {
    private Node<E> head, tail;
    private int size = 0;

    /** Create an empty list */
    public TwoWayLinkedList() {
    }

    /** Create a list from an array of objects */
    public TwoWayLinkedList(E[] objects) {
        for (int i = 0; i < objects.length; i++)
            add(objects[i]);
    }

    /** Return the head element in the list */
    public E getFirst() {
        if (size == 0) {
            return null;
        }
        else {
            return head.element;
        }
    }

    /** Return the last element in the list */
    public E getLast() {
        if (size == 0) {
            return null;
        }
        else {
            return tail.element;
        }
    }

    /** Add an element to the beginning of the list */
    public void addFirst(E e) {
        Node<E> newNode = new Node<>(e);
        
        if (head == null) {
            // Empty list
            head = tail = newNode;
        } else {
            // Link new node to current head
            newNode.next = head;
            head.previous = newNode;
            head = newNode;
        }
        size++;
    }

    /** Add an element to the end of the list */
    public void addLast(E e) {
        Node<E> newNode = new Node<>(e);
        
        if (tail == null) {
            // Empty list
            head = tail = newNode;
        } else {
            // Link new node to current tail
            tail.next = newNode;
            newNode.previous = tail;
            tail = newNode;
        }
        size++;
    }

    @Override /** Add a new element at the specified index */
    public void add(int index, E e) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        if (index == 0) {
            addFirst(e);
        }
        else if (index == size) {
            addLast(e);
        }
        else {
            Node<E> current = getNodeAt(index);
            Node<E> newNode = new Node<>(e);
            
            // Insert newNode before current
            newNode.next = current;
            newNode.previous = current.previous;
            current.previous.next = newNode;
            current.previous = newNode;
            
            size++;
        }
    }

    @Override /** Add a new element at the end of this list */
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    /** Remove the head node and return the object that is contained in the removed node */
    public E removeFirst() {
        if (size == 0) {
            return null;
        }
        
        E element = head.element;
        
        if (size == 1) {
            // Only one element
            head = tail = null;
        } else {
            // Multiple elements
            head = head.next;
            head.previous = null;
        }
        
        size--;
        return element;
    }

    /** Remove the last node and return the object that is contained in the removed node */
    public E removeLast() {
        if (size == 0) {
            return null;
        }
        
        E element = tail.element;
        
        if (size == 1) {
            // Only one element
            head = tail = null;
        } else {
            // Multiple elements
            tail = tail.previous;
            tail.next = null;
        }
        
        size--;
        return element;
    }

    @Override /** Remove the element at the specified position in this list */
    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        if (index == 0) {
            return removeFirst();
        }
        else if (index == size - 1) {
            return removeLast();
        }
        else {
            Node<E> nodeToRemove = getNodeAt(index);
            
            // Update links to bypass the node to remove
            nodeToRemove.previous.next = nodeToRemove.next;
            nodeToRemove.next.previous = nodeToRemove.previous;
            
            size--;
            return nodeToRemove.element;
        }
    }

    @Override /** Remove the first occurrence of the element e from this list */
    public boolean remove(Object e) {
        Node<E> current = head;
        
        while (current != null) {
            if (current.element.equals(e)) {
                if (current == head) {
                    removeFirst();
                } else if (current == tail) {
                    removeLast();
                } else {
                    current.previous.next = current.next;
                    current.next.previous = current.previous;
                    size--;
                }
                return true;
            }
            current = current.next;
        }
        
        return false;
    }

    @Override /** Clear the list */
    public void clear() {
        head = tail = null;
        size = 0;
    }

    @Override /** Return true if this list contains the element e */
    public boolean contains(Object e) {
        return indexOf(e) != -1;
    }

    @Override /** Return the element at the specified index */
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        return getNodeAt(index).element;
    }

    /** Helper method to get node at specified index (optimized for doubly linked list) */
    private Node<E> getNodeAt(int index) {
        if (index < size / 2) {
            // Start from head if index is in first half
            Node<E> current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current;
        } else {
            // Start from tail if index is in second half
            Node<E> current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.previous;
            }
            return current;
        }
    }

    @Override /** Return the index of the first matching element in this list. Return -1 if no match. */
    public int indexOf(Object e) {
        Node<E> current = head;
        for (int i = 0; i < size; i++) {
            if (current.element.equals(e)) {
                return i;
            }
            current = current.next;
        }
        return -1;
    }

    @Override /** Return the index of the last matching element in this list. Return -1 if no match. */
    public int lastIndexOf(E e) {
        Node<E> current = tail;
        for (int i = size - 1; i >= 0; i--) {
            if (current.element.equals(e)) {
                return i;
            }
            current = current.previous;
        }
        return -1;
    }

    @Override /** Replace the element at the specified position in this list with the specified element */
    public E set(int index, E e) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        Node<E> node = getNodeAt(index);
        E oldElement = node.element;
        node.element = e;
        return oldElement;
    }

    @Override /** Return the number of elements in this list */
    public int size() {
        return size;
    }

    @Override /** Return true if this list contains no elements */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Return a list iterator starting at the head of the list */
    public ListIterator<E> listIterator() {
        return new TwoWayLinkedListIterator(0);
    }

    /** Return a list iterator starting at the specified index */
    public ListIterator<E> listIterator(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return new TwoWayLinkedListIterator(index);
    }

    @Override /** Override iterator() defined in Iterable */
    public java.util.Iterator<E> iterator() {
        return listIterator();
    }

    @Override /** Override toString() to return elements in the list */
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        Node<E> current = head;
        
        for (int i = 0; i < size; i++) {
            result.append(current.element);
            current = current.next;
            if (i < size - 1) {
                result.append(", ");
            }
        }
        
        result.append("]");
        return result.toString();
    }

    // Inner class for ListIterator implementation
    private class TwoWayLinkedListIterator implements ListIterator<E> {
        private Node<E> current;
        private int currentIndex;
        private Node<E> lastReturned;

        public TwoWayLinkedListIterator(int index) {
            if (index == size) {
                current = null;
            } else {
                current = getNodeAt(index);
            }
            currentIndex = index;
            lastReturned = null;
        }

        @Override
        public boolean hasNext() {
            return currentIndex < size;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            
            lastReturned = current;
            E element = current.element;
            current = current.next;
            currentIndex++;
            return element;
        }

        @Override
        public boolean hasPrevious() {
            return currentIndex > 0;
        }

        @Override
        public E previous() {
            if (!hasPrevious()) {
                throw new NoSuchElementException();
            }
            
            if (current == null) {
                current = tail;
            } else {
                current = current.previous;
            }
            
            currentIndex--;
            lastReturned = current;
            return current.element;
        }

        @Override
        public int nextIndex() {
            return currentIndex;
        }

        @Override
        public int previousIndex() {
            return currentIndex - 1;
        }

        @Override
        public void remove() {
            if (lastReturned == null) {
                throw new IllegalStateException();
            }
            
            if (lastReturned == current) {
                current = current.next;
            } else {
                currentIndex--;
            }
            
            TwoWayLinkedList.this.remove(lastReturned.element);
            lastReturned = null;
        }

        @Override
        public void set(E e) {
            if (lastReturned == null) {
                throw new IllegalStateException();
            }
            lastReturned.element = e;
        }

        @Override
        public void add(E e) {
            TwoWayLinkedList.this.add(currentIndex, e);
            currentIndex++;
            lastReturned = null;
        }
    }

    // Node class with previous pointer
    private static class Node<E> {
        E element;
        Node<E> next;
        Node<E> previous;

        public Node(E element) {
            this.element = element;
        }
    }

    // Test the implementation using the textbook's test case
    public static void main(String[] args) {
        // Create a list for strings
        TwoWayLinkedList<String> list = new TwoWayLinkedList<>();

        // Add elements to the list
        list.add("America"); // Add it to the list
        System.out.println("(1) " + list);

        list.add(0, "Canada"); // Add it to the beginning of the list
        System.out.println("(2) " + list);

        list.add("Russia"); // Add it to the end of the list
        System.out.println("(3) " + list);

        list.addLast("France"); // Add it to the end of the list
        System.out.println("(4) " + list);

        list.add(2, "Germany"); // Add it to the list at index 2
        System.out.println("(5) " + list);

        list.add(5, "Norway"); // Add it to the list at index 5
        System.out.println("(6) " + list);

        list.add(0, "Poland"); // Same as list.addFirst("Poland")
        System.out.println("(7) " + list);

        // Remove elements from the list
        list.remove(0); // Same as list.remove("Poland") in this case
        System.out.println("(8) " + list);

        list.remove(2); // Remove the element at index 2
        System.out.println("(9) " + list);

        list.remove(list.size() - 1); // Remove the last element
        System.out.print("(10) " + list + "\n(11) ");
  
        for (String s: list)
            System.out.print(s.toUpperCase() + " ");

        list.clear();
        System.out.println("\nAfter clearing the list, the list size is " + list.size());
        
        // Additional test to demonstrate ListIterator functionality
        System.out.println("\n=== Additional ListIterator Demo ===");
        list.add("A");
        list.add("B");
        list.add("C");
        
        System.out.println("List: " + list);
        
        ListIterator<String> iter = list.listIterator();
        System.out.print("Forward: ");
        while (iter.hasNext()) {
            System.out.print(iter.next() + " ");
        }
        
        System.out.print("\nBackward: ");
        while (iter.hasPrevious()) {
            System.out.print(iter.previous() + " ");
        }
        System.out.println();
    }
}