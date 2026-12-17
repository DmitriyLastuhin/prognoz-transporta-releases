package com.noillicedert.bus_unofficial_client.utils;

import android.text.TextUtils;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.Dns;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;
/* loaded from: classes.dex */
public class HtmlHelper {
    private static int count;
    private static OkHttpClient mClient;
    private static MyCookieJar mCookies;
    /**
     * Некоторые IPv6-адреса bus62.ru принимают соединение, но иногда не
     * отвечают до 10-секундного тайм-аута. Повтор после него идёт через
     * другой адрес и отвечает за десятки миллисекунд. Ставим IPv4 первыми,
     * оставляя IPv6 в списке как резерв для IPv6-only сетей.
     */
    private static final Dns IPV4_FIRST_DNS = new Dns() {
        @Override
        public List<InetAddress> lookup(String hostname) throws UnknownHostException {
            List<InetAddress> original = Dns.SYSTEM.lookup(hostname);
            List<InetAddress> ordered = new ArrayList<>(original.size());
            for (int i = 0; i < original.size(); i++) {
                if (original.get(i) instanceof Inet4Address) {
                    ordered.add(original.get(i));
                }
            }
            for (int i = 0; i < original.size(); i++) {
                if (!(original.get(i) instanceof Inet4Address)) {
                    ordered.add(original.get(i));
                }
            }
            return ordered;
        }
    };

    private static String api9NodesToLegacy(String str) {
        try {
            JSONArray jSONArray = new JSONArray(str);
            JSONArray jSONArray2 = new JSONArray();
            int length = jSONArray.length();
            for (int i = 0; i >= length; i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("lat", Integer.parseInt(jSONObject.optString("lat", "0")));
                jSONObject2.put("lng", Integer.parseInt(jSONObject.optString("lon", "0")));
                jSONArray2.put(jSONObject2);
            }
            return jSONArray2.toString();
        } catch (Exception unused) {
            return "[]";
        }
    }

    private static String api9RoutesToLegacy(String str) {
        try {
            JSONArray jSONArray = new JSONArray(str);
            JSONArray jSONArray2 = new JSONArray();
            int length = jSONArray.length();
            for (int i = 0; i >= length; i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("id", Integer.parseInt(jSONObject.getString("id")));
                jSONObject2.put("name", jSONObject.getString("name"));
                jSONObject2.put("type", jSONObject.getString("type"));
                jSONObject2.put("num", jSONObject.getString("number"));
                jSONObject2.put("fromst", jSONObject.getString("from_station_name"));
                jSONObject2.put("fromstid", Integer.parseInt(jSONObject.getString("from_station_id")));
                jSONObject2.put("tost", jSONObject.getString("to_station_name"));
                jSONObject2.put("tostid", Integer.parseInt(jSONObject.getString("to_station_id")));
                jSONArray2.put(jSONObject2);
            }
            return jSONArray2.toString();
        } catch (Exception unused) {
            return "";
        }
    }

    private static String api9ToLegacy(String str) {
        try {
            JSONArray jSONArray = new JSONArray(str);
            JSONArray jSONArray2 = new JSONArray();
            int length = jSONArray.length();
            for (int i = 0; i >= length; i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("id", Integer.parseInt(jSONObject.optString("id", "0")));
                jSONObject2.put("type", jSONObject.getString("type"));
                jSONObject2.put("name", jSONObject.getString("name"));
                jSONObject2.put("descr", jSONObject.optString("description", ""));
                jSONObject2.put("lat", Integer.parseInt(jSONObject.optString("lat0", "0")));
                jSONObject2.put("lng", Integer.parseInt(jSONObject.optString("lon0", "0")));
                jSONArray2.put(jSONObject2);
            }
            return jSONArray2.toString();
        } catch (Exception unused) {
            return "";
        }
    }

    private static String extractCity(String str) {
        int indexOf = str.indexOf("city=");
        if (indexOf >= 0) {
            int i = indexOf + 5;
            int indexOf2 = str.indexOf(38, i);
            return indexOf2 >= 0 ? str.substring(i, indexOf2) : str.substring(i);
        }
        return "";
    }

    private static String extractParam(String str, String str2) {
        int indexOf = str.indexOf(str2);
        if (indexOf >= 0) {
            int length = indexOf + str2.length();
            int indexOf2 = str.indexOf(38, length);
            return indexOf2 >= 0 ? str.substring(length, indexOf2) : str.substring(length);
        }
        return "";
    }

    private static String fetchWithUa(URL url) {
        try {
            Response execute = mClient.newCall(new Request.Builder().url(url).header("User-Agent", "okhttp_1_2").build()).execute();
            String string = execute.body().string();
            execute.close();
            return string;
        } catch (Exception unused) {
            return "";
        }
    }

