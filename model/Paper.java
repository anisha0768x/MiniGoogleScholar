package model;

public class Paper {
    public int id;
    public String title;
    public String domain;
    public int year;
    public int citations;
    public String link;

    public Paper(int id, String title, String domain, int year, int citations) {
        this.id = id;
        this.title = title;
        this.domain = domain;
        this.year = year;
        this.citations = citations;
        this.link = ""; // default empty
    }

    public Paper(int id, String title, String domain, int year, int citations, String link) {
        this.id = id;
        this.title = title;
        this.domain = domain;
        this.year = year;
        this.citations = citations;
        this.link = link;
    }

    public String toString() {
        return title + " (" + year + ") - Citations: " + citations;
    }
}