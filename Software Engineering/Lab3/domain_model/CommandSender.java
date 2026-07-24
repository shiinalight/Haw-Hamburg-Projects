/**
 * «boundary» CommandSender
 *
 * Responsibility (D — Doing):
 *   Format and send REST command to Cloud Service within 2 seconds (NFR-02).
 *   Return success or failure result to AppController.
 *   Commands sent: start_auto (FR-04), pause (FR-05), resume (FR-06),
 *   return_home (FR-07), room mode with roomId (FR-10), region mode
 *   with coordinates (FR-11).
 *   Derived from: UC-04 step 2, UC-05 step 2, UC-06 step 2, UC-07 step 2,
 *   UC-09 step 4, UC-10 step 4.
 *
 * Related FRs:  FR-04, FR-05, FR-06, FR-07, FR-10, FR-11
 * Related NFRs: NFR-02, NFR-08
 *
 * Associations:
 *   delegated by  AppController
 */
public class CommandSender {

    /** URL of the Cloud Service REST API.
     *  NFR-02 (relay within 2 seconds); UC-04 step 2. */
    private String cloudEndpoint;

    /** RoomSegment whose roomId is included in the room-mode command payload.
     *  FR-10; UC-09 step 4. */
    private RoomSegment roomSegment;

    /** CleaningRegion whose boundary coordinates are included in the region-mode command payload.
     *  FR-11; UC-10 step 4. */
    private CleaningRegion cleaningRegion;

}
