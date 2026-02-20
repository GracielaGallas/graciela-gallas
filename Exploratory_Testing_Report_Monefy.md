{\rtf1\ansi\ansicpg1252\cocoartf2868
\cocoatextscaling0\cocoaplatform0{\fonttbl\f0\fswiss\fcharset0 Helvetica;}
{\colortbl;\red255\green255\blue255;}
{\*\expandedcolortbl;;}
\paperw11900\paperh16840\margl1440\margr1440\vieww11520\viewh8400\viewkind0
\pard\tx720\tx1440\tx2160\tx2880\tx3600\tx4320\tx5040\tx5760\tx6480\tx7200\tx7920\tx8640\pardirnatural\partightenfactor0

\f0\fs24 \cf0 # Exploratory Testing Report: Monefy (iOS)\
\
**Date:** February 19, 2026  \
**Tester:** Graciela Gallas\
**App Version:** Free Tier (iOS)  \
**Session Duration:**  around 2 Hours  \
\
---\
\
## 1. Exploratory Testing Charters\
\
| ID | Charter Goal | Scope |\
| :--- | :--- | :--- |\
| **ETC-01** | **UI/UX & Accessibility** | Test layout consistency, Dark Mode paywall, Font Scaling (Dynamic Type), and interface response to system changes. |\
| **ETC-02** | **Navigation & Data Filtering** | Verify the efficiency of dashboard filters (Day/Week/Month), sidebar navigation, and search capabilities. |\
| **ETC-03** | **Functional Logic & Math** | Validate the transaction lifecycle, internal transfers (Cash to Card), and the integrity of the built-in calculator. |\
| **ETC-04** | **Security & Robustness** | Assess data privacy (Task Manager masking), paywall enforcement, and app behavior during interruptions. |\
\
---\
\
## 2. Full Execution Log & Findings\
\
| ID | Category | Title | Given | When | Then | Status |\
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |\
| **1** | UI | Dashboard Category Interaction | I am on the main homepage | I tap a category icon (e.g., 'Cat') | App navigates to "New expense" with category pre-selected | **PASSED** |\
| **2** | UI | Max Value Entry | I am entering a transaction | I enter 99,999,999,999 | UI should not overlap; limit is maintained at 9 digits | **PASSED** |\
| **3** | UI | **Keyboard Overlay Leak** | I am on the "New expense" screen with "Add note" active | I tap the native keyboard area over the app's keypad | **The app registers numbers underneath the native keyboard** | **FAILED** |\
| **4** | UI | Empty State Dashboard | I have zero transactions | I view the radial chart | Chart is a neutral grey circle with 0.00 | **PASSED** |\
| **5** | UI | Dark Mode Toggle | I enable iOS Dark Mode | I open Monefy | App indicates Dark Mode is only for Premium users | **PASSED** |\
| **6** | UI | Sidebar Dismissal | I have the sidebar open | I tap the dimmed area on the right | Sidebar closes and return to homepage | **PASSED** |\
| **7** | UI | Note Field Emojis | I add a note using only emojis | I save the transaction | History list renders emojis correctly | **PASSED** |\
| **8** | UI | Icon Consistency | I look at the "Car" icon | I compare homepage to entry screen | Colors and style are identical | **PASSED** |\
| **9** | UI | Keypad Feedback | I tap number "5" | I watch the key | Key shows a visual highlight/press state | **PASSED** |\
| **10** | UI | Screen Rotation | I rotate the iPhone to Landscape | I am on homepage | App locks orientation to portrait (intended behavior) | **PASSED** |\
| **11** | UI | Font Scaling | I increase Dynamic Type to Max | I open Monefy | Labels do not cut off; layout adapts correctly | **PASSED** |\
| **12** | Nav | Check filter content | I am at homepage | I touch filter icon | Options (Day, Week, Month, etc.) are displayed | **PASSED** |\
| **13** | Nav | Sidebar Currency Label | I have EUR as active currency | I open the filter sidebar | "All accounts" header displays the EUR symbol | **PASSED** |\
| **14** | Nav | Search Functionality | I tap the search icon | I type a category name | Results filter transactions for that name | **PASSED** |\
| **15** | Nav | Daily View Filter | I select "Day" in filter | I view the dashboard | Only transactions from the current 24h appear | **PASSED** |\
| **16** | Nav | Account List View | I tap "Accounts" in sidebar | I view the list | Only "Cash" and "Payment Card" are active | **PASSED** |\
| **17** | Nav | Dashboard Transfer Nav | I tap left/right arrows on balance bar | I check the screen | App presents the transfer screen | **PASSED** |\
| **18** | Logic | Transaction Entry | I am on the main dashboard | I tap a category and enter a value | Balance updates immediately on the chart | **PASSED** |\
| **19** | Logic | Account Selection vs Currency | I am on "New expense" screen | I tap the currency symbol | App opens account selection (Cash/Card) | **PASSED** |\
| **20** | Logic | Transfer Source Validation | I am on the "New transfer" screen | I look at "From" and "To" fields | App clearly shows wallet type and currency | **PASSED** |\
| **21** | Logic | Delete Category | I am on the dashboard | I delete a category with data | App prompts to move data or warns of loss | **PASSED** |\
| **22** | Logic | Future Date Expense | I tap the date selector | I select a date in 2027 | Balance updates correctly according to that date | **PASSED** |\
| **23** | Logic | Self-Transfer | I am on transfer screen | I set "From" and "To" to "Cash" | App prevents transfer to the same account | **PASSED** |\
| **24** | Logic | Edit Existing Note | I have a transaction with a note | I edit the note and save | Change is reflected in the history | **PASSED** |\
| **25** | Logic | Past Date Entry | I select a date from last month | I add an expense | Dashboard reflects data in that specific month | **PASSED** |\
| **26** | Logic | Negative Balance | I have 0.00 balance | I add a 100.00 expense | Balance shows -100.00 in red text | **PASSED** |\
| **27** | Logic | Cancel Entry | I have data typed in | I tap "Cancel" | App returns to dashboard without saving | **PASSED** |\
| **29** | Logic | Transfer Flow | I am on "New transfer" screen | I select source and destination | Amount is moved between wallets accurately | **PASSED** |\
| **30** | Logic | Balance Button Toggle | I tap the "Balance" bar | I observe the screen | App details the current balance correctly | **PASSED** |\
| **31** | Logic | Leap Year Entry | I set the date to Feb 29th | I add a transaction | App accepts the date under February | **PASSED** |\
| **32** | Logic | Clear Input | I have "12345" entered | I tap backspace | App deletes one digit at a time correctly | **PASSED** |\
| **33** | Math | Calculator Logic | I am entering an amount | I enter "50 + 50 / 2 =" | Result is 75 (BODMAS logic) | **PASSED** |\
| **34** | Math | Division by Zero | I am in the calculator | I enter "10 / 0 =" | App clears input or prevents invalid calculation | **PASSED** |\
| **35** | Math | Floating Point Precision | I add multiple 0.01 entries | I check the total balance | Sum is exact without rounding errors | **PASSED** |\
| **36** | Math | Long Decimal Input | I am entering an amount | I try to enter 12.123456 | App restricts input to 2 decimal places | **PASSED** |\
| **37** | Math | Zero Value Transfer | I am on the transfer screen | I try to transfer "0" | App prevents/handles null transfer creation | **PASSED** |\
| **38** | Math | Balance Integrity | I add 100 income and 50 expense | I check the chart center | Total shows exactly "50.00" | **PASSED** |\
| **39** | Biz | Premium Paywall (Recurring) | I am on the Free version | I attempt to select "Every week" | App intercepts with Premium upgrade prompt | **PASSED** |\
| **40** | Biz | Paywall - New Category | I try to create a 16th category | I am a free user | App triggers the Premium upgrade screen | **PASSED** |\
| **41** | Biz | Paywall - Data Sync | I try to enable Dropbox sync | I am a free user | App shows Premium lock message | **PASSED** |\
| **42** | Rob | Data Persistence | I have a value entered | I switch apps and return | Drafted value and category are maintained | **PASSED** |\
| **43** | Rob | **Privacy (Task Manager)** | I have a balance shown | I enter the iOS App Switcher | **App preview is fully visible (not masked)** | **FAILED** |\
| **44** | Rob | Low Battery Warning | Saving during system alert | I dismiss the pop-up | Transaction is not lost | **PASSED** |\
| **45** | Rob | Multi-tap "Add" | I tap "Add" rapidly | I am saving an expense | Only one transaction is created | **PASSED** |\
| **46** | Rob | Airplane Mode Sync | Internet is OFF | I add 5 transactions | App saves locally and displays on chart | **PASSED** |\
| **47** | Rob | RAM Clearance | I leave app on entry screen | I open 10 other apps, then return | Data is maintained in the entry screen | **PASSED** |\
\
---\
\
## 3. Findings & Bug Reports\
\
### **BUG-01: Keyboard Overlay Leak (UI)**\
* **Priority:** High\
* **Observation:** The native iOS keyboard overlaps the app's numeric keypad. Taps on the native keyboard "leak" through to the app layer.\
* **Impact:** Corrupts transaction values during data entry.\
\
### **BUG-02: Privacy Masking Failure (Security)**\
* **Priority:** Critical\
* **Observation:** The app preview is not blurred or hidden in the iOS App Switcher.\
* **Impact:** Exposure of sensitive financial balances to unauthorized bystanders.\
\
---\
\
## 4. Prioritisation of Charters\
\
| Priority | Charter | Reason |\
| :--- | :--- | :--- |\
| **1. Critical** | **ETC-04 (Security)** | Privacy failure (ID 43) is a top-tier risk for fintech apps. |\
| **2. High** | **ETC-03 (Logic)** | Input corruption (ID 3) directly hinders the app's primary function. |\
| **3. Medium** | **ETC-02 (Nav)** | Core navigation and search are vital for user retention. |\
| **4. Low** | **ETC-01 (UI)** | Aesthetic options (Dark Mode) are secondary to functional math. |\
\
---\
\
## 5. Risks & Mitigations\
\
* **UI Interaction Conflict**: Implement a touch-blocking layer when the system keyboard is active to prevent input leakage.\
* **Sensitive Data Exposure**: Use a privacy overlay for the `applicationWillResignActive` event to mask the UI in background mode.\
* **Data Integrity**: Enforce integer-based calculations internally to prevent floating-point rounding errors.}