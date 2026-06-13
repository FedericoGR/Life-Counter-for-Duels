# Manual QA Checklist

## Core Launch

* Launch app.
* Launch app cold after a fresh install.
* Launch app after process death or app restart.
* Verify app works offline.
* Verify no network permission.
* Verify app in airplane mode.
* Verify true black dark-only UI.
* Verify no images, logos, official branding, or protected card game assets.
* Verify no animations, shadows, blur, or gradients.
* Verify release build smoke test.

## Duel Flow

* Verify player one selection.
* Verify player two selection.
* Verify ADD mode.
* Verify SUBTRACT mode.
* Verify SET mode.
* Verify plain values such as `1200`, `+500`, and `-800`.
* Verify arithmetic expressions such as `200 + 300 - 150`, `2*(400+50)`, `1000/4`, and `8000*0.25`.
* Verify percentages such as `50%`.
* Verify `h` halves current life points.
* Verify `%n` divides current life points.
* Verify `k` suffix such as `1k` and `1.5k`.
* Verify invalid calculator input shows an error and preserves input.
* Verify undo and redo.
* Verify redo truncates after undo followed by a new action.
* Verify presets `8000`, `4000`, and `16000`, including cancel/confirm before reset.
* Verify persistence after app restart.
* Verify undo and redo after app restart.
* Verify export/share log.
* Verify export does not request storage permission.
* Toggle Keep screen awake on and off.
* Confirm screen awake behavior manually on device.
* Toggle haptics on and off.
* Confirm haptics are absent when off.
* Confirm haptics are subtle when on.
* Confirm settings persist after app restart.

## Accessibility And Devices

* Verify TalkBack labels for players, operation buttons, keypad, undo/redo, presets, and errors.
* Verify selected player and selected operation are not indicated by color alone.
* Verify large font scale.
* Verify small phone portrait layout.
* Verify landscape behavior if the device rotates.
* Verify low battery / power saver behavior manually.
* Confirm app remains usable in battery saver / power saver mode.
* Confirm no `WAKE_LOCK` permission.
* Verify app switch/background/return.
* Verify clear match/reset behavior.
