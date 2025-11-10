package network;

import java.io.File;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

import backend.blockchain.Block;
import backend.blockchain.BlockHeader;
import backend.blockchain.Blockchain;
import backend.blockchain.Post;
import backend.blockchain.PrivateMsg;
import backend.crypt.KeyGen;
import analytics.*;

public class Server extends Thread {

    static PeersDatabase db = new PeersDatabase();

    static KeyGen key;

    static String username;
    static Node localNode;
    static Blockchain blockchain;
    static NTPTimeService timeService = new NTPTimeService();

    public static InetAddress hostIp() {

        try {
            return InetAddress.getLocalHost();
        } catch (UnknownHostException e) {

            e.printStackTrace();
        }

        return null;
    }

    public static void setup() {

        // welcome prompt
        System.out.println("########################");
        System.out.println(" Welcome to SNS-P2P!    ");
        System.out.println("########################");

        // get ip of host
        String localIp = hostIp().getHostAddress();
        
        System.out.println("Node IP: " + localIp);

        // check if keys exist, if not prompt username
        if (checkKeysExist()) {
            // Get username from environment variable or use IP-based default
            username = System.getenv("NODE_NAME");
            if (username == null || username.isEmpty()) {
                // Use last octet of IP as unique identifier
                String[] ipParts = localIp.split("\\.");
                username = "User_" + ipParts[ipParts.length - 1];
            }

            key = new KeyGen();
            // create the local node
            localNode = new Node(username, key.getPublicKeyStr(), localIp);

            // check if name not already taken
            if (db.insertRecord(localNode) == 1) {
                System.out.println("User " + localNode.getUsername() + " aleady exists!");
            } else {
                System.out.println("Username: " + username);
            }

        } else {
            // No keys exist, generate new ones
            key = new KeyGen();
            key.generateRSAKkeyPair();
            
            // Get username from environment variable or use IP-based default
            username = System.getenv("NODE_NAME");
            if (username == null || username.isEmpty()) {
                // Use last octet of IP as unique identifier
                String[] ipParts = localIp.split("\\.");
                username = "User_" + ipParts[ipParts.length - 1];
            }
            
            System.out.println("Username: " + username);

            // create the local node
            localNode = new Node(username, key.getPublicKeyStr(), localIp);
            
            // Insert into database
            db.insertRecord(localNode);
        }

        blockchain = new Blockchain();

    }

    public static boolean checkKeysExist() {

        String file1Path = "./data/id_rsa";
        String file2Path = "./data/id_rsa.pub";

        // Create an instance of File with the specified path
        File file1 = new File(file1Path);
        File file2 = new File(file2Path);

        if (file1.exists() && file2.exists())
            return true;

        // if no keys exist
        return false;

    }

    // connect a new node
    public static void connectNode(String ip) {

        long time = timeService.getNTPDate().getTime();

        // create newNode object
        Node newNode = new Node(ip);
        
        System.out.println("Attempting to connect to: " + ip);

        // create message for new node addition
        SockMessage newNodeMsg = new SockMessage("HANDSHAKE", time);

        // Start a thread for the connection
        InterNetworkCom interNet = new InterNetworkCom(newNode, newNodeMsg);
        interNet.start();
    }

    public static void createPost(String topic, String message) {

        long time = timeService.getNTPDate().getTime();

        // create a new block and append to chain
        BlockHeader msg1h = new BlockHeader(time, topic, "POST", username);
        Block post = new Post(blockchain.lastHash(), message, msg1h, key.getPrivatKey());
        blockchain.appendBlock(post);

        // inform all other nodes in known peers
        for (Node node : db.readAllNodes()) {

            if (node.getIp().equals(hostIp().getHostAddress())) {

            } else {

                // create message for new node addition
                SockMessage updateChainMsg = new SockMessage("BLOCKCHAIN", time);

                // Start a thread for each connection to inform
                InterNetworkCom interNet = new InterNetworkCom(node, updateChainMsg);
                interNet.start();

            }

        }

    }

    public static void createMessage(String recipient, String message) {

        long time = timeService.getNTPDate().getTime();

        // create a new block and append to chain
        BlockHeader msg1h = new BlockHeader(time, recipient, "POST", username);
        Block msg1 = new PrivateMsg(blockchain.lastHash(), message, msg1h, key.getPrivatKey());
        blockchain.appendBlock(msg1);

        // inform all other nodes in known peers
        for (Node node : db.readAllNodes()) {

            if (node.getIp().equals(hostIp().getHostAddress())) {

            } else {

                // create message for new node addition
                SockMessage updateChainMsg = new SockMessage("BLOCKCHAIN", time);

                // Start a thread for each connection to inform
                InterNetworkCom interNet = new InterNetworkCom(node, updateChainMsg);
                interNet.start();

            }
        }

    }

    public static void readMessages() {

        ArrayList<Block> allBlocks = blockchain.getBlockchain();

        System.out.println("----- Messages ------");

        for (Block block : allBlocks) {

            // check if block is a message
            if (block instanceof PrivateMsg) {

                PrivateMsg message = (PrivateMsg) block;

                // check if post is to user
                // if so try to decrypt it
                if (message.header.getRecipient().equalsIgnoreCase(username)) {

                    // output post
                    System.out.println(
                            "\033[32m" + message.header.getSender() + " - " +
                                    timeService.formatedTime(message.header.getTime()) + " : " +
                                    message.decrypt(key.getPrivatKey()) + "\033[0m");
                }

            }

        }

    }

