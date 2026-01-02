package guessinggame;

import java.util.*;

// ABSTRACT SUPERCLASS
abstract class GameObject {
    private String name;
    private Set<String> keywords = new LinkedHashSet<>();

    public GameObject(String name) {
        setName(name);
    }

    public abstract String getCategory();


    public String getName() {
        return name;
    }

    public final void setName(String name) {
        String n = (name == null) ? "" : name.trim();
        if (n.isEmpty())
            n = "Unknown";
        this.name = n;
    }

    public Set<String> getKeywords() {
        return keywords;
    }

    public final void setKeywords(Set<String> keywords) {
        if (keywords == null) {
            this.keywords = new LinkedHashSet<>();
            return;
        }
        LinkedHashSet<String> cleaned = new LinkedHashSet<>();
        for (String k : keywords) {
            if (k == null)
                continue;
            String kk = k.trim().toLowerCase(Locale.ROOT);
            if (!kk.isEmpty())
                cleaned.add(kk);
        }
        this.keywords = cleaned;
    }

    // Convenience
    public void addKeyword(String keyword) {
        if (keyword == null)
            return;
        String kk = keyword.trim().toLowerCase(Locale.ROOT);
        if (!kk.isEmpty())
            keywords.add(kk);
    }
}
