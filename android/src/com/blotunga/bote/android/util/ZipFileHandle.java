package com.blotunga.bote.android.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import android.content.res.AssetFileDescriptor;

import com.badlogic.gdx.Files.FileType;
import com.badlogic.gdx.files.FileHandle;

public class ZipFileHandle extends FileHandle
{
	public ZipFileHandle (File file, FileType type) {
		super(file, type);
	}
    public ZipFileHandle (String fileName) {
        super(fileName);
        if(fileName.endsWith(".png")) {
        	 AssetFileDescriptor desc = AndroidInfo.expansionFile.getAssetFileDescriptor("assets/"  + file.getPath().replace('\\', '/'));
        	 if(desc == null) {
        		 String name = fileName.substring(fileName.lastIndexOf("/"), fileName.length() - 1);
        		 fileName = fileName.replace(name, "ImageMissing.png");
        		 file = new File(fileName);
        	 }
        }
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
		if (file.getPath().length() == 0) return new ZipFileHandle(new File(name), type);
		return new ZipFileHandle(new File(file, name), type);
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
		return new ZipFileHandle(parent.getPath());
    }
    @Override
    public boolean exists() {
    	return read() != null;
    }
}