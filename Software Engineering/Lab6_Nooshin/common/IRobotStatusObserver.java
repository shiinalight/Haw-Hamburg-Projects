package common;

import serobjs.RobotStatusDTO;

/**
 * Robot-to-App callback contract for JMS-based distribution.
 */
public interface IRobotStatusObserver {

    void update(RobotStatusDTO snapshot);
}
