package dsa;

import java.util.*;

public class FibonacciHeap<T> {

    static class Node<T> {
        T value;
        int degree;
        boolean mark;
        Node<T> parent;
        Node<T> child;
        Node<T> left;
        Node<T> right;

        Node(T value) {
            this.value = value;
            this.left = this;
            this.right = this;
        }
    }

    private Node<T> min;
    private int size = 0;
    private final Comparator<T> comparator;

    public FibonacciHeap(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    public void insert(T value) {
        Node<T> node = new Node<>(value);
        if (min == null) {
            min = node;
        } else {
            insertIntoRootList(node);
            if (comparator.compare(node.value, min.value) < 0) {
                min = node;
            }
        }
        size++;
    }

    private void insertIntoRootList(Node<T> node) {
        node.left = min;
        node.right = min.right;
        min.right.left = node;
        min.right = node;
    }

    public T extractTop() {
        if (min == null) return null;

        Node<T> z = min;
        if (z.child != null) {
            Node<T> child = z.child;
            do {
                Node<T> next = child.right;
                insertIntoRootList(child);
                child.parent = null;
                child = next;
            } while (child != z.child);
        }

        z.left.right = z.right;
        z.right.left = z.left;

        if (z == z.right) {
            min = null;
        } else {
            min = z.right;
            consolidate();
        }

        size--;
        return z.value;
    }

    private void consolidate() {
        int maxDegree = ((int) Math.floor(Math.log(size) / Math.log(2))) + 2;
        List<Node<T>> auxiliary = new ArrayList<>(Collections.nCopies(maxDegree, null));

        List<Node<T>> nodes = new ArrayList<>();
        Node<T> x = min;
        if (x != null) {
            do {
                nodes.add(x);
                x = x.right;
            } while (x != min);
        }

        for (Node<T> w : nodes) {
            x = w;
            int d = x.degree;
            while (auxiliary.get(d) != null) {
                Node<T> y = auxiliary.get(d);
                if (comparator.compare(x.value, y.value) > 0) {
                    Node<T> tmp = x;
                    x = y;
                    y = tmp;
                }
                link(y, x);
                auxiliary.set(d, null);
                d++;
            }
            auxiliary.set(d, x);
        }

        min = null;
        for (Node<T> node : auxiliary) {
            if (node != null) {
                if (min == null) {
                    min = node;
                    node.left = node;
                    node.right = node;
                } else {
                    insertIntoRootList(node);
                    if (comparator.compare(node.value, min.value) < 0) {
                        min = node;
                    }
                }
            }
        }
    }

    private void link(Node<T> y, Node<T> x) {
        y.left.right = y.right;
        y.right.left = y.left;

        y.parent = x;
        y.left = y;
        y.right = y;

        if (x.child == null) {
            x.child = y;
        } else {
            y.right = x.child;
            y.left = x.child.left;
            x.child.left.right = y;
            x.child.left = y;
        }

        x.degree++;
        y.mark = false;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public T peekTop() {
        return min == null ? null : min.value;
    }
}
