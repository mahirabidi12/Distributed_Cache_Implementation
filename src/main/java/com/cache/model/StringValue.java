package com.cache.model;

public class StringValue implements CacheValue {

    private final String data;

    public StringValue(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }

    @Override
    public String toString() {
        return data;
    }
}
