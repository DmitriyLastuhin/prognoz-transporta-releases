package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.text.TextUtils;
import com.noillicedert.bus_unofficial_client.activities.CityPickerActivity;
import com.noillicedert.bus_unofficial_client.entities.CityUrl;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.utils.CityDownloader;
import com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.ObservableSource;
import io.reactivex.Observer;
import io.reactivex.Single;
import io.reactivex.functions.Action;
import io.reactivex.functions.BiFunction;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.functions.IntFunction;
import java.io.File;
import java.io.FileInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;
/* loaded from: classes.dex */
public class CityDownloader {
    /* JADX INFO: Access modifiers changed from: private */
    public static NewCity downloadCity(CityUrl cityUrl) throws Exception {
        try {
            String config = staticDownload(cityUrl.getConfigUrl());
            NewCity parseConfig = parseConfig(config);
            parseConfig.setRouteTypes(WamRouteTypes.parseConfig(config));
            parseConfig.setName(cityUrl.getName());
            parseConfig.setUrl(cityUrl.getUrl(), cityUrl.isSecure());
            parseConfig.setHasMobile(false);
            return parseConfig;
        } catch (Exception e) {
            throw new Exception("Ошибка получения данных о городе " + cityUrl.getName() + ": сервер не ответил на " + cityUrl.getConfigUrl(), e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$fakeFavoriteStopsRetriever$11(CityInfo cityInfo) throws Exception {
    }

    public static Observable<ProgressInfo> reactiveUpdate(Context context, String str, String str2, boolean z) {
        return reactiveExecute(context, getCityRetriever(str, str2, z), new BiFunction() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$XF4ed7mdGU3hZu6x2e4OiBTWoyU
            @Override // io.reactivex.functions.BiFunction
            public final Object apply(Object obj, Object obj2) throws Exception {
                Consumer updateConsumer;
                updateConsumer = CityDownloader.getUpdateConsumer((Context) obj, (ObservableEmitter) obj2);
                return updateConsumer;
            }
        }, new Function() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$rMZIv_MQqb8LaG_3gqqFQ5WgCnw
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                Consumer fakeFavoriteStopsRetriever;
                fakeFavoriteStopsRetriever = CityDownloader.fakeFavoriteStopsRetriever((Context) obj);
                return fakeFavoriteStopsRetriever;
            }
        });
    }

    public static Observable<ProgressInfo> reactiveInitialization(Context context, String str, String str2, boolean z) {
        return reactiveExecute(context, getCityRetriever(str, str2, z), $$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74.INSTANCE, $$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8.INSTANCE);
    }

    public static Observable<ProgressInfo> reactiveMigration(Context context, String str, List<CityUrl> list) {
        return reactiveExecute(context, getCityRetriever(context, str, list), $$Lambda$CityDownloader$d_gMTgerVq88hRVmdhJPIFleq74.INSTANCE, $$Lambda$CityDownloader$5u7h9NJMZbTeIu30yWrnnIcnJY8.INSTANCE);
    }

