package guessinggame;

import java.util.*;

// SUBCLASSE
class Animal extends GameObject {
    public Animal(String name) {
        super(name);
    }

    public Animal(String name, Set<String> keywords) {
        super(name);
        setKeywords(keywords);
    }

    @Override
    public String getCategory() {
        return "animal";
    }
}
