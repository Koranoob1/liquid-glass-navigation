package app.morphe.extension.shared.settings.preference;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/** V12.70: says below the kinds of 'Morphe MicroG stream spoofing' why this bundle has no API spoofing. */
final class LiquidGlassApiNote {
    private LiquidGlassApiNote() {
    }

    static void addTo(Context context, Dialog dialog) {
        View list = dialog.findViewById(android.R.id.list);
        if (list == null || !(list.getParent() instanceof LinearLayout content)) return;
        final boolean korean = "ko".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        View note = CustomDialog.createSecondaryText(context, korean
                ? "API 스푸핑이 없는 이유: 모르페가 직접 운영하는 비공개 서비스라 모르페 공식 패치에서만 쓸 수 있습니다. "
                + "이 앱은 비공식 패치로 만들어져서 뺐습니다. 유튜브는 공식 패치에서도 로컬 스푸핑을 권장합니다."
                : "Why there is no API spoofing: it is a private service of Morphe that only the official Morphe patches may use. "
                + "This app was made with unofficial patches, so it was taken out. "
                + "The official patches also recommend local spoofing for YouTube.", 13);
        note.setPadding(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp8);
        content.addView(note, content.indexOfChild(list) + 1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
