1. Users and authentication

Register and log in with a password. Hash it with MessageDigest (SHA-256 with a salt)
Roles: CUSTOMER, ADMIN.
Covers: classes, constructors, encapsulation, enums, String/StringBuilder, static vs instance, final, access modifiers, equals/hashCode/toString.

2. Account types

Abstract Account with SavingsAccount, CheckingAccount(overdraft limit).
Interfaces: InterestBearing, Withdrawable.
Covers: inheritance, abstract classes, interfaces (including default methods), polymorphism, method overriding/overloading, instanceof with pattern matching.

3. Core transactions

Deposit, withdraw, transfer between accounts, and balance inquiry.
Use BigDecimal for all money, with rounding modes.
Reject invalid input (negative amounts, insufficient funds) via custom exceptions: InsufficientFundsException and InvalidAmountException.
Covers: operators, control flow (if, switch expressions, loops), exceptions (checked vs unchecked, try/catch/finally), BigDecimal.

4. Transaction history

Every operation creates an immutable Transaction record (id, type, amount, timestamp, balance after).
Filter history by date range and type, sort by date or amount, and show the last N.
Covers: records, java.time (LocalDateTime, Duration), collections (List, Map, Set, Deque), Comparable/Comparator, arrays (for example a fixed-size recent-activity buffer, plus a 2D array for a monthly report grid).

5. Persistence

Save and load all data to JSON or CSV files with java.nio.file (Files, Path), using try-with-resources.
Optionally add Java serialization as a comparison, and an append-only audit log.
Covers: I/O and NIO, try-with-resources, IOException handling, Scanner, parsing and formatting.

6. Concurrency

Simulate multiple customers transacting at once using an ExecutorService.
Make balance updates thread-safe (synchronized or ReentrantLock), and show what goes wrong without it (a race condition test).
Add a scheduled job (ScheduledExecutorService) that applies monthly interest, and use ConcurrentHashMap and AtomicLong for ID generation.
Covers: threads, Runnable/Callable, Future/CompletableFuture, synchronization, atomics, concurrent collections, deadlock avoidance when transferring between two accounts.


