package Java;

public class ComponentRepository {
    private Integer id;
    private String name;
    private String part;
    private String year;
    private Integer price;

    public ComponentRepository(Integer id, String name, String part, String year, Integer price){
        this.id = id;
        this.name = name;
        this.part = part;
        this.year = year;
        this.price = price;
    }
}