package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import java.util.Comparator;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/* loaded from: classes.dex */
public class Storage {
    public static int getTransportColor(Context context, int i) {
        if (i == 4) {
            return ContextCompat.getColor(context, R.color.trolley_color);
        }
        if (i == 1) {
            return ContextCompat.getColor(context, R.color.bus_color);
        }
        if (i == 2) {
            return ContextCompat.getColor(context, R.color.minibus_color);
        }
        if (i == 8) {
            return ContextCompat.getColor(context, R.color.tram_color);
        }
        return -16777216;
    }

    public static int getTransportColor(Context context, int i, boolean z) {
        if (z) {
            if (i == 4) {
                return ContextCompat.getColor(context, R.color.trolley_dark);
            }
            if (i == 1) {
                return ContextCompat.getColor(context, R.color.bus_dark);
            }
            if (i == 2) {
                return ContextCompat.getColor(context, R.color.mini_dark);
            }
            if (i == 8) {
                return ContextCompat.getColor(context, R.color.tram_dark);
            }
        }
        return getTransportColor(context, i);
    }

    public static GradientDrawable getTransportDrawable(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(15.0f);
        return gradientDrawable;
    }

    public static GradientDrawable getTransportRouteDrawable(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor("#eeeeee"));
        gradientDrawable.setCornerRadius(15.0f);
        gradientDrawable.setStroke(2, i);
        return gradientDrawable;
    }

    public static void setTextViewBackground(TextView textView, Drawable drawable) {
        if (Build.VERSION.SDK_INT >= 16) {
            textView.setBackground(drawable);
        } else {
            textView.setBackgroundDrawable(drawable);
        }
    }

    public static int getTransportColor(Context context, NewRoute newRoute) {
        return getTransportColor(context, newRoute.getIntType());
    }

    public static int getTransportColor(Context context, String str) {
        return getTransportColor(context, getRouteIntType(str));
    }

    public static String getRouteLongName(Context context, NewRoute newRoute) {
        if (Character.isDigit(newRoute.getNum().charAt(newRoute.getNum().length() - 1))) {
            if (newRoute.getIntType() == 2) {
                return newRoute.getNum() + "-я " + getNameOfType(context, newRoute).toLowerCase();
            }
            return newRoute.getNum() + "-й " + getNameOfType(context, newRoute).toLowerCase();
        }
        return getNameOfType(context, newRoute) + " " + newRoute.getNum();
    }

    private static String getNameOfType(Context context, NewRoute newRoute) {
        if (newRoute.getIntType() == 4) {
            return context.getString(R.string.trolley);
        }
        if (newRoute.getIntType() == 1) {
            return context.getString(R.string.bus);
        }
        if (newRoute.getIntType() == 2) {
            return context.getString(R.string.minibus);
        }
        return newRoute.getIntType() == 8 ? context.getString(R.string.tram) : "null";
    }

    public static Comparator<String> getRouteNumComparator() {
        return new Comparator() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$Storage$9brbt5Kajvr2bh9g1wtwpmksCP0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return Storage.lambda$getRouteNumComparator$1((String) obj, (String) obj2);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$getRouteNumComparator$1(String str, String str2) {
        Pattern compile = Pattern.compile("\\d+");
        Matcher matcher = compile.matcher(str);
        Matcher matcher2 = compile.matcher(str2);
        if (!matcher.find() || !matcher2.find()) {
            return str.compareTo(str2);
        }
        MatchResult matchResult = matcher.toMatchResult();
        String substring = str.substring(matchResult.start(), matchResult.end());
        MatchResult matchResult2 = matcher2.toMatchResult();
        int compareTo = Integer.valueOf(substring).compareTo(Integer.valueOf(str2.substring(matchResult2.start(), matchResult2.end())));
        return compareTo == 0 ? str.compareTo(str2) : compareTo;
    }

    public static Drawable getThemedDrawable(Context context, int i) {
        return getThemedDrawable(context, i, R.attr.iconColor);
    }

    /** Рисунок, окрашенный цветом темы из указанного атрибута (например, textColorPrimary). */
    public static Drawable getThemedDrawable(Context context, int i, int attr) {
        Drawable mutate = ContextCompat.getDrawable(context, i).mutate();
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attr, typedValue, true);
        mutate.setColorFilter(resolveColor(context, typedValue), PorterDuff.Mode.SRC_ATOP);
        return mutate;
    }

    private static int resolveColor(Context context, TypedValue typedValue) {
        if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return typedValue.data;
        }
        try {
            if (typedValue.resourceId != 0) {
                ColorStateList list = ContextCompat.getColorStateList(context, typedValue.resourceId);
                if (list != null) {
                    return list.getDefaultColor();
                }
                return ContextCompat.getColor(context, typedValue.resourceId);
            }
        } catch (Throwable ignored) {
        }
        return typedValue.data;
    }

    public static Drawable getColoredDrawable(Context context, int i, int i2) {
        Drawable mutate = ContextCompat.getDrawable(context, i).mutate();
        mutate.setColorFilter(ResourcesCompat.getColor(context.getResources(), i2, null), PorterDuff.Mode.SRC_ATOP);
        return mutate;
    }

    public static int getRouteIntType(String str) {
        return RouteId.parseType(str);
    }

    public static String getRouteNameOfType(Context context, int i, boolean z) {
        if (i == 1) {
            if (z) {
                return context.getString(R.string.bus);
            }
            return context.getString(R.string.buses);
        } else if (i == 2) {
            if (z) {
                return context.getString(R.string.minibus);
            }
            return context.getString(R.string.minibuses);
        } else if (i == 4) {
            if (z) {
                return context.getString(R.string.trolley);
            }
            return context.getString(R.string.trolleys);
        } else if (i == 8) {
            if (z) {
                return context.getString(R.string.tram);
            }
            return context.getString(R.string.trams);
        } else {
            return "Неизвестный вид транспорта";
        }
    }

    public static String getRouteTypeNameForNum(Context context, int i, int i2) {
        if (i2 >= 10 && i2 <= 20) {
            return getRouteTypeName(context, i, 0);
        }
        return getRouteTypeName(context, i, i2 % 10);
    }

    private static String getRouteTypeName(Context context, int i, int i2) {
        if (i == 1) {
            return getBusName(context, i2);
        }
        if (i == 2) {
            return getMinibusName(context, i2);
        }
        if (i == 4) {
            return getTrolleyName(context, i2);
        }
        return i == 8 ? getTramName(context, i2) : "Неизвестный вид транспорта";
    }

    private static String getBusName(Context context, int i) {
        if (i == 1) {
            return context.getString(R.string.bus);
        }
        if (i == 0 || i > 4) {
            return context.getString(R.string.bus_more5);
        }
        if (i == 2 || i == 3 || i == 4) {
            return context.getString(R.string.bus_less5);
        }
        return context.getString(R.string.bus);
    }

    private static String getMinibusName(Context context, int i) {
        if (i == 1) {
            return context.getString(R.string.minibus);
        }
        if (i == 0 || i > 4) {
            return context.getString(R.string.minibus_more5);
        }
        if (i == 2 || i == 3 || i == 4) {
            return context.getString(R.string.minibus_less5);
        }
        return context.getString(R.string.minibus);
    }

    private static String getTrolleyName(Context context, int i) {
        if (i == 1) {
            return context.getString(R.string.trolley);
        }
        if (i == 0 || i > 4) {
            return context.getString(R.string.trolley_more5);
        }
        if (i == 2 || i == 3 || i == 4) {
            return context.getString(R.string.trolley_less5);
        }
        return context.getString(R.string.trolley);
    }

    private static String getTramName(Context context, int i) {
        if (i == 1) {
            return context.getString(R.string.tram);
        }
        if (i == 0 || i > 4) {
            return context.getString(R.string.tram_more5);
        }
        if (i == 2 || i == 3 || i == 4) {
            return context.getString(R.string.tram_less5);
        }
        return context.getString(R.string.tram);
    }
}
