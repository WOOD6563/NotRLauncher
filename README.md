<h1 align="center">NotRLauncher (a.k.a. Not a Random Launcher)</h1>

<img src="./app_mojo/src/main/assets/mojo.png" align="left" width="150" height="150" alt="NotRLauncher logo">

[![Android CI](https://github.com/wood6563/notrlauncher/workflows/Android%20CI/badge.svg)](https://github.com/wood6563/notrlauncher/actions)
[![GitHub commit activity](https://img.shields.io/github/commit-activity/m/wood6563/notrlauncher)](https://github.com/wood6563/notrlauncher/actions)

* NotRLauncher is a launcher based on [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher) that allows you to play Minecraft: Java Edition on your Android device!

* It can run almost every version of Minecraft, allowing you to use .jar-only installers to install modloaders such as [Forge](https://files.minecraftforge.net/) and [Fabric](https://fabricmc.net/), and mods like [OptiFine](https://optifine.net).

<br clear="left"/>

## Navigation
- [Introduction](#introduction)
- [Getting NotRLauncher](#getting-notrlauncher)
- [Building](#building)
- [Current roadmap](#current-roadmap)
- [Known Issues](#known-issues)
- [License](#license)
- [Contributing](#contributing)
- [Third party components, licenses and sources](#third-party-components-licenses-and-sources-when-applicable)

## Introduction
* NotRLauncher is a Minecraft: Java Edition launcher for Android based on [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher), which itself is based on [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher).
* It can launch almost all available Minecraft versions, ranging from rd-132211 to 26.x snapshots (including Combat Test versions).
* Modding via Forge and Fabric is also supported.

## Getting NotRLauncher

You can get NotRLauncher via three methods:

1. Download the prebuilt app from the [releases section](https://github.com/wood6563/NotRLauncher/releases).
2. Get early builds from [GitHub Actions](https://github.com/wood6563/NotRLauncher/actions).
3. [Build](#building) it from source.

## Building
* Build the launcher (it will automatically download all required components):
```
./gradlew :app_mojo:assembleDebug
```
If you are building on Windows:
* Replace `./gradlew` with `.\gradlew.bat`
* Make sure `mojoexec`, `sdl` and `glfw` are symlinked into `app_mojo/src/main/jni/`

## Current roadmap
- [ ] To be decided

## Known Issues
- Some physical mice may have very slow mouse speed.
- On Holy GL4ES, large texture atlases may be distorted (resulting in stretched/blocky textures in modpacks).
- Probably more, that's why we have a bug tracker ;)

## License
- NotRLauncher is licensed under [GNU LGPLv3](https://github.com/wood6563/NotRLauncher/blob/v3_openjdk/LICENSE).

## Contributing
Any code change to this repository should be submitted as a pull request. The description should explain what the code does and give steps to test it.

## Third party components, licenses and sources (when applicable)
- [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher): [GNU LGPLv3 License](https://github.com/MojoLauncher/MojoLauncher/blob/v3_openjdk/LICENSE)
- [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher): [GNU LGPLv3 License](https://github.com/PojavLauncherTeam/PojavLauncher/blob/v3_openjdk/LICENSE)
- [MobileGL](https://github.com/MobileGL-Dev/MobileGL): [GNU LGPLv3 License](https://github.com/MobileGL-Dev/MobileGL/blob/main/LICENSE)
- [MobileGlues](https://github.com/MobileGL-Dev/MobileGlues): [GNU LGPLv2.1 License](https://github.com/MobileGL-Dev/MobileGlues/blob/main/LICENSE)
- [ANGLE](https://github.com/google/angle): [BSD-style License](https://github.com/google/angle/blob/main/LICENSE)
- Android Support and AndroidX Libraries: [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)
- [Holy GL4ES](https://github.com/artdeell/gl4es_extra_extra/): [MIT License](https://github.com/ptitSeb/gl4es/blob/master/LICENSE)
- [OpenJDK](https://github.com/PojavLauncherTeam/openjdk-multiarch-jdk8u): [GNU GPLv2 License](https://openjdk.java.net/legal/gplv2+ce.html)
- [GLFW](https://github.com/MojoLauncher/glfw): [zlib license](https://github.com/MojoLauncher/glfw/blob/glfw34/LICENSE.md)
- [SDL](https://github.com/MojoLauncher/MojoSDL): [zlib license](https://github.com/MojoLauncher/MojoSDL/blob/main/LICENSE.txt)
- [LWJGL2-GLFW](https://github.com/MojoLauncher/lwjgl2-glfw): BSD-3 License
- [LWJGL3](https://github.com/LWJGL/lwjgl3): [BSD-3 License](https://github.com/LWJGL/lwjgl3/blob/master/LICENSE.md)
- [mojoexec](https://github.com/MojoLauncher/mojoexec): [MIT License](https://github.com/MojoLauncher/mojoexec/blob/master/LICENSE)
- [Mesa 3D Graphics Library](https://gitlab.freedesktop.org/mesa/mesa): [MIT License](https://docs.mesa3d.org/license.html)
- [Shaderc](https://github.com/google/shaderc): [Apache License 2.0](https://github.com/google/shaderc/blob/main/LICENSE)
- [SPIRV-Cross](https://github.com/KhronosGroup/SPIRV-Cross): [Apache License 2.0](https://github.com/KhronosGroup/SPIRV-Cross/blob/main/LICENSE)
- [SPIRV-Tools](https://github.com/KhronosGroup/SPIRV-Tools): [Apache License 2.0](https://github.com/KhronosGroup/SPIRV-Tools/blob/main/LICENSE)
- [Caciocavallo](https://github.com/MojoLauncher/caciocavallo): [GNU GPLv2 License](https://github.com/MojoLauncher/caciocavallo/blob/master/LICENSE)
- [Caciocavallo17](https://github.com/MojoLauncher/caciocavallo17): [GNU GPLv2 License](https://github.com/MojoLauncher/caciocavallo17/blob/master/LICENSE)
- [pro-grade](https://github.com/pro-grade/pro-grade) (Java sandboxing security manager): [Apache License 2.0](https://github.com/pro-grade/pro-grade/blob/master/LICENSE.txt)
- [Authlib-Injector](https://github.com/yushijinhun/authlib-injector) (used for authorisation via ely.by): [AGPL-3.0](https://github.com/yushijinhun/authlib-injector/blob/develop/LICENSE)
- [alsoft](https://github.com/kcat/openal-soft/) (audio output library): [GNU Library General Public License](https://github.com/kcat/openal-soft/blob/master/COPYING) and [Modified PFFFT](https://github.com/kcat/openal-soft/blob/master/LICENSE-pffft)
- [oboe](https://github.com/google/oboe): [Apache License 2.0](https://github.com/google/oboe/blob/main/LICENSE)
- [checkerboarddrawable](https://github.com/duanhong169/CheckerboardDrawable): [Apache License 2.0](https://github.com/duanhong169/CheckerboardDrawable/blob/master/LICENSE)
- [portrait-sdp](https://github.com/PojavLauncherTeam/portrait-sdp) and [portrait-ssp](https://github.com/PojavLauncherTeam/portrait-ssp): [MIT License](https://github.com/PojavLauncherTeam/portrait-sdp/blob/master/LICENSE)
- [ExtendedView](https://github.com/Mathias-Boulay/ExtendedView): [MIT License](https://github.com/Mathias-Boulay/ExtendedView/blob/main/LICENSE)
- [android_gamepad_remapper](https://github.com/Mathias-Boulay/android_gamepad_remapper): [GNU LGPLv3 License](https://github.com/Mathias-Boulay/android_gamepad_remapper/blob/master/LICENSE)
- [virtual-joystick-android](https://github.com/Mathias-Boulay/virtual-joystick-android): [Apache License 2.0](https://github.com/Mathias-Boulay/virtual-joystick-android/blob/master/LICENSE)
- [exp4j](https://github.com/PojavLauncherTeam/exp4j): [Apache License 2.0](https://github.com/PojavLauncherTeam/exp4j/blob/master/LICENSE)
- [Google Gson](https://github.com/google/gson): [Apache License 2.0](https://github.com/google/gson/blob/main/LICENSE)
- [Noto Sans and Minecraft Ten fonts](./app_mojo/src/main/res/font): [SIL Open Font License 1.1](./app_mojo/src/main/assets/font/LICENSE_OFL.txt)
- Thanks to [Mineskin](https://mineskin.eu/) for providing Minecraft avatars.
