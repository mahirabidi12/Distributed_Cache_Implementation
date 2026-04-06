package com.cache.model;

import java.util.Objects;

public class ShardId {

    private final String identifier;

    public ShardId(String identifier) {
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return Objects.equals(identifier, ((ShardId) obj).identifier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(identifier);
    }

    @Override
    public String toString() {
        return "Shard(" + identifier + ")";
    }
}
