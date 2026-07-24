package client;

/** Decorator adding room overlay metadata on top of base map layer. */
public class PatternRoomSelectionDecorator extends PatternMapLayerDecorator {

    private final PatternRoomSegment room;

    public PatternRoomSelectionDecorator(PatternMapLayer wrapped, PatternRoomSegment room) {
        super(wrapped);
        this.room = room;
    }

    @Override
    public String render() {
        return wrapped.render() + " + ROOM_HIGHLIGHT[" + room.getRoomName() + "]";
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " -> PatternRoomSelectionDecorator(" + room.getRoomId() + ")";
    }
}
