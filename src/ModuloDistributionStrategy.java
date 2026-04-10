import java.util.ArrayList;
import java.util.List;

public class ModuloDistributionStrategy<K, V> implements DistributionStrategy<K, V> {
    private final List<CacheNode<K, V>> nodes = new ArrayList<>();

    public ModuloDistributionStrategy(List<CacheNode<K, V>> initialNodes) {
        this.nodes.addAll(initialNodes);
    }

    @Override
    public CacheNode<K, V> selectNode(K key) {
        if (nodes.isEmpty()) throw new IllegalStateException("No cache nodes available");
        int idx = Math.floorMod(key.hashCode(), nodes.size());
        return nodes.get(idx);
    }

    @Override
    public void addNode(CacheNode<K, V> node) {
        nodes.add(node);
    }

    @Override
    public void removeNode(CacheNode<K, V> node) {
        nodes.remove(node);
    }
}
