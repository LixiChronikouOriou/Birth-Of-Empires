#!/bin/bash
./gradlew android:assembleRelease
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
mv ./birth-of-the-empires.apk MMBQ6FH2VWDV4-bote-nodrm.apk
popd
