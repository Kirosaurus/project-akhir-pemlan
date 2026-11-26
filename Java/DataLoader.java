package Java;

import org.jpl7.Query;
import org.jpl7.Term;

import java.util.Map;

public class DataLoader {
    public static void loadCPU(ComponentRepository<CPU> cpuRepo) {
        Map<String, Term>[] allData = Query.allSolutions("cpu(ID, Name, Brand, Year, Price, Clock, Socket, Score)");

        int minScore = Integer.MAX_VALUE;
        int maxScore = Integer.MIN_VALUE;
        for (Map<String, Term> sol : allData) {
            int score = sol.get("Score").intValue();
            if (score < minScore) minScore = score;
            if (score > maxScore) maxScore = score;
        }
        if (allData.length == 0) return;
        final int scoreRange = maxScore - minScore;

        for (Map<String, Term> sol : allData) {
            String id    = sol.get("ID").name();
            String name  = sol.get("Name").name();
            String brand = sol.get("Brand").name();
            String year  = String.valueOf(sol.get("Year").intValue());
            Integer price = termToInteger(sol.get("Price"));

            double clockGHz = sol.get("Clock").doubleValue();
            int clockMHz    = (int) Math.round(clockGHz * 1000);

            String socket = sol.get("Socket").name();

            int score = sol.get("Score").intValue();
            int tier  = scoreRange == 0 ? 3
                    : (int) Math.ceil(((double)(score - minScore) / scoreRange) * 4) + 1;
            tier = Math.max(1, Math.min(5, tier));

            cpuRepo.add(new CPU(id, name, brand, year, price, clockMHz, socket, tier));
        }
    }

    public static void loadGPU(ComponentRepository<GPU> gpuRepo) {
        Map<String, Term>[] allData = Query.allSolutions("gpu(ID, Name, Brand, Year, Price, _VRAM, _TDP, Interface, Score)");

        int minScore = Integer.MAX_VALUE;
        int maxScore = Integer.MIN_VALUE;
        for (Map<String, Term> sol : allData) {
            int score = sol.get("Score").intValue();
            if (score < minScore) minScore = score;
            if (score > maxScore) maxScore = score;
        }
        if (allData.length == 0) return;
        final int scoreRange = maxScore - minScore;

        for (Map<String, Term> sol : allData) {
            String id           = sol.get("ID").name();
            String name         = sol.get("Name").name();
            String brand        = sol.get("Brand").name();
            String year         = String.valueOf(sol.get("Year").intValue());
            Integer price       = termToInteger(sol.get("Price"));
            String busInterface = sol.get("Interface").name();

            int score = sol.get("Score").intValue();
            int tier  = scoreRange == 0 ? 3
                    : (int) Math.ceil(((double)(score - minScore) / scoreRange) * 4) + 1;
            tier = Math.max(1, Math.min(5, tier));

            gpuRepo.add(new GPU(id, name, brand, year, price, 0, busInterface, tier));
        }
    }

    public static void loadRAM(ComponentRepository<RAM> ramRepo) {
        Map<String, Term>[] allData = Query.allSolutions("ram(ID, Name, Brand, Year, Price, DDRver, Speed)");

        for (Map<String, Term> sol : allData) {
            String id       = sol.get("ID").name();
            String name     = sol.get("Name").name();
            String brand    = sol.get("Brand").name();
            String year     = String.valueOf(sol.get("Year").intValue());
            Integer price   = termToInteger(sol.get("Price"));
            String ddr      = "DDR" + sol.get("DDRver").intValue();
            String speedRam = sol.get("Speed").intValue() + " MT/s";

            ramRepo.add(new RAM(id, name, brand, year, price, ddr, speedRam));
        }
    }

    public static void loadMotherboard(ComponentRepository<Motherboard> mbRepo) {
        Map<String, Term>[] allData = Query.allSolutions("motherboard(ID, Name, Brand, Year, Price, CPUsocket, GPUinterface, DDRver)");

        for (Map<String, Term> sol : allData) {
            String id        = sol.get("ID").name();
            String name      = sol.get("Name").name();
            String brand     = sol.get("Brand").name();
            String year      = String.valueOf(sol.get("Year").intValue());
            Integer price    = termToInteger(sol.get("Price"));
            String cpuSocket = sol.get("CPUsocket").name();
            String gpuSocket = sol.get("GPUinterface").name();
            String ramSocket = "DDR" + sol.get("DDRver").intValue();
            boolean haveWifi = name.toLowerCase().contains("wifi")
                            || name.toLowerCase().contains("wi-fi");

            mbRepo.add(new Motherboard(id, name, brand, year, price,
                    cpuSocket, gpuSocket, ramSocket, haveWifi));
        }
    }

    private static Integer termToInteger(Term term) {
        if (term == null) return null;
        if (term.isAtom() && term.name().equals("unknown")) return null;
        try {
            if (term.isFloat()) {
                return (int) Math.round(term.doubleValue());
            }
            return term.intValue();
        } catch (Exception e) {
            return null;
        }
    }
}
