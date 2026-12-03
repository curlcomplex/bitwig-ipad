import java.nio.file.Files;
import java.nio.file.Path;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Observes the shared stock mouse and direct-touch drag update. */
final class PatchInspectorDragValue implements Opcodes {
    public static void main(String[] args) throws Exception {
        byte[] stock = Files.readAllBytes(Path.of(args[0]));
        byte classVersion = stock[7];
        stock[7] = 66; // The ASM bundled by Bitwig predates the stock class version.
        var reader = new ClassReader(stock);
        var writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        int[] sites = {0};
        reader.accept(new ClassVisitor(ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor original = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (!name.equals("t3") || !descriptor.equals("(LdLb;)V")) return original;
                return new MethodVisitor(ASM9, original) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String called, String type, boolean isInterface) {
                        super.visitMethodInsn(opcode, owner, called, type, isInterface);
                        if (!owner.equals("dtg") || !called.equals("sxw") || !type.equals("(LdLb;)V")) return;
                        sites[0]++;
                        super.visitVarInsn(ALOAD, 0);
                        super.visitVarInsn(ALOAD, 1);
                        super.visitMethodInsn(INVOKESTATIC, "InspectorDragValue", "update", "(Ldtg;LdLb;)V", false);
                    }
                };
            }
        }, 0);
        if (sites[0] != 1) throw new IllegalStateException("Expected one stock drag update");
        byte[] patched = writer.toByteArray();
        patched[7] = classVersion;
        Files.write(Path.of(args[1]), patched);
    }
}
