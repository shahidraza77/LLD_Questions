# Parking Lot (LLD)

A thread-safe, multi-floor parking lot low-level design implemented in Java (JDK 14+).

## Features

- **Multi-floor parking** with per-floor spot management and availability tracking (`getAvailableCount`, `getAvailabilityByFloor`).
- **O(1) spot allocation and release** per floor using per-`SpotType` free spot queues (`EnumMap<SpotType, Deque<ParkingSpot>>`).
- **Pluggable spot allocation strategies** with optional spot upgrade compatibility (`BIKE → CAR → TRUCK`, `CAR → TRUCK`):
  - `LowestFloorFirstStrategy`
  - `MostAvailableFloorStrategy`
  - `NearestToEntryFloorStrategy`
- **Pluggable pricing strategy** (`HourlyPricingStrategy`: exact-second ceiling to the next hour, minimum 1-hour charge, negative-duration guard).
- **Validation & invariants**: rejects duplicate floor numbers, duplicate spot IDs per floor, floor-number mismatches, double-parking the same vehicle plate, invalid tickets, double exits, and `null`/blank inputs.
- **Deterministic time support** via optional `java.time.Clock` injection in `ParkingLot`.
- **Fine-grained concurrency** with per-floor locking and per-ticket exit synchronization.

## Package Structure

```text
ParkingLot/src/com/parking/lot/
├── ParkingMain.java                        # Demo driver
├── enums/
│   ├── PaymentMode.java                    # CASH, UPI, CARD
│   ├── PaymentStatus.java                  # SUCCESS, PENDING, FAILED
│   ├── SpotType.java                       # BIKE, CAR, TRUCK
│   ├── TicketStatus.java                   # ACTIVE, PAID, LOST
│   └── VehicleType.java                    # BIKE, CAR, TRUCK
├── model/
│   ├── ParkingFloor.java                   # Floor-scoped spots, O(1) free queues, floor lock
│   ├── ParkingSpot.java                    # Spot state (id, spotType, floorNumber, parkedVehicle)
│   ├── PaymentReceipt.java                 # Payment details (receiptId, ticketId, amount, mode, status, paidAt)
│   ├── Ticket.java                         # Entry ticket with floorNumber and entryTime
│   └── Vehicle.java                        # Vehicle plate and VehicleType
├── service/
│   └── ParkingLot.java                     # Coordinator / facade (park, calculateDue, payAndExit, availability)
└── strategy/
    ├── allocation/
    │   ├── SpotAllocationStrategy.java     # findAndReserve(Vehicle, List<ParkingFloor>)
    │   ├── SpotCompatibility.java          # Package-private vehicle-to-spot compatibility rules
    │   ├── LowestFloorFirstStrategy.java
    │   ├── MostAvailableFloorStrategy.java
    │   └── NearestToEntryFloorStrategy.java
    └── pricing/
        ├── PricingStrategy.java            # calculateAmount(Ticket, Instant)
        └── HourlyPricingStrategy.java
```

## Architecture

```mermaid
classDiagram
    class ParkingLot {
        -Map~Integer, ParkingFloor~ floors
        -Map~String, Ticket~ tickets
        -Set~String~ activePlates
        -SpotAllocationStrategy allocationStrategy
        -PricingStrategy pricingStrategy
        -Clock clock
        +addFloor(ParkingFloor)
        +addSpot(int, ParkingSpot)
        +parkVehicle(Vehicle) Ticket
        +calculateDue(String) int
        +payAndExit(String, PaymentMode) PaymentReceipt
        +getAvailableCount(SpotType) int
        +getAvailabilityByFloor() Map
    }
    class ParkingFloor {
        -int floorNumber
        -Map~String, ParkingSpot~ spotsById
        -Map~SpotType, Deque~ParkingSpot~~ freeSpotsByType
        +addSpot(ParkingSpot)
        +reserveSpot(SpotType, Vehicle) ParkingSpot
        +reserveSpot(List~SpotType~, Vehicle) ParkingSpot
        +releaseSpot(String) Vehicle
        +getAvailability() Map
    }
    class ParkingSpot
    class Ticket
    class Vehicle
    class PaymentReceipt
    class SpotAllocationStrategy {
        <<interface>>
        +findAndReserve(Vehicle, List~ParkingFloor~) ParkingSpot
    }
    class PricingStrategy {
        <<interface>>
        +calculateAmount(Ticket, Instant) int
    }

    ParkingLot --> ParkingFloor
    ParkingFloor --> ParkingSpot
    ParkingLot --> Ticket
    ParkingLot --> PaymentReceipt
    ParkingLot --> SpotAllocationStrategy
    ParkingLot --> PricingStrategy
    SpotAllocationStrategy <|.. LowestFloorFirstStrategy
    SpotAllocationStrategy <|.. MostAvailableFloorStrategy
    SpotAllocationStrategy <|.. NearestToEntryFloorStrategy
    PricingStrategy <|.. HourlyPricingStrategy
    ParkingSpot --> Vehicle
```

