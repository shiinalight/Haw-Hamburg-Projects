package common;

import serobjs.RobotStatusDTO;

/**
 * App-to-Robot contract for JMS-based distribution.
 */
public interface IRobotStatusObservable {

    void executeCommand(String commandType);

    RobotStatusDTO getStatus();

    void addObserver(String callbackQueueName);

    void removeObserver(String callbackQueueName);
}
