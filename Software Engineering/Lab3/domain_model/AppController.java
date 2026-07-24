/**
 * «control» AppController
 *
 * Responsibility (D — Doing):
 *   Coordinate all UC flows in the cluster. Delegate command sending to
 *   CommandSender (UC-04 step 2, UC-05 step 2, UC-06 step 2, UC-07 step 2,
 *   UC-09 step 4, UC-10 step 4). Handle success/failure callbacks from
 *   CommandSender. Trigger MapRenderer after each status update (UC-08 steps
 *   2–5). Trigger NotificationHandler on significant state changes (UC-14
 *   step 2, UC-07 extension 3a). Create CleaningRegion from user-drawn
 *   coordinates (UC-10 step 3).
 *
 * Related FRs:  FR-04, FR-05, FR-06, FR-07, FR-10, FR-11, FR-14, FR-17
 * Related NFRs: NFR-02, NFR-07, NFR-08
 *
 * Associations:
 *   notified by    CommandInput
 *   delegates to   CommandSender
 *   receives from  StatusReceiver
 *   delegates to   MapRenderer
 *   displays via   MapScreen
 *   triggers       NotificationHandler
 *   creates        CleaningRegion (UC-10)
 */
public class AppController {

    /** Currently known robot operating mode — e.g. AUTO_MODE, PAUSED, RETURNING, DOCKED.
     *  UC-04 postconditions, FR-14. */
    private String currentMode;

    /** Reference to CommandInput — receives user tap/gesture events from the boundary.
     *  UC-04/05/06/07/09/10 step 1. */
    private CommandInput commandInput;

    /** Reference to CommandSender — delegates all outgoing cloud commands.
     *  UC-04/05/06/07/09/10 step 2. */
    private CommandSender commandSender;

    /** Most recently created CleaningRegion from user-drawn boundary.
     *  UC-10 step 3, FR-11. */
    private CleaningRegion cleaningRegion;

    /** Currently selected RoomSegment chosen by user tap — passed to CommandSender for room mode.
     *  FR-10; UC-09 steps 2–4. */
    private RoomSegment selectedRoomSegment;

    /** Reference to StatusReceiver — receives notification after each status update.
     *  UC-08 step 2, UC-13 step 5. */
    private StatusReceiver statusReceiver;

    /** Reference to MapRenderer — delegates map and voice status rendering.
     *  UC-08 steps 2–5, UC-13 step 6. */
    private MapRenderer mapRenderer;

    /** Reference to MapScreen — instructs display of map, status text, errors.
     *  UC-04 step 6, UC-08 step 6, UC-13 step 7. */
    private MapScreen mapScreen;

    /** Reference to NotificationHandler — triggers push notifications.
     *  UC-14 step 2, FR-17. */
    private NotificationHandler notificationHandler;

}
