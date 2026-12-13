package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
/* compiled from: lambda */
/* renamed from: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8  reason: invalid class name */
/* loaded from: classes.dex */
public final /* synthetic */ class $$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8 implements Function {
    public static final /* synthetic */ $$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8 INSTANCE = new $$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8();

    private /* synthetic */ $$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8() {
    }

    @Override // io.reactivex.functions.Function
    public final Object apply(Object obj) throws Exception {
        Consumer favoriteStopsRetriever;
        favoriteStopsRetriever = CityDownloader.favoriteStopsRetriever((Context) obj);
        return favoriteStopsRetriever;
    }
}
