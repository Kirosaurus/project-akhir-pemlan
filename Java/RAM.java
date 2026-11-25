package Java;

public class RAM extends HardwareComponent implements RGB{
    private String DDR;
    private String speedRam;

    public RAM(Integer id, String name, String brand, String year, Integer price, String DDR, String speedRam) {
        super(id, name, brand, year, price);
        this.DDR = DDR;
        this.speedRam = speedRam;
    }

    public String getDDR() {
        return DDR;
    }

    public void setDDR(String DDR) {
        this.DDR = DDR;
    }

    public String getSpeedRam() {
        return speedRam;
    }

    public void setSpeedRam(String speedRam) {
        this.speedRam = speedRam;
    }

    public String haveRGB(){
        return "This RAM have RGB";
    }
}