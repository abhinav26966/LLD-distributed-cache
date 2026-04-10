public interface DistributionStrategy<K, V> {
    CacheNode<K, V> selectNode(K key);
    void addNode(CacheNode<K, V> node);
    void removeNode(CacheNode<K, V> node);
}
