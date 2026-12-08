# Test checklist
- CI must compile a full MPP for each pinned upstream version.
- Verify patch discovery in Manager stable and prerelease with compatible Patcher engines.
- Patch a supported stock YouTube APK, not an already modified APK.
- Test patch off/on, original glass off/on, dark/light, navigation button reorder, rotation, Shorts, bottom insets and tablets.
- API 26–30 original glass; 31–32 upstream blur if available; 33+ experimental shader with native background.
- Check clipping, black rectangles, flicker, animations and Logcat. Native backdrop behavior is device dependent.
- Do not treat successful compilation as successful device testing.
