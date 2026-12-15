package by.it.a_khmelev.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private Object[] elements = new Object[10];
    private int head;
    private int size;

    private void ensureCapacity() {
        if (size == elements.length) {
            Object[] copy = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                copy[i] = elements[(head + i) % elements.length];
            }
            elements = copy;
            head = 0;
        }
    }

    private int index(int i) {
        return (head + i) % elements.length;
    }

    @SuppressWarnings("unchecked")
    private E elementAt(int i) {
        return (E) elements[index(i)];
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(elementAt(i));
        }
        return sb.append(']').toString();
    }

    @Override
    public void addFirst(E e) {
        ensureCapacity();
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        ensureCapacity();
        elements[index(size)] = e;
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
        return pollFirst();
    }

    @Override
    public E removeLast() {
        if (size == 0) throw new NoSuchElementException();
        return pollLast();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E result = elementAt(0);
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return result;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        E result = elementAt(size - 1);
        elements[index(size - 1)] = null;
        size--;
        return result;
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return elementAt(0);
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return elementAt(size - 1);
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : elementAt(0);
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : elementAt(size - 1);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (int i = 0; i < size; i++) {
            if (eq(o, elementAt(i))) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            if (eq(o, elementAt(i))) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    private void removeAt(int i) {
        if (i < size / 2) {
            for (int j = i; j > 0; j--) {
                elements[index(j)] = elements[index(j - 1)];
            }
            elements[head] = null;
            head = (head + 1) % elements.length;
        } else {
            for (int j = i; j < size - 1; j++) {
                elements[index(j)] = elements[index(j + 1)];
            }
            elements[index(size - 1)] = null;
        }
        size--;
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

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (eq(o, elementAt(i))) return true;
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
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            int cursor = size - 1;

            @Override
            public boolean hasNext() {
                return cursor >= 0;
            }

            @Override
            public E next() {
                if (cursor < 0) throw new NoSuchElementException();
                return elementAt(cursor--);
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elementAt(i);
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) a[i] = (T) elementAt(i);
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
        for (int i = 0; i < size; ) {
            if (c.contains(elementAt(i))) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size; ) {
            if (!c.contains(elementAt(i))) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public void clear() {
        for (int i = 0; i < elements.length; i++) elements[i] = null;
        head = 0;
        size = 0;
    }

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }
}
