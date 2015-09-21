package com.badlogic.gdx.backends.android;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import android.content.res.AssetFileDescriptor;

import com.badlogic.gdx.Files.FileType;
import com.badlogic.gdx.backends.android.AndroidFileHandle;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.ObjectSet;
import com.blotunga.bote.android.util.AndroidInfo;

public class AndroidZipFileHandle extends AndroidFileHandle {
    private static class AudioExtensions {
        private static AudioExtensions instance;
        private ObjectSet<String> extensions;

        private AudioExtensions() {
            extensions = new ObjectSet<String>();
            extensions.addAll(".mp3");
            extensions.addAll(".wma");
            extensions.addAll(".wav");
            extensions.addAll(".mp2");
            extensions.addAll(".aac");
            extensions.addAll(".ac3");
            extensions.addAll(".au");
            extensions.addAll(".ogg");
            extensions.addAll(".flac");
        }

        static private AudioExtensions getInstance() {
            if (instance == null)
                instance = new AudioExtensions();
            return instance;
        }

        public static boolean isAudio(String fileName) {
            if (fileName.contains(".")) {
                String ext = fileName.substring(fileName.lastIndexOf("."), fileName.length());
                return getInstance().extensions.contains(ext.toLowerCase(Locale.ENGLISH));
            }
            return false;
        }
    }

    private AssetFileDescriptor assetFd;

    public AndroidZipFileHandle(String fileName) {
        super(null, fileName, AudioExtensions.isAudio(fileName) ? FileType.Internal : FileType.Absolute);
        assetFd = AndroidInfo.expansionFile.getAssetFileDescriptor(file.getPath().replace('\\', '/'));
        if (fileName.endsWith(".png")) {
            if (assetFd == null) {
                String name = fileName.substring(fileName.lastIndexOf("/") + 1, fileName.length());
                fileName = fileName.replace(name, "ImageMissing.png");
                file = new File(fileName);
            }
        }
    }

    public AndroidZipFileHandle(File file, FileType type) {
        super(null, file, type);
    }

    public AssetFileDescriptor getAssetFd() {
        return assetFd;
    }

    @Override
    public InputStream read() {
        InputStream input = null;

        try {
            input = AndroidInfo.expansionFile.getInputStream(file.getPath().replace('\\', '/'));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return input;
    }

    @Override
    public FileHandle child(String name) {
        if (file.getPath().length() == 0)
            return new AndroidZipFileHandle(new File(name), type);
        return new AndroidZipFileHandle(new File(file, name), type);
    }

    @Override
    public FileHandle parent() {
        File parent = file.getParentFile();
        if (parent == null) {
            parent = new File("");
        }
        return new AndroidZipFileHandle(parent.getPath());
    }

    @Override
    public boolean exists() {
        return read() != null;
    }
}
