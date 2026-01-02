package guessinggame;

import java.util.*;

// SUBCLASSE
class Thing extends GameObject {
    public Thing(String name) {
        super(name);
    }

    public Thing(String name, Set<String> keywords) {
        super(name);
        setKeywords(keywords);
    }

    @Override
    public String getCategory() {
        return "object";
    }
}
