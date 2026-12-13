package com.noillicedert.bus_unofficial_client.activities;

import android.content.DialogInterface;
import androidx.core.app.ActivityCompat;
/* compiled from: MapActivity.kt */
/* loaded from: classes.dex */
final class MapActivity$onCreate$6 implements DialogInterface.OnClickListener {
    final /* synthetic */ MapActivity this$0;

    MapActivity$onCreate$6(MapActivity mapActivity) {
        this.this$0 = mapActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        ActivityCompat.requestPermissions(this.this$0, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 123);
    }
}
