package Java;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp.Capability;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ComponentPagination {

    private static final int PAGE_SIZE = 10;

    private enum NavAction {
        PREV_PAGE, NEXT_PAGE, UP, DOWN, SELECT, CANCEL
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

    private static <T extends HardwareComponent> T tampilkanPagination(
            Terminal terminal,
            String judul,
            List<T> items) {

        int totalItems = items.size();
        int totalPages = (int) Math.ceil((double) totalItems / PAGE_SIZE);
        int currentPage = 0;
        int cursorIndex = 0;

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

                renderHalaman(out, terminal, judul, items, start, end,
                        itemsOnPage, currentPage, totalPages, totalItems, cursorIndex);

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
                        return items.get(start + cursorIndex);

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
            int totalItems, int cursorIndex) {

        terminal.puts(Capability.clear_screen);
        terminal.flush();

        out.println("==========================================================");
        out.printf("  Pilih %s  |  Halaman %d / %d  |  Total: %d item%n",
                judul, currentPage + 1, totalPages, totalItems);
        out.println("==========================================================");
        out.println("  [<-] Halaman Sebelumnya    [->] Halaman Berikutnya");
        out.println("  [Atas/Bawah] Pindah Item   [Enter] Pilih   [Q] Batal");
        out.println("----------------------------------------------------------");

        for (int i = 0; i < itemsOnPage; i++) {
            T item = items.get(start + i);
            String pointer = (i == cursorIndex) ? " > " : "   ";
            out.printf("%s%2d. %-45s Rp %,d%n",
                    pointer,
                    start + i + 1,
                    item.getName(),
                    item.getPrice() != null ? item.getPrice() : 0);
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

        keyMap.bind(NavAction.CANCEL, "q", "Q");

        return keyMap;
    }

    private static void bindKey(KeyMap<NavAction> keyMap, NavAction action, String seq) {
        if (seq != null && !seq.isEmpty()) {
            keyMap.bind(action, seq);
        }
    }
}
