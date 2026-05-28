# Factory Management System

A Java Swing desktop application for managing factory operations, including production lines, tasks, inventory, users, and performance evaluations.

The project uses a simple file-based storage approach with text files, and organizes the application into models, views, and utility classes.

## Overview

The system provides two main user roles:

- `Manager`: manages production lines, modifies line status, and reviews production line performance.
- `Supervisor`: manages inventory and oversees production tasks.

After login, each role is directed to a separate interface with the actions available for that role.

## Main Features

- Role-based login for managers and supervisors.
- Production line management.
- Production line status updates.
- Production line performance tracking.
- Task creation and assignment to production lines.
- Automatic task progress updates for active production lines.
- Task cancellation.
- Inventory item management.
- Inventory search and filtering.
- Raw material selection while creating tasks.
- Inventory quantity deduction when tasks are created.
- Low-stock and empty-stock tracking.
- Production line evaluation and notes.
- Error logging to a text file.
- Auto-generated IDs for users, inventory items, production lines, and tasks.

## Main Modules

### Models

The `models` package contains the main data classes used by the system:

- `User`: stores user credentials, role, and full name.
- `InventoryItem`: represents an item in the factory inventory.
- `RawMaterial`: represents material usage for a production task.
- `ProductionLine`: represents a factory production line, its status, tasks, completion percentage, evaluation, and notes.
- `Task`: represents a production task with product details, quantity, client, dates, status, progress, production line, and raw materials.

### Views

The `views` package contains the Swing user interfaces:

- `LoginFrame`: handles user login and role selection.
- `ManagerMainFrame`: main dashboard for manager actions.
- `SupervisorMainFrame`: main dashboard for supervisor actions.
- `AddProductionLineFrame`: adds one or more production lines.
- `ModifyLineStatusFrame`: updates the status of a selected production line.
- `ProductionLinePerformanceFrame`: displays production line progress and completed task counts.
- `EvaluationFrame`: saves evaluations and notes for production lines.
- `ProductionLinesManagementFrame`: displays production tasks, filters tasks, opens task details, creates tasks, cancels tasks, and finds the most demanded product in a date range.
- `TaskCreationFrame`: creates tasks and deducts required raw materials from inventory.
- `TaskDetailsFrame`: displays full task details.
- `InventoryManagementFrame`: manages inventory records.
- `AddInventoryItemFrame`: adds new inventory items.
- `EditInventoryItemFrame`: edits existing inventory items.
- `ViewInventoryItemFrame`: displays inventory item details.

### Utilities

The `utils` package contains support classes for persistence and background operations:

- `DataManager`: central access point for working with users, inventory, production lines, and tasks.
- `FileStorageManager`: reads and writes application data to text files.
- `IdGenerator`: generates the next available ID for each entity type.
- `TaskProgressWorker`: updates task progress over time while the related production line is active.
- `DataRefreshService`: utility for scheduled UI refresh tasks.

## Data Storage

The project stores data in text files in the project root:

- `users.txt`: user accounts and roles.
- `inventory_items.txt`: inventory records.
- `production_lines.txt`: production line records.
- `tasks.txt`: production task records.
- `evaluations_log.txt`: saved production line evaluations and notes.
- `error.txt`: validation and runtime error logs.
- `sources.txt`: supplier/source data included with the project.

## Data Flow

1. The application starts from `Project_3_v2`.
2. `LoginFrame` authenticates users against `users.txt`.
3. The selected role opens either the manager or supervisor interface.
4. UI frames call `DataManager` for application operations.
5. `DataManager` delegates file operations to `FileStorageManager`.
6. Records are persisted in text files.
7. Task progress is updated by `TaskProgressWorker` when production lines are active.

## Notes

- The project is built as a Java Maven project.
- The user interface is implemented with Java Swing.
- The storage layer uses plain text files instead of a database.
- The project includes existing sample data in the text files.
- `ProductsDashboardFrame.java` is present as a commented-out dashboard draft and is not part of the active UI flow.

