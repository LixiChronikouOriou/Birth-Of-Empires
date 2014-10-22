package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.utils.IntSet;
import com.badlogic.gdx.utils.IntSet.IntSetIterator;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

public class IntSetSerializer extends Serializer<IntSet> {
	public IntSetSerializer() {
		setAcceptsNull(true);
	}

	@Override
	public void write(Kryo kryo, Output output, IntSet object) {
        int length = object.size;
        output.writeInt(length, true);
        if (length == 0) return;
        for(IntSetIterator iter = object.iterator(); iter.hasNext;)
        	output.write(iter.next());
	}

	@Override
	public IntSet read(Kryo kryo, Input input, Class<IntSet> type) {
		IntSet set = new IntSet();
        kryo.reference(set);
        int length = input.readInt(true);
        set.ensureCapacity(length);
        for (int i = 0; i < length; i++)
        	set.add(input.readInt());
        return set;
	}

}
