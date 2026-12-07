package Java;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp.Capability;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ComponentPagination {

    private static final int PAGE_SIZE = 10;

    private enum NavAction {
        PREV_PAGE, NEXT_PAGE, UP, DOWN, SELECT, FILTER, CANCEL
    }

    private enum PriceOrder {
        NONE, ASCENDING, DESCENDING
    }

    private static final class FilterCriteria {
        private final List<String> keywords = new ArrayList<>();
        private String year;
        private Integer minimumPrice;
        private Integer maximumPrice;
        private PriceOrder priceOrder = PriceOrder.NONE;

        private FilterCriteria copy() {
            FilterCriteria copy = new FilterCriteria();
            copy.keywords.addAll(keywords);
            copy.year = year;
            copy.minimumPrice = minimumPrice;
            copy.maximumPrice = maximumPrice;
            copy.priceOrder = priceOrder;
            return copy;
        }

        private void clear() {
            keywords.clear();
            year = null;
            minimumPrice = null;
            maximumPrice = null;
            priceOrder = PriceOrder.NONE;
        }
    }

    public static <T extends HardwareComponent> T pilih(String judul, List<T> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("Data " + judul + " tidak tersedia.");
            return null;
        }

        try (Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .dumb(false)
                .build()) {

            return tampilkanPagination(terminal, judul, items);

        } catch (IOException e) {
            System.out.println("Gagal membuka terminal interaktif: " + e.getMessage());
            return null;
        }
    }

    private static void updateFilterCriteria(FilterCriteria criteria, String input) {
        if (input == null || input.trim().isEmpty()) {
            return;
        }

        String[] parts = input.trim().toLowerCase(Locale.ROOT).split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.equals("reset")) {
                criteria.clear();
                continue;
            }
            if (part.equals("harga") && i + 1 < parts.length) {
                String direction = parts[i + 1];
                if (direction.equals("naik") || direction.equals("turun")) {
                    criteria.priceOrder = parsePriceOrder(direction);
                    i++;
                    continue;
                }
            }
            if (part.matches("\\d{4}")) {
                criteria.year = part;
                continue;
            }
            if (part.equals("termurah") || part.equals("terendah")) {
                criteria.priceOrder = PriceOrder.ASCENDING;
                continue;
            }
            if (part.equals("termahal") || part.equals("tertinggi")) {
                criteria.priceOrder = PriceOrder.DESCENDING;
                continue;
            }

            String[] field = part.split(":", 2);
            String key = field.length == 2 ? field[0] : "kata";
            String value = field.length == 2 ? field[1] : part;

            switch (key) {
                case "kata":
                    if (value.equals("-")) {
                        criteria.keywords.clear();
                    } else if (!value.isEmpty()) {
                        criteria.keywords.add(value);
                    }
                    break;
                case "tahun":
                    if (value.equals("-")) {
                        criteria.year = null;
                    } else if (value.matches("\\d{4}")) {
                        criteria.year = value;
                    } else {
                        throw new IllegalArgumentException("Tahun harus 4 digit, misalnya tahun:2025");
                    }
                    break;
                case "harga":
                    if (value.equals("-")) {
                        criteria.minimumPrice = null;
                        criteria.maximumPrice = null;
                    } else {
                        String[] bounds = value.split("-", -1);
                        if (bounds.length != 2) {
                            throw new IllegalArgumentException(
                                    "Rentang harga gunakan harga:5000000-10000000");
                        }
                        criteria.minimumPrice = bounds[0].isEmpty() ? null : parsePrice(bounds[0]);
                        criteria.maximumPrice = bounds[1].isEmpty() ? null : parsePrice(bounds[1]);
                    }
                    break;
                case "min":
                    criteria.minimumPrice = value.equals("-") ? null : parsePrice(value);
                    break;
                case "max":
                    criteria.maximumPrice = value.equals("-") ? null : parsePrice(value);
                    break;
                case "urut":
                    criteria.priceOrder = parsePriceOrder(value);
                    break;
                case "termurah":
                    criteria.priceOrder = PriceOrder.ASCENDING;
                    break;
                case "termahal":
                    criteria.priceOrder = PriceOrder.DESCENDING;
                    break;
                default:
                    throw new IllegalArgumentException("Filter tidak dikenal: " + key);
            }
        }

        if (criteria.minimumPrice != null && criteria.maximumPrice != null
                && criteria.minimumPrice > criteria.maximumPrice) {
            throw new IllegalArgumentException("Harga minimum tidak boleh melebihi harga maksimum");
        }
    }

    private static Integer parsePrice(String value) {
        String normalized = value.toLowerCase(Locale.ROOT).replace("rp", "");
        long multiplier = 1;
        if (normalized.endsWith("juta")) {
            multiplier = 1_000_000;
            normalized = normalized.substring(0, normalized.length() - 4);
        } else if (normalized.endsWith("jt")) {
            multiplier = 1_000_000;
            normalized = normalized.substring(0, normalized.length() - 2);
        } else if (normalized.endsWith("ribu")) {
            multiplier = 1_000;
            normalized = normalized.substring(0, normalized.length() - 4);
        } else if (normalized.endsWith("rb") || normalized.endsWith("k")) {
            multiplier = 1_000;
            normalized = normalized.substring(0, normalized.length() - (normalized.endsWith("rb") ? 2 : 1));
        }

        normalized = normalized.replace(".", "").replace(",", "");
        try {
            long price = Math.multiplyExact(Long.parseLong(normalized), multiplier);
            if (price < 0 || price > Integer.MAX_VALUE) {
                throw new NumberFormatException();
            }
            return (int) price;
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Harga tidak valid: " + value + " (gunakan angka rupiah atau 5jt)");
        }
    }

    private static PriceOrder parsePriceOrder(String value) {
        switch (value) {
            case "termurah":
            case "naik":
                return PriceOrder.ASCENDING;
            case "termahal":
            case "turun":
                return PriceOrder.DESCENDING;
            case "-":
                return PriceOrder.NONE;
            default:
                throw new IllegalArgumentException("Urutan harga gunakan termurah, termahal, atau -");
        }
    }

    private static <T extends HardwareComponent> List<T> filterItems(
            List<T> items,
            FilterCriteria criteria) {
        List<T> filteredItems = new ArrayList<>();

        for (T item : items) {
            if (criteria.year != null && !criteria.year.equals(item.getYear())) {
                continue;
            }

            Integer price = item.getPrice();
            if (criteria.minimumPrice != null
                    && (price == null || price < criteria.minimumPrice)) {
                continue;
            }
            if (criteria.maximumPrice != null
                    && (price == null || price > criteria.maximumPrice)) {
                continue;
            }

            String searchableText = (item.getName() + " "
                    + item.getBrand() + " "
                    + item.getYear() + " "
                    + item.getSpecification()).toLowerCase(Locale.ROOT);
            boolean matches = true;
            for (String keyword : criteria.keywords) {
                if (!searchableText.contains(keyword)) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                filteredItems.add(item);
            }
        }

        if (criteria.priceOrder != PriceOrder.NONE) {
            boolean ascending = criteria.priceOrder == PriceOrder.ASCENDING;
            filteredItems.sort((left, right) -> {
                Integer leftPrice = left.getPrice();
                Integer rightPrice = right.getPrice();
                if (leftPrice == null) return rightPrice == null ? 0 : 1;
                if (rightPrice == null) return -1;

                int comparison = Integer.compare(leftPrice, rightPrice);
                return ascending ? comparison : -comparison;
            });
        }

        return filteredItems;
    }

    private static String describeFilter(FilterCriteria criteria) {
        List<String> active = new ArrayList<>();
        if (!criteria.keywords.isEmpty()) {
            active.add("kata=" + String.join(" ", criteria.keywords));
        }
        if (criteria.year != null) {
            active.add("tahun=" + criteria.year);
        }
        if (criteria.minimumPrice != null || criteria.maximumPrice != null) {
            active.add("harga=" + (criteria.minimumPrice == null ? "-" : criteria.minimumPrice)
                    + "-" + (criteria.maximumPrice == null ? "-" : criteria.maximumPrice));
        }
        if (criteria.priceOrder == PriceOrder.ASCENDING) {
            active.add("termurah");
        } else if (criteria.priceOrder == PriceOrder.DESCENDING) {
            active.add("termahal");
        }
        return active.isEmpty() ? "semua" : String.join(" | ", active);
    }

    private static <T extends HardwareComponent> T tampilkanPagination(
            Terminal terminal,
            String judul,
            List<T> items) {

        List<T> allItems = new ArrayList<>(items);
        FilterCriteria criteria = new FilterCriteria();
        List<T> visibleItems = filterItems(allItems, criteria);
        int totalItems = visibleItems.size();
        int totalPages = (int) Math.ceil((double) totalItems / PAGE_SIZE);
        int currentPage = 0;
        int cursorIndex = 0;

        LineReader lineReader = LineReaderBuilder.builder()
            .terminal(terminal)
            .build();
        Attributes originalAttributes = terminal.enterRawMode();
        terminal.puts(Capability.keypad_xmit);
        terminal.flush();

        try {
            KeyMap<NavAction> keyMap = buildKeyMap(terminal);
            BindingReader reader = new BindingReader(terminal.reader());
            PrintWriter out = terminal.writer();

            while (true) {
                int start = currentPage * PAGE_SIZE;
                int end = Math.min(start + PAGE_SIZE, totalItems);
                int itemsOnPage = end - start;

                if (cursorIndex >= itemsOnPage) {
                    cursorIndex = itemsOnPage - 1;
                }

                renderHalaman(out, terminal, judul, visibleItems, start, end,
                    itemsOnPage, currentPage, totalPages, totalItems, cursorIndex, criteria);

                NavAction action = reader.readBinding(keyMap);
                if (action == null) {
                    continue;
                }

                switch (action) {
                    case PREV_PAGE:
                        if (currentPage > 0) {
                            currentPage--;
                            cursorIndex = 0;
                        }
                        break;

                    case NEXT_PAGE:
                        if (currentPage < totalPages - 1) {
                            currentPage++;
                            cursorIndex = 0;
                        }
                        break;

                    case UP:
                        if (cursorIndex > 0) {
                            cursorIndex--;
                        } else if (currentPage > 0) {
                            currentPage--;
                            cursorIndex = PAGE_SIZE - 1;
                        }
                        break;

                    case DOWN:
                        if (cursorIndex < itemsOnPage - 1) {
                            cursorIndex++;
                        } else if (currentPage < totalPages - 1) {
                            currentPage++;
                            cursorIndex = 0;
                        }
                        break;

                    case SELECT:
                        return visibleItems.get(start + cursorIndex);

                    case FILTER:
                        terminal.puts(Capability.keypad_local);
                        terminal.flush();
                        terminal.setAttributes(originalAttributes);

                        String filterQuery = lineReader.readLine(
                            "Tambah/ubah filter (kata:i7 tahun:2025 harga:5jt-10jt urut:termurah; Enter=keep, reset=hapus): ");
                        FilterCriteria updatedCriteria = criteria.copy();
                        try {
                            updateFilterCriteria(updatedCriteria, filterQuery);
                            List<T> filteredItems = filterItems(allItems, updatedCriteria);
                            if (filteredItems.isEmpty()) {
                                lineReader.readLine(
                                        "Tidak ada hasil; filter lama dipertahankan. Tekan Enter.");
                            } else {
                                criteria = updatedCriteria;
                                visibleItems = filteredItems;
                                totalItems = visibleItems.size();
                                totalPages = (int) Math.ceil((double) totalItems / PAGE_SIZE);
                                currentPage = 0;
                                cursorIndex = 0;
                            }
                        } catch (IllegalArgumentException e) {
                            lineReader.readLine(e.getMessage() + ". Filter lama dipertahankan. Tekan Enter.");
                        }

                        originalAttributes = terminal.enterRawMode();
                        terminal.puts(Capability.keypad_xmit);
                        terminal.flush();
                        break;

                    case CANCEL:
                        return null;
                }
            }

        } finally {
            terminal.puts(Capability.keypad_local);
            terminal.flush();
            terminal.setAttributes(originalAttributes);
        }
    }

    private static <T extends HardwareComponent> void renderHalaman(
            PrintWriter out,
            Terminal terminal,
            String judul,
            List<T> items,
            int start, int end,
            int itemsOnPage,
            int currentPage, int totalPages,
            int totalItems, int cursorIndex,
            FilterCriteria criteria) {

        terminal.puts(Capability.clear_screen);
        terminal.flush();

        out.println("==========================================================");
        out.printf("  Pilih %s  |  Halaman %d / %d  |  Total: %d item%n",
                judul, currentPage + 1, totalPages, totalItems);
        out.println("  Filter: " + describeFilter(criteria));
        out.println("==========================================================");
        out.println("  [<-] Halaman Sebelumnya    [->] Halaman Berikutnya");
        out.println("  [Atas/Bawah] Pindah   [Enter] Pilih   [F] Filter/urut harga   [Q] Batal");
        out.println("----------------------------------------------------------");

        for (int i = 0; i < itemsOnPage; i++) {
            T item = items.get(start + i);
            String pointer = (i == cursorIndex) ? " > " : "   ";
            String hargaText = item.getPrice() != null
                    ? String.format("$ %,d", item.getPrice())
                    : "Rp ?";
            out.printf("%s%2d. %-32s Year: %s  %s%n",
                    pointer,
                    start + i + 1,
                    item.getName(),
                    item.getYear(),
                    hargaText);
        }

        out.println("----------------------------------------------------------");
        out.println("  Detail: " + items.get(start + cursorIndex).getSpecification());
        out.println("==========================================================");
        out.flush();
    }

    private static KeyMap<NavAction> buildKeyMap(Terminal terminal) {
        KeyMap<NavAction> keyMap = new KeyMap<>();

        bindKey(keyMap, NavAction.PREV_PAGE, KeyMap.key(terminal, Capability.key_left));
        keyMap.bind(NavAction.PREV_PAGE, "\033[D", "\033OD");

        bindKey(keyMap, NavAction.NEXT_PAGE, KeyMap.key(terminal, Capability.key_right));
        keyMap.bind(NavAction.NEXT_PAGE, "\033[C", "\033OC");

        bindKey(keyMap, NavAction.UP, KeyMap.key(terminal, Capability.key_up));
        keyMap.bind(NavAction.UP, "\033[A", "\033OA");

        bindKey(keyMap, NavAction.DOWN, KeyMap.key(terminal, Capability.key_down));
        keyMap.bind(NavAction.DOWN, "\033[B", "\033OB");

        keyMap.bind(NavAction.SELECT, "\r", "\n");

        keyMap.bind(NavAction.FILTER, "f", "F");

        keyMap.bind(NavAction.CANCEL, "q", "Q");

        return keyMap;
    }

    private static void bindKey(KeyMap<NavAction> keyMap, NavAction action, String seq) {
        if (seq != null && !seq.isEmpty()) {
            keyMap.bind(action, seq);
        }
    }
}