package pdl.backend.models;

public class SimilarImage {
   
    private long id;
    private String name;
    private double distance;

    public SimilarImage(long id, String name, double distance) {
        this.id = id;
        this.name = name;
        this.distance = distance;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getDistance() {
        return distance;
    }
}
