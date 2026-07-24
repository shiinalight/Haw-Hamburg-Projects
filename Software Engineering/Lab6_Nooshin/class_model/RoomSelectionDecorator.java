package class_model;

/**
 * «control» RoomSelectionDecorator — Concrete Decorator
 *
 * Decorator Pattern (Group 2) — Lab 4.
 *
 * Adds a room highlight layer on top of the wrapped map layer.
 * Applied when the user selects a room for room mode cleaning (UC-09).
 *
 * The user can select multiple rooms — each selection adds another
 * RoomSelectionDecorator on top of the previous layer, stacking
 * room highlights without modifying the base map.
 *
 * Equivalent to Mocha in the Starbuzz example.
 *
 * Related FRs: FR-09, FR-10
 * Related UC: UC-09 StartRoomMode
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class RoomSelectionDecorator extends MapLayerDecorator {

    /** The selected room segment to highlight. FR-09. */
    private RoomSegment selectedRoom;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * Wrap the given layer and add a room highlight.
     * UC-09 step 3: user selects room → decorator applied.
     *
     * @param layer the layer to decorate (base map or another decorator)
     * @param room  the room segment to highlight
     */
    public RoomSelectionDecorator(IMapLayer layer, RoomSegment room) {
        super(layer);
        this.selectedRoom = room;
    }

    // ── IMapLayer implementation ───────────────────────────────────────────

    /**
     * Render wrapped layer first, then add room highlight on top.
     * UC-09 step 4: app highlights selected room on map.
     */
    @Override
    public String render() {
        String baseRender = wrappedLayer.render();
        String roomLayer = " + ROOM_HIGHLIGHT["
            + selectedRoom.getRoomName() + "]";
        System.out.println("[RoomSelectionDecorator] Adding room: "
            + selectedRoom.getRoomName());
        return baseRender + roomLayer;
    }

    @Override
    public String getDescription() {
        return wrappedLayer.getDescription()
            + " + Room(" + selectedRoom.getRoomName() + ")";
    }
}
