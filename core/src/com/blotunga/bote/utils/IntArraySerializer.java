package com.blotunga.bote.utils;

import com.badlogic.gdx.utils.IntArray;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

public class IntArraySerializer extends Serializer<IntArray> {
    public IntArraySerializer() {
        setAcceptsNull(true);
    }

    @Override
    public void write(Kryo kryo, Output output, IntArray object) {
        int length = object.size;
        output.writeInt(length, true);
        if (length == 0)
            return;
        for (int i = 0; i < length; i++)
            output.writeInt(object.get(i));
    }

    @Override
    public IntArray read(Kryo kryo, Input input, Class<IntArray> type) {
        IntArray array = new IntArray();
        kryo.reference(array);
        int length = input.readInt(true);
        array.ensureCapacity(length);
        for (int i = 0; i < length; i++)
            array.add(input.readInt());
        return array;
    }

}
