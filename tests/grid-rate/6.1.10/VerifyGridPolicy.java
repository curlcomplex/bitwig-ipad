import com.bitwig.base.serial.binary.nkx;
import com.bitwig.flt.document.core.master.alb;
import com.bitwig.flt.document.core.master.device.cIw;
import com.bitwig.flt.document.core.master.device.OnC;
import com.bitwig.ramona.core.oYV;
import com.bitwig.ramona.core.hjh;
import java.io.ByteArrayInputStream;
import com.bitwig.ramona.serial.Myd;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;

final class VerifyGridPolicy {
    private static final String PROPERTY="bitwigipad_grid_one_x";
    private static byte[] serialize(hjh value,dfV config,Myd flags) {
        var bytes=new ByteArrayOutputStream();
        var out=nkx.sxw().sxw(bytes);
        out.sxw();
        value.sxw(out,flags);
        out.PDZ();
        return bytes.toByteArray();
    }
    private static hjh read(dfv schema,byte[] bytes) {
        var source=nkx.sxw().sxw(new ByteArrayInputStream(bytes));
        return (hjh)schema.sxw(source);
    }
    private static boolean named(byte[] bytes) {
        return new String(bytes,java.nio.charset.StandardCharsets.ISO_8859_1).contains(PROPERTY);
    }
    private static void require(boolean condition,String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        dfV config=alb.sxw();
        dfv schema=cIw.oUy;
        var make=cIw.class.getDeclaredMethod("yzu");
        make.setAccessible(true);
        hjh first=(hjh)make.invoke(schema);
        hjh second=(hjh)make.invoke(schema);
        first.H_();
        second.H_();
        dgq identity=(dgq)schema.sxw("UUID");
        identity.sxw(first, java.util.UUID.randomUUID());
        identity.sxw(second, java.util.UUID.randomUUID());
        dft field=(dft)schema.sxw(PROPERTY);
        if (args[0].equals("stock-write")) {
            require(field==null,"stock property absent");
            Files.write(Path.of(args[1],"stock-absent.obj"),serialize(first,config,Myd.oUy));
            return;
        }
        if (args[0].equals("stock")) {
            require(field==null,"stock property absent");
            for (String name : new String[]{"default.obj","selected.obj"}) {
                var result=read(schema,Files.readAllBytes(Path.of(args[1],name)));
                require(result!=null && result.getClass()==first.getClass(),"stock native-device record opens");
                require(!named(serialize(result,config,Myd.oUy)),"stock re-save drops unknown property");
                System.out.println("Stock tagged codec opened and re-saved "+name);
            }
            return;
        }
        require(field!=null && field.byo()==0 && field.cyM(),"named optional ID0");
        require(field.cyM("dont_send_to_slave") && !cVz.sxw(field) && !cVz.sxw(field,first),
            "original property filters exclude policy from engine/peer");
        System.out.println("Original cVz engine-filter predicates exclude policy");
        byte[] absent=Files.readAllBytes(Path.of(args[1],"stock-absent.obj"));
        require(!named(absent) && !field.KvU(read(schema,absent)),"old stock absent defaults to 4x");
        require(!field.KvU(first) && !field.KvU(second),"independent defaults");
        byte[] fileDefault=serialize(first,config,Myd.oUy);
        var changes = new ArrayList<xji>();
        BVh observer = event -> changes.add((xji)event);
        field.sxw(first,observer);
        var choice = new GridInspectorRow.Choice((OnC)first,field);
        var choiceChanges = new ArrayList<xji>();
        BVh choiceObserver = event -> choiceChanges.add((xji)event);
        choice.addListener(choiceObserver);
        field.oUy(first,true);
        field.oUy(first,true);
        require(field.KvU(first) && !field.KvU(second),"independent normal transaction");
        require(changes.size()==1 && Boolean.TRUE.equals(changes.getFirst().PDZ()) &&
            Boolean.FALSE.equals(changes.getFirst().upb()),"original observer gets one true change");
        field.oUy(second,true);
        field.oUy(second,false);
        require(changes.size()==1,"other device did not notify first observer");
        byte[] fileSelected=serialize(first,config,Myd.oUy);
        Files.write(Path.of(args[1],"default.obj"),fileDefault);
        Files.write(Path.of(args[1],"selected.obj"),fileSelected);
        System.out.println(" tagged fixture lengths="+fileDefault.length+"/"+fileSelected.length+" named="+named(fileDefault)+"/"+named(fileSelected));
        require(!Arrays.equals(fileDefault,fileSelected) && named(fileDefault) && named(fileSelected),"standard file stores exact named values");
        require(!named(serialize(second,config,Myd.upb)) && named(serialize(first,config,Myd.upb)),"omit-default mode tags only true");
        require(!field.KvU(read(schema,fileDefault)) && field.KvU(read(schema,fileSelected)),
            "original writer/reader roundtrip");
        hjh cloned=oYV.sxw().PDZ(first);
        require(cloned!=first && field.KvU(cloned),"stock copy");
        field.oUy(first,false);
        require(!field.KvU(first) && field.KvU(cloned),"independent after clone");
        require(changes.size()==2 && Boolean.FALSE.equals(changes.getLast().PDZ()) &&
            Boolean.TRUE.equals(changes.getLast().upb()),"original observer gets one false change");
        require(choiceChanges.size()==2 && choiceChanges.getFirst().sxw()==choice && "4×".equals(choiceChanges.getFirst().PDZ()) &&
            "4×".equals(choiceChanges.getFirst().upb()) && "4×".equals(choiceChanges.getLast().PDZ()) &&
            "4×".equals(choiceChanges.getLast().upb()) && !choice.isSettable(),
            "unqualified owner reports stock rate through the original UI event");
        choice.removeListener(choiceObserver);
        field.PDZ(first,observer);
        field.oUy(first,true);
        require(choiceChanges.size()==2,"removed native choice observer stayed silent");
        require(changes.size()==2,"removed original observer stayed silent");
        System.out.println("Two native-devices, normal txn, named wire ID0 roundtrip and stock clone passed");
    }
}
