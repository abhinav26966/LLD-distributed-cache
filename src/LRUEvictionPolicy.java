import java.util.LinkedHashSet;

public class LRUEvictionPolicy<K> implements EvictionPolicy<K> {
    private final LinkedHashSet<K> order = new LinkedHashSet<>();

    @Override
    public void keyAccessed(K key) {
        order.remove(key);
        order.add(key);
    }

    @Override
    public void keyAdded(K key) {
        order.add(key);
    }

    @Override
    public void keyRemoved(K key) {
        order.remove(key);
    }

    @Override
    public K evictKey() {
        if (order.isEmpty()) return null;
        K lru = order.iterator().next();
        order.remove(lru);
        return lru;
    }
}
