import com.bitwig.flt.document.core.master.nB3;
import com.bitwig.flt.document.core.master.device.unx;
import com.bitwig.flt.document.core.master.device.Uek;
import com.bitwig.flt.document.core.master.device.mcM;
import com.bitwig.flt.document.core.master.device.OnC;
import com.bitwig.flt.document.core.master.device.TBX;
import com.bitwig.nitro.SEN;
import com.bitwig.ramona.core.znd;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Stream;

/** Model-thread handoff to the original per-atom compiler queue. */
public final class GridSourceSelection {
    // Absence means the original owner has not completed PMd.
    private static final WeakHashMap<OnC,Boolean> admission = new WeakHashMap<>();
    // A false entry records completed PMd before a dispatcher was available.
    private static final Map<OnC,Boolean> pending = Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Policy {
        static final Method oneX = method(OnC.class, "bwIsGridOneX");
        static final Field queue = queueField();
        static final Method cancel = method(queue.getType(), "sxw", Object.class);
        static final Method recompile = method(uVJ.class, "Riv", boolean.class);
        static final Method qualificationObservers = method(OnC.class, "bwGridQualificationObservers", boolean.class);
    }

    private static Method method(Class<?> owner, String name, Class<?>... arguments) {
        try {
            Method method = owner.getDeclaredMethod(name, arguments);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Stock Grid model contract differs", error);
        }
    }

    private static Field queueField() {
        try {
            Field field = uVJ.class.getDeclaredField("nRx");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Stock Grid compiler queue differs",error);
        }
    }

    static boolean isAdmitted(OnC owner) {
        return Boolean.TRUE.equals(admission.get(owner));
    }

