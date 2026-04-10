# Distributed Cache (LLD)

An in-memory distributed cache implementation in Java demonstrating clean
object-oriented design with pluggable distribution strategies and eviction
policies.

## Features

- Configurable number of cache nodes
- Pluggable distribution strategy (modulo, consistent hashing)
- Pluggable eviction policy (LRU, extensible to LFU/MRU)
- Write-through to an underlying database
- Cache-miss → DB fetch → populate cache flow

## Project Structure

```
distributed-cache/
├── src/
│   ├── Database.java                    # DB interface
│   ├── InMemoryDatabase.java            # Simple in-memory DB
│   ├── EvictionPolicy.java              # Eviction interface
│   ├── LRUEvictionPolicy.java           # LRU implementation
│   ├── CacheNode.java                   # Single cache node
│   ├── DistributionStrategy.java        # Distribution interface
│   ├── ModuloDistributionStrategy.java  # hash(key) % N
│   ├── ConsistentHashingStrategy.java   # Ring-based with vnodes
│   ├── DistributedCache.java            # Orchestrator
│   └── Main.java                        # Demo
└── README.md
```

## Class Diagram

```
                 ┌─────────────────────┐
                 │   DistributedCache  │
                 │─────────────────────│
                 │ - strategy          │───┐
                 │ - database          │──┐│
                 │ + get(key)          │  ││
                 │ + put(key, value)   │  ││
                 └─────────────────────┘  ││
                                          ││
            ┌─────────────────────────────┘│
            ▼                               ▼
  «interface»                         «interface»
  DistributionStrategy<K,V>           Database<K,V>
  + selectNode(key)                   + get(key)
  + addNode/removeNode                + put(key,value)
     ▲         ▲                         ▲
     │         │                         │
 Modulo    ConsistentHashing         InMemoryDatabase
 Strategy  Strategy
     │
     │ holds
     ▼
 ┌────────────────────┐       «interface»
 │     CacheNode      │──────▶ EvictionPolicy<K>
 │────────────────────│       + keyAccessed
 │ - nodeId, capacity │       + keyAdded
 │ - Map<K,V> store   │       + keyRemoved
 │ - evictionPolicy   │       + evictKey
 │ + get(key)         │             ▲
 │ + put(key, value)  │             │
 └────────────────────┘        LRUEvictionPolicy
                               (LFU/MRU pluggable)
```

## How It Works

### Distribution
`DistributedCache.get/put` asks the `DistributionStrategy` which `CacheNode`
owns a given key.

- **ModuloDistributionStrategy** — `floorMod(key.hashCode(), nodes.size())`
- **ConsistentHashingStrategy** — places virtual nodes on a `TreeMap` ring
  and selects the next clockwise node for a key's hash

Both satisfy the same interface, so `DistributedCache` is strategy-agnostic.

### Cache Miss Handling
1. `DistributedCache.get(key)` picks the node via the strategy
2. If the node has the value → cache hit, return it
3. Otherwise → fetch from `Database`, store in the node, return it

`put(key, value)` is write-through: it writes to the DB first, then to the
selected cache node.

### Eviction
Each `CacheNode` has a fixed capacity and delegates order tracking to its
`EvictionPolicy`. On insert, if `store.size() >= capacity`, the node asks the
policy for a key to evict and removes it from the value map.

`LRUEvictionPolicy` uses a `LinkedHashSet<K>`:
- `keyAccessed` removes and re-adds (moves to tail)
- `evictKey` returns the iterator head (the least-recently-used key)

The value map lives inside `CacheNode`; the policy only tracks keys, so
swapping to LFU/MRU never touches `CacheNode`.

## Extensibility

- **New distribution strategy** (rendezvous hashing, weighted sharding):
  implement `DistributionStrategy`. No changes to `DistributedCache` or
  `CacheNode`.
- **New eviction policy** (LFU, MRU, TTL): implement `EvictionPolicy` and
  inject per node. Different nodes can even use different policies.
- **Real network nodes**: replace `CacheNode` with an RPC-backed
  implementation behind the same interface. The orchestrator stays unchanged.
- **New database backend**: implement `Database` (Postgres, Redis, etc.).

## Assumptions

- Write-through writes: `put` updates the DB first, then the cache
- Single-threaded (production would need locking or concurrent collections)
- Nodes are in-process objects — no actual network layer
- Keys implement `hashCode` sensibly and are unique

## Build & Run

Requires Java 8 or higher.

```bash
mkdir -p out
javac -d out src/*.java
java -cp out Main
```

### Expected Output (abridged)

```
[DB] writing key=user:1
...
--- Reads (all miss → fetch from DB) ---
[CACHE MISS] node=node-1 key=user:1
[DB] fetching key=user:1
...
--- Re-read (should hit) ---
[CACHE HIT ] node=node-1 key=user:1
...
--- Swap to consistent hashing (same API) ---
[CACHE MISS] node=node-0 key=user:1
[node-0] evicted key=user:3
```
