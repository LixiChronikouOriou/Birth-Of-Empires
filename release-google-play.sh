#!/bin/bash
mv -f ./android/assets/graphics ../assets
mv -f ./android/assets/sounds ../assets
touch ./android/assets/data/googlemarker
./gradlew android:assembleRelease
pushd ../assets
#zip main.63.com.blotunga.bote.android.zip -0 -r ./graphics ./sounds
#mv main.63.com.blotunga.bote.android.zip ../main.63.com.blotunga.bote.android.obb
popd
mv -f ../assets/* ./android/assets/
rm -f ./android/assets/data/googlemarker
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
popd
