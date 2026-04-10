import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public class ConsistentHashingStrategy<K, V> implements DistributionStrategy<K, V> {
    private final int virtualNodesPerNode;
    private final SortedMap<Integer, CacheNode<K, V>> ring = new TreeMap<>();

    public ConsistentHashingStrategy(List<CacheNode<K, V>> initialNodes, int virtualNodesPerNode) {
        this.virtualNodesPerNode = virtualNodesPerNode;
        for (CacheNode<K, V> node : initialNodes) addNode(node);
    }

    @Override
    public CacheNode<K, V> selectNode(K key) {
        if (ring.isEmpty()) throw new IllegalStateException("No cache nodes available");
        int hash = key.hashCode();
        SortedMap<Integer, CacheNode<K, V>> tail = ring.tailMap(hash);
        int target = tail.isEmpty() ? ring.firstKey() : tail.firstKey();
        return ring.get(target);
    }

    @Override
    public void addNode(CacheNode<K, V> node) {
        for (int i = 0; i < virtualNodesPerNode; i++) {
            ring.put((node.getNodeId() + "#" + i).hashCode(), node);
        }
    }

    @Override
    public void removeNode(CacheNode<K, V> node) {
        for (int i = 0; i < virtualNodesPerNode; i++) {
            ring.remove((node.getNodeId() + "#" + i).hashCode());
        }
    }
}
