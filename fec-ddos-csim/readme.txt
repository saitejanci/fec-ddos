1) DDoS Detection and Response Using Fog-Cloud Simulation

This project simulates a hybrid Fog-Cloud infrastructure for detecting and mitigating DDoS (Distributed Denial of Service) attacks in real-time. Using CloudSim Plus v4.3.1 and Java 1.8, the simulation classifies incoming IoT traffic as either normal or malicious, then routes it to the appropriate computing layer (Fog or Cloud) based on characteristics like task size and latency sensitivity.



2) Idea of the project:

In smart systems, not all data can be trusted — DDoS attacks can flood the network and cause disruptions. This simulation creates both normal and attack traffic, then intelligently offloads:

- Suspicious/DDoS traffic to Fog nodes for quick local response
- Normal traffic to the Cloud for scalable processing

This approach supports early detection of abnormal patterns and reduces the burden on central servers.



3) Simulation Modules

The code is organized in the DDOS package and uses the following classes:

- DdosSimulation.java – Main driver of the simulation
- DdosCloudletFactory.java – Generates both normal and DDoS cloudlets based on predefined rules
- DdosDetector.java – (Optional) Alternative binding logic for traffic classification
- NetworkConfig.java – Establishes network links between Fog and Cloud data centers

The simulation applies latency and bandwidth settings to mimic real-world behavior during attack conditions.




4) Requirements

- Java JDK 1.8
- CloudSim Plus v4.3.1
- Eclipse IDE (recommended version: 2020-12 or new)
- Maven

5) Running the Simulation

1. Clone or download the CloudSim-based project.
2. Open Eclipse → Import→ Maven > Existing Maven Projects.
3. Select your project directory and finish the import.
4. Locate and run DdosSimulation.java from the DDOS package.



6) What the Simulation Shows

Upon running, you’ll observe:

- Each cloudlet classified as DDoS or NORMAL
- Which virtual machine processed it (Fog or Cloud)
- Execution time and simulated network latency
- Energy/resource usage trends (indirectly observable via task placement)
- Warnings for over-utilization of RAM and bandwidth
-