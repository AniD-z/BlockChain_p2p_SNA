#!/bin/bash

# Quick script to open terminals for each node
# Requires tmux or gnome-terminal

if command -v gnome-terminal &> /dev/null; then
    echo "Opening terminals for each node..."
    gnome-terminal --tab --title="Node 1" -- bash -c "docker attach p2p-node1; exec bash"
    gnome-terminal --tab --title="Node 2" -- bash -c "docker attach p2p-node2; exec bash"
    gnome-terminal --tab --title="Node 3" -- bash -c "docker attach p2p-node3; exec bash"
    echo "✓ Terminals opened"
elif command -v tmux &> /dev/null; then
    echo "Opening tmux session with 3 panes..."
    tmux new-session -d -s p2p-social
    tmux send-keys -t p2p-social "docker attach p2p-node1" C-m
    tmux split-window -h -t p2p-social
    tmux send-keys -t p2p-social "docker attach p2p-node2" C-m
    tmux split-window -v -t p2p-social
    tmux send-keys -t p2p-social "docker attach p2p-node3" C-m
    tmux attach -t p2p-social
else
    echo "Please install gnome-terminal or tmux to use this script"
    echo ""
    echo "Or manually open 3 terminals and run:"
    echo "  Terminal 1: docker attach p2p-node1"
    echo "  Terminal 2: docker attach p2p-node2"
    echo "  Terminal 3: docker attach p2p-node3"
fi
