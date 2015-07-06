#!/bin/bash
./gradlew android:assembleRelease
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
mv ./birth-of-the-empires.apk M22C9S4JM5WVPU-birth-of-the-empires-nodrm.apk
popd
