#!/bin/bash
mv -f ./android/assets/graphics ../assets
mv -f ./android/assets/sounds ../assets
touch ./android/assets/data/marker
./gradlew android:assembleRelease
pushd ../assets
#zip main.38.com.blotunga.bote.android.zip -0 -r ./graphics ./sounds
#mv main.38.com.blotunga.bote.android.zip ../main.38.com.blotunga.bote.android.obb
popd
mv -f ../assets/* ./android/assets/
rm -f ./android/assets/data/marker
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
popd
