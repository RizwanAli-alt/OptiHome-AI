# Software Requirements Specification (SRS)
**OptiHome AI - Smart Home Energy Optimization System**

**Version:** 1.0  
**Date:** November 2024  
**Authors:** Syed Rizwan Ali Naqvi, Wanya Kamran Qureshi, Ishna Zakaullah  
**Supervisor:** Mam Hafsa Saleem  
**Co-Supervisors:** Dr. Muhammad Shoaib, Sir Asim Noon  

---

## Table of Contents
1. [Introduction](#1-introduction)  
   1.1 [Purpose](#11-purpose)  
   1.2 [Scope](#12-scope)  
2. [Overall Description](#2-overall-description)  
   2.1 [Product Perspective](#21-product-perspective)  
   2.2 [Operating Environment](#22-operating-environment)  
   2.3 [Design and Implementation Constraints](#23-design-and-implementation-constraints)  
3. [Requirement Identifying Technique](#3-requirement-identifying-technique)  
   3.1 [Technique Selection](#31-technique-selection)  
   3.2 [Use Case Diagram](#32-use-case-diagram)  
   3.3 [Use Case Descriptions](#33-use-case-descriptions)  
4. [Functional Requirements](#4-functional-requirements)  
   4.1 [Authentication & User Profile](#41-authentication--user-profile)  
   4.2 [IoT Device Integration](#42-iot-device-integration)  
   4.3 [Energy Monitoring](#43-energy-monitoring)  
   4.4 [AI Prediction & Optimization](#44-ai-prediction--optimization)  
   4.5 [Automation Control](#45-automation-control)  
   4.6 [Notification Module](#46-notification-module)  
   4.7 [Admin Management](#47-admin-management)  
   4.8 [Security](#48-security)  
   4.9 [Data Storage](#49-data-storage)  
5. [Detailed Functional Requirements](#5-detailed-functional-requirements)
6. [Non-Functional Requirements](#6-non-functional-requirements)
    6.1 [Performance Requirements](#61-performance-requirements)
    6.2 [Usability Requirements](#62-usability-requirements)
    6.3 [Reliability Requirements](#63-reliability-requirements)
    6.4 [Security Requirements](#64-security-requirements)
    6.5 [Scalability Requirements](#65-scalability-requirements)
    6.6 [Maintainability Requirements](#66-maintainability-requirements)
    6.7 [Portability Requirements](#67-portability-requirements)
    6.8 [Availability Requirements](#68-availability-requirements)
7. [External Interface Requirements](#7-external-interface-requirements)
    7.1 [User Interfaces](#71-user-interfaces)
    7.2 [Hardware Interfaces](#72-hardware-interfaces)
    7.3 [Software Interfaces](#73-software-interfaces)
    7.4 [Communication Interfaces](#74-communication-interfaces)
8. [Assumptions and Dependencies](#8-assumptions-and-dependencies)
9. [Data Requirements](#9-data-requirements)
10. [Acceptance Criteria](#10-acceptance-criteria)
11. [Testing Requirements](#11-testing-requirements)
12. [Project Management](#12-project-management)
     12.1 [Team Roles and Responsibilities](#121-team-roles-and-responsibilities)
     12.2 [Risk Management](#122-risk-management)
     12.3 [Quality Assurance](#123-quality-assurance)
13. [Gantt Chart](#13-gantt-chart)
14. [Glossary](#14-glossary)
15. [Appendices](#15-appendices)
16. [References](#16-references)

---

## Revision History
| Name | Date | Reason for Changes | Version |
|------|------|---------------------|---------|
| Syed Rizwan Ali Naqvi | 2024-11-07 | Initial draft completion | 1.0 |

## Application Evaluation History
**Comments (by committee):**  
*Include the ones given at scope time, both in the doc and presentation*  
- Positive feedback on innovative edge AI approach.  
- Suggestion to enhance security documentation.  
- Recommendation for detailed testing plan.  

**Action Taken:**  
- Added comprehensive security requirements.  
- Included testing and quality assurance sections.  

---

## 1. Introduction
The OptiHome AI - Smart Home Energy Optimization System is an IoT and AI-integrated platform designed to monitor, control, and optimize household energy consumption through intelligent automation. This project focuses on developing a distributed edge-computing architecture consisting of an Android application for AI processing and user interface, an ESP32 Therocontroller as the central MQTT broker, and multiple ESP8266 nodes for room-level monitoring and control of 5V DC devices. By leveraging TensorFlow Lite machine learning models, IoT protocols (MQTT), and embedded systems programming, the platform provides real-time energy monitoring, predictive optimization, and automated device control while ensuring complete data privacy through local processing.

### 1.1 Purpose
The primary objective of this project is to create an affordable, privacy-focused, and educationally safe energy optimization system that addresses inefficiencies in household energy consumption. Traditional energy management approaches lack real-time insights, predictive capabilities, and intelligent automation, leading to unnecessary energy waste and inflated utility bills. Additionally, commercial smart home systems are expensive ($200-500), cloud-dependent, and raise privacy concerns. This platform enables users to:
• Monitor real-time energy consumption of 5V DC devices through INA219 current sensors  
• Receive AI-driven recommendations for peak-hour load shifting and idle device detection  
• Automate device control based on environmental conditions (temperature, motion) and usage patterns  
• Achieve an estimated 12-15% reduction in energy usage through phantom load elimination and optimized scheduling  
• Learn distributed systems design, mobile development, IoT protocols, and edge machine learning deployment in a safe educational environment  
By processing all data locally on the Android device and ESP32/ESP8266 nodes, the system eliminates cloud dependencies, ensures offline functionality, and maintains complete user privacy.

### 1.2 Scope
OptiHome AI is a smart home energy optimization system designed for local, privacy-preserving operation using IoT, edge AI, and a mobile interface. Running entirely offline on a local Wi-Fi network, it enables real-time monitoring, automation, and control without cloud dependency. The system architecture centers on an ESP32 hub acting as the MQTT broker and controller, connected to ESP8266 nodes equipped with DHT22, PIR, and INA219 sensors for data collection and device control. MOSFET or relay modules powered by a 5V 10A supply manage low-voltage DC appliances such as LED strips and fans. The Android application, built in Kotlin, offers real-time dashboards, manual and scheduled controls, local data storage (Room Database), biometric authentication, and TensorFlow Lite for on-device AI inference.  
The ESP32 firmware handles MQTT routing, device registration, and system health, while the ESP8266 firmware manages sensor updates and automation rules. AI modules include LSTM-based usage prediction, autoencoder-based anomaly detection, and load optimization algorithms for enhanced energy efficiency. Core capabilities include real-time device control, environmental sensing, local AI inference (<100ms latency), historical trend analysis, automated notifications, and scalability for up to 10 rooms. Cloud integration, AC load control, voice assistants, iOS compatibility, Zigbee/Z-Wave protocols, solar monitoring, and industrial applications are excluded from the scope. Overall, OptiHome AI demonstrates a safe, efficient, and educational edge-based IoT solution for intelligent home energy management.

## 2. Overall Description
### 2.1 Product Perspective
OptiHome AI is a locally managed smart home energy optimization system designed to overcome the privacy, cost, and dependency issues of cloud-based solutions. Operating entirely on local hardware, it ensures offline functionality, data security, and user control, making it ideal for affordable, private home automation. The system integrates an Android app, ESP32 hub, ESP8266 nodes, and sensors such as DHT22 and INA219, communicating via MQTT for seamless, efficient edge-based control.  

**Table 1: Comparison with Existing Systems**  
| System | Limitations | OptiHome AI Solution |  
|--------|-------------|----------------------|  
| Nest Learning Thermostat | Cloud-dependent, limited to HVAC, $250 cost, subscription fees | Local processing, universal device control, $80–100 total cost, no subscriptions, complete privacy |  
| Philips Hue | Limited to lighting, proprietary ecosystem, $50+ per bulb, vendor lock-in | Universal device support via MOSFET/relays, open protocols (MQTT), $5–8 per node, no vendor lock-in |  
| Sonoff/Tuya Devices | Mandatory cloud connection, privacy concerns, limited AI, vendor lock-in | Offline operation, TensorFlow Lite AI, open architecture, full data ownership |  
| Samsung SmartThings | Requires $70 hub, cloud-based, limited AI, recurring costs | Android device as hub ($0 extra), local AI processing, one-time setup cost |  

**Key Differentiators**  
OptiHome AI distinguishes itself from traditional smart home systems through:  
• **Privacy-First Architecture:** 100% local data processing with zero cloud dependency.  
• **Cost Efficiency:** 70–85% cheaper than commercial alternatives, costing around $80–100.  
• **AI-Driven Optimization:** Built-in on-device machine learning for predictive energy control.  
• **Distributed Edge Computing:** Intelligence shared between Android, ESP32, and ESP8266 devices.  
• **Open Protocols and Interoperability:** MQTT ensures freedom from vendor lock-in.  
• **Offline Functionality:** Core system operations continue without internet access.  
In essence, OptiHome AI delivers an affordable, secure, and intelligent smart home solution built for students, educators, and homeowners seeking a practical, cloud-free automation experience.

### 2.2 Operating Environment
OptiHome AI operates across three primary environments: the Android client environment, the IoT hardware environment, and the network environment. The Android application runs on devices with Android 8.0 (API level 26) or higher, requiring at least 2GB of RAM, 1GB of free storage, and a dual-core processor. The IoT layer includes ESP32 as the main hub and ESP8266 nodes as clients, communicating over 2.4GHz WiFi within a local network.  
Each hardware unit operates under moderate environmental conditions (0–50°C, <80% humidity). Power delivery is achieved using a central 5V 10A supply, ensuring consistent operation across all nodes. The system relies on MQTT for message communication, I2C for sensor data, and SQLite (Room Database) on Android for local data storage, ensuring minimal latency and reliable data persistence.  

**Summary of Key Operating Specifications**  
• **Android:** Kotlin in 1.9+, Jetpack Compose, TensorFlow Lite integration  
• **ESP32 Hub:** 240MHz dual-core, WiFi 2.4GHz, supports up to 15 clients  
• **ESP8266 Nodes:** 80MHz single-core, WiFi 2.4GHz, 5V 1A power input  
• **Data Retention:** 30 days of raw data, 2 years of aggregated data  
• **Total Power Consumption:** Approximately 30–40W  
• **Supported Devices:** 5V LEDs, DC fans, USB-powered appliances (max 5A per channel)  
This configuration ensures that OptiHome AI remains lightweight, modular, and scalable for both single-room and multi-room deployments.

### 2.3 Design and Implementation Constraints
OptiHome AI's design is shaped by hardware and software limitations typical of edge-based IoT systems. The ESP8266's limited 80KB RAM prevents on-device AI inference, which is instead handled on the Android device via TensorFlow Lite. The ESP32 hub supports up to 15 MQTT clients, ensuring stable communication. The system adheres to a fixed tech stack, comprising Kotlin for Android, C++ (for Arduino) for IoT firmware, and MQTT for communication. All devices operate on a local 2.4GHz WiFi network, with AI inference latency maintained below 700ms for real-time responsiveness.  
Security measures include AES-256 database encryption, JWT authentication, optional TLS/SSL for MQTT, and Android BiometricPrompt for secure access. Power and scalability constraints limit each ESP32 hub to approximately 10 ESP8266 nodes for optimal performance. All components operate safely at 5V DC, making them suitable for academic and experimental use. Development utilizes Android Studio (Hedgehog 2023.1.1+), Arduino IDE 2.2+, and Git to ensure standardized and maintainable workflows.

## 3. Requirement Identifying Technique
This section describes the requirements identifying technique(s) used to derive the functional requirements specification for the OptiHome AI - Smart Home Energy Optimization System.

### 3.1 Technique Selection
For the OptiHome AI project, Use Case modeling has been selected as the primary requirement identification technique. This choice is appropriate because:  
• The system is an interactive end-user application with a mobile Android interface  
• Multiple actors (User, Admin, IoT devices) interact with the system  
• The system involves real-time monitoring and control operations  
• Complex workflows require clear documentation of normal and alternative flows  
Complementary Techniques Used  
• **Event-Response Tables:** For real-time sensor data processing (DHT22, INA219, PIR sensors)  
• **State Diagrams:** For device states (online/offline, automation rules active/inactive)  
• **Data Flow Diagrams:** For understanding MQTT message flows between the ESP32 hub, ESP8266 nodes, and the Android app

### 3.2 Use Case Diagram
The following use case diagram illustrates the primary interactions within the OptiHome AI system:

```
+-------------------+     +-------------------+     +-----------------------+
|       User        |     |      Admin        |     | TensorFlow Lite Engine|
+-------------------+     +-------------------+     +-----------------------+
          |                       |                       |
          |                       |                       |
    +-----+-----+            +----+----+            +-----+-----+
    |           |            |         |            |           |
    | Register  |            | Monitor |            | Generate  |
    | Account   |            | System  |            | Forecast  |
    +-----------+            +---------+            +-----------+
          |                       |                       |
          |                       |                       |
    +-----+-----+            +----+----+            +-----+-----+
    |           |            |         |            |           |
    | Biometric |            | Update  |            | Detect    |
    | Login     |            | Firmware|            | Anomalies |
    +-----------+            +---------+            +-----------+
          |                       |                       |
          |                       |                       |
    +-----+-----+            +----+----+            +-----+-----+
    |           |            |         |            |           |
    | Discover  |            | Export  |            |           |
    | Devices   |            | Logs    |            +-----------+
    +-----------+            +---------+
          |
          |
    +-----+-----+
    |           |
    | View Real-|
    | Time Data |
    +-----------+
          |
          |
    +-----+-----+
    |           |
    | Control   |
    | Devices   |
    +-----------+
```

**Key Actors**
• **User:** End-user operating the Android application
• **Admin:** System administrator with elevated privileges
• **TensorFlow Lite Engine:** AI/ML inference engine (internal actor)

### 3.3 Use Case Descriptions
The following comprehensive use case descriptions follow the template structure provided in Chapter 8, "Understanding User Requirements."  

**Table 2: Use Case - User Registration**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-01 |  
| Use Case Name | Register New User Account |  
| Actors | User, Android Keystore, Room Database |  
| Description | User signs up with email, password, and name. System validates and securely stores user data. |  
| Trigger | User selects "Sign Up." |  
| Preconditions | App installed, internet available, Keystore active. |  
| Postconditions | Account created, JWT issued, user redirected to dashboard. |  
| Normal Flow | User enters details → System validates → Encrypts & stores data → Generates JWT → Redirects to dashboard. |  
| Alternative Flows | AF-1: Email already exists → Show error. AF-2: Weak password → Prompt to retry. |  
| Exceptions | E-1: Keystore error → Show warning. E-2: DB error → Log & notify user. |  
| Business Rules | Password ≥8 chars, 1 uppercase, 1 number, 1 special char. Email valid format. Data stored via Keystore. |  
| Assumptions | Valid email and secure device setup. |  

**Table 3: Use Case - Biometric Login**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-02 |  
| Use Case Name | Biometric Login |  
| Actors | User, Android BiometricPrompt API, Android Keystore |  
| Description | User authenticates via fingerprint or face scan to access the app securely. |  
| Trigger | User taps "Login with Biometric." |  
| Preconditions | Account registered, biometric hardware available, biometric enrolled, enabled in settings. |  
| Postconditions | User authenticated, JWT generated, redirected to dashboard, event logged. |  
| Normal Flow | User taps biometric login → System prompts → Biometric verified → Credentials decrypted → JWT generated → Redirect to dashboard. |  
| Alternative Flows | AF-1: Hardware unavailable → Fallback to PIN. AF-2: No biometric → Prompt setup or password login. |  
| Exceptions | E-1: Failed attempts → Lock 30s, fallback to password. E-2: Keystore error → Show "Re-login required." |  
| Business Rules | Max 3 biometric attempts; password lock after 5 fails; JWT valid 30 mins. |  
| Assumptions | Biometric hardware is functional; user has enrolled biometrics. |  

**Table 4: Use Case - Device Discovery**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-03 |  
| Use Case Name | Discover ESP8266 Nodes |  
| Actors | User, ESP8266 Nodes, Android mDNS API |  
| Description | App scans and lists nearby ESP8266 devices using mDNS discovery. |  
| Trigger | User opens "Add Device" or starts a scan. |  
| Preconditions | User logged in, WiFi connected, ESP8266 powered on, mDNS active. |  
| Postconditions | Devices listed with name, IP, and MAC; results cached for 5 mins. |  
| Normal Flow | User starts scan → System sends mDNS query → Receives device info → Displays results → User selects device. |  
| Alternative Flows | AF-1: Manual IP entry. AF-2: Refresh scan. |  
| Exceptions | E-1: No devices → Show retry/manual options. E-2: Multicast blocked → Suggest manual IP. |  
| Business Rules | Timeout 10s; max 10 results; duplicates removed. |  
| Assumptions | WiFi allows multicast; firmware supports mDNS. |  

**Table 5: Use Case - Real-Time Energy Monitoring**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-04 |  
| Use Case Name | View Real-Time Energy Dashboard |  
| Actors | User, ESP8266 Nodes, ESP32 Hub, Room Database |  
| Description | User views real-time energy usage via live MQTT updates. |  
| Trigger | User opens the dashboard. |  
| Preconditions | User authenticated, MQTT active, devices online. |  
| Postconditions | Dashboard updated; data stored in DB; trends displayed. |  
| Normal Flow | User logs in → Subscribes to MQTT → Data updates UI & DB every 5s → Calculates totals. |  
| Alternative Flows | AF-1: Device offline → Show last known data. AF-2: View history → Show charts. |  
| Exceptions | E-1: Invalid data → Discard/log. E-2: Lost MQTT → Reconnect & show cached data. |  
| Business Rules | Sample: 5s; latency <500ms; offline after 90s. |  
| Assumptions | Stable WiFi; sensors calibrated. |  

**Table 6: Use Case - AI Energy Prediction**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-05 |  
| Use Case Name | Generate Energy Forecast |  
| Actors | User, TensorFlow Lite LSTM Model, Room Database |  
| Description | The system predicts the next 24h of energy usage with recommendations. |  
| Trigger | Auto-run at 6 AM or manual dashboard request. |  
| Preconditions | 7+ days data, model loaded, battery >20%. |  
| Postconditions | Forecast saved, peak hours flagged, suggestions shown. |  
| Normal Flow | System loads model → Processes 7-day data → Predicts 24h → Stores & displays results. |  
| Alternative Flows | AF-1: Insufficient data → Show progress. AF-2: Cached result → Display existing forecast. |  
| Exceptions | E-1: Model fail → Log & notify. E-2: Low battery → Reschedule. |  
| Business Rules | Accuracy >70%; inference <100ms; peak prob >0.7. |  
| Assumptions | Clean data; valid rate config. |  

**Table 7: Use Case - Control Device via MQTT**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-06 |  
| Use Case Name | Control Device via MQTT |  
| Actors | User, ESP32 Hub, ESP8266 Node, Relay/MOSFET |  
| Description | User sends MQTT commands to toggle or adjust device states. |  
| Trigger | User interacts with the control widget. |  
| Preconditions | User logged in, device online, MQTT active. |  
| Postconditions | Device state updated, acknowledgment received, event logged. |  
| Normal Flow | User acts → System publishes MQTT → Device executes → Sends acknowledgment → UI updates. |  
| Alternative Flows | AF-1: Batch or scheduled control. AF-2: (Future) Voice command. |  
| Exceptions | E-1: Offline/timeout → Retry. E-2: Permission denied → Notify user. |  
| Business Rules | QoS 1, 2s ack timeout, 10 cmds/min limit. |  
| Assumptions | MQTT stable; relay response <50ms. |  

**Table 8: Use Case - Export Energy Data**  
| Field | Details |  
|-------|---------|  
| Use Case ID | UC-07 |  
| Use Case Name | Export Historical Energy Data |  
| Actors | User, Room Database, Android Storage Framework |  
| Description | User exports historical data for analysis in the chosen format. |  
| Trigger | User selects "Export Data" in settings. |  
| Preconditions | Logged in, data available, storage permission granted. |  
| Postconditions | File generated & saved; event logged. |  
| Normal Flow | User selects options → System validates → Generates file → Saves via Storage Framework. |  
| Alternative Flows | AF-1: Export aggregated/specific data. AF-2: Schedule weekly export. |  
| Exceptions | E-1: Low storage → Suggest smaller range. E-2: Permission denied → Request again. |  
| Business Rules | Max 2-year export; AES-256 encryption; CSV/JSON format. |  
| Assumptions | Stable storage; user understands file formats. |  

## 4. Functional Requirements
This section provides a comprehensive overview of the functional requirements for the OptiHome AI system, organized by individual modules that collectively ensure efficient system operation and intelligent energy management. Detailed specifications for each requirement are outlined in Section 5.

### 4.1 Authentication & User Profile
The system shall provide a secure authentication mechanism that enables users to register using a valid email and password, supported by email and password validation protocols. To enhance security and user convenience, biometric authentication through fingerprint or facial recognition shall be implemented using the Android BiometricPrompt API. The system will employ JWT tokens for session management, ensuring a 30-minute expiry time for improved security. User credentials shall be securely stored within the Android Keystore, utilizing hardware-backed protection. Additionally, users shall be able to configure their profile preferences, including notification settings, electricity rate configuration, and auto-apply threshold options, allowing for a personalized experience.

### 4.2 IoT Device Integration
The system shall enable seamless IoT device integration by automatically discovering ESP8266 nodes on the local network through mDNS service discovery. MQTT connections shall be established with the ESP32 hub, which functions as the primary broker. Each connected device shall be registered with a unique identifier and a user-friendly name for easier management. The system shall continuously monitor device health using heartbeat messages transmitted at 30-second intervals, marking any device as offline if three consecutive heartbeats (90 seconds) are missed. Furthermore, users shall have the option to manually configure devices by entering their IP addresses when automatic discovery is unavailable.

### 4.3 Energy Monitoring
The system shall support comprehensive energy monitoring by collecting real-time data from INA219 sensors, including voltage, current, and power readings, through MQTT communication. Additional environmental data from DHT22 (temperature, humidity) and PIR (motion) sensors shall also be aggregated. All energy data shall be stored in the Room Database, retaining raw data for 30 days and aggregated data for up to two years. The system shall present this data on an interactive dashboard, displaying per-device consumption metrics and historical charts showing daily, weekly, and monthly trends. Furthermore, the system shall compute cost estimations based on user-defined electricity rates and detect anomalies exhibiting ±30% deviation from the seven-day rolling average. Users shall also be able to export data in CSV or JSON formats for further analysis.

### 4.4 AI Prediction & Optimization
To enhance energy efficiency, the system shall integrate AI-driven prediction and optimization mechanisms. It shall execute a TensorFlow Lite LSTM model to forecast 24-hour energy consumption and employ a peak-hour detection model to identify high-cost time periods. An autoencoder-based anomaly detection model shall flag abnormal energy usage patterns. The system shall generate intelligent recommendations, including load-shifting suggestions to off-peak hours, alerts for idle devices, and schedule optimizations based on occupancy patterns. Accurate predictions shall require a minimum of seven days of historical data, and model updates shall be performed daily at 6:00 AM. The AI inference process shall be optimized to achieve a latency of less than 100 milliseconds on mid-range Android devices.

### 4.5 Automation Control
The system shall allow users to define automation rules using an intuitive IF-THEN logic interface, supporting sensor-triggered actions based on temperature, motion, or time. Additionally, AI-generated recommendations that are accepted by the user shall automatically be transformed into operational automation rules. Device state changes shall be executed via MQTT control commands to the ESP8266 nodes, supporting PWM control for dimmable LED strips and variable speed adjustment for DC fans (both ranging from 0–100%). In case of conflicting rules, the system shall apply priority-based conflict resolution in the following order: Manual > Safety > AI > Scheduled. Manual overrides shall be permitted for up to 30 minutes, and all automation events shall be logged with timestamps and execution results.

### 4.6 Notification Module
The system shall deliver real-time notifications to inform users about energy anomalies, device status changes, and AI-generated recommendations. Notifications shall be categorized by priority—Critical, High, Medium, and Low—and include actionable buttons for user response. To minimize disturbances, quiet hours from 11 PM to 7 AM shall be enforced for non-critical alerts. Weekly energy summary digests shall be automatically generated every Sunday at 8 AM, and similar notifications shall be grouped (up to 10 per hour) to prevent spam. The system shall retain notification history for 30 days and comply with Android's Do Not Disturb settings.

### 4.7 Admin Management
The system shall include a dedicated admin dashboard offering system-wide insights, including total device count, energy consumption, and AI model accuracy. Administrators shall have access to real-time device health monitoring, covering uptime, heartbeat response, and Wi-Fi signal strength. The system shall facilitate OTA firmware updates for ESP32 and ESP8266 devices and support AI model updates through TFLite file uploads. Audit logs shall be exportable in CSV format, and remote troubleshooting capabilities, such as device reboot and factory reset, shall be available. Furthermore, the system shall monitor MQTT message throughput and track database growth rates to ensure optimal performance and scalability.

### 4.8 Security
The system shall prioritize data protection and access control through robust security mechanisms. The Room Database shall be encrypted using SQLCipher with AES-256 encryption, and JWT-based authentication shall be enforced with a 30-minute session timeout. MQTT communications shall optionally be secured via TLS/SSL. All device control commands shall undergo authorization, syntax validation, and rate-limiting checks. The system shall maintain a comprehensive audit trail of user and system actions, retained for one year. Accounts shall be temporarily locked for 15 minutes after five consecutive failed login attempts. For sensitive operations such as firmware updates or factory resets, biometric authentication shall be mandatory.

### 4.9 Data Storage
The system shall employ the Room Database (SQLite) for efficient and persistent local data storage. The database schema shall be optimized with proper indexing to handle time-series queries effectively. Data retention policies shall ensure that raw sensor data is preserved for 30 days, hourly aggregates for two years, and monthly summaries for the system's lifetime. Backup functionality shall include password-protected encryption for data security. Additionally, the system shall automatically manage old data cleanup to control storage growth, maintaining an estimated usage of 1–2 MB per device per month.

## 5. Detailed Functional Requirements
This section provides detailed specifications for each functional requirement, including identifiers, titles, sources, rationale, business rules, dependencies, and priority levels.  

**Table 9: Authentication - User Registration**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| AUTH-FR-01 | User Registration with Email and Password | The system shall allow new users to create accounts by providing an email address, password (meeting security standards), and display name. | User requirements for secure system access | Enables personalized energy monitoring and device control with user-specific configurations. | BR-1: Password must contain a minimum of 8 characters, at least one uppercase letter, one number, and one special character. BR-2: Email address must be a valid format (regex validation). BR-3: Display name must be 3-30 characters. | Android Keystore for secure credential storage, Room Database for user profile storage | High |  

**Table 10: Authentication - Biometric Login**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| AUTH-FR-02 | Biometric Authentication (Fingerprint/Face Recognition) | The system shall support biometric authentication using the Android BiometricPrompt API for fingerprint and face recognition login. | User requirement for convenient, secure access | Provides fast, secure authentication without typing passwords; leverages hardware-backed security. | BR-1: Fallback to PIN/pattern if biometric hardware is unavailable. BR-2: Maximum 3 biometric attempts before fallback. BR-3: Biometric data never stored by app (handled by Android system). | Android BiometricPrompt API, Android Keystore, device hardware support | Medium |  

**Table 11: IoT Integration - Device Discovery**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| IOT-FR-01 | ESP8266 Node Discovery via mDNS | The system shall automatically discover ESP8266 nodes on the local WiFi network using the mDNS (Multicast DNS) service discovery protocol. | Technical requirements for seamless device onboarding | Eliminates manual IP address entry; provides a user-friendly device setup experience. | BR-1: mDNS service name format: _optihome._tcp.local. BR-2: Discovery timeout: 10 seconds. BR-3: Maximum 10 devices discovered per scan. | WiFi network allowing multicast traffic, ESP8266 firmware advertising mDNS service | High |  

**Table 12: IoT Integration - MQTT Connection**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| IOT-FR-02 | MQTT Broker Connection to ESP32 Hub | The Android app shall establish a persistent MQTT connection to the ESP32 hub acting as a broker, with automatic reconnection on network interruption. | Technical requirements for device communication | Enables real-time bidirectional communication for sensor data and control commands. | BR-1: MQTT protocol version 3.1.1. BR-2: QoS 1 (at least once delivery) for control commands. BR-3: Keepalive interval: 60 seconds. BR-4: Auto-reconnect with exponential backoff (1s, 2s, 4s, max 30s). | ESP32 running uMQTTBroker, WiFi connectivity, Paho MQTT Android library | High |  

**Table 13: Energy Monitoring - Real-Time Data Collection**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| EM-FR-01 | Real-Time Energy Data from INA219 Sensors | The system shall collect voltage (V), current (mA), and power (W) measurements from INA219 sensors every 5 seconds via MQTT, displaying updates in real-time on the dashboard. | Core requirement for energy monitoring functionality | Provides users with immediate visibility into device power consumption for informed decision-making. | BR-1: Sensor sampling rate: 5 seconds. BR-2: INA219 accuracy: ±1.5% current, ±0.4% voltage. BR-3: Data format: JSON with fields {device_id, voltage, current, power, timestamp}. BR-4: Dashboard updates within 500ms of receiving data. | ESP8266 with INA219 connected via I2C, MQTT broker operational, Room Database for storage | High |  

**Table 14: Energy Monitoring – Anomaly Detection**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| EM-FR-02 | Energy Consumption Anomaly Detection | The system shall detect consumption anomalies when the current power exceeds ±30% deviation from the 7-day rolling average, triggering high-priority notification. | User requirements for abnormal usage alerts | Identifies malfunctioning devices, forgotten devices left on, or unusual usage patterns requiring attention. | BR-1: Baseline calculation: 7-day rolling average updated daily. BR-2: Anomaly threshold: ±30% deviation. BR-3: Notification priority: High. BR-4: Minimum 7 days of data required for anomaly detection. | Historical energy data in the Room Database, notification module | Medium |  

**Table 15: AI Prediction - Usage Pattern Forecasting**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| AI-FR-01 | LSTM-Based 24-Hour Energy Consumption Prediction | The system shall execute the TensorFlow Lite LSTM model to predict hourly energy consumption for the next 24 hours based on a 168-hour historical data window. | Core AI requirement for predictive optimization | Enables proactive load shifting and schedule optimization by forecasting future energy needs. | BR-1: Model architecture: 2-layer LSTM, 64 units, dropout 0.2. BR-2: Input features: power, temperature, humidity, motion, hour-of-day. BR-3: Inference latency: <100ms on mid-range Android. BR-4: Accuracy target: >70% within ±10% margin. BR-5: Model size: 1.1MB (quantized INT8). | TensorFlow Lite Android library, minimum 7 days of historical data, sufficient device battery (>20%) | High |  

**Table 16: AI Prediction - Peak Hour Detection**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| AI-FR-02 | Peak-Hour Detection Neural Network | The system shall identify high-cost peak hours using a dense neural network analyzing hour, day-of-week, predicted consumption, and temperature, outputting peak probability (0.0-1.0). | Optimization requirement for cost savings | Enables load shifting recommendations to move energy-intensive tasks to off-peak hours, reducing costs. | BR-1: Peak threshold: probability >0.7. BR-2: Model architecture: 3 dense layers (32-16-1 neurons), sigmoid activation. BR-3: Typical peak hours: 5 PM - 9 PM weekdays. BR-4: Off-peak hours: 11 PM - 6 AM. | LSTM prediction model output, TensorFlow Lite, user-configured electricity rate | Medium |  

**Table 17: Automation - Rule-Based Device Control**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| AUTO-FR-01 | User-Defined Automation Rules (IF-THEN Logic) | The system shall allow users to create automation rules with conditions (temperature, motion, time) and actions (turn on/off, set brightness/speed), stored in the Room Database and executed by the rule engine. | User requirements for intelligent device control | Enables hands-free energy optimization based on environmental conditions and user preferences. | BR-1: Maximum 20 rules per user account. BR-2: Rule priority levels: Manual (1), Safety (2), AI (3), Scheduled (4). BR-3: Conflicting rules resolved by priority. BR-4: Manual override disables automation for 30 minutes. | MQTT broker, ESP8266 device control, Room Database for rule storage | High |  

**Table 18: Automation - MQTT Device Commands**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| AUTO-FR-02 | MQTT Control Command Transmission to ESP8266 Nodes | The system shall publish JSON-formatted control commands to MQTT topics home/control/{room}/{device} with QoS 1, receiving acknowledgment from ESP8266 within 2 seconds. | Technical requirements for device control | Ensures reliable command delivery and execution confirmation for a responsive user experience. | BR-1: Command format: JSON {"action": "on/off", "brightness": 0-100, "speed": 0-100}. BR-2: QoS 1 (at least once delivery). BR-3: Timeout: 2 seconds for acknowledgment. BR-4: Retry: Maximum 2 retries on failure. | MQTT broker operational, ESP8266 subscribed to control topics, device online | High |  

**Table 19: Notification - Energy Alerts**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| NOTIF-FR-01 | Real-Time Energy Anomaly Notifications | The system shall deliver push notifications within 10 seconds of detecting energy anomalies (consumption >30% above baseline), with actionable buttons ("View Details", "Turn Off Device"). | User requirement for timely alerts | Enables immediate user response to unusual consumption, preventing energy waste and identifying equipment issues. | BR-1: Notification priority: High. BR-2: Delivery latency: <10 seconds. BR-3: Action buttons: "View Details", "Turn Off", "Dismiss". BR-4: Respects quiet hours (11 PM - 7 AM) unless critical. | Android NotificationManager, anomaly detection module, MQTT for device control | High |  

**Table 20: Admin - System Health Monitoring**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| ADMIN-FR-01 | Real-Time System Health Dashboard | The admin panel shall display real-time metrics, including total devices (online/offline count), daily/weekly energy consumption, MQTT message throughput, database size, and the last 10 error logs. | Maintenance requirement for system oversight | Provides administrators with visibility into system performance and health for proactive troubleshooting. | BR-1: Dashboard updates every 10 seconds. BR-2: Error logs retained for 30 days. BR-3: Metrics stored in aggregated format (hourly summaries). BR-4: Admin access requires elevated authentication. | Room Database for metrics storage, MQTT broker statistics, device heartbeat monitoring | Medium |  

**Table 21: Security - Database Encryption**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| SEC-FR-01 | AES-256 Database Encryption with SQLCipher | The system shall encrypt all Room Database tables using SQLCipher with AES-256 encryption, storing encryption keys in hardware-backed Android Keystore. | Security requirements for data privacy | Protects sensitive user data (energy consumption patterns, device configurations) from unauthorized access if the device is compromised. | BR-1: Encryption algorithm: AES-256. BR-2: Key storage: Android Keystore (hardware-backed). BR-3: Encryption mandatory; cannot be disabled. BR-4: Key rotation: Every 90 days. | SQLCipher library, Android Keystore API, device hardware security module | High |  

**Table 22: Security - Audit Logging**  
| Identifier | Title | Requirement | Source | Rationale | Business Rules | Dependencies | Priority |  
|------------|-------|-------------|--------|-----------|---------------|--------------|----------|  
| SEC-FR-02 | Comprehensive Audit Trail Logging | The system shall log all user actions (login, device control, configuration changes) and system events (errors, automation executions) with timestamps, storing logs for 1 year in an encrypted database. | Security and compliance requirements | Enables forensic analysis, troubleshooting, and accountability for system actions. | BR-1: Log entries include: timestamp, user ID, action type, affected device, outcome (success/failure). BR-2: Retention period: 1 year. BR-3: Logs are encrypted the same as the main database. BR-4: Export format: CSV with password protection. | Room Database, SQLCipher encryption, admin panel for log viewing | Medium |  

## 6. Non-Functional Requirements
The OptiHome AI system is designed to deliver high performance, reliability, security, and usability while maintaining scalability and portability across devices and platforms. This section describes the key non-functional requirements that define the system's overall quality attributes and operational constraints.

### 6.1 Performance Requirements
The OptiHome AI system must ensure real-time responsiveness across all core operations. Energy data received from ESP8266 sensor nodes via MQTT must appear on the Android dashboard within 500 milliseconds to provide users with an accurate real-time overview. TensorFlow Lite models deployed on Android devices should perform inference within 100 milliseconds on hardware with at least 2 GB RAM and a 1.5 GHz dual-core processor. Database operations must remain efficient, with historical queries covering up to 30 days completing within two seconds under proper indexing. The ESP32 hub, functioning as an MQTT broker, should sustain at least 50 messages per second across 10 connected clients without packet loss. Automation commands triggered through AI rules must execute end-to-end— from event detection to ESP8266 acknowledgment—within two seconds. Additionally, the Android app should launch and load the main dashboard within three seconds on mid-range devices to ensure an optimal user experience.

### 6.2 Usability Requirements
User interaction design follows Google's Material Design 3 guidelines to provide a consistent, intuitive interface, achieving a System Usability Scale (SUS) score above 70. The learning curve must remain minimal; new users should be able to navigate dashboards, control devices, and create automation rules within ten minutes without consulting documentation. Accessibility compliance is mandatory, supporting Android TalkBack, minimum touch targets of 48 dp, and color contrast ratios in line with WCAG 2.1 AA standards. All error messages must be clear and instructive, guiding users toward solutions in plain language. The application must also support dark-mode theming to minimize eye strain and power consumption, and layouts must dynamically adjust to various screen sizes across phones and tablets.

### 6.3 Reliability Requirements
System reliability is critical for uninterrupted home automation. Core monitoring functions should maintain at least 99 percent uptime monthly, excluding planned maintenance. ESP8266 nodes must support graceful degradation, continuing local automation when communication with the ESP32 hub or Android app fails. Automatic reconnection must occur within 30 seconds after network restoration using an exponential backoff algorithm. Sensor data collected during outages should be buffered—up to 100 readings per node—and retransmitted upon reconnection. Fault isolation ensures that the failure of any single device does not impact others, with failed nodes flagged as offline. The Android app must recover gracefully from crashes by restoring its last saved state, while sensor data validation should prevent unrealistic readings (for instance, current > 10 A or voltage < 4 V /> 6 V) from causing system instability.

### 6.4 Security Requirements
Security underpins all OptiHome AI operations. Sensitive user data, including credentials and energy logs, must be encrypted at rest using AES-256 through SQLCipher. Passwords shall be hashed with bcrypt using at least 12 salt rounds, never stored in plain text. JWT-based session tokens should expire after 30 minutes of inactivity, with mandatory re-authentication after 24 hours. Accounts must lock for 15 minutes following five failed login attempts to deter brute-force attacks. Every device command must undergo syntax and authorization checks, with rate-limiting to 10 commands per minute per user. Security events such as login attempts, authentication failures, and privilege escalations should be logged with timestamps and user identifiers. MQTT communication between nodes must optionally support TLS 1.2 or higher with self-signed certificates to safeguard data in transit. Furthermore, the system must ensure complete local data privacy—no data is transmitted to external cloud services without explicit user consent.

### 6.5 Scalability Requirements
The architecture must scale efficiently as deployment expands. Each ESP32 hub should manage at least 10 ESP8266 nodes without degradation in throughput. The Room Database should store up to two years of aggregated data (approximately 50 MB) while maintaining sub-two-second query times. The system design must accommodate future expansion for multi-user households with role-based access control. The automation engine should process up to 20 simultaneous rules—including complex logical conditions—within 100 milliseconds. Historical data management must sustain performance consistency over multi-year data sets through proper indexing and efficient storage design.

### 6.6 Maintainability Requirements
Maintainability is achieved through clean architecture and documentation. The codebase shall follow the MVVM (Model-View-ViewModel) pattern, ensuring modular separation of concerns. Source code must include at least 80 percent inline documentation compliant with Kotlin/Java KDoc standards. All development activities should be tracked in a Git repository with meaningful commits and tagged releases. Structured logging at multiple severity levels (DEBUG, INFO, WARN, ERROR) must support effective troubleshooting. The ESP32 and ESP8266 firmware should support Over-the-Air (OTA) updates, enabling maintenance without physical access. Likewise, AI models must be replaceable through the admin panel without requiring application reinstallation, ensuring adaptability to new energy prediction algorithms.

### 6.7 Portability Requirements
The Android application must remain compatible across devices running Android 8.0 (API 26) through Android 14 and newer, verified through multi-version testing. Firmware developed for the ESP8266 platform must be portable among NodeMCU, Wemos D1 Mini, and ESP-12E modules with minimal reconfiguration. The Room Database must support standardized export and import formats such as SQLite backups and CSV files to facilitate migration and integration with other systems.

### 6.8 Availability Requirements
System availability focuses on continuous operation even under network constraints. Core features such as device control, cached data viewing, and rule execution must function offline without internet access.

## 7. External Interface Requirements
The OptiHome AI system interfaces with users, hardware devices, software components, and communication protocols to ensure seamless integration and operation.

### 7.1 User Interfaces
The Android application shall provide an intuitive user interface built with Jetpack Compose, adhering to Material Design 3 principles. Key screens include:
- Login/Register Screen: Email/password input, biometric prompt, validation feedback.
- Dashboard: Real-time energy metrics, device status, charts (daily/weekly/monthly).
- Device Management: Device discovery, manual addition, control widgets (sliders for brightness/speed).
- Automation Rules: IF-THEN rule builder with dropdowns for conditions/actions.
- AI Predictions: Forecast charts, recommendations list with accept/reject buttons.
- Settings: Profile config, notification preferences, electricity rates, export options.
- Admin Panel: System metrics, logs, OTA updates, audit export.
All interfaces shall support dark mode, landscape orientation, and accessibility features (TalkBack, high contrast).

### 7.2 Hardware Interfaces
- ESP32 Hub: WiFi (2.4GHz), UART for debugging, GPIO for status LEDs.
- ESP8266 Nodes: WiFi (2.4GHz), I2C for INA219/DHT22/PIR sensors, GPIO for MOSFET/relay control (PWM support).
- Sensors: INA219 (I2C, 0x40-0x4F), DHT22 (GPIO, 1-wire), PIR (GPIO, digital input).
- Power Supply: 5V 10A DC input to hub, distributed to nodes.
- Android Device: USB for debugging, WiFi for MQTT/mDNS.

### 7.3 Software Interfaces
- Android APIs: BiometricPrompt, Keystore, NotificationManager, Storage Framework.
- Libraries: TensorFlow Lite (model inference), Paho MQTT (Android client), SQLCipher (encryption), Room (ORM).
- ESP32 Firmware: uMQTTBroker (MQTT broker), ArduinoJson (parsing).
- ESP8266 Firmware: PubSubClient (MQTT client), DHT library, INA219 library.
- Database: SQLite via Room, encrypted with SQLCipher.

### 7.4 Communication Interfaces
- MQTT: Protocol v3.1.1, QoS 0/1, topics (home/sensor/{device}, home/control/{device}), keepalive 60s.
- mDNS: Service discovery (_optihome._tcp.local), multicast on 224.0.0.251:5353.
- WiFi: Local network, no internet required, optional TLS for MQTT.
- I2C: Sensor communication at 100kHz.
- JSON: Data format for MQTT payloads, API responses.

## 8. Assumptions and Dependencies
### Assumptions
- Users have Android devices meeting minimum specs (API 26+, 2GB RAM).
- Local WiFi network supports multicast and MQTT traffic.
- ESP32/ESP8266 firmware is pre-flashed and configured.
- Sensors are calibrated and connected correctly.
- Electricity rates are provided by users.
- No external cloud services are available or desired.

### Dependencies
- Android Studio Hedgehog 2023.1.1+ for development.
- Arduino IDE 2.2+ for ESP firmware.
- TensorFlow Lite models trained and quantized.
- Hardware components (ESP32, ESP8266, sensors) sourced from reliable suppliers.
- Git for version control.
- User permissions for storage, notifications, biometric.

## 9. Data Requirements
### Data Entities
- User: ID, email, password hash, name, preferences (JSON).
- Device: ID, name, IP, MAC, type, status, room.
- EnergyData: ID, device_id, timestamp, voltage, current, power, cost.
- HourlyAggregate: ID, device_id, hour, avg_power, total_energy.
- AIPrediction: ID, timestamp, forecast_data (JSON), accuracy.
- AutomationRule: ID, user_id, conditions (JSON), actions (JSON), priority.
- Notification: ID, user_id, type, message, timestamp, status.
- AuditLog: ID, user_id, action, details, timestamp.
- SystemHealthMetrics: ID, timestamp, metrics (JSON).

### Data Flow
- Sensor data → MQTT → Android → Room DB → UI/Dashboard.
- User input → Validation → DB → MQTT → Device.
- AI inference → Historical data → Predictions → DB → Notifications.

### Data Volume
- Raw data: 30 days (est. 10MB/device).
- Aggregates: 2 years (est. 50MB total).
- Logs: 1 year (est. 20MB).

## 10. Acceptance Criteria
The OptiHome AI system shall be considered complete and ready for deployment when all the following acceptance criteria are met:

### 10.1 Functional Acceptance Criteria
- **User Registration and Authentication**: Users can successfully register with email/password and log in via biometric authentication with 100% success rate.
- **Device Discovery and Integration**: System automatically discovers and integrates at least 10 ESP8266 nodes within 30 seconds on a local network.
- **Real-Time Energy Monitoring**: Energy data from INA219 sensors updates on the dashboard within 500ms with 99% accuracy.
- **AI Prediction Accuracy**: LSTM model achieves >70% prediction accuracy for 24-hour energy forecasts after 7 days of training data.
- **Automation Rules**: Users can create and execute up to 20 automation rules with 100% reliability in rule triggering.
- **Device Control**: MQTT commands execute device state changes within 2 seconds with acknowledgment.
- **Data Export**: Historical data exports in CSV/JSON format complete within 30 seconds for up to 2 years of data.
- **Admin Functions**: System health dashboard displays real-time metrics with <5% error margin.

### 10.2 Non-Functional Acceptance Criteria
- **Performance**: All operations meet specified latency requirements (AI inference <100ms, dashboard updates <500ms).
- **Reliability**: System maintains 99% uptime with graceful degradation during network failures.
- **Security**: All data encrypted with AES-256, no security vulnerabilities identified in penetration testing.
- **Usability**: SUS score >70, users complete key tasks within 10 minutes without documentation.
- **Scalability**: System handles 10 ESP8266 nodes without performance degradation.
- **Compatibility**: Works on Android 8.0+ devices and specified ESP hardware variants.

### 10.3 Testing Acceptance Criteria
- **Unit Test Coverage**: >80% code coverage for Android and ESP firmware.
- **Integration Testing**: All MQTT communications and sensor integrations pass 100% of tests.
- **User Acceptance Testing**: Beta users report >90% satisfaction with core features.
- **Performance Testing**: System handles peak loads (50 MQTT messages/second) without failures.
- **Security Testing**: Penetration testing identifies no critical vulnerabilities.

### 10.4 Documentation Acceptance Criteria
- **SRS Completeness**: All IEEE 830-1998 requirements covered with detailed specifications.
- **User Manual**: Complete user guide with screenshots and troubleshooting sections.
- **Technical Documentation**: API documentation, firmware guides, and deployment instructions.
- **Test Reports**: Comprehensive test results with defect tracking and resolution status.

## 11. Testing Requirements
This section outlines the testing strategy and requirements for the OptiHome AI system to ensure quality, reliability, and compliance with specifications.

### 11.1 Testing Strategy
The testing approach follows a comprehensive strategy combining automated and manual testing methods across multiple levels.

### 11.2 Unit Testing Requirements
- **Android Unit Tests**: Use JUnit 5 and Mockito for testing ViewModels, Use Cases, and Repository classes.
- **ESP Firmware Tests**: Arduino unit tests for sensor reading functions and MQTT communication.
- **Coverage Requirements**: Minimum 80% code coverage for critical components.
- **Test Data**: Use mock data for sensors and network responses.

### 11.3 Integration Testing Requirements
- **MQTT Communication**: Test message publishing/subscribing between Android, ESP32, and ESP8266.
- **Sensor Integration**: Verify I2C communication with INA219, DHT22, and PIR sensors.
- **Database Integration**: Test Room database operations with SQLCipher encryption.
- **AI Model Integration**: Validate TensorFlow Lite model loading and inference.

### 11.4 System Testing Requirements
- **End-to-End Scenarios**: Complete user workflows from registration to device control.
- **Performance Testing**: Load testing with 10 concurrent devices and peak message rates.
- **Compatibility Testing**: Test across Android API 26-34 and different ESP8266 variants.
- **Network Testing**: Validate operation under various WiFi conditions and offline scenarios.

### 11.5 User Acceptance Testing Requirements
- **Beta Testing**: 20+ users test system in real home environments.
- **Usability Testing**: SUS surveys and task completion time measurements.
- **Feature Validation**: Verify all functional requirements are met.
- **Regression Testing**: Ensure new features don't break existing functionality.

### 11.6 Security Testing Requirements
- **Penetration Testing**: External security audit for vulnerabilities.
- **Encryption Validation**: Verify AES-256 implementation and key management.
- **Authentication Testing**: Test biometric and password authentication mechanisms.
- **Data Privacy**: Ensure no data leakage to external services.

### 11.7 Performance Testing Requirements
- **Latency Testing**: Measure response times for all critical operations.
- **Load Testing**: Test system under maximum device count and message throughput.
- **Battery Testing**: Monitor Android battery consumption during AI inference.
- **Memory Testing**: Validate memory usage on constrained ESP8266 devices.

### 11.8 Test Environment Requirements
- **Development Environment**: Local WiFi network with ESP32 hub and 3 ESP8266 nodes.
- **Staging Environment**: Mirror production setup with additional monitoring tools.
- **Production Environment**: Real home setup with full device complement.

### 11.9 Test Automation
- **CI/CD Integration**: Automated tests run on every code commit.
- **Test Frameworks**: Espresso for Android UI tests, Arduino Test for firmware.
- **Reporting**: Automated test reports with defect tracking integration.

## 12. Project Management
### 12.1 Team Roles and Responsibilities
- **Syed Rizwan Ali Naqvi (Project Lead)**: Overall project coordination, Android app development, AI integration, stakeholder communication, final delivery.
- **Wanya Kamran Qureshi (IoT Specialist)**: ESP32/ESP8266 firmware development, hardware integration, IoT protocol implementation, system testing.
- **Ishna Zakaullah (UI/UX & QA Lead)**: User interface design, user experience optimization, documentation, quality assurance, user acceptance testing.
- **Mam Hafsa Saleem (Supervisor)**: Academic guidance, progress reviews, requirement validation, final evaluation.
- **Dr. Muhammad Shoaib & Sir Asim Noon (Co-Supervisors)**: Technical oversight, architecture reviews, industry best practices guidance.

### 12.2 Risk Management
#### Identified Risks and Mitigation Strategies
- **Hardware Failure**: Risk of ESP32/ESP8266 board failures during development.
  - Mitigation: Maintain spare components, implement hardware abstraction layers, regular backups.
- **Network Connectivity Issues**: Unreliable WiFi affecting MQTT communication.
  - Mitigation: Implement robust reconnection logic, offline mode capabilities, network diagnostics.
- **Security Vulnerabilities**: Potential data breaches or unauthorized access.
  - Mitigation: Regular security audits, encryption implementation, secure coding practices.
- **Scope Creep**: Addition of unplanned features affecting timeline.
  - Mitigation: Strict change control process, requirement prioritization, weekly scope reviews.
- **Team Availability**: Illness or scheduling conflicts impacting development.
  - Mitigation: Cross-training team members, maintain detailed documentation, contingency planning.
- **AI Model Accuracy**: Insufficient prediction accuracy affecting core functionality.
  - Mitigation: Extensive model training and validation, fallback mechanisms, continuous improvement.
- **Integration Challenges**: Compatibility issues between Android, ESP32, and ESP8266 components.
  - Mitigation: Early integration testing, standardized protocols, modular architecture.

#### Risk Monitoring and Control
- Weekly risk assessment meetings.
- Risk register maintained and updated regularly.
- Contingency plans developed for high-impact risks.

### 12.3 Quality Assurance
#### Quality Standards
- **Code Quality**: Follow Kotlin/Java best practices, MVVM architecture, 80%+ documentation.
- **Security Standards**: OWASP Mobile Top 10 compliance, AES-256 encryption, secure key management.
- **Performance Standards**: Meet all specified latency and throughput requirements.
- **Usability Standards**: Material Design 3 compliance, WCAG 2.1 AA accessibility.

#### Quality Control Processes
- **Code Reviews**: Mandatory peer reviews for all code changes via Git pull requests.
- **Automated Testing**: CI/CD pipeline with unit and integration tests.
- **Static Analysis**: SonarQube for code quality metrics, security vulnerability scanning.
- **Documentation Reviews**: Regular SRS and technical documentation updates.
- **User Feedback**: Beta testing and user acceptance testing cycles.

#### Quality Metrics
- Test coverage >80%
- Zero critical security vulnerabilities
- SUS score >70
- Performance requirements met in 100% of tests
- Defect density <0.5 per KLOC

## 13. Gantt Chart
The Gantt chart below illustrates the detailed project timeline, tasks, durations, and dependencies for the OptiHome AI project. The project spans 15 weeks from November 2024 to February 2025, with clear milestones and deliverables.

### Project Timeline Overview
- **Total Duration**: 15 weeks (November 4, 2024 - February 15, 2025)
- **Total Effort**: ~480 man-hours
- **Key Milestones**:
  - SRS Completion: Week 2
  - Android Prototype: Week 6
  - ESP Firmware Complete: Week 8
  - System Integration: Week 10
  - Testing Complete: Week 14
  - Final Delivery: Week 15

### Detailed Gantt Chart

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **Planning Phase (Weeks 1-2)** | | | | | | |
| P1 | Project initiation and requirement gathering | 1 | 1 | All | - | Initial requirements document |
| P2 | SRS documentation | 1 | 2 | Ishna | P1 | Complete SRS v1.0 |
| P3 | Technology research and feasibility study | 1 | 1 | Rizwan, Wanya | - | Technology evaluation report |
| P4 | Project planning and risk assessment | 2 | 1 | All | P1-P3 | Project plan, risk register |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **Design Phase (Weeks 3-4)** | | | | | | |
| D1 | System architecture design | 3 | 1 | Rizwan | P2 | Architecture diagrams |
| D2 | UI/UX mockups and wireframes | 3 | 2 | Ishna | P2 | UI mockups, user flows |
| D3 | Database schema design | 3 | 1 | Rizwan | P2 | ER diagrams, schema docs |
| D4 | AI model design and requirements | 4 | 1 | Rizwan | D1 | AI model specifications |
| D5 | Hardware design and pin mapping | 4 | 1 | Wanya | D1 | Hardware schematics |
| D6 | Communication protocol design | 4 | 1 | Wanya | D1 | MQTT topic structure, APIs |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **Development Phase (Weeks 5-12)** | | | | | | |
| **Android Development (Weeks 5-10)** | | | | | | |
| A1 | Android project setup and architecture | 5 | 1 | Rizwan | D1-D3 | Base Android project |
| A2 | Authentication module (Registration/Login) | 5 | 2 | Rizwan | A1 | Auth UI and logic |
| A3 | Device discovery and management | 6 | 2 | Rizwan | A1, D6 | Device discovery UI |
| A4 | Real-time dashboard development | 7 | 2 | Rizwan | A3 | Dashboard with charts |
| A5 | Automation rules interface | 8 | 2 | Rizwan | A4 | Rule builder UI |
| A6 | AI prediction integration | 9 | 2 | Rizwan | A4, D4 | Prediction UI and logic |
| A7 | Settings and admin panel | 10 | 1 | Rizwan | A1-A6 | Settings screens |
| A8 | UI polishing and Material Design | 10 | 1 | Ishna | A2-A7 | Final UI/UX |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **IoT Development (Weeks 5-10)** | | | | | | |
| I1 | ESP32 hub setup and MQTT broker | 5 | 2 | Wanya | D5, D6 | ESP32 firmware base |
| I2 | ESP8266 node firmware development | 6 | 3 | Wanya | I1, D5 | Node firmware v1.0 |
| I3 | Sensor integration (INA219, DHT22, PIR) | 7 | 2 | Wanya | I2 | Sensor reading functions |
| I4 | Device control implementation | 8 | 2 | Wanya | I3 | Relay/MOSFET control |
| I5 | OTA update mechanism | 9 | 1 | Wanya | I2-I4 | Firmware update system |
| I6 | Hardware testing and calibration | 10 | 1 | Wanya | I1-I5 | Tested hardware setup |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **AI Development (Weeks 7-9)** | | | | | | |
| AI1 | Data collection and preprocessing | 7 | 1 | Rizwan | A4 | Training data pipeline |
| AI2 | LSTM model development and training | 8 | 2 | Rizwan | AI1 | Trained TFLite model |
| AI3 | Anomaly detection model | 9 | 1 | Rizwan | AI1 | Autoencoder model |
| AI4 | Peak hour detection model | 9 | 1 | Rizwan | AI1 | Classification model |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **Integration Phase (Weeks 11-12)** | | | | | | |
| INT1 | Android-IoT integration testing | 11 | 1 | Rizwan, Wanya | A8, I6 | Integrated system |
| INT2 | AI model integration and testing | 11 | 1 | Rizwan | AI2-AI4, INT1 | Working AI features |
| INT3 | End-to-end system testing | 12 | 1 | All | INT1, INT2 | Fully integrated system |
| INT4 | Performance optimization | 12 | 1 | Rizwan, Wanya | INT3 | Optimized system |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **Testing Phase (Weeks 13-14)** | | | | | | |
| T1 | Unit testing and code coverage | 13 | 1 | All | INT4 | Test reports |
| T2 | Integration and system testing | 13 | 1 | All | INT4 | System test results |
| T3 | Performance and security testing | 14 | 1 | Rizwan, Wanya | T1, T2 | Performance benchmarks |
| T4 | User acceptance testing | 14 | 1 | Ishna | T1-T3 | UAT feedback |
| T5 | Bug fixing and regression testing | 14 | 1 | All | T1-T4 | Final stable release |

| Task ID | Task Name | Start Week | Duration (Weeks) | Assigned To | Dependencies | Deliverables |
|---------|-----------|------------|------------------|-------------|--------------|--------------|
| **Deployment & Documentation (Week 15)** | | | | | | |
| DEP1 | Final documentation completion | 15 | 1 | Ishna | T5 | User manual, technical docs |
| DEP2 | Deployment preparation | 15 | 0.5 | All | T5 | Installation packages |
| DEP3 | Project presentation and demo | 15 | 0.5 | All | DEP1, DEP2 | Final presentation |

### Resource Allocation
- **Rizwan**: 60% Android development, 20% AI, 20% integration
- **Wanya**: 70% IoT firmware, 20% hardware, 10% testing
- **Ishna**: 50% UI/UX, 30% documentation, 20% QA/testing

### Critical Path
The critical path includes: P2 → D1 → A1 → A4 → AI2 → INT1 → INT3 → T5 → DEP3

### Monitoring and Control
- Weekly progress meetings every Friday
- Bi-weekly supervisor reviews
- Milestone reviews at end of each phase
- Risk assessment and mitigation planning

## 14. Glossary
This section defines key terms and acronyms used throughout the SRS document.

### Acronyms and Abbreviations
- **AES**: Advanced Encryption Standard
- **AI**: Artificial Intelligence
- **API**: Application Programming Interface
- **DC**: Direct Current
- **DHT22**: Digital Humidity and Temperature Sensor
- **ESP32**: Espressif Systems 32-bit microcontroller
- **ESP8266**: Espressif Systems WiFi microcontroller
- **GPIO**: General Purpose Input/Output
- **I2C**: Inter-Integrated Circuit communication protocol
- **INA219**: Texas Instruments current sensor IC
- **IoT**: Internet of Things
- **JWT**: JSON Web Token
- **KLOC**: Thousand Lines of Code
- **Kotlin**: Modern programming language for JVM
- **LSTM**: Long Short-Term Memory (neural network)
- **mDNS**: Multicast Domain Name System
- **MQTT**: Message Queuing Telemetry Transport
- **MVVM**: Model-View-ViewModel architecture pattern
- **OTA**: Over-The-Air firmware updates
- **PIR**: Passive Infrared sensor
- **PWM**: Pulse Width Modulation
- **QoS**: Quality of Service
- **RAM**: Random Access Memory
- **REST**: Representational State Transfer
- **Room**: Android ORM (Object-Relational Mapping) library
- **SQLCipher**: Encrypted SQLite database
- **SRS**: Software Requirements Specification
- **SUS**: System Usability Scale
- **TensorFlow Lite**: Lightweight ML framework for mobile/embedded
- **TFLite**: TensorFlow Lite
- **UI**: User Interface
- **UX**: User Experience
- **WCAG**: Web Content Accessibility Guidelines
- **WiFi**: Wireless Fidelity

### Technical Terms
- **Anomaly Detection**: Process of identifying unusual patterns in energy consumption data
- **Automation Rule**: User-defined conditional logic for device control (IF-THEN statements)
- **Biometric Authentication**: Security verification using fingerprint or facial recognition
- **Device Discovery**: Automatic detection of IoT devices on a network
- **Edge Computing**: Processing data near the source (on-device) rather than in the cloud
- **Energy Forecasting**: Prediction of future energy consumption using AI models
- **Heartbeat**: Periodic status messages sent by devices to indicate they are online
- **Load Shifting**: Moving energy-intensive tasks to off-peak hours to reduce costs
- **MQTT Broker**: Server that manages MQTT message routing between clients
- **Phantom Load**: Standby power consumption when devices appear off but still draw power
- **Real-time Monitoring**: Continuous tracking and display of current energy usage
- **Sensor Fusion**: Combining data from multiple sensors for better accuracy
- **Time-series Data**: Data points collected over time intervals

## 15. Appendices

### Appendix A: Use Case Diagram
```
[Use Case Diagram would be inserted here - ASCII art representation]

+-------------------+     +-------------------+     +-----------------------+
|       User        |     |      Admin        |     | TensorFlow Lite Engine|
+-------------------+     +-------------------+     +-----------------------+
          |                       |                       |
          |                       |                       |
    +-----+-----+            +----+----+            +-----+-----+
    |           |            |         |            |           |
    | Register  |            | Monitor |            | Generate  |
    | Account   |            | System  |            | Forecast  |
    +-----------+            +---------+            +-----------+
          |                       |                       |
          |                       |                       |
    +-----+-----+            +----+----+            +-----+-----+
    |           |            |         |            |           |
    | Biometric |            | Update  |            | Detect    |
    | Login     |            | Firmware|            | Anomalies |
    +-----------+            +---------+            +-----------+
          |                       |                       |
          |                       |                       |
    +-----+-----+            +----+----+            +-----+-----+
    |           |            |         |            |           |
    | Discover  |            | Export  |            |           |
    | Devices   |            | Logs    |            +-----------+
    +-----------+            +---------+
          |
          |
    +-----+-----+
    |           |
    | View Real-|
    | Time Data |
    +-----------+
          |
          |
    +-----+-----+
    |           |
    | Control   |
    | Devices   |
    +-----------+
```

### Appendix B: Database Schema
```sql
-- User table
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    display_name TEXT NOT NULL,
    preferences TEXT, -- JSON
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

-- Device table
CREATE TABLE devices (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    mac_address TEXT UNIQUE NOT NULL,
    ip_address TEXT,
    device_type TEXT NOT NULL,
    room TEXT,
    status TEXT DEFAULT 'offline',
    last_seen INTEGER,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Energy data table
CREATE TABLE energy_data (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    device_id INTEGER NOT NULL,
    timestamp INTEGER NOT NULL,
    voltage REAL NOT NULL,
    current REAL NOT NULL,
    power REAL NOT NULL,
    temperature REAL,
    humidity REAL,
    motion_detected INTEGER DEFAULT 0,
    FOREIGN KEY (device_id) REFERENCES devices(id)
);

-- Automation rules table
CREATE TABLE automation_rules (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    conditions TEXT NOT NULL, -- JSON
    actions TEXT NOT NULL, -- JSON
    priority INTEGER DEFAULT 1,
    enabled INTEGER DEFAULT 1,
    created_at INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- AI predictions table
CREATE TABLE ai_predictions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    timestamp INTEGER NOT NULL,
    forecast_data TEXT NOT NULL, -- JSON
    accuracy REAL,
    model_version TEXT
);

-- Notifications table
CREATE TABLE notifications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    type TEXT NOT NULL,
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    priority TEXT DEFAULT 'medium',
    read_status INTEGER DEFAULT 0,
    created_at INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Audit log table
CREATE TABLE audit_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    action TEXT NOT NULL,
    details TEXT,
    ip_address TEXT,
    timestamp INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Appendix C: MQTT Topic Structure
```
Base Topic: home/

Authentication Topics:
- home/auth/request/{device_id}
- home/auth/response/{device_id}

Sensor Data Topics:
- home/sensor/{room}/{device_id}/data
- home/sensor/{room}/{device_id}/status

Control Topics:
- home/control/{room}/{device_id}/command
- home/control/{room}/{device_id}/response

System Topics:
- home/system/{device_id}/heartbeat
- home/system/admin/metrics
- home/system/admin/logs

AI Topics:
- home/ai/prediction/request
- home/ai/prediction/response
- home/ai/anomaly/alert
```

### Appendix D: Hardware Pin Mapping
```
ESP32 Hub Pin Mapping:
- GPIO 2: Status LED
- GPIO 4: Debug UART TX
- GPIO 5: Debug UART RX
- GPIO 18: I2C SDA (for future expansion)
- GPIO 19: I2C SCL (for future expansion)
- GPIO 21: SPI MOSI (for future expansion)
- GPIO 22: SPI MISO (for future expansion)
- GPIO 23: SPI CLK (for future expansion)

ESP8266 Node Pin Mapping:
- GPIO 0: FLASH/Program button
- GPIO 2: Status LED
- GPIO 4: I2C SDA (INA219)
- GPIO 5: I2C SCL (INA219)
- GPIO 12: Relay/MOSFET control
- GPIO 13: PIR sensor input
- GPIO 14: DHT22 data pin
- GPIO 16: Deep sleep wake-up
```

### Appendix E: API Specifications
```
Authentication Endpoints:
POST /api/auth/register
POST /api/auth/login
POST /api/auth/biometric
POST /api/auth/logout

Device Management:
GET /api/devices
POST /api/devices/discover
PUT /api/devices/{id}
DELETE /api/devices/{id}

Energy Data:
GET /api/energy/realtime
GET /api/energy/history?start={timestamp}&end={timestamp}
POST /api/energy/export

Automation:
GET /api/rules
POST /api/rules
PUT /api/rules/{id}
DELETE /api/rules/{id}

AI Features:
GET /api/ai/prediction
GET /api/ai/anomalies
POST /api/ai/recommendations

Admin:
GET /api/admin/metrics
GET /api/admin/logs
POST /api/admin/firmware-update
```

### Appendix F: Test Cases Summary
| Test Case ID | Description | Type | Priority | Expected Result |
|--------------|-------------|------|----------|-----------------|
| TC-AUTH-001 | User registration with valid data | Functional | High | Account created successfully |
| TC-AUTH-002 | Biometric login | Functional | High | User authenticated via fingerprint |
| TC-IOT-001 | Device discovery via mDNS | Integration | High | ESP8266 nodes detected automatically |
| TC-IOT-002 | MQTT connection establishment | Integration | High | Persistent connection maintained |
| TC-EM-001 | Real-time energy data display | Functional | High | Data updates within 500ms |
| TC-EM-002 | Anomaly detection | Functional | Medium | Alerts triggered for >30% deviation |
| TC-AI-001 | 24-hour energy prediction | Functional | High | Forecast generated with >70% accuracy |
| TC-AUTO-001 | Rule-based device control | Functional | High | Device state changes on condition met |
| TC-NOTIF-001 | Energy alert notifications | Functional | High | Push notification within 10 seconds |
| TC-SEC-001 | Database encryption | Security | High | Data encrypted with AES-256 |
| TC-PERF-001 | AI inference latency | Performance | High | Inference completes in <100ms |
| TC-REL-001 | System uptime | Reliability | High | 99% uptime maintained |

## 16. References
[1] Espressif Systems. (2024). ESP32 Technical Reference Manual, Ver. 4.8. [Online]. Available: https://www.espressif.com/en/products/socs/esp32
[2] Espressif Systems. (2024). ESP8266 Technical Reference, Ver. 3.3. [Online]. Available: https://www.espressif.com/en/products/socs/esp8266
[3] Arduino. (2024). Arduino Core for ESP32 Documentation. [Online]. Available: https://docs.espressif.com/projects/arduino-esp32/
[4] Adafruit Industries. (2024). INA219 High Side DC Current Sensor Breakout. [Online]. Available: https://learn.adafruit.com/adafruit-ina219-current-sensor-breakout
[5] Google. (2024). TensorFlow Lite for Android Developer Guide. [Online]. Available: https://www.tensorflow.org/lite/android
[6] Android Developers. (2024). Room Persistence Library Documentation. [Online]. Available: https://developer.android.com/training/data-storage/room
[7] Android Developers. (2024). Jetpack Compose Documentation. [Online]. Available: https://developer.android.com/jetpack/compose
[8] JetBrains. (2024). Kotlin Programming Language Reference, Ver. 1.9. [Online]. Available: https://kotlinlang.org
[9] Eclipse Foundation. (2024). Paho Android MQTT Client Documentation. [Online]. Available: https://www.eclipse.org/paho/clients/android/
[10] Zetetic LLC. (2024). SQLCipher for Android Documentation. [Online]. Available: https://www.zetetic.net/sqlcipher/sqlcipher-for-android/
[11] OASIS. (2014). MQTT Version 3.1.1 Protocol Specification. [Online]. Available: https://mqtt.org/mqtt-specification/
[12] Google. (2024). Material Design 3 Guidelines. [Online]. Available: https://m3.material.io/
[13] IEEE Computer Society. (1998). IEEE Std 830-1998: Recommended Practice for Software Requirements Specifications. DOI: 10.1109/IEEESTD.1998.88286
[14] ISO/IEC/IEEE. (2018). ISO/IEC/IEEE 29148:2018 – Requirements Engineering. [Online]. Available: https://www.iso.org/standard/72089.html
[15] Zhou, B. et al. (2016). "Smart home energy management systems: Concept, configurations, and scheduling strategies," Renewable and Sustainable Energy Reviews, 61, 30–40. DOI: 10.1016/j.rser.2016.03.047
[16] Marinakis, V. et al. (2020). "From big data to smart energy services: An application for intelligent energy management," Future Generation Computer Systems, 110, 572–586. DOI: 10.1016/j.fgcs.2018.04.062
[17] Mocnej, J. et al. (2018). "Decentralised IoT architecture for efficient resource utilisation," IFAC-PapersOnLine, 51(6), 168–173. DOI: 10.1016/j.ifacol.2018.07.149
[18] Sommerville, I. (2015). Software Engineering (10th ed.). Pearson Education. ISBN: 978-0133943030