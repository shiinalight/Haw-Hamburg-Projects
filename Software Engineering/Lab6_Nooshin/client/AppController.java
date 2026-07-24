package client;

import serobjs.RobotStatusDTO;

/**
 * Singleton app coordinator preserving the Lab4 pattern role inside Lab6 runtime.
 */
public class AppController {

    private static AppController instance;

    private MapScreenClient mapScreen;
    private NotificationHandlerClient notificationHandler;

    private RobotStatusDTO latestStatus;
    private RoomSegment selectedRoom;
    private CleaningRegion selectedRegion;

    private AppController() {
    }

    public static synchronized AppController getInstance() {
        if (instance == null) {
            instance = new AppController();
        }
        return instance;
    }

    public synchronized void init(MapScreenClient mapScreen, NotificationHandlerClient notificationHandler) {
        this.mapScreen = mapScreen;
        this.notificationHandler = notificationHandler;
    }

    public synchronized void onStatusSnapshot(RobotStatusDTO status) {
        if (status == null) {
            return;
        }
        latestStatus = status;

        // Preserve observer-style app reaction to distributed updates.
        mapScreen.update(status);
        notificationHandler.update(status);

        renderDecoratedMap();
    }

    public synchronized void onRoomModeSelected(String roomId) {
        String safeId = (roomId == null || roomId.isBlank()) ? "r1" : roomId.trim();
        selectedRoom = new RoomSegment(safeId, "Room-" + safeId);
        System.out.println("[AppController] Room selection applied: " + selectedRoom.getRoomName());
        renderDecoratedMap();
    }

    public synchronized void onRegionDefined(double[] coordinates) {
        selectedRegion = new CleaningRegion(coordinates, "Region-1");
        System.out.println("[AppController] Region selection applied: " + selectedRegion.getRegionName());
        renderDecoratedMap();
    }

    public synchronized void clearMapDecorators() {
        selectedRoom = null;
        selectedRegion = null;
        System.out.println("[AppController] Cleared room/region decorators.");
        renderDecoratedMap();
    }

    private void renderDecoratedMap() {
        if (latestStatus == null) {
            System.out.println("[AppController] Waiting for first status snapshot before map rendering.");
            return;
        }

        IMapLayer layer = new BaseMapLayer(latestStatus);
        if (selectedRoom != null) {
            layer = new RoomSelectionDecorator(layer, selectedRoom);
        }
        if (selectedRegion != null) {
            layer = new RegionDecorator(layer, selectedRegion);
        }

        System.out.println("[AppController] Decorated map: " + layer.render());
        System.out.println("[AppController] Map layer chain: " + layer.getDescription());
    }
}
