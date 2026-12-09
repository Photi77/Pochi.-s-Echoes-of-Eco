package net.pochi.pochimod.geo.shape;

/**
 * Transform faults in one world (docs/landforms/plates.md).
 *
 * @param offset how far the two sides have moved past each other, at most (blocks)
 * @param depth  depth of the valley along the fault
 * @param width  half width of that valley
 */
public record FaultSettings(double offset, double depth, double width) {
    public static FaultSettings defaults() { return new FaultSettings(300, 22, 12); }
}
