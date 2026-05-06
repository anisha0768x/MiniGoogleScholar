package ui;

import service.*;
import model.*;

import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ScholarGUI extends JFrame {

    private ScholarService service;

    private JTextField searchField;
    private DefaultListModel<String> paperModel;
    private JList<String> paperList;

    private DefaultListModel<String> projectModel;
    private JList<String> projectList;

    private DefaultListModel<String> recModel;
    private JList<String> recList;

    private DefaultListModel<String> readingModel;
    private DefaultListModel<String> citedModel;
    private DefaultListModel<String> rejectedModel;

    private JComboBox<String> sortByCombo;
    private JComboBox<String> yearCombo;
    private JComboBox<String> domainCombo;
    private JComboBox<String> avlSortCombo;

    private JEditorPane detailArea;

    private List<Paper> currentResults;
    private int selectedPaperId = -1;

    public ScholarGUI(ScholarService service) {
        this.service = service;

        setTitle("Mini Google Scholar");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        setJMenuBar(createMenuBar());
        createTopBar();
        createLeftSidebar();
        createCenterResults();
        createRightSidebar();
        createBottomControls();

        loadInitialData();

        setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu file = new JMenu("File");
        file.add(new JMenuItem("Exit")).addActionListener(e -> System.exit(0));

        JMenu edit = new JMenu("Edit");
        JMenu projects = new JMenu("Projects");
        JMenu citations = new JMenu("Citations");
        JMenu help = new JMenu("Help");
        help.add(new JMenuItem("About")).addActionListener(e -> JOptionPane.showMessageDialog(this, "Mini Google Scholar v1.0"));

        menuBar.add(file);
        menuBar.add(edit);
        menuBar.add(projects);
        menuBar.add(citations);
        menuBar.add(help);

        return menuBar;
    }

private void createTopBar() {
    JPanel top = new JPanel();
    top.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 4));
    top.setBackground(new Color(248, 248, 248));

    JLabel logo = new JLabel("<html><span style='color:#4285F4;'>M</span><span style='color:#DB4437;'>i</span><span style='color:#F4B400;'>n</span><span style='color:#0F9D58;'>i</span> <span style='color:#4285F4;'>S</span><span style='color:#DB4437;'>c</span><span style='color:#F4B400;'>h</span><span style='color:#0F9D58;'>o</span><span style='color:#4285F4;'>l</span><span style='color:#DB4437;'>a</span><span style='color:#F4B400;'>r</span></html>");
    logo.setFont(new Font("Arial", Font.BOLD, 5));

    searchField = new JTextField(18);

    JButton searchBtn = new JButton("Search");
    JButton topCitationBtn = new JButton("Top Cite");
    JButton compBtn = new JButton("Component");
    JButton clearBtn = new JButton("Clear");
    JButton dawgBtn = new JButton("Suggest");
    JButton heapBtn = new JButton("FibHeap");
    JButton skipBtn = new JButton("SkipRank");

    JTextField versionField = new JTextField(2);
    JButton versionBtn = new JButton("Version");

    avlSortCombo = new JComboBox<>(new String[]{
            "AVL: None",
            "AVL: Year Asc",
            "AVL: Year Desc"
    });

    Dimension smallBtn = new Dimension(70, 28);

    for (AbstractButton b : new AbstractButton[]{
            searchBtn,
            topCitationBtn,
            compBtn,
            clearBtn,
            dawgBtn,
            heapBtn,
            skipBtn,
            versionBtn
    }) {
        b.setPreferredSize(smallBtn);
        b.setFont(new Font("Arial", Font.PLAIN, 11));
    }

    Color gBlue = new Color(66, 133, 244);
    Color gRed = new Color(219, 68, 55);
    Color gYellow = new Color(244, 180, 0);
    Color gGreen = new Color(15, 157, 88);

    for (AbstractButton b : new AbstractButton[]{
            searchBtn,
            topCitationBtn,
            compBtn,
            clearBtn,
            dawgBtn,
            heapBtn,
            skipBtn,
            versionBtn
    }) {
        b.setForeground(Color.WHITE);
        b.setBackground(gBlue);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
    }

    dawgBtn.setBackground(gRed);
    heapBtn.setBackground(gYellow);
    skipBtn.setBackground(gGreen);

    sortByCombo = new JComboBox<>(new String[]{
            "Relevance",
            "Year Desc",
            "Year Asc",
            "Citations"
    });

    yearCombo = new JComboBox<>(new String[]{
            "Any Time",
            "2023",
            "2022",
            "2021",
            "2020",
            "2019",
            "2018",
            "2017",
            "2016",
            "2015",
            "Older"
    });

    domainCombo = new JComboBox<>(buildDomainFilterOptions());

    top.add(logo);
    top.add(new JLabel("Query:"));
    top.add(searchField);
    top.add(searchBtn);
    top.add(topCitationBtn);
    top.add(compBtn);

    top.add(new JLabel("AVL:"));
    top.add(avlSortCombo);

    top.add(dawgBtn);
    top.add(heapBtn);
    top.add(skipBtn);

    top.add(new JLabel("Ver:"));
    top.add(versionField);

    top.add(versionBtn);

    top.add(new JLabel("Domain:"));
    top.add(domainCombo);

    top.add(clearBtn);

    add(top, BorderLayout.NORTH);

    searchBtn.addActionListener(e -> {
        doSearch();
        List<String> suggestions = service.getDAWGSuggestions(searchField.getText());

        if (!suggestions.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Did you mean:\n" + String.join("\n", suggestions)
            );
        }
    });

    dawgBtn.addActionListener(e -> {
        String prefix = searchField.getText().trim();

        if (prefix.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter prefix for suggestions");
            return;
        }

        List<String> suggestions = service.getDAWGSuggestions(prefix);

        if (suggestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No suggestions found");
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Suggestions:\n" + String.join("\n", suggestions)
        );
    });

    heapBtn.addActionListener(e -> {
        currentResults = service.getTopKByFibonacci(10);
        updateResults(currentResults);

        JOptionPane.showMessageDialog(
                this,
                "Top 10 papers from Fibonacci Heap shown"
        );
    });

    skipBtn.addActionListener(e -> {
        if (selectedPaperId == -1) {
            JOptionPane.showMessageDialog(this, "Select a paper first");
            return;
        }

        Paper selected = service.getPaper(selectedPaperId);
        int rank = service.getPaperRankInSkipList(selected);

        JOptionPane.showMessageDialog(
                this,
                "SkipList rank: " + rank
        );
    });

    versionBtn.addActionListener(e -> {
        try {
            int version = Integer.parseInt(versionField.getText().trim());

            List<Paper> snapshot =
                    service.getAllPapersFromPersistentVersion(version);

            if (snapshot.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No snapshot found"
                );
            } else {
                currentResults = snapshot;
                updateResults(currentResults);

                JOptionPane.showMessageDialog(
                        this,
                        "Loaded version " + version
                );
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid version number"
            );
        }
    });

    topCitationBtn.addActionListener(e -> {
        currentResults = service.getTopKByCitations(25);
        updateResults(currentResults);
    });

    avlSortCombo.addActionListener(e -> {
        String choice = (String) avlSortCombo.getSelectedItem();

        if (choice == null || "AVL: None".equals(choice))
            return;

        switch (choice) {
            case "AVL: Year Asc" ->
                    currentResults = service.getPapersByYearAsc();

            case "AVL: Year Desc" ->
                    currentResults = service.getPapersByYearDesc();

            default ->
                    currentResults = service.getAllPapers();
        }

        applyFilters();
    });

    compBtn.addActionListener(e -> {
        if (selectedPaperId == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a paper first"
            );
            return;
        }

        List<Paper> comp =
                service.getConnectedComponent(selectedPaperId);

        currentResults = comp;
        updateResults(currentResults);

        JOptionPane.showMessageDialog(
                this,
                "Component size: " + comp.size()
        );
    });


    clearBtn.addActionListener(e -> {
        searchField.setText("");
        yearCombo.setSelectedItem("Any Time");
        domainCombo.setSelectedItem("Any Domain");

        currentResults = service.getAllPapers();
        updateResults(currentResults);
    });

    java.awt.event.ActionListener refreshFilter =
            e -> applyFilters();

    sortByCombo.addActionListener(refreshFilter);
    yearCombo.addActionListener(refreshFilter);
    domainCombo.addActionListener(refreshFilter);
}

    private void createLeftSidebar() {
        JPanel left = new JPanel();
        left.setLayout(new BorderLayout(4, 4));
        left.setPreferredSize(new Dimension(260, 0));

        JLabel projectLabel = new JLabel("My Projects", SwingConstants.CENTER);
        projectLabel.setFont(projectLabel.getFont().deriveFont(Font.BOLD, 16f));

        projectModel = new DefaultListModel<>();
        projectList = new JList<>(projectModel);
        projectList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton createProject = new JButton("Create Project");
        createProject.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Project Name");
            if (name != null && !name.trim().isEmpty()) {
                service.createProject(name.trim());
                refreshProjects();
            }
        });

        projectList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String project = projectList.getSelectedValue();
                if (project != null) {
                    Set<Integer> ids = service.getProjectPapers(project);
                    currentResults = service.getAllPapers();
                    updateResultsByIds(ids);
                }
            }
        });

        JPanel projectSection = new JPanel(new BorderLayout(2, 2));
        projectSection.add(projectLabel, BorderLayout.NORTH);
        projectSection.add(new JScrollPane(projectList), BorderLayout.CENTER);
        projectSection.add(createProject, BorderLayout.SOUTH);

        java.awt.event.MouseAdapter stateHit = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JList<String> source = (JList<String>) e.getSource();
                int index = source.locationToIndex(e.getPoint());
                if (index >= 0) {
                    String selected = source.getModel().getElementAt(index);
                    if (selected.contains("|")) {
                        String title = selected.substring(selected.indexOf(": ") + 2, selected.indexOf(" |"));
                        service.getAllPapers().stream().filter(p -> p.title.equals(title)).findFirst().ifPresent(p -> {
                            selectedPaperId = p.id;
                            showPaperDetails(p);
                            if (e.getClickCount() == 2) {
                                // Double-click: add to project
                                String project = JOptionPane.showInputDialog(ScholarGUI.this, "Add to project:");
                                if (project != null && !project.trim().isEmpty()) {
                                    service.createProject(project.trim());
                                    service.addToProject(project.trim(), p.id);
                                    refreshProjects();
                                }
                            }
                        });
                    }
                }
            }
        };

        JTabbedPane stateTab = new JTabbedPane();

        readingModel = new DefaultListModel<>();
        citedModel = new DefaultListModel<>();
        rejectedModel = new DefaultListModel<>();

        JList<String> readingList = new JList<>(readingModel);
        JList<String> citedList = new JList<>(citedModel);
        JList<String> rejectedList = new JList<>(rejectedModel);

        readingList.addMouseListener(stateHit);
        citedList.addMouseListener(stateHit);
        rejectedList.addMouseListener(stateHit);

        stateTab.add("Reading", new JScrollPane(readingList));
        stateTab.add("Cited", new JScrollPane(citedList));
        stateTab.add("Rejected", new JScrollPane(rejectedList));

        JPanel readingPane = new JPanel(new BorderLayout(2, 2));
        readingPane.add(new JLabel("Reading List"), BorderLayout.NORTH);
        readingPane.add(stateTab, BorderLayout.CENTER);

        left.add(projectSection, BorderLayout.CENTER);
        left.add(readingPane, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST);
    }

    private void createCenterResults() {
        JPanel center = new JPanel(new BorderLayout(4, 4));

        paperModel = new DefaultListModel<>();
        paperList = new JList<>(paperModel);
        paperList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        paperList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = paperList.getSelectedIndex();
                if (index >= 0 && currentResults != null && index < currentResults.size()) {
                    selectedPaperId = currentResults.get(index).id;
                    showPaperDetails(currentResults.get(index));
                }
            }
        });

        detailArea = new JEditorPane();
        detailArea.setEditable(false);
        detailArea.setContentType("text/html");
        detailArea.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                try {
                    java.awt.Desktop.getDesktop().browse(e.getURL().toURI());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Cannot open link: " + ex.getMessage());
                }
            }
        });
        detailArea.setContentType("text/html");

        center.add(new JScrollPane(paperList), BorderLayout.CENTER);
        center.add(new JScrollPane(detailArea), BorderLayout.SOUTH);
        center.setPreferredSize(new Dimension(650, 0));

        add(center, BorderLayout.CENTER);
    }

    private void createRightSidebar() {
        JPanel right = new JPanel(new BorderLayout(4, 4));
        right.setPreferredSize(new Dimension(280, 0));

        JLabel label = new JLabel("Top Recommendations", SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));

        recModel = new DefaultListModel<>();
        recList = new JList<>(recModel);
        recList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        recList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int idx = recList.getSelectedIndex();
                if (idx >= 0 && idx < recModel.getSize()) {
                    String entry = recModel.get(idx);
                    if (entry.isEmpty()) return;
                    int id = Integer.parseInt(entry.split("\\|")[0].trim());
                    Paper p = service.getPaper(id);
                    if (p != null) {
                        selectedPaperId = p.id;
                        showPaperDetails(p);
                    }
                }
            }
        });

        right.add(label, BorderLayout.NORTH);
        right.add(new JScrollPane(recList), BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    private void createBottomControls() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));

        JButton addProject = new JButton("Add To Project");
        JButton toRead = new JButton("To Read");
        JButton reading = new JButton("Reading");
        JButton cited = new JButton("Cited");
        JButton rejected = new JButton("Rejected");

        bottom.add(addProject);
        bottom.add(toRead);
        bottom.add(reading);
        bottom.add(cited);
        bottom.add(rejected);

        add(bottom, BorderLayout.SOUTH);

        addProject.addActionListener(e -> {
            if (selectedPaperId == -1) {
                JOptionPane.showMessageDialog(this, "Select a paper first");
                return;
            }
            Set<String> projectNames = service.getProjectNames();
            if (projectNames.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No projects exist. Create a project first.");
                return;
            }
            JComboBox<String> projectCombo = new JComboBox<>(projectNames.toArray(new String[0]));
            int result = JOptionPane.showConfirmDialog(this, projectCombo, "Select Project", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                String selectedProject = (String) projectCombo.getSelectedItem();
                if (selectedProject != null) {
                    service.addToProject(selectedProject, selectedPaperId);
                    refreshProjects();
                }
            }
        });

        toRead.addActionListener(e -> updateState(ReadingState.TO_READ));
        reading.addActionListener(e -> updateState(ReadingState.READING));
        cited.addActionListener(e -> updateState(ReadingState.CITED));
        rejected.addActionListener(e -> updateState(ReadingState.REJECTED));
    }

    private void loadInitialData() {
        currentResults = service.getAllPapers();
        updateResults(currentResults);
        updateReadingPanels();
        refreshProjects();
        updateRecommendations();
    }

    private void doSearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) {
            currentResults = service.getAllPapers();
        } else {
            currentResults = service.search(q.toLowerCase());
        }
        applyFilters();
        if (currentResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No papers found");
        }
    }

    private void applyFilters() {
        if (currentResults == null) {
            currentResults = service.getAllPapers();
        }

        String year = (String) yearCombo.getSelectedItem();
        String domain = (String) domainCombo.getSelectedItem();

        List<Paper> filtered = currentResults.stream().filter(paper -> {
            if (!"Any Domain".equals(domain) && !paper.domain.equalsIgnoreCase(domain)) {
                return false;
            }
            if ("Any Time".equals(year)) return true;
            if ("Older".equals(year)) return paper.year <= 2014;
            try {
                int y = Integer.parseInt(year);
                return paper.year == y;
            } catch (NumberFormatException ex) {
                return true;
            }
        }).toList();

        String avlChoice = (String) avlSortCombo.getSelectedItem();
        List<Paper> sorted;
        if ("AVL: Year Asc".equals(avlChoice)) {
            sorted = filtered.stream().sorted(Comparator.comparingInt(p -> p.year)).toList();
        } else if ("AVL: Year Desc".equals(avlChoice)) {
            sorted = filtered.stream().sorted((a, b) -> Integer.compare(b.year, a.year)).toList();
        } else {
            sorted = switch ((String) sortByCombo.getSelectedItem()) {
                case "Year Asc" -> filtered.stream().sorted((a, b) -> Integer.compare(a.year, b.year)).toList();
                case "Citations" -> filtered.stream().sorted((a, b) -> Integer.compare(service.getDynamicCitationCount(b.id), service.getDynamicCitationCount(a.id))).toList();
                case "Relevance", "Year Desc" -> filtered.stream().sorted((a, b) -> Integer.compare(b.year, a.year)).toList();
                default -> filtered;
            };
        }

        updateResults(sorted);
    }

    private String[] buildDomainFilterOptions() {
        Set<String> domains = service.getDomains();
        String[] options = new String[domains.size() + 1];
        options[0] = "Any Domain";
        int i = 1;
        for (String d : domains) options[i++] = d;
        return options;
    }

    private void updateResults(List<Paper> papers) {
        paperModel.clear();
        if (papers == null) return;
        for (Paper p : papers) {
            paperModel.addElement(formatPaperLine(p));
        }
        currentResults = papers;
        updateReadingPanels();
        updateRecommendations();
    }

    private void updateResultsByIds(Set<Integer> ids) {
        List<Paper> papers = ids.stream().map(service::getPaper).filter(p -> p != null).toList();
        updateResults(papers);
    }

    private void updateState(ReadingState state) {
        if (selectedPaperId == -1) {
            JOptionPane.showMessageDialog(this, "Select a paper first");
            return;
        }
        service.changeState(selectedPaperId, state);
        updateResults(currentResults);
        updateReadingPanels();
    }

    private void refreshProjects() {
        projectModel.clear();
        for (String p : service.getProjectNames()) {
            projectModel.addElement(p);
        }
    }

    private void updateReadingPanels() {
        readingModel.clear();
        citedModel.clear();
        rejectedModel.clear();

        service.getPapersByState(ReadingState.READING).forEach(p -> readingModel.addElement(formatPaperLine(p)));
        service.getPapersByState(ReadingState.CITED).forEach(p -> citedModel.addElement(formatPaperLine(p)));
        service.getPapersByState(ReadingState.REJECTED).forEach(p -> rejectedModel.addElement(formatPaperLine(p)));
    }

    private void updateRecommendations() {
        recModel.clear();
        for (Paper p : service.getRecommendations(10)) {
            recModel.addElement(p.id + " | " + p.title + " (" + p.year + ")");
        }
    }

    private void showPaperDetails(Paper p) {
        if (p == null) {
            detailArea.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();

        sb.append("<html><body>");
        sb.append("<b>Title:</b> ").append(p.title).append("<br>");
        sb.append("<b>Domain:</b> ").append(p.domain).append("<br>");
        sb.append("<b>Year:</b> ").append(p.year).append("<br>");
        sb.append("<b>Stored Citations:</b> ").append(p.citations).append("<br>");
        sb.append("<b>Dynamic Citations:</b> ").append(service.getDynamicCitationCount(p.id)).append("<br>");
        sb.append("<b>Reading State:</b> ").append(service.getState(p.id)).append("<br>");
        if (!p.link.isEmpty()) {
            sb.append("<b>Link:</b> <a href='").append(p.link).append("'>").append(p.link).append("</a><br>");
        }
        sb.append("<br>");

        sb.append("<b>Cites:</b><br>");
        for (Paper cited : service.getOutboundCitations(p.id)) {
            sb.append("  - ").append(cited.title).append(" (").append(cited.year).append(")<br>");
        }
        sb.append("<br><b>Cited by:</b><br>");
        for (Paper inbound : service.getInboundCitations(p.id)) {
            sb.append("  - ").append(inbound.title).append(" (").append(inbound.year).append(")<br>");
        }
        sb.append("</body></html>");

        detailArea.setText(sb.toString());
    }

    private String formatPaperLine(Paper p) {
        return p.title + " | " + p.domain + " | " + p.year + " | Citations: " + service.getDynamicCitationCount(p.id) + " | " + service.getState(p.id);
    }
}