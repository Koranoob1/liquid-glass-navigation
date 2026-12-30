/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-30.
 */
package app.morphe.extension.shared.ui.glass;

/**
 * V12.64: the look of the dark glass of iOS 26, for the snackbar, the menus and the buttons of the Shorts. The buttons of
 * the player have its edge, over the clear glass that iOS has there. V12.65: not the navigation bar, whose darker glass the
 * user prefers. Measured from the tab bar of iOS 26.6: over black the glass is 46 of 255, colors behind it are seen at about 0.6 of their brightness but as strong as they are, and light fades out within 1dp of the edge, in the
 * color that the lens pulls there. An earlier picture of iOS 26 was darker (32 over black); the newer one is what was asked for.
 */
public final class LiquidGlassLook {
    /** How much is seen of what is behind the glass, and the light of the glass. */
    public static final float SEEN = 0.6f, LIGHT = 0.18f;
    /** The brightest tone. White text on it has a contrast of 4.5, less a bit where no film is above it. */
    public static final float BRIGHTEST = 0.47f;
    /** The light of the edge, and how much of the color there is added to it. */
    public static final float EDGE = 0.13f, EDGE_COLOR = 0.3f;
    /** The same glass as a color, where nothing can be bent: over a picture that is not known. And its edge. */
    public static final int FILM = 0xA1494949, FILM_EDGE = 0x2BFFFFFF;
    /** The width of the edge, in density pixels. */
    public static final float EDGE_WIDTH = 0.8f;

    /**
     * For a shader, before its own code.
     * darkGlass: c is what is behind, seen how much of it is left, light that of the glass, most the brightest tone,
     * and color how much is left of the difference to gray.
     * darkEdge: how much of the edge is seen, from the distance to it, its normal and the pixels of a density pixel.
     */
    public static final String SHADER = "const float SEEN = " + SEEN + "; const float LIGHT = " + LIGHT + "; const float BRIGHTEST = " + BRIGHTEST
            + "; const float EDGE = " + EDGE + "; const float EDGE_COLOR = " + EDGE_COLOR + ";\n" + """
        float3 darkGlass(float3 c, float seen, float light, float most, float color) {
            float luma = dot(c, float3(0.2126,0.7152,0.0722));
            float bright = max(luma*seen + light, 0.001);
            float knee = most*0.6;
            float held = bright < knee ? bright : most - (most-knee)*exp((knee-bright)/(most-knee));
            return clamp(held + (c-luma)*color, 0.0, 1.0);
        }
        float darkEdge(float depth, float2 n, float dp) {
            return (0.7 + 0.3*abs(dot(n, float2(0.5,0.8660254)))) * clamp(1.15 - depth/dp, 0.0, 1.0);
        }
        """;

    private LiquidGlassLook() {
    }
}
