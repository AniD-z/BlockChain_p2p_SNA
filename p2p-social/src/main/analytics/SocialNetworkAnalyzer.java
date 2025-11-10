package analytics;

import backend.blockchain.Block;
import backend.blockchain.BlockHeader;
import backend.blockchain.Blockchain;
import backend.blockchain.Post;
import backend.blockchain.PrivateMsg;
import network.Node;
import network.PeersDatabase;

import java.util.*;

/**
 * Social Network Analysis Engine
 * Analyzes the P2P network structure and blockchain interactions
 */
public class SocialNetworkAnalyzer {
    
    private Blockchain blockchain;
    private PeersDatabase peersDb;
    private Map<String, NetworkMetrics> nodeMetrics;
    private Map<String, Set<String>> adjacencyList;
    private int[][] adjacencyMatrix;
    private List<String> nodeIndexMap;
    
    public SocialNetworkAnalyzer(Blockchain blockchain, PeersDatabase peersDb) {
        this.blockchain = blockchain;
        this.peersDb = peersDb;
        this.nodeMetrics = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.nodeIndexMap = new ArrayList<>();
        
        initializeNetwork();
    }
    
    /**
     * Initialize network structure from peers and blockchain
     */
    private void initializeNetwork() {
        // Get all known nodes
        List<Node> allNodes = peersDb.readAllNodes();
        
        for (Node node : allNodes) {
            String nodeKey = node.getIp();
            nodeIndexMap.add(nodeKey);
            nodeMetrics.put(nodeKey, new NetworkMetrics(nodeKey, node.getUsername(), node.getIp()));
            adjacencyList.put(nodeKey, new HashSet<>());
        }
        
        // Build adjacency matrix
        int n = nodeIndexMap.size();
        adjacencyMatrix = new int[n][n];
        
        // Analyze blockchain for interactions
        analyzeBlockchainInteractions();
    }
    
    /**
     * Analyze blockchain to build interaction graph
     */
    private void analyzeBlockchainInteractions() {
        ArrayList<Block> chain = blockchain.getBlockchain();
        
        for (Block block : chain) {
            BlockHeader header = block.readHeader();
            String sender = header.getSender();
            String recipient = header.getRecipient();
            
            // Count posts and messages
            NetworkMetrics senderMetrics = findMetricsByName(sender);
            if (senderMetrics != null) {
                if (block instanceof Post) {
                    senderMetrics.setTotalPosts(senderMetrics.getTotalPosts() + 1);
                } else if (block instanceof PrivateMsg) {
                    senderMetrics.setTotalMessages(senderMetrics.getTotalMessages() + 1);
                    
                    // Create edge for private message
                    NetworkMetrics recipientMetrics = findMetricsByName(recipient);
                    if (recipientMetrics != null) {
                        addEdge(senderMetrics.getIpAddress(), recipientMetrics.getIpAddress());
                    }
                }
                senderMetrics.setTotalInteractions(senderMetrics.getTotalInteractions() + 1);
            }
        }
    }
    
    /**
     * Add an edge between two nodes
     */
    private void addEdge(String node1, String node2) {
        if (adjacencyList.containsKey(node1) && adjacencyList.containsKey(node2)) {
            adjacencyList.get(node1).add(node2);
            adjacencyList.get(node2).add(node1); // Undirected graph
            
            int idx1 = nodeIndexMap.indexOf(node1);
            int idx2 = nodeIndexMap.indexOf(node2);
            if (idx1 != -1 && idx2 != -1) {
                adjacencyMatrix[idx1][idx2] = 1;
                adjacencyMatrix[idx2][idx1] = 1;
            }
            
            nodeMetrics.get(node1).addDirectConnection(node2);
            nodeMetrics.get(node2).addDirectConnection(node1);
        }
    }
    
    /**
     * Find metrics by username
     */
    private NetworkMetrics findMetricsByName(String name) {
        for (NetworkMetrics metrics : nodeMetrics.values()) {
            if (metrics.getNodeName().equals(name)) {
                return metrics;
            }
        }
        return null;
    }
    
    /**
     * Calculate all network metrics
     */
    public void calculateAllMetrics() {
        calculateDegreeCentrality();
        calculateBetweennessCentrality();
        calculateClosenessCentrality();
        calculatePageRank();
        calculateClusteringCoefficient();
        detectCommunities();
    }
    
