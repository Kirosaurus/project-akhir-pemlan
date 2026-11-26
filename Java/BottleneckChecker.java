package Java;

import org.jpl7.Query;
import org.jpl7.Term;

import java.util.Map;

public class BottleneckChecker {

    public static class HasilBottleneck {
        public final double  persentase;   
        public final String  komplemahWeak;    
        public final String  kategori;

        public HasilBottleneck(double persentase, String weak, String kategori) {
            this.persentase   = persentase;
            this.komplemahWeak    = weak;
            this.kategori     = kategori;
        }
    }

    public static HasilBottleneck cek(CPU cpu, GPU gpu) {
        if (cpu == null || gpu == null) return null;

        String query = String.format(
            "cek_bottleneck('%s', '%s', Pct, Weak, Kategori)",
            cpu.getId(), gpu.getId()
        );

        Map<String, Term>[] solutions = Query.allSolutions(query);
        if (solutions.length == 0) return null;

        Map<String, Term> sol = solutions[0];
        double pct      = sol.get("Pct").doubleValue();
        String weak     = sol.get("Weak").name();
        String kategori = sol.get("Kategori").name();

        return new HasilBottleneck(pct, weak, kategori);
    }

    public static void tampilkan(CPU cpu, GPU gpu, HasilBottleneck hasil) {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║         ANALISIS BOTTLENECK CPU vs GPU        ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf( "║  CPU : %-38s║%n", cpu.getName());
        System.out.printf( "║  GPU : %-38s║%n", gpu.getName());
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf( "║  Selisih Performa : %-25s║%n",
                String.format("%.2f%%", hasil.persentase));

        String weakLabel;
        switch (hasil.komplemahWeak) {
            case "cpu":  weakLabel = "CPU (CPU lebih lambat dari GPU)"; break;
            case "gpu":  weakLabel = "GPU (GPU lebih lambat dari CPU)"; break;
            default:     weakLabel = "Tidak ada (sangat seimbang)";     break;
        }
        System.out.printf( "║  Bottleneck       : %-25s║%n", weakLabel);

        String kategoriLabel;
        String saran;
        switch (hasil.kategori) {
            case "seimbang":
                kategoriLabel = "Seimbang (< 10%)";
                saran = "Pasangan ideal, performa maksimal!";
                break;
            case "dapat_diterima":
                kategoriLabel = "Dapat Diterima (10-25%)";
                saran = "Masih oke, performa sedikit terbatas.";
                break;
            default:
                kategoriLabel = "Signifikan (> 25%)";
                saran = "Pertimbangkan upgrade " + hasil.komplemahWeak.toUpperCase() + ".";
                break;
        }
        System.out.printf( "║  Kategori         : %-25s║%n", kategoriLabel);
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf( "║  Saran : %-36s║%n", saran);
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}
