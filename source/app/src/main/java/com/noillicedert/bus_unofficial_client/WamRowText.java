package com.noillicedert.bus_unofficial_client;
/* loaded from: classes.dex */
public final class WamRowText {
    private WamRowText() {
    }

    private static void add(StringBuilder sb, String str) {
        if (str != null) {
            String trim = str.trim();
            if (trim.length() == 0) {
                return;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(trim);
        }
    }

    public static String join(String str, String str2) {
        StringBuilder sb = new StringBuilder();
        add(sb, str);
        add(sb, str2);
        if (sb.length() == 0) {
            return null;
        }
        return sb.toString();
    }
}
