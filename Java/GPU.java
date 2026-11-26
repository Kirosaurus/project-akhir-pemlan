package Java;

public class GPU extends HardwareComponent {
    private Integer clock;
    private String busInterface;
    private Integer performanceTier;

    public GPU(String id, String name, String brand, String year, Integer price, Integer clock, String busInterface, Integer performanceTier) {
        super(id, name, brand, year, price);
        this.clock = clock;
        this.busInterface = busInterface;
        setPerformanceTier(performanceTier);
    }

    public Integer getClock(){
        return clock;
    }

    public void setClock(Integer clock){
        this.clock = clock;
    }

    public String getBusInterface(){
        return busInterface;
    }

    public void setBusInterface(String busInterface) {
        this.busInterface = busInterface;
    }

    public Integer getPerformanceTier(){
        return performanceTier;
    }

    public void setPerformanceTier(Integer performanceTier) {
    if (performanceTier == null || performanceTier < 1 || performanceTier > 5) {
        throw new IllegalArgumentException("Performance tier must be between 1 and 5");
    }
    this.performanceTier = performanceTier;
    
    }

    @Override 
    public String getSpecification(){
        return "ID: " + getId()
                + ", Name: " + getName()
                + ", Brand: " + getBrand()
                + ", Year: " + getYear()
                + ", Price: " + getPrice()
                + ", Clock: " + clock
                + " MHz, Bus Interface: " + busInterface
                + ", Performance Tier: " + performanceTier;
    }
    
    }