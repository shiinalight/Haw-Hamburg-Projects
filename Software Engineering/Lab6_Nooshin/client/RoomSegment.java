package client;

/**
 * App-side room segment used by room-mode decoration.
 */
public class RoomSegment {

    private final String roomId;
    private final String roomName;

    public RoomSegment(String roomId, String roomName) {
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }
}
