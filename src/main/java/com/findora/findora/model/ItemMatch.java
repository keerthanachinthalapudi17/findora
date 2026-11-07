
package com.findora.findora.model;

public class ItemMatch {

    private final Item item;
    private final int score;
    private final String explanation;

    public ItemMatch(Item item, int score, String explanation) {
        this.item = item;
        this.score = score;
        this.explanation = explanation;
    }

    public Item getItem() {
        return item;
    }

    public int getScore() {
        return score;
    }

    public String getExplanation() {
        return explanation;
    }
}
