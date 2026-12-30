<p align="center">
  <a href="https://play.google.com/store/apps/dev?id=7086930298279250852" target="_blank">
    <img alt="" src="https://github-production-user-asset-6210df.s3.amazonaws.com/125717930/246971879-8ce757c3-90dc-438d-807f-3f3d29ddc064.png" width=500/>
  </a>  
</p>

### Our facial recognition algorithm is globally top-ranked by NIST in the FRVT 1:1 leaderboards. <span><img src="https://github.com/kby-ai/.github/assets/125717930/bcf351c5-8b7a-496e-a8f9-c236eb8ad59e" alt="badge" width="36" height="20"></span>  
[Latest NIST FRVT evaluation report 2024-12-20](https://pages.nist.gov/frvt/html/frvt11.html)  

![FRVT Sheet](https://github.com/user-attachments/assets/16b4cee2-3a91-453f-94e0-9e81262393d7)

#### 🆔 ID Document Liveness Detection - Linux - [Here](https://web.kby-ai.com)  <span><img src="https://github.com/kby-ai/.github/assets/125717930/bcf351c5-8b7a-496e-a8f9-c236eb8ad59e" alt="badge" width="36" height="20"></span>
#### 🤗 Hugging Face - [Here](https://huggingface.co/kby-ai)
#### 📚 Product & Resources - [Here](https://github.com/kby-ai/Product)
#### 🛟 Help Center - [Here](https://docs.kby-ai.com)
#### 💼 KYC Verification Demo - [Here](https://github.com/kby-ai/KYC-Verification-Demo-Android)
#### 🙋‍♀️ Docker Hub - [Here](https://hub.docker.com/r/kbyai/palmprint-recognition)

# PalmRecognition-Android

## Overview

Touchless `palmprint` recognition is a biometric technology which provides effective and reliable personal identification in `eKYC` or digital onboarding process.</br>
We have built `palm print` recognition on `Android` native platform by applying `hand landmarking`, `edge detection`, `2D-Gabor filter` and `feature extraction` approaches. we have `palm vein` recognition model trained, as well.</br>
`KBY-AI`'s palm recognition(`palm-print/palm-vein`) demo app consists of 2 kinds of part: `ROI` extraction and plam feature matching algorithm.</br>
### ◾PalmRecognitionSDK Product List
  | No.      | Repository | SDK Details | Status |
  |------------------|------------------|------------------|------------------|
  | 1        | [Palmprint Recognition - Linux](https://github.com/kby-ai/Palmprint-Recognition-Linux)    | Palmprint Comparison Linux SDK | Available |
  | 2        | [Palmprint Recognition - Docker](https://hub.docker.com/r/kbyai/palmprint-recognition)    | Palmprint Comparison Docker Image | Available |
  | 3        | [Palmvein Recognition - Linux](https://github.com/kby-ai/Palmvein-Recognition-Docker)    | Palmvein Comparison Linux SDK | Available |
  | ➡️        | <b>[Palmprint Recognition - Android](https://github.com/kby-ai/Palmprint-Recognition-Android)</b>    | <b>Palmprint Comparison Android SDK</b> | <b>Available</b></b> |
  | 5        | [Palmprint Recognition - iOS](https://github.com/kby-ai/Palmprint-Recognition-iOS)    | Palmprint Comparison iOS SDK | Available |
  | 6        | [Palmvein Recognition - Docker](https://hub.docker.com/r/kbyai/palmvein-recognition)    | Palmvein Comparison Docker Image | Available |

> To get more products, please visit products [here](https://github.com/kby-ai):<br/>
> In this repository, we integrated `KBY-AI`'s both `palm print` `ROI` extraction and `palm print` feature matching technology into `Android` native platform.</br>
## Try the APK

### Google Play

<a href="https://play.google.com/store/apps/details?id=com.kbyai.facerecognition" target="_blank">
  <img alt="" src="https://user-images.githubusercontent.com/125717930/230804673-17c99e7d-6a21-4a64-8b9e-a465142da148.png" height=80/>
</a>

## Performance Video

You can visit our YouTube video [here](https://www.youtube.com/watch?v=Z8mIbdopAjc) to see how well our demo app works.</br>
[![Palm Recognition Android](https://img.youtube.com/vi/Z8mIbdopAjc/0.jpg)](https://www.youtube.com/watch?v=Z8mIbdopAjc)

## Screenshots
<p float="left">
  <img src="https://github.com/user-attachments/assets/976b144e-78e9-4544-b8ab-f293ae29ff6e" width=200/>
  <img src="https://github.com/user-attachments/assets/82e6af88-396f-428b-ba01-aa08e8aa8c1f" width=200/>
  <img src="https://github.com/user-attachments/assets/b9cc0535-aae8-46e2-82c3-6a82382fc0e6" width=200/>
  <img src="https://github.com/user-attachments/assets/33a15cd2-5055-4ddd-ba93-dac18a9de541" width=200/>
</p>

## SDK License
- The code below shows how to use the license: https://github.com/kby-ai/Palmprint-Recognition-Android/blob/c60738c19e6061c718e9039224c6b1718add79ee/app/src/main/java/com/kbyai/palmdemo/MainActivity.kt#L163-L170
- To request a license, please contact us:</br>
🧙`Email:` contact@kby-ai.com</br>
🧙`Telegram:` [@kbyaisupport](https://t.me/kbyaisupport)</br>
🧙`WhatsApp:` [+1 (334) 840-2323](https://wa.me/+13348402323)</br>
🧙`Discord:` [KBY-AI Community](https://discord.gg/dRQgmnEDR)</br>

## About SDK

### 1. Set up
1. Copy the SDK (`libpalmsdk` folder) to the `root` folder in your project.

2. Add SDK to the project in `settings.gradle`.
```bash
include ':libpalmsdk'
```

3. Add dependency to your `build.gradle`.
```bash
implementation project(path: ':libpalmsdk')
```

### 2. Using an SDK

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
If activation is successful, the return value will be `SDK_SUCCESS`. Otherwise, an error value will be returned.

| Code | Meaning |
| --- | --- |
| 0 | Success |
| -1 | Invalid license, or a license for another product |
| -2 | The license is for another application ID |
| -3 | License expired |
| -4 | `init` was called without a successful activation |
| -5 | The models could not be loaded |

### 3. How the demo is used

The main screen follows the <Face Attribute SDK>(https://github.com/kby-ai/FaceAttribute-Android) demo.

| Button | Action |
| --- | --- |
| Enroll | Picks a palm photo from the gallery and adds it to the list |
| Identify | Verifies a palm from the back camera against the enrolled list |
| Capture | Registers a palm with the back camera, then shows it in the list |
| About | Shows the KBY-AI description and contacts |

The camera screen follows 1080 x 1920 frames, torch, center focus, palm outline and progress ring. For each frame:

1. `MediaPipe` looks for a hand. Frames without a hand are skipped.
2. The `SDK` finds the palm and aligns it. The detection confidence must be at least `0.8`.
3. The `SDK` extracts the template.
   - `Capture`: the best score of all enrolled palms must be above `0.65`.</br>
     Enrolled palms are kept in memory and are lost when the app closes.</br>
   - `Identify`: two frames in a row must match each other. This rejects blurred frames.
