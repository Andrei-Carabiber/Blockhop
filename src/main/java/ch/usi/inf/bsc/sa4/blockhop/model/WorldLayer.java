package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Arrays;
import java.util.Objects;

public class WorldLayer {

    public static final int HEIGHT = 14;
    public static final int WIDTH = 256;
    private int[][] tiles;

    // Jana:
    // constructor for emptry world layer
//    public WorldLayer(int width, int height) {
//        if (width != 256 || height != 14) {
//            throw new IllegalArgumentException("Width has to be 256, height has to be 14");
//        }
//        this.width = width;
//        this.height = height;
//        this.tiles = new int[height][width];
//    }
//
//    // getters
//    public int getWidth() {
//        return width;
//    }
//
//    public int getHeight() {
//        return height;
//    }
//
//    // setters
//    public void setWidth(int width) {
//        if (width != 256) {
//            throw new IllegalArgumentException("Width has to be 256");
//        }
//        this.width = width;
//    }
//
//    public void setHeight(int height) {
//        if (height != 14) {
//            throw new IllegalArgumentException("Height has to be 14");
//        }
//        this.height = height;
//    }

    // toString
    @Override
    public String toString() {
        return "WorldLayer{" + "width=" + WIDTH + ", height=" + HEIGHT + ", tiles=" + Arrays.deepToString(tiles) + "}";
    }

     //Nicolo:
    //TODO: change implementation after height and width constants

     //constructor for world layer with existing tile grid
     public WorldLayer(int[][] tiles){
         if(isTilesValid(tiles)){
             // clone every element (array)
             this.tiles = Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
         }else{
             throw new IllegalArgumentException("tiles provided do not respect system requirements");
         }
     }

     //getTiles
    public int[][] getTiles() {
        return tiles;
    }

    //setTiles
    public void setTiles(int[][] tiles) {

        if(isTilesValid(tiles)){
            this.tiles = Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
        }else{
            throw new IllegalArgumentException("tiles provided do not respect system requirements");
        }
    }

    public boolean isTilesValid(int[][] tiles){
        //validation
        if(tiles.length !=WIDTH){
            return false;
        }
        boolean different_height = false;
        for(int i=0; i <= tiles.length; i++){
            if(tiles[i].length != HEIGHT){
                different_height = true;
                break;
            }

        }

       return different_height;

    }


    //equals
    @Override
    public boolean equals(Object obj) {

        if(this == obj){
            return true;
        }
        if(obj == null){
            throw new IllegalArgumentException("Object entered is null");
        }
        if(getClass() != obj.getClass()){
            throw new IllegalArgumentException("Object entered is not WorldLayer");
        }

        WorldLayer other = (WorldLayer)obj;
        return Arrays.deepEquals(this.tiles, other.getTiles());
    }

    //hashCode
    @Override
    public int hashCode() {
        return Objects.hash(WIDTH, HEIGHT, Arrays.deepHashCode(tiles));
    }
}
