import java.util.HashMap;
import java.util.Map;

public class InMemoryDatabase<K, V> implements Database<K, V> {
    private final Map<K, V> store = new HashMap<>();

    @Override
    public V get(K key) {
        System.out.println("[DB] fetching key=" + key);
        return store.get(key);
    }

    @Override
    public void put(K key, V value) {
        System.out.println("[DB] writing key=" + key);
        store.put(key, value);
    }
}
