package by.it.a_khmelev.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Entry {
        Object value;
        int hash;
        Entry next;
        Entry before;
        Entry after;

        Entry(Object value, int hash) {
            this.value = value;
            this.hash = hash;
        }
    }

    private Entry[] table = new Entry[16];
    private Entry head;
    private Entry tail;
    private int size;

    private static int hash(Object o) {
        return o == null ? 0 : o.hashCode();
    }

    private int index(int hash, int length) {
        return (hash ^ (hash >>> 16)) & (length - 1);
    }

    private void resize() {
        if (size < table.length * 3 / 4) return;
        Entry[] newTable = new Entry[table.length * 2];
        for (Entry entry = head; entry != null; entry = entry.after) {
            int i = index(entry.hash, newTable.length);
            entry.next = newTable[i];
            newTable[i] = entry;
        }
        table = newTable;
    }

    private Entry find(Object o) {
        int hash = hash(o);
        for (Entry entry = table[index(hash, table.length)]; entry != null; entry = entry.next) {
            if (entry.hash == hash && (o == entry.value || (o != null && o.equals(entry.value)))) {
                return entry;
            }
        }
        return null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (find(e) != null) return false;
        int hash = hash(e);
        int i = index(hash, table.length);
        Entry entry = new Entry(e, hash);
        entry.next = table[i];
        table[i] = entry;
        entry.before = tail;
        if (tail == null) head = entry;
        else tail.after = entry;
        tail = entry;
        size++;
        resize();
        return true;
    }

    @Override
    public boolean remove(Object o) {
        Entry entry = find(o);
        if (entry == null) return false;
        int i = index(entry.hash, table.length);
        Entry prev = null;
        for (Entry current = table[i]; current != null; prev = current, current = current.next) {
            if (current == entry) {
                if (prev == null) table[i] = current.next;
                else prev.next = current.next;
                break;
            }
        }
        if (entry.before == null) head = entry.after;
        else entry.before.after = entry.after;
        if (entry.after == null) tail = entry.before;
        else entry.after.before = entry.before;
        size--;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return find(o) != null;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Entry entry = head; entry != null; entry = entry.after) {
            if (!first) sb.append(", ");
            first = false;
            sb.append(entry.value);
        }
        return sb.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            Entry next = head;
            Entry last;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                last = next;
                next = next.after;
                return (E) last.value;
            }

            @Override
            public void remove() {
                if (last == null) throw new IllegalStateException();
                MyLinkedHashSet.this.remove(last.value);
                last = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry entry = head; entry != null; entry = entry.after) result[i++] = entry.value;
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Entry entry = head; entry != null; entry = entry.after) a[i++] = (T) entry.value;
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
        for (Entry entry = head; entry != null; ) {
            Entry next = entry.after;
            if (!c.contains(entry.value)) {
                remove(entry.value);
                changed = true;
            }
            entry = next;
        }
        return changed;
    }
}
