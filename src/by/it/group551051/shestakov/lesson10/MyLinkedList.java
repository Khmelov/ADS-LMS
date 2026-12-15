package by.it.a_khmelev.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E value;
        Node<E> prev;
        Node<E> next;

        Node(E value) {
            this.value = value;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;

    private Node<E> node(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        Node<E> current;
        if (index < size / 2) {
            current = first;
            for (int i = 0; i < index; i++) current = current.next;
        } else {
            current = last;
            for (int i = size - 1; i > index; i--) current = current.prev;
        }
        return current;
    }

    private E unlink(Node<E> node) {
        E value = node.value;
        if (node.prev == null) first = node.next;
        else node.prev.next = node.next;
        if (node.next == null) last = node.prev;
        else node.next.prev = node.prev;
        node.prev = node.next = null;
        node.value = null;
        size--;
        return value;
    }

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = first;
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(current.value);
            current = current.next;
        }
        return sb.append(']').toString();
    }

    @Override
    public void addFirst(E e) {
        Node<E> node = new Node<>(e);
        node.next = first;
        if (first == null) last = node;
        else first.prev = node;
        first = node;
        size++;
    }

    @Override
    public void addLast(E e) {
        Node<E> node = new Node<>(e);
        node.prev = last;
        if (last == null) first = node;
        else last.next = node;
        last = node;
        size++;
    }

    @Override
    public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E removeFirst() {
        if (size == 0) throw new NoSuchElementException();
        return unlink(first);
    }

    @Override
    public E removeLast() {
        if (size == 0) throw new NoSuchElementException();
        return unlink(last);
    }

    @Override
    public E pollFirst() {
        return size == 0 ? null : unlink(first);
    }

    @Override
    public E pollLast() {
        return size == 0 ? null : unlink(last);
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return first.value;
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return last.value;
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : first.value;
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : last.value;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (Node<E> current = first; current != null; current = current.next) {
            if (eq(o, current.value)) {
                unlink(current);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (Node<E> current = last; current != null; current = current.prev) {
            if (eq(o, current.value)) {
                unlink(current);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    public E remove(int index) {
        return unlink(node(index));
    }

    @Override
    public boolean contains(Object o) {
        for (Node<E> current = first; current != null; current = current.next) {
            if (eq(o, current.value)) return true;
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            Node<E> next = first;
            Node<E> lastReturned;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) throw new NoSuchElementException();
                lastReturned = next;
                next = next.next;
                return lastReturned.value;
            }

            @Override
            public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                unlink(lastReturned);
                lastReturned = null;
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            Node<E> next = last;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) throw new NoSuchElementException();
                E value = next.value;
                next = next.prev;
                return value;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> current = first; current != null; current = current.next) {
            result[i++] = current.value;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Node<E> current = first; current != null; current = current.next) {
            a[i++] = (T) current.value;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            addLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Node<E> current = first; current != null; ) {
            Node<E> next = current.next;
            if (c.contains(current.value)) {
                unlink(current);
                changed = true;
            }
            current = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (Node<E> current = first; current != null; ) {
            Node<E> next = current.next;
            if (!c.contains(current.value)) {
                unlink(current);
                changed = true;
            }
            current = next;
        }
        return changed;
    }

    @Override
    public void clear() {
        Node<E> current = first;
        while (current != null) {
            Node<E> next = current.next;
            current.value = null;
            current.prev = current.next = null;
            current = next;
        }
        first = last = null;
        size = 0;
    }
}
