# Social Network Analysis for P2P Social

## Overview

This module provides comprehensive Social Network Analysis (SNA) capabilities for the P2P Social blockchain network. It analyzes network structure, node importance, and community formation using various graph theory metrics.

## Features

### 📊 Centrality Metrics

1. **Degree Centrality**
   - Measures the number of direct connections a node has
   - Normalized by total possible connections
   - Identifies well-connected nodes

2. **Betweenness Centrality**
   - Measures how often a node appears on shortest paths between other nodes
   - Identifies "bridge" nodes that control information flow
   - High betweenness = critical for network cohesion

3. **Closeness Centrality**
   - Measures average distance to all other nodes
   - Identifies nodes that can quickly reach others
   - High closeness = efficient information dissemination

4. **PageRank**
   - Google's algorithm adapted for P2P networks
   - Measures node importance based on connection quality
   - Identifies influential nodes

### 🌐 Network Structure

5. **Clustering Coefficient**
   - Measures how well a node's neighbors are connected
   - Identifies tight-knit communities
   - Values close to 1 indicate strong clustering

6. **Community Detection**
   - Identifies groups of closely connected nodes
   - Uses connected components algorithm
   - Useful for understanding network segmentation

7. **Network Density**
   - Ratio of actual edges to possible edges
   - Measures overall connectivity
   - Range: 0 (no connections) to 1 (fully connected)

### 📈 Activity Metrics

- **Total Posts**: Number of public posts created
- **Total Messages**: Number of private messages sent
- **Total Interactions**: Sum of all blockchain activities

## Usage

### In-Application Analysis

After starting a node, access the SNA features from the menu:

```
7. 📊 Network Analysis Summary    - View high-level network statistics
8. 📈 Detailed Node Metrics       - See metrics for each node
9. 💾 Export Network Data         - Export data for visualization
```

### Menu Option 7: Network Analysis Summary

Displays:
- Network topology (nodes, edges, density)
- Community structure
- Top influencers (by PageRank)
- Top contributors (by posts)
- Network activity statistics

### Menu Option 8: Detailed Node Metrics

Shows for each node:
- All centrality measures
- Post and message counts
- Community membership
- Clustering coefficient
- Direct connections

### Menu Option 9: Export Network Data

Exports data in multiple formats to `./data/network_analysis/`:

1. **network_metrics.csv** - Node metrics in CSV format
   - Open in Excel, R, Python pandas
   - Columns: Node, Name, IP, Centralities, Posts, Messages, etc.

2. **network_graph.graphml** - GraphML format
   - Import into Gephi or Cytoscape
   - Full network structure with attributes
   - Best for advanced visualization

3. **network_graph.json** - D3.js compatible JSON
   - Use with web visualizations
   - Contains nodes and links arrays
   - Ready for D3.js force-directed graphs

4. **adjacency_matrix.csv** - Adjacency matrix
   - Matrix representation of connections
   - Use for mathematical analysis
   - Import into MATLAB, R, NetworkX

## Visualization Tools

### Gephi (Recommended)

1. Download Gephi: https://gephi.org/
2. Export data using menu option 9
3. Open Gephi → File → Open → Select `network_graph.graphml`
4. Apply layouts: ForceAtlas 2, Fruchterman Reingold
5. Color nodes by: Community, PageRank, Degree
6. Size nodes by: PageRank, Posts, Betweenness

### Cytoscape

1. Download Cytoscape: https://cytoscape.org/
2. Export data using menu option 9
3. File → Import → Network from File → Select `network_graph.graphml`
4. Use NetworkAnalyzer for additional metrics
5. Apply visual styles based on node attributes

### Python NetworkX

```python
import networkx as nx
import pandas as pd
import matplotlib.pyplot as plt

# Load the graph
G = nx.read_graphml('data/network_analysis/network_graph.graphml')

# Load metrics
df = pd.read_csv('data/network_analysis/network_metrics.csv')

# Visualize
pos = nx.spring_layout(G)
nx.draw(G, pos, 
        node_color=df['PageRank'], 
        node_size=df['Posts']*100,
        with_labels=True,
        cmap='YlOrRd')
plt.show()
```

