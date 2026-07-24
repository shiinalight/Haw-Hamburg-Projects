package class_model;

/**
 * 
 * «interface» IMapLayer — Decorator Pattern Component
 *
 * Decorator Pattern (Group 2) — Lab 4.
 *
 * The component interface for the map rendering decorator chain.
 * Both the base map and all decorators implement this interface,
 * so they can be stacked in any order.
 *
 * Following the Starbuzz IBeverage example from lecture:
 *   IBeverage → IMapLayer
 *   Espresso  → BaseMapLayer
 *   Mocha     → RoomSelectionDecorator
 *   Whip      → RegionDecorator
 *
 * Varying aspect: what additional layers appear on the map may change —
 * room highlights, region boundaries, floor property indicators can all
 * be independently added or removed without changing BaseMapLayer.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public interface IMapLayer {

    /**
     * Render this map layer and return the result string.
     * Each decorator adds its own rendering on top of the wrapped layer.
     */
    String render();

    /**
     * Returns description of all layers in the decoration chain.
     * Useful for debugging and display.
     */
    String getDescription();
}
