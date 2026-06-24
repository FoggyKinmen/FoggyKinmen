package jinmen;

import jinmen.server.GameServer;

public class Main {

    public static boolean CONSOLE_VISIBLE = true;

    public static void main(String[] args) throws Exception {
        int port = 8766;

        for (String arg : args) {
            if (arg.equals("--silent")) {
                CONSOLE_VISIBLE = false;
            } else {
                try { port = Integer.parseInt(arg); } catch (NumberFormatException ignored) {}
            }
        }

        new GameServer(port, CONSOLE_VISIBLE).start();
    }
}
