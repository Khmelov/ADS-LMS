package by.it.group551051.zavragin.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

// Левостороннее красно-чёрное дерево (LLRB, Р. Седжвик)
public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        boolean color = RED;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;
    private String previous;

    private static boolean isRed(Node n) {
        return n != null && n.color == RED;
    }

    private static Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.color = h.color;
        h.color = RED;
        return x;
    }

    private static Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.color = h.color;
        h.color = RED;
        return x;
    }

    private static void flip(Node h) {
        h.color = !h.color;
        h.left.color = !h.left.color;
        h.right.color = !h.right.color;
    }

    private static Node balance(Node h) {
        if (isRed(h.right) && !isRed(h.left)) h = rotateLeft(h);
        if (isRed(h.left) && isRed(h.left.left)) h = rotateRight(h);
        if (isRed(h.left) && isRed(h.right)) flip(h);
        return h;
    }

    private Node find(Object key) {
        int k = (Integer) key;
        Node n = root;
        while (n != null && n.key != k) n = k < n.key ? n.left : n.right;
        return n;
    }

    @Override public boolean containsKey(Object key) { return find(key) != null; }

    @Override
    public String get(Object key) {
        Node n = find(key);
        return n == null ? null : n.value;
    }

    @Override
    public String put(Integer key, String value) {
        previous = null;
        root = put(root, key, value);
        root.color = BLACK;
        return previous;
    }

    private Node put(Node h, int key, String value) {
        if (h == null) {
            size++;
            return new Node(key, value);
        }
        if (key < h.key) h.left = put(h.left, key, value);
        else if (key > h.key) h.right = put(h.right, key, value);
        else {
            previous = h.value;
            h.value = value;
        }
        return balance(h);
    }

    private static Node moveRedLeft(Node h) {
        flip(h);
        if (isRed(h.right.left)) {
            h.right = rotateRight(h.right);
            h = rotateLeft(h);
            flip(h);
        }
        return h;
    }

    private static Node moveRedRight(Node h) {
        flip(h);
        if (isRed(h.left.left)) {
            h = rotateRight(h);
            flip(h);
        }
        return h;
    }

    @Override
    public String remove(Object key) {
        Node n = find(key);
        if (n == null) return null;
        String old = n.value;
        if (!isRed(root.left) && !isRed(root.right)) root.color = RED;
        root = remove(root, n.key);
        if (root != null) root.color = BLACK;
        size--;
        return old;
    }

    private Node remove(Node h, int key) {
        if (key < h.key) {
            if (!isRed(h.left) && !isRed(h.left.left)) h = moveRedLeft(h);
            h.left = remove(h.left, key);
        } else {
            if (isRed(h.left)) h = rotateRight(h);
            if (key == h.key && h.right == null) return null;
            if (!isRed(h.right) && !isRed(h.right.left)) h = moveRedRight(h);
            if (key == h.key) {
                Node min = h.right;
                while (min.left != null) min = min.left;
                h.key = min.key;
                h.value = min.value;
                h.right = removeMin(h.right);
            } else {
                h.right = remove(h.right, key);
            }
        }
        return balance(h);
    }

    private Node removeMin(Node h) {
        if (h.left == null) return null;
        if (!isRed(h.left) && !isRed(h.left.left)) h = moveRedLeft(h);
        h.left = removeMin(h.left);
        return balance(h);
    }

    @Override public Comparator<? super Integer> comparator() { return null; }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }

    // headMap/tailMap возвращают копию, а не "живое" представление
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        copy(root, result, toKey, true);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        copy(root, result, fromKey, false);
        return result;
    }

    private void copy(Node n, MyRbMap target, int bound, boolean head) {
        if (n == null) return;
        copy(n.left, target, bound, head);
        if (head ? n.key < bound : n.key >= bound) target.put(n.key, n.value);
        copy(n.right, target, bound, head);
    }

    @Override public SortedMap<Integer, String> subMap(Integer from, Integer to) { throw new UnsupportedOperationException(); }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, Object value) {
        if (n == null) return false;
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValue(n.left, value) || containsValue(n.right, value);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        print(root, sb);
        return sb.append('}').toString();
    }

    private void print(Node n, StringBuilder sb) {
        if (n == null) return;
        print(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append('=').append(n.value);
        print(n.right, sb);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    // Представления заданием не требуются
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
