import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Adds the project-local Grid rate property to the pinned 6.1.10 model. */
final class PatchGridPolicy implements Opcodes {
    private static final String BASE="com/bitwig/flt/document/core/master/device/";
    private static final String AIR=BASE+"cIw";
    private static final String UTT=BASE+"OnC";
    private static final String SUPER=BASE+"y1s";
    private static final String DEV="L"+BASE+"TKh;";
    private static final String DESCRIPTOR="bwGridOneXDescriptor";
    private static final String FIELD="bwGridOneX";
    private static final String SETTER="bwSetGridOneX";
    private static final String GETTER="bwIsGridOneX";
    private static final String OBSERVERS="bwGridPolicyObservers";
    private static final String QUALIFICATION="bwGridQualificationListeners";
    static final String PROPERTY="bitwigipad_grid_one_x";
    private static final int STOCK_ACTIVE_STYLE=410;

    public static void main(String[] args) throws Exception {
        Path root=Path.of(args[0]);
        patch(root,"cIw","f873de73b85eab291eeb3302bcd16810e8760023fac67d2a064ceaf3f2b5647c",true);
        patch(root,"OnC","81d2be2b7fe9007405d87fe738e6e6b275eabedd0cfd331af04161a6ce1d59ab",false);
    }

    private static void patch(Path root,String name,String pin,boolean schema) throws Exception {
        byte[] input=Files.readAllBytes(root.resolve(name+".stock"));
        if (input[7]!=69 || !HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input)).equals(pin))
            throw new IllegalStateException("Stock device schema differs");
        input[7]=66;
        var reader=new ClassReader(input);
        var output=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
        int[] registration={0};
        int[] readySites={0};
        reader.accept(new ClassVisitor(ASM9,output) {
            public MethodVisitor visitMethod(int access,String method,String desc,String signature,String[] exceptions) {
                MethodVisitor next=super.visitMethod(access,method,desc,signature,exceptions);
                if (!schema && method.equals("PMd") && desc.equals("()V")) {
                    return new MethodVisitor(ASM9,next) {
                        @Override
                        public void visitInsn(int instruction) {
                            if (instruction == RETURN) {
                                super.visitVarInsn(ALOAD,0);
                                super.visitMethodInsn(INVOKESTATIC,"GridSourceSelection","modelReady","(L"+UTT+";)V",false);
                                readySites[0]++;
                            }
                            super.visitInsn(instruction);
                        }
                    };
                }
                if (!schema || !method.equals("sxw") || !desc.equals("(Ljava/util/List;)V")) return next;
                return new MethodVisitor(ASM9,next) {
                    public void visitInsn(int instruction) {
                        if (instruction==RETURN) {
                            register(this);
                            registration[0]++;
                        }
                        super.visitInsn(instruction);
                    }
                };
            }
            public void visitEnd() {
                if (schema) {
                    super.visitField(ACC_STATIC,DESCRIPTOR,"Ldft;",null,null).visitEnd();
                    accessor(this,ACC_PROTECTED,"sxw",false,true);
                    accessor(this,ACC_PUBLIC,"oUy",true,false);
                    accessor(this,ACC_PUBLIC,"PDZ",false,false);
                    accessor(this,ACC_PUBLIC,"oUy",false,false);
                    observerDispatch(this,"dKC","bwAddGridPolicyListener");
                    observerDispatch(this,"BEU","bwRemoveGridPolicyListener");
                } else {
                    super.visitField(0,FIELD,"Z",null,null).visitEnd();
                    super.visitField(ACC_PRIVATE,OBSERVERS,"LxKW;",null,null).visitEnd();
                    super.visitField(ACC_PRIVATE,QUALIFICATION,"LxKW;",null,null).visitEnd();
                    qualificationAccessor(this);
                    observerAccessor(this,true);
                    observerAccessor(this,false);
                    getter(this);
                    setter(this);
                }
                super.visitEnd();
            }
        },0);
        if (registration[0]!=(schema?1:0) || readySites[0]!=(schema?0:1))
            throw new IllegalStateException("Unexpected Grid schema or model lifecycle");
        byte[] bytes=output.toByteArray();
        bytes[7]=69;
        Path path=root.resolve("classes").resolve(BASE+name+".class");
        Files.createDirectories(path.getParent());
        Files.write(path,bytes);
    }

    private static void register(MethodVisitor method) {
        method.visitTypeInsn(NEW,"dft");
        method.visitInsn(DUP);
        method.visitLdcInsn(PROPERTY);
        method.visitInsn(ICONST_0); // Original wire writer uses the property name for ID 0.
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETSTATIC,"java/lang/Boolean","FALSE","Ljava/lang/Boolean;");
        method.visitIntInsn(SIPUSH,STOCK_ACTIVE_STYLE);
        method.visitMethodInsn(INVOKESPECIAL,"dft","<init>","(Ljava/lang/String;ILdfv;Ljava/lang/Boolean;I)V",false);
        for (String flag : new String[]{"not_engine","dont_send_to_slave"}) {
            method.visitInsn(DUP);
            method.visitLdcInsn(flag);
            method.visitFieldInsn(GETSTATIC,"java/lang/Boolean","TRUE","Ljava/lang/Boolean;");
            method.visitMethodInsn(INVOKEVIRTUAL,"dft","sxw","(Ljava/lang/String;Ljava/lang/Object;)V",false);
        }
        method.visitFieldInsn(PUTSTATIC,AIR,DESCRIPTOR,"Ldft;");
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETSTATIC,AIR,DESCRIPTOR,"Ldft;");
        method.visitVarInsn(ALOAD,1);
        method.visitMethodInsn(INVOKEVIRTUAL,AIR,"sxw","(LdfU;Ljava/util/List;)V",false);
    }

    private static void accessor(ClassVisitor visitor,int access,String name,boolean read,boolean raw) {
        String descriptor="("+DEV+(read?"I)Z":"IZ)V");
        MethodVisitor method=visitor.visitMethod(access,name,descriptor,null,null);
        Label original=new Label();
        method.visitCode();
        method.visitVarInsn(ILOAD,2);
        method.visitJumpInsn(IFNE,original);
        method.visitVarInsn(ALOAD,1);
        method.visitTypeInsn(CHECKCAST,UTT);
        if (read) {
            method.visitFieldInsn(GETFIELD,UTT,FIELD,"Z");
            method.visitInsn(IRETURN);
        } else {
            method.visitVarInsn(ILOAD,3);
            if (raw) method.visitFieldInsn(PUTFIELD,UTT,FIELD,"Z");
            else method.visitMethodInsn(INVOKEVIRTUAL,UTT,SETTER,"(Z)V",false);
            method.visitInsn(RETURN);
        }
        method.visitLabel(original);
        method.visitFrame(F_SAME,0,null,0,null);
        method.visitVarInsn(ALOAD,0);
        method.visitVarInsn(ALOAD,1);
        method.visitVarInsn(ILOAD,2);
        if (!read) method.visitVarInsn(ILOAD,3);
        method.visitMethodInsn(INVOKESPECIAL,SUPER,name,descriptor,false);
        method.visitInsn(read?IRETURN:RETURN);
        method.visitMaxs(0,0);
        method.visitEnd();
    }

    private static void observerDispatch(ClassVisitor visitor, String name, String implementation) {
        String descriptor = "(Lcom/bitwig/ramona/core/hYU;ILBVh;)V";
        MethodVisitor method = visitor.visitMethod(ACC_PUBLIC,name,descriptor,null,null);
        Label original = new Label();
        method.visitCode();
        method.visitVarInsn(ILOAD,2);
        method.visitJumpInsn(IFNE,original);
        method.visitVarInsn(ALOAD,1);
        method.visitTypeInsn(CHECKCAST,UTT);
        method.visitVarInsn(ALOAD,3);
        method.visitMethodInsn(INVOKEVIRTUAL,UTT,implementation,"(LBVh;)V",false);
        method.visitInsn(RETURN);
        method.visitLabel(original);
        method.visitFrame(F_SAME,0,null,0,null);
        method.visitVarInsn(ALOAD,0);
        method.visitVarInsn(ALOAD,1);
        method.visitVarInsn(ILOAD,2);
        method.visitVarInsn(ALOAD,3);
        method.visitMethodInsn(INVOKESPECIAL,SUPER,name,descriptor,false);
        method.visitInsn(RETURN);
        method.visitMaxs(0,0);
        method.visitEnd();
    }

    private static void observerAccessor(ClassVisitor visitor, boolean add) {
        String name = add ? "bwAddGridPolicyListener" : "bwRemoveGridPolicyListener";
        MethodVisitor method = visitor.visitMethod(ACC_FINAL,name,"(LBVh;)V",null,null);
        Label target = new Label();
        method.visitCode();
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,OBSERVERS,"LxKW;");
        method.visitJumpInsn(add ? IFNONNULL : IFNULL,target);
        if (add) {
            method.visitVarInsn(ALOAD,0);
            method.visitTypeInsn(NEW,"xKW");
            method.visitInsn(DUP);
            method.visitMethodInsn(INVOKESPECIAL,"xKW","<init>","()V",false);
            method.visitFieldInsn(PUTFIELD,UTT,OBSERVERS,"LxKW;");
            method.visitLabel(target);
            method.visitFrame(F_SAME,0,null,0,null);
        }
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,OBSERVERS,"LxKW;");
        method.visitVarInsn(ALOAD,1);
        method.visitMethodInsn(INVOKEVIRTUAL,"xKW",add ? "addListener" : "removeListener","(LBVh;)V",false);
        if (!add) {
            method.visitLabel(target);
            method.visitFrame(F_SAME,0,null,0,null);
        }
        method.visitInsn(RETURN);
        method.visitMaxs(0,0);
        method.visitEnd();
    }

    private static void qualificationAccessor(ClassVisitor visitor) {
        MethodVisitor method = visitor.visitMethod(ACC_FINAL,"bwGridQualificationObservers","(Z)LxKW;",null,null);
        Label ready = new Label();
        method.visitCode();
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,QUALIFICATION,"LxKW;");
        method.visitJumpInsn(IFNONNULL,ready);
        method.visitVarInsn(ILOAD,1);
        method.visitJumpInsn(IFEQ,ready);
        method.visitVarInsn(ALOAD,0);
        method.visitTypeInsn(NEW,"xKW");
        method.visitInsn(DUP);
        method.visitMethodInsn(INVOKESPECIAL,"xKW","<init>","()V",false);
        method.visitFieldInsn(PUTFIELD,UTT,QUALIFICATION,"LxKW;");
        method.visitLabel(ready);
        method.visitFrame(F_SAME,0,null,0,null);
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,QUALIFICATION,"LxKW;");
        method.visitInsn(ARETURN);
        method.visitMaxs(0,0);
        method.visitEnd();
    }

    private static void getter(ClassVisitor visitor) {
        MethodVisitor method=visitor.visitMethod(ACC_PUBLIC | ACC_FINAL,GETTER,"()Z",null,null);
        method.visitCode();
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,FIELD,"Z");
        method.visitInsn(IRETURN);
        method.visitMaxs(0,0);
        method.visitEnd();
    }

    private static void setter(ClassVisitor visitor) {
        MethodVisitor method=visitor.visitMethod(ACC_PUBLIC | ACC_FINAL,SETTER,"(Z)V",null,null);
        Label done=new Label();
        method.visitCode();
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,FIELD,"Z");
        method.visitVarInsn(ILOAD,1);
        method.visitJumpInsn(IF_ICMPEQ,done);
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETSTATIC,AIR,DESCRIPTOR,"Ldft;");
        method.visitVarInsn(ALOAD,0);
        method.visitVarInsn(ILOAD,1);
        method.visitMethodInsn(INVOKEVIRTUAL,UTT,"sxw","(Ldft;Lcom/bitwig/ramona/core/hjh;Z)V",false);
        method.visitVarInsn(ALOAD,0);
        method.visitVarInsn(ILOAD,1);
        method.visitFieldInsn(PUTFIELD,UTT,FIELD,"Z");
        method.visitVarInsn(ALOAD,0);
        method.visitMethodInsn(INVOKESTATIC,"GridSourceSelection","policyChanged","(L"+UTT+";)V",false);
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,OBSERVERS,"LxKW;");
        method.visitJumpInsn(IFNULL,done);
        method.visitVarInsn(ALOAD,0);
        method.visitFieldInsn(GETFIELD,UTT,OBSERVERS,"LxKW;");
        method.visitFieldInsn(GETSTATIC,AIR,DESCRIPTOR,"Ldft;");
        method.visitVarInsn(ALOAD,0);
        method.visitMethodInsn(INVOKEVIRTUAL,"dft","sxw","(Lcom/bitwig/ramona/core/hjh;)Lcom/bitwig/ramona/core/jQN;",false);
        method.visitVarInsn(ILOAD,1);
        method.visitMethodInsn(INVOKESTATIC,"java/lang/Boolean","valueOf","(Z)Ljava/lang/Boolean;",false);
        method.visitVarInsn(ILOAD,1);
        method.visitInsn(ICONST_1);
        method.visitInsn(IXOR);
        method.visitMethodInsn(INVOKESTATIC,"java/lang/Boolean","valueOf","(Z)Ljava/lang/Boolean;",false);
        method.visitMethodInsn(INVOKEVIRTUAL,"xKW","fireValueChanged","(LlUw;Ljava/lang/Object;Ljava/lang/Object;)V",false);
        method.visitLabel(done);
        method.visitFrame(F_SAME,0,null,0,null);
        method.visitInsn(RETURN);
        method.visitMaxs(0,0);
        method.visitEnd();
    }
}
