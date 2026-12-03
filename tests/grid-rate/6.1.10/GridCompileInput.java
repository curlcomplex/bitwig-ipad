import com.bitwig.nitro.bWb;
import com.bitwig.nitro.SEN;

final class GridCompileInput extends SEN {
    private final byte[] payload;
    private final String identity;

    GridCompileInput(byte[] payload, String identity) {
        this.payload = payload.clone();
        this.identity = identity;
    }

    @Override
    protected byte[] sxw() { return payload; }

    @Override
    protected bWb oUy() { return bWb.PDZ; }

    @Override
    public boolean PDZ() { return false; }

    @Override
    public String upb() { return identity; }
}
