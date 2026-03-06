package ch.usi.inf.bsc.sa4.blockhop.model;

public class Level {

    private Long id;
    private String name;
    private WorldLayer worldLayer;
    private ObjectLayer objectLayer;
    private ClearCondition clearCondition;



//allora inanzittutto costruisco il costruttore
public Level(Long id, String name, WorldLayer worldLayer, ObjectLayer objectLayer, ClearCondition clearCondition) {
        setId(id);
        setName(name);
        setWorldLayer(worldLayer);
        setObjectLayer(objectLayer);
        setClearCondition(clearCondition);
    }
//get methods
    public Long getId() { 
        return id; }

    public String getName() { 
        return name; }

    public WorldLayer getWorldLayer() { 
        return worldLayer; }

    public ObjectLayer getObjectLayer() { 
        return objectLayer; }

    public ClearCondition getClearCondition() { 
        return clearCondition; }

    public void setId(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Id must be a positive number.");
        this.id = id;
    }
    //set methods

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name;
    }

    public void setWorldLayer(WorldLayer worldLayer) {
        if (worldLayer == null) throw new IllegalArgumentException("WorldLayer cannot be null.");
        this.worldLayer = worldLayer;
    }

    public void setObjectLayer(ObjectLayer objectLayer) {
        if (objectLayer == null) throw new IllegalArgumentException("ObjectLayer cannot be null.");
        this.objectLayer = objectLayer;
    }

    public void setClearCondition(ClearCondition clearCondition) {
        if (clearCondition == null) throw new IllegalArgumentException("ClearCondition cannot be null.");
        this.clearCondition = clearCondition;
    }

}