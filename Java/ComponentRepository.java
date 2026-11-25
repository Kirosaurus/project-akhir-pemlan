package Java;
import java.util.*;
public class ComponentRepository<T extends HardwareComponent> {
    
    // Menampung data komponen dengan ID sebagai key (Map<String, T>)
    private final Map<String, T> components;
    public ComponentRepository() {
        this.components = new HashMap<>();
    }
    // Menambahkan komponen ke repository
    public void add(T component) {
        if (component != null) {
            components.put(component.getId(), component);
        }
    }
    // Mengambil komponen berdasarkan ID
    public T getById(String id) {
        return components.get(id);
    }
    // Mengambil semua komponen sebagai List untuk diolah dengan Stream API
    public List<T> getAll() {
        return new ArrayList<>(components.values());
    }
}