#!/bin/bash
mv -f ./android/assets/graphics ../assets
mv -f ./android/assets/sounds ../assets
./gradlew android:assembleRelease
pushd ..
#zip main.1.com.blotunga.bote.android.zip -0 -r assets/
#mv main.1.com.blotunga.bote.android.zip main.1.com.blotunga.bote.android.obb
popd
mv -f ../assets/* ./android/assets/
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
popd
