package app.morphe.extension.shared.settings.preference;

import android.app.Dialog;
import android.content.Context;
import android.preference.ListPreference;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/**
 * V12.71: only one kind of liquid glass at a time. While ours is used, the liquid glass of Morphe cannot be chosen.
 * The other way round is in LiquidGlassNavigationBar (V12.70). The other glass styles are always free to choose,
 * as ours is drawn on the places they turn on.
 */
@SuppressWarnings("deprecation")
public final class LiquidGlassChoiceLock {
    private static final String STYLE_KEY = "morphe_glass_style", LIQUID = "LIQUID";

    private static volatile BooleanSupplier used = () -> false;

    private LiquidGlassChoiceLock() {
    }

    /** V12.72: a setting of Morphe that ours uses too, available also while only ours is on. */
    public static Setting.Availability or(BooleanSupplier ours, Setting.Availability official) {
        return new Combined(ours, true, official);
    }

    /** V12.72: a setting of Morphe that changes nothing while ours is on. */
    public static Setting.Availability unless(BooleanSupplier ours, Setting.Availability official) {
        return new Combined(ours, false, official);
    }

    private record Combined(BooleanSupplier ours, boolean available, Setting.Availability official)
            implements Setting.Availability {
        @Override
        public boolean isAvailable() {
            return ours.getAsBoolean() ? available : official.isAvailable();
        }

        @Override
        public List<Setting<?>> getParentSettings() {
            return ours.getAsBoolean() ? List.of() : official.getParentSettings();
        }
    }

    /** @param ours If our liquid glass is used now. */
    public static void setUsed(BooleanSupplier ours) {
        used = ours;
    }

    public static String text(Context context) {
        return isKorean(context)
                ? "Liquid Glass UI를 사용 중이라 모르페 공식 리퀴드 글래스는 쓸 수 없습니다. "
                + "하단바 > 리퀴드 글래스를 끄고 다시 시작하면 쓸 수 있습니다"
                : "The official Liquid glass of Morphe is not available while Liquid Glass UI is used. "
                + "Turn off Navigation bar > Liquid Glass and restart to use it";
    }

    static boolean isKorean(Context context) {
        return "ko".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    private static boolean isLocked(ListPreference list) {
        return STYLE_KEY.equals(list.getKey()) && used.getAsBoolean();
    }

    /** @return If the value can be chosen. If not, says why. */
    static boolean allows(ListPreference list, Object value) {
        if (!LIQUID.equals(value) || !isLocked(list)) return true;
        Utils.showToastLong(text(list.getContext()));
        return false;
    }

    /** @return The entries, with the liquid glass dimmed while it is locked. */
    static CharSequence[] entries(ListPreference list, CharSequence[] entries) {
        final int index = list.findIndexOfValue(LIQUID);
        if (index < 0 || entries == null || index >= entries.length || !isLocked(list)) return entries;
        CharSequence[] dimmed = Arrays.copyOf(entries, entries.length, CharSequence[].class);
        SpannableString entry = new SpannableString(entries[index]);
        entry.setSpan(new ForegroundColorSpan(0xFF808080), 0, entry.length(), 0);
        dimmed[index] = entry;
        return dimmed;
    }

    static void addNote(ListPreference list, Dialog dialog) {
        if (isLocked(list)) addNote(list.getContext(), dialog, text(list.getContext()));
    }

    /** Adds a text below the list of a dialog. */
    static void addNote(Context context, Dialog dialog, String text) {
        View list = dialog.findViewById(android.R.id.list);
        if (list == null || !(list.getParent() instanceof LinearLayout content)) return;
        View note = CustomDialog.createSecondaryText(context, text, 13);
        note.setPadding(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp8);
        content.addView(note, content.indexOfChild(list) + 1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
