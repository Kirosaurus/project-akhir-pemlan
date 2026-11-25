package Java;

public class Motherboard extends HardwareComponent{
    private String CPUsocket;
    private String GPUsocket;
    private String RAMsocket;

    public Motherboard(Integer id, String name, String brand, String year, Integer price, String CPUsocket, String GPUsocket, String RAMsocket) {
        super(id, name, brand, year, price);
        this.CPUsocket = CPUsocket;
        this.GPUsocket = GPUsocket;
        this.RAMsocket = RAMsocket;
    }

    public String getCPUsocket() {
        return CPUsocket;
    }

    public void setCPUsocket(String CPUsocket) {
        this.CPUsocket = CPUsocket;
    }

    public String getGPUsocket() {
        return GPUsocket;
    }

    public void setGPUsocket(String GPUsocket) {
        this.GPUsocket = GPUsocket;
    }

    public String getRAMsocket() {
        return RAMsocket;
    }

    public void setRAMsocket(String RAMsocket) {
        this.RAMsocket = RAMsocket;
    }
}