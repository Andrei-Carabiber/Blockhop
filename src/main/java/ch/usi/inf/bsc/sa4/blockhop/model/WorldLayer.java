package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Arrays;

public class WorldLayer {

    private int width;
    private int height;
    private int[][] tiles;

    //Jana:
     //constructor for emptry world layer
    public WorldLayer(int width,int height){
        if (width <= 0 || height <= 0){
            throw new IllegalArgumentException("Width and height have to be positive");
        }
        this.width = width;
        this.height = height;
        this.tiles = new int[height][width];
    }

     //getters
     public int getWidth() {
         return width;
     }

     public int getHeight() {
         return height;
     }

     //setters
     public void setWidth(int width) {
        if (width <= 0){
            throw new IllegalArgumentException("Width has to be positive");
        }
         this.width = width;
     }

     public void setHeight(int height) {
        if (height <= 0){
            throw new IllegalArgumentException("Height has to be positive");
        }
         this.height = height;
     }
     
     //toString
     @Override
     public String toString(){
        return "WorldLayer{" + "width=" + width + ", height=" + height + ", tiles=" + Arrays.deepToString(tiles) + "}";
     }

     //Nicolo:
     //constructor for world layer with existing tile grid
     //getTiles
     //setTiles
     //equals
     //hashCode

}
