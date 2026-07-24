package client;

/** Room selection object for decorator overlays in Lab5_Nooshin app runtime. */
public class PatternRoomSegment {

    private final String roomId;
    private final String roomName;

    public PatternRoomSegment(String roomId, String roomName) {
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
