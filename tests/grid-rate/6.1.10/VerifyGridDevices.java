import com.bitwig.flt.document.core.master.alb;
import com.bitwig.flt.document.core.master.device.OnC;
import com.bitwig.flt.document.core.master.device.OzW;
import com.bitwig.flt.document.core.master.device.Uek;
import com.bitwig.flt.document.core.master.device.VyR;
import com.bitwig.flt.document.file.jkG;
import java.io.File;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

final class VerifyGridDevices {
    public static void main(String[] args) throws Exception {
        Path library = Path.of(args[0], "Contents", "Resources", "Library");
        Path scratch = Path.of(args[1]);
        prepareModel(scratch, 48000, 256);
        verifyDevices(library);
        extractClockQuantize(library, scratch);
        oqb.PDZ();
        System.exit(0);
    }

    static void prepareModel(Path scratch, int sampleRate, int blockSize) {
        var schema = alb.sxw();
        jkG.sxw(schema);
        oqb.sxw(new oqb(sampleRate, blockSize));

        // The stock file readers need a locale and a cache path even when run
        // without the app. A call outside this narrow fixture fails the test.
        eKH.sxw((mM1) Proxy.newProxyInstance(mM1.class.getClassLoader(), new Class<?>[]{mM1.class},
            (proxy, method, parameters) -> switch (method.getName()) {
                case "z_" -> scratch.toFile();
                case "Cim" -> schema;
                case "pa" -> new HYH(null, 1);
                case "HBK" -> Locale.ROOT;
                default -> throw new UnsupportedOperationException(method.toString());
            }));
    }

    static void verifyDevices(Path library) throws Exception {
        for (String name : new String[]{"Poly Grid", "FX Grid", "Note Grid"}) {
            File file = library.resolve("devices").resolve(name + ".bwdevice").toFile();
            var owner = OnC.sxw((VyR) jkG.upb().sxw(file));
            if (!GridGraphProfile.isFactory(owner) || !GridGraphProfile.qualifies(owner))
                throw new AssertionError("Stock device did not qualify: " + name);
            System.out.println("Stock device qualified: " + name);
        }
    }

    private static void extractClockQuantize(Path library, Path scratch) throws Exception {
        var file = library.resolve("modules").resolve("Clock Quantize.bwmodule").toFile();
        var module = Uek.sxw((OzW) jkG.cyM().sxw(file));
        if (!GridGraphProfile.qualifiedModule(module))
            throw new AssertionError("Stock Clock Quantize module did not qualify");
        try (java.util.stream.Stream<?> atoms = module.wql()) {
            var sources = atoms.filter(uVJ.class::isInstance)
                .map(uVJ.class::cast).map(GridGraphProfile::originalInput)
                .filter(GHX.class::isInstance).toList();
            if (sources.size() != 1)
                throw new AssertionError("Expected one stock embedded Clock Quantize source");
            Files.write(scratch.resolve("clock-quantize.nitrobin"), sources.getFirst().FUU());
        }
    }
}
