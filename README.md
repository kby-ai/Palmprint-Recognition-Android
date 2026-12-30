<p align="center">
  <a href="https://play.google.com/store/apps/dev?id=7086930298279250852" target="_blank">
    <img alt="KBY-AI: face recognition, liveness detection, and ID verification SDKs" src="https://github-production-user-asset-6210df.s3.amazonaws.com/125717930/246971879-8ce757c3-90dc-438d-807f-3f3d29ddc064.png" width=500/>
  </a>  
</p>

# Palmprint Recognition SDK for Android

This repository demonstrates touchless palmprint recognition on Android, a contactless biometric technology for identity verification in eKYC and digital onboarding.

The native Android SDK combines hand landmark detection, edge detection, 2D Gabor filtering, and feature extraction. The demo app has two main stages: palm region of interest (ROI) extraction and palm feature matching. KBY-AI has also trained a palm vein recognition model.

## Resources

- 🆔 **ID Document Liveness Detection (Linux):** [Try Here](https://web.kby-ai.com)   <span><img src="https://github.com/kby-ai/.github/assets/125717930/bcf351c5-8b7a-496e-a8f9-c236eb8ad59e" alt="badge" width="36" height="20"></span>
- 🤗 **Hugging Face:** [Visit Here](https://huggingface.co/kby-ai)  
- 📚 **Products & Resources:** [Browse Here](https://github.com/kby-ai/Product)  
- 🛟 **Help Center:** [Read Here](https://docs.kby-ai.com)  
- 💼 **KYC Verification Demo (Android):** [Check It Out](https://github.com/kby-ai/KYC-Verification-Demo-Android)  
- 🙋‍♀️ **Docker Hub:** [Explore Here](https://hub.docker.com/r/kbyai/palmprint-recognition)  

## NIST FRTE Evaluation

KBY-AI's face recognition algorithm is ranked among the top performers in the NIST Face Recognition Technology Evaluation (FRTE) 1:1, formerly known as FRVT. See the [NIST FRTE 1:1 report](https://pages.nist.gov/frvt/html/frvt11.html).

![KBY-AI results in the NIST FRTE 1:1 evaluation, 2024-12-20](https://github.com/user-attachments/assets/16b4cee2-3a91-453f-94e0-9e81262393d7)

### Palm Recognition SDK Repositories

  | No.      | Repository | SDK Details | Status |
  |------------------|------------------|------------------|------------------|
  | 1        | [Palmprint Recognition - Linux](https://github.com/kby-ai/Palmprint-Recognition-Docker)    | Palmprint Comparison Linux SDK | Available |
  | 2        | [Palmprint Recognition - Docker](https://hub.docker.com/r/kbyai/palmprint-recognition)    | Palmprint Comparison Docker Image | Available |
  | 3        | [Palmvein Recognition - Linux](https://github.com/kby-ai/Palmvein-Recognition-Docker)    | Palmvein Comparison Linux SDK | Available |
  | ➡️        | <b>[Palmprint Recognition - Android](https://github.com/kby-ai/Palmprint-Recognition-Android)</b>    | <b>Palmprint Comparison Android SDK</b> | <b>Available</b> |
  | 5        | [Palmprint Recognition - iOS](https://github.com/kby-ai/Palmprint-Recognition-iOS)    | Palmprint Comparison iOS SDK | Available |
  | 6        | [Palmvein Recognition - Docker](https://hub.docker.com/r/kbyai/palmvein-recognition)    | Palmvein Comparison Docker Image | Available |

> Explore more KBY-AI SDKs in the [KBY-AI product catalog](https://github.com/kby-ai/Product).

## Try the APK

### Google Play

<a href="https://play.google.com/store/apps/details?id=com.kbyai.facerecognition" target="_blank">
  <img alt="Get it on Google Play" src="https://user-images.githubusercontent.com/125717930/230804673-17c99e7d-6a21-4a64-8b9e-a465142da148.png" height=80/>
</a>

## Performance Video

Watch the [demo video on YouTube](https://www.youtube.com/watch?v=Z8mIbdopAjc) to see it in action.

[![Android palmprint recognition demo video](https://img.youtube.com/vi/Z8mIbdopAjc/0.jpg)](https://www.youtube.com/watch?v=Z8mIbdopAjc)

## Screenshots

<p float="left">
  <img alt="Android palmprint recognition screenshot 1" src="https://github.com/user-attachments/assets/976b144e-78e9-4544-b8ab-f293ae29ff6e" width=200/>
  <img alt="Android palmprint recognition screenshot 2" src="https://github.com/user-attachments/assets/82e6af88-396f-428b-ba01-aa08e8aa8c1f" width=200/>
  <img alt="Android palmprint recognition screenshot 3" src="https://github.com/user-attachments/assets/b9cc0535-aae8-46e2-82c3-6a82382fc0e6" width=200/>
  <img alt="Android palmprint recognition screenshot 4" src="https://github.com/user-attachments/assets/33a15cd2-5055-4ddd-ba93-dac18a9de541" width=200/>
</p>

## SDK License

This code shows how to activate the SDK with your license key:

https://github.com/kby-ai/Palmprint-Recognition-Android/blob/c60738c19e6061c718e9039224c6b1718add79ee/app/src/main/java/com/kbyai/palmdemo/MainActivity.kt#L163-L170

To request a license, contact the KBY-AI team:

🧙 **Email:** [contact@kby-ai.com](mailto:contact@kby-ai.com)</br>
🧙 **Telegram:** [@kbyaisupport](https://t.me/kbyaisupport)</br>
🧙 **WhatsApp:** [+1 (334) 840-2323](https://wa.me/+13348402323)</br>
🧙 **Discord:** [KBY-AI Community](https://discord.gg/dRQgmnEDR)</br>

## About SDK

### 1. Setup

1. Copy the SDK (`libpalmsdk` folder) to the root folder of your project.

2. Add the SDK to your project in `settings.gradle`.
```bash
include ':libpalmsdk'
```

3. Add the dependency to your `build.gradle` file.
```bash
implementation project(path: ':libpalmsdk')
```

### 2. Using the SDK

```java
int ret = PalmSDK.setActivation(license);              // 0 = success
if (ret == PalmSDK.SDK_SUCCESS) ret = PalmSDK.init(getAssets());

PalmResult palm = PalmSDK.palmDetection(bitmap);       // null = no usable palm
byte[] template = PalmSDK.templateExtraction(palm);    // 512 bytes
float score = PalmSDK.similarityCalculation(template, registeredTemplate);
boolean match = score > PalmSDK.MATCH_THRESHOLD;       // 0.65
```
Call these functions on a background thread. Use upright color images that are not mirrored.
`PalmSDK.yuv2Bitmap` converts NV21 camera frames.
Returns `SDK_SUCCESS` if activation succeeds, or an error code otherwise.

| Code | Meaning |
| --- | --- |
| 0 | Success |
| -1 | Invalid license, or a license for another product |
| -2 | The license is for another application ID |
| -3 | License expired |
| -4 | `init` was called without a successful activation |
| -5 | The models could not be loaded |

### 3. Using the Demo

The main screen follows the [Face Attribute SDK](https://github.com/kby-ai/FaceAttribute-Android) demo.

| Button | Action |
| --- | --- |
| Enroll | Picks a palm photo from the gallery and adds it to the list |
| Identify | Verifies a palm from the back camera against the enrolled list |
| Capture | Registers a palm with the back camera, then shows it in the list |
| About | Shows the KBY-AI description and contacts |

The camera screen uses 1080 x 1920 frames, the torch, and center focus, and shows a palm outline and progress ring. For each frame:

1. MediaPipe looks for a hand. Frames without a hand are skipped.
2. The SDK finds the palm and aligns it. The detection confidence must be at least `0.8`.
3. The SDK extracts the template.
   - `Capture`: two frames in a row must match each other. This rejects blurred frames. Enrolled palms are kept in memory and are lost when the app closes.
   - `Identify`: the best score across all enrolled palms must be above `0.65`.
