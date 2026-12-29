package by.it.group551051.zavragin.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E value;
        Node<E> prev, next;

        Node(E value) {
            this.value = value;
        }
    }

    private Node<E> head, tail;
    private int size = 0;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.next) {
            if (n != head) sb.append(", ");
            sb.append(n.value);
        }
        return sb.append(']').toString();
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public void addFirst(E e) {
        Node<E> n = new Node<>(e);
        n.next = head;
        if (head == null) tail = n;
        else head.prev = n;
        head = n;
        size++;
    }

    @Override
    public void addLast(E e) {
        Node<E> n = new Node<>(e);
        n.prev = tail;
        if (tail == null) head = n;
        else tail.next = n;
        tail = n;
        size++;
    }

    private E unlink(Node<E> n) {
        if (n.prev == null) head = n.next;
        else n.prev.next = n.next;
        if (n.next == null) tail = n.prev;
        else n.next.prev = n.prev;
        size--;
        return n.value;
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    public E remove(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException("Index: " + index);
        Node<E> n = head;
        while (index-- > 0) n = n.next;
        return unlink(n);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (Node<E> n = head; n != null; n = n.next)
            if (same(o, n.value)) {
                unlink(n);
                return true;
            }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (Node<E> n = tail; n != null; n = n.prev)
            if (same(o, n.value)) {
                unlink(n);
                return true;
            }
        return false;
    }

    @Override public boolean remove(Object o) { return removeFirstOccurrence(o); }
    @Override public boolean add(E e) { addLast(e); return true; }
    @Override public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override public boolean offerLast(E e) { addLast(e); return true; }
    @Override public boolean offer(E e) { return offerLast(e); }
    @Override public void push(E e) { addFirst(e); }

    @Override public E peekFirst() { return head == null ? null : head.value; }
    @Override public E peekLast() { return tail == null ? null : tail.value; }
    @Override public E peek() { return peekFirst(); }

    @Override
    public E getFirst() {
        if (head == null) throw new NoSuchElementException();
        return head.value;
    }

    @Override
    public E getLast() {
        if (tail == null) throw new NoSuchElementException();
        return tail.value;
    }

    @Override public E element() { return getFirst(); }
    @Override public E pollFirst() { return head == null ? null : unlink(head); }
    @Override public E pollLast() { return tail == null ? null : unlink(tail); }
    @Override public E poll() { return pollFirst(); }

    @Override
    public E removeFirst() {
        if (head == null) throw new NoSuchElementException();
        return unlink(head);
    }

    @Override
    public E removeLast() {
        if (tail == null) throw new NoSuchElementException();
        return unlink(tail);
    }

    @Override public E remove() { return removeFirst(); }
    @Override public E pop() { return removeFirst(); }

    @Override
    public void clear() {
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        for (Node<E> n = head; n != null; n = n.next)
            if (same(o, n.value)) return true;
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> next = head;

            public boolean hasNext() {
                return next != null;
            }

            public E next() {
                if (next == null) throw new NoSuchElementException();
                E value = next.value;
                next = next.next;
                return value;
            }
        };
    }

    // Остальные методы Deque заданием не требуются
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
