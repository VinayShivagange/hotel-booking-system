# How JPA @OneToMany with mappedBy Fetches Data

## Understanding the Relationship

```java
@Entity
public class Room {
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RoomHold> holds;
}

@Entity
public class RoomHold {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;
}
```

---

## How Data is Fetched

### **1. mappedBy = "room"**

The `mappedBy` attribute tells JPA:
- **The relationship is managed by the other side** (RoomHold entity)
- **RoomHold is the "owning side"** - it has the foreign key (`room_id`)
- **Room is the "inverse side"** - it doesn't have a join table or foreign key column

**What this means:**
- The `room_id` column in `room_holds` table is the foreign key
- JPA uses this foreign key to find related `RoomHold` records
- When you access `room.getHolds()`, Hibernate queries: `SELECT * FROM room_holds WHERE room_id = ?`

---

### **2. FetchType.LAZY**

**LAZY Loading:**
- Data is **NOT loaded** when the Room entity is fetched
- Data is loaded **only when you access** the `holds` property
- This is the default for `@OneToMany` relationships

**Example:**
```java
// Step 1: Fetch Room (holds NOT loaded)
Room room = roomRepository.findById(1L).orElse(null);
// SQL: SELECT * FROM rooms WHERE id = 1
// holds list is a proxy, not actual data

// Step 2: Access holds (NOW it loads)
List<RoomHold> holds = room.getHolds();
// SQL: SELECT * FROM room_holds WHERE room_id = 1
// Now holds contains actual data
```

---

## SQL Queries Generated

### **Scenario 1: Fetching Room Only**

```java
Room room = roomRepository.findById(1L).orElse(null);
```

**Generated SQL:**
```sql
SELECT 
    r.id, 
    r.room_number, 
    r.max_occupants, 
    r.hotel_id 
FROM rooms r 
WHERE r.id = 1;
```

**Result:**
- Room entity is loaded
- `holds` is a **Hibernate proxy** (not actual data)
- No query for RoomHold yet

---

### **Scenario 2: Accessing Holds (Lazy Loading Triggered)**

```java
Room room = roomRepository.findById(1L).orElse(null);
List<RoomHold> holds = room.getHolds(); // Lazy loading happens here
```

**Generated SQL:**
```sql
-- First query (from step 1)
SELECT * FROM rooms WHERE id = 1;

-- Second query (when holds is accessed)
SELECT 
    h.id,
    h.room_id,
    h.number_of_occupants,
    h.hold_start_time,
    h.hold_expiry_time,
    h.status
FROM room_holds h
WHERE h.room_id = 1;
```

**Result:**
- Hibernate detects access to `holds`
- Executes query to fetch related RoomHold records
- Populates the `holds` list

---

## How Hibernate Knows Which Records to Fetch

### **The mappedBy Mechanism:**

1. **RoomHold has the foreign key:**
   ```java
   @ManyToOne
   @JoinColumn(name = "room_id")  // This is the foreign key
   private Room room;
   ```

2. **Hibernate uses this foreign key:**
   - When you access `room.getHolds()`
   - Hibernate looks at RoomHold's `@JoinColumn(name = "room_id")`
   - Executes: `SELECT * FROM room_holds WHERE room_id = room.getId()`

3. **The relationship:**
   ```
   Room (id=1) ←─── room_id ─── RoomHold (room_id=1)
                    room_id ─── RoomHold (room_id=1)
                    room_id ─── RoomHold (room_id=1)
   ```

---

## Complete Example with SQL

```java
@Service
public class RoomService {
    
    @Autowired
    private RoomRepository roomRepository;
    
    public void demonstrateFetching() {
        // Step 1: Fetch Room
        Room room = roomRepository.findById(1L).orElse(null);
        
        // SQL Executed:
        // SELECT * FROM rooms WHERE id = 1
        
        // Step 2: Access holds (lazy loading)
        List<RoomHold> holds = room.getHolds();
        
        // SQL Executed:
        // SELECT * FROM room_holds WHERE room_id = 1
        
        // Step 3: Access each hold's properties
        for (RoomHold hold : holds) {
            System.out.println(hold.getNumberOfOccupants());
            // No additional queries needed (already loaded)
        }
    }
}
```

