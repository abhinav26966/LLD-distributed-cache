import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Database<String, String> db = new InMemoryDatabase<>();
        db.put("user:1", "Alice");
        db.put("user:2", "Bob");
        db.put("user:3", "Charlie");
        db.put("user:4", "Diana");
        db.put("user:5", "Eve");

        int numNodes = 3;
        int capacityPerNode = 2;
        List<CacheNode<String, String>> nodes = new ArrayList<>();
        for (int i = 0; i < numNodes; i++) {
            nodes.add(new CacheNode<>("node-" + i, capacityPerNode, new LRUEvictionPolicy<>()));
        }

        DistributionStrategy<String, String> strategy = new ModuloDistributionStrategy<>(nodes);
        DistributedCache<String, String> cache = new DistributedCache<>(strategy, db);

        System.out.println("\n--- Reads (all miss → fetch from DB) ---");
        cache.get("user:1");
        cache.get("user:2");
        cache.get("user:3");

        System.out.println("\n--- Re-read (should hit) ---");
        cache.get("user:1");

        System.out.println("\n--- Writes ---");
        cache.put("user:6", "Frank");

        System.out.println("\n--- Force LRU eviction on a node ---");
        cache.get("user:4");
        cache.get("user:5");

        System.out.println("\n--- Swap to consistent hashing (same API) ---");
        DistributionStrategy<String, String> chStrategy =
                new ConsistentHashingStrategy<>(nodes, 100);
        DistributedCache<String, String> chCache = new DistributedCache<>(chStrategy, db);
        chCache.get("user:1");
        chCache.get("user:2");
    }
}
