package Java;

public class Motherboard extends HardwareComponent{
    private String socket;
    private String GPUsocket;
    private String ramType;
    private Boolean haveWIFI;

    public Motherboard(String id, String name, String brand, String year, Integer price, String CPUsocket, String GPUsocket, String RAMsocket, Boolean haveWIFI) {
        super(id, name, brand, year, price);
        this.socket = CPUsocket;
        this.GPUsocket = GPUsocket;
        this.ramType = RAMsocket;
        this.haveWIFI = haveWIFI;
    }

    public String getCPUsocket() {
        return socket;
    }

    public void setCPUsocket(String CPUsocket) {
        this.socket = CPUsocket;
    }

    public String getGPUsocket() {
        return GPUsocket;
    }

    public void setGPUsocket(String GPUsocket) {
        this.GPUsocket = GPUsocket;
    }

    public String getRAMsocket() {
        return ramType;
    }

    public void setRAMsocket(String RAMsocket) {
        this.ramType = RAMsocket;
    }

    public Boolean getHaveWIFI() {
        return haveWIFI;
    }

    public void setHaveWIFI(Boolean haveWIFI) {
        this.haveWIFI = haveWIFI;
    }

    @Override 
    public String getSpecification(){
        return "ID: " + getId()
                + ", Name: " + getName()
                + ", Brand: " + getBrand()
                + ", Year: " + getYear()
                + ", Price: " + getPrice()
                + ", CPU Socket: " + socket
                + ", GPU Socket: " + GPUsocket
                + ", RAM Socket: " + ramType;
    }
}