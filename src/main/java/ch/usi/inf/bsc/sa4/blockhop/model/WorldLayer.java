package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Arrays;
import java.util.Objects;

public class WorldLayer {

    private int width;
    private int height;
    private int[][] tiles;

    //Jana:
     //constructor for empty world layer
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
    //TODO: change implementation after height and width constants

     //constructor for world layer with existing tile grid
     public WorldLayer(int[][] tiles){
         if(isTilesValid(tiles)){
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
        if(tiles.length !=256){
            return false;
        }
        boolean different_height = false;
        for(int i=0; i <= tiles.length; i++){
            if(tiles[i].length != 14){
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
        return Objects.hash(width, height, Arrays.deepHashCode(tiles));
    }
}
