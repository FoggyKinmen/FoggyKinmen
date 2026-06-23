package jinmen.server;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class WsFrame {

    public enum Opcode { TEXT, CLOSE, PING, PONG, CONTINUATION, BINARY }

    public final Opcode opcode;
    public final String text;
    public final boolean fin;

    private WsFrame(Opcode op, String text, boolean fin) {
        this.opcode = op;
        this.text   = text;
        this.fin    = fin;
    }

    public static WsFrame read(InputStream in) throws IOException {
        int b0 = in.read();
        if (b0 < 0) return null;
        int b1 = in.read();
        if (b1 < 0) return null;

        boolean fin    = (b0 & 0x80) != 0;
        int opByte     = b0 & 0x0F;
        boolean masked = (b1 & 0x80) != 0;
        long payLen    = b1 & 0x7F;

        if (payLen == 126) {
            payLen = ((in.read() & 0xFF) << 8) | (in.read() & 0xFF);
        } else if (payLen == 127) {
            payLen = 0;
            for (int i = 0; i < 8; i++) payLen = (payLen << 8) | (in.read() & 0xFF);
        }

        byte[] mask = null;
        if (masked) {
            mask = new byte[4];
            for (int i = 0; i < 4; i++) mask[i] = (byte) in.read();
        }

        byte[] payload = new byte[(int) payLen];
        int total = 0;
        while (total < payload.length) {
            int n = in.read(payload, total, payload.length - total);
            if (n < 0) return null;
            total += n;
        }

        if (masked) {
            for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
        }

        Opcode op = switch (opByte) {
            case 0x0 -> Opcode.CONTINUATION;
            case 0x1 -> Opcode.TEXT;
            case 0x2 -> Opcode.BINARY;
            case 0x8 -> Opcode.CLOSE;
            case 0x9 -> Opcode.PING;
            case 0xA -> Opcode.PONG;
            default  -> Opcode.TEXT;
        };

        String text = (op == Opcode.TEXT || op == Opcode.CONTINUATION)
                ? new String(payload, StandardCharsets.UTF_8) : "";
        return new WsFrame(op, text, fin);
    }

    public static void writeText(OutputStream out, String msg) throws IOException {
        byte[] payload = msg.getBytes(StandardCharsets.UTF_8);
        writeFrame(out, 0x81, payload);
    }

    public static void writeClose(OutputStream out) throws IOException {
        writeFrame(out, 0x88, new byte[0]);
    }

    public static void writePong(OutputStream out, byte[] pingData) throws IOException {
        writeFrame(out, 0x8A, pingData);
    }

    private static void writeFrame(OutputStream out, int firstByte, byte[] payload)
            throws IOException {
        out.write(firstByte);
        int len = payload.length;
        if (len <= 125) {
            out.write(len);
        } else if (len <= 65535) {
            out.write(126);
            out.write((len >> 8) & 0xFF);
            out.write(len & 0xFF);
        } else {
            out.write(127);
            for (int i = 7; i >= 0; i--) out.write((len >> (i * 8)) & 0xFF);
        }
        out.write(payload);
        out.flush();
    }
}
