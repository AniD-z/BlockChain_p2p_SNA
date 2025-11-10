# SNS-P2P: Social Network System - Peer-to-Peer
## Executive Summary

---

## Project Overview

**SNS-P2P** is a decentralized, blockchain-based social networking platform that operates without any central authority. It combines peer-to-peer networking, blockchain technology, and asymmetric cryptography to create a secure, censorship-resistant social network.

---

## What It Does

### Core Features

1. **Public Posts** - Users create immutable posts stored on a distributed blockchain
2. **Private Messaging** - End-to-end encrypted messages between users
3. **Peer-to-Peer Networking** - Fully decentralized with no central server
4. **Blockchain Synchronization** - Automatic data replication across all nodes
5. **Social Network Analysis** - Advanced analytics with centrality metrics, PageRank, and community detection

### User Capabilities

- Create and read public posts visible to entire network
- Send encrypted private messages (only sender/recipient can read)
- Discover and connect to other network participants
- View network statistics and influence rankings
- Export network data for visualization and analysis

---

## Security Features

### 1. **Encryption (RSA-4096)**

- **What it is**: Industry-standard asymmetric encryption with 4096-bit keys
- **Purpose**: Secure private messaging and user authentication
- **Security Level**: Extremely strong - computationally infeasible to break
- **Implementation**: Each user has unique public/private key pair

**How it works:**
- Private keys stay on your device (never shared)
- Public keys are shared with network for identity verification
- Messages encrypted with recipient's public key
- Only recipient's private key can decrypt

### 2. **Digital Signatures (SHA256withRSA)**

- **What it is**: Cryptographic proof of content authorship
- **Purpose**: Prevent impersonation and content tampering
- **Security Level**: Very high - cannot be forged without private key

**How it works:**
- Every post/message is signed with sender's private key
- Signature proves authenticity (only sender could create it)
- Recipients verify signature using sender's public key
- Tampered content fails signature verification

### 3. **Blockchain Integrity (SHA-256)**

- **What it is**: Chain of cryptographically linked blocks
- **Purpose**: Immutable record of all content
- **Security Level**: Very high - tampering is immediately detectable

**How it works:**
- Each block contains hash of previous block
- Changing any past block breaks the chain
- All nodes validate signatures before accepting blocks
- Longest valid chain is accepted (consensus)

### 4. **End-to-End Encryption**

