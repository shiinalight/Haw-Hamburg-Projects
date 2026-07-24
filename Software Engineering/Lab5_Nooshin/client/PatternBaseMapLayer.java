package client;

import common.RobotStatusDTO;

/** Base map layer built from distributed RobotStatusDTO snapshots. */
public class PatternBaseMapLayer implements PatternMapLayer {

    private final RobotStatusDTO status;

    public PatternBaseMapLayer(RobotStatusDTO status) {
        this.status = status;
    }

    @Override
    public String render() {
        if (status == null) {
            return "BASE_MAP[status=unknown]";
        }
        return "BASE_MAP[mode=" + status.mode
                + ", battery=" + status.batteryLevel + "%"
                + ", pos=(" + status.positionX + "," + status.positionY + ")]";
    }

    @Override
    public String getDescription() {
        return "PatternBaseMapLayer";
    }
}
