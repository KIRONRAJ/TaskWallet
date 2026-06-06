# Project Plan

Finalize Taskwallet by implementing a vibrant Glassmorphism UI, a comprehensive Financial Hub (Balances, Bills, Budget) with a hamburger menu, biometric security, data export (PDF/CSV), and entry editing. Enhance the Pantry system with locations and projections. Maintain high-energy colors and Material 3 adaptive layouts.

## Project Brief

# Project Brief: Taskwallet

Taskwallet is a premium, high-fidelity productivity and finance suite for Android and iOS. Built with a sleek Glassmorphism aesthetic, the app features frosted glass effects, vibrant gradients, and a high-energy color palette while maintaining a core light-green and orange motif. It provides a secure and automated ecosystem for managing personal finances and household inventory, delivering a visually engaging and professional user experience.

### Features
- **Interactive Glassmorphic Financial Hub**: A centralized dashboard accessible via a frosted-glass hamburger menu, featuring clickable analytics for **Balances**, **Bills**, and **Budgets** that allow for deep-dive transaction drilling.
- **Automated Pantry & Shopping Ecosystem**: A smart inventory system with location tracking (Fridge/Freezer/Cupboard) and price projection; it features automated stock updates and customizable expiry notifications with re-entry into the Shopping List.
- **Secure Smart Entry & Editing**: A frictionless record management system featuring full-screen bill scanning, recurring payment scheduling, and the ability to edit any existing income or expense entries.
- **Biometric Lock & Data Portability**: Integrated Fingerprint and Face ID security to protect sensitive financial data, paired with functionality to export detailed budget and bill summaries to PDF or CSV formats.
- **Drawer-Driven Adaptive Interface**: A state-driven UI utilizing the Compose Material Adaptive library to provide a seamless and premium multi-pane experience on tablets and foldables.

### High-Level Technical Stack
- **Language**: Kotlin
- **Framework**: Compose Multiplatform (CMP) for a shared, Glassmorphism-themed Material 3 frontend.
- **Navigation & Layout**: Jetpack Navigation 3 (state-driven) with a Modal Navigation Drawer and the Compose Material Adaptive library.
- **Persistence**: Room Database.
- **Security**: Biometric API integration for Fingerprint and Face ID.
- **Concurrency**: Kotlin Coroutines and Flow for scanning, analytics, and data export.
- **Hardware Integration**: Full-screen CameraX.
- **Alerts**: WorkManager, NotificationManager.

## Implementation Steps
**Total Duration:** 4h 58m 48s

### Task_1_Core_Foundation: Set up the core infrastructure including the minimalist card-based Material 3 theme (light-green and orange), edge-to-edge display, Room database, and Navigation 3 framework.
- **Status:** COMPLETED
- **Updates:** The coder_agent has successfully implemented the core foundation of Taskwallet.
- **Acceptance Criteria:**
  - Material 3 theme with minimalist card-based design and light-green/orange palette is implemented
  - Full edge-to-edge display is active
  - Room database is configured for Tasks, Expenses, and Shopping items
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 3h 59m 34s

### Task_2_Todo_Adaptive_Layout: Implement the adaptive To-Do list feature using a state-driven 2-pane layout and Room persistence, following the minimalist card UI style.
- **Status:** COMPLETED
- **Updates:** The coder_agent has implemented the adaptive To-Do list feature.
- **Acceptance Criteria:**
  - 2-pane layout adapts to different screen sizes
  - Tasks are displayed using rounded cards with soft shadows
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 3m 33s

### Task_3_Expense_and_Shopping: Develop the Expense Tracker with the orange FAB and minimalist dashboard, and the Shopping List with card-based organization.
- **Status:** COMPLETED
- **Updates:** The coder_agent has developed the Expense Tracker and Shopping List features.
- **Acceptance Criteria:**
  - Expense dashboard features monthly analytics cards and vibrant orange FAB
  - Shopping list uses rounded card items
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 4m 43s

### Task_4_Visual_Analytics_MultiWallet: Implement high-end visual analytics (Donut charts and progress rings) and the premium stacked card UI for multi-wallet support.
- **Status:** COMPLETED
- **Updates:** The coder_agent has successfully implemented high-end visual analytics and multi-wallet features.
- **Acceptance Criteria:**
  - Interactive Donut charts for expense categorization are functional
  - Visual progress rings for budget tracking (Actual vs Budget) are implemented
  - Stacked card UI for multiple wallets (Cash, Bank, etc.) is integrated
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 10m 4s

