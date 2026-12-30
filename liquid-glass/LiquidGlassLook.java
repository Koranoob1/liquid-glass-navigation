/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-30.
 */
package app.morphe.extension.shared.ui.glass;

/**
 * The look of the dark glass of the snackbar, the menus and the buttons of the Shorts. The buttons of the player have its
 * edge, over the clear glass that iOS has there. The navigation bar has its own darker glass, as the user prefers it.
 * V12.66: V12.64 had the values of the tab bar of iOS 26.6. Its own light made black pages gray, and the user found it bad.
 * This is between a clearer and a darker one that were shown over real pages: hardly any light of its own, so black stays
 * black, and a bright edge that makes the shape seen there.
 */
public final class LiquidGlassLook {
    /** How much is seen of what is behind the glass, and the light of the glass. */
    public static final float SEEN = 0.58f, LIGHT = 0.045f;
    /** The brightest tone. White text on it has a contrast of 4.5. */
    public static final float BRIGHTEST = 0.44f;
    /** How strong the colors are, compared to the page. */
    public static final float COLOR = 0.9f;
    /** The light of the edge, and how much of the color there is added to it. */
    public static final float EDGE = 0.28f, EDGE_COLOR = 0.7f;
    /** The softer light inside of the edge, compared to it. It is gone after about 10dp. */
    public static final float GLOW = 0.15f;
    /** The same glass as a color, where nothing can be bent: over a picture that is not known. And its edge. */
    public static final int FILM = 0x90141414, FILM_EDGE = 0x57FFFFFF;
    /** The width of the edge, in density pixels. */
    public static final float EDGE_WIDTH = 0.8f;

    /**
     * For a shader, before its own code.
     * darkGlass: c is what is behind, seen how much of it is left, light that of the glass, most the brightest tone,
     * and color how much is left of the difference to gray.
     * darkEdge: how much of the edge is seen, from the distance to it, its normal and the pixels of a density pixel.
     */
    public static final String SHADER = "const float SEEN = " + SEEN + "; const float LIGHT = " + LIGHT + "; const float BRIGHTEST = " + BRIGHTEST
            + "; const float EDGE = " + EDGE + "; const float EDGE_COLOR = " + EDGE_COLOR
            + "; const float COLOR = " + COLOR + "; const float GLOW = " + GLOW + ";\n" + """
        float3 darkGlass(float3 c, float seen, float light, float most, float color) {
            float luma = dot(c, float3(0.2126,0.7152,0.0722));
            float bright = max(luma*seen + light, 0.001);
            float knee = most*0.6;
            float held = bright < knee ? bright : most - (most-knee)*exp((knee-bright)/(most-knee));
            return clamp(held + (c-luma)*color*COLOR, 0.0, 1.0);
        }
        float darkEdge(float depth, float2 n, float dp) {
            return (0.3 + 0.7*abs(dot(n, float2(0.5,0.8660254)))) * clamp(1.15 - depth/dp, 0.0, 1.0)
                + GLOW*exp(-max(depth, 0.0)/(4.0*dp));
        }
        """;

    private LiquidGlassLook() {
    }
}
