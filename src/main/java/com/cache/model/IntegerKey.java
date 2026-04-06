package com.cache.model;

public class IntegerKey implements CacheKey {

    private final int id;

    public IntegerKey(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return id == ((IntegerKey) obj).id;
    }

    @Override
    public String toString() {
        return "Key(" + id + ")";
    }
}
