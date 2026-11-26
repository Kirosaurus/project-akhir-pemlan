package Java;
import java.util.*;

public class ComponentRepository<T extends HardwareComponent> {

    private final Map<String, T> components;

    public ComponentRepository() {
        this.components = new HashMap<>();
    }

    public void add(T component) {
        if (component != null) {
            components.put(component.getId(), component);
        }
    }

    public T getById(String id) {
        return components.get(id);
    }

    public List<T> getAll() {
        return new ArrayList<>(components.values());
    }
}