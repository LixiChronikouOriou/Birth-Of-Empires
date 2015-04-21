package com.blotunga.bote.android.util;

import java.io.IOException;
import java.io.InputStream;

import com.badlogic.gdx.files.FileHandle;

public class ZipFileHandle extends FileHandle
{
    public ZipFileHandle (String fileName) {     
        super(fileName);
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
}