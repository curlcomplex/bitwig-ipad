import com.bitwig.nitro.ConstantDeclaration;
import com.bitwig.nitro.NitroFile;
import com.bitwig.nitro.gTa;
import com.bitwig.nitro.bWb;
import com.bitwig.nitro.SEN;
import java.util.ArrayList;

/** One immutable, already-qualified source choice for the stock compiler. */
final class GridVariantInput extends SEN {
    // Advance the suffix when a rate rule changes generated DSP semantics.
    private static final String CACHE_SUFFIX = ":bitwigipad-grid-1x-v4";
    private final SEN original;
    private final boolean passthrough;
    private final boolean builtinPulse;

    GridVariantInput(SEN original, boolean passthrough) {
        this(original, passthrough, false);
    }

    GridVariantInput(SEN original, boolean passthrough, boolean builtinPulse) {
        this.original = original;
        this.passthrough = passthrough;
        this.builtinPulse = builtinPulse;
    }

    static ArrayList<ConstantDeclaration> compilerProperties(
        SEN selection, ArrayList<ConstantDeclaration> stock) {
        if (!(selection instanceof GridVariantInput variant) || variant.passthrough ||
            !GridSourceProfile.gridModulationFx(variant.original)) return stock;

        ArrayList<ConstantDeclaration> adjusted = new ArrayList<>(stock);
        int replacements = 0;
        for (int i = 0; i < stock.size(); i++) {
            ConstantDeclaration property = stock.get(i);
            if (!property.Nr().equals("SR_MULTIPLIER")) continue;
            if (!GridVariantAst.isFourTimesProperty(property))
                throw new IllegalStateException("Unexpected stock modulation FX multiplier");
            adjusted.set(i,gTa.sxw("SR_MULTIPLIER",1).FUU());
            replacements++;
        }
        if (replacements != 1) throw new IllegalStateException("Expected one modulation FX multiplier");
        return adjusted;
    }

    @Override
    protected byte[] sxw() {
        return original.FUU();
    }

    @Override
    protected bWb oUy() {
        return bWb.PDZ;
    }

    @Override
    public boolean PDZ() {
        return false;
    }

    @Override
    public String upb() {
        return original.upb() + CACHE_SUFFIX + (builtinPulse ? ":builtin-pulse" : "");
    }

    @Override
    public NitroFile cyM() {
        NitroFile parsed = original.cyM();
        return passthrough ? parsed : GridVariantAst.apply(parsed, builtinPulse);
    }
}
