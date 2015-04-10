package com.lastquestionsoft.lastquestion.general;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.TimeUtils;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.SndMgrValue;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.utils.Pair;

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
		for(Pair<Sound, Float> snd : soundList)
			snd.getFirst().stop();
		for(Pair<Sound, Float> snd : soundList)
			snd.getFirst().dispose();
		soundList.clear();
		sndMgrMessageList.clear();
		index = 0;
		lastPlayed = 0;
	}
	public void addMessage(SndMgrMessageEntry entry) {
		for(int i = 0; i < sndMgrMessageList.size; i++) //check if the message is already added, then don't add it again
			if(entry.message == sndMgrMessageList.get(i).message && entry.race.equals(sndMgrMessageList.get(i).race))
				return;
		sndMgrMessageList.add(entry);
	}
	public void playMessages() {
		sndMgrMessageList.sort();
		sndMgrMessageList.reverse();
		for(int i = 0; i < sndMgrMessageList.size; i++) {
			SndMgrMessageEntry e = sndMgrMessageList.get(i);
			Sound snd = Gdx.audio.newSound(Gdx.files.internal("sounds/" + Major.toMajor(manager.getRaceController().getRace(e.race)).getPrefix() + e.message.getPath()));
			soundList.add(new Pair<Sound, Float>(snd, e.volume));
		}
		Thread th = new Thread(new Runnable() {
			@Override
			public void run() {
				while(soundList.size > index) {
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
		if(sound != null) {
			sound.stop();
			sound.dispose();
		}
		sound = Gdx.audio.newSound(Gdx.files.internal("sounds/" + path));
		sound.play();
	}
	private void playItem() {
		if(soundList.size > index) {
			soundList.get(index).getFirst().play(soundList.get(index).getSecond());
			lastPlayed = TimeUtils.nanoTime();
			index++;
		}
	}
	@Override
	public void dispose() {
		for(Pair<Sound, Float> snd : soundList)
			snd.getFirst().dispose();
		if(sound != null) {
			sound.stop();
			sound.dispose();
		}
	}
}
