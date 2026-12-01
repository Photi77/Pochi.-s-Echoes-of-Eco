package net.pochi.pochimod.geo.river;

/**
 * River tunables. 1 block = 1 m.
 *
 * Width grows with a power of the catchment area (hydraulic geometry), from minWidth where a river
 * starts to maxWidth downstream. The gradient falls from
 * gradientUp at the source to gradientDown where the width reaches its maximum, following a
 * power law of area (Flint's law), which gives the concave long profile of real rivers.
 */
public record RiverSettings(
        int cellSize,          // routing grid spacing in blocks
        int tileCells,         // cells per tile side (tile = cellSize * tileCells blocks)
        int marginCells,       // extra cells computed around a tile so lakes near its edge resolve
                               // (see marginCells(); 256 cells = 8192 blocks for plateSize 6400)
        double riverStartKm2,  // catchment area where a spring in the hills or mountains begins a river
        double springHeight,   // how far above the sea such a spring must lie
        double lowlandStartKm2,// catchment area where a river may begin on low ground
        double minWidth,       // width at the river start (blocks)
        double maxWidth,       // maximum width (blocks)
        double widthExponent,  // width ~ area ^ widthExponent
        double widthGrowth,    // a river widens at most this much per routing cell (no sudden wide rivers)
        double gradientUp,     // water-surface gradient at the start (drop per block)
        double gradientDown,   // gradient where the width is at its maximum
        double widthDepthRatio,// channel width / depth
        double valleyReach,    // farthest distance a valley wall is carved from the channel
        // --- step 3: erosion of the land between rivers ---
        double valleyStartKm2, // catchment where a dry valley (no water) starts to be carved
        double gradientMax,    // steepest valley floor (tiny catchments high in the mountains)
        double hillslope,      // slope of valley sides away from rivers (0.7 = 35 deg, angle of repose)
        double valleyIncision, // how deep a dry valley may cut below the original ground
        double breach,         // lowland: a rim up to this high is cut through; behind a higher one a lake remains
        double breachRise,     // how much more is cut per block of height (mountain streams cut gorges)
        double meander,        // meander strength for gentle rivers (0 = off)
        boolean cutLoops       // end a drainage loop at its lowest cell (false only for worlds made before this existed)
) {
    public static RiverSettings defaults() {
        return new RiverSettings(32, 128, marginCells(6400), 0.15, 70, 3.0, 3, 64, 0.6, 1.0,
                1.0 / 20, 1.0 / 500, 10, 256, 0.02, 1.0 / 4, 0.7, 40, 10, 0.25, 1.0, true);
    }

    /** Margin that tiles need so that neighbouring tiles agree on the drainage (1.28 x plateSize). */
    public static int marginCells(double plateSize) { return (int) Math.ceil(plateSize * 1.28 / 32); }

    public double valleyStartCells() { return valleyStartKm2 * 1e6 / ((double) cellSize * cellSize); }

    public double lowlandStartCells() { return lowlandStartKm2 * 1e6 / ((double) cellSize * cellSize); }

    public double startCells() { return riverStartKm2 * 1e6 / ((double) cellSize * cellSize); }

    /** Area ratio (to the start area) at which width and gradient reach their downstream limits. */
    public double fullRatio() { return Math.pow(maxWidth / minWidth, 1 / widthExponent); }

    public double width(double areaCells) {
        double r = Math.max(1, areaCells / startCells());
        return Math.min(maxWidth, minWidth * Math.pow(r, widthExponent));
    }

    /**
     * Floor gradient for a catchment. Above the river start it runs gradientUp -> gradientDown;
     * below it (dry valleys, gullies) the same power law continues upward to gradientMax,
     * so valley heads climb steeply into the mountains.
     */
    public double gradient(double areaCells) {
        double r = Math.max(1e-3, areaCells / startCells());
        double theta = Math.log(gradientUp / gradientDown) / Math.log(fullRatio());
        return Math.max(gradientDown, Math.min(gradientMax, gradientUp * Math.pow(r, -theta)));
    }

    /** 0 = gentle lowland river, 1 = steep mountain stream (log scale between the two limits). */
    public double steepness(double gradient) {
        double t = (Math.log(gradient) - Math.log(gradientDown)) / (Math.log(gradientUp) - Math.log(gradientDown));
        return Math.max(0, Math.min(1, t));
    }

    public double depth(double width) { return Math.max(1, width / widthDepthRatio); }

    /** How high a rim the water cuts through, at a height above the sea. */
    public double breach(double height) { return breach + breachRise * Math.max(0, height - 50); }

    /** How far below the (already breached) ground a river runs at most. Larger rivers cut deeper. */
    public double riverIncision(double width) { return 8 + 0.5 * width; }
}