    /**
     * Degree Centrality: Number of direct connections
     */
    private void calculateDegreeCentrality() {
        int n = nodeIndexMap.size();
        for (int i = 0; i < n; i++) {
            String node = nodeIndexMap.get(i);
            int degree = adjacencyList.get(node).size();
            double centrality = (n > 1) ? (double) degree / (n - 1) : 0.0;
            nodeMetrics.get(node).setDegreeCentrality(centrality);
        }
    }
    
    /**
     * Betweenness Centrality: How often a node appears on shortest paths
     */
    private void calculateBetweennessCentrality() {
        int n = nodeIndexMap.size();
        Map<String, Double> betweenness = new HashMap<>();
        
        for (String node : nodeIndexMap) {
            betweenness.put(node, 0.0);
        }
        
        // For each pair of nodes, find shortest paths
        for (int s = 0; s < n; s++) {
            String source = nodeIndexMap.get(s);
            Map<String, List<List<String>>> allPaths = new HashMap<>();
            
            for (int t = 0; t < n; t++) {
                if (s == t) continue;
                String target = nodeIndexMap.get(t);
                List<List<String>> paths = findAllShortestPaths(source, target);
                if (!paths.isEmpty()) {
                    allPaths.put(target, paths);
                }
            }
            
            // Count how many shortest paths pass through each node
            for (List<List<String>> paths : allPaths.values()) {
                int totalPaths = paths.size();
                if (totalPaths == 0) continue;
                
                Map<String, Integer> nodeCount = new HashMap<>();
                for (List<String> path : paths) {
                    for (int i = 1; i < path.size() - 1; i++) {
                        String intermediateNode = path.get(i);
                        nodeCount.put(intermediateNode, nodeCount.getOrDefault(intermediateNode, 0) + 1);
                    }
                }
                
                for (Map.Entry<String, Integer> entry : nodeCount.entrySet()) {
                    double contribution = (double) entry.getValue() / totalPaths;
                    betweenness.put(entry.getKey(), betweenness.get(entry.getKey()) + contribution);
                }
            }
        }
        
        // Normalize
        double normFactor = (n > 2) ? ((n - 1) * (n - 2)) / 2.0 : 1.0;
        for (String node : nodeIndexMap) {
            nodeMetrics.get(node).setBetweennessCentrality(betweenness.get(node) / normFactor);
        }
    }
    
    /**
     * Find all shortest paths between two nodes using BFS
     */
    private List<List<String>> findAllShortestPaths(String source, String target) {
        List<List<String>> allPaths = new ArrayList<>();
        Queue<List<String>> queue = new LinkedList<>();
        List<String> initialPath = new ArrayList<>();
        initialPath.add(source);
        queue.offer(initialPath);
        
        int shortestLength = Integer.MAX_VALUE;
        
        while (!queue.isEmpty()) {
            List<String> currentPath = queue.poll();
            String currentNode = currentPath.get(currentPath.size() - 1);
            
            if (currentPath.size() > shortestLength) {
                break; // Already found all shortest paths
            }
            
            if (currentNode.equals(target)) {
                allPaths.add(new ArrayList<>(currentPath));
                shortestLength = currentPath.size();
                continue;
            }
            
            Set<String> neighbors = adjacencyList.get(currentNode);
            for (String neighbor : neighbors) {
                if (!currentPath.contains(neighbor)) {
                    List<String> newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);
                    queue.offer(newPath);
                }
            }
        }
        
