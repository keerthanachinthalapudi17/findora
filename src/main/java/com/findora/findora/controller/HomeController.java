
package com.findora.findora.controller;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.findora.findora.model.Item;
import com.findora.findora.model.ItemCard;
import com.findora.findora.service.ItemService;

@Controller
public class HomeController {

    private final ItemService itemService;

    public HomeController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/")
    public String home(Model model) {

        List<Item> databaseItems = itemService.getAllItems();

        List<ItemCard> items = databaseItems.stream()
                .map(item -> new ItemCard(
                        item.getReference(),
                        item.getTitle(),
                        item.getCategory(),
                        item.getLocation(),
                        item.getCreatedAt() == null
                                ? "Recently"
                                : item.getCreatedAt().format(
                                        DateTimeFormatter.ofPattern("dd MMM, HH:mm")),
                        item.getStatus()
                ))
                .toList();

        model.addAttribute("active", "home");
        model.addAttribute("items", items);
        model.addAttribute("lostCount",
                items.stream().filter(i -> "Lost".equals(i.status())).count());
        model.addAttribute("foundCount",
                items.stream().filter(i -> "Found".equals(i.status())).count());

        return "index";
    }
}
