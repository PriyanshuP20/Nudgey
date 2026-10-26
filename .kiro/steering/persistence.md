---
inclusion: fileMatch
fileMatchPattern: "**/core/database/**,**/core/data/**"
---
# Persistence Steering

Local storage is **SQLDelight**, owned by `:core:database`, accessed only through repositories in
`:core:data`.

## Rules

1. **Schema/queries live in** `core/database/src/commonMain/sqldelight/com/littlebridge/samplecodebase/core/database/*.sq`.
2. **Never instantiate a driver in a feature or repository.** Use the injected `PostDatabase`
   (`databaseModule` wires `DatabaseDriverFactory`).
3. **Reactive reads** expose `Flow`: `.asFlow().mapToList(dispatchers.io)` (as in
   `PostLocalDataSource.observePosts`).
4. **Writes** run on the IO dispatcher; bulk writes use a transaction.
5. **Migrations**: add a `*.sqm` file before changing a released schema; never edit an applied schema
   in place.
6. **Generated row types never leave `:core:data`.** Map them to domain entities in
   `core:data/mapper`.
7. **Repository is the only public surface.** Data sources are `internal` to `:core:data`.

## Adding a table + queries

```sql
-- :core:database — Order.sq
CREATE TABLE "order" (
    id INTEGER NOT NULL PRIMARY KEY,
    total REAL NOT NULL
);

selectAll:
SELECT * FROM "order" ORDER BY id;

insertOrder:
INSERT OR REPLACE INTO "order"(id, total) VALUES (?, ?);

deleteAll:
DELETE FROM "order";
```

```kotlin
// :core:data — reactive read + write
override fun observeOrders(): Flow<List<Order>> =
    database.orderQueries.selectAll()
        .asFlow()
        .mapToList(dispatchers.io)
        .map { rows -> rows.map { it.toDomain() } }

override suspend fun saveOrders(orders: List<Order>) = withContext(dispatchers.io) {
    database.orderQueries.transaction {
        orders.forEach { database.orderQueries.insertOrder(it.id, it.total) }
    }
}
```

## Anti-patterns

- ❌ `AndroidSqliteDriver(...)` / `NativeSqliteDriver(...)` outside `:core:database`.
- ❌ blocking DB calls on the main thread.
- ❌ exposing `Order` (generated row) from `:core:database` to features.
- ❌ changing `Post.sq` columns without a `.sqm` migration.
