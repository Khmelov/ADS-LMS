package by.it.group551051.zavragin.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

@SuppressWarnings("unchecked")
public class MyPriorityQueue<E> implements Queue<E> {

    // двоичная min-куча; порядок элементов совпадает с java.util.PriorityQueue
    private E[] heap = (E[]) new Object[11];
    private int size = 0;

    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) / 2;
            if (compare(x, heap[parent]) >= 0) break;
            heap[k] = heap[parent];
            k = parent;
        }
        heap[k] = x;
    }

    private void siftDown(int k, E x) {
        while (k < size / 2) {
            int child = 2 * k + 1;
            if (child + 1 < size && compare(heap[child], heap[child + 1]) > 0) child++;
            if (compare(x, heap[child]) <= 0) break;
            heap[k] = heap[child];
            k = child;
        }
        heap[k] = x;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(heap[i]);
        }
        return sb.append(']').toString();
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    @Override
    public boolean offer(E e) {
        if (e == null) throw new NullPointerException();
        if (size == heap.length) {
            E[] bigger = (E[]) new Object[size * 2];
            System.arraycopy(heap, 0, bigger, 0, size);
            heap = bigger;
        }
        siftUp(size++, e);
        return true;
    }

    @Override public boolean add(E e) { return offer(e); }
    @Override public E peek() { return size == 0 ? null : heap[0]; }

    @Override
    public E poll() {
        if (size == 0) return null;
        E result = heap[0];
        E last = heap[--size];
        heap[size] = null;
        if (size > 0) siftDown(0, last);
        return result;
    }

    @Override
    public E remove() {
        if (size == 0) throw new NoSuchElementException();
        return poll();
    }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return heap[0];
    }

    private int indexOf(Object o) {
        for (int i = 0; i < size; i++)
            if (heap[i].equals(o)) return i;
        return -1;
    }

    @Override public boolean contains(Object o) { return indexOf(o) >= 0; }

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i < 0) return false;
        E last = heap[--size];
        heap[size] = null;
        if (i < size) {
            siftDown(i, last);
            if (heap[i] == last) siftUp(i, last);
        }
        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        for (E e : c) offer(e);
        return !c.isEmpty();
    }

    @Override public boolean removeAll(Collection<?> c) { return filter(c, false); }
    @Override public boolean retainAll(Collection<?> c) { return filter(c, true); }

    // уплотняем массив за O(n) и заново строим кучу (heapify) за O(n)
    private boolean filter(Collection<?> c, boolean keep) {
        int n = 0;
        for (int i = 0; i < size; i++)
            if (c.contains(heap[i]) == keep) heap[n++] = heap[i];
        if (n == size) return false;
        for (int i = n; i < size; i++) heap[i] = null;
        size = n;
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(i, heap[i]);
        return true;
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
                return heap[next++];
            }
        };
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
