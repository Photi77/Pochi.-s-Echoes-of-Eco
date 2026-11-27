package pochimod.geo.river;

/**
 * River tunables. 1 block = 1 m.
 *
 * Width grows with the square root of catchment area (hydraulic geometry: width ~ discharge^0.5),
 * from minWidth where a river starts to maxWidth at 64x that area. The gradient falls from
 * gradientUp at the source to gradientDown where the width reaches its maximum, following a
 * power law of area (Flint's law), which gives the concave long profile of real rivers.
 */
public record RiverSettings(
        int cellSize,          // routing grid spacing in blocks
        int tileCells,         // cells per tile side (tile = cellSize * tileCells blocks)
        int marginCells,       // extra cells computed around a tile so lakes near its edge resolve
        double riverStartKm2,  // catchment area where a river begins
        double minWidth,       // width at the river start (blocks)
        double maxWidth,       // maximum width (blocks)
        double gradientUp,     // water-surface gradient at the start (drop per block)
        double gradientDown,   // gradient where the width is at its maximum
        double widthDepthRatio,// channel width / depth
        double valleyReach     // farthest distance a valley wall is carved from the channel
) {
    public static RiverSettings defaults() {
        return new RiverSettings(32, 128, 96, 0.5, 5, 40, 1.0 / 30, 1.0 / 500, 10, 256);
    }

    public double startCells() { return riverStartKm2 * 1e6 / ((double) cellSize * cellSize); }

    /** Area ratio (to the start area) at which width and gradient reach their downstream limits. */
    public double fullRatio() { return (maxWidth / minWidth) * (maxWidth / minWidth); }

    public double width(double areaCells) {
        double r = Math.max(1, areaCells / startCells());
        return Math.min(maxWidth, minWidth * Math.sqrt(r));
    }

    public double gradient(double areaCells) {
        double r = Math.max(1, areaCells / startCells());
        double theta = Math.log(gradientUp / gradientDown) / Math.log(fullRatio());
        return Math.max(gradientDown, Math.min(gradientUp, gradientUp * Math.pow(r, -theta)));
    }

    /** 0 = gentle lowland river, 1 = steep mountain stream (log scale between the two limits). */
    public double steepness(double gradient) {
        double t = (Math.log(gradient) - Math.log(gradientDown)) / (Math.log(gradientUp) - Math.log(gradientDown));
        return Math.max(0, Math.min(1, t));
    }

    public double depth(double width) { return Math.max(1, width / widthDepthRatio); }

    /**
     * How far below the original ground a river may cut before its surface is forced up.
     * Big rivers cut deep gorges through ranges (like real antecedent rivers); small streams
     * cannot, so they step down the mountainside as rapids, and basins they cannot drain become lakes.
     */
    public double maxIncision(double width) { return 6 + 3.0 * width; }
}
