package client;

/**
 * App-side region selection used by region decoration.
 */
public class CleaningRegion {

    private final double[] boundary;
    private final String regionName;

    public CleaningRegion(double[] boundary, String regionName) {
        this.boundary = boundary;
        this.regionName = regionName;
    }

    public double[] getBoundary() {
        return boundary;
    }

    public String getRegionName() {
        return regionName;
    }
}
