package client;

import serobjs.RobotStatusDTO;

/**
 * Decorator concrete component: base runtime map layer from robot status.
 */
public class BaseMapLayer implements IMapLayer {

    private final RobotStatusDTO status;

    public BaseMapLayer(RobotStatusDTO status) {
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
        return "BaseMapLayer";
    }
}
