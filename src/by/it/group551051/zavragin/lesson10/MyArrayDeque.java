package by.it.group551051.zavragin.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

@SuppressWarnings("unchecked")
public class MyArrayDeque<E> implements Deque<E> {

    // кольцевой буфер
    private E[] items = (E[]) new Object[16];
    private int head = 0;
    private int size = 0;

    private int index(int i) {
        return (head + i + items.length) % items.length;
    }

    private void grow() {
        if (size < items.length) return;
        E[] bigger = (E[]) new Object[items.length * 2];
        for (int i = 0; i < size; i++) bigger[i] = items[index(i)];
        items = bigger;
        head = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(items[index(i)]);
        }
        return sb.append(']').toString();
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        grow();
        head = index(-1);
        items[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        if (e == null) throw new NullPointerException();
        grow();
        items[index(size)] = e;
        size++;
    }

    @Override public boolean add(E e) { addLast(e); return true; }
    @Override public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override public boolean offerLast(E e) { addLast(e); return true; }
    @Override public boolean offer(E e) { return offerLast(e); }
    @Override public void push(E e) { addFirst(e); }

    @Override public E peekFirst() { return size == 0 ? null : items[head]; }
    @Override public E peekLast() { return size == 0 ? null : items[index(size - 1)]; }
    @Override public E peek() { return peekFirst(); }

    private E required(E e) {
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override public E getFirst() { return required(peekFirst()); }
    @Override public E getLast() { return required(peekLast()); }
    @Override public E element() { return getFirst(); }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E e = items[head];
        items[head] = null;
        head = index(1);
        size--;
        return e;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        int last = index(size - 1);
        E e = items[last];
        items[last] = null;
        size--;
        return e;
    }

    @Override public E poll() { return pollFirst(); }
    @Override public E removeFirst() { return required(pollFirst()); }
    @Override public E removeLast() { return required(pollLast()); }
    @Override public E remove() { return removeFirst(); }
    @Override public E pop() { return removeFirst(); }

    @Override
    public void clear() {
        while (size > 0) pollFirst();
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
                return items[index(next++)];
            }
        };
    }

    // Остальные методы Deque заданием не требуются
    @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