### D3.js Web Visualization

```html
<!DOCTYPE html>
<html>
<head>
    <script src="https://d3js.org/d3.v7.min.js"></script>
</head>
<body>
    <svg width="800" height="600"></svg>
    <script>
        d3.json('network_graph.json').then(data => {
            const simulation = d3.forceSimulation(data.nodes)
                .force('link', d3.forceLink(data.links).id(d => d.id))
                .force('charge', d3.forceManyBody())
                .force('center', d3.forceCenter(400, 300));
            
            // Add visualization code...
        });
    </script>
</body>
</html>
```

## Interpreting Results

### High Degree Centrality
- Many direct connections
- Active participant in the network
- Potential hub node

### High Betweenness Centrality
- Critical for network connectivity
- Removing this node may fragment network
- Bridge between communities

### High PageRank
- Influential node
- Connected to other important nodes
- Opinion leader

### High Clustering Coefficient
- Part of tight-knit group
- Strong local community
- Redundant connections (resilient)

### Multiple Communities
- Network has distinct groups
- May indicate specialization
- Potential for information silos

## Example Analysis Workflow

1. **Connect nodes and create content**
   ```
   - Connect 3+ nodes
   - Create posts and messages
   - Build network activity
   ```

2. **Run initial analysis**
   ```
   Menu Option 7: Get network overview
   Check: density, communities, top nodes
   ```

3. **Deep dive into metrics**
   ```
   Menu Option 8: View detailed metrics
   Compare centrality values
   Identify influential nodes
   ```

4. **Export for visualization**
   ```
   Menu Option 9: Export all formats
   Open in Gephi for visual analysis
   Use CSV for statistical analysis
   ```

5. **Interpret findings**
   ```
   - Are there clear communities?
   - Who are the influencers?
   - Is the network well-connected?
   - Are there bottleneck nodes?
   ```

## Advanced Analysis

### In Python (using exported CSV)

```python
import pandas as pd
import seaborn as sns
import matplotlib.pyplot as plt

# Load data
df = pd.read_csv('data/network_analysis/network_metrics.csv')

# Correlation analysis
corr = df[['DegreeCentrality', 'BetweennessCentrality', 
           'PageRank', 'Posts']].corr()
sns.heatmap(corr, annot=True)
plt.show()

# Find most influential nodes
top_nodes = df.nlargest(5, 'PageRank')
print(top_nodes[['Name', 'PageRank', 'Posts', 'DegreeCentrality']])

# Community analysis
community_stats = df.groupby('Community').agg({
    'Name': 'count',
    'Posts': 'sum',
    'PageRank': 'mean'
})
print(community_stats)
```

## Performance Notes

- Analysis time scales with network size (O(n²) to O(n³))
- Small networks (<10 nodes): Instant
- Medium networks (10-100 nodes): <1 second
- Large networks (>100 nodes): Several seconds

## Future Enhancements

- Real-time tracking of connections
- Temporal network analysis
- Sentiment analysis of posts
- Recommendation system based on PageRank
- Community evolution over time
- Influence propagation modeling

## References

- **Centrality Measures**: Freeman, L. C. (1978). Centrality in social networks
- **PageRank**: Page, L., et al. (1999). The PageRank citation ranking
- **Clustering**: Watts, D. J., & Strogatz, S. H. (1998). Collective dynamics
- **Community Detection**: Newman, M. E. J. (2006). Modularity and community structure

## Support

For questions or issues with the SNA module, check:
1. Network has at least 2 connected nodes
2. Blockchain contains some posts/messages
3. Data directory has write permissions
4. Java version 17+ is installed

---

**Created for P2P Social - Decentralized Social Network Analysis**