        return allPaths;
    }
    
    /**
     * Closeness Centrality: Average distance to all other nodes
     */
    private void calculateClosenessCentrality() {
        int n = nodeIndexMap.size();
        
        for (String node : nodeIndexMap) {
            int totalDistance = 0;
            int reachableNodes = 0;
            
            for (String target : nodeIndexMap) {
                if (node.equals(target)) continue;
                
                int distance = bfsDistance(node, target);
                if (distance != -1) {
                    totalDistance += distance;
                    reachableNodes++;
                }
            }
            
            double closeness = 0.0;
            if (reachableNodes > 0) {
                closeness = (double) reachableNodes / totalDistance;
            }
            nodeMetrics.get(node).setClosenessCentrality(closeness);
        }
    }
    
    /**
     * BFS to find shortest distance
     */
    private int bfsDistance(String source, String target) {
        Queue<String> queue = new LinkedList<>();
        Map<String, Integer> distances = new HashMap<>();
        
        queue.offer(source);
        distances.put(source, 0);
        
        while (!queue.isEmpty()) {
            String current = queue.poll();
            
            if (current.equals(target)) {
                return distances.get(current);
            }
            
            for (String neighbor : adjacencyList.get(current)) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(current) + 1);
                    queue.offer(neighbor);
                }
            }
        }
        
        return -1; // Not reachable
    }
    
    /**
     * PageRank: Iterative algorithm to measure node importance
     */
    private void calculatePageRank() {
        int n = nodeIndexMap.size();
        double dampingFactor = 0.85;
        int maxIterations = 100;
        double tolerance = 1e-6;
        
        Map<String, Double> pageRank = new HashMap<>();
        Map<String, Double> newPageRank = new HashMap<>();
        
        // Initialize
        for (String node : nodeIndexMap) {
            pageRank.put(node, 1.0 / n);
        }
        
        // Iterate
        for (int iter = 0; iter < maxIterations; iter++) {
            for (String node : nodeIndexMap) {
                double sum = 0.0;
                
                // Sum contributions from neighbors
                for (String neighbor : adjacencyList.get(node)) {
                    int neighborDegree = adjacencyList.get(neighbor).size();
                    if (neighborDegree > 0) {
                        sum += pageRank.get(neighbor) / neighborDegree;
                    }
                }
                
                newPageRank.put(node, (1 - dampingFactor) / n + dampingFactor * sum);
            }
            
            // Check convergence
            double diff = 0.0;
            for (String node : nodeIndexMap) {
                diff += Math.abs(newPageRank.get(node) - pageRank.get(node));
            }
            
            pageRank = new HashMap<>(newPageRank);
            
            if (diff < tolerance) break;
        }
        
        // Store results
        for (String node : nodeIndexMap) {
            nodeMetrics.get(node).setPageRank(pageRank.get(node));
        }
    }
    
    /**
     * Clustering Coefficient: How well neighbors are connected
     */
    private void calculateClusteringCoefficient() {
        for (String node : nodeIndexMap) {
            Set<String> neighbors = adjacencyList.get(node);
            int k = neighbors.size();
            
            if (k < 2) {
                nodeMetrics.get(node).setClusteringCoefficient(0.0);
                continue;
            }
            
            int edgeCount = 0;
            List<String> neighborList = new ArrayList<>(neighbors);
            
            for (int i = 0; i < neighborList.size(); i++) {
                for (int j = i + 1; j < neighborList.size(); j++) {
                    if (adjacencyList.get(neighborList.get(i)).contains(neighborList.get(j))) {
                        edgeCount++;
                    }
                }
            }
            
            double maxEdges = (k * (k - 1)) / 2.0;
            double coefficient = edgeCount / maxEdges;
            nodeMetrics.get(node).setClusteringCoefficient(coefficient);
        }
    }
    
    /**
     * Simple community detection using connected components
     */
    private void detectCommunities() {
        Map<String, Integer> communityMap = new HashMap<>();
        Set<String> visited = new HashSet<>();
        int communityId = 0;
        
        for (String node : nodeIndexMap) {
            if (!visited.contains(node)) {
                Queue<String> queue = new LinkedList<>();
                queue.offer(node);
                visited.add(node);
                
                while (!queue.isEmpty()) {
                    String current = queue.poll();
                    communityMap.put(current, communityId);
                    
                    for (String neighbor : adjacencyList.get(current)) {
                        if (!visited.contains(neighbor)) {
                            visited.add(neighbor);
                            queue.offer(neighbor);
                        }
                    }
                }
                
                communityId++;
            }
        }
        
        for (String node : nodeIndexMap) {
            nodeMetrics.get(node).setCommunityId(communityMap.get(node));
        }
    }
    
    /**
     * Get all network metrics
     */
    public Map<String, NetworkMetrics> getAllMetrics() {
        return nodeMetrics;
    }
    
    /**
     * Get summary statistics
     */
    public NetworkSummary getSummary() {
        return new NetworkSummary(nodeMetrics, adjacencyList, blockchain);
    }
}
