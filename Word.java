package com.wordsphere.app;

public class Word {
    public final int id;
    public final String oromo, english, definition, example, category;
    public final boolean favorite;
    public Word(int id, String oromo, String english, String definition,
                String example, String category, boolean favorite) {
        this.id=id; this.oromo=oromo; this.english=english; this.definition=definition;
        this.example=example; this.category=category; this.favorite=favorite;
    }
}
