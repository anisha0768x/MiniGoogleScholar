package service;

import model.Paper;

public class DataLoader {

    public static void load(ScholarService service) {

        int id = 1;

        service.addPaper(new Paper(id++, "Attention Is All You Need", "Machine Learning", 2017, 120000, "https://arxiv.org/abs/1706.03762"));
        service.addPaper(new Paper(id++, "BERT: Pre-training of Deep Bidirectional Transformers", "Machine Learning", 2018, 95000, "https://arxiv.org/abs/1810.04805"));
        service.addPaper(new Paper(id++, "Deep Residual Learning for Image Recognition", "Computer Vision", 2016, 180000, "https://arxiv.org/abs/1512.03385"));
        service.addPaper(new Paper(id++, "AlexNet: ImageNet Classification with Deep CNN", "Computer Vision", 2012, 150000, "https://papers.nips.cc/paper/4824-imagenet-classification-with-deep-convolutional-neural-networks"));
        service.addPaper(new Paper(id++, "GANs: Generative Adversarial Networks", "Machine Learning", 2014, 110000, "https://arxiv.org/abs/1406.2661"));
        service.addPaper(new Paper(id++, "YOLO: Real-Time Object Detection", "Computer Vision", 2016, 35000, "https://arxiv.org/abs/1506.02640"));
        service.addPaper(new Paper(id++, "Graph Neural Networks: A Review", "Artificial Intelligence", 2020, 15000, "https://arxiv.org/abs/1812.08434"));
        service.addPaper(new Paper(id++, "Reinforcement Learning: An Introduction", "Machine Learning", 2018, 50000, "http://incompleteideas.net/book/the-book-2nd.html"));
        service.addPaper(new Paper(id++, "Transformers in Vision: A Survey", "Computer Vision", 2021, 8000, "https://arxiv.org/abs/2012.12556"));
        service.addPaper(new Paper(id++, "Neural Architecture Search", "Artificial Intelligence", 2019, 9000, "https://arxiv.org/abs/1808.05377"));

        service.addPaper(new Paper(id++, "MapReduce: Simplified Data Processing", "Cloud Computing", 2004, 50000));
        service.addPaper(new Paper(id++, "The Google File System", "Cloud Computing", 2003, 42000));
        service.addPaper(new Paper(id++, "Bigtable: A Distributed Storage System", "Cloud Computing", 2006, 38000));
        service.addPaper(new Paper(id++, "Spanner: Google’s Globally Distributed Database", "Cloud Computing", 2012, 22000));
        service.addPaper(new Paper(id++, "Dynamo: Amazon’s Highly Available Key-value Store", "Cloud Computing", 2007, 26000));

        service.addPaper(new Paper(id++, "Bitcoin: A Peer-to-Peer Electronic Cash System", "Blockchain", 2008, 95000));
        service.addPaper(new Paper(id++, "Ethereum: A Secure Decentralized Platform", "Blockchain", 2015, 25000));
        service.addPaper(new Paper(id++, "Hyperledger Fabric Architecture", "Blockchain", 2018, 8000));
        service.addPaper(new Paper(id++, "Smart Contracts: Security Challenges", "Blockchain", 2019, 5000));
        service.addPaper(new Paper(id++, "Blockchain for Supply Chain Management", "Blockchain", 2020, 3000));

        service.addPaper(new Paper(id++, "A Survey on Cyber Security Threats", "Cyber Security", 2019, 2000));
        service.addPaper(new Paper(id++, "Intrusion Detection Systems Using Machine Learning", "Cyber Security", 2020, 1500));
        service.addPaper(new Paper(id++, "Zero Trust Security Architecture", "Cyber Security", 2021, 1200));
        service.addPaper(new Paper(id++, "Advanced Malware Detection Techniques", "Cyber Security", 2018, 1800));
        service.addPaper(new Paper(id++, "Network Security Monitoring", "Cyber Security", 2017, 1600));

        service.addPaper(new Paper(id++, "Autonomous Navigation in Robotics", "Robotics", 2020, 3200));
        service.addPaper(new Paper(id++, "SLAM for Mobile Robots", "Robotics", 2018, 4200));
        service.addPaper(new Paper(id++, "Human-Robot Interaction Survey", "Robotics", 2021, 1500));
        service.addPaper(new Paper(id++, "Reinforcement Learning for Robotics", "Robotics", 2019, 2800));
        service.addPaper(new Paper(id++, "Robotic Grasping Using Deep Learning", "Robotics", 2022, 1100));

        service.addPaper(new Paper(id++, "Data Mining Techniques and Applications", "Data Science", 2015, 6000));
        service.addPaper(new Paper(id++, "Feature Engineering for Machine Learning", "Data Science", 2018, 3500));
        service.addPaper(new Paper(id++, "Large Scale Data Analytics", "Data Science", 2019, 2700));
        service.addPaper(new Paper(id++, "Predictive Modeling Using Big Data", "Data Science", 2021, 1900));
        service.addPaper(new Paper(id++, "Explainable AI for Data Science", "Data Science", 2022, 1500));

        service.addPaper(new Paper(id++, "Quantum Computing for Beginners", "Quantum Computing", 2016, 2000));
        service.addPaper(new Paper(id++, "Shor’s Algorithm and Cryptography", "Quantum Computing", 2017, 2500));
        service.addPaper(new Paper(id++, "Quantum Machine Learning", "Quantum Computing", 2019, 1800));
        service.addPaper(new Paper(id++, "Variational Quantum Algorithms", "Quantum Computing", 2021, 1200));

        service.addPaper(new Paper(id++, "Internet of Things Architecture", "IoT", 2016, 4500));
        service.addPaper(new Paper(id++, "IoT Security Challenges", "IoT", 2019, 3200));
        service.addPaper(new Paper(id++, "Smart Cities and IoT", "IoT", 2020, 2100));
        service.addPaper(new Paper(id++, "Edge Computing for IoT", "IoT", 2021, 1700));
        service.addPaper(new Paper(id++, "Energy Efficient IoT Networks", "IoT", 2018, 2300));

        // Add comprehensive citations
        // Machine Learning papers citing each other
        service.addCitation(2, 1); // BERT cites Attention
        service.addCitation(5, 1); // GANs cites Attention
        service.addCitation(8, 1); // RL cites Attention
        
        // Computer Vision papers citing foundational works
        service.addCitation(3, 1); // ResNet cites Attention
        service.addCitation(4, 3); // AlexNet cites ResNet
        service.addCitation(6, 4); // YOLO cites AlexNet
        service.addCitation(9, 1); // Transformers in Vision cites Attention
        
        // AI papers citing foundational works
        service.addCitation(7, 1); // GNN cites Attention
        service.addCitation(10, 1); // NAS cites Attention
        
        // Cloud Computing papers
        service.addCitation(12, 11); // GFS cites MapReduce
        service.addCitation(13, 12); // Bigtable cites GFS
        service.addCitation(14, 13); // Spanner cites Bigtable
        service.addCitation(15, 11); // Dynamo cites MapReduce
        
        // Blockchain papers
        service.addCitation(17, 16); // Ethereum cites Bitcoin
        service.addCitation(18, 16); // Hyperledger cites Bitcoin
        service.addCitation(19, 16); // Smart Contracts cites Bitcoin
        service.addCitation(20, 17); // Supply Chain cites Ethereum
        
        // Cyber Security papers
        service.addCitation(22, 21); // IDS cites Survey
        service.addCitation(23, 21); // Zero Trust cites Survey
        
        // Robotics papers
        service.addCitation(27, 8); // SLAM cites RL
        service.addCitation(28, 27); // Human-Robot cites SLAM
        service.addCitation(29, 8); // RL for Robotics cites RL
        service.addCitation(30, 3); // Robotic Grasping cites ResNet
        
        // Data Science papers citing each other
        service.addCitation(32, 31); // Feature Engineering cites Data Mining
        service.addCitation(33, 31); // Large Scale Analytics cites Data Mining
        service.addCitation(34, 32); // Predictive Modeling cites Feature Engineering
        service.addCitation(35, 32); // Explainable AI cites Feature Engineering
        service.addCitation(35, 33); // Explainable AI cites Large Scale Analytics
        
        // Quantum papers
        service.addCitation(38, 1); // Quantum ML cites Attention
        service.addCitation(39, 37); // Variational QA cites Shor's
        
        // IoT papers
        service.addCitation(41, 8); // IoT Security cites RL
        service.addCitation(42, 16); // Smart Cities cites Bitcoin (distributed systems)
        service.addCitation(43, 11); // Edge Computing cites MapReduce
        service.addCitation(44, 43); // Energy Efficient cites Edge Computing
    }
}