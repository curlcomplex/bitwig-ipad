import com.bitwig.flt.app.Hvv;
import com.bitwig.flt.prefs.EKq;
import com.bitwig.flt.prefs.Mv;
import java.io.File;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

final class PluginRefreshAccess {
    static boolean schedule(Runnable refresh) {
        drf app = drf.EO();
        if (app == null) return false;
        app.asyncExec(refresh);
        return true;
    }

    static void visitLocations(BiConsumer<File, BooleanSupplier> visitor) {
        Hvv app = Hvv.mEL();
        if (app == null) return;
        var preferences = app.oHY();
        if (preferences == null || preferences.Fhl() == null) return;
        for (Object item : Mv.sCA.beI(preferences.Fhl())) {
            if (!(item instanceof EKq location)) continue;
            visitor.accept(location.ymo(), () -> {
                uz scanner = location.Bqk();
                if (scanner == null) return false;
                scanner.beI(false, true);
                return true;
            });
        }
    }
}
