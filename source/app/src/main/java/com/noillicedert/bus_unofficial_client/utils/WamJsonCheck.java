package com.noillicedert.bus_unofficial_client.utils;
/* loaded from: classes.dex */
public final class WamJsonCheck {
    public static boolean shape(String str) {
        if (str == null) {
            return false;
        }
        String trim = str.trim();
        if (trim.length() < 2) {
            return false;
        }
        char charAt = trim.charAt(0);
        return charAt == '[' || charAt == '{';
    }

    private WamJsonCheck() {
    }

    public static boolean useful(String str) {
        int indexOf;
        if (str == null) {
            return false;
        }
        String trim = str.trim();
        if (trim.length() < 2) {
            return false;
        }
        char charAt = trim.charAt(0);
        if (charAt != '[' && charAt != '{') {
            return false;
        }
        StringBuilder sb = new StringBuilder(trim.length());
        for (int i = 0; i < trim.length(); i++) {
            char charAt2 = trim.charAt(i);
            if (!Character.isWhitespace(charAt2)) {
                sb.append(charAt2);
            }
        }
        String sb2 = sb.toString();
        if (sb2.equals("[]") || sb2.equals("{}") || sb2.equals("{\"anims\":[]}")) {
            return false;
        }
        if (sb2.startsWith("{\"maxk\":") && (indexOf = sb2.indexOf(",\"anims\":[]}")) > 0 && indexOf + 12 == sb2.length()) {
            return false;
        }
        return true;
    }
}
