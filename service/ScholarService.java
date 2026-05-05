package service;
import java.util.*;
import java.io.*;
import model.*;
import dsa.*;

public class ScholarService {

    private Map<Integer,Paper> papers = new HashMap<>();

    private Trie trie = new Trie();
    private DAWG dawg = new DAWG();
    private SuffixArray suffixArray = new SuffixArray();

    private AVLTree avlTree = new AVLTree();
    private PersistentTree persistentTree = new PersistentTree();
    private List<PersistentTree> snapshotHistory = new ArrayList<>();

    private SkipList<Paper> skipList = new SkipList<>(Comparator.comparingInt(p -> p.id));
    private FibonacciHeap<Paper> citationHeap = new FibonacciHeap<>(Comparator.comparingInt(a -> -getDynamicCitationCount(a.id)));

    private SuccinctBitVector indexBitVector = new SuccinctBitVector(10050);

    private UnionFind unionFind = new UnionFind(10000);

    private CitationGraph citationGraph = new CitationGraph();

    private Map<String,Project> projects = new HashMap<>();

    private Map<Integer,ReadingState> states = new HashMap<>();

    private Deque<Map<String,Project>> projectHistory = new ArrayDeque<>();
    private Deque<Map<Integer,ReadingState>> stateHistory = new ArrayDeque<>();

    public ScholarService() {
        loadProjects();
    }

    private void saveSnapshot(){
        Map<String,Project> projectClone = new HashMap<>();
        for(Map.Entry<String,Project> entry : projects.entrySet()){
            projectClone.put(entry.getKey(), new Project(entry.getValue()));
        }
        projectHistory.push(projectClone);

        stateHistory.push(new HashMap<>(states));
    }

    public boolean rollback(){
        if(projectHistory.isEmpty() || stateHistory.isEmpty()) return false;

        projects = projectHistory.pop();
        states = stateHistory.pop();
        return true;
    }

    public void addPaper(Paper paper){
        papers.put(paper.id,paper);

        trie.insert(paper.title,paper.id);
        trie.insert(paper.domain,paper.id);
        dawg.insert(paper.title,paper.id);
        dawg.insert(paper.domain, paper.id);

        suffixArray.indexPaper(paper.title,paper.id);
        suffixArray.indexPaper(paper.domain,paper.id);

        citationGraph.addPaper(paper.id);

        avlTree.insert(paper);
        persistentTree = persistentTree.insert(paper);
        snapshotHistory.add(persistentTree);

        skipList.insert(paper);
        citationHeap.insert(paper);

        if(paper.id < 10050){
            indexBitVector.set(paper.id);
        }

        states.put(paper.id,ReadingState.TO_READ);
    }

    public List<String> autoComplete(String prefix){
        prefix = prefix.toLowerCase();
        Set<Integer> ids = new LinkedHashSet<>();
        ids.addAll(trie.search(prefix));
        ids.addAll(dawg.search(prefix));

        List<String> titles = new ArrayList<>();
        for(int id : ids){
            Paper p = papers.get(id);
            if(p!=null && titles.size()<10){
                titles.add(p.title);
            }
        }
        return titles;
    }
    public List<String> getDAWGSuggestions(String prefix){
    return dawg.getSuggestions(prefix);
}

    public List<Paper> fuzzySearch(String query){
        return typoTolerantSearch(query);
    }


    public List<Paper> getTopKByFibonacci(int k){
        FibonacciHeap<Paper> heap = new FibonacciHeap<>(Comparator.comparingInt(a -> -getDynamicCitationCount(a.id)));
        for (Paper p : papers.values()) heap.insert(p);

        List<Paper> best = new ArrayList<>();
        for(int i = 0; i < k && !heap.isEmpty(); i++){
            best.add(heap.extractTop());
        }
        return best;
    }

    public int getPaperRankInSkipList(Paper paper){
        return skipList.rank(paper);
    }

    public List<Paper> getAllPapersFromPersistentVersion(int version){
        if(version < 0 || version >= snapshotHistory.size()) return Collections.emptyList();
        return snapshotHistory.get(version).getSorted();
    }

    public int getReadCountUpTo(int id){
        if(id < 0 || id >= 10050) return 0;
        return indexBitVector.rank(id);
    }

    private int levenshteinDistance(String a,String b){
        int n=a.length();
        int m=b.length();
        int[][] dp=new int[n+1][m+1];
        for(int i=0;i<=n;i++) dp[i][0]=i;
        for(int j=0;j<=m;j++) dp[0][j]=j;
        for(int i=1;i<=n;i++){
            for(int j=1;j<=m;j++){
                int cost = a.charAt(i-1)==b.charAt(j-1)?0:1;
                dp[i][j] = Math.min(Math.min(dp[i-1][j]+1, dp[i][j-1]+1), dp[i-1][j-1]+cost);
            }
        }
        return dp[n][m];
    }

    public List<Paper> typoTolerantSearch(String query){
        query=query.toLowerCase();
        List<Paper> result=new ArrayList<>();
        for(Paper p: papers.values()){
           String[] words = p.title.toLowerCase().split("\\s+");

for(String w : words){
    int dist = levenshteinDistance(query, w);
    if(dist <= Math.max(2, query.length()/5)){
        result.add(p);
        break;
    }
}
          
        }
        result.sort((a,b)->Integer.compare(b.year,a.year));
        return result;
    }

