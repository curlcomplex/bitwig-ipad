import com.bitwig.flt.document.core.master.device.cIw;
import com.bitwig.flt.document.core.master.device.OnC;
import java.util.IdentityHashMap;
import java.util.Map;

/** Adds the native choice when the whole selected Grid can change rate. */
final class GridInspectorRow {
    private static final String STOCK = "4×";
    private static final String HOST = "1×";

    static void append(aJP inspector, PdY selection, dXW rows) {
        if (!(selection instanceof OnC device) || !GridGraphProfile.isFactory(device)) return;
        var field = (dft)cIw.oUy.sxw(PatchGridPolicy.PROPERTY);
        var control = dDf.sxw(new Choice(device, field), new Object[]{STOCK, HOST});
        control.PDZ(inspector.ugg());
        rows.gs(aML.sxw("DSP rate",
            "Grid oversampling. 1× uses the host sample rate. 4× uses the original processing rate.", control));
    }

    static final class Choice implements lUw {
        private final OnC device;
        private final dft field;
        private final Map<BVh,BVh> listeners = new IdentityHashMap<>();

        Choice(OnC device, dft field) {
            this.device = device;
            this.field = field;
        }

        @Override
        public Object getValue() {
            return isSettable() && field.KvU(device) ? HOST : STOCK;
        }

        @Override
        public boolean isSettable() {
            return GridSourceSelection.isAdmitted(device);
        }

        @Override
        public void setValue(Object value) {
            if (isSettable() && (HOST.equals(value) || STOCK.equals(value))) {
                field.oUy(device, HOST.equals(value));
            }
        }

        @Override
        public boolean isObservable() {
            return true;
        }

        @Override
        public void addListener(BVh listener) {
            if (listeners.containsKey(listener)) return;
            BVh relay = new BVh() {
                private Object previous = getValue();

                @Override
                public void eventOccurred(Object event) {
                    Object current = getValue();
                    Object old = previous;
                    previous = current;
                    listener.eventOccurred(new xji(Choice.this,current,old));
                }
            };
            field.sxw(device,relay);
            GridSourceSelection.qualificationObservers(device,true).addListener(relay);
            listeners.put(listener,relay);
        }

        @Override
        public void removeListener(BVh listener) {
            BVh relay = listeners.remove(listener);
            if (relay != null) {
                field.PDZ(device,relay);
                GridSourceSelection.qualificationObservers(device,false).removeListener(relay);
            }
        }
    }
}
