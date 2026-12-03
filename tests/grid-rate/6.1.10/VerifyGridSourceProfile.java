import com.bitwig.nitro.XLP;
import com.bitwig.nitro.SEN;
import java.nio.file.Files;
import java.nio.file.Path;

final class VerifyGridSourceProfile {
    public static void main(String[] args) throws Exception {
        var owner = new uVJ();
        var installed = XLP.oUy();
        String sine = "grid/oscillators/grid_sine4.nitro";
        var sinePath = foD.sxw(sine + "bin");
        var sineSource = new sZj(owner, installed, sinePath, sine);
        require(sineSource, GridSourceProfile.Rule.TRANSFORM);
        for (String path : new String[]{"grid/gate/grid_gate_merge.nitro", "grid/voice_logic/grid_mute_when_stopped.nitro"}) {
            var source = new sZj(owner, installed, foD.sxw(path + "bin"), path);
            require(source, GridSourceProfile.Rule.CARRIER);
            if (!GridCarrierProof.accepts(source.cyM())) throw new AssertionError("Carrier proof failed: " + path);
        }
        if (GridCarrierProof.accepts(sineSource.cyM())) throw new AssertionError("Accepted stateful oscillator");
        if (GridSourceSelection.choose(owner, sineSource) != sineSource)
            throw new AssertionError("Unadmitted graph changed its stock input");
        require(new sZj(owner, installed, sinePath, "lag/lag_grid.nitro"), null);
        require(new sZj(owner, installed, foD.sxw("grid/oscillators/grid_saw4.nitrobin"), sine), null);

        byte[] clock = Files.readAllBytes(Path.of(args[0]));
        require(new GHX(owner, clock, "Clock Quantize"), GridSourceProfile.Rule.TRANSFORM);
        require(new GHX(owner, installed.idn(sinePath), sine), null);
        clock[clock.length - 1] ^= 1;
        require(new GHX(owner, clock, "Clock Quantize"), null);
        System.out.println("Stock archive and embedded source identity checks passed");
    }

    private static void require(SEN source, GridSourceProfile.Rule expected) {
        if (GridSourceProfile.classify(source) != expected)
            throw new AssertionError("Unexpected source rule: " + source.upb());
    }
}
