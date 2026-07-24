PROJECT TITLE:
Lab5_Nooshin - Distributed UC Cluster Demonstrator (RMI)

PURPOSE OF PROJECT:
Provide the Nooshin-track Lab 5 distributed demonstrator built on top of
Lab4_Nooshin design-pattern baseline (Observer/Decorator/Singleton roles).

VERSION or DATE:
July 2026

CANONICAL FOLDER FOR RUNTIME (GRADING PATH):
- App/Lab5_Nooshin/common
- App/Lab5_Nooshin/server
- App/Lab5_Nooshin/client

HOW TO START THIS PROJECT:
1) Compile shared + server + client packages (from App/Lab5_Nooshin):

	javac -cp . common/*.java server/*.java client/*.java

2) Start RMI server:

	java -cp . server.RobotServer

3) Start app client in a second terminal:

	java -cp . client.AppClient

4) Use commands:

	start
	status
	pause
	resume
	home
	room r1
	region
	clear
	help
	quit

AUTHORS:
Nooshin Pourkamali, Danny Gouda

USER INSTRUCTIONS / IMPORTANT NOTES:
- The subfolder App/Lab5_Nooshin/Lab5 is retained as a packaged/BlueJ-style
  variant for stage traceability and does not replace the canonical path above.
- If both variants are present, grade and run using the canonical path.
- Legacy Lab4-style app-model files are archived under:
	App/Lab5_Nooshin/client_legacy
	They are intentionally excluded from the canonical distributed compile path.
