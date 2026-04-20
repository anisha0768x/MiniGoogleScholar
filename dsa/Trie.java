package dsa;

import java.util.*;

public class Trie {

    static class Node {
        Map<Character, Node> children = new HashMap<>();
        List<Integer> paperIds = new ArrayList<>();
        boolean isEnd;
    }

    private Node root = new Node();

    public void insert(String word, int paperId) {

        word = word.toLowerCase();
        Node current = root;

        for(char c : word.toCharArray()) {
            current.children.putIfAbsent(c, new Node());
            current = current.children.get(c);
            current.paperIds.add(paperId);
        }

        current.isEnd = true;
    }

    public List<Integer> search(String prefix) {

        prefix = prefix.toLowerCase();
        Node current = root;

        for(char c : prefix.toCharArray()) {

            if(!current.children.containsKey(c))
                return new ArrayList<>();

            current = current.children.get(c);
        }

        return current.paperIds;
    }
}