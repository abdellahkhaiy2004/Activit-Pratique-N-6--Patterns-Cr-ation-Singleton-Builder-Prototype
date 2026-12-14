package ma.glsid.designpatterns.exam.display;

import java.nio.charset.Charset;

/** Afficheur conforme au standard HDMI. */
public final class ConsoleScreen implements HDMI {
    private static final Charset UTF_8 = Charset.forName("UTF-8");

    @Override
    public void view(byte[] data) {
        System.out.println("--- écran HDMI ---");
        System.out.println(new String(data, UTF_8));
    }
}
