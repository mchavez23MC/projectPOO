import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Genera el arte pixel del juego como PNG.
 *
 * Los sprites se definen aqui como mapas de caracteres y se exportan
 * escalados con vecino mas cercano, para que conserven el borde duro.
 * Todo el arte es original: no se copia ningun asset de terceros.
 *
 * Uso:  java tools/GenerarSprites.java  (desde la raiz del proyecto)
 */
public class GenerarSprites {

    static final String DESTINO = "src/main/resources/com/farmville/img/";

    // ---- Paleta: tierra calida, verdes apagados, crema y madera ----
    static final Map<Character, Integer> P = new HashMap<>();
    static {
        P.put('.', 0x00000000);   // transparente
        // dorados / trigo
        P.put('g', 0xFFB8862F);
        P.put('a', 0xFFF0C75E);
        P.put('A', 0xFFFBE9A8);
        // verdes
        P.put('s', 0xFF5E8233);
        P.put('l', 0xFF44662A);
        P.put('h', 0xFF7BA544);
        // maiz
        P.put('y', 0xFFF2C230);
        P.put('Y', 0xFFD09A16);
        // blancos / gallina
        P.put('w', 0xFFF7F1E4);
        P.put('W', 0xFFD8CEBB);
        P.put('r', 0xFFD5453F);
        P.put('o', 0xFFE8963C);
        P.put('k', 0xFF3B2415);
        // vaca
        P.put('n', 0xFF2E2620);
        P.put('p', 0xFFE0A0A0);
        // moneda
        P.put('c', 0xFFE8B94A);
        P.put('C', 0xFFFBE29A);
        P.put('d', 0xFF9C7420);
        // tierra
        P.put('t', 0xFF8B5E3C);
        P.put('T', 0xFF6B452B);
        // granero
        P.put('R', 0xFFB5563F);
        P.put('D', 0xFF8A3F2E);
        P.put('M', 0xFF4A3428);
        P.put('B', 0xFF6B4226);
        // arbol
        P.put('e', 0xFF3F6B2B);
        P.put('E', 0xFF57883A);
        P.put('u', 0xFF6E4A2A);
    }

    static final String[] TRIGO = {
        "................",
        ".......gg.......",
        "......gAAg......",
        ".....gaAAag.....",
        ".....gaaaag.....",
        "......gaag......",
        ".....gaAAag.....",
        ".....gaaaag.....",
        "......gaag......",
        ".....gaaaag.....",
        "......gaag......",
        ".......ss.......",
        "......sss.......",
        ".....s.ss.s.....",
        ".......ss.......",
        "................",
    };

    static final String[] MAIZ = {
        "................",
        ".......hl.......",
        "......yAhl......",
        ".....lyAyl......",
        "....lyYAYyl.....",
        "....lyYAYyl.....",
        "....lyYAYyl.....",
        "....lyYAYyl.....",
        "....lyYAYyl.....",
        "....lyYAYyl.....",
        ".....lyYyl......",
        "......lyl.......",
        ".......s........",
        "......ss........",
        ".......s........",
        "................",
    };

    static final String[] BROTE = {
        "................",
        "................",
        "................",
        "................",
        "........h.......",
        ".....hhhhh......",
        "....h...s.h.....",
        "........s.......",
        "......h.s.h.....",
        ".....h..s..h....",
        "........s.......",
        "........s.......",
        "................",
        "................",
        "................",
        "................",
    };

    // Los animales van en 24x24 y no en 16x16: a 16 no caben la cabeza,
    // el cuerpo y las cuatro patas sin que se fundan en una mancha.
    // Se exportan a escala 4 para que midan lo mismo que el resto (96 px).

