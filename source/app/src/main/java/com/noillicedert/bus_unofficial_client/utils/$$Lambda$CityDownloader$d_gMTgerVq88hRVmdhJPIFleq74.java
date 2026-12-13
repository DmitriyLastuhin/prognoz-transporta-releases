package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import io.reactivex.ObservableEmitter;
import io.reactivex.functions.BiFunction;
import io.reactivex.functions.Consumer;
/* compiled from: lambda */
/* renamed from: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74  reason: invalid class name */
/* loaded from: classes.dex */
public final /* synthetic */ class $$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74 implements BiFunction {
    public static final /* synthetic */ $$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74 INSTANCE = new $$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74();

    private /* synthetic */ $$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74() {
    }

    @Override // io.reactivex.functions.BiFunction
    public final Object apply(Object obj, Object obj2) throws Exception {
        Consumer initializationConsumer;
        initializationConsumer = CityDownloader.getInitializationConsumer((Context) obj, (ObservableEmitter) obj2);
        return initializationConsumer;
    }
}
