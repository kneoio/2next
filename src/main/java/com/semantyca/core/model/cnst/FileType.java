package com.semantyca.core.model.cnst;

public enum FileType {
    SOUND_FRAGMENT(101),
    OPUS_ENCODED_SOUND_FRAGMENT(102),
    // Stems of a sound fragment (its vocals, drums, bass and the rest, at the song's
    // head and tail), written by Spectra for its mixing only.
    STEM_VOCALS(103),
    STEM_DRUMS(104),
    STEM_BASS(105),
    STEM_OTHER(106),
    BRAND_LOGO(201);

    private final int code;

    FileType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public boolean isStem() {
        return code >= 103 && code <= 106;
    }

    public static FileType fromCode(int code) {
        for (FileType s : values()) {
            if (s.code == code) return s;
        }
        throw new IllegalArgumentException("Unknown code: " + code);
    }
}
