# Test checklist
- CI must compile a full MPP for each pinned upstream version.
- Verify patch discovery in Manager stable and prerelease with compatible Patcher engines.
- Patch a supported stock YouTube APK, not an already modified APK.
- Test patch off/on, original glass off/on, dark/light, navigation button reorder, rotation, Shorts, bottom insets and tablets.
- API 26–30 original glass; 31–32 upstream blur if available; 33+ experimental shader with native background.
- Check clipping, black rectangles, flicker, animations and Logcat. Native backdrop behavior is device dependent.
- Do not treat successful compilation as successful device testing.

## v2 checks
- On a solid black background, the capsule and selected pill should visibly differ with the optional patch enabled. With it disabled, upstream appearance must be unchanged.
- Scroll a colorful feed underneath the bar and verify live bending; if the layout has no overlapping content, only highlights or native backdrop can be shown. Verify no flickering, ghost UI, or video movement.
