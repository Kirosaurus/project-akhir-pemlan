package Java;

public abstract class HardwareComponent{
    private String id;
    private String name;
    private String brand;
    private String year;
    private Integer price;

    public HardwareComponent(String id, String name, String brand, String year, Integer price){
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.year = year;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public abstract String getSpecification();
}