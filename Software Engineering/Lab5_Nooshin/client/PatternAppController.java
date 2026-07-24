package client;

import common.RobotStatusDTO;

/**
 * Singleton app coordinator that keeps Lab4 pattern roles active inside
 * Lab5_Nooshin distributed runtime.
 */
public class PatternAppController {

    private static PatternAppController instance;

    private RobotStatusDTO latestStatus;
    private PatternRoomSegment selectedRoom;
    private PatternCleaningRegion selectedRegion;

    private PatternAppController() {
    }

    public static synchronized PatternAppController getInstance() {
        if (instance == null) {
            instance = new PatternAppController();
        }
        return instance;
    }

    public synchronized void onStatusSnapshot(RobotStatusDTO status) {
        if (status == null) {
            return;
        }
        latestStatus = status;
        renderDecoratedMap();
    }

    public synchronized void onRoomModeSelected(String roomId) {
        String safeId = (roomId == null || roomId.isBlank()) ? "r1" : roomId.trim();
        selectedRoom = new PatternRoomSegment(safeId, "Room-" + safeId);
        System.out.println("[PatternAppController] Room selection applied: " + selectedRoom.getRoomName());
        renderDecoratedMap();
    }

    public synchronized void onRegionDefined(double[] coordinates) {
        selectedRegion = new PatternCleaningRegion(coordinates, "Region-1");
        System.out.println("[PatternAppController] Region selection applied: " + selectedRegion.getRegionName());
        renderDecoratedMap();
    }

    public synchronized void clearDecorators() {
        selectedRoom = null;
        selectedRegion = null;
        System.out.println("[PatternAppController] Cleared room/region decorators.");
        renderDecoratedMap();
    }

    private void renderDecoratedMap() {
        if (latestStatus == null) {
            System.out.println("[PatternAppController] Waiting for first status snapshot before map rendering.");
            return;
        }

        PatternMapLayer layer = new PatternBaseMapLayer(latestStatus);
        if (selectedRoom != null) {
            layer = new PatternRoomSelectionDecorator(layer, selectedRoom);
        }
        if (selectedRegion != null) {
            layer = new PatternRegionDecorator(layer, selectedRegion);
        }

        System.out.println("[PatternAppController] Decorated map: " + layer.render());
        System.out.println("[PatternAppController] Map layer chain: " + layer.getDescription());
    }
}
