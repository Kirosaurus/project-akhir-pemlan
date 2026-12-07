package Java;

public class PCBuild {
    private CPU cpu;
    private RAM ram;
    private Motherboard motherboard;
    private GPU gpu;

    public PCBuild(CPU cpu, RAM ram, Motherboard motherboard, GPU gpu){
        this.cpu = cpu;
        this.ram = ram;
        this.motherboard = motherboard;
        this.gpu = gpu;
    }

    // Check compability of hardware
    public void checkCompability() throws NoCompatibleBuildException{
        if (cpu == null || motherboard == null || ram == null) {
            throw new NoCompatibleBuildException("Komponen utama (CPU, Motherboard, RAM) tidak boleh kosong!");
        }

        // Check compability between CPU & Motherboard
        if (!cpu.getSocket().equalsIgnoreCase(motherboard.getCPUsocket())) {
            throw new NoCompatibleBuildException(String.format(
                "Tidak Kompatibel: Socket CPU '%s' (%s) tidak cocok dengan Motherboard '%s' (%s)!",
                cpu.getName(), cpu.getSocket(),
                motherboard.getName(), motherboard.getCPUsocket()
            ));
        }

        // Check compability between RAM & Motherboard
        if (!ram.getDDR().equalsIgnoreCase(motherboard.getRAMsocket())) {
            throw new NoCompatibleBuildException(String.format(
                "Tidak Kompatibel: Jenis memori RAM '%s' (%s) tidak didukung oleh Motherboard '%s' (Mendukung: %s)!",
                ram.getName(), ram.getDDR(),
                motherboard.getName(), motherboard.getRAMsocket()
            ));
        }

        // Check compatibility between GPU & Motherboard. PCIe generations are
        // backward compatible, so a generation mismatch is still compatible.
        if (gpu != null && !isPcieCompatible(gpu.getBusInterface(), motherboard.getGPUsocket())) {
            throw new NoCompatibleBuildException(String.format(
                "Tidak Kompatibel: Interface GPU '%s' (%s) tidak cocok dengan slot Motherboard '%s' (%s)!",
                gpu.getName(), gpu.getBusInterface(),
                motherboard.getName(), motherboard.getGPUsocket()
            ));
        }
    }

    private boolean isPcieCompatible(String gpuInterface, String motherboardInterface) {
        if (gpuInterface == null || motherboardInterface == null) return false;
        String gpuNormalized = gpuInterface.replaceAll("\\s+", "").toLowerCase();
        String motherboardNormalized = motherboardInterface.replaceAll("\\s+", "").toLowerCase();
        return gpuNormalized.equals(motherboardNormalized)
                || (gpuNormalized.startsWith("pcie") && motherboardNormalized.startsWith("pcie"));
    }

    // Calculate total price of Hardware
    public Integer calculateTotalPrice(){
        Integer total = 0;
        if (cpu != null && cpu.getPrice() != null) total += cpu.getPrice();
        if (motherboard != null && motherboard.getPrice() != null) total += motherboard.getPrice();
        if (ram != null && ram.getPrice() != null) total += ram.getPrice();
        if (gpu != null && gpu.getPrice() != null) total += gpu.getPrice();
        return total;
    }

    // Summary
    public void displaySummary() {
        System.out.println("================== RINGKASAN RAKITAN PC ==================");
        System.out.println("CPU         : " + (cpu != null ? cpu.getName() + " (" + cpu.getSocket() + ")" : "-"));
        System.out.println("Motherboard : " + (motherboard != null ? motherboard.getName() + " (" + motherboard.getCPUsocket() + " / " + motherboard.getRAMsocket() + ")" : "-"));
        System.out.println("RAM         : " + (ram != null ? ram.getName() + " (" + ram.getDDR() + ")" : "-"));
        System.out.println("GPU         : " + (gpu != null ? gpu.getName() : "-"));
        System.out.println("----------------------------------------------------------");
        System.out.printf("Total Estimasi Harga: Rp %,d%n", calculateTotalPrice());
        System.out.println("==========================================================");
    }

    // Getter dan Setter
    public CPU getCpu() { return cpu; }
    public void setCpu(CPU cpu) { this.cpu = cpu; }
    public Motherboard getMotherboard() { return motherboard; }
    public void setMotherboard(Motherboard motherboard) { this.motherboard = motherboard; }
    public RAM getRam() { return ram; }
    public void setRam(RAM ram) { this.ram = ram; }
    public GPU getGpu() { return gpu; }
    public void setGpu(GPU gpu) { this.gpu = gpu; }
}
