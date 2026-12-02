# StockWise - Advanced Inventory & Stock Management System

A Java Swing desktop application for retail shops and small businesses.
Built with strict **MVC** separation. Requires **JDK 11+** (tested on 21).

## Run in VS Code
1. Install the **Extension Pack for Java** (Microsoft).
2. `File > Open Folder...` and choose this `InventorySystem` folder.
3. Open `src/inventory/Main.java` and click **Run** (above `main`), or press F5.

## Run from a terminal
Windows (PowerShell):
    dir src -Recurse -Filter *.java | % FullName > sources.txt
    javac -encoding UTF-8 -d out "@sources.txt"
    java -cp out inventory.Main

macOS / Linux:
    javac -encoding UTF-8 -d out $(find src -name "*.java")
    java -cp out inventory.Main

## Architecture (MVC)
| Layer       | Package                | Responsibility |
|-------------|------------------------|----------------|
| Model       | `inventory.model`      | Product, SaleRecord, RestockRequest, InventoryModel (data structures, Observer notifications) |
| View        | `inventory.view`       | Swing screens + custom-painted charts; no business logic |
| Controller  | `inventory.controller` | Validates input, calls algorithms, updates the model, raises alerts |
| Algorithms  | `inventory.algorithms` | Hand-written Searching, Sorting and Analytics |

Flow: user action -> View calls Controller -> Controller validates + updates Model ->
Model notifies listeners -> every View refreshes itself.

## Data structures
| Structure   | Used for |
|-------------|----------|
| HashMap     | Product lookup by ID in O(1) |
| ArrayList   | Inventory records (display, searching, sorting) |
| LinkedList  | Sales transaction history (newest first, O(1) insert at head) |
| Queue       | Restock requests, processed first-in-first-out |

## The 10 algorithms
| #  | Algorithm | Where you see it | Complexity |
|----|-----------|------------------|------------|
| 1  | Linear Search | Inventory > search by Name (partial match) | O(n) |
| 2  | Binary Search | Inventory > search by Product ID | O(log n) |
| 3  | Bubble Sort | Sort by price (early exit when sorted) | O(n^2) |
| 4  | Selection Sort | Sort by stock quantity | O(n^2) |
| 5  | Merge Sort | Best sellers, rankings in Reports | O(n log n) |
| 6  | Low Stock Detection | Dashboard "Needs Attention", alert badge | O(n) |
| 7  | FIFO Queue Processing | Restock Queue screen | O(1) per request |
| 8  | Moving Average Prediction | 3-month forecast and suggested reorder quantity | O(w) |
| 9  | Sales Analysis | Reports: revenue, share %, rank | O(n log n) |
| 10 | HashMap Lookup | Edit / delete / sell the selected product | O(1) |

Every search and sort shows its **comparison count** in the footer of the Inventory
screen so the algorithms' behaviour is visible, not hidden.

## Features and UX
- Dashboard: KPI cards, monthly sales chart, stock distribution donut, needs-attention list
- Inventory: live search, 6 sort modes, add / edit / delete, record sale, request restock
- Sales: point-of-sale form with live total, full transaction history
- Restock queue: auto-queue low stock, process next / all, completion log
- Reports: product performance table, forecast, summary dialog, CSV export
- Automatic low-stock notifications (banner + alert counter in the top bar)
- Input validation with plain-language messages; destructive actions ask for confirmation

## Extending the project
Persistence (file or database) can be added by saving/loading `InventoryModel`
in `Main` - no view or controller changes are required.
