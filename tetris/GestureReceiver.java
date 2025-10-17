package tetris;

import java.net.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class GestureReceiver extends Thread {
   private static final int PORT = 5555;
   private DatagramSocket socket;
   private boolean running = true;
   private BlockingQueue<String> gestureQueue;
   
   public GestureReceiver() {
      this.gestureQueue = new LinkedBlockingQueue<>();
      try {
         this.socket = new DatagramSocket(PORT);
         System.out.println("Gesture receiver started on port " + PORT);
      } catch (SocketException e) {
         System.err.println("Failed to start receiver: " + e.getMessage());
      }
   }
   
   @Override
   public void run() {
      byte[] buffer = new byte[256];
      
      while (running) {
         try {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            
            String gesture = new String(packet.getData(), 0, packet.getLength()).trim();
            gestureQueue.offer(gesture);
            
         } catch (Exception e) {
            if (running) {
               System.err.println("Error: " + e.getMessage());
            }
         }
      }
   }
   
   public String getNextGesture() {
      return gestureQueue.poll();
   }
   
   public boolean hasGestures() {
      return !gestureQueue.isEmpty();
   }
   
   public void stopReceiver() {
      running = false;
      if (socket != null && !socket.isClosed()) {
         socket.close();
      }
   }
}