    private static Observable<ProgressInfo> reactiveExecute(final Context context, final IntFunction<CityUrl> intFunction, final BiFunction<Context, ObservableEmitter<ProgressInfo>, Consumer<CityInfo>> biFunction, final Function<Context, Consumer<CityInfo>> function) {
        return Observable.create(new ObservableOnSubscribe() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$LARW-ZQ4wp61E-FlW7TybputwJk
            @Override // io.reactivex.ObservableOnSubscribe
            public final void subscribe(ObservableEmitter observableEmitter) throws Exception {
                CityDownloader.lambda$reactiveExecute$7(intFunction, function, context, biFunction, observableEmitter);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$reactiveExecute$7(IntFunction intFunction, Function function, Context context, BiFunction biFunction, final ObservableEmitter observableEmitter) throws Exception {
        Observable doOnNext = Observable.just(intFunction.apply(0)).doOnNext(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$C-gIDaTKG-cLK03MbpM--5q7yWo
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                CityUrl cityUrl = (CityUrl) obj;
                observableEmitter.onNext(new CityDownloader.ProgressInfo("Загрузка сведений", 2, 0));
            }
        }).map(new Function() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$daOvsHn6N9OJZEy4w7HsA0K8ktY
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                NewCity downloadCity;
                downloadCity = CityDownloader.downloadCity((CityUrl) obj);
                return downloadCity;
            }
        }).timeout(30L, TimeUnit.SECONDS, new ObservableSource() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$oenTobepLTN1q703yTw_iEYNbW0
            @Override // io.reactivex.ObservableSource
            public final void subscribe(Observer observer) {
                observableEmitter.onError(new Exception("Превышено время ожидания"));
            }
        }).doOnNext(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$18ndQEzYdpVL0wkj9yICm5wn0_U
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                NewCity newCity = (NewCity) obj;
                observableEmitter.onNext(new CityDownloader.ProgressInfo("Загрузка остановок и маршрутов", 2, 1));
            }
        }).map(new Function() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$F732K96jL9pQ8NHAbh7ysthgzCE
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                return CityDownloader.lambda$null$4((NewCity) obj);
            }
        }).timeout(30L, TimeUnit.SECONDS, new ObservableSource() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$lcU8JapUk8ovrnUaOlpTzEztLE4
            @Override // io.reactivex.ObservableSource
            public final void subscribe(Observer observer) {
                observableEmitter.onError(new Exception("Превышено время ожидания"));
            }
        }).doOnNext(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$vsSh7RhZWRuyPmkpZu-9h6QU1a0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                CityDownloader.CityInfo cityInfo = (CityDownloader.CityInfo) obj;
                observableEmitter.onNext(new CityDownloader.ProgressInfo("Файлы для города загружены", 2, 2));
            }
        }).doOnNext((Consumer) function.apply(context)).doOnNext((Consumer) biFunction.apply(context, observableEmitter));
        observableEmitter.getClass();
        doOnNext.doOnDispose(new Action() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$cNfhxNuUxARS4fAumC4Dz3GJOcQ
            @Override // io.reactivex.functions.Action
            public final void run() throws Exception {
                observableEmitter.onComplete();
            }
        }).blockingFirst();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ CityInfo lambda$null$4(final NewCity newCity) throws Exception {
        return (CityInfo) Observable.combineLatest(downloadStations(newCity), staticDownloadRoutes(newCity), new BiFunction() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$nxoQSJziI3d6LV0KqxAOhv-VL-k
            @Override // io.reactivex.functions.BiFunction
            public final Object apply(Object obj, Object obj2) throws Exception {
                return CityDownloader.lambda$null$3(newCity, (String) obj, (String) obj2);
            }
        }).blockingSingle();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ CityInfo lambda$null$3(NewCity newCity, String str, String str2) throws Exception {
        return new CityInfo(str2, str, newCity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Consumer<CityInfo> getUpdateConsumer(final Context context, final ObservableEmitter<ProgressInfo> observableEmitter) {
        return new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$9cP-eyXJGiziWhVvyyX1hDBMOP8
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                CityDownloader.lambda$getUpdateConsumer$8(context, observableEmitter, (CityDownloader.CityInfo) obj);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$getUpdateConsumer$8(Context context, final ObservableEmitter observableEmitter, CityInfo cityInfo) throws Exception {
        final AtomicInteger atomicInteger = new AtomicInteger();
        final AtomicInteger atomicInteger2 = new AtomicInteger();
        new CityDBUpdater(context, new CityDBUpdater.DBSavingListener() { // from class: com.noillicedert.bus_unofficial_client.utils.CityDownloader.1
            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onCityInserted() {
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onStopSaveStarted(int i) {
                atomicInteger2.set(i);
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onRouteSaveStarted(int i) {
                atomicInteger.set(i);
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onStopSaved(int i) {
                observableEmitter.onNext(new ProgressInfo("Сохранение остановок", atomicInteger2.get(), i));
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onRouteSaved(int i) {
                observableEmitter.onNext(new ProgressInfo("Сохранение маршрутов", atomicInteger.get(), i));
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onSaveFinished(String str) {
                observableEmitter.onComplete();
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onError(String str) {
                observableEmitter.onError(new Exception(str));
            }
        }).updateCityData(cityInfo.city, cityInfo.stops, cityInfo.routes);
        GlobalDatabaseHelper.setCurrentCityId(context, cityInfo.city.getId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Consumer<CityInfo> getInitializationConsumer(final Context context, final ObservableEmitter<ProgressInfo> observableEmitter) {
        return new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$KVragGk6VGuLoolRgEU43zY8v7c
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                CityDownloader.lambda$getInitializationConsumer$9(context, observableEmitter, (CityDownloader.CityInfo) obj);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$getInitializationConsumer$9(Context context, final ObservableEmitter observableEmitter, CityInfo cityInfo) throws Exception {
        final AtomicInteger atomicInteger = new AtomicInteger();
        final AtomicInteger atomicInteger2 = new AtomicInteger();
        new CityDBUpdater(context, new CityDBUpdater.DBSavingListener() { // from class: com.noillicedert.bus_unofficial_client.utils.CityDownloader.2
            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onCityInserted() {
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onStopSaveStarted(int i) {
                atomicInteger2.set(i);
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onRouteSaveStarted(int i) {
                atomicInteger.set(i);
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onStopSaved(int i) {
                observableEmitter.onNext(new ProgressInfo("Сохранение остановок", atomicInteger2.get(), i));
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onRouteSaved(int i) {
                observableEmitter.onNext(new ProgressInfo("Сохранение маршрутов", atomicInteger.get(), i));
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onSaveFinished(String str) {
                observableEmitter.onComplete();
            }

            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.DBSavingListener
            public void onError(String str) {
                observableEmitter.onError(new Exception(str));
            }
        }).saveInfo(cityInfo.city, cityInfo.stops, cityInfo.routes, cityInfo.favoriteStops);
        GlobalDatabaseHelper.setCurrentCityId(context, cityInfo.city.getId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Consumer<CityInfo> favoriteStopsRetriever(final Context context) {
        return new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$iyCnRKguJUf_BwfS64CEWEsCnLM
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                CityDownloader.CityInfo cityInfo = (CityDownloader.CityInfo) obj;
                cityInfo.favoriteStops = PreferenceStorage.getFavoritesStops(context, cityInfo.city);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Consumer<CityInfo> fakeFavoriteStopsRetriever(Context context) {
        return new Consumer() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$3MFSY0Xhi2r7nYyfIyowWMCzLMc
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                CityDownloader.lambda$fakeFavoriteStopsRetriever$11((CityDownloader.CityInfo) obj);
            }
        };
    }

    private static IntFunction<CityUrl> getCityRetriever(final String str, final String str2, final boolean z) {
        return new IntFunction() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$HKFXBri-bSt9DLHcl9tF4KuEnsc
            @Override // io.reactivex.functions.IntFunction
            public final Object apply(int i) throws Exception {
                return CityDownloader.lambda$getCityRetriever$12(str, str2, z, i);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ CityUrl lambda$getCityRetriever$12(String str, String str2, boolean z, int i) throws Exception {
        return new CityUrl(str, str2, z);
    }

    private static IntFunction<CityUrl> getCityRetriever(final Context context, final String str, final List<CityUrl> list) {
        return new IntFunction() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$7K5zWlKFRD-UEsY9RFVNDIZ2L7g
            @Override // io.reactivex.functions.IntFunction
            public final Object apply(int i) throws Exception {
                CityUrl cityUrl;
                cityUrl = CityDownloader.getCityUrl(context, str, list);
                return cityUrl;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CityUrl getCityUrl(Context context, String str, List<CityUrl> list) throws Exception {
        try {
            String string = new JSONObject(CityPickerActivity.readAllData(new FileInputStream(new File(context.getFilesDir(), str + "-info.json")))).getString("name");
            for (CityUrl cityUrl : list) {
                if (cityUrl.getName().equals(string)) {
                    return cityUrl;
                }
            }
            throw new Exception("Ошибка получения данных о городе");
        } catch (Exception e) {
            throw new Exception("Ошибка получения данных о городе", e);
        }
    }

    private static Observable<String> downloadStations(final NewCity newCity) {
        return Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$O8DbdGBXnOniUQAl82-keWVz0wM
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                String staticDownload;
                staticDownload = CityDownloader.staticDownload(newCity.getStationsUrl());
                return staticDownload;
            }
        }).toObservable();
    }

    private static Observable<String> staticDownloadRoutes(final NewCity newCity) {
        return Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.utils.-$$Lambda$CityDownloader$-z6fGnEmpJzyx5g1-K9ih19JMdA
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                String staticDownload;
                staticDownload = CityDownloader.staticDownload(newCity.getRoutesUrl());
                return staticDownload;
            }
        }).toObservable();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String staticDownload(String str) throws Exception {
        try {
            String response = HtmlHelper.getResponse(new URL(str));
            if (TextUtils.isEmpty(response)) {
                throw new Exception("Ошибка при загрузке");
            }
            return response;
        } catch (MalformedURLException unused) {
            throw new Exception("Ошибка при загрузке");
        }
    }

    /* loaded from: classes.dex */
    public static class CityInfo {
        public NewCity city;
        public String favoriteStops;
        public String routes;
        public String stops;

        public CityInfo(String str, String str2, NewCity newCity) {
            this.routes = str;
            this.stops = str2;
            this.city = newCity;
        }
    }

    /* loaded from: classes.dex */
    public static class ProgressInfo {
        public int max;
        public String message;
        public int progress;

        ProgressInfo(String str, int i, int i2) {
            this.message = str;
            this.max = i;
            this.progress = i2;
        }
    }

    private static NewCity parseConfig(String str) {
        int indexOf = str.indexOf(34, str.indexOf(".city")) + 1;
        String substring = str.substring(indexOf, str.indexOf(34, indexOf));
        int indexOf2 = str.indexOf(123, str.indexOf(".center")) + 1;
        String substring2 = str.substring(indexOf2, str.indexOf(125, indexOf2));
        StringBuilder sb = new StringBuilder(substring2.substring(substring2.indexOf("t:") + 2, substring2.indexOf(44)));
        StringBuilder sb2 = new StringBuilder(substring2.substring(substring2.indexOf("g:") + 2));
        StringBuilder deleteCharAt = sb.deleteCharAt(sb.indexOf("."));
        StringBuilder deleteCharAt2 = sb2.deleteCharAt(sb2.indexOf("."));
        int parseInt = Integer.parseInt(deleteCharAt.toString().trim());
        int parseInt2 = Integer.parseInt(deleteCharAt2.toString().trim());
        int indexOf3 = str.indexOf(34, str.indexOf("tText")) + 1;
        return new NewCity(substring, str.substring(indexOf3, str.indexOf(";", indexOf3) - 1).replace("\\", ""), parseInt, parseInt2);
    }
}
