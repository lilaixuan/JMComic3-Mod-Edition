package com.jm.nativeglass;

import android.graphics.Path;

/** Minimal SVG path parser for the Material icons used by the JMComic bottom bar. */
final class SvgPath {
    private SvgPath() {}

    static Path parse(String d) {
        Path path = new Path();
        Cursor cur = new Cursor(d);
        char cmd = 0;
        float cx = 0, cy = 0, sx = 0, sy = 0;
        float lastCx = 0, lastCy = 0;
        char lastCmd = 0;

        while (true) {
            cur.skipSep();
            if (cur.eof()) break;
            char c = cur.peek();
            if (isCommand(c)) {
                cmd = c;
                cur.i++;
            } else if (cmd == 0) {
                cur.i++;
                continue;
            }

            boolean firstPair = true;
            boolean didClose = false;
            while (true) {
                if (cmd == 'Z' || cmd == 'z') {
                    path.close();
                    cx = sx;
                    cy = sy;
                    didClose = true;
                    lastCmd = cmd;
                    break;
                }
                cur.skipSep();
                if (cur.eof() || isCommand(cur.peek())) break;

                float x, y, x1, y1, x2, y2;
                switch (cmd) {
                    case 'M':
                    case 'm':
                        x = cur.read(); y = cur.read();
                        if (cmd == 'm') { x += cx; y += cy; }
                        if (firstPair) {
                            path.moveTo(x, y);
                            sx = x; sy = y;
                        } else {
                            path.lineTo(x, y);
                        }
                        cx = x; cy = y;
                        lastCx = x; lastCy = y;
                        break;
                    case 'L':
                    case 'l':
                        x = cur.read(); y = cur.read();
                        if (cmd == 'l') { x += cx; y += cy; }
                        path.lineTo(x, y);
                        cx = x; cy = y;
                        lastCx = x; lastCy = y;
                        break;
                    case 'H':
                    case 'h':
                        x = cur.read();
                        if (cmd == 'h') x += cx;
                        path.lineTo(x, cy);
                        cx = x;
                        lastCx = x; lastCy = cy;
                        break;
                    case 'V':
                    case 'v':
                        y = cur.read();
                        if (cmd == 'v') y += cy;
                        path.lineTo(cx, y);
                        cy = y;
                        lastCx = cx; lastCy = y;
                        break;
                    case 'C':
                    case 'c':
                        x1 = cur.read(); y1 = cur.read();
                        x2 = cur.read(); y2 = cur.read();
                        x = cur.read(); y = cur.read();
                        if (cmd == 'c') {
                            x1 += cx; y1 += cy; x2 += cx; y2 += cy; x += cx; y += cy;
                        }
                        path.cubicTo(x1, y1, x2, y2, x, y);
                        lastCx = x2; lastCy = y2;
                        cx = x; cy = y;
                        break;
                    case 'S':
                    case 's':
                        x2 = cur.read(); y2 = cur.read();
                        x = cur.read(); y = cur.read();
                        if (cmd == 's') { x2 += cx; y2 += cy; x += cx; y += cy; }
                        if (lastCmd == 'C' || lastCmd == 'c' || lastCmd == 'S' || lastCmd == 's') {
                            x1 = 2 * cx - lastCx;
                            y1 = 2 * cy - lastCy;
                        } else {
                            x1 = cx; y1 = cy;
                        }
                        path.cubicTo(x1, y1, x2, y2, x, y);
                        lastCx = x2; lastCy = y2;
                        cx = x; cy = y;
                        break;
                    case 'Q':
                    case 'q':
                        x1 = cur.read(); y1 = cur.read();
                        x = cur.read(); y = cur.read();
                        if (cmd == 'q') { x1 += cx; y1 += cy; x += cx; y += cy; }
                        path.quadTo(x1, y1, x, y);
                        lastCx = x1; lastCy = y1;
                        cx = x; cy = y;
                        break;
                    case 'T':
                    case 't':
                        x = cur.read(); y = cur.read();
                        if (cmd == 't') { x += cx; y += cy; }
                        if (lastCmd == 'Q' || lastCmd == 'q' || lastCmd == 'T' || lastCmd == 't') {
                            x1 = 2 * cx - lastCx;
                            y1 = 2 * cy - lastCy;
                        } else {
                            x1 = cx; y1 = cy;
                        }
                        path.quadTo(x1, y1, x, y);
                        lastCx = x1; lastCy = y1;
                        cx = x; cy = y;
                        break;
                    case 'A':
                    case 'a':
                        // Not used by these icons: consume parameters, fall back to a line.
                        cur.read(); cur.read(); cur.read(); cur.read(); cur.read(); cur.read();
                        x = cur.read(); y = cur.read();
                        if (cmd == 'a') { x += cx; y += cy; }
                        path.lineTo(x, y);
                        cx = x; cy = y;
                        lastCx = x; lastCy = y;
                        break;
                    default:
                        cur.i++;
                        break;
                }
                lastCmd = cmd;
                firstPair = false;
                if (cmd == 'M') cmd = 'L';
                else if (cmd == 'm') cmd = 'l';
            }
            if (didClose) {
                // next command (or end) follows
                cur.skipSep();
                if (cur.eof()) break;
                char nc = cur.peek();
                if (!isCommand(nc)) break;
            }
        }
        return path;
    }

    private static boolean isCommand(char c) {
        return "MmLlHhVvCcSsQqTtAaZz".indexOf(c) >= 0;
    }

    private static final class Cursor {
        final String s;
        int i;

        Cursor(String s) { this.s = s; }

        boolean eof() { return i >= s.length(); }

        void skipSep() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == ',' || c == '\n' || c == '\r' || c == '\t') i++;
                else break;
            }
        }

        char peek() { return s.charAt(i); }

        float read() {
            skipSep();
            int start = i;
            if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
            boolean dot = false;
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c >= '0' && c <= '9') i++;
                else if (c == '.' && !dot) { dot = true; i++; }
                else break;
            }
            if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                int save = i;
                i++;
                if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
                int digits = i;
                while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') i++;
                if (i == digits) i = save;
            }
            if (i == start) return 0f;
            try {
                return Float.parseFloat(s.substring(start, i));
            } catch (Exception e) {
                return 0f;
            }
        }
    }
}
