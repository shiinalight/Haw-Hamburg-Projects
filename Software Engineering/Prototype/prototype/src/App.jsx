import { useState } from "react";
import "./App.css";

const initialRooms = ["Living Room", "Kitchen", "Hallway"];

function App() {
  const [registered, setRegistered] = useState(false);
  const [loggedIn, setLoggedIn] = useState(false);
  const [robotLinked, setRobotLinked] = useState(false);
  const [cloudOnline, setCloudOnline] = useState(true);
  const [robotOnline, setRobotOnline] = useState(true);
  const [mode, setMode] = useState("DOCKED");
  const [battery, setBattery] = useState(84);
  const [rooms, setRooms] = useState(initialRooms);
  const [regions, setRegions] = useState([]);
  const [history, setHistory] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [voiceCommand, setVoiceCommand] = useState("none");

  const notify = (msg) => setNotifications((n) => [`${new Date().toLocaleTimeString()} — ${msg}`, ...n]);

  const requireLogin = () => {
    if (!loggedIn) {
      notify("Please register and login first.");
      return false;
    }
    return true;
  };

  const requireRobot = () => {
    if (!requireLogin()) return false;
    if (!robotLinked) {
      notify("Please discover and link the robot first.");
      return false;
    }
    if (!cloudOnline || !robotOnline) {
      notify("Command failed: cloud or robot unavailable.");
      return false;
    }
    return true;
  };

  const register = () => {
    if (!cloudOnline) return notify("Cloud unavailable — registration failed.");
    setRegistered(true);
    notify("UC-01: Account registered with cloud.");
  };

  const login = () => {
    if (!registered) return notify("Create an account first.");
    if (!cloudOnline) return notify("Cloud unavailable — login failed.");
    setLoggedIn(true);
    notify("UC-02: User logged in. Automated login enabled.");
  };

  const discoverRobot = () => {
    if (!requireLogin()) return;
    if (!robotOnline) return notify("No robot found on local WIFI.");
    setRobotLinked(true);
    notify("UC-03: Robot discovered on local WIFI and linked.");
  };

  const startAuto = () => {
    if (!requireRobot()) return;
    setMode("AUTO_MODE");
    notify("UC-04: Start Auto Mode command sent via cloud.");
  };

  const pause = () => {
    if (!requireRobot()) return;
    setMode("PAUSED");
    notify("UC-05: Robot paused.");
  };

  const resume = () => {
    if (!requireRobot()) return;
    setMode("AUTO_MODE");
    notify("UC-06: Robot resumed.");
  };

  const home = () => {
    if (!requireRobot()) return;
    setMode("RETURNING_HOME");
    const entry = `${new Date().toLocaleString()} — Robot returned home, battery ${battery}%`;
    setHistory((h) => [entry, ...h]);
    notify("UC-07/UC-12: Robot returned home and job history updated.");
  };

  const roomMode = (room) => {
    if (!requireRobot()) return;
    setMode(`ROOM_MODE: ${room}`);
    notify(`UC-09: Room mode started for ${room}.`);
  };

  const addRegion = () => {
    if (!requireRobot()) return;
    const name = `Custom Region ${regions.length + 1}`;
    setRegions((r) => [...r, name]);
    notify(`UC-10: ${name} defined on map.`);
  };

  const scheduleJob = () => {
    if (!requireRobot()) return;
    notify("UC-11: Future cleaning job scheduled for Kitchen tomorrow 08:00.");
  };

  const simulateStatus = () => {
    if (!robotLinked) return notify("Robot not linked yet.");
    setBattery((b) => Math.max(5, b - 3));
    if (!rooms.includes("Bedroom")) setRooms((r) => [...r, "Bedroom"]);
    setVoiceCommand("start cleaning — processed on robot");
    notify("UC-08/UC-13: Status update received with map + last voice command.");
  };

  return (
    <div className="app-shell">
      <header className="hero">
        <div>
          <p className="eyebrow">Team A · Robot App</p>
          <h1>Horizontal Prototype</h1>
          <p>
            Interactive React prototype covering app-side use cases UC-01 to UC-14.
            Robot firmware is simulated as an external system.
          </p>
        </div>
        <div className="status-card">
          <span className={cloudOnline ? "dot online" : "dot offline"} />
          Cloud {cloudOnline ? "Online" : "Offline"}
          <br />
          <span className={robotOnline ? "dot online" : "dot offline"} />
          Robot {robotOnline ? "Reachable" : "Unreachable"}
        </div>
      </header>

      <main className="grid">
        <section className="panel controls">
          <h2>Use Case Controls</h2>
          <button onClick={register}>UC-01 Register</button>
          <button onClick={login}>UC-02 Login</button>
          <button onClick={discoverRobot}>UC-03 Discover Robot</button>
          <button onClick={startAuto}>UC-04 Start Auto</button>
          <button onClick={pause}>UC-05 Pause</button>
          <button onClick={resume}>UC-06 Resume</button>
          <button onClick={home}>UC-07 Return Home</button>
          <button onClick={addRegion}>UC-10 Define Region</button>
          <button onClick={scheduleJob}>UC-11 Schedule Job</button>
          <button onClick={simulateStatus}>Simulate Status Update</button>
          <button onClick={() => setCloudOnline((v) => !v)}>Toggle Cloud</button>
          <button onClick={() => setRobotOnline((v) => !v)}>Toggle Robot</button>
        </section>

        <section className="panel map">
          <h2>UC-08 Live Map</h2>
          <div className="map-box">
            <div className="robot">🤖</div>
            {rooms.map((room, i) => (
              <button key={room} className={`room room-${i}`} onClick={() => roomMode(room)}>
                {room}
              </button>
            ))}
            {regions.map((region, i) => (
              <div key={region} className="region" style={{ top: `${60 + i * 35}px` }}>
                {region}
              </div>
            ))}
          </div>
          <p className="hint">Click a room to start UC-09 Room Mode.</p>
        </section>

        <section className="panel">
          <h2>Robot Status</h2>
          <p><strong>Registered:</strong> {registered ? "Yes" : "No"}</p>
          <p><strong>Logged in:</strong> {loggedIn ? "Yes" : "No"}</p>
          <p><strong>Robot linked:</strong> {robotLinked ? "Yes" : "No"}</p>
          <p><strong>Mode:</strong> {mode}</p>
          <p><strong>Battery:</strong> {battery}%</p>
          <p><strong>UC-13 Last voice command:</strong> {voiceCommand}</p>
        </section>

        <section className="panel">
          <h2>UC-12 Job History</h2>
          {history.length === 0 ? <p>No completed jobs yet.</p> : history.map((h) => <p key={h}>• {h}</p>)}
        </section>

        <section className="panel notifications">
          <h2>UC-14 Notifications / Errors</h2>
          {notifications.length === 0 ? <p>No notifications yet.</p> : notifications.map((n) => <p key={n}>🔔 {n}</p>)}
        </section>
      </main>
    </div>
  );
}

export default App;