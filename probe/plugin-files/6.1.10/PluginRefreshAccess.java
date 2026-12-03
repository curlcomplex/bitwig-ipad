import com.bitwig.flt.app.ZCd;
import com.bitwig.flt.prefs.I2M;
import com.bitwig.flt.prefs.htt;
import java.io.File;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

final class PluginRefreshAccess {
    static boolean schedule(Runnable refresh) {
        dqY app = dqY.qXe();
        if (app == null) return false;
        app.asyncExec(refresh);
        return true;
    }

    static void visitLocations(BiConsumer<File, BooleanSupplier> visitor) {
        ZCd app = ZCd.z31();
        if (app == null) return;
        var preferences = app.Qlb();
        if (preferences == null || preferences.xbu() == null) return;
        for (Object item : I2M.oUy.sxw(preferences.xbu())) {
            if (!(item instanceof htt location)) continue;
            visitor.accept(location.byo(), () -> {
                uC scanner = location.KvU();
                if (scanner == null) return false;
                scanner.sxw(false, true);
                return true;
            });
        }
    }
}
