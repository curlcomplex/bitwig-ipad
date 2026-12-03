import java.nio.file.Files;
import java.nio.file.Path;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Observes stock numeric drag updates after Bitwig applies them. */
final class PatchInspectorDragValue implements Opcodes {
    public static void main(String[] args) throws Exception {
        Path work = Path.of(args[0]);
        patch(work, "dtg", false);
        patch(work, "dqv", true);
    }

    private static void patch(Path work, String name, boolean direct) throws Exception {
        byte[] stock = Files.readAllBytes(work.resolve(name + ".stock"));
        byte classVersion = stock[7];
        stock[7] = 66; // The ASM bundled by Bitwig predates the stock class version.
        var reader = new ClassReader(stock);
        var writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        int[] sites = {0};
        reader.accept(new ClassVisitor(ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String method, String descriptor, String signature, String[] exceptions) {
                MethodVisitor original = super.visitMethod(access, method, descriptor, signature, exceptions);
                if (!direct && (!method.equals("t3") || !descriptor.equals("(LdLb;)V"))) return original;
                return new MethodVisitor(ASM9, original) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String called, String type, boolean isInterface) {
                        boolean update = called.equals("sxw") && (direct
                            ? owner.equals("dwi") && type.equals("(LdLh;)V")
                            : owner.equals("dtg") && type.equals("(LdLb;)V"));
                        if (direct && update) super.visitInsn(DUP2);
                        super.visitMethodInsn(opcode, owner, called, type, isInterface);
                        if (!update) return;
                        sites[0]++;
                        if (direct) {
                            super.visitMethodInsn(INVOKESTATIC, "InspectorDragValue", "updateDirect", "(Ldwi;LdLh;)V", false);
                        } else {
                            super.visitVarInsn(ALOAD, 0);
                            super.visitVarInsn(ALOAD, 1);
                            super.visitMethodInsn(INVOKESTATIC, "InspectorDragValue", "update", "(Ldtg;LdLb;)V", false);
                        }
                    }
                };
            }
        }, 0);
        if (sites[0] != 1) throw new IllegalStateException("Expected one stock drag update in " + name);
        byte[] patched = writer.toByteArray();
        patched[7] = classVersion;
        Files.write(work.resolve(name + ".class"), patched);
    }
}
