package dsa;

import java.util.*;

public class DAWG {

    static class Node {
        Map<Character, Node> children = new HashMap<>();
        Set<Integer> paperIds = new LinkedHashSet<>();
        boolean end;
    }

    private Node root = new Node();

    public void insert(String word, int paperId) {
        word = word.toLowerCase();
        Node current = root;
        StringBuilder suffixBuilder = new StringBuilder();

        for (char c : word.toCharArray()) {
            suffixBuilder.append(c);
            current.paperIds.add(paperId);
            current.children.putIfAbsent(c, new Node());
            current = current.children.get(c);
            current.paperIds.add(paperId);
        }

        current.end = true;
    }

    public List<Integer> search(String prefix) {
        prefix = prefix.toLowerCase();
        Node current = root;

        for (char c : prefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return Collections.emptyList();
            }
            current = current.children.get(c);
        }

        return new ArrayList<>(current.paperIds);
    }

    public List<Integer> getSuffixMatches(String fragment) {
        fragment = fragment.toLowerCase();
        Set<Integer> result = new LinkedHashSet<>();

        traverse(root, new StringBuilder(), fragment, result);

        return new ArrayList<>(result);
    }

    private void traverse(Node node, StringBuilder path, String fragment, Set<Integer> result) {
        if (node == null) return;

        if (path.toString().contains(fragment)) {
            result.addAll(node.paperIds);
        }

        for (Map.Entry<Character, Node> entry : node.children.entrySet()) {
            path.append(entry.getKey());
            traverse(entry.getValue(), path, fragment, result);
            path.deleteCharAt(path.length() - 1);
        }
    }
}
