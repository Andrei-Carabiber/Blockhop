package ch.usi.inf.bsc.sa4.blockhop.model;
import java.util.Objects;

public class PlacedObject {

    private ObjectType type;
    private ObjectType content;

    /* HELPER FUNCTION TO CHECK IF A GIVEN OBJECT TYPE IS A COIN */

    /// Returns `true` if the given object type is a coin.
    /// @spec.requires nothing.
    /// @spec.effects Returns `true` if `objectType` is one of
    /// `COIN_BRONZE`, `COIN_SILVER`, `COIN_GOLD`; otherwise, it returns `false`.
    /// @param objectType the object type to check.
    /// @return `true` if the given object type is a coin, `false` otherwise.
    private boolean isCoin(ObjectType objectType){
        return objectType == ObjectType.COIN_BRONZE ||
        objectType == ObjectType.COIN_SILVER || 
        objectType == ObjectType.COIN_GOLD;
    }

    /* HELPER FUNCTION TO CHECK IF THE TYPE-CONTENT PAIR IS CORRECT */

    /// Returns `true` if the given type-content pair is valid.
    /// @spec.requires nothing.
    /// @spec.effects Returns `true` if a box contains either a coin or `NONE`,
    /// or if a non-box object contains `NONE`; otherwise, it returns `false`.
    /// @param type the object type to check.
    /// @param content the content to check.
    /// @return `true` if the type-content pair is valid, `false` otherwise.
    private boolean isValidContentForType(ObjectType type, ObjectType content){
        if(type == ObjectType.BOX){
            return content == ObjectType.NONE || isCoin(content);
        }
        return content == ObjectType.NONE;
    }

    /* CONSTRUCTOR */

    /// Creates a placed object with the given type and content.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects Creates a `PlacedObject` with the given `type` and `content`.
    /// @param type the type of the placed object.
    /// @param content the content of the placed object.
    /// @throws IllegalArgumentException if `type == ObjectType.BOX` and `content` is neither a coin nor `NONE`,
    /// or if `type != ObjectType.BOX` and `content != ObjectType.NONE`.
    public PlacedObject(ObjectType type, ObjectType content){
        if(!isValidContentForType(type, content)){
            throw new IllegalArgumentException("Invalid content for the given object type.");
        }
        this.type = type;
        this.content = content;
    }

    /* GETTERS */

    /// Returns the type of this placed object.
    /// @spec.requires nothing.
    /// @spec.effects Returns the type of this `PlacedObject`.
    /// @return the type of this placed object.
    public ObjectType getType(){
        return type;
    }

    /// Returns the content of this placed object.
    /// @spec.requires nothing.
    /// @spec.effects Returns the content of this `PlacedObject`.
    /// @return the content of this placed object.
    public ObjectType getContent(){
        return content;
    }

    /* SETTERS */

    /// Sets the type of this placed object.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects Sets the type of this `PlacedObject` to `type`.
    /// @param type the new type of this placed object.
    /// @throws IllegalArgumentException if `type == ObjectType.BOX` and `this.content` is neither a coin nor `NONE`,
    /// or if `type != ObjectType.BOX` and `this.content != ObjectType.NONE`.
    public void setType(ObjectType type){
        if(!isValidContentForType(type, this.content)){
            throw new IllegalArgumentException("Invalid content for the given object type.");
        }
        this.type = type;
    }

    /// Sets the content of this placed object.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects Sets the content of this `PlacedObject` to `content`.
    /// @param content the new content of this placed object.
    /// @throws IllegalArgumentException if `this.type == ObjectType.BOX` and `content` is neither a coin nor `NONE`,
    /// or if `this.type != ObjectType.BOX` and `content != ObjectType.NONE`.
    public void setContent(ObjectType content){
        if(!isValidContentForType(this.type, content)){
            throw new IllegalArgumentException("Invalid content for the given object type.");
        }
        this.content = content;
    }

    /* METHOD: toString() */

    /// Returns a string representation of this placed object.
    /// @spec.requires nothing.
    /// @spec.effects Returns a string representing this `PlacedObject` through its `type` and `content`.
    /// @return a string representation of this placed object.
    @Override
    public String toString(){
        return "PlacedObject{type=" + type + ", content=" + content +"}";
    }

    /* METHOD: equals() */

    /// Checks whether this placed object is equal to another object.
    /// @spec.requires nothing.
    /// @spec.effects Returns `true` if `obj` is a `PlacedObject` with the same `type` and `content` as this `PlacedObject`,
    /// `false` otherwise.
    /// @param obj the object to compare with this placed object.
    /// @return `true` if this placed object and `obj` are equal, `false` otherwise. 
    @Override
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }
        if(!(obj instanceof PlacedObject)){
            return false;
        }
        PlacedObject other = (PlacedObject) obj;
        return this.type == other.type && this.content == other.content;
    }

    /* METHOD: hashCode() */

    /// Returns the hash code of this placed object.
    /// @spec.requires nothing.
    /// @spec.effects Returns the same hash code for two `PlacedObject` objects that are equal according to `equals()`.
    /// @return the hash code of this placed object.
    @Override
    public int hashCode(){
        return Objects.hash(type, content);
    }
}