package by.it.group451051.malezh.lesson03;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.*;

//Lesson 3. A_Huffman.
//Постройте оптимальный по суммарной длине беспрефиксный код Хаффмана.

public class A_Huffman {

    static private final Map<Character, String> codes = new TreeMap<>();
    private int nextNodeId = 0;

    public static void main(String[] args) throws FileNotFoundException {
        InputStream inputStream = A_Huffman.class.getResourceAsStream("dataA.txt");
        A_Huffman instance = new A_Huffman();
        String result = instance.encode(inputStream);
        System.out.printf("%d %d\n", codes.size(), result.length());
        for (Map.Entry<Character, String> entry : codes.entrySet()) {
            System.out.printf("%s: %s\n", entry.getKey(), entry.getValue());
        }
        System.out.println(result);
    }

    String encode(InputStream inputStream) throws FileNotFoundException {
        codes.clear();
        nextNodeId = 0;

        Scanner scanner = new Scanner(inputStream);
        if (!scanner.hasNext()) {
            return "";
        }
        String s = scanner.next();

        //1. считаем частоту символов в TreeMap для детерминированного порядка
        Map<Character, Integer> count = new TreeMap<>();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            count.put(ch, count.getOrDefault(ch, 0) + 1);
        }

        //2. переносим все символы в приоритетную очередь в виде листьев
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : count.entrySet()) {
            priorityQueue.add(new LeafNode(entry.getValue(), entry.getKey()));
        }

        //3. строим дерево Хаффмана
        if (priorityQueue.size() == 1) {
            priorityQueue.peek().fillCodes("0");
        } else {
            while (priorityQueue.size() > 1) {
                Node left = priorityQueue.poll();
                Node right = priorityQueue.poll();
                priorityQueue.add(new InternalNode(left, right));
            }
            //4. корень дерева - единственный оставшийся элемент
            priorityQueue.peek().fillCodes("");
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            sb.append(codes.get(s.charAt(i)));
        }
        return sb.toString();
    }

    abstract class Node implements Comparable<Node> {
        private final int frequence;
        private final int id;

        private Node(int frequence) {
            this.frequence = frequence;
            this.id = nextNodeId++;
        }

        abstract void fillCodes(String code);

        @Override
        public int compareTo(Node o) {
            int cmp = Integer.compare(this.frequence, o.frequence);
            return cmp != 0 ? cmp : Integer.compare(this.id, o.id);
        }
    }

    private class InternalNode extends Node {
        Node left;
        Node right;

        InternalNode(Node left, Node right) {
            super(left.frequence + right.frequence);
            this.left = left;
            this.right = right;
        }

        @Override
        void fillCodes(String code) {
            left.fillCodes(code + "0");
            right.fillCodes(code + "1");
        }
    }

    private class LeafNode extends Node {
        char symbol;

        LeafNode(int frequence, char symbol) {
            super(frequence);
            this.symbol = symbol;
        }

        @Override
        void fillCodes(String code) {
            codes.put(this.symbol, code);
        }
    }
}
