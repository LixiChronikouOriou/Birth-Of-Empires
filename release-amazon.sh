#!/bin/bash
#if [ -z
touch ./android/assets/data/amazonmarker
./gradlew android:assembleRelease
rm -f ./android/assets/data/amazonmarker
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
mv ./birth-of-the-empires.apk $1-com.blotunga.bote.android-bote-nodrm.apk
popd
