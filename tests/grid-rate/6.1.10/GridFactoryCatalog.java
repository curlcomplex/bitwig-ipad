import com.bitwig.flt.document.core.master.device.OzW;
import com.bitwig.flt.document.core.master.device.Uek;
import com.bitwig.flt.document.file.jkG;
import com.bitwig.nitro.SEN;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Warms locally built compiler caches under the default factory module settings. */
final class GridFactoryCatalog implements Opcodes {
    private static final String CHOOSE =
        "(LuVJ;Lcom/bitwig/nitro/SEN;)Lcom/bitwig/nitro/SEN;";

    public static void main(String[] args) throws Exception {
        if (args[0].equals("prepare-one-x")) {
            prepareOneX(Path.of(args[1]), Path.of(args[2]));
        } else {
            try {
                warm(Path.of(args[0]), Path.of(args[1]),
                    Integer.parseInt(args[2]), Integer.parseInt(args[3]));
            } catch (Exception | AssertionError failure) {
                failure.printStackTrace();
                System.exit(1);
            } finally {
                oqb.PDZ();
            }
            System.exit(0);
        }
    }

    private static void prepareOneX(Path overlay, Path destination) throws Exception {
        try (ZipFile zip = new ZipFile(overlay.toFile());
             var input = zip.getInputStream(zip.getEntry("uVJ.class"))) {
            byte[] stock = input.readAllBytes();
            stock[7] = 66; // The ASM bundled by Bitwig predates Java 25.
            var reader = new ClassReader(stock);
            var writer = new ClassWriter(0);
            int[] rewritten = {0};
            reader.accept(new ClassVisitor(ASM9, writer) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                 String signature, String[] exceptions) {
                    return new MethodVisitor(ASM9,
                        super.visitMethod(access, name, descriptor, signature, exceptions)) {
                        @Override
                        public void visitMethodInsn(int opcode, String owner, String target,
                                                    String desc, boolean isInterface) {
                            if (opcode == INVOKESTATIC && owner.equals("GridSourceSelection") &&
                                target.equals("choose") && desc.equals(CHOOSE)) {
                                owner = "GridFactoryCatalog";
                                rewritten[0]++;
                            }
                            super.visitMethodInsn(opcode, owner, target, desc, isInterface);
                        }
                    };
                }
            }, 0);
            if (rewritten[0] != 1)
                throw new IllegalStateException("Expected one Grid source selection call");
            Files.createDirectories(destination);
            byte[] patched = writer.toByteArray();
            patched[7] = 69;
            Files.write(destination.resolve("uVJ.class"), patched);
        }
    }

    // Only the disposable headless compiler uses this source selection.
    static SEN choose(uVJ atom, SEN source) {
        var rule = GridSourceProfile.classify(source);
        return rule == null ? source : GridSourceSelection.oneXVariant(atom, source, rule);
    }

    private static void warm(Path app, Path cache, int sampleRate, int blockSize) throws Exception {
        var library = app.resolve("Contents/Resources/Library");
        VerifyGridDevices.prepareModel(cache, sampleRate, blockSize);
        VerifyGridDevices.verifyDevices(library);
        int loaded = 0;
        int unavailable = 0;
        try (var files = Files.list(library.resolve("modules"))) {
            for (var module : files.filter(path -> path.toString().endsWith(".bwmodule")).sorted().toList()) {
                try {
                    Uek.sxw((OzW) jkG.cyM().sxw(module.toFile()));
                    loaded++;
                } catch (UnsupportedOperationException failure) {
                    var name = module.getFileName().toString();
                    if (!name.equals("CV Pitch In.bwmodule") && !name.equals("CV Pitch Out.bwmodule"))
                        throw failure;
                    unavailable++;
                    System.err.println("Requires live control-voltage I/O: " + name);
                }
            }
        }
        System.out.printf("Loaded %d factory modules, %d require live I/O%n", loaded, unavailable);
    }
}