    static boolean requestedOneX(OnC owner) {
        try {
            return (boolean)Policy.oneX.invoke(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read the Grid policy",error);
        }
    }

    static xKW qualificationObservers(OnC owner,boolean create) {
        try {
            return (xKW)Policy.qualificationObservers.invoke(owner,create);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot access stock Grid observers",error);
        }
    }

    private static final class DocumentDispatcher {
        static final Field executor = executorField();

        private static Field executorField() {
            try {
                Field field = qy.class.getDeclaredField("oUy");
                if (field.getType() != qs.class) throw new IllegalStateException("Unexpected stock document executor");
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Stock document dispatcher differs",error);
            }
        }
    }

    private static boolean onDocumentThread(nB3 document,znd dispatcher) {
        QEV current = xCt.sxw();
        if (current == null || dispatcher == null || !dispatcher.isEventDispatchThread()) return false;
        if (dispatcher == current) return true;
        // The application event and its document wrapper share the original
        // application queue. Verify both the document and actual queue identity.
        if (dispatcher instanceof drA && current instanceof drz) {
            return dispatcher.upb() == document && current.isEventDispatchThread() &&
                dispatcher.getParallelAsyncTaskHandler() == current.getParallelAsyncTaskHandler();
        }
        // The original document dispatcher delivers its events through its
        // own qs instance, which is then the actual stock queue context.
        if (dispatcher.getClass() != qy.class || ((qy)dispatcher).sxw() != document) return false;
        try {
            return DocumentDispatcher.executor.get(dispatcher) == current;
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot read the stock document executor",error);
        }
    }

    private static boolean onModelThread(OnC owner) {
        nB3 document = owner.cc_();
        znd dispatcher = owner.hUC();
        return document != null && document.hUC() == dispatcher && onDocumentThread(document,dispatcher);
    }

    public static void modelReady(OnC owner) {
        if (onModelThread(owner)) {
            completeReadiness(owner,null);
            return;
        }
        if (!GridGraphProfile.isFactory(owner)) return;
        var dispatcher = owner.hUC();
        var document = owner.cc_();
        if (dispatcher == null || document == null) {
            pending.putIfAbsent(owner,false);
        } else if (!Boolean.TRUE.equals(pending.put(owner,true))) {
            dispatcher.asyncExec(() -> {
                if (owner.cc_() == document && owner.hUC() == dispatcher &&
                    onModelThread(owner) && pending.containsKey(owner))
                    completeReadiness(owner,null);
                else pending.replace(owner,true,false);
            });
        }
        // Stock project decode can finish PMd before document attachment.
        // Its first attached source capture completes this pending owner.
    }

    public static void documentReady(nB3 document) {
        var dispatcher = document.hUC();
        if (!onDocumentThread(document,dispatcher)) return;
        List<OnC> owners;
        synchronized (pending) {
            owners = List.copyOf(pending.keySet());
        }
        for (OnC owner : owners) {
            if (owner.cc_() == document && owner.hUC() == dispatcher && pending.containsKey(owner))
                completeReadiness(owner,null);
        }
    }

    private static void completeReadiness(OnC owner,uVJ choosing) {
        pending.remove(owner);
        if (GridGraphProfile.isFactory(owner)) {
            setAdmission(owner,GridGraphProfile.qualifies(owner),choosing);
        } else if (admission.containsKey(owner)) {
            setAdmission(owner,false,choosing);
        }
    }

    public static void beforeAdd(mcM grid,TBX node) {
        if (grid.FUU(OnC.class) instanceof OnC owner && owner.sYS() == grid && onModelThread(owner) &&
            isAdmitted(owner) &&
            node instanceof Uek module && !GridGraphProfile.qualifiedModule(module))
            setAdmission(owner,false,null);
    }

    public static void afterAdd(mcM grid,TBX node) {
        if (!(grid.FUU(OnC.class) instanceof OnC owner) || owner.sYS() != grid ||
            !onModelThread(owner) || !(node instanceof Uek module))
            return;
        Boolean qualified = admission.get(owner);
        if (Boolean.FALSE.equals(qualified)) {
            modelReady(owner);
        } else if (Boolean.TRUE.equals(qualified) && requestedOneX(owner)) {
            // A detached module may have compiled in its stock context.
            Set<uVJ> affected = Collections.newSetFromMap(new IdentityHashMap<>());
            collect(module.wql(),owner,affected);
            recompile(affected);
        }
    }

    public static void afterRemove(mcM grid) {
        if (grid.FUU(OnC.class) instanceof OnC owner && owner.sYS() == grid && onModelThread(owner) &&
            Boolean.FALSE.equals(admission.get(owner))) modelReady(owner);
    }

    private static void setAdmission(OnC owner,boolean enabled,uVJ choosing) {
        boolean wasAdmitted = Boolean.TRUE.equals(admission.put(owner,enabled));
        if (wasAdmitted == enabled) return;
        if (requestedOneX(owner)) recompileOwner(owner,choosing);
        xKW observers = qualificationObservers(owner,false);
        if (observers != null) observers.fireEvent(owner);
    }

    public static void policyChanged(OnC owner) {
        if (onModelThread(owner) && isAdmitted(owner)) recompileOwner(owner,null);
    }

    private static void recompileOwner(OnC owner,uVJ choosing) {
        mcM grid = owner.sYS();
        if (grid == null) return;
        Set<uVJ> affected = Collections.newSetFromMap(new IdentityHashMap<>());
        collect(owner.wql(),owner,affected);
        for (Object module : grid.beK()) collect(((Uek)module).wql(),owner,affected);
        affected.remove(choosing);
        recompile(affected);
    }

    private static void recompile(Set<uVJ> atoms) {
        if (atoms.isEmpty()) return;
        try {
            Object queue = Policy.queue.get(null);
            // Invalidate all original callbacks before any of the deferred
            // rebuilds can enqueue their replacement work.
            for (uVJ atom : atoms) {
                if (atom.cc_() != null) Policy.cancel.invoke(queue,atom);
            }
            for (uVJ atom : atoms) Policy.recompile.invoke(atom, false);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot recompile the Grid",error);
        }
    }

    private static void collect(Stream<?> atoms, OnC owner, Set<uVJ> affected) {
        try (atoms) {
            for (uVJ atom : atoms.filter(uVJ.class::isInstance).map(uVJ.class::cast).toList()) {
                if (atom.FUU(OnC.class) == owner) affected.add(atom);
            }
        }
    }

    private static boolean isGridAtom(OnC owner, uVJ atom) {
        if (atom.FUU(Uek.class) instanceof Uek module)
            return owner.sYS() != null && module.NbB() == owner.sYS();
        try (Stream<?> outer = owner.wql()) {
            return outer.anyMatch(item -> item == atom);
        }
    }

    static SEN choose(uVJ atom, SEN source) {
        Object ancestor = atom.FUU(OnC.class);
        if (!(ancestor instanceof OnC owner) || !onModelThread(owner)) return source;
        if (pending.containsKey(owner) && isGridAtom(owner,atom)) completeReadiness(owner,atom);
        if (!isAdmitted(owner) || !requestedOneX(owner) || !isGridAtom(owner,atom)) return source;
        GridSourceProfile.Rule rule = GridSourceProfile.classify(source);
        if (rule == null) {
            // The actual source can change after initial qualification.
            // Restore the entire owner with the original per-atom queue.
            setAdmission(owner,false,atom);
            return source;
        }
        return oneXVariant(atom, source, rule);
    }

    static SEN oneXVariant(uVJ atom, SEN source, GridSourceProfile.Rule rule) {
        boolean builtinPulse = "grid/io/trigger_merge.nitro".equals(source.upb()) &&
            atom.Agu() != null && atom.Agu().cyM() > 2 && atom.Agu().PDZ(2) != null &&
            atom.Agu().PDZ(2).z31() instanceof unx precord && "TRIGGER_IN".equals(precord.upb());
        return new GridVariantInput(source, rule == GridSourceProfile.Rule.CARRIER, builtinPulse);
    }
}
