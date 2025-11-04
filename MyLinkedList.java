import java.util.Iterator;

/**
 * Linked list implementation of the MyList interface.
 * @author Brian S. Borowski
 * @version 1.0.1 September 23, 2024
 * Modifications: Added toString, add(index,E), remove(index), indexOf, indexesOf, reverse; minor fixes/comments.
 * Modified by: Savannah Crowder
 * Modified version: 1.0.2 (September 30, 2024)
 * */

public class MyLinkedList<E> implements MyList<E> {
    private Node head, tail;
    private int size;

    /**
     * Constructs an empty list.
     */
    public MyLinkedList() {
        head = tail = null;
        size = 0;
    }

    /**
     * Returns the number of elements in this list.
     * @return the number of elements in this list
     */
    public int size() {
        return size;
    }

    /**
     * Returns true if this list contains no elements.
     * @return true if this list contains no elements
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Replaces the element at the specified position in this list with the
     * specified element.
     * @param index    index of the element to return
     * @param element  element to be stored at the specified position
     * @return  the element at the specified position in this list
     * @throws  IndexOutOfBoundsException - if the index is out of range
     *          (index < 0 || index >= size())
     */
    public E set(int index, E element) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", list size: " + size);
        }
        Node p = head;
        for (int i = 0; i < index; i++, p = p.next);
        E oldElement = p.element;
        p.element = element;
        return oldElement;
    }

    /**
     * Returns the element at the specified position in this list.
     * @param index  index of the element to return
     * @return       the element at the specified position in this list
     * @throws       IndexOutOfBoundsException - if the index is out of range
     *               (index < 0 || index >= size())
     */
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", list size: " + size);
        }
        Node p = head;
        for (int i = 0; i < index; i++, p = p.next);
        return p.element;
    }

    /**
     * Appends the specified element to the end of this list.
     * @param element  element to be appended to this list
     * @return true
     */
    public boolean add(E element) {
        Node n = new Node(element);
        if (head == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
        return true;
    }

    /**
     * Removes all the elements from this list.
     */
    public void clear() {
        head = tail = null;
        size = 0;
    }

    public Iterator<E> iterator() {
        return new ListItr();
    }

    private class ListItr implements Iterator<E> {
        private Node current;

        ListItr() {
            current = head;
        }

        @Override
        public boolean hasNext() {
            return current != null;
        }

        @Override
        public E next() {
            E element = current.element;
            current = current.next;
            return element;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    private class Node {
        Node next;
        E element;

        public Node(E element) {
            this.element = element;
        }
    }

    //Turns the whole list into a string, eg. [a, b, c]
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append('[');
        if (size > 0) {
            Node current = head;
            builder.append(current.element.toString());
            current = current.next;
            while (current != null) {
                builder.append(", ").append(current.element.toString());
                current = current.next;
            }
        }
        builder.append(']');
        return builder.toString();
    }

    //Insert a new element at the given position, shifts everything after it over by one
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", list size: " + size);
        }

        Node newNode = new Node(element);

        if (index == 0) {   //Insert at head
            newNode.next = head;
            head = newNode;
            if (size == 0) {
                tail = newNode;
            }
        } else if (index == size) {     //Insert at tail
            if (tail != null) {
                tail.next = newNode;
                tail = newNode;
            }
        } else {    //Insert in middle
            Node prev = head;
            for (int i = 0; i < index - 1; i++) {
                prev = prev.next;
            }
            newNode.next = prev.next;
            prev.next = newNode;
        }
        size++;
    }

    //Remove the element at the given index
    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", list size: " + size);
        }

        E removedElement;

        if (index == 0) {   //Remove head
            removedElement = head.element;
            head = head.next;
            if (size == 1) {
                tail = null;
            }
        } else {    //Remove from middle or tail
            Node prev = head;
            for (int i = 0; i < index - 1; i++) {
                prev = prev.next;
            }
            removedElement = prev.next.element;
            prev.next = prev.next.next;

            if (index == size - 1) {
                tail = prev;
            }
        }
        size--;
        return removedElement;
    }
    //Returns the index of the first spot the element shows up
    public int indexOf(E element) {
        Node current = head;
        for (int i = 0; i < size; i++) {
            if (java.util.Objects.equals(current.element, element)) {
                return i;
            }
            current = current.next;
        }
        return -1;
    }

    // Returns an array with all indexs where the element occurs
    public int[] indexesOf(E element) {
        MyList<Integer> indexes = new MyLinkedList<>();
        Node current = head;
        for (int i = 0; i < size; i++) {
            if (java.util.Objects.equals(current.element, element)) {
                indexes.add(i);
            }
            current = current.next;
        }

        int indexesSize = indexes.size();
        int[] indexesArray = new int[indexesSize];
        Iterator<Integer> iter = indexes.iterator();
        for (int i = 0; i < indexesSize; i++) {
            indexesArray[i] = iter.next();
        }
        return indexesArray;
    }

    //Reverse the whole list, head becomes tail, tail becomes head
    @Override
    public void reverse() {
        Node prev = null, current = head, next;
        tail = head;
        while (current != null) {
            next = current.next;
            current.next = prev;
            prev = current;
            current = next;
        }
        head = prev;
    }
}

