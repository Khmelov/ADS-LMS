package by.it.group551051.zavragin.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        final int key;
        String value;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;

    // Нисходящий splay: поднимает в корень узел с ключом key или последний посещённый
    private Node splay(Node t, int key) {
        if (t == null) return null;
        Node header = new Node(0, null);
        Node leftMax = header, rightMin = header;
        while (key != t.key) {
            if (key < t.key) {
                if (t.left != null && key < t.left.key) { // zig-zig
                    Node x = t.left;
                    t.left = x.right;
                    x.right = t;
                    t = x;
                }
                if (t.left == null) break;
                rightMin.left = t;
                rightMin = t;
                t = t.left;
            } else {
                if (t.right != null && key > t.right.key) { // zag-zag
                    Node x = t.right;
                    t.right = x.left;
                    x.left = t;
                    t = x;
                }
                if (t.right == null) break;
                leftMax.right = t;
                leftMax = t;
                t = t.right;
            }
        }
        leftMax.right = t.left;
        rightMin.left = t.right;
        t.left = header.right;
        t.right = header.left;
        return t;
    }

    private boolean access(Object key) {
        int k = (Integer) key;
        root = splay(root, k);
        return root != null && root.key == k;
    }

    @Override public boolean containsKey(Object key) { return access(key); }
    @Override public String get(Object key) { return access(key) ? root.value : null; }

    @Override
    public String put(Integer key, String value) {
        if (access(key)) {
            String old = root.value;
            root.value = value;
            return old;
        }
        Node n = new Node(key, value);
        if (root != null) {
            if (key < root.key) {
                n.left = root.left;
                n.right = root;
                root.left = null;
            } else {
                n.right = root.right;
                n.left = root;
                root.right = null;
            }
        }
        root = n;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!access(key)) return null;
        String old = root.value;
        if (root.left == null) {
            root = root.right;
        } else {
            Node right = root.right;
            root = splay(root.left, (Integer) key);
            root.right = right;
        }
        size--;
        return old;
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
        MySplayMap result = new MySplayMap();
        copy(root, result, toKey, true);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        copy(root, result, fromKey, false);
        return result;
    }

    private void copy(Node n, MySplayMap target, int bound, boolean head) {
        if (n == null) return;
        copy(n.left, target, bound, head);
        if (head ? n.key < bound : n.key >= bound) target.put(n.key, n.value);
        copy(n.right, target, bound, head);
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node n = root, best = null, last = null;
        while (n != null) {
            last = n;
            if (n.key < key) {
                best = n;
                n = n.right;
            } else {
                n = n.left;
            }
        }
        if (last != null) root = splay(root, last.key);
        return best == null ? null : best.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node n = root, best = null, last = null;
        while (n != null) {
            last = n;
            if (n.key <= key) {
                best = n;
                n = n.right;
            } else {
                n = n.left;
            }
        }
        if (last != null) root = splay(root, last.key);
        return best == null ? null : best.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node n = root, best = null, last = null;
        while (n != null) {
            last = n;
            if (n.key >= key) {
                best = n;
                n = n.left;
            } else {
                n = n.right;
            }
        }
        if (last != null) root = splay(root, last.key);
        return best == null ? null : best.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node n = root, best = null, last = null;
        while (n != null) {
            last = n;
            if (n.key > key) {
                best = n;
                n = n.left;
            } else {
                n = n.right;
            }
        }
        if (last != null) root = splay(root, last.key);
        return best == null ? null : best.key;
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

    @Override public Map.Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> subMap(Integer from, boolean fromInclusive, Integer to, boolean toInclusive) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> headMap(Integer to, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> tailMap(Integer from, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override public SortedMap<Integer, String> subMap(Integer from, Integer to) { throw new UnsupportedOperationException(); }
}
