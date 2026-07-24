package client;

import common.IRobotStatusObservable;
import common.MessageKeys;
import serobjs.RobotStatusDTO;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.DeliveryMode;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.TextMessage;
import java.util.Arrays;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * App-side JMS caller proxy; keeps the same logical API as Lab 5.
 */
public class Caller implements IRobotStatusObservable {

    private static final String DEFAULT_BROKER_URL = "tcp://localhost:61616";
    private static final String ROBOT_QUEUE = "RobotQueue";

    private final String callbackQueueName;

    private Connection connection;
    private Session session;
    private MessageProducer robotProducer;
    private MessageConsumer callbackConsumer;

    private final AppController appController;

    private final BlockingQueue<RobotStatusDTO> syncReplies = new ArrayBlockingQueue<>(1);

    private static String resolveBrokerUrl() {
        String brokerUrl = System.getenv("ACTIVEMQ_BROKER_URL");
        if (brokerUrl == null || brokerUrl.isBlank()) {
            return DEFAULT_BROKER_URL;
        }
        return brokerUrl;
    }

    public Caller(MapScreenClient mapScreen, NotificationHandlerClient notificationHandler) throws JMSException {
        this.appController = AppController.getInstance();
        this.appController.init(mapScreen, notificationHandler);
        this.callbackQueueName = "AppCallbackQueue-" + UUID.randomUUID().toString().substring(0, 8);

        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(resolveBrokerUrl());
        factory.setTrustedPackages(Arrays.asList("serobjs", "common"));

        connection = factory.createConnection();
        connection.start();
        session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        Queue robotQueue = session.createQueue(ROBOT_QUEUE);
        Queue callbackQueue = session.createQueue(callbackQueueName);

        robotProducer = session.createProducer(robotQueue);
        robotProducer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);

        callbackConsumer = session.createConsumer(callbackQueue);
        callbackConsumer.setMessageListener(this::onCallbackMessage);
    }

    private void onCallbackMessage(Message message) {
        try {
            if (!(message instanceof ObjectMessage)) {
                return;
            }
            RobotStatusDTO dto = (RobotStatusDTO) ((ObjectMessage) message).getObject();

            String corrId = message.getJMSCorrelationID();
            if (corrId != null && !corrId.isBlank()) {
                syncReplies.offer(dto);
            }

            appController.onStatusSnapshot(dto);
        } catch (JMSException e) {
            System.err.println("[Caller] Callback handling failed: " + e.getMessage());
        }
    }

    @Override
    public void executeCommand(String commandType) {
        try {
            TextMessage message = session.createTextMessage(commandType);
            message.setStringProperty("method", MessageKeys.EXECUTE_COMMAND.name());
            message.setStringProperty("command", commandType);
            robotProducer.send(message);
        } catch (JMSException e) {
            System.err.println("[Caller] executeCommand failed: " + e.getMessage());
        }
    }

    @Override
    public RobotStatusDTO getStatus() {
        try {
            syncReplies.clear();
            String corrId = UUID.randomUUID().toString();
            TextMessage message = session.createTextMessage("getStatus");
            message.setStringProperty("method", MessageKeys.GET_STATUS.name());
            message.setStringProperty("replyQueue", callbackQueueName);
            message.setJMSCorrelationID(corrId);
            robotProducer.send(message);
            return syncReplies.poll(3, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.err.println("[Caller] getStatus failed: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void addObserver(String callbackQueue) {
        try {
            TextMessage message = session.createTextMessage("addObserver");
            message.setStringProperty("method", MessageKeys.ADD_OBSERVER.name());
            message.setStringProperty("callbackQueue", callbackQueue);
            robotProducer.send(message);
        } catch (JMSException e) {
            System.err.println("[Caller] addObserver failed: " + e.getMessage());
        }
    }

    @Override
    public void removeObserver(String callbackQueue) {
        try {
            TextMessage message = session.createTextMessage("removeObserver");
            message.setStringProperty("method", MessageKeys.REMOVE_OBSERVER.name());
            message.setStringProperty("callbackQueue", callbackQueue);
            robotProducer.send(message);
        } catch (JMSException e) {
            System.err.println("[Caller] removeObserver failed: " + e.getMessage());
        }
    }

    public String getCallbackQueueName() {
        return callbackQueueName;
    }

    public AppController getAppController() {
        return appController;
    }

    public void close() throws JMSException {
        connection.close();
    }

    public static void main(String[] args) {
        try {
            MapScreenClient mapScreen = new MapScreenClient();
            NotificationHandlerClient notificationHandler = new NotificationHandlerClient();
            Caller caller = new Caller(mapScreen, notificationHandler);
            CommandInput commandInput = new CommandInput(caller, caller.getAppController());

            caller.addObserver(caller.getCallbackQueueName());

            CommandInput.printHelp();

            Scanner scanner = new Scanner(System.in);
            while (scanner.hasNextLine()) {
                String input = scanner.nextLine();
                if (input == null || input.isBlank()) {
                    continue;
                }

                boolean keepRunning = commandInput.handle(input);
                if (!keepRunning) {
                    caller.removeObserver(caller.getCallbackQueueName());
                    caller.close();
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("[Caller] Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
