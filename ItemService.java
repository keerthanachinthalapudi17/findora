
package com.findora.findora.service;

import com.findora.findora.model.Item;
import com.findora.findora.model.ItemMatch;
import com.findora.findora.repository.ItemRepository;

import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Comparator;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public Item saveItem(Item item) {
        return itemRepository.save(item);
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public Item getItemById(Long id) {
        return itemRepository.findById(id).orElse(null);
    }

    public List<Item> getItemsByStatus(String status) {
        return itemRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<Item> searchItems(String title) {
        return itemRepository.findByTitleContainingIgnoreCase(title);
    }

    // Get reports submitted by a particular student
    public List<Item> getStudentReports(Long studentId) {
        return itemRepository.findByOwner_IdOrderByCreatedAtDesc(studentId);
    }

    // Intelligent matching engine
    public List<ItemMatch> findMatches(Item lostItem) {

        List<Item> foundItems = getItemsByStatus("Found");

        return foundItems.stream()
                .map(foundItem -> calculateMatch(lostItem, foundItem))
                .filter(match -> match.getScore() >= 30)
                .sorted(Comparator.comparingInt(ItemMatch::getScore).reversed())
                .toList();
    }

    private ItemMatch calculateMatch(Item lost, Item found) {

        int score = 0;
        StringBuilder explanation = new StringBuilder();

        // 1. Category: 25 points
        if (same(lost.getCategory(), found.getCategory())) {
            score += 25;
            explanation.append("Same category. ");
        }

        // 2. Item name: up to 20 points
        int nameScore = similarity(lost.getTitle(), found.getTitle());
        int namePoints = nameScore * 20 / 100;
        score += namePoints;

        if (namePoints > 0) {
            explanation.append("Similar item names. ");
        }

        // 3. Description: up to 15 points
        int descriptionScore = similarity(
                lost.getDescription(), found.getDescription());

        int descriptionPoints = descriptionScore * 15 / 100;
        score += descriptionPoints;

        if (descriptionPoints > 0) {
            explanation.append("Description keywords overlap. ");
        }

        // 4. Location: 20 points
        if (same(lost.getLocation(), found.getLocation())) {
            score += 20;
            explanation.append("Same campus location. ");
        }

        // 5. Colour: 10 points
        if (same(lost.getColour(), found.getColour())) {
            score += 10;
            explanation.append("Same colour. ");
        }

        // 6. Date proximity: 10 points
        if (lost.getItemDate() != null && found.getItemDate() != null) {

            long daysApart = Math.abs(
                    ChronoUnit.DAYS.between(
                            lost.getItemDate(),
                            found.getItemDate()
                    )
            );

            if (daysApart == 0) {
                score += 10;
                explanation.append("Same reported date. ");
            } else if (daysApart <= 2) {
                score += 8;
                explanation.append("Dates are within 2 days. ");
            } else if (daysApart <= 5) {
                score += 5;
                explanation.append("Dates are within 5 days. ");
            } else if (daysApart <= 7) {
                score += 2;
                explanation.append("Dates are within 7 days. ");
            }
        }

        return new ItemMatch(found, score, explanation.toString());
    }

    private boolean same(String first, String second) {
        return first != null
                && second != null
                && !first.isBlank()
                && !second.isBlank()
                && first.trim().equalsIgnoreCase(second.trim());
    }

    private int similarity(String first, String second) {

        if (first == null || second == null
                || first.isBlank() || second.isBlank()) {
            return 0;
        }

        Set<String> words1 = new HashSet<>(
                Arrays.asList(first.toLowerCase(Locale.ROOT).split("\\W+")));

        Set<String> words2 = new HashSet<>(
                Arrays.asList(second.toLowerCase(Locale.ROOT).split("\\W+")));

        words1.remove("");
        words2.remove("");

        Set<String> common = new HashSet<>(words1);
        common.retainAll(words2);

        Set<String> all = new HashSet<>(words1);
        all.addAll(words2);

        if (all.isEmpty()) {
            return 0;
        }

        return common.size() * 100 / all.size();
    }
}
