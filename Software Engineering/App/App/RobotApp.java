// File: App/App/RobotApp.java
// Horizontal Prototype — Robot App (Team A)
// Covers Lab 2 Task 9: app-side prototype for all Team A use cases.

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class RobotApp {

    enum RobotMode {
        OFFLINE, DOCKED, AUTO_MODE, PAUSED, RETURNING_HOME, ROOM_MODE, REGION_MODE
    }

    static boolean registered = false;
    static boolean loggedIn = false;
    static boolean robotDiscovered = false;
    static boolean cloudAvailable = true;
    static boolean robotReachable = true;

    static String email = "";
    static RobotMode robotMode = RobotMode.OFFLINE;
    static int battery = 84;

    static List<String> rooms = new ArrayList<>(Arrays.asList(
            "Living Room", "Kitchen", "Hallway"
    ));

    static List<String> customRegions = new ArrayList<>();
    static List<String> scheduledJobs = new ArrayList<>();
    static List<String> jobHistory = new ArrayList<>();
    static List<String> notifications = new ArrayList<>();

    // UC-13: App only displays this. Robot firmware owns voice processing.
    static String lastVoiceCommand = "none";
    static String lastVoiceTime = "-";

    static final DateTimeFormatter FMT
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printWelcome();

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" ->
                    registerWithCloud();          // UC-01
                case "2" ->
                    loginToApp();                 // UC-02
                case "3" ->
                    discoverRobot();              // UC-03
                case "4" ->
                    startAutoMode();              // UC-04
                case "5" ->
                    pauseOperation();             // UC-05
                case "6" ->
                    resumeOperation();            // UC-06
                case "7" ->
                    returnToHome();               // UC-07
                case "8" ->
                    viewLiveMap();                // UC-08
                case "9" ->
                    startRoomMode();              // UC-09
                case "10" ->
                    defineCleaningRegion();      // UC-10
                case "11" ->
                    scheduleJob();               // UC-11
                case "12" ->
                    viewJobHistory();            // UC-12
                case "13" ->
                    viewVoiceCommandStatus();    // UC-13
                case "14" ->
                    viewNotifications();         // UC-14
                case "15" ->
                    simulateRobotStatusUpdate();
                case "16" ->
                    toggleCloud();
                case "17" ->
                    toggleRobotConnection();
                case "0" ->
                    running = false;
                default ->
                    System.out.println("Unknown option.");
            }
        }

        System.out.println("Robot App prototype closed.");
    }

    static void printWelcome() {
        System.out.println("======================================");
        System.out.println(" Robot App Horizontal Prototype");
        System.out.println(" Team A — Lab 2 Requirements Engineering");
        System.out.println("======================================");
        System.out.println("This prototype simulates the app side only.");
        System.out.println("Robot firmware behavior is treated as an external service.");
    }

    static void printMenu() {
        System.out.println("\n------------- MENU -------------");
        System.out.println("1.  Register with cloud              [UC-01]");
        System.out.println("2.  Login to app                     [UC-02]");
        System.out.println("3.  Discover robot on local WIFI      [UC-03]");
        System.out.println("4.  Start auto mode                  [UC-04]");
        System.out.println("5.  Pause operation                  [UC-05]");
        System.out.println("6.  Resume operation                 [UC-06]");
        System.out.println("7.  Return robot home                [UC-07]");
        System.out.println("8.  View live map                    [UC-08]");
        System.out.println("9.  Start room mode                  [UC-09]");
        System.out.println("10. Define cleaning region           [UC-10]");
        System.out.println("11. Schedule job                     [UC-11]");
        System.out.println("12. View job history                 [UC-12]");
        System.out.println("13. View voice command status        [UC-13]");
        System.out.println("14. View notifications               [UC-14]");
        System.out.println("15. Simulate robot status update");
        System.out.println("16. Toggle cloud availability");
        System.out.println("17. Toggle robot connection");
        System.out.println("0.  Exit");
        System.out.println("--------------------------------");
        System.out.println("Cloud: " + (cloudAvailable ? "available" : "unavailable")
                + " | Robot: " + (robotReachable ? "reachable" : "unreachable")
                + " | Mode: " + robotMode);
    }

    /*
     * UC-01: RegisterWithCloud
     * The user creates an account in the app's cloud using email and password
     * so the app can authenticate and later link robots to the user's account.
     */
    static void registerWithCloud() {
        System.out.println("\n[UC-01] RegisterWithCloud");

        if (!cloudAvailable) {
            showError("Cloud unavailable. Registration cannot be completed.");
            return;
        }

        System.out.print("Enter email: ");
        email = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        scanner.nextLine();

        registered = true;
        System.out.println("Account registered successfully for: " + email);
    }

    /*
     * UC-02: LoginToApp
     * The app authenticates a returning user (auto-login/persistent auth)
     * so they can access robot controls without re-entering credentials.
     */
    static void loginToApp() {
        System.out.println("\n[UC-02] LoginToApp");

        if (!registered) {
            showError("No account exists. Please register first.");
            return;
        }

        if (!cloudAvailable) {
            showError("Cloud unavailable. Login failed.");
            return;
        }

        loggedIn = true;
        System.out.println("Login successful.");
        System.out.println("Future app starts can use automated login.");
    }

    /*
     * UC-03: DiscoverRobot
     * The app scans the local WIFI network to find the robot and links it
     * permanently to the user's cloud account so commands and status flow.
     */
    static void discoverRobot() {
        System.out.println("\n[UC-03] DiscoverRobot");

        if (!requireLogin()) {
            return;
        }

        System.out.println("Scanning local WIFI network for available robots...");

        if (!robotReachable) {
            showError("No robot found. Check robot power and WIFI connection.");
            return;
        }

        robotDiscovered = true;
        robotMode = RobotMode.DOCKED;

        System.out.println("Robot found: VacuumBot-001");
        System.out.println("Robot linked permanently to user account: " + email);
    }

    /*
     * UC-04: StartAutoMode
     * The user commands the robot to begin autonomous cleaning and SLAM
     * mapping via the app (app relays the "start auto" command to robot).
     */
    static void startAutoMode() {
        System.out.println("\n[UC-04] StartAutoMode");

        if (!requireRobotReady()) {
            return;
        }
        if (!sendCommandToRobot("start auto")) {
            return;
        }

        robotMode = RobotMode.AUTO_MODE;
        System.out.println("Robot started autonomous cleaning and SLAM mapping.");
        notifications.add(time() + " Auto mode started.");
    }

    /*
     * UC-05: PauseOperation
     * The user suspends the robot's current cleaning session via the app
     * (sends a "pause" command and updates app state accordingly).
     */
    static void pauseOperation() {
        System.out.println("\n[UC-05] PauseOperation");

        if (!requireRobotReady()) {
            return;
        }

        if (robotMode != RobotMode.AUTO_MODE
                && robotMode != RobotMode.ROOM_MODE
                && robotMode != RobotMode.REGION_MODE) {
            showError("Robot is not currently cleaning.");
            return;
        }

        if (!sendCommandToRobot("pause")) {
            return;
        }

        robotMode = RobotMode.PAUSED;
        System.out.println("Robot operation paused.");
    }

    /*
     * UC-06: ResumeOperation
     * The user resumes a previously paused cleaning session via the app
     * (sends a "resume" command to the robot through the cloud).
     */
    static void resumeOperation() {
        System.out.println("\n[UC-06] ResumeOperation");

        if (!requireRobotReady()) {
            return;
        }

        if (robotMode != RobotMode.PAUSED) {
            showError("Robot is not paused.");
            return;
        }

        if (!sendCommandToRobot("resume")) {
            return;
        }

        robotMode = RobotMode.AUTO_MODE;
        System.out.println("Robot operation resumed.");
    }

    /*
     * UC-07: ReturnToHome
     * The user commands the robot to navigate back to its charging dock
     * (app issues a "return home" command and records job completion).
     */
    static void returnToHome() {
        System.out.println("\n[UC-07] ReturnToHome");

        if (!requireRobotReady()) {
            return;
        }
        if (!sendCommandToRobot("return home")) {
            return;
        }

        robotMode = RobotMode.RETURNING_HOME;
        System.out.println("Robot is returning to charging dock.");

        String entry = time() + " | Job finished | Battery: " + battery + "% | Mode before docking";
        jobHistory.add(entry);
        notifications.add(time() + " Robot returned home. Job history updated.");
    }

    /*
     * UC-08: ViewLiveMap
     * The user views the live SLAM map, robot position, battery and
     * auto-generated room segments; the app displays status updates.
     */
    static void viewLiveMap() {
        System.out.println("\n[UC-08] ViewLiveMap");

        if (!requireRobotReady()) {
            return;
        }

        System.out.println("------------- LIVE MAP -------------");
        System.out.println("Robot position: x=3.4, y=1.8");
        System.out.println("Current mode: " + robotMode);
        System.out.println("Battery: " + battery + "%");
        System.out.println("Auto-generated rooms:");
        for (String room : rooms) {
            System.out.println("- " + room);
        }

        if (!customRegions.isEmpty()) {
            System.out.println("Custom regions:");
            for (String region : customRegions) {
                System.out.println("- " + region);
            }
        }

        System.out.println("Last embedded voice command: "
                + lastVoiceCommand + " at " + lastVoiceTime);
        System.out.println("------------------------------------");
    }

    /*
     * UC-09: StartRoomMode
     * The user selects an auto-generated room segment so the robot
     * cleans only that specific room (app sends room-targeted command).
     */
    static void startRoomMode() {
        System.out.println("\n[UC-09] StartRoomMode");

        if (!requireRobotReady()) {
            return;
        }

        System.out.println("Available rooms:");
        for (int i = 0; i < rooms.size(); i++) {
            System.out.println((i + 1) + ". " + rooms.get(i));
        }

        System.out.print("Choose room number: ");
        int index = readNumber();

        if (index < 1 || index > rooms.size()) {
            showError("Invalid room selection.");
            return;
        }

        String selectedRoom = rooms.get(index - 1);

        if (!sendCommandToRobot("clean room: " + selectedRoom)) {
            return;
        }

        robotMode = RobotMode.ROOM_MODE;
        System.out.println("Room mode started for: " + selectedRoom);
    }

    /*
     * UC-10: DefineCleaningRegion
     * The user defines a custom region on the map (a named cleaning zone)
     * which the app stores and can later target for cleaning jobs.
     */
    static void defineCleaningRegion() {
        System.out.println("\n[UC-10] DefineCleaningRegion");

        if (!requireRobotReady()) {
            return;
        }

        System.out.print("Describe custom region: ");
        String region = scanner.nextLine().trim();

        if (region.isEmpty()) {
            showError("Region description cannot be empty.");
            return;
        }

        customRegions.add(region);
        System.out.println("Custom cleaning region saved: " + region);
    }

    /*
     * UC-11: ScheduleJob
     * The user schedules a future cleaning by selecting a room or region
     * and a date/time; the app records the scheduled job for later execution.
     */
    static void scheduleJob() {
        System.out.println("\n[UC-11] ScheduleJob");

        if (!requireRobotReady()) {
            return;
        }

        System.out.print("Enter room or region: ");
        String target = scanner.nextLine().trim();

        System.out.print("Enter date/time: ");
        String dateTime = scanner.nextLine().trim();

        String job = "Target: " + target + " | Time: " + dateTime;
        scheduledJobs.add(job);

        System.out.println("Scheduled job created: " + job);
    }

    /*
     * UC-12: ViewJobHistory
     * The user browses completed and scheduled cleaning jobs including
     * timestamps, area and remarks; requires user login to view history.
     */
    static void viewJobHistory() {
        System.out.println("\n[UC-12] ViewJobHistory");

        if (!requireLogin()) {
            return;
        }

        System.out.println("------------- JOB HISTORY -------------");

        if (jobHistory.isEmpty()) {
            System.out.println("No completed jobs yet.");
        } else {
            for (String job : jobHistory) {
                System.out.println("- " + job);
            }
        }

        if (!scheduledJobs.isEmpty()) {
            System.out.println("\nScheduled jobs:");
            for (String job : scheduledJobs) {
                System.out.println("- " + job);
            }
        }

        System.out.println("---------------------------------------");
    }

    /*
     * UC-13: ViewVoiceCommandStatus
     * The app passively displays the last embedded voice command executed
     * by the robot (voice processing happens on-robot; app only shows status).
     */
    static void viewVoiceCommandStatus() {
        System.out.println("\n[UC-13] ViewVoiceCommandStatus");

        if (!requireRobotReady()) {
            return;
        }

        System.out.println("Last voice command executed by robot:");
        System.out.println("Command: " + lastVoiceCommand);
        System.out.println("Time: " + lastVoiceTime);
        System.out.println("Important: The app does NOT process voice.");
        System.out.println("The robot firmware processes voice locally and sends status to the app.");
    }

    /*
     * UC-14: ReceiveNotification
     * The app receives and displays push notifications (job completed,
     * errors, etc.) sent by the cloud or generated from robot status updates.
     */
    static void viewNotifications() {
        System.out.println("\n[UC-14] ReceiveNotification");

        if (notifications.isEmpty()) {
            System.out.println("No notifications.");
            return;
        }

        for (String notification : notifications) {
            System.out.println("- " + notification);
        }

        notifications.clear();
        System.out.println("Notifications marked as read.");
    }

    static void simulateRobotStatusUpdate() {
        System.out.println("\n[Simulation] Robot status update received.");

        if (!requireRobotReady()) {
            return;
        }

        battery = Math.max(5, battery - 3);

        System.out.print("Enter simulated last voice command from robot: ");
        String command = scanner.nextLine().trim();

        if (!command.isEmpty()) {
            lastVoiceCommand = command;
            lastVoiceTime = time();
        }

        if (!rooms.contains("Bedroom")) {
            rooms.add("Bedroom");
            System.out.println("New room segment detected from SLAM map: Bedroom");
        }

        System.out.println("Status update processed by app.");
    }

    static void toggleCloud() {
        cloudAvailable = !cloudAvailable;
        System.out.println("Cloud is now: " + (cloudAvailable ? "available" : "unavailable"));
    }

    static void toggleRobotConnection() {
        robotReachable = !robotReachable;
        System.out.println("Robot is now: " + (robotReachable ? "reachable" : "unreachable"));
    }

    static boolean requireLogin() {
        if (!loggedIn) {
            showError("User must be logged in first.");
            return false;
        }
        return true;
    }

    static boolean requireRobotReady() {
        if (!requireLogin()) {
            return false;
        }

        if (!robotDiscovered) {
            showError("No robot linked. Please discover robot first.");
            return false;
        }

        return true;
    }

    static boolean sendCommandToRobot(String command) {
        if (!cloudAvailable) {
            showError("Cloud unavailable. Command not sent.");
            return false;
        }

        if (!robotReachable) {
            showError("Robot unreachable. Check WIFI connection.");
            notifications.add(time() + " Error: robot unreachable.");
            return false;
        }

        System.out.println("Sending command to robot via cloud: " + command);
        System.out.println("Command delivered successfully.");
        return true;
    }

    static void showError(String message) {
        System.out.println("ERROR: " + message);
    }

    static int readNumber() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static String time() {
        return LocalDateTime.now().format(FMT);
    }
}
