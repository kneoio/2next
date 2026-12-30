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
        assertTrue(SongSearch.order("$2", null, "t.reg_date DESC").endsWith(" DESC NULLS LAST, t.reg_date DESC"));
    }

    @Test
    void ownTagsComeBeforeTheText() {
        String order = SongSearch.order("$2", null, "t.reg_date DESC");
        assertTrue(order.indexOf("__genres") < order.indexOf("strpos(lower(t.search_name)"));
        assertFalse(order.substring(0, order.indexOf("strpos(lower(t.search_name)")).contains("top_genres"));
    }

    @Test
    void danceSongsComeFirstWhenFastIsAsked() {
        assertTrue(SongSearch.order("$1", null, "t.reg_date DESC").contains("CASE WHEN (lower($1) ~ '\\mfast\\M') THEN "));
        assertTrue(SongSearch.order(null, filter(null, 120, null), "t.reg_date DESC").contains("'danceable'"));
        assertFalse(SongSearch.order(null, filter(null, 60, 95), "t.reg_date DESC").contains("'danceable'"));
    }
}
