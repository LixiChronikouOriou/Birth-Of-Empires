#!/bin/bash

function update_expansion()
{
    APK_VERSION=`cat ./android/AndroidManifest.xml  | grep versionCode |  sed 's/[^0-9]*//g'`
    OLD_VERSION=`cat ./core/src/com/blotunga/bote/constants/GameConstants.java  | grep apkExpansionFileVersion |  sed 's/[^0-9]*//g'`
    OLD_SIZE=`cat ./core/src/com/blotunga/bote/constants/GameConstants.java  | grep apkExpansionFileSize |  sed 's/[^0-9]*//g'`
    sed -i "s/apkExpansionFileVersion    = ${OLD_VERSION}/apkExpansionFileVersion    = ${APK_VERSION}/g" core/src/com/blotunga/bote/constants/GameConstants.java
    pushd ../assets
    zip main.$APK_VERSION.com.blotunga.bote.android.zip -0 -r ./graphics ./sounds
    mv main.$APK_VERSION.com.blotunga.bote.android.zip ../main.$APK_VERSION.com.blotunga.bote.android.obb
    NEW_SIZE=`ls -nl ../main.$APK_VERSION.com.blotunga.bote.android.obb | awk '{print $5}'`
    popd
    sed -i "s/apkExpansionFileSize      = ${OLD_SIZE}/apkExpansionFileSize      = ${NEW_SIZE}/g" core/src/com/blotunga/bote/constants/GameConstants.java
}

mv -f ./android/assets/graphics ../assets
mv -f ./android/assets/sounds ../assets
touch ./android/assets/data/googlemarker
if [[ $1 = "--exp" ]]; then
    update_expansion
fi
./gradlew android:assembleRelease
mv -f ../assets/* ./android/assets/
rm -f ./android/assets/data/googlemarker
cp ./android/build/outputs/apk/android-release-unsigned.apk ../../packaging
pushd ../../packaging
./sign.sh
popd
