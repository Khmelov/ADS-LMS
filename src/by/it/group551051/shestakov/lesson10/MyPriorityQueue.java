package by.it.a_khmelev.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private Object[] queue = new Object[11];
    private int size;

    @SuppressWarnings("unchecked")
    private int compare(Object a, Object b) {
        return ((Comparable<? super E>) a).compareTo((E) b);
    }

    private void grow(int minCapacity) {
        int oldCapacity = queue.length;
        int newCapacity = oldCapacity + (oldCapacity < 64 ? oldCapacity + 2 : oldCapacity >> 1);
        if (newCapacity < minCapacity) newCapacity = minCapacity;
        Object[] copy = new Object[newCapacity];
        System.arraycopy(queue, 0, copy, 0, size);
        queue = copy;
    }

    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) >>> 1;
            Object e = queue[parent];
            if (compare(x, e) >= 0) break;
            queue[k] = e;
            k = parent;
        }
        queue[k] = x;
    }

    private void siftDown(int k, E x) {
        int half = size >>> 1;
        while (k < half) {
            int child = (k << 1) + 1;
            Object c = queue[child];
            int right = child + 1;
            if (right < size && compare(c, queue[right]) > 0) {
                child = right;
                c = queue[child];
            }
            if (compare(x, c) <= 0) break;
            queue[k] = c;
            k = child;
        }
        queue[k] = x;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            @SuppressWarnings("unchecked")
            E e = (E) queue[i];
            siftDown(i, e);
        }
    }

    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++) {
                if (o.equals(queue[i])) return i;
            }
        }
        return -1;
    }

    private E removeAt(int i) {
        int s = --size;
        @SuppressWarnings("unchecked")
        E removed = (E) queue[i];
        if (s == i) {
            queue[i] = null;
        } else {
            @SuppressWarnings("unchecked")
            E moved = (E) queue[s];
            queue[s] = null;
            siftDown(i, moved);
            if (queue[i] == moved) {
                siftUp(i, moved);
            }
        }
        return removed;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(queue[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) queue[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        if (size >= queue.length) grow(size + 1);
        if (size == 0) {
            queue[0] = e;
        } else {
            siftUp(size, e);
        }
        size++;
        return true;
    }

    @Override
    public boolean offer(E e) {
        return add(e);
    }

    @Override
    public E remove() {
        E result = poll();
        if (result == null) throw new NoSuchElementException();
        return result;
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        @SuppressWarnings("unchecked")
        E result = (E) queue[0];
        int s = --size;
        @SuppressWarnings("unchecked")
        E x = (E) queue[s];
        queue[s] = null;
        if (s != 0) siftDown(0, x);
        return result;
    }

    @Override
    public E peek() {
        return size == 0 ? null : elementAt(0);
    }

    @Override
    public E element() {
        E result = peek();
        if (result == null) throw new NoSuchElementException();
        return result;
    }

    @SuppressWarnings("unchecked")
    private E elementAt(int i) {
        return (E) queue[i];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i < 0) return false;
        removeAt(i);
        return true;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int cursor;
            int last = -1;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                if (cursor >= size) throw new NoSuchElementException();
                last = cursor;
                return elementAt(cursor++);
            }

            @Override
            public void remove() {
                if (last < 0) throw new IllegalStateException();
                removeAt(last);
                cursor = last;
                last = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        System.arraycopy(queue, 0, result, 0, size);
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        System.arraycopy(queue, 0, a, 0, size);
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
        if (c == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E e : c) {
            add(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == this) {
            clear();
            return true;
        }
        return bulkRemove(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == this) return false;
        return bulkRemove(new RetainPredicate(c));
    }

    @SuppressWarnings("unchecked")
    private boolean bulkRemove(Collection<?> c) {
        int kept = 0;
        boolean changed = false;
        for (int i = 0; i < size; i++) {
            if (c.contains(queue[i])) {
                changed = true;
            } else {
                queue[kept++] = queue[i];
            }
        }
        if (changed) {
            for (int i = kept; i < size; i++) queue[i] = null;
            size = kept;
            heapify();
        }
        return changed;
    }

    private final class RetainPredicate {
        private final Collection<?> c;

        RetainPredicate(Collection<?> c) {
            this.c = c;
        }

        boolean keep(Object o) {
            return c.contains(o);
        }
    }

    private boolean bulkRemove(RetainPredicate predicate) {
        int kept = 0;
        boolean changed = false;
        for (int i = 0; i < size; i++) {
            if (predicate.keep(queue[i])) {
                queue[kept++] = queue[i];
            } else {
                changed = true;
            }
        }
        if (changed) {
            for (int i = kept; i < size; i++) queue[i] = null;
            size = kept;
            heapify();
        }
        return changed;
    }
}
