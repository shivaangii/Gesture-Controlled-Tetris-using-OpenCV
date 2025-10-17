import cv2
import mediapipe as mp
import socket
import time

class HandGestureController:
    def __init__(self, host='localhost', port=5555):
        print("Hand Gesture Controller for Tetris")
        print("=" * 50)
        
        self.mp_hands = mp.solutions.hands
        self.mp_drawing = mp.solutions.drawing_utils
        self.hands = self.mp_hands.Hands(
            static_image_mode=False,
            max_num_hands=1,
            min_detection_confidence=0.7,
            min_tracking_confidence=0.7
        )
        
        self.cap = cv2.VideoCapture(0, cv2.CAP_DSHOW)
        if not self.cap.isOpened():
            print("ERROR: Could not open camera!")
            exit(1)
        
        self.cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)
        self.cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)
        
        self.sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        self.host = host
        self.port = port
        
        self.last_gesture = "No action"
        self.last_gesture_time = 0
        self.gesture_cooldown = 2.0
        
        print("Controls:")
        print("  0 Fingers (fist) - No action")
        print("  1 Finger - Rotate Right")
        print("  2 Fingers - Rotate Left")
        print("  3 Fingers - Move Right")
        print("  4 Fingers - Move Left")
        print("  5 Fingers - Hard Drop")
        print("\nPress 'q' to quit\n")
    
    def count_fingers(self, landmarks):
        fingers = []
        
        if landmarks[4].x < landmarks[3].x:
            fingers.append(1)
        else:
            fingers.append(0)
        
        finger_tips = [8, 12, 16, 20]
        finger_pips = [6, 10, 14, 18]
        
        for tip, pip in zip(finger_tips, finger_pips):
            if landmarks[tip].y < landmarks[pip].y:
                fingers.append(1)
            else:
                fingers.append(0)
        
        return sum(fingers)
    
    def detect_gesture(self, landmarks):
        current_time = time.time()
        finger_count = self.count_fingers(landmarks)
        
        if finger_count == 0:
            gesture = None
            display_text = "No action"
        elif finger_count == 1:
            gesture = "ROTATE_RIGHT"
            display_text = "ROTATE_RIGHT"
        elif finger_count == 2:
            gesture = "ROTATE_LEFT"
            display_text = "ROTATE_LEFT"
        elif finger_count == 3:
            gesture = "RIGHT"
            display_text = "RIGHT"
        elif finger_count == 4:
            gesture = "LEFT"
            display_text = "LEFT"
        elif finger_count == 5:
            gesture = "HARD_DROP"
            display_text = "HARD_DROP"
        else:
            gesture = None
            display_text = "No action"
        
        self.last_gesture = display_text
        
        if gesture and (current_time - self.last_gesture_time >= self.gesture_cooldown):
            self.last_gesture_time = current_time
            return gesture
        
        return None
    
    def send_command(self, command):
        try:
            self.sock.sendto(command.encode(), (self.host, self.port))
            print(f"Sent: {command}")
        except Exception as e:
            print(f"Error: {e}")
    
    def run(self):
        print("Starting camera...")
        
        while self.cap.isOpened():
            success, frame = self.cap.read()
            if not success:
                break
            
            frame = cv2.flip(frame, 1)
            rgb_frame = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            results = self.hands.process(rgb_frame)
            
            if results.multi_hand_landmarks:
                for hand_landmarks in results.multi_hand_landmarks:
                    self.mp_drawing.draw_landmarks(
                        frame, hand_landmarks, self.mp_hands.HAND_CONNECTIONS)
                    
                    landmarks = hand_landmarks.landmark
                    gesture = self.detect_gesture(landmarks)
                    
                    if gesture:
                        self.send_command(gesture)
                    
                    finger_count = self.count_fingers(landmarks)
                    cv2.putText(frame, f"Fingers: {finger_count}", (10, 30),
                               cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)
                    
                    cv2.putText(frame, f"Gesture: {self.last_gesture}", (10, 70),
                               cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)
            
            cv2.putText(frame, "Press 'q' to quit", (10, frame.shape[0] - 10),
                       cv2.FONT_HERSHEY_SIMPLEX, 0.6, (255, 255, 255), 1)
            
            cv2.imshow('Hand Gesture Control - Tetris', frame)
            
            if cv2.waitKey(5) & 0xFF == ord('q'):
                break
        
        self.cap.release()
        cv2.destroyAllWindows()
        self.sock.close()
        print("Hand gesture controller stopped")

if __name__ == "__main__":
    controller = HandGestureController()
    controller.run()
