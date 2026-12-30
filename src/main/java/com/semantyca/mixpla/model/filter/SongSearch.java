package com.semantyca.mixpla.model.filter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SongSearch {

    public static final Set<String> MOODS = Set.of("happy", "party", "aggressive", "sad", "relaxed");
    public static final int SLOW_MAX_BPM = 95;
    public static final int FAST_MIN_BPM = 120;

    private static final String DANCE_LABELS = "'danceable', 'dance', 'party', 'workout', 'upbeat', 'energetic'";
    private static final String DANCE_GENRES = "'house', 'techno', 'trance', 'ebm', 'drum-and-bass'";

    private SongSearch() {
    }

    public static String matches(String param) {
        return "(" + phrase(param) + " OR " + everyWord(param, words(), true) + ")";
    }

    public static String order(String param, SoundFragmentFilter filter, String tieBreak) {
        List<String> order = new ArrayList<>();
        String fast = filter != null && filter.getMinBpm() != null && filter.getMinBpm() >= FAST_MIN_BPM ? "TRUE" : null;
        if (param != null) {
            String word = "(lower(" + param + ") ~ '\\mfast\\M')";
            fast = fast == null ? word : fast;
            order.add(everyWord(param, ownWords(), false) + " DESC NULLS LAST");
            order.add("(" + phrase(param) + " AND trim(lower(" + param + ")) <> 'fast') DESC");
        }
        if (fast != null) {
            danceFirst(order, fast);
        }
        if (filter != null && filter.getMood() != null) {
            order.add("(t.add_info->'moods'->>'" + mood(filter) + "')::numeric DESC");
        }
        order.add(tieBreak);
        return String.join(", ", order);
    }

    public static String conditions(SoundFragmentFilter filter) {
        StringBuilder sql = new StringBuilder();
        if (filter.getMood() != null) {
            sql.append(" AND (t.add_info->'moods'->>'").append(mood(filter)).append("')::numeric >= 0.5");
        }
        if (filter.getMinBpm() != null) {
            sql.append(" AND (t.add_info->>'bpm')::numeric >= ").append(filter.getMinBpm().intValue());
        }
        if (filter.getMaxBpm() != null) {
            sql.append(" AND (t.add_info->>'bpm')::numeric <= ").append(filter.getMaxBpm().intValue());
        }
        return sql.toString();
    }

    private static void danceFirst(List<String> order, String fast) {
        String when = "CASE WHEN " + fast + " THEN ";
        order.add(when + "coalesce((t.add_info->>'bpm')::numeric >= " + FAST_MIN_BPM + ", false) END DESC NULLS LAST");
        order.add(when + tagged("mixpla__sound_fragment_labels", "id", "label_id", "__labels", DANCE_LABELS) + " END DESC NULLS LAST");
        order.add(when + tagged("mixpla__sound_fragment_genres", "sound_fragment_id", "genre_id", "__genres", DANCE_GENRES)
                + " END DESC NULLS LAST");
        order.add(when + "(t.add_info->'moods'->>'party')::numeric END DESC NULLS LAST");
    }

    private static String tagged(String link, String songColumn, String nameColumn, String table, String identifiers) {
        return "EXISTS (SELECT 1 FROM " + link + " l JOIN " + table + " n ON n.id = l." + nameColumn
                + " WHERE l." + songColumn + " = t.id AND n.identifier IN (" + identifiers + "))";
    }

    private static String mood(SoundFragmentFilter filter) {
        if (!MOODS.contains(filter.getMood())) {
            throw new IllegalArgumentException("Unknown mood: " + filter.getMood());
        }
        return filter.getMood();
    }

    private static String phrase(String param) {
        return "(strpos(lower(t.search_name), lower(" + param + ")) > 0)";
    }

    private static String everyWord(String param, String words, boolean typos) {
        String found = "strpos(doc.words, CASE WHEN length(w) <= 2 OR w ~ '^[0-9]+$' THEN ' ' || w || ' ' ELSE ' ' || w END) > 0";
        if (typos) {
            found = "(" + found + " OR (length(w) >= 5 AND word_similarity(w, t.search_name) >= 0.6))";
        }
        String query = "regexp_replace(regexp_replace(lower(" + param + "), "
                + "'\\m([a-g][#b]?)[ -]?(major|minor)\\M', '\\1\\2', 'g'), '\\m([0-9]+) ?bpm\\M', '\\1bpm', 'g')";
        return "(SELECT bool_and(" + found + ") FROM (SELECT " + words + " AS words OFFSET 0) doc, "
                + "regexp_split_to_table(" + query + ", '[^[:alnum:]#]+') w WHERE w <> '')";
    }

    private static String words() {
        String bpm = "(t.add_info->>'bpm')::numeric";
        String text = "concat_ws(' ', t.search_name, "
                + names("mixpla__sound_fragment_labels", "id", "label_id", "__labels") + ", "
                + names("mixpla__sound_fragment_genres", "sound_fragment_id", "genre_id", "__genres") + ", "
                + "(SELECT string_agg(g->>'genre', ' ') FROM jsonb_array_elements("
                + "CASE WHEN jsonb_typeof(t.add_info->'top_genres') = 'array' THEN t.add_info->'top_genres' ELSE '[]'::jsonb END) g), "
                + "(SELECT string_agg(m.key, ' ') FROM jsonb_each_text("
                + "CASE WHEN jsonb_typeof(t.add_info->'moods') = 'object' THEN t.add_info->'moods' ELSE '{}'::jsonb END) m "
                + "WHERE m.value::numeric >= 0.5), "
                + "concat(t.add_info->>'key', t.add_info->>'scale'), t.add_info->>'scale', "
                + "round(" + bpm + ")::text, round(" + bpm + ")::text || 'bpm', "
                + "CASE WHEN " + bpm + " <= " + SLOW_MAX_BPM + " THEN 'slow' WHEN " + bpm + " >= " + FAST_MIN_BPM
                + " THEN 'fast' WHEN " + bpm + " IS NOT NULL THEN 'medium' END)";
        return normalized(text);
    }

    private static String ownWords() {
        return normalized("concat_ws(' ', "
                + names("mixpla__sound_fragment_labels", "id", "label_id", "__labels") + ", "
                + names("mixpla__sound_fragment_genres", "sound_fragment_id", "genre_id", "__genres") + ", "
                + "concat(t.add_info->>'key', t.add_info->>'scale'), t.add_info->>'scale')");
    }

    private static String normalized(String text) {
        return "' ' || regexp_replace(lower(" + text + "), '[^[:alnum:]#]+', ' ', 'g') || ' '";
    }

    private static String names(String link, String songColumn, String nameColumn, String table) {
        return "(SELECT string_agg(concat_ws(' ', n.identifier, (SELECT string_agg(v.value, ' ') "
                + "FROM jsonb_each_text(coalesce(n.loc_name, '{}'::jsonb)) v)), ' ') FROM " + link + " l "
                + "JOIN " + table + " n ON n.id = l." + nameColumn + " WHERE l." + songColumn + " = t.id)";
    }
}
