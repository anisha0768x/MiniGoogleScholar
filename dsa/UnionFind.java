package dsa;

public class UnionFind {

    private int[] parent;

    public UnionFind(int size){

        parent = new int[size];

        for(int i=0;i<size;i++)
            parent[i] = i;
    }

    public int find(int x){

        if(parent[x]==x)
            return x;

        return parent[x] = find(parent[x]);
    }

    public void union(int a,int b){

        int pa = find(a);
        int pb = find(b);

        if(pa!=pb)
            parent[pb] = pa;
    }
}