### Task_5_Bill_Scanning_Split_Dark: Integrate CameraX bill scanning with ML Kit OCR, implement the Split Bill tool, and ensure full Dark Mode support.
- **Status:** COMPLETED
- **Updates:** The coder_agent has successfully integrated bill scanning, split bill tool, and dark mode.
- **Acceptance Criteria:**
  - CameraX scanner with viewfinder overlay and ML Kit OCR for data extraction is functional
  - Split Bill tool for shared expenses is implemented
  - Full Dark Mode support is active across all application screens
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 5m 1s

### Task_6_Refine_SingleWallet_SmartEntry: Refine Taskwallet by removing the multi-wallet UI and focusing on a single unified expense tracker. Implement the smart dual-mode entry system (Scan with Camera or Manual Entry) with automatic categorization based on item names.
- **Status:** COMPLETED
- **Updates:** The coder_agent has refined Taskwallet to a single-wallet experience.
- **Acceptance Criteria:**
  - Multi-wallet UI is removed; dashboard is centered on a single wallet
  - Smart dual-mode entry (Scan vs Manual) is fully functional
  - Automatic categorization logic (e.g., 'Apple' -> Food) is implemented for all entry methods
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 5m 32s

### Task_7_Financial_Planner_Recurring: Implement the integrated financial planner (monthly selector, income tracking, balance rings) and the recurring payment system with due-date reminders.
- **Status:** COMPLETED
- **Updates:** The coder_agent has successfully implemented the integrated financial planner and recurring payment system.
- **Acceptance Criteria:**
  - Monthly selector and income tracking are functional on the dashboard
  - 'Remaining Balance' is calculated in real-time with visual progress rings
  - Recurring payments (fixed/variable) are tracked with due-date reminders
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 3m 50s

### Task_8_Entry_Pantry_Shopping: Upgrade to a full-screen bill scanner with quantity fields and implement the Advanced Pantry & Shopping System with inventory and quantity tracking.
- **Status:** COMPLETED
- **Updates:** The coder_agent has upgraded the entry and inventory systems.
- **Acceptance Criteria:**
  - Full-screen CameraX scanner for bills is implemented
  - Manual entry mode includes quantity fields
  - Purchased items increment Pantry stock; 'finished' items move back to Shopping List
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 7m 49s

### Task_9_Financial_Trends_Recurring_Scheduler: Implement Unified Financial Trends (weekly/monthly/yearly analytics) and the automated Recurring Payment Scheduler for weekly/monthly expenses.
- **Status:** COMPLETED
- **Updates:** The coder_agent has successfully implemented the Unified Financial Trends and Recurring Payment Scheduler.
- **Acceptance Criteria:**
  - Weekly, monthly, and yearly analytics trends are visible on the dashboard via interactive charts
  - Recurring payment scheduler is functional for automating weekly/monthly expenses
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 6m 39s

### Task_10_Glassmorphic_Hub_Pantry_Enhanced: Transition to a vibrant Glassmorphism UI and implement the interactive Financial Hub (Balances, Bills, Budget) with a Modal Navigation Drawer. Enhance the Pantry system with locations and projections.
- **Status:** COMPLETED
- **Updates:** The coder_agent has transitioned Taskwallet to a vibrant Glassmorphism UI and implemented the Financial Hub.
- Implemented a custom `GlassCard` and a vibrant multi-gradient background for the Glassmorphism look.
- Added a `ModalNavigationDrawer` (Hamburger menu) for accessing Balances, Bills, and Budgets.
- Balances screen includes account tracking with avatars and filters.
- Bills screen features a calendar-based overview.
- Budget screen includes interactive analytics with clickable charts.
- Pantry system now supports storage locations (Fridge/Freezer/Cupboard).
- Shopping List includes price projections based on historical data.
- Expiry system uses Material 3 DatePicker and allows user-defined alert timings.
- Project builds successfully.
- **Acceptance Criteria:**
  - Vibrant Glassmorphism theme (frosted glass, gradients) is implemented
  - Modal Navigation Drawer (Hamburger menu) provides access to Balances, Bills, and Budgets
  - Pantry items support storage locations (Fridge/Freezer/Cupboard) and price projections
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **Duration:** 12m 3s

### Task_11_Security_Export_Editing_Final: Implement biometric security (Fingerprint/Face ID), PDF/CSV data export, entry editing, and perform final stability and design verification.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Biometric lock protects financial data via Fingerprint or Face ID
  - Data export to PDF and CSV formats is functional
  - Existing income and expense entries can be edited
  - App is stable, builds pass, and all requirements are met
  - The implemented UI must match the design provided in C:/Users/PC/AndroidStudioProjects/Taskwallet/input_images/image_0.png
- **StartTime:** 2026-06-06 17:33:47 NZST