---

## N+1 Problem and Solutions

### **The Problem:**

```java
// Fetch all rooms
List<Room> rooms = roomRepository.findAll();
// SQL: SELECT * FROM rooms

// Access holds for each room
for (Room room : rooms) {
    List<RoomHold> holds = room.getHolds();
    // SQL: SELECT * FROM room_holds WHERE room_id = ?
    // This executes N times (once per room)!
}
```

**Total Queries:** 1 + N (N+1 problem)

---

### **Solution 1: EAGER Fetching (Not Recommended)**

```java
@OneToMany(mappedBy = "room", fetch = FetchType.EAGER)
private List<RoomHold> holds;
```

**Problem:**
- Loads holds even when not needed
- Can cause performance issues
- Still has N+1 problem with multiple rooms

---

### **Solution 2: JOIN FETCH (Recommended)**

```java
@Query("SELECT r FROM Room r JOIN FETCH r.holds WHERE r.id = :id")
Optional<Room> findByIdWithHolds(@Param("id") Long id);

@Query("SELECT DISTINCT r FROM Room r JOIN FETCH r.holds")
List<Room> findAllWithHolds();
```

**Generated SQL:**
```sql
SELECT 
    r.*,
    h.*
FROM rooms r
LEFT JOIN room_holds h ON r.id = h.room_id
WHERE r.id = 1;
```

**Benefits:**
- Single query
- No N+1 problem
- Loads data when needed

---

### **Solution 3: Entity Graph**

```java
@Entity
@NamedEntityGraph(
    name = "Room.withHolds",
    attributeNodes = @NamedAttributeNode("holds")
)
public class Room {
    // ...
}

// In Repository
@EntityGraph("Room.withHolds")
Optional<Room> findById(Long id);
```

---

### **Solution 4: Batch Fetching**

```java
@OneToMany(mappedBy = "room", fetch = FetchType.LAZY)
@BatchSize(size = 10)
private List<RoomHold> holds;
```

**How it works:**
- When accessing holds for multiple rooms
- Hibernate batches queries: `SELECT * FROM room_holds WHERE room_id IN (1, 2, 3, ...)`
- Reduces N+1 to fewer queries

---

## Practical Example in Your Code

### **Current Implementation:**

```java
// In HoldService.java
Room room = roomRepository.findByRoomIdAndHotelId(roomId, hotelId)
    .orElseThrow(...);

// At this point, room.holds is NOT loaded (LAZY)

// Check active holds
List<RoomHold> activeHolds = holdRepository.findActiveHoldsByRoomId(
    roomId, LocalDateTime.now());

// This uses a separate query, not room.getHolds()
// This is actually BETTER - avoids loading all holds
```

**Why this is good:**
- Doesn't load all holds (only active ones)
- Uses a custom query with conditions
- More efficient than `room.getHolds().stream().filter(...)`

---

## When Data is Actually Fetched

### **Timeline:**

```
1. Room entity loaded
   └─> holds = Proxy (not loaded)

2. Access room.getHolds()
   └─> Hibernate intercepts
   └─> Executes: SELECT * FROM room_holds WHERE room_id = ?
   └─> Populates holds list

3. Subsequent access to room.getHolds()
   └─> Returns cached list (no new query)
```

---

## Key Points

1. **mappedBy = "room"**:
   - Tells JPA: "RoomHold.room is the owning side"
   - Hibernate uses `room_id` foreign key to find related holds

2. **FetchType.LAZY**:
   - Data loaded on-demand when accessed
   - Saves memory and queries when not needed

3. **How it finds data**:
   ```sql
   SELECT * FROM room_holds 
   WHERE room_id = <room.id>
   ```

4. **Best Practice**:
   - Use LAZY fetching
   - Use JOIN FETCH or custom queries when you need the data
   - Avoid accessing lazy collections in loops (N+1 problem)

---

## Debugging: Enable SQL Logging

Add to `application.yml`:

```yaml
spring:
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true
```

This will show you exactly when and what SQL queries are executed!

---

*The `mappedBy` attribute creates a bidirectional relationship where Hibernate uses the foreign key on the owning side (RoomHold) to fetch related entities when the inverse side (Room) is accessed.*