    static final String[] GALLINA = {
        "........................",
        "........................",
        ".............rr.........",
        "............rrrr........",
        "...........rrrrrr.......",
        "..........wwwwwwww......",
        "..w.......wwwwwwwww.....",
        ".www.....wwwwwwwwwww....",
        "..wwww...wwwkwwwwwwwoo..",
        "...wwwwwwwwwwwwwwwwwoo..",
        "....wwwwwwwwwwwwwwwww...",
        "...wwwwwwwwwwwwwwwwww...",
        "..wwwwwwwwWWWwwwwwwww...",
        "..wwwwwwwWWWWWwwwwwww...",
        "..wwwwwwwwWWWwwwwwwww...",
        "...wwwwwwwwwwwwwwwww....",
        "....wwwwwwwwwwwwwww.....",
        ".....wwwwwwwwwwwww......",
        "........oo....oo........",
        "........oo....oo........",
        ".......ooo....ooo.......",
        "........................",
        "........................",
        "........................",
    };

    // Vaca de perfil: cola a la izquierda, cabeza y hocico a la derecha.
    static final String[] VACA = {
        "........................",
        "........................",
        "........................",
        "........................",
        "........................",
        "................WW...WW.",
        "................wwwwwwww",
        "..n.............wwwwwwww",
        "..nn...........wwwwkwwww",
        "..nn....nnnnn..wwwwwwwww",
        "..wwwwwwnnnnnwwwwwwwpppp",
        ".wwwwwwwwnnnwwwwwwwwpppp",
        ".wwnnnnwwwwwwwwwwwwwwppp",
        ".wwnnnnwwwwwwwwwwwwwwww.",
        ".wwwwwwwwwnnnnwwwwwwww..",
        ".wwwwwwwwwnnnnwwwwwww...",
        "..wwwwwwwwwwwwwwwwww....",
        "..nn..nn......nn..nn....",
        "..nn..nn......nn..nn....",
        "..nn..nn......nn..nn....",
        "..kk..kk......kk..kk....",
        "........................",
        "........................",
        "........................",
    };

    // Granero de fondo: tejado oscuro, cuerpo rojo, porton y ventanuco.
    static final String[] GRANERO = {
        "......MMMMMMMM......",
        ".....MMMMMMMMMM.....",
        "....MMMMMMMMMMMM....",
        "...MMMMMMMMMMMMMM...",
        "..MMMMMMMMMMMMMMMM..",
        "..RRRRRRRRRRRRRRRR..",
        "..RRRRRRwwwwRRRRRR..",
        "..RRRRRRwwwwRRRRRR..",
        "..RRRRRRRRRRRRRRRR..",
        "..RRRRRBBBBBBRRRRR..",
        "..RRRRRBwwwwBRRRRR..",
        "..RRRRRBwBBwBRRRRR..",
        "..RRRRRBwwwwBRRRRR..",
        "..RRRRRBwwwwBRRRRR..",
        "..DDDDDDDDDDDDDDDD..",
        "....................",
    };

    // Arbol de fondo: copa redonda y tronco corto.
    static final String[] ARBOL = {
        ".....eeeee......",
        "...eeEEEEEee....",
        "..eEEEEEEEEEe...",
        ".eEEEEEEEEEEEe..",
        ".eEEEEEEEEEEEe..",
        "eEEEEEEEEEEEEEe.",
        "eEEEEEEEEEEEEEe.",
        ".eEEEEEEEEEEEe..",
        ".eEEEEEEEEEEEe..",
        "..eEEEEEEEEEe...",
        "...eeEEEEEee....",
        ".....eeeee......",
        "......uuu.......",
        "......uuu.......",
        "......uuu.......",
        "................",
    };

    // Parcela de tierra arada vista desde arriba, con borde de madera.
    static final String[] PARCELA = {
        "................",
        "................",
        "..TTTTTTTTTTTT..",
        "..TttttttttttT..",
        "..TtTtttTtttTT..",
        "..TttttttttttT..",
        "..TtttTtttTttT..",
        "..TttttttttttT..",
        "..TtTtttTtttTT..",
        "..TttttttttttT..",
        "..TtttTtttTttT..",
        "..TttttttttttT..",
        "..TTTTTTTTTTTT..",
        "................",
        "................",
        "................",
    };

