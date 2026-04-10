import java.util.HashMap;
import java.util.Map;

public class CacheNode<K, V> {
    private final String nodeId;
    private final int capacity;
    private final Map<K, V> store = new HashMap<>();
    private final EvictionPolicy<K> evictionPolicy;

    public CacheNode(String nodeId, int capacity, EvictionPolicy<K> evictionPolicy) {
        this.nodeId = nodeId;
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
    }

    public String getNodeId() {
        return nodeId;
    }

    public V get(K key) {
        if (!store.containsKey(key)) return null;
        evictionPolicy.keyAccessed(key);
        return store.get(key);
    }

    public void put(K key, V value) {
        if (store.containsKey(key)) {
            store.put(key, value);
            evictionPolicy.keyAccessed(key);
            return;
        }
        if (store.size() >= capacity) {
            K evicted = evictionPolicy.evictKey();
            if (evicted != null) {
                store.remove(evicted);
                System.out.println("[" + nodeId + "] evicted key=" + evicted);
            }
        }
        store.put(key, value);
        evictionPolicy.keyAdded(key);
    }

    public boolean containsKey(K key) {
        return store.containsKey(key);
    }
}