   public List<Paper> search(String query) {

    query = query.toLowerCase();

    Set<Integer> ids = new LinkedHashSet<>();

    // Step 1: Trie (fast prefix)
    List<Integer> trieResults = trie.search(query);
    ids.addAll(trieResults);

    // Step 2: If query is long or results are limited → expand using suffix
    if(query.length() >= 4 || ids.size() < 5){
        ids.addAll(suffixArray.search(query));
    }

    // Step 3: Fuzzy fallback
    if(ids.isEmpty()){
        List<Paper> typo = typoTolerantSearch(query);
        if(!typo.isEmpty()) return typo;
    }

    // Step 4: Convert to papers
    List<Paper> result = new ArrayList<>();
    for(int id : ids){
        Paper p = papers.get(id);
        if(p != null) result.add(p);
    }

    result.sort((a,b)->Integer.compare(b.year,a.year));

    return result;
}

    public List<Paper> getTopKByCitations(int k){
        PriorityQueue<Paper> pq = new PriorityQueue<>((a,b)->getDynamicCitationCount(b.id)-getDynamicCitationCount(a.id));
        pq.addAll(papers.values());
        List<Paper> top = new ArrayList<>();
        for(int i=0;i<k && !pq.isEmpty();i++) top.add(pq.poll());
        return top;
    }

    public void addCitation(int from,int to){
        citationGraph.cite(from,to);
    }

    public int getDynamicCitationCount(int id){

        return papers.get(id).citations + citationGraph.getCitationCount(id);
    }

    public List<Paper> topK(int k){

        PriorityQueue<Paper> pq = new PriorityQueue<>(
                (a,b)->getDynamicCitationCount(b.id) - getDynamicCitationCount(a.id)
        );

        pq.addAll(papers.values());

        List<Paper> result = new ArrayList<>();

        for(int i=0;i<k && !pq.isEmpty();i++)
            result.add(pq.poll());

        return result;
    }



    public void createProject(String name){
        saveSnapshot();
        projects.putIfAbsent(name,new Project(name));
        saveProjects();
    }

    public void addToProject(String name,int paperId){

        Project p = projects.get(name);

        if(p==null)
            return;

        Paper paper = papers.get(paperId);

        p.addPaper(paper);

        for(int other:p.getPaperIds()){

            unionFind.union(paperId,other);
        }
        saveProjects();
    }

    public Set<Integer> getProjectPapers(String name){

        Project p = projects.get(name);

        if(p==null)
            return new HashSet<>();

        return p.getPaperIds();
    }

    public Set<String> getProjectNames(){

        return projects.keySet();
    }

    public void saveProjects() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("projects.txt"))) {
            for (Map.Entry<String, Project> entry : projects.entrySet()) {
                writer.println(entry.getKey() + ":" + String.join(",", entry.getValue().getPaperIds().stream().map(String::valueOf).toList()));
            }
        } catch (IOException e) {
            System.err.println("Error saving projects: " + e.getMessage());
        }
    }

    public void loadProjects() {
        try (BufferedReader reader = new BufferedReader(new FileReader("projects.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    String name = parts[0];
                    String[] ids = parts[1].split(",");
                    Project project = new Project(name);
                    for (String id : ids) {
                        try {
                            int paperId = Integer.parseInt(id.trim());
                            Paper paper = papers.get(paperId);
                            if (paper != null) {
                                project.addPaper(paper);
                            }
                        } catch (NumberFormatException e) {
                            // skip invalid id
                        }
                    }
                    projects.put(name, project);
                }
            }
        } catch (IOException e) {
            // file doesn't exist or error, ignore
        }
    }

    public Paper getPaper(int id){
        return papers.get(id);
    }

    public List<Paper> getAllPapers(){
        List<Paper> list = avlTree.getSorted();
        Collections.reverse(list); // newest first
        return list;
    }

    public List<Paper> getPapersByYearAsc(){
        return avlTree.getSorted();
    }

    public List<Paper> getPapersByYearDesc(){
        List<Paper> list = avlTree.getSorted();
        Collections.reverse(list);
        return list;
    }

    public List<Paper> getConnectedComponent(int paperId){
        if(!papers.containsKey(paperId)) return new ArrayList<>();

        int root = unionFind.find(paperId);
        List<Paper> component = new ArrayList<>();
        for(Map.Entry<Integer,Paper> entry : papers.entrySet()){
            if(unionFind.find(entry.getKey()) == root){
                component.add(entry.getValue());
            }
        }
        component.sort((a,b)->Integer.compare(b.year,a.year));
        return component;
    }

    public List<Paper> getPapersByState(ReadingState state){
        List<Paper> list = new ArrayList<>();
        for(int id : papers.keySet()){
            if(getState(id) == state){
                list.add(getPaper(id));
            }
        }
        list.sort((a,b)->Integer.compare(b.year,a.year));
        return list;
    }

    public List<Paper> getOutboundCitations(int id){
        List<Paper> result = new ArrayList<>();
        for(int to: citationGraph.getCitedPapers(id)){
            Paper p = getPaper(to);
            if(p!=null) result.add(p);
        }
        return result;
    }

    public List<Paper> getInboundCitations(int id){
        List<Paper> result = new ArrayList<>();
        for(int from: citationGraph.getCitedByPapers(id)){
            Paper p = getPaper(from);
            if(p!=null) result.add(p);
        }
        return result;
    }

    public List<Paper> getRecommendations(int k){
        return topK(k);
    }

    public Set<String> getDomains(){
        Set<String> domains = new TreeSet<>();
        for(Paper p : papers.values()){
            domains.add(p.domain);
        }
        return domains;
    }
    public void changeState(int paperId,ReadingState state){
        saveSnapshot();
        states.put(paperId,state);
    }

    public ReadingState getState(int paperId){
        return states.getOrDefault(paperId,ReadingState.TO_READ);
    }
}
