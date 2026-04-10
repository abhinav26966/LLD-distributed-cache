public class DistributedCache<K, V> {
    private final DistributionStrategy<K, V> distributionStrategy;
    private final Database<K, V> database;

    public DistributedCache(DistributionStrategy<K, V> distributionStrategy, Database<K, V> database) {
        this.distributionStrategy = distributionStrategy;
        this.database = database;
    }

    public V get(K key) {
        CacheNode<K, V> node = distributionStrategy.selectNode(key);
        V value = node.get(key);
        if (value != null) {
            System.out.println("[CACHE HIT ] node=" + node.getNodeId() + " key=" + key);
            return value;
        }
        System.out.println("[CACHE MISS] node=" + node.getNodeId() + " key=" + key);
        value = database.get(key);
        if (value != null) node.put(key, value);
        return value;
    }

    public void put(K key, V value) {
        database.put(key, value);
        CacheNode<K, V> node = distributionStrategy.selectNode(key);
        node.put(key, value);
        System.out.println("[PUT       ] node=" + node.getNodeId() + " key=" + key);
    }
}
