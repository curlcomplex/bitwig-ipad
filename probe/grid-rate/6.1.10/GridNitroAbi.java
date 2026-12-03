import com.bitwig.nitro.ConstantDeclaration;
import com.bitwig.nitro.NitroFile;
import com.bitwig.nitro.XLP;

/** Nitro model names and archive readers for the pinned 6.1.10 compiler. */
final class GridNitroAbi {
    static String symbol(String name) {
        return switch (name) {
            case "Anf" -> "t3";
            case "BBg" -> "FUU";
            case "Bqk" -> "KvU";
            case "CLJ" -> "EYJ";
            case "Gef" -> "PDZ";
            case "MgQ" -> "upb";
            case "ZRB" -> "Dmn";
            case "beI" -> "sxw";
            case "sCA" -> "oUy";
            case "scr" -> "Nr";
            case "tWW" -> "BEU";
            case "unz" -> "cyM";
            case "ymo" -> "byo";
            default -> name;
        };
    }

    static String printerClass() { return "com.bitwig.base.io.tiN"; }

    static Object root(NitroFile file) { return file.byo(); }
    static Object constantValue(ConstantDeclaration declaration) { return declaration.PDZ(); }
    static NitroFile parse(byte[] source, String name) { return NitroFile.sxw(source, name); }
    static NitroFile parseLibrary(byte[] payload) { return NitroFile.sxw(NitroFile.PDZ, payload); }

    static byte[] library(String resource) { return XLP.PDZ().idn(foD.sxw(resource)); }

    static String libraryDigest(String resource, String digest) {
        return switch (resource) {
            case "filter_flavor.nitrobin" -> "efc493cd32f6a2d6de6e0dc6a9ef61c3302f4c960b12ac274240fb6a80501cf3";
            case "mod_fx/flanger/flanger.nitrobin" -> "ab82a39745c15def32e1d49a96f29388a58654c813c7a327adff15e29cd60657";
            case "mod_fx/frequency_shifter/frequency_shifter.nitrobin" -> "f504ddd85907c6faafcf947588921a6e42f55ab7f98680aceeed60d848a7212c";
            case "mod_fx/phaser/phaser.nitrobin" -> "de4ccc9ac1a0e6859f1e8aee9ff4116c46c2470f5aef2199da6ef00178500c24";
            case "modules.nitrobin" -> "5c07711f93b361dcbbfe22658c9788b21b8c76d796b064a64c8a8c44277aec1e";
            default -> throw new IllegalArgumentException("Unpinned Grid library " + resource);
        };
    }
}
