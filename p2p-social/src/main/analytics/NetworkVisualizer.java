package analytics;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Exports network data in various formats for visualization
 */
public class NetworkVisualizer {
    
    private Map<String, NetworkMetrics> allMetrics;
    private Map<String, Set<String>> adjacencyList;
    
    public NetworkVisualizer(Map<String, NetworkMetrics> allMetrics, 
                            Map<String, Set<String>> adjacencyList) {
        this.allMetrics = allMetrics;
        this.adjacencyList = adjacencyList;
    }
    
    /**
     * Export to Gephi/Cytoscape compatible GraphML format
     */
    public void exportToGraphML(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<graphml xmlns=\"http://graphml.graphdrawing.org/xmlns\">\n");
            
            // Define attributes
            writer.write("  <key id=\"name\" for=\"node\" attr.name=\"name\" attr.type=\"string\"/>\n");
            writer.write("  <key id=\"pagerank\" for=\"node\" attr.name=\"pagerank\" attr.type=\"double\"/>\n");
            writer.write("  <key id=\"degree\" for=\"node\" attr.name=\"degree\" attr.type=\"double\"/>\n");
            writer.write("  <key id=\"betweenness\" for=\"node\" attr.name=\"betweenness\" attr.type=\"double\"/>\n");
            writer.write("  <key id=\"community\" for=\"node\" attr.name=\"community\" attr.type=\"int\"/>\n");
            writer.write("  <key id=\"posts\" for=\"node\" attr.name=\"posts\" attr.type=\"int\"/>\n");
            
            writer.write("  <graph id=\"SNS-P2P\" edgedefault=\"undirected\">\n");
            
            // Write nodes
            for (Map.Entry<String, NetworkMetrics> entry : allMetrics.entrySet()) {
                NetworkMetrics m = entry.getValue();
                writer.write(String.format("    <node id=\"%s\">\n", m.getIpAddress()));
                writer.write(String.format("      <data key=\"name\">%s</data>\n", m.getNodeName()));
                writer.write(String.format("      <data key=\"pagerank\">%.6f</data>\n", m.getPageRank()));
                writer.write(String.format("      <data key=\"degree\">%.6f</data>\n", m.getDegreeCentrality()));
                writer.write(String.format("      <data key=\"betweenness\">%.6f</data>\n", m.getBetweennessCentrality()));
                writer.write(String.format("      <data key=\"community\">%d</data>\n", m.getCommunityId()));
                writer.write(String.format("      <data key=\"posts\">%d</data>\n", m.getTotalPosts()));
                writer.write("    </node>\n");
            }
            
