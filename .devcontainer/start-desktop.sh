#!/bin/bash

# Start virtual display
if ! pgrep -f "Xvfb :1" > /dev/null; then
    Xvfb :1 -screen 0 1280x800x24 &
fi

export DISPLAY=:1
sleep 2

# Start VNC server
if ! pgrep -f "x11vnc.*5900" > /dev/null; then
    x11vnc -display :1 -nopw -forever -shared -rfbport 5900 &
fi

sleep 2

# Start noVNC server
if ! pgrep -f "websockify.*6080" > /dev/null; then
    websockify --web=/usr/share/novnc/ 6080 localhost:5900 &
fi
