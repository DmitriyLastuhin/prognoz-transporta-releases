package com.noillicedert.bus_unofficial_client.utils;
/* loaded from: classes.dex */
public class FakeGosNumGenerator {
    private static char toRussianChar(char c) {
        switch (c) {
            case 'a':
                return (char) 1040;
            case 'b':
                return (char) 1042;
            case 'c':
                return (char) 1045;
            case 'd':
                return (char) 1050;
            case 'e':
                return (char) 1052;
            case 'f':
                return (char) 1053;
            case 'g':
                return (char) 1054;
            case 'h':
                return (char) 1056;
            case 'i':
                return (char) 1057;
            case 'j':
                return (char) 1058;
            case 'k':
                return (char) 1059;
            case 'l':
                return (char) 1061;
            default:
                return '?';
        }
    }

    public static String generateNumber(String str) {
        return translate(Long.toString(Long.parseLong(str), 22));
    }

    private static String translate(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            sb.append(translateChar(str.charAt(i)));
        }
        if (sb.length() >= 6) {
            sb.delete(sb.length() - 6, sb.length());
        }
        sb.append("(Без номера)");
        return sb.toString();
    }

    private static char translateChar(char c) {
        return Character.isDigit(c) ? c : toRussianChar(c);
    }
}
