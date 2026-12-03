/** Reads the actual Inspector field after Bitwig applies its drag update. */
final class InspectorDragValue {
    private static native void show(String value, long eventTime);

    static void update(dtg drag, dLb event) {
        if (drag instanceof dPo || drag instanceof dOT) showField(drag.jQ_(), event.KvU());
    }

    static void updateDirect(dwi drag, dLh event) {
        if (drag instanceof dPp || drag instanceof dOS) showField(drag.jQ_(), event.KvU());
    }

    private static void showField(dws field, long eventTime) {
        if (!(field instanceof dPb number)) return;
        for (dws parent = field.alq(); parent != null; parent = parent.alq()) {
            if (parent instanceof aYS) {
                String value = text(number);
                if (value != null && !value.isBlank()) show(value.strip(), eventTime);
                return;
            }
        }
    }

    private static String text(dPb field) {
        if (field instanceof dOR segmented) {
            // The segmented time display paints each piece using this same formatter.
            StringBuilder value = new StringBuilder();
            for (int part = 0; part < segmented.oUy.sxw(); part++)
                value.append(segmented.oUy.sxw(segmented.nQn, part));
            return value.toString();
        }
        return field.rWO();
    }
}
