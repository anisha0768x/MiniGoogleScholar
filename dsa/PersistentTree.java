package dsa;

import model.Paper;
import java.util.*;

public class PersistentTree {

    static class Node {
        Paper paper;
        Node left;
        Node right;
        int height;

        Node(Paper paper, Node left, Node right, int height) {
            this.paper = paper;
            this.left = left;
            this.right = right;
            this.height = height;
        }
    }

    private final Node root;

    public PersistentTree() {
        this.root = null;
    }

    private PersistentTree(Node root) {
        this.root = root;
    }

    public PersistentTree insert(Paper paper) {
        return new PersistentTree(insert(root, paper));
    }

    private Node insert(Node node, Paper paper) {
        if (node == null) {
            return new Node(paper, null, null, 1);
        }

        if (paper.year < node.paper.year) {
            Node left = insert(node.left, paper);
            return balance(new Node(node.paper, left, node.right, node.height));
        } else {
            Node right = insert(node.right, paper);
            return balance(new Node(node.paper, node.left, right, node.height));
        }
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private Node balance(Node node) {
        int hl = height(node.left);
        int hr = height(node.right);
        int b = hl - hr;

        if (b > 1) {
            if (height(node.left.left) >= height(node.left.right)) {
                return rotateRight(node);
            } else {
                return rotateLeftRight(node);
            }
        }

        if (b < -1) {
            if (height(node.right.right) >= height(node.right.left)) {
                return rotateLeft(node);
            } else {
                return rotateRightLeft(node);
            }
        }

        node.height = 1 + Math.max(hl, hr);
        return node;
    }

    private Node rotateRight(Node x) {
        Node y = x.left;
        Node newLeft = y.right;

        Node newX = new Node(x.paper, newLeft, x.right, x.height);
        Node newY = new Node(y.paper, y.left, newX, y.height);

        newX.height = 1 + Math.max(height(newX.left), height(newX.right));
        newY.height = 1 + Math.max(height(newY.left), height(newY.right));

        return newY;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node newRight = y.left;

        Node newX = new Node(x.paper, x.left, newRight, x.height);
        Node newY = new Node(y.paper, newX, y.right, y.height);

        newX.height = 1 + Math.max(height(newX.left), height(newX.right));
        newY.height = 1 + Math.max(height(newY.left), height(newY.right));

        return newY;
    }

    private Node rotateLeftRight(Node x) {
        Node l = rotateLeft(x.left);
        Node newX = new Node(x.paper, l, x.right, x.height);
        return rotateRight(newX);
    }

    private Node rotateRightLeft(Node x) {
        Node r = rotateRight(x.right);
        Node newX = new Node(x.paper, x.left, r, x.height);
        return rotateLeft(newX);
    }

    public List<Paper> getSorted() {
        List<Paper> list = new ArrayList<>();
        inorder(root, list);
        return list;
    }

    private void inorder(Node node, List<Paper> list) {
        if (node == null) return;
        inorder(node.left, list);
        list.add(node.paper);
        inorder(node.right, list);
    }
}
