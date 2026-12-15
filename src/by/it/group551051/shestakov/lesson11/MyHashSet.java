package by.it.a_khmelev.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node {
        Object value;
        int hash;
        Node next;

        Node(Object value, int hash, Node next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node[] table = new Node[16];
    private int size;

    private static int hash(Object o) {
        return o == null ? 0 : o.hashCode();
    }

    private int index(int hash, int length) {
        return (hash ^ (hash >>> 16)) & (length - 1);
    }

    private void resize() {
        if (size < table.length * 3 / 4) return;
        Node[] old = table;
        Node[] newTable = new Node[old.length * 2];
        for (Node node : old) {
            while (node != null) {
                Node next = node.next;
                int i = index(node.hash, newTable.length);
                node.next = newTable[i];
                newTable[i] = node;
                node = next;
            }
        }
        table = newTable;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        int hash = hash(e);
        int i = index(hash, table.length);
        for (Node node = table[i]; node != null; node = node.next) {
            if (node.hash == hash && (e == node.value || (e != null && e.equals(node.value)))) {
                return false;
            }
        }
        table[i] = new Node(e, hash, table[i]);
        size++;
        resize();
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int hash = hash(o);
        int i = index(hash, table.length);
        Node prev = null;
        for (Node node = table[i]; node != null; prev = node, node = node.next) {
            if (node.hash == hash && (o == node.value || (o != null && o.equals(node.value)))) {
                if (prev == null) table[i] = node.next;
                else prev.next = node.next;
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int hash = hash(o);
        for (Node node = table[index(hash, table.length)]; node != null; node = node.next) {
            if (node.hash == hash && (o == node.value || (o != null && o.equals(node.value)))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node node : table) {
            for (; node != null; node = node.next) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(node.value);
            }
        }
        return sb.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int bucket;
            Node next = advance();
            Node last;

            private Node advance() {
                while (bucket < table.length) {
                    Node node = table[bucket++];
                    if (node != null) return node;
                }
                return null;
            }

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                last = next;
                next = next.next != null ? next.next : advance();
                return (E) last.value;
            }

            @Override
            public void remove() {
                if (last == null) throw new IllegalStateException();
                MyHashSet.this.remove(last.value);
                last = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node node : table) {
            for (; node != null; node = node.next) result[i++] = node.value;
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
        for (Node node : table) {
            for (; node != null; node = node.next) a[i++] = (T) node.value;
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
        for (E e : c) changed |= add(e);
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (Node node : table) {
            for (Node current = node; current != null; ) {
                Node next = current.next;
                if (!c.contains(current.value)) {
                    remove(current.value);
                    changed = true;
                }
                current = next;
            }
        }
        return changed;
    }
}
