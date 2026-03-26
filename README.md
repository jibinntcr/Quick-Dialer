# Quick Dialer: Android Content Provider Case Study

This repository contains a functional Android application designed to demonstrate the implementation and usage of **Content Providers**. It focuses on interacting with the native Android **Contacts Provider** to fetch and display device contact information alongside prioritized sample data.

## 📱 Project Overview

The **Quick Dialer** app serves as a practical example to understand how Android components share data securely and structurally. The application demonstrates:
* Fetching data from a native system provider.
* Handling runtime permissions for sensitive user data.
* Using `ContentResolver` to query structured records.
* Efficient UI rendering using Jetpack Compose and `LazyColumn`.

## 🛠️ Key Architectural Concepts

This project implements the core pillars of the Android Content Provider framework:

### 1. The Content URI
The application uses a specific **Uniform Resource Identifier (URI)** to point to the system's contact data:
* **URI used:** `ContactsContract.CommonDataKinds.Phone.CONTENT_URI`.
* This URI tells the Android framework exactly which data set (the path) and which provider (the authority) to access.

### 2. The ContentResolver
The application acts as a client that interacts with the provider via the **ContentResolver**. 
* The `query()` method is used to read records.
* The request specifies the URI and the required columns (Projection), such as the Display Name and Phone Number.

### 3. Cursor & Resource Management
Data is returned as a **Cursor** object, which acts as a pointer to the result set.
* **Best Practice:** Cursors use system resources and must be closed after use to avoid memory leaks.
* This project utilizes the Kotlin `.use {}` extension to ensure the cursor is closed automatically after the data is processed.

## 🔐 Permissions & Security
Accessing contact information is a restricted operation in Android.
* **Manifest Declaration:** The app includes the `READ_CONTACTS` permission in the `AndroidManifest.xml`.
* **Runtime Request:** Since this involves sensitive data, the app explicitly requests user permission at runtime before the query is executed.

## 🚀 How to Use This Example
1.  **Clone the Repo:** `git clone https://github.com/[your-username]/quick-dialer.git`
2.  **Run on Emulator/Device:** Ensure you have at least a few contacts saved in the device's phonebook for the "real" data to appear.
3.  **Grant Permission:** When prompted, click **Allow** to let the app fetch data from the provider.
4.  **Observe the List:** The app will display the hardcoded samples followed by your real device contacts.
5.  **Action:** Tap any contact card to launch the system dialer with that number pre-filled using an `ACTION_DIAL` Intent.

---
**Course:** Software Development for Portable Devices (SDPD)  
**Instructor:** Jibin N.
