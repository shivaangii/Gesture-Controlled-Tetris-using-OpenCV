package tetris;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

public class Shape {
   public final static int CELL_SIZE = 32;
   
   private static Shape shape;
   private Shape() { }
   
   int x, y;
   boolean[][] map;
   int rows, cols;
   int shapeIdx;
   private boolean[][] mapSaved = new boolean[5][5];
   
   private static final boolean[][][] SHAPES_MAP = {
         {{ false, true,  false },
          { true,  true,  false },
          { true,  false, false }},
         {{ false, true,  false},
          { false, true,  false},
          { false, true,  true }},
         {{ true, true },
          { true, true }},
         {{ false, true,  false },
          { false, true,  true  },
          { false, false, true  }},
         {{ false, true,  false, false },
          { false, true,  false, false },
          { false, true,  false, false },
          { false, true,  false, false }},
         {{ false, true,  false},
          { false, true,  false},
          { true,  true,  false}},
         {{ false, true,  false },
          { true,  true,  true  },
          { false, false, false }}};
   
   private static final Color[] SHAPES_COLOR = {
         new Color(245, 45, 65),
         Color.ORANGE,
         Color.YELLOW,
         Color.GREEN,
         Color.CYAN,
         new Color(76, 181, 245),
         Color.PINK
   };
   
   private static final Random rand = new Random();
   
   public static Color getColor(int shapeIdx) {
      return SHAPES_COLOR[shapeIdx];
   }
   
   public static Shape newShape() {
      if(shape == null) {
         shape = new Shape();
      }
      
      shape.shapeIdx = rand.nextInt(SHAPES_MAP.length);
      shape.map = SHAPES_MAP[shape.shapeIdx];
      shape.rows = shape.map.length;
      shape.cols = shape.map[0].length;
      shape.x = ((Matrix.COLS - shape.cols) / 2);
      
      outerloop:
      for (int row = 0; row < shape.rows; row++) {
         for (int col = 0; col < shape.cols; col++) {
            if (shape.map[row][col]) {
               shape.y = -row;
               break outerloop;
            }
         }
      }
      
      return shape;
   }
   
   public void rotateRight() {
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            mapSaved[row][col] = map[row][col];
         }
      }
      
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            map[row][col] = mapSaved[cols - 1 - col][row];
         }
      }
   }
   
   public void rotateLeft() {
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            mapSaved[row][col] = map[row][col];
         }
      }
      
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            map[row][col] = mapSaved[col][rows-1-row];
         }
      }
   }
   
   public void undoRotate() {
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            map[row][col] = mapSaved[row][col];
         }
      }
   }
   
   public void paint(Graphics g) {
      int yOffset = 1;
      g.setColor(SHAPES_COLOR[this.shapeIdx]);
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            if (map[row][col]) {
               g.fill3DRect((x+col)*CELL_SIZE, (y+row)*CELL_SIZE+yOffset,
                     CELL_SIZE, CELL_SIZE, true);
            }
         }
      }
   }
}
