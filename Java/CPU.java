package Java;

public class CPU extends HardwareComponent{
    private Integer clock;
    private String socket;
    private Integer performanceTier;

    public CPU(String id, String name, String brand, String year, Integer price, Integer clock, String socket, Integer performanceTier) {
        super(id, name, brand, year, price);
        this.clock = clock;
        this.socket = socket;
        this.performanceTier = performanceTier;
    }

    public Integer getClock(){
        return clock;
    }

    public void setClock(Integer clock){
        this.clock = clock;
    }

    public String getSocket(){
        return socket;
    }

    public void setSocket(String socket){
        this.socket = socket;
    }

    @Override 
    public String getSpecification(){
        return "ID: " + getId()
                + ", Name: " + getName()
                + ", Brand: " + getBrand()
                + ", Year: " + getYear()
                + ", Price: " + getPrice()
                + ", Clock: " + clock
                + " MHz, Socket: " + socket;
    }
}