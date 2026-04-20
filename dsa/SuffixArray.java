package dsa;
import java.util.*;
public class SuffixArray {

    private Map<String,Set<Integer>> index = new HashMap<>();

    public void indexPaper(String text,int id){

        text = text.toLowerCase();

        for(int i=0;i<text.length();i++){

            String suffix = text.substring(i);

            index.computeIfAbsent(suffix,k->new HashSet<>()).add(id);
        }
    }

    public Set<Integer> search(String word){

        word = word.toLowerCase();

        Set<Integer> result = new HashSet<>();

        for(String s:index.keySet()){

            if(s.startsWith(word))
                result.addAll(index.get(s));
        }

        return result;
    }
}