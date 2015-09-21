package com.blotunga.bote.general;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.TimeUtils;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.SndMgrValue;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.utils.Pair;

public class SoundManager implements Disposable {
    private ResourceManager manager;
    private Array<SndMgrMessageEntry> sndMgrMessageList;
    private Array<Pair<Sound, Float>> soundList;
    private long delay;
    private long lastPlayed;
    private int index;
    private Sound sound;

    public SoundManager(ResourceManager manager) {
        this.manager = manager;
        sndMgrMessageList = new Array<SndMgrMessageEntry>();
        soundList = new Array<Pair<Sound, Float>>();
        index = 0;
        lastPlayed = 0;
        delay = 1;
    }

    public void clearMessages() {
        for (Pair<Sound, Float> snd : soundList)
            snd.getFirst().stop();
        for (Pair<Sound, Float> snd : soundList)
            snd.getFirst().dispose();
        soundList.clear();
        sndMgrMessageList.clear();
        index = 0;
        lastPlayed = 0;
    }

    public void addMessage(SndMgrMessageEntry entry) {
        for (int i = 0; i < sndMgrMessageList.size; i++) //check if the message is already added, then don't add it again
            if (entry.message == sndMgrMessageList.get(i).message && entry.race.equals(sndMgrMessageList.get(i).race))
                return;
        sndMgrMessageList.add(entry);
    }

    public void playMessages() {
        sndMgrMessageList.sort();
        sndMgrMessageList.reverse();
        for (int i = 0; i < sndMgrMessageList.size; i++) {
            SndMgrMessageEntry e = sndMgrMessageList.get(i);
            String sndPath = "sounds/" + Major.toMajor(manager.getRaceController().getRace(e.race)).getPrefix()
                    + e.message.getPath();
            Sound snd;
            if (GameConstants.RunFromGooglePlay)
                snd = Gdx.audio.newSound(manager.getResolver().resolve(sndPath));
            else
                snd = Gdx.audio.newSound(Gdx.files.internal(sndPath));
            soundList.add(new Pair<Sound, Float>(snd, e.volume));
        }
        Thread th = new Thread(new Runnable() {
            @Override
            public void run() {
                while (soundList.size > index) {
                    if (TimeUtils.nanoTime() - lastPlayed > delay * 1000000000) {
                        playItem();
                    }
                }
            }
        });
        th.start();
    }

    public void playSound(SndMgrValue type, String racePrefix) {
        playSound(racePrefix + type.getPath());
    }

    public void playSound(SndMgrValue type) {
        playSound(type.getPath());
    }

    public void playSound(String path) {
        if (sound != null) {
            sound.stop();
            sound.dispose();
        }
        path = "sounds/" + path;
        if (GameConstants.RunFromGooglePlay)
            sound = Gdx.audio.newSound(manager.getResolver().resolve(path));
        else
            sound = Gdx.audio.newSound(Gdx.files.internal(path));
        sound.play(manager.getGameSettings().effectsVolume);
    }

    private void playItem() {
        if (soundList.size > index) {
            long id = soundList.get(index).getFirst().play(soundList.get(index).getSecond());
            sound.setVolume(id, manager.getGameSettings().effectsVolume);
            lastPlayed = TimeUtils.nanoTime();
            index++;
        }
    }

    @Override
    public void dispose() {
        for (Pair<Sound, Float> snd : soundList)
            snd.getFirst().dispose();
        if (sound != null) {
            sound.stop();
            sound.dispose();
        }
    }
}
