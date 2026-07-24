package client;

/** Region selection object for decorator overlays in Lab5_Nooshin app runtime. */
public class PatternCleaningRegion {

    private final double[] boundary;
    private final String regionName;

    public PatternCleaningRegion(double[] boundary, String regionName) {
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
