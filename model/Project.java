package model;

import java.util.*;

public class Project {

    private String name;

    private Set<Integer> paperIds;

    public Project(String name){

        this.name = name;

        this.paperIds = new HashSet<>();
    }

    public Project(Project other){
        this.name = other.name;
        this.paperIds = new HashSet<>(other.paperIds);
    }

    public void addPaper(Paper p){

        if(p == null) return;

        if(!paperIds.contains(p.id)){

            paperIds.add(p.id);
        }
    }

    public Set<Integer> getPaperIds(){

        return paperIds;
    }
    public String getName(){

        return name;
    }

    @Override
    public String toString(){

        return name + " (" + paperIds.size() + " papers)";
    }
}