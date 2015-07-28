#!/bin/bash
./gradlew android:assembleRelease
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
mv ./birth-of-the-empires.apk M1ZM89JE1V5SBR-bote-nodrm.apk
popd
