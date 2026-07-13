# EV-Aware Constrained Shortest Path Navigation System

An advanced single-source shortest-path navigation simulator built in **Java** and **Swing**. Rather than calculating routes using raw distances, this engine overlays three physical decision layers: battery capacity limits (forcing charging stops), road type preferences (highways vs. local roads), and live traffic speed logs.

This project is specifically designed to showcase intermediate and advanced Data Structures and Algorithms (DSA) concepts in interviews, moving beyond simple textbook Dijkstra demos into **multi-objective resource-constrained shortest path problems (RCSPP)**.

---

## 🚀 Key Features

1. **EV Battery & Charging Constraints (Resource-Constrained Dijkstra):**
   * Computes shortest paths under a strict maximum battery capacity constraint.
   * If a road segment exceeds the remaining battery range, the system dynamically routes the vehicle through intermediate charging stations.
   * Leverages a **Pareto Frontier multi-label search** to avoid sub-optimal decisions that standard Dijkstra relaxation makes.

2. **Road Classification & Highway Preference:**
   * Nodes and links are mapped into `HIGHWAY`, `BYPASS`, and `LOCAL_STREET` categories.
   * Multi-objective weights change on the fly depending on user preferences (`FASTEST`, `HIGHWAY_PREFERRED`, or `ECO` balancing travel conditions).

3. **Live Telemetry & Traffic Speed Logs (Sliding Window):**
   * Every connection (edge) tracks its last 5 minutes of average vehicle speed using a double-ended queue (**`ArrayDeque`**).
   * Live traffic updates inject random speed reports, automatically adjusting the traffic cost multiplier and re-routing active requests away from congestion.

---

## 🛠️ Data Structures & Complexity Matrix

| Data Structure | Role in Project | Complexity | Key Alternative considered |
| :--- | :--- | :--- | :--- |
| **`HashMap<String, City>`** | Maps city identifiers to nodes for instant geographical coordinate and metadata retrieval. | Lookup: $O(1)$ | `ArrayList` (requires O(N) scan) |
| **`PriorityQueue<Label>`** | Min-Heap sorting active path search labels based on accumulated travel weight. | Push/Pop: $O(\log L)$ | `Unsorted Array` (requires O(N) lookup for min) |
| **`ArrayDeque<Integer>`** | Rolling sliding-window (size 5) storing speed telemetry records for edges. | Insertion/Eviction: $O(1)$ | `LinkedList` (higher memory overhead per node) |
| **`List<Label>` (Pareto)** | Maintains non-dominated frontiers at each city. Filters out sub-optimal options. | Verification: $O(F)$ | `TreeSet` (too complex for very small frontier sizes) |

### Algorithmic Complexity
* **Time Complexity:** Empirically close to $O(E \log V)$ for typical sparse road networks. In the worst-case scenario, the resource-constrained shortest path is weakly NP-hard, but Pareto dominance filtering restricts the frontier sizes ($F$) per node to a tiny fraction of states.
* **Space Complexity:** $O(V \cdot F + E)$ where $V$ is vertices, $E$ is edges, and $F$ is the maximum non-dominated labels retained per vertex.

---

## 🏗️ Architecture Design

The project strictly follows the **Separation of Concerns (MVC)** design pattern, matching the layout of real-world enterprise navigation systems:

```
navsim/
 ├── model/         <-- pure graph representations (City, Edge, Graph)
 ├── routing/       <-- pathfinding engines & preferences (Dijkstra, Labels)
 ├── traffic/       <-- telemetry updating service
 └── ui/            <-- Swing map rendering (MapPanel) and Form Controls
```

* **Frontend/Backend decoupling:** The `RoutingEngine` knows nothing about Swing components, and `MapPanel` knows nothing about pathfinding logic; it simply receives a `Label` collection and paints it.

---

## 💻 How to Compile and Run

Make sure you have Java Development Kit (JDK 8 or higher) installed on your system.

1. **Clone/Move to the project directory:**
   ```bash
   cd navsim
   ```

2. **Compile the packages:**
   ```bash
   javac -d bin src/navsim/Main.java src/navsim/model/*.java src/navsim/routing/*.java src/navsim/traffic/*.java src/navsim/ui/*.java
   ```

3. **Run the simulator:**
   ```bash
   java -cp bin navsim.Main
   ```

---

## 💡 Why standard Dijkstra fails with constraints
Standard Dijkstra assumes the "Subproblem Optimality" property: if the shortest path from $A$ to $C$ passes through $B$, then the sub-segment $A \rightarrow B$ must also be the shortest path from $A$ to $B$.

With a battery constraint, this fails. 
* Path 1 ($A \rightarrow B$): Distance = 40 km, Battery remaining = 10 km.
* Path 2 ($A \rightarrow B$): Distance = 50 km, Battery remaining = 100 km (took a detour to a charging station).

Standard Dijkstra would discard Path 2 because 50 km > 40 km. However, if the segment from $B \rightarrow C$ is 20 km long, Path 1 gets stranded (10 km < 20 km) while Path 2 successfully reaches the destination. 

Our **Multi-Label Pareto Frontier** solves this by keeping *both* labels active since neither dominates the other (Path 1 has better distance; Path 2 has better range).
