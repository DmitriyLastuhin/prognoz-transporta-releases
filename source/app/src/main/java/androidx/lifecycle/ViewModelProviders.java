package androidx.lifecycle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

/**
 * Совместимость со старым API androidx.lifecycle.ViewModelProviders,
 * который использовался в исходном приложении и удалён в новых версиях Lifecycle.
 */
@Deprecated
public final class ViewModelProviders {

    private ViewModelProviders() {
    }

    @NonNull
    public static ViewModelProvider of(@NonNull FragmentActivity activity) {
        return new ViewModelProvider(activity);
    }

    @NonNull
    public static ViewModelProvider of(@NonNull Fragment fragment) {
        return new ViewModelProvider(fragment);
    }
}