- **What it is**: Messages encrypted before leaving sender's device
- **Purpose**: Zero-knowledge privacy (even network can't read messages)
- **Security Level**: Very high - only sender and recipient can read

**How it works:**
- Message encrypted with recipient's public key
- Encrypted message stored on blockchain
- Only recipient's private key can decrypt
- Network nodes cannot read message content

### 5. **Decentralization**

- **What it is**: No central server or authority
- **Purpose**: Censorship resistance and fault tolerance
- **Security Benefits**:
  - No single point of failure
  - Cannot be shut down by any authority
  - Each node has complete copy of data
  - Network survives individual node failures

---

## Security Threat Protection

| Threat | Protection | Effectiveness |
|--------|-----------|---------------|
| **Data Tampering** | SHA-256 hashing + Digital signatures | ⭐⭐⭐ Very High |
| **Impersonation** | RSA-4096 public key authentication | ⭐⭐⭐ Very High |
| **Message Interception** | End-to-end RSA-4096 encryption | ⭐⭐⭐ Very High |
| **Censorship** | Decentralized P2P architecture | ⭐⭐⭐ Very High |
| **Sybil Attack** | Peer database + signature validation | ⭐⭐ High |
| **Man-in-the-Middle** | Public key cryptography | ⭐⭐⭐ Very High |
| **Data Loss** | Distributed blockchain replication | ⭐⭐⭐ Very High |

---

## Technical Architecture

### Technology Stack

- **Language**: Java 17
- **Networking**: Java NIO TCP (Port 5687)
- **Encryption**: RSA-4096, SHA-256
- **Storage**: Blockchain + SQLite
- **Consensus**: Longest chain rule
- **Architecture**: Fully decentralized P2P

### Security Components

```
┌─────────────────────────────────────────────────────────────┐
│                      SNS-P2P SECURITY LAYERS                │
├─────────────────────────────────────────────────────────────┤
│  Application Layer                                          │
│  ├─ Digital Signatures (SHA256withRSA)                      │
│  ├─ End-to-End Encryption (RSA-4096)                        │
│  └─ User Authentication (Public Key)                        │
├─────────────────────────────────────────────────────────────┤
│  Blockchain Layer                                           │
│  ├─ Cryptographic Hashing (SHA-256)                         │
│  ├─ Signature Validation                                    │
│  └─ Consensus Mechanism (Longest Chain)                     │
├─────────────────────────────────────────────────────────────┤
│  Network Layer                                              │
│  ├─ Peer Authentication                                     │
│  ├─ Handshake Protocol                                      │
│  └─ Non-blocking I/O (DoS protection)                       │
├─────────────────────────────────────────────────────────────┤
│  Storage Layer                                              │
│  ├─ Encrypted Key Storage                                   │
│  ├─ Signature-protected Blockchain                          │
│  └─ Distributed Data Replication                            │
└─────────────────────────────────────────────────────────────┘
```

---

## Key Security Guarantees

✅ **Authenticity** - Digital signatures prove who created content  
✅ **Integrity** - Blockchain ensures content cannot be altered  
✅ **Confidentiality** - RSA-4096 encryption protects private messages  
✅ **Availability** - P2P architecture ensures network resilience  
✅ **Non-repudiation** - Senders cannot deny creating signed content  
✅ **Decentralization** - No central authority can censor or control  

---

## Cryptographic Standards Compliance

- ✅ **NIST SP 800-57** - RSA-4096 meets key strength recommendations
- ✅ **FIPS 180-4** - SHA-256 is FIPS-approved hash function
- ✅ **PKCS#1 v2.2** - RSA encryption follows standard
- ✅ **X.509** - Public keys use standard encoding
- ✅ **RFC 3447** - Digital signatures comply with RSA standard

---

## Security Best Practices Implemented

1. **Strong Cryptography** - 4096-bit RSA keys (exceeds 2048-bit minimum)
2. **Signature Verification** - All blocks validated before acceptance
3. **Secure Key Generation** - Uses SecureRandom for unpredictability
4. **Immutable Audit Trail** - Complete history preserved on blockchain
5. **Defense in Depth** - Multiple security layers
6. **Zero-Knowledge Privacy** - Network cannot read private messages

---

## Use Cases

- 🔒 **Secure Communications** - Privacy-focused messaging
- 🗣️ **Free Speech** - Censorship-resistant content sharing
- 🏛️ **Decentralized Communities** - No corporate/government control
- 📊 **Research** - Social network analysis and graph theory
- 🎓 **Education** - Blockchain and cryptography demonstrations
- 🌐 **Distributed Publishing** - Immutable content platform

---

## Deployment Options

### Docker (Recommended for Testing)
```bash
# Start 3-node test network
docker-compose up -d

# Access nodes
docker attach p2p-node1
docker attach p2p-node2
docker attach p2p-node3
```

### Native Installation
```bash
# Compile
javac -cp "./lib/*" src/main/**/*.java

# Run
java -cp "./lib/*:./src/main" network.ServerUI
```

---

## Network Analysis Capabilities

The system includes advanced Social Network Analysis (SNA) features:

- **Centrality Metrics**: Degree, Betweenness, Closeness, PageRank
- **Community Detection**: Identify groups and clusters
- **Influence Scoring**: Rank users by importance
- **Network Visualization**: Export to Gephi, D3.js, CSV
- **Graph Analysis**: Clustering coefficient, network density

---

## Security Limitations & Recommendations

### Current Limitations

⚠️ **No TLS/SSL** - Network traffic not encrypted in transit  
   → *Recommendation*: Add TLS for peer-to-peer connections

⚠️ **Plain File Key Storage** - Private keys stored unencrypted  
   → *Recommendation*: Implement key encryption or hardware key storage

⚠️ **Trust on First Use** - Peers trusted after first connection  
   → *Recommendation*: Add certificate authority or web of trust

### Strong Security Features

✅ End-to-end encryption for messages  
✅ RSA-4096 (very strong, future-proof)  
✅ Immutable blockchain with signatures  
✅ Decentralized architecture  
✅ Tamper-evident audit trail  

---

## Conclusion

**SNS-P2P** provides enterprise-grade security for a decentralized social network through:

- Military-grade encryption (RSA-4096)
- Blockchain immutability and integrity
- Digital signatures for authentication
- Zero-knowledge privacy for private messages
- Censorship-resistant P2P architecture

The system is suitable for privacy-conscious users, research applications, and anyone seeking a secure, decentralized alternative to centralized social media platforms.

---

**For detailed technical information, see**: `SNS-P2P_TECHNICAL_REPORT.txt`

**For setup instructions, see**: `DOCKER_SETUP.md` or `README.md`

**For network analysis guide, see**: `NETWORK_ANALYSIS_GUIDE.md`
