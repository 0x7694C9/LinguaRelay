package com.aurora.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
public class PlayerLanguage
{
    private final UUID uuid;
    @Setter
    private String languageCode; // e.g. "en", "fr", "de", "es"

    public PlayerLanguage(UUID uuid, String languageCode)
    {
        this.uuid = uuid;
        this.languageCode = languageCode;
    }

}
