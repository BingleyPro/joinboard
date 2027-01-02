package dev.bingley.joinboard.client.extension;

import java.util.UUID;

public interface ServerDataExtension {
    UUID joinboard$getId();

    void joinboard$setId(UUID id);

    boolean joinboard$needsIdSave();
}