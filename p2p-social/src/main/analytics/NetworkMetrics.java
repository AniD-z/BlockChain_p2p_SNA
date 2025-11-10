package analytics;

import java.io.Serializable;
import java.util.*;

/**
 * Stores network metrics for a node in the social network
 */
public class NetworkMetrics implements Serializable {
    private static final long serialVersionUID = 123456789L;
    
    private String nodeId;
    private String nodeName;
    private String ipAddress;
    
    // Centrality Metrics
    private double degreeCentrality;
    private double betweennessCentrality;
    private double closenessCentrality;
    private double eigenvectorCentrality;
    
    // Activity Metrics
    private int totalPosts;
    private int totalMessages;
    private int totalInteractions;
    
    // Network Position
    private int communityId;
    private double clusteringCoefficient;
    
    // Influence Metrics
    private double pageRank;
    private Set<String> directConnections;
    private Set<String> indirectConnections;
    
    public NetworkMetrics(String nodeId, String nodeName, String ipAddress) {
        this.nodeId = nodeId;
        this.nodeName = nodeName;
        this.ipAddress = ipAddress;
        this.directConnections = new HashSet<>();
        this.indirectConnections = new HashSet<>();
    }
    
    // Getters and Setters
    public String getNodeId() { return nodeId; }
    public String getNodeName() { return nodeName; }
    public String getIpAddress() { return ipAddress; }
    
    public double getDegreeCentrality() { return degreeCentrality; }
    public void setDegreeCentrality(double degreeCentrality) { 
        this.degreeCentrality = degreeCentrality; 
    }
    
    public double getBetweennessCentrality() { return betweennessCentrality; }
    public void setBetweennessCentrality(double betweennessCentrality) { 
        this.betweennessCentrality = betweennessCentrality; 
    }
    
    public double getClosenessCentrality() { return closenessCentrality; }
    public void setClosenessCentrality(double closenessCentrality) { 
        this.closenessCentrality = closenessCentrality; 
    }
    
    public double getEigenvectorCentrality() { return eigenvectorCentrality; }
    public void setEigenvectorCentrality(double eigenvectorCentrality) { 
        this.eigenvectorCentrality = eigenvectorCentrality; 
    }
    
    public int getTotalPosts() { return totalPosts; }
    public void setTotalPosts(int totalPosts) { this.totalPosts = totalPosts; }
    
    public int getTotalMessages() { return totalMessages; }
    public void setTotalMessages(int totalMessages) { this.totalMessages = totalMessages; }
    
    public int getTotalInteractions() { return totalInteractions; }
    public void setTotalInteractions(int totalInteractions) { 
        this.totalInteractions = totalInteractions; 
    }
    
    public int getCommunityId() { return communityId; }
    public void setCommunityId(int communityId) { this.communityId = communityId; }
    
    public double getClusteringCoefficient() { return clusteringCoefficient; }
    public void setClusteringCoefficient(double clusteringCoefficient) { 
        this.clusteringCoefficient = clusteringCoefficient; 
    }
    
    public double getPageRank() { return pageRank; }
    public void setPageRank(double pageRank) { this.pageRank = pageRank; }
    
    public Set<String> getDirectConnections() { return directConnections; }
    public void addDirectConnection(String nodeId) { 
        this.directConnections.add(nodeId); 
    }
    
    public Set<String> getIndirectConnections() { return indirectConnections; }
    public void addIndirectConnection(String nodeId) { 
        this.indirectConnections.add(nodeId); 
    }
    
    @Override
    public String toString() {
        return String.format(
            "Node: %s (%s)\n" +
            "  Degree Centrality: %.4f\n" +
            "  Betweenness: %.4f\n" +
            "  Closeness: %.4f\n" +
            "  PageRank: %.4f\n" +
            "  Posts: %d, Messages: %d\n" +
            "  Community: %d\n" +
            "  Clustering Coefficient: %.4f\n" +
            "  Direct Connections: %d",
            nodeName, ipAddress,
            degreeCentrality,
            betweennessCentrality,
            closenessCentrality,
            pageRank,
            totalPosts, totalMessages,
            communityId,
            clusteringCoefficient,
            directConnections.size()
        );
    }
}
