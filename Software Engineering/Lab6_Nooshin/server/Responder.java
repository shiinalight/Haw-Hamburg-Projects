package server;

import common.IRobotStatusObservable;
import common.MessageKeys;
import serobjs.RobotStatusDTO;
import serobjs.RobotStatusDTO.RobotMode;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.DeliveryMode;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageConsumer;
import javax.jms.MessageListener;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.Queue;
import javax.jms.Session;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Robot-side JMS responder. Receives requests and pushes status updates.
 */
public class Responder implements IRobotStatusObservable {

    private static final String DEFAULT_BROKER_URL = "tcp://localhost:61616";
    private static final String ROBOT_QUEUE = "RobotQueue";

    private final List<String> callbackQueues = new ArrayList<>();

    private RobotMode mode = RobotMode.DOCKED;
    private int batteryLevel = 100;
    private double positionX = 0.0;
    private double positionY = 0.0;
    private String activeError = null;
    private String lastVoiceCommand = "none";
    private String lastVoiceTimestamp = "-";

    private Connection connection;
    private Session session;

    private static String resolveBrokerUrl() {
        String brokerUrl = System.getenv("ACTIVEMQ_BROKER_URL");
        if (brokerUrl == null || brokerUrl.isBlank()) {
            return DEFAULT_BROKER_URL;
        }
        return brokerUrl;
    }

    public void start() throws JMSException {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(resolveBrokerUrl());
        factory.setTrustedPackages(Arrays.asList("serobjs", "common"));

        connection = factory.createConnection();
        connection.start();
        session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        Queue queue = session.createQueue(ROBOT_QUEUE);

        registerConsumer(queue, MessageKeys.EXECUTE_COMMAND, msg -> {
            try {
                String command = msg.getStringProperty("command");
                executeCommand(command);
            } catch (JMSException e) {
                System.err.println("[Responder] EXECUTE_COMMAND failed: " + e.getMessage());
            }
        });

        registerConsumer(queue, MessageKeys.GET_STATUS, msg -> {
            try {
                String replyQueue = msg.getStringProperty("replyQueue");
                String correlationId = msg.getJMSCorrelationID();
                sendToQueue(replyQueue, MessageKeys.STATUS_UPDATE, getStatus(), correlationId);
            } catch (JMSException e) {
                System.err.println("[Responder] GET_STATUS failed: " + e.getMessage());
            }
        });

        registerConsumer(queue, MessageKeys.ADD_OBSERVER, msg -> {
            try {
                addObserver(msg.getStringProperty("callbackQueue"));
            } catch (JMSException e) {
                System.err.println("[Responder] ADD_OBSERVER failed: " + e.getMessage());
            }
        });

        registerConsumer(queue, MessageKeys.REMOVE_OBSERVER, msg -> {
            try {
                removeObserver(msg.getStringProperty("callbackQueue"));
            } catch (JMSException e) {
                System.err.println("[Responder] REMOVE_OBSERVER failed: " + e.getMessage());
            }
        });

        System.out.println("[Responder] Listening on queue: " + ROBOT_QUEUE);

        new Thread(() -> {
            try {
                Thread.sleep(8000);
                onVoiceCommandExecuted("start cleaning");
            } catch (InterruptedException ignored) {
            }
        }).start();
    }

    private void registerConsumer(Queue queue, MessageKeys key, MessageListener listener) throws JMSException {
        String selector = "method = '" + key.name() + "'";
        MessageConsumer consumer = session.createConsumer(queue, selector);
        consumer.setMessageListener(listener);
    }

    @Override
    public synchronized void executeCommand(String commandType) {
        String command = commandType == null ? "" : commandType.trim().toLowerCase();
        String notification = "";

        switch (command) {
            case "start":
            case "start_auto":
                if (batteryLevel <= 10) {
                    activeError = "Battery too low to start";
                    mode = RobotMode.ERROR;
                } else {
                    mode = RobotMode.AUTO_MODE;
                    activeError = null;
                    batteryLevel = Math.max(0, batteryLevel - 1);
                    positionX += 0.5;
                    positionY += 0.3;
                }
                break;
            case "pause":
                mode = RobotMode.PAUSED;
                activeError = null;
                break;
            case "resume":
                mode = RobotMode.AUTO_MODE;
                activeError = null;
                batteryLevel = Math.max(0, batteryLevel - 1);
                positionX += 0.2;
                break;
            case "home":
            case "return_home":
                mode = RobotMode.RETURNING;
                notification = "Robot returning to dock...";
                notifyObservers(notification);
                mode = RobotMode.DOCKED;
                positionX = 0.0;
                positionY = 0.0;
                activeError = null;
                notification = "UC-14: Cleaning complete - robot docked.";
                break;
            default:
                return;
        }

        notifyObservers(notification);
    }

    @Override
    public synchronized RobotStatusDTO getStatus() {
        return toDTO("");
    }

    @Override
    public synchronized void addObserver(String callbackQueueName) {
        if (callbackQueueName == null || callbackQueueName.isBlank()) {
            return;
        }
        if (!callbackQueues.contains(callbackQueueName)) {
            callbackQueues.add(callbackQueueName);
            System.out.println("[Responder] Observer added: " + callbackQueueName);
        }
    }

    @Override
    public synchronized void removeObserver(String callbackQueueName) {
        callbackQueues.remove(callbackQueueName);
        System.out.println("[Responder] Observer removed: " + callbackQueueName);
    }

    public synchronized void onVoiceCommandExecuted(String command) {
        lastVoiceCommand = command;
        lastVoiceTimestamp = java.time.LocalTime.now().withNano(0).toString();
        notifyObservers("UC-13: On-board voice command recognized.");
    }

    private synchronized void notifyObservers(String notification) {
        RobotStatusDTO dto = toDTO(notification);
        for (String callbackQueue : new ArrayList<>(callbackQueues)) {
            sendToQueue(callbackQueue, MessageKeys.STATUS_UPDATE, dto, null);
        }
    }

    private void sendToQueue(String queueName, MessageKeys key, RobotStatusDTO dto, String correlationId) {
        if (queueName == null || queueName.isBlank()) {
            return;
        }
        try {
            Queue queue = session.createQueue(queueName);
            MessageProducer producer = session.createProducer(queue);
            producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
            ObjectMessage message = session.createObjectMessage(dto);
            message.setStringProperty("method", key.name());
            if (correlationId != null && !correlationId.isBlank()) {
                message.setJMSCorrelationID(correlationId);
            }
            producer.send(message);
            producer.close();
        } catch (JMSException e) {
            System.err.println("[Responder] Failed sending to " + queueName + ": " + e.getMessage());
        }
    }

    private RobotStatusDTO toDTO(String notification) {
        return new RobotStatusDTO(
                mode,
                batteryLevel,
                positionX,
                positionY,
                activeError,
                lastVoiceCommand,
                lastVoiceTimestamp,
                notification
        );
    }

    public static void main(String[] args) {
        Responder responder = new Responder();
        try {
            responder.start();
            System.out.println("[Responder] Press ENTER to shut down.");
            System.in.read();
            responder.connection.close();
        } catch (Exception e) {
            System.err.println("[Responder] Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
