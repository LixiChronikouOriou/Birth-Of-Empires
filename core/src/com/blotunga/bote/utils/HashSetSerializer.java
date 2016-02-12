package com.blotunga.bote.utils;

/**
 * Created by dragon on 6/5/2015.
 */
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.serializers.CollectionSerializer;

import java.util.Collection;
import java.util.HashSet;

public class HashSetSerializer extends CollectionSerializer {
    @SuppressWarnings("rawtypes")
    @Override
    public Collection create(Kryo kryo, Input input, Class<Collection> type) {
        return new HashSet();
    }
}