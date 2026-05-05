package dsa;

import java.util.*;

public class DAWG {

    static class Node {
        Map<Character, Node> children = new HashMap<>();
        boolean isEnd;
        Set<Integer> paperIds = new LinkedHashSet<>();
    }

    private Node root = new Node();

    // Insert WORD BY WORD (IMPORTANT FIX)
    public void insert(String text, int paperId) {
        text = text.toLowerCase();
        String[] words = text.split("\\s+");

        for (String word : words) {
            Node current = root;

            for (char c : word.toCharArray()) {
                current.children.putIfAbsent(c, new Node());
                current = current.children.get(c);
                current.paperIds.add(paperId);
            }

            current.isEnd = true;
        }
    }

    // Prefix search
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

    // Auto-complete suggestions (important feature)
    public List<String> getSuggestions(String prefix) {
        prefix = prefix.toLowerCase();
        Node current = root;

        for (char c : prefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return Collections.emptyList();
            }
            current = current.children.get(c);
        }

        List<String> results = new ArrayList<>();
        dfs(current, new StringBuilder(prefix), results);
        return results;
    }

    private void dfs(Node node, StringBuilder path, List<String> results) {
        if (node == null || results.size() > 10) return;

        if (node.isEnd) {
            results.add(path.toString());
        }

        for (Map.Entry<Character, Node> entry : node.children.entrySet()) {
            path.append(entry.getKey());
            dfs(entry.getValue(), path, results);
            path.deleteCharAt(path.length() - 1);
        }
    }
}