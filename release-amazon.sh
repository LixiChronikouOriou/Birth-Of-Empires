#!/bin/bash
./gradlew android:assembleRelease
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
mv ./birth-of-the-empires.apk M2MYL5RDMI7LAQ-com.blotunga.bote.android-bote-nodrm.apk
popd