## Pricing Rates (`HourlyPricingStrategy`)

| Vehicle Type | Rate / Hour |
| :--- | :--- |
| `BIKE` | 10 |
| `CAR` | 20 |
| `TRUCK` | 50 |

- Duration is rounded **up** to the next full hour using exact seconds and nanoseconds.
- Minimum charge is **1 hour** (including 0-second stays).
- Throws `IllegalArgumentException` if `exitTime` is before `entryTime`.

## Concurrency & Thread Safety

- **Per-floor locking**: `ParkingFloor` methods are `synchronized`, so reservation (including fallback/upgrade spot types) and release are atomic per floor, and traffic on different floors does not contend.
- **Lot-level concurrent collections**:
  - `floors`: `ConcurrentSkipListMap<Integer, ParkingFloor>` (sorted by floor number).
  - `tickets`: `ConcurrentHashMap<String, Ticket>`.
  - `activePlates`: `ConcurrentHashMap.newKeySet()` prevents concurrent double-parking of the same plate and rolls back on failure.
- **Per-ticket synchronization**: `calculateDue` and `payAndExit` synchronize on the `Ticket` instance so concurrent exits cannot double-charge or double-release a spot.
- **Snapshot before sorting**: `MostAvailableFloorStrategy` snapshots `(floor, availableCount)` before sorting to prevent comparator violations under concurrent updates.
- **Deadlock-free lock order**: `parkVehicle` acquires one `ParkingFloor` lock at a time; `payAndExit` always acquires `Ticket` then `ParkingFloor`.

**Known caveats:**
- `ParkingSpot` itself relies on `ParkingFloor`'s lock; callers should not mutate a `ParkingSpot` directly after registering it.
- Cross-floor availability queries (`getAvailableCount`, `getAvailabilityByFloor`) are weakly consistent snapshots across floors.

## How to Compile & Run

From the repository root:

```bash
javac --release 14 -d out/production/ParkingLot \
  ParkingLot/src/com/parking/lot/*.java \
  ParkingLot/src/com/parking/lot/enums/*.java \
  ParkingLot/src/com/parking/lot/model/*.java \
  ParkingLot/src/com/parking/lot/service/*.java \
  ParkingLot/src/com/parking/lot/strategy/allocation/*.java \
  ParkingLot/src/com/parking/lot/strategy/pricing/*.java

java -cp out/production/ParkingLot com.parking.lot.ParkingMain
```

### Sample Output

```text
Initial availability: {1={BIKE=1, CAR=1, TRUCK=1}, 2={BIKE=1, CAR=2, TRUCK=0}}
Parked DL-01-1234 -> Floor: 1 Spot: C1
Parked DL-01-1235 -> Floor: 2 Spot: C1
Availability after parking 2 cars: {1={BIKE=1, CAR=0, TRUCK=1}, 2={BIKE=1, CAR=1, TRUCK=0}}
Total CAR spots free: 1
Due for DL-01-1234: 20
Paid. Receipt: <uuid> mode=UPI amount=20
Availability after DL-01-1234 exits: {1={BIKE=1, CAR=1, TRUCK=1}, 2={BIKE=1, CAR=1, TRUCK=0}}
Parked DL-01-1236 -> Floor: 1 Spot: C1
Paid. Receipt: <uuid> mode=CARD amount=20
Paid. Receipt: <uuid> mode=CASH amount=20
Final availability: {1={BIKE=1, CAR=1, TRUCK=1}, 2={BIKE=1, CAR=2, TRUCK=0}}
```

