package com.semantyca.mixpla.model.filter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SongSearchTest {

    private static SoundFragmentFilter filter(String mood, Integer minBpm, Integer maxBpm) {
        SoundFragmentFilter filter = new SoundFragmentFilter();
        filter.setMood(mood);
        filter.setMinBpm(minBpm);
        filter.setMaxBpm(maxBpm);
        return filter;
    }

    @Test
    void moodAndTempoNarrowTheSearch() {
        assertEquals(" AND (t.add_info->'moods'->>'sad')::numeric >= 0.5 AND (t.add_info->>'bpm')::numeric >= 60"
                + " AND (t.add_info->>'bpm')::numeric <= 95", SongSearch.conditions(filter("sad", 60, 95)));
        assertEquals("", SongSearch.conditions(new SoundFragmentFilter()));
        assertThrows(IllegalArgumentException.class, () -> SongSearch.conditions(filter("angry'", null, null)));
    }

    @Test
    void aFilterWithOnlySoundIsActive() {
        assertTrue(filter("sad", null, null).isActivated());
        assertTrue(filter(null, 120, null).isActivated());
        assertTrue(filter(null, null, 95).isActivated());
        assertFalse(new SoundFragmentFilter().isActivated());
    }

    @Test
    void theTieBreakComesLast() {
        assertEquals("t.reg_date DESC", SongSearch.order(null, null, "t.reg_date DESC"));
        assertEquals("(t.add_info->'moods'->>'sad')::numeric DESC, t.reg_date DESC",
                SongSearch.order(null, filter("sad", null, null), "t.reg_date DESC"));
        String withText = SongSearch.order("$2", null, "t.reg_date DESC");
        assertTrue(withText.startsWith("(strpos(lower(t.search_name), lower($2)) > 0) DESC, "));
        assertTrue(withText.endsWith(" DESC NULLS LAST, t.reg_date DESC"));
    }
}
