package dsa;

import java.util.*;

public class SkipList<T> {

    private static final int MAX_LEVEL = 16;
    private final Random random = new Random();

    class Node {
        T value;
        Node[] next;
        int span;

        Node(T value, int level) {
            this.value = value;
            this.next = new SkipList.Node[level];
        }
    }

    private final Comparator<T> comparator;
    private final Node head = new Node(null, MAX_LEVEL);
    private int level = 1;
    private int size = 0;

    public SkipList(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    private int randomLevel() {
        int lvl = 1;
        while (lvl < MAX_LEVEL && random.nextDouble() < 0.5) {
            lvl++;
        }
        return lvl;
    }

    public void insert(T value) {
        Object[] update = new Object[MAX_LEVEL];
        Node x = head;

        for (int i = level - 1; i >= 0; i--) {
            while (x.next[i] != null && comparator.compare(x.next[i].value, value) < 0) {
                x = x.next[i];
            }
            update[i] = x;
        }

        int lvl = randomLevel();
        if (lvl > level) {
            for (int i = level; i < lvl; i++) update[i] = head;
            level = lvl;
        }

        Node newNode = new Node(value, lvl);
        for (int i = 0; i < lvl; i++) {
            Node prev = (Node) update[i];
            newNode.next[i] = prev.next[i];
            prev.next[i] = newNode;
        }
        size++;
    }

    public boolean remove(T value) {
        Object[] update = new Object[MAX_LEVEL];
        Node x = head;

        for (int i = level - 1; i >= 0; i--) {
            while (x.next[i] != null && comparator.compare(x.next[i].value, value) < 0) {
                x = x.next[i];
            }
            update[i] = x;
        }

        x = x.next[0];
        if (x == null || comparator.compare(x.value, value) != 0) return false;

        for (int i = 0; i < level; i++) {
            Node prev = (Node) update[i];
            if (prev.next[i] != x) break;
            prev.next[i] = x.next[i];
        }

        while (level > 1 && head.next[level - 1] == null) level--;
        size--;
        return true;
    }

    public int rank(T value) {
        Node x = head;
        int rank = 0;
        for (int i = level - 1; i >= 0; i--) {
            while (x.next[i] != null && comparator.compare(x.next[i].value, value) <= 0) {
                x = x.next[i];
                rank++;
            }
        }
        return rank;
    }

//     public T select(int rank) {
//         if (rank < 1 || rank > size) return null;
//         Node x = head;
//         int idx = 0;

//         for (int i = level - 1; i >= 0; i--) {
//             while (x.next[i] != null && idx + 1 <= rank - 1) {
//                 x = x.next[i];
//                 idx++;
//             }
//         }
//         return x.next[0] != null ? x.next[0].value : null;
//     }

//     public int size() {
//         return size;
//     }

//     public List<T> toList() {
//         List<T> list = new ArrayList<>();
//         Node x = head.next[0];
//         while (x != null) {
//             list.add(x.value);
//             x = x.next[0];
//         }
//         return list;
//     }
}