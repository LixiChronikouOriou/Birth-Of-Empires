package com.badlogic.gdx.backends.android;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import android.content.res.AssetFileDescriptor;

import com.badlogic.gdx.Files.FileType;
import com.badlogic.gdx.backends.android.AndroidFileHandle;
import com.badlogic.gdx.files.FileHandle;
import com.blotunga.bote.android.util.AndroidInfo;

public class AndroidZipFileHandle extends AndroidFileHandle {
	AssetFileDescriptor assetFd;	
	public AndroidZipFileHandle(String fileName) {			
		super(null, fileName, fileName.endsWith(".ogg") ? FileType.Internal : FileType.Absolute);
		assetFd = AndroidInfo.expansionFile.getAssetFileDescriptor("assets/"  + file.getPath().replace('\\', '/'));
		if(fileName.endsWith(".png")) {
			 if(assetFd == null) {
				 String name = fileName.substring(fileName.lastIndexOf("/") + 1, fileName.length());
				 fileName = fileName.replace(name, "ImageMissing.png");
				 file = new File(fileName);
			 }
	   }
	}
    public AndroidZipFileHandle(File file, FileType type) {
		super(null, file, type);
	}
	@Override
    public InputStream read()
    {
        InputStream input = null;

        try {
            input = AndroidInfo.expansionFile.getInputStream("assets/" + file.getPath().replace('\\', '/'));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return input;
    }
    @Override
	public FileHandle child (String name) {
		if (file.getPath().length() == 0) return new AndroidZipFileHandle(new File(name), type);
		return new AndroidZipFileHandle(new File(file, name), type);
	}
    @Override
    public FileHandle parent() {
		File parent = file.getParentFile();
		if (parent == null) {
			if (type == FileType.Absolute)
				parent = new File("/");
			else
				parent = new File("");
		}
		return new AndroidZipFileHandle(parent.getPath());
    }
    @Override
    public boolean exists() {
    	return read() != null;
    }
}
