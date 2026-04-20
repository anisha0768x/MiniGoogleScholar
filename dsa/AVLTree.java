package dsa;

import model.Paper;
import java.util.*;

public class AVLTree {

    class Node {

        Paper paper;
        int height;

        Node left;
        Node right;

        Node(Paper p) {
            paper = p;
            height = 1;
        }
    }

    private Node root;

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int balance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {

        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    private Node rotateLeft(Node x) {

        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }

    public void insert(Paper p) {
        root = insert(root, p);
    }

    private Node insert(Node node, Paper p) {

        if (node == null)
            return new Node(p);

        if (p.year < node.paper.year)
            node.left = insert(node.left, p);
        else
            node.right = insert(node.right, p);

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = balance(node);

        // Left Left
        if (balance > 1 && p.year < node.left.paper.year)
            return rotateRight(node);

        // Right Right
        if (balance < -1 && p.year > node.right.paper.year)
            return rotateLeft(node);

        // Left Right
        if (balance > 1 && p.year > node.left.paper.year) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Right Left
        if (balance < -1 && p.year < node.right.paper.year) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }


    public List<Paper> getSorted() {

        List<Paper> list = new ArrayList<>();

        inorder(root, list);

        return list;
    }

    private void inorder(Node node, List<Paper> list) {

        if (node == null)
            return;

        inorder(node.left, list);

        list.add(node.paper);

        inorder(node.right, list);
    }
}