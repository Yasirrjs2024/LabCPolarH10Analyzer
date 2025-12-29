# **Lab C - Workout Analyzer**

*Yasir Riyadh Jabbar / KTH*

## Lab C - Requirements Coverage
- ✔ Uses external API (Polar BLE SDK)
- ✔ Uses background processing & async streams
- ✔ Multiple UI screens with navigation
- ✔ Clear architecture (MVVM)
- ✔ Real-time data handling
- ✔ Hardware interaction (BLE sensors)

## What?

A mobile Android application that connects to Polar H10 chest strap and performs:

- Real-time heart rate monitoring
- RR interval analysis & HRV (RMSSD)
- ECG waveform visualization
- Motion tracking (accelerometer)
- Live physiological feedback during workouts

The app turns a mobile phone into a portable biometric monitoring system.

## Target Audience:
Athletes and fitness enthusiasts, Students learning mobile health technologies, Researchers studying heart rate variability, Developers interested in BLE & sensor fusion.

## Why?

- Educational Goals: Learn real-time Bluetooth Low Energy (BLE) communication. Handle asynchronous data streams efficiently. Design responsive UI for live biomedical data.
- Practical Motivation: Monitor training intensity and recovery. Combine heart activity and motion data. Useful for athletes, physiotherapy, and research.

## Key Features:

- Live Heart Rate (HR)
- RR-Interval & HRV (RMSSD) computation
- ECG waveform visualization
- Accelerometer (ACC) motion tracking
- Real-time charts and signal history
- Stable BLE connection handling
- Clean MVVM architecture<img 

## APIs and Technologies Used:

- Polar BLE SDK (RxJava-based)
- Android BLE framework
- Jetpack Compose (UI)
- Kotlin Coroutines & Flow
- MPAndroidChart (ECG, HR graphs)
- MVVM Architecture
- Android Lifecycle & ViewModel

## Architecture Overview
- Architecture: MVVM (Model–View–ViewModel)
- Data Flow: Polar Sensors → BLE → ViewModel → UI

<img width="200" height="400" alt="image" src="https://github.com/user-attachments/assets/bccad7c9-8d87-49bb-94bc-e70a9d56012c" />

## Data Processing & Analysis
- HR packets parsed from BLE stream
- RR intervals extracted and buffered
- RMSSD calculated for HRV analysis
- ECG samples rendered in real time
- Accelerometer data used for movement tracking

Formula Example: RMSSD = √mean(diff(RR)²)

## App Screenshots
<img width="1014" height="861" alt="image" src="https://github.com/user-attachments/assets/9fd235e3-69aa-4b63-8c50-3a79ffd9c2fe" />

## Conclusions
This project demonstrates a robust mobile application for real-time physiological monitoring using BLE-based wearable sensors. By integrating HR, ECG, and motion data within a scalable MVVM architecture, the system showcases how modern smartphones can function as portable biomedical analysis platforms. 
Future work may include cloud synchronization, intelligent analytics, and machine-learning–based activity recognition.

## What Makes It Special?
- Real-time biomedical data visualization
- Accurate HRV computation
- Multi-sensor fusion (HR, ECG, ACC)
- Robust BLE handling & reconnection logic
- Modular and extensible design

## References & Sources
- Polar SDK Documentation 
- Android Developer Documentation
- Scientific literature on HRV & ECG
- Course material






