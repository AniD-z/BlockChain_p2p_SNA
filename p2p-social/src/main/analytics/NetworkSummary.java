package analytics;

import backend.blockchain.Blockchain;
import java.util.*;

/**
 * Network-wide summary statistics
 */
public class NetworkSummary {
    
    private int totalNodes;
    private int totalEdges;
    private int totalCommunities;
    private double networkDensity;
    private double averageClusteringCoefficient;
    private double averagePathLength;
    private int networkDiameter;
    private Map<String, NetworkMetrics> topInfluencers;
    private Map<String, NetworkMetrics> topPosters;
    private int totalPosts;
    private int totalMessages;
    
    public NetworkSummary(Map<String, NetworkMetrics> allMetrics, 
                          Map<String, Set<String>> adjacencyList,
                          Blockchain blockchain) {
        
        this.totalNodes = allMetrics.size();
        this.totalEdges = countEdges(adjacencyList);
        this.totalCommunities = countCommunities(allMetrics);
        this.networkDensity = calculateDensity();
        this.averageClusteringCoefficient = calculateAvgClustering(allMetrics);
        this.topInfluencers = findTopByPageRank(allMetrics, 5);
        this.topPosters = findTopByPosts(allMetrics, 5);
        
        // Count total posts and messages
        this.totalPosts = allMetrics.values().stream()
            .mapToInt(NetworkMetrics::getTotalPosts)
            .sum();
        this.totalMessages = allMetrics.values().stream()
            .mapToInt(NetworkMetrics::getTotalMessages)
            .sum();
    }
    
    private int countEdges(Map<String, Set<String>> adjacencyList) {
        int edges = 0;
        for (Set<String> neighbors : adjacencyList.values()) {
            edges += neighbors.size();
        }
        return edges / 2; // Undirected graph
    }
    
    private int countCommunities(Map<String, NetworkMetrics> allMetrics) {
        Set<Integer> communities = new HashSet<>();
        for (NetworkMetrics metrics : allMetrics.values()) {
            communities.add(metrics.getCommunityId());
        }
        return communities.size();
    }
    
    private double calculateDensity() {
        if (totalNodes < 2) return 0.0;
        double maxEdges = (totalNodes * (totalNodes - 1)) / 2.0;
        return totalEdges / maxEdges;
    }
    
    private double calculateAvgClustering(Map<String, NetworkMetrics> allMetrics) {
        return allMetrics.values().stream()
            .mapToDouble(NetworkMetrics::getClusteringCoefficient)
            .average()
            .orElse(0.0);
    }
    
    private Map<String, NetworkMetrics> findTopByPageRank(Map<String, NetworkMetrics> allMetrics, int n) {
        return allMetrics.entrySet().stream()
            .sorted((e1, e2) -> Double.compare(
                e2.getValue().getPageRank(), 
                e1.getValue().getPageRank()))
            .limit(n)
            .collect(LinkedHashMap::new, 
                (map, entry) -> map.put(entry.getKey(), entry.getValue()), 
                LinkedHashMap::putAll);
    }
    
    private Map<String, NetworkMetrics> findTopByPosts(Map<String, NetworkMetrics> allMetrics, int n) {
        return allMetrics.entrySet().stream()
            .sorted((e1, e2) -> Integer.compare(
                e2.getValue().getTotalPosts(), 
                e1.getValue().getTotalPosts()))
            .limit(n)
            .collect(LinkedHashMap::new, 
                (map, entry) -> map.put(entry.getKey(), entry.getValue()), 
                LinkedHashMap::putAll);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔═══════════════════════════════════════════════════════════════╗\n");
        sb.append("║              SNS-P2P NETWORK ANALYSIS SUMMARY                 ║\n");
        sb.append("╚═══════════════════════════════════════════════════════════════╝\n\n");
        
        sb.append("📊 NETWORK TOPOLOGY\n");
        sb.append("─────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("  Total Nodes:           %d\n", totalNodes));
        sb.append(String.format("  Total Edges:           %d\n", totalEdges));
        sb.append(String.format("  Network Density:       %.4f\n", networkDensity));
        sb.append(String.format("  Communities Detected:  %d\n", totalCommunities));
        sb.append(String.format("  Avg Clustering Coef:   %.4f\n\n", averageClusteringCoefficient));
        
        sb.append("📈 NETWORK ACTIVITY\n");
        sb.append("─────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("  Total Posts:           %d\n", totalPosts));
        sb.append(String.format("  Total Messages:        %d\n", totalMessages));
        sb.append(String.format("  Total Interactions:    %d\n\n", totalPosts + totalMessages));
        
        sb.append("🌟 TOP INFLUENCERS (by PageRank)\n");
        sb.append("─────────────────────────────────────────────────────────────────\n");
        int rank = 1;
        for (NetworkMetrics metrics : topInfluencers.values()) {
            sb.append(String.format("  %d. %-15s (%.4f)\n", 
                rank++, metrics.getNodeName(), metrics.getPageRank()));
        }
        sb.append("\n");
        
        sb.append("✍️  TOP CONTRIBUTORS (by Posts)\n");
        sb.append("─────────────────────────────────────────────────────────────────\n");
        rank = 1;
        for (NetworkMetrics metrics : topPosters.values()) {
            sb.append(String.format("  %d. %-15s (%d posts)\n", 
                rank++, metrics.getNodeName(), metrics.getTotalPosts()));
        }
        
        return sb.toString();
    }
    
    // Getters
    public int getTotalNodes() { return totalNodes; }
    public int getTotalEdges() { return totalEdges; }
    public int getTotalCommunities() { return totalCommunities; }
    public double getNetworkDensity() { return networkDensity; }
    public double getAverageClusteringCoefficient() { return averageClusteringCoefficient; }
    public Map<String, NetworkMetrics> getTopInfluencers() { return topInfluencers; }
    public Map<String, NetworkMetrics> getTopPosters() { return topPosters; }
}
