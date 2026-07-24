/**
 * «boundary» MapScreen
 *
 * Responsibility (D — Doing):
 *   Display rendered SLAM map, robot status, voice command status, and
 *   error messages to the User.
 *   Derived from: UC-08 step 6 ("User sees map"), UC-13 step 7
 *   ("Last voice command: Start cleaning — 14:32"), UC-04 step 6
 *   (display mode/battery/errors FR-14), UC-04 extensions (NFR-08
 *   error within 3 seconds).
 *
 * Related FRs:  FR-08, FR-13, FR-14, FR-16
 * Related NFRs: NFR-08
 *
 * Associations:
 *   displayed by  AppController
 */
public class MapScreen {
    // No persistent attributes — display boundary only.
    // All data passed at render time from AppController.
}
