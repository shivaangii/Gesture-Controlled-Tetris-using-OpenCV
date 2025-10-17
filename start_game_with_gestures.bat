@echo off
echo ========================================
echo   TETRIS with Hand Gesture Control
echo ========================================
echo.

cd /d "%~dp0"

REM Check if virtual environment exists
if not exist "tetris_env_312\Scripts\activate.bat" (
    echo ERROR: Virtual environment not found!
    echo.
    echo Python packages need to be installed first
    echo.
    pause
    exit /b 1
)

REM Compile Java if needed
if not exist "tetris\GameMain.class" (
    echo Compiling Java game...
    javac tetris\*.java
    if errorlevel 1 (
        echo ERROR: Java compilation failed
        pause
        exit /b 1
    )
    echo ✓ Java compiled successfully
    echo.
)

echo ========================================
echo   Starting Tetris Game...
echo ========================================
echo.
echo The game will start in KEYBOARD mode.
echo.
start "Tetris Game" cmd /c "java tetris.GameMain"

echo Waiting 3 seconds for game to initialize...
timeout /t 3 /nobreak > nul

echo.
echo ========================================
echo   Starting Hand Gesture Controller...
echo ========================================
echo.
echo IMPORTANT:
echo   1. Position your hand in front of the camera
echo   2. In the game window, press 'G' to enable gesture control
echo   3. Look for "✋ GESTURE" in the top-right of the game
echo.
echo Press 'q' in the camera window to quit
echo.

REM Activate virtual environment and start gesture controller
call tetris_env_312\Scripts\activate.bat
python hand_gesture_controller.py

echo.
echo Gesture controller stopped.
pause
