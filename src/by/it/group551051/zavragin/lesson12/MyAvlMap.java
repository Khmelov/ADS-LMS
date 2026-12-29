package by.it.group551051.zavragin.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        final int key;
        String value;
        int height = 1;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;
    private String previous; // значение, заменённое или удалённое последней операцией

    private static int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private static void update(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private static Node rotateRight(Node n) {
        Node l = n.left;
        n.left = l.right;
        l.right = n;
        update(n);
        update(l);
        return l;
    }

    private static Node rotateLeft(Node n) {
        Node r = n.right;
        n.right = r.left;
        r.left = n;
        update(n);
        update(r);
        return r;
    }

    private static Node balance(Node n) {
        update(n);
        int diff = height(n.left) - height(n.right);
        if (diff > 1) {
            if (height(n.left.left) < height(n.left.right)) n.left = rotateLeft(n.left);
            return rotateRight(n);
        }
        if (diff < -1) {
            if (height(n.right.right) < height(n.right.left)) n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
        return n;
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
        return previous;
    }

    private Node put(Node n, int key, String value) {
        if (n == null) {
            size++;
            return new Node(key, value);
        }
        if (key < n.key) n.left = put(n.left, key, value);
        else if (key > n.key) n.right = put(n.right, key, value);
        else {
            previous = n.value;
            n.value = value;
        }
        return balance(n);
    }

    @Override
    public String remove(Object key) {
        Node n = find(key);
        if (n == null) return null;
        String old = n.value;
        root = remove(root, n.key);
        size--;
        return old;
    }

    private Node remove(Node n, int key) {
        if (key < n.key) n.left = remove(n.left, key);
        else if (key > n.key) n.right = remove(n.right, key);
        else {
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node min = n.right;
            while (min.left != null) min = min.left;
            min.right = removeMin(n.right);
            min.left = n.left;
            n = min;
        }
        return balance(n);
    }

    private Node removeMin(Node n) {
        if (n.left == null) return n.right;
        n.left = removeMin(n.left);
        return balance(n);
    }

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