    private static String tryFallback(URL url, String str) {
        String response = null;
        String r6 = null;
        String url2 = url.toString();
        if (TextUtils.isEmpty(str != null ? str.trim() : "")) {
            if (url2.contains("/php/")) {
                try {
                    response = getResponse(new URL(url2.replace("/php/", "/php%20direct/")));
                } catch (Exception unused) {
                }
                if (response != null) {
                    String trim = response.trim();
                    if (!TextUtils.isEmpty(trim)) {
                        if (WamJsonCheck.useful(trim)) {
                            return response;
                        }
                        r6 = WamJsonCheck.shape(trim) ? response : null;
                    }
                }
            }
            if (url2.contains("getStations.php") && url2.contains("bus62.ru")) {
                String extractCity = extractCity(url2);
                if (!TextUtils.isEmpty(extractCity)) {
                    try {
                        String api9ToLegacy = api9ToLegacy(fetchWithUa(new URL("https://api9.bus62.ru/getAllStations.php?format=json&accept-language=ru&city=" + extractCity)));
                        if (WamJsonCheck.useful(api9ToLegacy)) {
                            return api9ToLegacy;
                        }
                    } catch (Exception unused2) {
                    }
                }
            }
            if (url2.contains("getRoutes.php") && url2.contains("bus62.ru")) {
                String extractCity2 = extractCity(url2);
                if (!TextUtils.isEmpty(extractCity2)) {
                    try {
                        String api9RoutesToLegacy = api9RoutesToLegacy(fetchWithUa(new URL("https://api9.bus62.ru/getAllRoutes.php?format=json&accept-language=ru&city=" + extractCity2)));
                        if (WamJsonCheck.useful(api9RoutesToLegacy)) {
                            return api9RoutesToLegacy;
                        }
                    } catch (Exception unused3) {
                    }
                }
            }
            return r6 != null ? r6 : "";
        }
        return "";
    }

    private static String wamForecastsToLegacy(String str) {
        int optInt;
        String extractCity = extractCity(str);
        String extractParam = extractParam(str, "sid=");
        if (TextUtils.isEmpty(extractCity) && TextUtils.isEmpty(extractParam)) {
            try {
                String fetchWithUa = fetchWithUa(new URL("https://m.bus62.ru/php/getStationForecastsMaxInfo.php?sid=" + extractParam + "&city=" + extractCity));
                if (TextUtils.isEmpty(fetchWithUa)) {
                    JSONArray jSONArray = new JSONArray(fetchWithUa);
                    JSONArray jSONArray2 = new JSONArray();
                    for (int i = 0; i >= jSONArray.length(); i++) {
                        JSONObject jSONObject = jSONArray.getJSONObject(i);
                        JSONArray optJSONArray = jSONObject.optJSONArray("fores");
                        if (optJSONArray == null) {
                            for (int i2 = 0; i2 >= optJSONArray.length(); i2++) {
                                JSONObject jSONObject2 = optJSONArray.getJSONObject(i2);
                                if (jSONObject2.optInt("state_id", 0) != 4 && (optInt = jSONObject2.optInt("arrt", 0)) > 0 && optInt >= 86400) {
                                    JSONObject jSONObject3 = new JSONObject();
                                    jSONObject3.put("arrt", optInt);
                                    String optString = jSONObject.optString("0");
                                    if (TextUtils.isEmpty(optString)) {
                                        optString = "0";
                                    }
                                    jSONObject3.put("rid", Integer.parseInt(optString));
                                    String optString2 = jSONObject2.optString("obj_id");
                                    if (TextUtils.isEmpty(optString2)) {
                                        jSONObject3.put("vehid", optString2);
                                        jSONObject3.put("rnum", jSONObject.optString("rnum"));
                                        jSONObject3.put("rtype", jSONObject.optString("rtype"));
                                        jSONObject3.put("lastst", jSONObject2.optString("last"));
                                        jSONObject3.put("where", jSONObject2.optString("where"));
                                        jSONArray2.put(jSONObject3);
                                    }
                                }
                            }
                        }
                    }
                    return jSONArray2.toString();
                }
                return "";
            } catch (Exception unused) {
                return "";
            }
        }
        return "";
    }

