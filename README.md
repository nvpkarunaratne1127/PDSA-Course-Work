# StockWise – Advanced Inventory & Stock Management System

A Java 17 desktop application built with Swing and MVC architecture for small retail businesses.

## Features
- Dashboard with product count, stock value, sales revenue and low-stock alerts
- Product management: add, update, delete and search
- Sales recording with automatic stock deduction
- Low-stock detection and restock request queue
- Sales-based demand prediction using a moving average
- Product performance analysis and inventory reports
- Local persistence using Java object serialization

## Data structures used
| Structure | Use |
|---|---|
| `HashMap<String, Product>` | Fast product lookup by product ID |
| `ArrayList<String>` | Stable inventory display order |
| `LinkedList<SaleTransaction>` | Chronological sales history |
| `Queue<RestockRequest>` (`ArrayDeque`) | FIFO replenishment requests |

## Algorithms implemented
1. Linear search – product name/category search
2. Binary search – product ID search on a sorted product list
3. Bubble sort – sort products by unit price
4. Selection sort – sort products by stock quantity
5. Merge sort – sort products by units sold
6. Low-stock detection – compare quantity with reorder level
7. FIFO queue processing – process restock requests in arrival order
8. Moving-average prediction – estimate demand from recent sales
9. Sales aggregation – calculate revenue and units sold per product
10. HashMap lookup – retrieve a product by ID

Sorting/search algorithms are implemented manually in `AlgorithmService`; Java's built-in sorting/search utilities are not used for those demonstrations.

## MVC structure
- `model/`: Product, SaleTransaction, RestockRequest, InventoryData
- `view/`: Swing user interface
- `controller/`: application operations and coordination
- `service/`: algorithms and business analysis
- `util/`: local data persistence

## Run in VS Code
1. Install JDK 17 or later.
2. Install the **Extension Pack for Java** in VS Code.
3. Open this folder in VS Code.
4. Open `src/main/java/com/stockwise/Main.java`.
5. Click **Run** above the `main` method.

Alternatively, from the project folder:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.stockwise.Main"
```
If you use the Maven command, add the exec plugin or run the Main class directly from VS Code. No external libraries are required.

## Data storage
The application creates `data/stockwise-data.ser` on first run. This file stores products, sales history and restock queue. Delete the `data` folder to reset the sample data.

## Notes for coursework
- The moving-average forecast is a simple educational estimate, not a guarantee of future demand.
- Binary search requires product IDs to be sorted first; the implementation sorts a copy before searching.
- The restock queue is FIFO. Priority-based supplier ordering can be added as a future enhancement.
