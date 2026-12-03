import com.bitwig.flt.document.core.master.device.fSU;
import com.bitwig.flt.document.core.master.device.nC;
import com.bitwig.flt.document.core.master.device.Uek;
import com.bitwig.flt.document.core.master.device.mcM;
import com.bitwig.flt.document.core.master.device.OnC;
import com.bitwig.flt.packaging.core.nkx;
import com.bitwig.nitro.XLP;
import com.bitwig.nitro.SEN;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Read-only qualification for the exact original Grid factories. */
final class GridGraphProfile {
    private record Pulse(String source, int outlet) {}

    private static final Pulse GRID_VOICE = new Pulse("grid/voice_logic/grid_poly_logic.nitro",1);
    private static final class StockFactories {
        static final Map<UUID,Pulse> PULSES = Map.of(
            nkx.neY, GRID_VOICE,
            nkx.ugg, GRID_VOICE,
            nkx.yzu, new Pulse("polymer/polymer_poly_logic.nitro",2));
    }

    private static final class StockSource {
        static final Field PREFER_ARCHIVE = field("t3");
        static final Field PATH = field("upb");
        static final Field BINARY = field("cyM");
        static final Field PAYLOAD = field("FUU");

        private static Field field(String name) {
            try {
                Field field = kmS.class.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Stock Grid source layout differs",error);
            }
        }
    }

    static boolean isFactory(OnC owner) {
        if (owner.sYS() == null) return false;
        UUID id = owner.sxw();
        return id != null && StockFactories.PULSES.containsKey(id);
    }

    static boolean qualifies(OnC owner) {
        mcM grid = owner.sYS();
        if (grid == null) return false;
        try (var atoms = owner.wql()) {
            return qualifies(owner.sxw(),atoms.toList(),grid);
        }
    }

    static boolean qualifies(UUID type,List<?> outer,mcM grid) {
        Pulse pulse = type == null ? null : StockFactories.PULSES.get(type);
        if (pulse == null || !matchesPulseSource(outer,pulse) || !qualifiedSources(outer)) return false;
        for (Object child : grid.beK()) {
            if (!qualifiedModule((Uek)child)) return false;
        }
        return true;
    }

    static boolean qualifiedModule(Uek module) {
        var definition = module.voz();
        if (definition == null || !GridStockModuleIds.contains(definition.cyM())) return false;
        try (var atoms = module.wql()) {
            return qualifiedSources(atoms.toList());
        }
    }

    private static boolean qualifiedSources(List<?> atoms) {
        for (Object atom : atoms) {
            if (atom instanceof uVJ processor && !qualifiedSource(originalInput(processor))) return false;
        }
        return true;
    }

    private static boolean matchesPulseSource(List<?> outer,Pulse expected) {
        fSU input = null;
        for (Object atom : outer) {
            if (atom instanceof fSU candidate && "TRIGGER_IN".equals(candidate.ay_())) {
                if (input != null) return false;
                input = candidate;
            }
        }
        if (input == null || input.Agu() == null || input.Agu().cyM() != 1) return false;
        nC wire = input.Agu().PDZ(0);
        if (wire == null || wire.upb() != expected.outlet() || !(wire.z31() instanceof uVJ processor) ||
            outer.stream().noneMatch(atom -> atom == processor)) return false;
        SEN source = originalInput(processor);
        return source instanceof sZj && expected.source().equals(source.upb()) && qualifiedSource(source);
    }

    private static boolean qualifiedSource(SEN source) {
        return source != null && GridSourceProfile.classify(source) != null;
    }

    /** Follow the original source-kind branches without queuing a compile. */
    static SEN originalInput(uVJ atom) {
        try {
            String path = (String)StockSource.PATH.get(atom);
            if (StockSource.PREFER_ARCHIVE.getBoolean(atom)) {
                if (path == null || path.isBlank()) return null;
                jcs archive = XLP.oUy();
                // The original prefers this plain-text path before trying
                // its compiled stock archive sibling. Plain text is outside
                // the pinned binary profile.
                if (archive.KBl(foD.sxw(path))) return null;
                foD binary = foD.sxw(path + "bin");
                return archive.KBl(binary) ? new sZj(atom,archive,binary,path) : null;
            }
            byte[] payload = (byte[])StockSource.PAYLOAD.get(atom);
            return StockSource.BINARY.getBoolean(atom) && payload != null && payload.length != 0 ?
                new GHX(atom,payload,path) : null;
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot read the stock Grid source",error);
        }
    }
}
