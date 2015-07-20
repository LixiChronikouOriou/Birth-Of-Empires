#!/bin/bash
./gradlew android:assembleRelease
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
mv ./birth-of-the-empires.apk M2NE9U2XKVI6GL-bote-nodrm.apk
popd
