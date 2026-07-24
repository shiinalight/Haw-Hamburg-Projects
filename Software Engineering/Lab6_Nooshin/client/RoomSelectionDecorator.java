package client;

/**
 * Decorator adding room-highlight metadata on top of base map layer.
 */
public class RoomSelectionDecorator extends MapLayerDecorator {

    private final RoomSegment selectedRoom;

    public RoomSelectionDecorator(IMapLayer wrappedLayer, RoomSegment selectedRoom) {
        super(wrappedLayer);
        this.selectedRoom = selectedRoom;
    }

    @Override
    public String render() {
        return wrappedLayer.render() + " + ROOM_HIGHLIGHT[" + selectedRoom.getRoomName() + "]";
    }

    @Override
    public String getDescription() {
        return wrappedLayer.getDescription() + " -> RoomSelectionDecorator(" + selectedRoom.getRoomId() + ")";
    }
}
