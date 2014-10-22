package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.utils.ObjectSet;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

@SuppressWarnings("rawtypes")
public class ObjectSetSerializer extends Serializer<ObjectSet> {
	public ObjectSetSerializer() {
		setAcceptsNull(true);
	}
	private Class genericType;

    @Override
	public void setGenerics (Kryo kryo, Class[] generics) {
    	if (generics != null && generics.length > 0)
    		if (kryo.isFinal(generics[0])) genericType = generics[0];
    }

    @Override
	public void write (Kryo kryo, Output output, ObjectSet set) {
        int length = set.size;
        output.writeInt(length, true);
        if (length == 0) return;
        if (genericType != null) {
            Serializer serializer = kryo.getSerializer(genericType);
            genericType = null;
            for (Object element : set)
                kryo.writeObjectOrNull(output, element, serializer);
        } else {
            for (Object element : set)
                kryo.writeClassAndObject(output, element);
        }
    }

    @SuppressWarnings("unchecked")
	@Override
	public ObjectSet read (Kryo kryo, Input input, Class<ObjectSet> type) {
    	ObjectSet set = new ObjectSet();
        kryo.reference(set);
        int length = input.readInt(true);
        set.ensureCapacity(length);
        if (genericType != null) {
            Class elementClass = genericType;
            Serializer serializer = kryo.getSerializer(genericType);
            genericType = null;
            for (int i = 0; i < length; i++)
                set.add(kryo.readObjectOrNull(input, elementClass, serializer));
        } else {
            for (int i = 0; i < length; i++)
                set.add(kryo.readClassAndObject(input));
        }
        return set;
    }
}
