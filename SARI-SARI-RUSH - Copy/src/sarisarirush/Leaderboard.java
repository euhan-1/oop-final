package sarisarirush;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ENCAPSULATION: Leaderboard keeps its internal list private.
 * Only controlled methods can read or modify scores.
 */
public class Leaderboard {

    public static class Entry {
        private final String name;
        private final int score;

        public Entry(String name, int score) {
            this.name  = name;
            this.score = score;
        }

        public String getName()  { return name; }
        public int    getScore() { return score; }
    }

    private final List<Entry> entries = new ArrayList<>();
    private static final int MAX_ENTRIES = 10;

    public void addEntry(String name, int score) {
        // Avoid duplicate entries for same name and score
        for (Entry e : entries) {
            if (e.getName().equals(name) && e.getScore() == score) return;
        }
        entries.add(new Entry(name, score));
        entries.sort(Comparator.comparingInt(Entry::getScore).reversed());
        if (entries.size() > MAX_ENTRIES) {
            entries.subList(MAX_ENTRIES, entries.size()).clear();
        }
    }

    public List<Entry> getEntries() {
        return List.copyOf(entries); // defensive copy
    }

    public int getRank(String name, int score) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getName().equals(name)
             && entries.get(i).getScore() == score) {
                return i + 1;
            }
        }
        return -1;
    }

    public void clear() {
        entries.clear();
    }
}