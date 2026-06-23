package jinmen.ui;

import jinmen.util.Ansi;

public class ConsoleOutput {

    private final boolean visible;

    public ConsoleOutput(boolean visible) {
        this.visible = visible;
    }

    public void log(String msg) {
        if (visible) System.out.println(Ansi.dim("[SERVER] ") + msg);
    }

    public void warn(String msg) {
        if (visible) System.out.println(Ansi.YELLOW + "[WARN]  " + Ansi.RESET + msg);
    }

    public void error(String msg) {
        // errors always printed even when visible=false
        System.err.println("[ERROR] " + msg);
    }

    public void banner() {
        if (!visible) return;
        System.out.println(Ansi.gold("╔══════════════════════════════════════╗"));
        System.out.println(Ansi.gold("║") + "       霧 中 的 金 門  ─ Server      " + Ansi.gold("║"));
        System.out.println(Ansi.gold("╚══════════════════════════════════════╝"));
    }
}