    static final String[] MONEDA = {
        "................",
        "................",
        ".....dddddd.....",
        "....dcccccdd....",
        "...dcCCCCccd....",
        "..dcCccccCccd...",
        "..dcCcddccCcd...",
        "..dcCcdccCccd...",
        "..dcCccdcCccd...",
        "..dcCccddcccd...",
        "..dcCcccccccd...",
        "...dcccccccd....",
        "....dccccdd.....",
        ".....dddd.......",
        "................",
        "................",
    };

    public static void main(String[] args) throws Exception {
        new File(DESTINO).mkdirs();

        guardarSprite("trigo", TRIGO, 6);
        guardarSprite("maiz", MAIZ, 6);
        guardarSprite("brote", BROTE, 6);
        guardarSprite("gallina", GALLINA, 4);
        guardarSprite("vaca", VACA, 4);
        guardarSprite("moneda", MONEDA, 3);
        guardarSprite("parcela", PARCELA, 6);
        guardarSprite("granero", GRANERO, 7);
        guardarSprite("arbol", ARBOL, 6);

        guardarTextura("pergamino", texturaPergamino(48, 48), 2);
        guardarTextura("tierra", texturaTierra(32, 32), 2);

        System.out.println("Sprites generados en " + DESTINO);
    }

    // ------------------------------------------------------------------

    static void guardarSprite(String nombre, String[] mapa, int escala) throws Exception {
        int alto = mapa.length, ancho = mapa[0].length();
        BufferedImage base = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                char c = mapa[y].charAt(x);
                Integer color = P.get(c);
                if (color == null) {
                    throw new IllegalStateException("Color no definido: '" + c + "' en " + nombre);
                }
                base.setRGB(x, y, color);
            }
        }
        guardarTextura(nombre, base, escala);
    }

    /** Escala con vecino mas cercano para conservar el pixel duro. */
    static void guardarTextura(String nombre, BufferedImage base, int escala) throws Exception {
        int w = base.getWidth() * escala, h = base.getHeight() * escala;
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out.setRGB(x, y, base.getRGB(x / escala, y / escala));
            }
        }
        ImageIO.write(out, "png", new File(DESTINO + nombre + ".png"));
    }

    /**
     * Tierra arada: terrones de dos por dos pixeles en cuatro tonos.
     *
     * Es grano suelto, sin bandas horizontales, para que no se confunda
     * con los tablones de la caja de dialogo.
     */
    static BufferedImage texturaTierra(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int[] tonos = {0xFF8E6540, 0xFF7A5133, 0xFF6A4429, 0xFF5C3A22};
        Random r = new Random(11);
        for (int y = 0; y < h; y += 2) {
            for (int x = 0; x < w; x += 2) {
                int tono = variar(tonos[r.nextInt(tonos.length)], r, 5);
                for (int dy = 0; dy < 2 && y + dy < h; dy++) {
                    for (int dx = 0; dx < 2 && x + dx < w; dx++) {
                        img.setRGB(x + dx, y + dy, tono);
                    }
                }
            }
        }
        return img;
    }

    /** Pergamino crema con grano suave, para los paneles claros. */
    static BufferedImage texturaPergamino(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Random r = new Random(31);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                img.setRGB(x, y, variar(0xFFF4E4C1, r, 6));
            }
        }
        return img;
    }

    static int variar(int argb, Random r, int amplitud) {
        int d = r.nextInt(amplitud * 2 + 1) - amplitud;
        int a = (argb >>> 24) & 0xFF;
        int rr = clamp(((argb >> 16) & 0xFF) + d);
        int gg = clamp(((argb >> 8) & 0xFF) + d);
        int bb = clamp((argb & 0xFF) + d);
        return (a << 24) | (rr << 16) | (gg << 8) | bb;
    }

    static int clamp(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }
}
