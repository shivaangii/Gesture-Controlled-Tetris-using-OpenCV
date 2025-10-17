package tetris;

import java.awt.Color;
import java.awt.Graphics;

public class Matrix implements StateTransition {
   public final static int ROWS = 20;
   public final static int COLS = 10;
   public final static int CELL_SIZE = Shape.CELL_SIZE;
   
   private static final Color COLOR_EMPTY = Color.BLACK;
   
   boolean map[][] = new boolean[ROWS][COLS];
   Color colorMap[][] = new Color[ROWS][COLS];
   Shape shape;
   
   public Matrix() { }
   
   @Override
   public void newGame() {
      for (int row = 0; row < ROWS; row++) {
         for (int col = 0; col < COLS; col++) {
            map[row][col] = false;
            colorMap[row][col] = null;
         }
      }
      shape = Shape.newShape();
   }
   
   public boolean stepGame(Action action) {
      switch (action) {
         case LEFT:
            shape.x--;
            if (!actionAllowed()) shape.x++;
            break;
         case RIGHT:
            shape.x++;
            if (!actionAllowed()) shape.x--;
            break;
         case ROTATE_LEFT:
            shape.rotateLeft();
            if (!actionAllowed()) shape.undoRotate();
            break;
         case ROTATE_RIGHT:
            shape.rotateRight();
            if (!actionAllowed()) shape.undoRotate();
            break;
         case HARD_DROP:
         case SOFT_DROP:
         case DOWN:
            shape.y++;
            if (!actionAllowed()) {
               shape.y--;
               return true;
            }
            break;
      }
      return false;
   }
   
   public boolean actionAllowed() {
      for (int r = 0; r < shape.rows; r++) {
         for (int c = 0; c < shape.cols; c++) {
            int row = r + shape.y;
            int col = c + shape.x;
            if (shape.map[r][c]
                && (row < 0 || row >= Matrix.ROWS
                    || col < 0 || col >= Matrix.COLS
                    || this.map[row][col])) {
               return false;
            }
         }
      }
      return true;
   }
   
   public int lockDown() {
      Color color = Shape.getColor(shape.shapeIdx);
      for (int r = 0; r < shape.rows; r++) {
         for (int c = 0; c < shape.cols; c++) {
            if (shape.map[r][c]) {
               int row = r + shape.y;
               int col = c + shape.x;
               this.map[row][col] = true;
               this.colorMap[row][col] = color;
            }
         }
      }
      return clearLines();
   }
   
   public int clearLines() {
      int row = ROWS - 1;
      int rowsRemoved = 0;
      boolean removeThisRow;

      while (row >= 0) {
         removeThisRow = true;
         for (int col = 0; col < COLS; col++) {
            if (!map[row][col]) {
               removeThisRow = false;
               break;
            }
         }

         if (removeThisRow) {
            for (int row1 = row; row1 > 0; row1--) {
               for (int col1 = 0; col1 < COLS; col1++) {
                  map[row1][col1] = map[row1 - 1][col1];
                  colorMap[row1][col1] = colorMap[row1 - 1][col1];
               }
            }
            rowsRemoved++;
            for (int col = 0; col < COLS; col++) {
               map[0][col] = false;
               colorMap[0][col] = null;
            }
         } else {
            row--;
         }
      }
      return rowsRemoved;
   }
   
   public void paint(Graphics g) {
      int yOffset = 1;
      for (int row = 0; row < ROWS; row++) {
         for (int col = 0; col < COLS; col++) {
            if (map[row][col]) {
               g.setColor(colorMap[row][col]);
            } else {
               g.setColor(COLOR_EMPTY);
            }
            g.fill3DRect(col*CELL_SIZE, row*CELL_SIZE+yOffset,
                  CELL_SIZE, CELL_SIZE, true);
         }
      }
      shape.paint(g);
   }
}
