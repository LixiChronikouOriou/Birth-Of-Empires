package com.lastquestionsoft.lastquestion.utils;

import java.util.Collection;
import java.util.HashSet;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.serializers.CollectionSerializer;


public class HashSetSerializer extends CollectionSerializer {
    @SuppressWarnings("rawtypes")
	@Override
    public Collection create(Kryo kryo, Input input, Class<Collection> type) {
        return new HashSet();
    }
}
