import com.bitwig.nitro.ConstantDeclaration;
import com.bitwig.nitro.NitroFile;
import com.bitwig.nitro.QxI;

/** Nitro model names and archive readers for the pinned 6.1.7 compiler. */
final class GridNitroAbi {
    static String symbol(String name) { return name; }
    static String printerClass() { return "com.bitwig.base.io.vQq"; }

    static Object root(NitroFile file) { return file.ymo(); }
    static Object constantValue(ConstantDeclaration declaration) { return declaration.Gef(); }
    static NitroFile parse(byte[] source, String name) { return NitroFile.beI(source, name); }
    static NitroFile parseLibrary(byte[] payload) { return NitroFile.beI(NitroFile.Gef, payload); }

    static byte[] library(String resource) { return QxI.Gef().kwH(UhI.beI(resource)); }
    static String libraryDigest(String resource, String digest) { return digest; }
}