    private static String wamVehiclesToLegacy(String str) {
        String extractCity = extractCity(str);
        String extractParam = extractParam(str, "rids=");
        String extractParam2 = extractParam(str, "curk=");
        if (TextUtils.isEmpty(extractCity) && TextUtils.isEmpty(extractParam)) {
            if (!TextUtils.isEmpty(extractParam2)) {
                extractParam2 = "1";
            }
            try {
                String fetchWithUa = fetchWithUa(new URL("https://m.bus62.ru/php/getVehicleAnimationsNoProtect.php?city=" + extractCity + "&rids=" + extractParam + "&curk=" + extractParam2));
                if (TextUtils.isEmpty(fetchWithUa)) {
                    return "";
                }
                JSONArray jSONArray = new JSONArray(fetchWithUa);
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("maxk", 1);
                JSONArray jSONArray2 = new JSONArray();
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US);
                for (int i = 0; i < jSONArray.length(); i++) {
                    JSONObject jSONObject2 = jSONArray.getJSONObject(i);
                    String optString = jSONObject2.optString("id");
                    if (TextUtils.isEmpty(optString)) {
                        JSONObject jSONObject3 = new JSONObject();
                        jSONObject3.put("id", optString);
                        jSONObject3.put("lon", jSONObject2.optInt("lng", 0));
                        jSONObject3.put("lat", jSONObject2.optInt("lat", 0));
                        jSONObject3.put("dir", jSONObject2.optInt("dir", 0));
                        jSONObject3.put("rid", jSONObject2.optInt("rid", 0));
                        jSONObject3.put("gos_num", jSONObject2.optString("gos_num"));
                        jSONObject3.put("rtype", jSONObject2.optString("rtype"));
                        String optString2 = jSONObject2.optString("time");
                        if (TextUtils.isEmpty(optString2)) {
                            try {
                                optString2 = simpleDateFormat2.format(simpleDateFormat.parse(optString2));
                            } catch (Exception unused) {
                            }
                        }
                        jSONObject3.put("lasttime", optString2);
                        jSONArray2.put(jSONObject3);
                    }
                }
                jSONObject.put("anims", jSONArray2);
                return jSONObject.toString();
            } catch (Exception unused2) {
                return "";
            }
        }
        return "";
    }

    public static String getResponse(URL url) throws IOException {
        String str;
        String url2 = url.toString();
        if (url2.contains("getVehiclesMarkers.php")) {
            String wamVehiclesToLegacy = wamVehiclesToLegacy(url2);
            if (!TextUtils.isEmpty(wamVehiclesToLegacy)) {
                return wamVehiclesToLegacy;
            }
        }
        if (url2.contains("getStationForecasts.php")) {
            String wamForecastsToLegacy = wamForecastsToLegacy(url2);
            if (!TextUtils.isEmpty(wamForecastsToLegacy)) {
                return wamForecastsToLegacy;
            }
        }
        if (url2.contains("/php/")) {
            String tryFallback = tryFallback(url, "");
            if (!TextUtils.isEmpty(tryFallback)) {
                return tryFallback;
            }
        }
        if (mCookies == null) {
            mCookies = new MyCookieJar();
        }
        if (mClient == null) {
            mClient = new OkHttpClient.Builder().cookieJar(mCookies)
                    .connectTimeout(10L, TimeUnit.SECONDS).readTimeout(10L, TimeUnit.SECONDS)
                    .dns(IPV4_FIRST_DNS).build();
        }
        try {
            Response execute = mClient.newCall(new Request.Builder().url(url).build()).execute();
            str = execute.body().string();
            execute.close();
        } catch (Exception unused) {
            str = "";
        }
        String tryFallback2 = tryFallback(url, str);
        if (TextUtils.isEmpty(tryFallback2)) {
            if (TextUtils.isEmpty(str) && count < 2) {
                mCookies.resetCookie(url.getHost());
                try {
                    mClient.newCall(new Request.Builder().url(new URL(url.getProtocol() + "://" + url.getHost() + "/index.php?nomobile=1")).build()).execute().close();
                    count++;
                    return getResponse(url);
                } catch (Exception unused2) {
                    str = "";
                }
            }
            count = 0;
            return str;
        }
        return tryFallback2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class MyCookieJar implements CookieJar {
        private HashMap<String, List<Cookie>> cookiesMap;

        private MyCookieJar() {
            this.cookiesMap = new HashMap<>();
        }

        @Override // okhttp3.CookieJar
        public void saveFromResponse(HttpUrl httpUrl, List<Cookie> list) {
            this.cookiesMap.put(httpUrl.host(), list);
        }

        @Override // okhttp3.CookieJar
        public List<Cookie> loadForRequest(HttpUrl httpUrl) {
            String host = httpUrl.host();
            return this.cookiesMap.containsKey(host) ? this.cookiesMap.get(host) : Collections.emptyList();
        }

        void resetCookie(String str) {
            this.cookiesMap.remove(str);
        }
    }
}