    public static void readPosts() {

        ArrayList<Block> allBlocks = blockchain.getBlockchain();

        System.out.println("----- Posts ------");

        for (Block block : allBlocks) {

            // check if block is a post
            if (block instanceof Post) {

                Post post = (Post) block;

                // output post
                System.out.println(
                        "\033[32m" + post.header.getSender() + " - " +
                                timeService.formatedTime(post.header.getTime()) + " : " +
                                post.getData() + "\033[0m");

            }

        }

    }

    public static void listPeers() {

        for (Node node : db.readAllNodes()) {

            System.out.println(
                    "\033[32m" + node.getUsername() + "\t\t" +
                            node.getIp() + "\033[0m");

        }
    }
    
    /**
     * Perform comprehensive Social Network Analysis
     */
    public static void performNetworkAnalysis() {
        System.out.println("\n🔍 Analyzing SNS-P2P Network...\n");
        
        // Create analyzer
        SocialNetworkAnalyzer analyzer = new SocialNetworkAnalyzer(blockchain, db);
        
        // Calculate all metrics
        analyzer.calculateAllMetrics();
        
        // Get and display summary
        NetworkSummary summary = analyzer.getSummary();
        System.out.println(summary);
        
        // Show network visualization
        Map<String, NetworkMetrics> metrics = analyzer.getAllMetrics();
        NetworkVisualizer visualizer = new NetworkVisualizer(metrics, 
            buildAdjacencyList());
        System.out.println(visualizer.generateASCIIVisualization());
    }
    
    /**
     * View detailed metrics for each node
     */
    public static void viewDetailedMetrics() {
        System.out.println("\n📊 Detailed Node Metrics\n");
        
        SocialNetworkAnalyzer analyzer = new SocialNetworkAnalyzer(blockchain, db);
        analyzer.calculateAllMetrics();
        
        Map<String, NetworkMetrics> allMetrics = analyzer.getAllMetrics();
        
        System.out.println("═════════════════════════════════════════════════════════════");
        for (Map.Entry<String, NetworkMetrics> entry : allMetrics.entrySet()) {
            System.out.println(entry.getValue());
            System.out.println("─────────────────────────────────────────────────────────────");
        }
    }
    
    /**
     * Export network data in various formats
     */
    public static void exportNetworkData() {
        System.out.println("\n💾 Exporting Network Data...\n");
        
        SocialNetworkAnalyzer analyzer = new SocialNetworkAnalyzer(blockchain, db);
        analyzer.calculateAllMetrics();
        
        Map<String, NetworkMetrics> metrics = analyzer.getAllMetrics();
        NetworkVisualizer visualizer = new NetworkVisualizer(metrics, 
            buildAdjacencyList());
        
        // Export to various formats
        String baseDir = "./data/network_analysis/";
        new File(baseDir).mkdirs();
        
        visualizer.exportToCSV(baseDir + "network_metrics.csv");
        visualizer.exportToGraphML(baseDir + "network_graph.graphml");
        visualizer.exportToD3JSON(baseDir + "network_graph.json");
        visualizer.exportAdjacencyMatrix(baseDir + "adjacency_matrix.csv");
        
        System.out.println("\n✅ All files exported to: " + baseDir);
        System.out.println("\nYou can now:");
        System.out.println("  • Open CSV files in Excel/LibreOffice");
        System.out.println("  • Import GraphML into Gephi/Cytoscape");
        System.out.println("  • Use JSON with D3.js for web visualization");
    }
    
    /**
     * Build adjacency list from peers database
     */
    private static Map<String, java.util.Set<String>> buildAdjacencyList() {
        Map<String, java.util.Set<String>> adjacencyList = new java.util.HashMap<>();
        
        // Initialize all nodes
        for (Node node : db.readAllNodes()) {
            adjacencyList.put(node.getIp(), new java.util.HashSet<>());
        }
        
        // For now, assume all peers that exist in the database are connected
        // In a more sophisticated version, you could track actual connections
        java.util.List<Node> allNodes = db.readAllNodes();
        for (int i = 0; i < allNodes.size(); i++) {
            for (int j = i + 1; j < allNodes.size(); j++) {
                String ip1 = allNodes.get(i).getIp();
                String ip2 = allNodes.get(j).getIp();
                adjacencyList.get(ip1).add(ip2);
                adjacencyList.get(ip2).add(ip1);
            }
        }
        
        return adjacencyList;
    }

    public static void main(String[] args) {

        // setup user node
        // YOU NEED TO ENTER USERNAME IN SETUP
        setup();

        // Start a listening server thread
        Server server = new Server();
        Thread nodeListen = new Thread(server);
        nodeListen.start();

        // Delay for a short period to allow setup to complete
        try {
            Thread.sleep(1000); // Adjust the sleep time as needed
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // connect laptop
        // connectNode("142.120.78.247");
        // try {
        // sleep(100);
        // } catch (InterruptedException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // }

        // Create a new post for the block chain
        // createPost("public", "Hello public!");

        // readPosts();
        // listPeers();
        // createMessage("Jimmy", "Hello Jimmy!");
        // readMessages();
        // readPosts();

    }

    // Handle the running of the server
    // run on thread to not interupt main program
    @Override
    public void run() {

        // System.out.println("Server listening on " + localNode.getIp() + ":" +
        // localNode.getPORT() + "...");
        localNode.listener();

    }

}
