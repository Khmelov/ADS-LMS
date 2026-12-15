package by.it.a_khmelev.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        int height = 1;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    private static int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private static void update(Node node) {
        node.height = Math.max(height(node.left), height(node.right)) + 1;
    }

    private static Node rotateRight(Node node) {
        Node left = node.left;
        node.left = left.right;
        left.right = node;
        update(node);
        update(left);
        return left;
    }

    private static Node rotateLeft(Node node) {
        Node right = node.right;
        node.right = right.left;
        right.left = node;
        update(node);
        update(right);
        return right;
    }

    private static Node balance(Node node) {
        update(node);
        int factor = height(node.left) - height(node.right);
        if (factor > 1) {
            if (height(node.left.left) < height(node.left.right)) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (factor < -1) {
            if (height(node.right.right) < height(node.right.left)) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node find(int key) {
        Node current = root;
        while (current != null) {
            if (key < current.key) current = current.left;
            else if (key > current.key) current = current.right;
            else return current;
        }
        return null;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value);
        if (key < node.key) node.left = insert(node.left, key, value);
        else if (key > node.key) node.right = insert(node.right, key, value);
        else node.value = value;
        return balance(node);
    }

    private Node delete(Node node, int key) {
        if (node == null) return null;
        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node min = node.right;
            while (min.left != null) min = min.left;
            node.key = min.key;
            node.value = min.value;
            node.right = delete(node.right, min.key);
        }
        return balance(node);
    }

    private void fill(StringBuilder sb, Node node, boolean[] first) {
        if (node == null) return;
        fill(sb, node.left, first);
        if (!first[0]) sb.append(", ");
        first[0] = false;
        sb.append(node.key).append('=').append(node.value);
        fill(sb, node.right, first);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        fill(sb, root, new boolean[]{true});
        return sb.append('}').toString();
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
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return find((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == null) return false;
        if (value == null ? node.value == null : value.equals(node.value)) return true;
        return containsValue(node.left, value) || containsValue(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        Node existing = find(key);
        String old = existing == null ? null : existing.value;
        if (existing == null) {
            root = insert(root, key, value);
            size++;
        } else {
            existing.value = value;
        }
        return old;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = find((Integer) key);
        if (node == null) return null;
        String old = node.value;
        root = delete(root, (Integer) key);
        size--;
        return old;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    private void collect(Node node, MySplayMap target, Integer from, boolean fromInclusive,
                         Integer to, boolean toInclusive) {
        if (node == null) return;
        boolean aboveFrom = from == null || node.key > from || (fromInclusive && node.key == from);
        boolean belowTo = to == null || node.key < to || (toInclusive && node.key == to);
        if (aboveFrom && belowTo) target.put(node.key, node.value);
        if (aboveFrom) collect(node.left, target, from, fromInclusive, to, toInclusive);
        if (belowTo) collect(node.right, target, from, fromInclusive, to, toInclusive);
    }

    private static class SimpleEntry implements Map.Entry<Integer, String> {
        private final Integer key;
        private String value;

        SimpleEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Integer getKey() {
            return key;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String setValue(String value) {
            String old = this.value;
            this.value = value;
            return old;
        }
    }

    private Node firstNode() {
        Node node = root;
        while (node != null && node.left != null) node = node.left;
        return node;
    }

    private Node lastNode() {
        Node node = root;
        while (node != null && node.right != null) node = node.right;
        return node;
    }

    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MySplayMap result = new MySplayMap();
        collect(root, result, fromKey, true, toKey, false);
        return result;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        collect(root, result, null, true, toKey, false);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        collect(root, result, fromKey, true, null, true);
        return result;
    }

    @Override
    public Integer firstKey() {
        Node node = firstNode();
        if (node == null) throw new NoSuchElementException();
        return node.key;
    }

    @Override
    public Integer lastKey() {
        Node node = lastNode();
        if (node == null) throw new NoSuchElementException();
        return node.key;
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        Integer result = lowerKey(key);
        return result == null ? null : new SimpleEntry(result, get(result));
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node current = root;
        Integer result = null;
        while (current != null) {
            if (current.key < key) {
                result = current.key;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        return result;
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        Integer result = floorKey(key);
        return result == null ? null : new SimpleEntry(result, get(result));
    }

    @Override
    public Integer floorKey(Integer key) {
        Node current = root;
        Integer result = null;
        while (current != null) {
            if (current.key <= key) {
                result = current.key;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        return result;
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        Integer result = ceilingKey(key);
        return result == null ? null : new SimpleEntry(result, get(result));
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node current = root;
        Integer result = null;
        while (current != null) {
            if (current.key >= key) {
                result = current.key;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return result;
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        Integer result = higherKey(key);
        return result == null ? null : new SimpleEntry(result, get(result));
    }

    @Override
    public Integer higherKey(Integer key) {
        Node current = root;
        Integer result = null;
        while (current != null) {
            if (current.key > key) {
                result = current.key;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return result;
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        Node node = firstNode();
        return node == null ? null : new SimpleEntry(node.key, node.value);
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        Node node = lastNode();
        return node == null ? null : new SimpleEntry(node.key, node.value);
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        Node node = firstNode();
        if (node == null) return null;
        Map.Entry<Integer, String> result = new SimpleEntry(node.key, node.value);
        remove(node.key);
        return result;
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        Node node = lastNode();
        if (node == null) return null;
        Map.Entry<Integer, String> result = new SimpleEntry(node.key, node.value);
        remove(node.key);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        MySplayMap result = new MySplayMap();
        collect(root, result, fromKey, fromInclusive, toKey, toInclusive);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        collect(root, result, null, true, toKey, inclusive);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        collect(root, result, fromKey, inclusive, null, true);
        return result;
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}
