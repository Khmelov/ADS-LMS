package by.it.group551051.zavragin.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyTreeSet<E> implements Set<E> {

    // отсортированный массив + бинарный поиск
    private E[] items = (E[]) new Object[16];
    private int size = 0;

    // индекс элемента либо -(место вставки) - 1
    private int find(Object o) {
        int low = 0, high = size - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int cmp = ((Comparable<Object>) items[mid]).compareTo(o);
            if (cmp < 0) low = mid + 1;
            else if (cmp > 0) high = mid - 1;
            else return mid;
        }
        return -low - 1;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public boolean contains(Object o) { return find(o) >= 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) items[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int i = find(e);
        if (i >= 0) return false;
        i = -i - 1;
        if (size == items.length) {
            E[] bigger = (E[]) new Object[size * 2];
            System.arraycopy(items, 0, bigger, 0, size);
            items = bigger;
        }
        System.arraycopy(items, i, items, i + 1, size - i);
        items[i] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int i = find(o);
        if (i < 0) return false;
        System.arraycopy(items, i + 1, items, i, size - i - 1);
        items[--size] = null;
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(items[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int next = 0;

            public boolean hasNext() {
                return next < size;
            }

            public E next() {
                if (next >= size) throw new NoSuchElementException();
                return items[next++];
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
        int n = 0;
        for (int i = 0; i < size; i++)
            if (c.contains(items[i]) == keep) items[n++] = items[i];
        boolean changed = n != size;
        for (int i = n; i < size; i++) items[i] = null;
        size = n;
        return changed;
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
