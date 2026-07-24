/**
 * «boundary» CommandInput
 *
 * Responsibility (D — Doing):
 *   Receive user tap/gesture on screen and forward the command to AppController.
 *   Boundary between the User and the internal system.
 *   Derived from: UC-04 step 1, UC-05 step 1, UC-06 step 1, UC-07 step 1,
 *   UC-09 step 2, UC-10 step 2.
 *
 * Related FRs:  FR-04, FR-05, FR-06, FR-07, FR-10, FR-11
 * Related NFRs: NFR-07 (any primary function reachable within 3 taps)
 *
 * Associations:
 *   notifies  AppController
 */
public class CommandInput {

    /** Reference to AppController — forwards user taps to coordinate correct UC flow.
     *  UC-04/05/06/07/09/10 step 1. */
    private AppController appController;

}
