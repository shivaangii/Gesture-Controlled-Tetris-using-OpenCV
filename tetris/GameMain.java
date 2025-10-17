package tetris;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GameMain extends JPanel implements StateTransition {
   
   public static final int STATUS_BAR_HEIGHT = 30;
   public static final int CANVAS_WIDTH = Matrix.COLS * Matrix.CELL_SIZE;
   public static final int CANVAS_HEIGHT = Matrix.ROWS * Matrix.CELL_SIZE;
   public static final Color COLOR_BG = Color.BLACK;
   public static final Color COLOR_BG_STATUS = new Color(40, 40, 40);
   public static final Font FONT_STATUS = new Font("Dialog", Font.BOLD, 14);

   public static final int UPDATE_INTERVAL = 800; 
   public static final int FAST_UPDATE_INTERVAL = 50;  
   public static final int MIN_UPDATE_INTERVAL = 100;  

   private State state;   
   private Matrix matrix; 
   
   private int score;
   private int linesCleared;
   private int level;

   private Timer gameTimer;  
   private Timer softDropTimer;  
   private boolean isSoftDropping = false;  

   private GestureReceiver gestureReceiver;
   private Timer gestureProcessTimer;
   private boolean gestureControlEnabled = false;

   public GameMain() {
      setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT + STATUS_BAR_HEIGHT));
      setBackground(COLOR_BG);
      
      matrix = new Matrix();
      
      gameTimer = new Timer(UPDATE_INTERVAL, new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            boolean hitBottom = matrix.stepGame(Action.DOWN);
            
            if (hitBottom) {
               int rows = matrix.lockDown();
               updateScore(rows);
               
               matrix.shape = Shape.newShape();
               if (!matrix.actionAllowed()) {
                  state = State.GAMEOVER;
                  gameTimer.stop();
               }
            }
            repaint();
         }
      });
      
      softDropTimer = new Timer(FAST_UPDATE_INTERVAL, new ActionListener() {
        
         @Override
         public void actionPerformed(ActionEvent e) {
            if (isSoftDropping && state == State.PLAYING) {
               boolean hitBottom = matrix.stepGame(Action.DOWN);
               if (hitBottom) {
                  int rows = matrix.lockDown();
                  updateScore(rows);
                  matrix.shape = Shape.newShape();

                  if (!matrix.actionAllowed()) {
                     state = State.GAMEOVER;
                     gameTimer.stop();
                     softDropTimer.stop();
                  }
                  isSoftDropping = false;
                  softDropTimer.stop();
               }
               repaint();
            }
         }
      });
      
      gestureReceiver = new GestureReceiver();
      gestureReceiver.setDaemon(true);
      gestureReceiver.start();
      
      gestureProcessTimer = new Timer(50, new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            if (gestureControlEnabled && state == State.PLAYING) {
               processGestures();
            }
         }
      });
      gestureProcessTimer.start();
      
      setFocusable(true);
      requestFocus();
      addKeyListener(new KeyAdapter() {
         @Override
         public void keyPressed(KeyEvent e) {
            if (state == State.PLAYING) {
               switch (e.getKeyCode()) {
                  case KeyEvent.VK_LEFT:
                     matrix.stepGame(Action.LEFT);
                     repaint();
                     break;
                  case KeyEvent.VK_RIGHT:
                     matrix.stepGame(Action.RIGHT);
                     repaint();
                     break;
                  case KeyEvent.VK_DOWN:
                     if (!isSoftDropping) {
                        isSoftDropping = true;
                        softDropTimer.start();
                     }
                     break;
                  case KeyEvent.VK_UP:
                     matrix.stepGame(Action.ROTATE_RIGHT);
                     repaint();
                     break;
                  case KeyEvent.VK_SPACE:
                     while (!matrix.stepGame(Action.DOWN)) {
                     }
                     int rows = matrix.lockDown();
                     updateScore(rows);
                     matrix.shape = Shape.newShape();
                     if (!matrix.actionAllowed()) {
                        state = State.GAMEOVER;
                        gameTimer.stop();
                     }
                     repaint();
                     break;
                  case KeyEvent.VK_Z:
                     matrix.stepGame(Action.ROTATE_LEFT);
                     repaint();
                     break;
                  case KeyEvent.VK_G:
                     toggleGestureControl();
                     break;
               }
            } else if (state == State.GAMEOVER) {
               if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                  newGame();
                  repaint();
               }
            }
         }
         
         @Override
         public void keyReleased(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_DOWN) {
               isSoftDropping = false;
               softDropTimer.stop();
            }
         }
      });
      
      newGame();
   }

   @Override
   public void newGame() {
      matrix.newGame();
      
      score = 0;
      linesCleared = 0;
      level = 1;
      
      isSoftDropping = false;
      if (softDropTimer.isRunning()) {
         softDropTimer.stop();
      }
      
      state = State.PLAYING;
      
      gameTimer.setDelay(UPDATE_INTERVAL);
      gameTimer.start();
   }

   private void updateScore(int rows) {
      if (rows == 0) return;
      
      linesCleared += rows;
      
      switch (rows) {
         case 1:
            score += 40 * level;
            break;
         case 2:
            score += 100 * level;
            break;
         case 3:
            score += 300 * level;
            break;
         case 4:
            score += 1200 * level;
            break;
      }
      
      level = (linesCleared / 10) + 1;
      
      int newDelay = Math.max(MIN_UPDATE_INTERVAL, UPDATE_INTERVAL - (level - 1) * 70);
      gameTimer.setDelay(newDelay);
   }
   
   private void toggleGestureControl() {
      gestureControlEnabled = !gestureControlEnabled;
      if (gestureControlEnabled) {
         System.out.println("✋ Gesture Control ENABLED");
      } else {
         System.out.println("⌨️  Keyboard Control ENABLED");
      }
   }
   
   private void processGestures() {
      String gesture = gestureReceiver.getNextGesture();
      if (gesture == null) return;
      
      switch (gesture) {
         case "LEFT":
            matrix.stepGame(Action.LEFT);
            repaint();
            break;
         case "RIGHT":
            matrix.stepGame(Action.RIGHT);
            repaint();
            break;
         case "DOWN":
            boolean hitBottom = matrix.stepGame(Action.DOWN);
            if (hitBottom) {
               int rows = matrix.lockDown();
               updateScore(rows);
               matrix.shape = Shape.newShape();
               if (!matrix.actionAllowed()) {
                  state = State.GAMEOVER;
                  gameTimer.stop();
               }
            }
            repaint();
            break;
         case "ROTATE_RIGHT":
            matrix.stepGame(Action.ROTATE_RIGHT);
            repaint();
            break;
         case "ROTATE_LEFT":
            matrix.stepGame(Action.ROTATE_LEFT);
            repaint();
            break;
         case "HARD_DROP":
            while (!matrix.stepGame(Action.DOWN)) {
            }
            int rows = matrix.lockDown();
            updateScore(rows);
            matrix.shape = Shape.newShape();
            if (!matrix.actionAllowed()) {
               state = State.GAMEOVER;
               gameTimer.stop();
            }
            repaint();
            break;
         case "PAUSE":
            if (gameTimer.isRunning()) {
               gameTimer.stop();
            } else {
               gameTimer.start();
            }
            break;
      }
   }

   @Override
   public void paintComponent(Graphics g) {
      super.paintComponent(g);
      
      g.setColor(COLOR_BG_STATUS);
      g.fillRect(0, 0, CANVAS_WIDTH, STATUS_BAR_HEIGHT);
      
      g.setColor(Color.WHITE);
      g.setFont(FONT_STATUS);
      
      String statusText = "Score: " + score + "  |  Lines: " + linesCleared + "  |  Level: " + level;
      g.drawString(statusText, 10, 20);
      
      if (gestureControlEnabled) {
         g.setColor(Color.GREEN);
         g.drawString("✋ GESTURE", CANVAS_WIDTH - 100, 20);
      } else {
         g.setColor(Color.CYAN);
         g.drawString("⌨ KEYBOARD", CANVAS_WIDTH - 110, 20);
      }
      
      g.translate(0, STATUS_BAR_HEIGHT);
      
      matrix.paint(g);
      
      if (state == State.GAMEOVER) {
         g.setColor(Color.RED);
         g.setFont(new Font("Dialog", Font.BOLD, 30));
         g.drawString("GAME OVER", CANVAS_WIDTH / 2 - 100, CANVAS_HEIGHT / 2);
         g.setFont(new Font("Dialog", Font.PLAIN, 16));
         g.drawString("Press SPACE to restart", CANVAS_WIDTH / 2 - 90, CANVAS_HEIGHT / 2 + 30);
      }
   }

   public static void main(String[] args) {
      SwingUtilities.invokeLater(new Runnable() {
         @Override
         public void run() {
            JFrame frame = new JFrame("Tetris");
            frame.setContentPane(new GameMain());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
         }
      });
   }
}
