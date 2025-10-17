# Tetris with Hand Gesture Control

Classic Tetris game in Java that you can control with your hands using OpenCV and MediaPipe.

## Quick Start

1. Double-click `start_game_with_gestures.bat`
2. Press **G** in the game to toggle between keyboard and gesture control
3. Show your hand to the camera and play!

## Hand Gestures

- **0 fingers (fist)** - No action
- **1 finger** - Rotate right
- **2 fingers** - Rotate left
- **3 fingers** - Move right
- **4 fingers** - Move left
- **5 fingers** - Hard drop

## Keyboard Controls

- **Arrow Keys** - Move/rotate pieces
- **Space** - Hard drop
- **Z** - Rotate counter-clockwise
- **G** - Toggle gesture/keyboard mode

## Setup

### Requirements
- Java JDK 8+
- Python 3.12
- Webcam

### Installation
```powershell
# Install Python packages
.\tetris_env_312\Scripts\Activate.ps1
pip install -r requirements.txt

# Compile Java code
javac tetris\*.java
```

## How It Works

The Python script uses MediaPipe to track your hand and count fingers. It sends commands to the Java game via UDP on port 5555. There's a 2-second cooldown between gestures to prevent accidental inputs.

## Project Structure

```
tetris/              - Java game files
hand_gesture_controller.py - Python hand tracking
tetris_env_312/      - Python virtual environment
requirements.txt     - Python dependencies
```

## Troubleshooting

- **Camera not working?** Close other apps using it
- **No gesture response?** Press G to enable gesture mode
- **Python errors?** Activate the virtual environment first

---

Made using Java, Python, OpenCV, and MediaPipe
