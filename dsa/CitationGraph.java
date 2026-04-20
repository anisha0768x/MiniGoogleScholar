package dsa;

import java.util.*;

public class CitationGraph {

    private Map<Integer,List<Integer>> graph = new HashMap<>();
    private Map<Integer,List<Integer>> reverseGraph = new HashMap<>();

    private Map<Integer,Integer> citations = new HashMap<>();

    public void addPaper(int id){
        graph.putIfAbsent(id,new ArrayList<>());
        reverseGraph.putIfAbsent(id,new ArrayList<>());
        citations.putIfAbsent(id,0);
    }

    public void cite(int from,int to){
        graph.get(from).add(to);
        reverseGraph.get(to).add(from);
        citations.put(to,citations.getOrDefault(to,0)+1);
    }

    public int getCitationCount(int id){
        return citations.getOrDefault(id,0);
    }

    public List<Integer> getCitedPapers(int id){
        return Collections.unmodifiableList(graph.getOrDefault(id,new ArrayList<>()));
    }

    public List<Integer> getCitedByPapers(int id){
        return Collections.unmodifiableList(reverseGraph.getOrDefault(id,new ArrayList<>()));
    }
}