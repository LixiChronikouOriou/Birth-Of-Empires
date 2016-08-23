/*
 * Copyright (C) 2014-2016 Blotunga
 *
 * This file is part of the Birth of the Empires project.
 *
 * Licensed under Mozilla Public License, v. 2.0. (the "License").
 * You may not use this file except in compliance with
 * the License. You may obtain a copy of the License at:
 *
 * http://mozilla.org/MPL/2.0/
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.blotunga.bote.android;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.concurrent.Semaphore;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.DriveIntegration;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.ui.optionsview.SaveInfo;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.drive.Drive;
import com.google.android.gms.drive.DriveApi.DriveContentsResult;
import com.google.android.gms.drive.DriveApi.MetadataBufferResult;
import com.google.android.gms.drive.DriveContents;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.drive.DriveFolder;
import com.google.android.gms.drive.DriveFolder.DriveFileResult;
import com.google.android.gms.drive.DriveFolder.DriveFolderResult;
import com.google.android.gms.drive.DriveId;
import com.google.android.gms.drive.Metadata;
import com.google.android.gms.drive.MetadataBuffer;
import com.google.android.gms.drive.MetadataChangeSet;
import com.google.android.gms.drive.query.Filter;
import com.google.android.gms.drive.query.Filters;
import com.google.android.gms.drive.query.Query;
import com.google.android.gms.drive.query.SearchableField;

public class GoogleCloudIntegration implements DriveIntegration {
    AndroidPlatformApiIntegrator apiIntegrator;
    private Array<String> filenames;
    private DriveId directoryId;
    private String fileName;
    private Semaphore waitSema;

    public GoogleCloudIntegration(AndroidPlatformApiIntegrator apiIntegrator) {
        this.apiIntegrator = apiIntegrator;
    }

    @Override
    public void writeSavesToDrive(Array<SaveInfo> saveInfos) {
        filenames = new Array<String>();
        for (SaveInfo si : saveInfos) {
            String imgPath = GameConstants.getSaveLocation() + si.fileName + ".png";
            filenames.add(si.fileName + ".sav");
            FileHandle fh = new FileHandle(imgPath);
            if (fh.exists())
                filenames.add(si.fileName + ".png");
        }
        filenames.add("settings.ini");
        waitSema = new Semaphore(0);

        final String folderName = apiIntegrator.launcher.getPackageName();
        final MetadataChangeSet changeSet = new MetadataChangeSet.Builder().setTitle(folderName).build();
        Drive.DriveApi.requestSync(apiIntegrator.mGoogleApiClient);
        new Thread() {
            @Override
            public void run() {
                DriveId driveId = exists(folderName, null, Drive.DriveApi.getRootFolder(apiIntegrator.mGoogleApiClient));
                if (driveId == null)
                    Drive.DriveApi.getRootFolder(apiIntegrator.mGoogleApiClient)
                            .createFolder(apiIntegrator.mGoogleApiClient, changeSet).setResultCallback(folderCreateCallback);
                else
                    writeToDriveId(driveId);
            }
        }.start();
    }

    private void writeToDriveId(DriveId driveId) {
        this.directoryId = driveId;
        for (String fileName : filenames) {
            GoogleCloudIntegration.this.fileName = fileName;
            Drive.DriveApi.newDriveContents(apiIntegrator.mGoogleApiClient).setResultCallback(driveContentsCallback);
            try {
                waitSema.acquire();
            } catch (InterruptedException e) {
            }
        }
    }

    final private ResultCallback<DriveContentsResult> driveContentsCallback = new ResultCallback<DriveContentsResult>() {
        @Override
        public void onResult(DriveContentsResult result) {
            if (!result.getStatus().isSuccess()) {
                System.err.println("Error while trying to create new file contents");
                return;
            }
            final DriveContents driveContents = result.getDriveContents();

            new Thread() {
                @Override
                public void run() {

                    // write content to DriveContents
                    DriveId fileId = exists(fileName, null, directoryId.asDriveFolder());
                    OutputStream outputStream = driveContents.getOutputStream();
                    if (fileId != null) {
                        DriveContentsResult driveContentsResult = fileId.asDriveFile()
                                .open(apiIntegrator.mGoogleApiClient, DriveFile.MODE_WRITE_ONLY, null).await();
                        outputStream = driveContentsResult.getDriveContents().getOutputStream();
                    }
                    try {
                        String path = fileName.endsWith(".ini") ? Gdx.files.getLocalStoragePath() : GameConstants
                                .getSaveLocation();
                        FileInputStream fi = new FileInputStream(path + fileName);
                        byte[] buffer = new byte[1024];
                        int len = fi.read(buffer);
                        while (len != -1) {
                            outputStream.write(buffer, 0, len);
                            len = fi.read(buffer);
                        }
                        outputStream.close();
                        fi.close();
                    } catch (IOException e) {
                        System.err.println(e.getMessage());
                    }

                    MetadataChangeSet changeSet = new MetadataChangeSet.Builder().setTitle(fileName).setStarred(false).build();

                    if (fileId == null) {
                        // create a file on root folder
                        directoryId.asDriveFolder().createFile(apiIntegrator.mGoogleApiClient, changeSet, driveContents)
                                .setResultCallback(fileCallback);
                    }
                    waitSema.release();
                }
            }.start();
        }
    };

    final private ResultCallback<DriveFileResult> fileCallback = new ResultCallback<DriveFileResult>() {
        @Override
        public void onResult(DriveFileResult result) {
            if (!result.getStatus().isSuccess()) {
                System.err.println("Error while trying to create the file");
                return;
            }
        }
    };

    final ResultCallback<DriveFolderResult> folderCreateCallback = new ResultCallback<DriveFolderResult>() {
        @Override
        public void onResult(DriveFolderResult result) {
            if (!result.getStatus().isSuccess()) {
                System.err.println("Error while trying to create the folder");
                return;
            }
            System.err.println("Created a folder: " + result.getDriveFolder().getDriveId());
            writeToDriveId(result.getDriveFolder().getDriveId());
        }
    };

    private DriveId exists(String title, String mime, DriveFolder fldr) {
        ArrayList<Filter> fltrs = new ArrayList<Filter>();
        fltrs.add(Filters.eq(SearchableField.TRASHED, false));
        if (title != null)
            fltrs.add(Filters.eq(SearchableField.TITLE, title));
        if (mime != null)
            fltrs.add(Filters.eq(SearchableField.MIME_TYPE, mime));
        Query qry = new Query.Builder().addFilter(Filters.and(fltrs)).build();
        MetadataBufferResult rslt = (fldr == null) ? Drive.DriveApi.query(apiIntegrator.mGoogleApiClient, qry).await() : fldr
                .queryChildren(apiIntegrator.mGoogleApiClient, qry).await();
        if (rslt.getStatus().isSuccess()) {
            MetadataBuffer mdb = null;
            try {
                mdb = rslt.getMetadataBuffer();
                if (mdb == null)
                    return null;
                for (Metadata md : mdb) {
                    if ((md == null) || md.isTrashed())
                        continue;
                    return md.getDriveId();
                }
            } finally {
                if (mdb != null)
                    mdb.close();
            }
        }
        return null;
    }

    @Override
    public void readSavesFromDrive() {
        // TODO Auto-generated method stub

    }

}
