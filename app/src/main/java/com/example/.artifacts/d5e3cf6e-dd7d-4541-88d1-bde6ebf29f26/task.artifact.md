# Task Tracker - Gear Navigation & Control Customization

- [x] **Phase 1: Customization Layout (`activity_customization.xml`)**
  - [x] Design landscape layout with title "PERSONALIZAR CONTROLES", FrameLayout drag container for 6 buttons, and bottom action buttons (Salvar Alterações, Restaurar Padrão, Voltar).
- [x] **Phase 2: Customization Activity Logic (`CustomizationActivity.java`)**
  - [x] Implement smooth drag-and-drop touch listener with boundary constraints.
  - [x] Implement "Salvar Alterações" persistence via `SharedPreferences` (proportional ratios).
  - [x] Implement "Restaurar Padrão" confirmation dialog and reset logic.
  - [x] Implement "Voltar" action.
- [x] **Phase 3: Control Activity Integration (`ControlActivity.java`, `AndroidManifest.xml`)**
  - [x] Update gear button click listener to open `CustomizationActivity`.
  - [x] Implement loading of saved custom button positions in `ControlActivity` (`onResume()` / startup).
  - [x] Register `CustomizationActivity` in `AndroidManifest.xml`.
- [x] **Phase 4: Build Verification & Walkthrough**
  - [x] Build project with `app:assembleDebug` successfully.
  - [x] Create walkthrough documentation (`walkthrough.artifact.md`).
