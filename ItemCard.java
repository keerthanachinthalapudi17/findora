package com.findora.findora.model;

/**
 * A short summary of one reported item, used to draw a card on the homepage.
 * This is display data only. It is not a database table.
 */
public record ItemCard(
		String reference,
		String title,
		String category,
		String location,
		String reportedWhen,
		String status
) {
}
