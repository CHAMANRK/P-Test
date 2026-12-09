# P Test — HANDOFF

## Purpose
Guest profile vs main profile mein kitna data milta hai, yeh check karne ka test app.
Har button ek permission maangta hai, phir sirf count / file names dikhata hai.

## Package
com.chaman.ptest (app name: P Test), native Kotlin, minSdk 26, targetSdk 34

## Checks
- Contacts: total contacts ka count
- Files / Gallery: images ka count + pehle 20 file names (MediaStore Images only)
- Camera: permission status + camera IDs (camera open nahi hota)
- SMS: SMS count (READ_SMS)

## Safety rules
- INTERNET permission nahi hai, data bahar nahi ja sakta
- Koi data file/DB me save nahi hota
- Sirf file names aur counts dikhte hain, content nahi

## Known limitations (v0.1)
- Files check sirf images dikhata hai; documents/downloads ke liye MediaStore.Files add karna next step hai
- "Contact logs" ko contacts list maana gaya hai; call log alag check chahiye to batana
- Permission deny/granted dono states ka farq test karne ke liye guest aur main profile dono me chalao

## Build
GitHub Actions (.github/workflows/build.yml) se debug APK banega, Actions ke Artifacts se download karo.

## Test plan
1. Guest profile mein app install karo, har button dabao, permission deny karo, result note karo
2. Guest profile mein permission allow karo, result note karo (expect: zero / empty)
3. Main profile mein same app install karo, permission allow karo, result note karo
4. Dono results ka farq hi final proof hai

## Status
v0.1 generated. Device test pending.
