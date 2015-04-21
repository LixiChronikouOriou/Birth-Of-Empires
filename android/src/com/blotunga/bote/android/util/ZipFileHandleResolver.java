package com.blotunga.bote.android.util;

import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;

public class ZipFileHandleResolver implements FileHandleResolver {

	@Override
	public FileHandle resolve(String fileName) {
		return new ZipFileHandle(fileName);
	}

}