## Future Enhancements

- `PaymentProcessor` abstraction to handle `PaymentStatus.PENDING` / `FAILED` and a `PAYMENT_PENDING` ticket transition without holding locks across I/O.
- `TicketStatus.LOST` flow and penalty pricing.
- `Gate` modeling (passing entry gate to `parkVehicle`) and `DisplayBoard` observers per floor.
- Configurable pricing rates and JUnit test suite.

How They Differ

Dimension             │ ParkingLot Module                               │ REST API                         │ Spring Boot
───────────────────────┼─────────────────────────────────────────────────┼──────────────────────────────────┼──────────────────────────────────────────────────────────
What it is            │ Standalone Java domain & service library        │ An architectural style for       │ A Java framework for building production apps (often
│                                                 │ network communication over HTTP  │ REST APIs)
Entry point           │ main() method in                                │ HTTP endpoints (e.g., POST       │ @SpringBootApplication booting an embedded server
│ src/com/parking/lot/ParkingMain.java            │ /park, POST /tickets/{id}/exit)  │ (Tomcat/Netty)
How callers invoke it │ Direct Java method calls (lot.parkVehicle(car)) │ HTTP requests/responses (usually │ Managed via controllers (@RestController)
│                                                 │ JSON)                            │
Object wiring (DI)    │ Manual constructor injection: new               │ N/A (protocol style)             │ Automatic IoC container (@Service, @Component, @Bean)
│ ParkingLot(strategy, pricing)                   │                                  │
State & storage       │ In-memory (ConcurrentSkipListMap,               │ N/A                              │ Typically persistent (JPA/Hibernate + SQL/NoSQL DB,
│ ConcurrentHashMap) — lost when JVM exits        │                                  │ Redis)
Concurrency scope     │ Single JVM using synchronized & concurrent      │ Multiple concurrent HTTP clients │ Multiple threads and multiple instances (needs DB
│ collections                                     │                                  │ transactions/distributed locks)
Error handling        │ Throws Java exceptions (IllegalStateException,  │ HTTP status codes (400, 404,     │ Global exception handlers (@RestControllerAdvice)
│ IllegalArgumentException)                       │ 409, 500) + JSON errors          │
Dependencies          │ Zero external dependencies (plain JDK 14+)      │ HTTP client/server               │ Spring starters via Maven/Gradle
Lifecycle             │ Runs demo logic and exits                       │ Always-on network interface      │ Long-running server process
──────                                                                                                                                                                 
Where They Are Similar (Why It's Easy to Confuse Them)

This module already follows the same architectural principles used inside Spring Boot applications:

• Layered packages: enums, model, service, strategy mirror a typical Spring Boot service structure.
• Dependency Injection: src/com/parking/lot/service/ParkingLot.java receives SpotAllocationStrategy, PricingStrategy, and Clock through its constructor rather than    
creating them internally.
• Decoupled business rules: Core logic doesn't depend on I/O, making it easy to test or wrap later.
──────
How This Module Would Become a Spring Boot REST API

Think of ParkingLot as the core engine that would live inside a Spring Boot app:

• ParkingMain → @SpringBootApplication + a @RestController exposing HTTP routes (POST /parking/park, GET /parking/availability, POST /parking/exit/{ticketId}).        
• ParkingLot → @Service bean injected into the controller.
• LowestFloorFirstStrategy / HourlyPricingStrategy → @Component beans selected via configuration.
• In-memory maps in ParkingLot / ParkingFloor → database tables + Spring Data JPA repositories (replacing JVM locks with DB transactions/row locking for multi-instance
safety).
• Java exceptions → mapped to HTTP status codes via @RestControllerAdvice.

In Short

• ParkingLot module = What the system does (OOP design & business logic in plain Java).
• REST API = How external clients talk to it over HTTP.
• Spring Boot = The framework that wires it together, runs the HTTP server, connects to a database, and makes it production-ready.
