package ma.glsid.designpatterns.exam.display;

/** Vidéoprojecteur qui ne connaît que le contrat VGA. */
public final class VgaProjector implements VGA {

    @Override
    public void print(String message) {
        System.out.println("--- vidéoprojecteur VGA ---");
        System.out.println(message);
    }
}
