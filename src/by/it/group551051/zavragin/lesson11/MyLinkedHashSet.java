package by.it.group551051.zavragin.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E value;
        Node<E> next, before, after; // next - цепочка коллизий

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private Node<E> head, tail; // порядок добавления
    private int size = 0;

    private static int index(Object o, int length) {
        int h = o == null ? 0 : o.hashCode();
        return (h ^ (h >>> 16)) & (length - 1);
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private void resize() {
        Node<E>[] bigger = (Node<E>[]) new Node[table.length * 2];
        for (Node<E> bucket : table) {
            Node<E> n = bucket;
            while (n != null) {
                Node<E> following = n.next;
                int i = index(n.value, bigger.length);
                n.next = bigger[i];
                bigger[i] = n;
                n = following;
            }
        }
        table = bigger;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        for (Node<E> n = table[index(o, table.length)]; n != null; n = n.next)
            if (same(o, n.value)) return true;
        return false;
    }

    @Override
    public boolean add(E e) {
        if (contains(e)) return false;
        if (size >= table.length * 3 / 4) resize();
        int i = index(e, table.length);
        Node<E> n = new Node<>(e, table[i]);
        table[i] = n;
        n.before = tail;
        if (tail == null) head = n;
        else tail.after = n;
        tail = n;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int i = index(o, table.length);
        Node<E> previous = null;
        for (Node<E> n = table[i]; n != null; previous = n, n = n.next)
            if (same(o, n.value)) {
                if (previous == null) table[i] = n.next;
                else previous.next = n.next;
                if (n.before == null) head = n.after;
                else n.before.after = n.after;
                if (n.after == null) tail = n.before;
                else n.after.before = n.before;
                size--;
                return true;
            }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.after) {
            if (sb.length() > 1) sb.append(", ");
            sb.append(n.value);
        }
        return sb.append(']').toString();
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
                next = next.after;
                return value;
            }
        };
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) changed |= add(e);
        return changed;
    }

    @Override public boolean removeAll(Collection<?> c) { return filter(c, false); }
    @Override public boolean retainAll(Collection<?> c) { return filter(c, true); }

    private boolean filter(Collection<?> c, boolean keep) {
        boolean changed = false;
        for (Node<E> n = head; n != null; n = n.after)
            if (c.contains(n.value) != keep) changed |= remove(n.value);
        return changed;
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
