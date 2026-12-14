package ma.glsid.designpatterns.exam.display;

import java.nio.charset.Charset;
import java.util.Objects;

/**
 * Adapter : permet de brancher un afficheur VGA sur le conteneur, qui ne
 * connaît que l'interface standard HDMI.
 */
public final class VgaToHdmiAdapter implements HDMI {
    private static final Charset UTF_8 = Charset.forName("UTF-8");

    private final VGA device;

    public VgaToHdmiAdapter(VGA device) {
        this.device = Objects.requireNonNull(device, "L'afficheur VGA est obligatoire");
    }

    @Override
    public void view(byte[] data) {
        device.print(new String(data, UTF_8));
    }
}