            // Write edges
            int edgeId = 0;
            Set<String> processedEdges = new HashSet<>();
            for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
                String source = entry.getKey();
                for (String target : entry.getValue()) {
                    String edgeKey = source.compareTo(target) < 0 ? 
                        source + "-" + target : target + "-" + source;
                    
                    if (!processedEdges.contains(edgeKey)) {
                        writer.write(String.format("    <edge id=\"e%d\" source=\"%s\" target=\"%s\"/>\n",
                            edgeId++, source, target));
                        processedEdges.add(edgeKey);
                    }
                }
            }
            
            writer.write("  </graph>\n");
            writer.write("</graphml>\n");
            
            System.out.println("✓ GraphML exported to: " + filename);
        } catch (IOException e) {
            System.err.println("Error exporting GraphML: " + e.getMessage());
        }
    }
    
    /**
     * Export to D3.js compatible JSON format
     */
    public void exportToD3JSON(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("{\n");
            writer.write("  \"nodes\": [\n");
            
            // Write nodes
            boolean first = true;
            for (Map.Entry<String, NetworkMetrics> entry : allMetrics.entrySet()) {
                if (!first) writer.write(",\n");
                NetworkMetrics m = entry.getValue();
                writer.write(String.format(
                    "    {\"id\": \"%s\", \"name\": \"%s\", " +
                    "\"pagerank\": %.6f, \"degree\": %.6f, " +
                    "\"betweenness\": %.6f, \"community\": %d, " +
                    "\"posts\": %d, \"messages\": %d}",
                    m.getIpAddress(), m.getNodeName(),
                    m.getPageRank(), m.getDegreeCentrality(),
                    m.getBetweennessCentrality(), m.getCommunityId(),
                    m.getTotalPosts(), m.getTotalMessages()
                ));
                first = false;
            }
            
            writer.write("\n  ],\n");
            writer.write("  \"links\": [\n");
            
            // Write edges
            first = true;
            Set<String> processedEdges = new HashSet<>();
            for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
                String source = entry.getKey();
                for (String target : entry.getValue()) {
                    String edgeKey = source.compareTo(target) < 0 ? 
                        source + "-" + target : target + "-" + source;
                    
                    if (!processedEdges.contains(edgeKey)) {
                        if (!first) writer.write(",\n");
                        writer.write(String.format(
                            "    {\"source\": \"%s\", \"target\": \"%s\"}",
                            source, target
                        ));
                        processedEdges.add(edgeKey);
                        first = false;
                    }
                }
            }
            
            writer.write("\n  ]\n");
            writer.write("}\n");
            
            System.out.println("✓ D3.js JSON exported to: " + filename);
        } catch (IOException e) {
            System.err.println("Error exporting D3 JSON: " + e.getMessage());
        }
    }
    
    /**
     * Export to CSV format for easy analysis in Excel/R/Python
     */
    public void exportToCSV(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            // Header
            writer.write("Node,Name,IP,DegreeCentrality,BetweennessCentrality," +
                        "ClosenessCentrality,PageRank,Posts,Messages," +
                        "Community,ClusteringCoefficient,DirectConnections\n");
            
            // Data rows
            for (Map.Entry<String, NetworkMetrics> entry : allMetrics.entrySet()) {
                NetworkMetrics m = entry.getValue();
                writer.write(String.format("%s,%s,%s,%.6f,%.6f,%.6f,%.6f,%d,%d,%d,%.6f,%d\n",
                    m.getNodeId(), m.getNodeName(), m.getIpAddress(),
                    m.getDegreeCentrality(), m.getBetweennessCentrality(),
                    m.getClosenessCentrality(), m.getPageRank(),
                    m.getTotalPosts(), m.getTotalMessages(),
                    m.getCommunityId(), m.getClusteringCoefficient(),
                    m.getDirectConnections().size()
                ));
            }
            
            System.out.println("✓ CSV exported to: " + filename);
        } catch (IOException e) {
            System.err.println("Error exporting CSV: " + e.getMessage());
        }
    }
    
    /**
     * Export adjacency matrix
     */
    public void exportAdjacencyMatrix(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            List<String> nodes = new ArrayList<>(allMetrics.keySet());
            
            // Header row
            writer.write("Node");
            for (String node : nodes) {
                writer.write("," + allMetrics.get(node).getNodeName());
            }
            writer.write("\n");
            
            // Matrix rows
            for (String rowNode : nodes) {
                writer.write(allMetrics.get(rowNode).getNodeName());
                for (String colNode : nodes) {
                    int value = adjacencyList.get(rowNode).contains(colNode) ? 1 : 0;
                    writer.write("," + value);
                }
                writer.write("\n");
            }
            
            System.out.println("✓ Adjacency matrix exported to: " + filename);
        } catch (IOException e) {
            System.err.println("Error exporting adjacency matrix: " + e.getMessage());
        }
    }
    
    /**
     * Generate ASCII visualization for terminal
     */
    public String generateASCIIVisualization() {
        StringBuilder sb = new StringBuilder();
        
        sb.append("╔═══════════════════════════════════════════════════════════════╗\n");
        sb.append("║                 SNS-P2P NETWORK VISUALIZATION                 ║\n");
        sb.append("╚═══════════════════════════════════════════════════════════════╝\n\n");
        
        // Show connections
        for (Map.Entry<String, NetworkMetrics> entry : allMetrics.entrySet()) {
            NetworkMetrics m = entry.getValue();
            Set<String> connections = adjacencyList.get(entry.getKey());
            
            sb.append(String.format("🔵 %s (%s)\n", m.getNodeName(), m.getIpAddress()));
            
            if (connections.isEmpty()) {
                sb.append("   └─ (No connections)\n");
            } else {
                int count = 0;
                for (String connIp : connections) {
                    NetworkMetrics connMetrics = allMetrics.get(connIp);
                    boolean isLast = (++count == connections.size());
                    String prefix = isLast ? "   └─" : "   ├─";
                    sb.append(String.format("%s 🔗 %s\n", prefix, 
                        connMetrics != null ? connMetrics.getNodeName() : connIp));
                }
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}
