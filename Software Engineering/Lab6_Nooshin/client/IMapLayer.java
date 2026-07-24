package client;

/**
 * Decorator component for app-side map rendering.
 */
public interface IMapLayer {

    String render();

    String getDescription();
}
