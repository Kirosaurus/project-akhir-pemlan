package Java;

import org.jpl7.Query;
import org.jpl7.Term;
import java.nio.file.Path;
import java.util.Map;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        int opt, optComponent;
        String s;
        boolean is_running = true;

        // Variabel untuk menyimpan komponen yang sudah dipilih
        CPU selectedCpu = null;
        GPU selectedGpu = null;
        RAM selectedRam = null;
        Motherboard selectedMotherboard = null;

        // Repository komponen (isi sesuai data dari Prolog / sumber data kamu)
        ComponentRepository<CPU> cpuRepo = new ComponentRepository<>();
        ComponentRepository<GPU> gpuRepo = new ComponentRepository<>();
        ComponentRepository<RAM> ramRepo = new ComponentRepository<>();
        ComponentRepository<Motherboard> mbRepo  = new ComponentRepository<>();

        // Load Database dari Prolog
        // Harus dipanggil .hasSolution() agar query benar-benar dieksekusi ke SWI-Prolog
        String databasePath = Path.of("Prolog", "Database.pl")
            .toAbsolutePath()
            .normalize()
            .toString()
            .replace("\\", "/");
        if (!Query.hasSolution("consult('" + databasePath + "')")) {
            throw new IllegalStateException("Gagal memuat database Prolog: " + databasePath);
        }

        // Muat data Prolog ke dalam repository Java
        DataLoader.loadCPU(cpuRepo);
        DataLoader.loadGPU(gpuRepo);
        DataLoader.loadRAM(ramRepo);
        DataLoader.loadMotherboard(mbRepo);

        System.out.println("=== Sistem Rekomendasi Komponen PC ===");
        
        while(is_running){
            System.out.println("1. Cari Rekomendasi");
            System.out.println("2. Cek Performa (Bottleneck CPU dan GPU)");
            System.out.println("3. Cek Kompatibilitas Komponen");
            System.out.println("4. Keluar");

            System.out.print("Pilih opsi : ");
            s = input.nextLine().trim();
            
            try {
                opt = Integer.parseInt(s);
            }
            catch (NumberFormatException e){
                System.out.println("Masukan hanya bisa berupa angka.");
                continue;
            }

            switch(opt){
                case 1:
                    optComponent = -1;
                    while(optComponent != 5){
                        System.out.println("\n--- Komponen yang sudah dipilih ---");
                        System.out.println("CPU         : " + (selectedCpu         != null ? selectedCpu.getName()         : "-"));
                        System.out.println("GPU         : " + (selectedGpu         != null ? selectedGpu.getName()         : "-"));
                        System.out.println("RAM         : " + (selectedRam         != null ? selectedRam.getName()         : "-"));
                        System.out.println("Motherboard : " + (selectedMotherboard != null ? selectedMotherboard.getName() : "-"));
                        System.out.println("-----------------------------------");
                        System.out.println("1. Pilih CPU");
                        System.out.println("2. Pilih GPU");
                        System.out.println("3. Pilih RAM");
                        System.out.println("4. Pilih Motherboard");
                        System.out.println("5. Keluar");
                        System.out.print("Pilih opsi : ");
                        optComponent = Integer.parseInt(input.nextLine().trim());
                        switch(optComponent){
                            case 1:
                                List<CPU> daftarCpu = cpuRepo.getAll();
                                CPU pilihanCpu = ComponentPagination.pilih("CPU", daftarCpu);
                                if (pilihanCpu != null) {
                                    selectedCpu = pilihanCpu;
                                    System.out.println("CPU dipilih: " + selectedCpu.getName());
                                } else {
                                    System.out.println("Pemilihan CPU dibatalkan.");
                                }
                                break;
                            case 2:
                                List<GPU> daftarGpu = gpuRepo.getAll();
                                GPU pilihanGpu = ComponentPagination.pilih("GPU", daftarGpu);
                                if (pilihanGpu != null) {
                                    selectedGpu = pilihanGpu;
                                    System.out.println("GPU dipilih: " + selectedGpu.getName());
                                } else {
                                    System.out.println("Pemilihan GPU dibatalkan.");
                                }
                                break;
                            case 3:
                                List<RAM> daftarRam = ramRepo.getAll();
                                RAM pilihanRam = ComponentPagination.pilih("RAM", daftarRam);
                                if (pilihanRam != null) {
                                    selectedRam = pilihanRam;
                                    System.out.println("RAM dipilih: " + selectedRam.getName());
                                } else {
                                    System.out.println("Pemilihan RAM dibatalkan.");
                                }
                                break;
                            case 4:
                                List<Motherboard> daftarMb = mbRepo.getAll();
                                Motherboard pilihanMb = ComponentPagination.pilih("Motherboard", daftarMb);
                                if (pilihanMb != null) {
                                    selectedMotherboard = pilihanMb;
                                    System.out.println("Motherboard dipilih: " + selectedMotherboard.getName());
                                } else {
                                    System.out.println("Pemilihan Motherboard dibatalkan.");
                                }
                                break;
                            case 5:
                                break;
                            default:
                                System.out.println("Opsi tidak valid, harap masukan opsi dalam rentang yang sediakan.");
                                break;
                        }
                    }
                    break;
                case 2:
                    if (selectedCpu == null || selectedGpu == null) {
                        System.out.println("\n[!] Harap pilih CPU dan GPU terlebih dahulu (Opsi 1).");
                    } else {
                        BottleneckChecker.HasilBottleneck hasil =
                                BottleneckChecker.cek(selectedCpu, selectedGpu);
                        if (hasil == null) {
                            System.out.println("[!] Analisis gagal: ID komponen tidak ditemukan di database Prolog.");
                        } else {
                            BottleneckChecker.tampilkan(selectedCpu, selectedGpu, hasil);
                        }
                    }
                    System.out.print("\nTekan Enter untuk kembali...");
                    input.nextLine();
                    break;
                case 3:
                    PCBuild build = new PCBuild(selectedCpu, selectedRam, selectedMotherboard, selectedGpu);
                    try {
                        build.checkCompability();
                        System.out.println("\n[✓] Komponen yang dipilih kompatibel.");
                    } catch (NoCompatibleBuildException e) {
                        System.out.println("\n[!] " + e.getMessage());
                    }
                    System.out.print("\nTekan Enter untuk kembali...");
                    input.nextLine();
                    break;
                case 4:
                    is_running = false;
                    break;
                default :
                    System.out.println("Harap masukkan angka sesuai dengan yang ada diopsi");
                    break;
            }
        }

        System.out.println("Program berhenti.");


    }
}
