
package com.findora.findora.controller;

import com.findora.findora.model.Item;
import com.findora.findora.model.ItemMatch;
import com.findora.findora.model.Claim;
import com.findora.findora.model.Student;

import com.findora.findora.service.ItemService;
import com.findora.findora.service.ClaimService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

@Controller
public class SectionController {

    private final ItemService itemService;
    private final ClaimService claimService;

    public SectionController(ItemService itemService,
                             ClaimService claimService) {
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @GetMapping("/lost")
    public String lost(Model model) {
        model.addAttribute("heading", "Lost Items");
        model.addAttribute("items", itemService.getItemsByStatus("Lost"));
        return "item-list";
    }

    @GetMapping("/found")
    public String found(Model model) {
        model.addAttribute("heading", "Found Items");
        model.addAttribute("items", itemService.getItemsByStatus("Found"));
        return "item-list";
    }

    @GetMapping("/report/lost")
    public String reportLost(Model model) {
        model.addAttribute("item", new Item());
        model.addAttribute("status", "Lost");
        return "item-form";
    }

    @GetMapping("/report/found")
    public String reportFound(Model model) {
        model.addAttribute("item", new Item());
        model.addAttribute("status", "Found");
        return "item-form";
    }

    @PostMapping("/report/{status}")
    public String submitReport(
            @PathVariable String status,
            @ModelAttribute Item item,
            Authentication authentication) {

        if (!status.equalsIgnoreCase("lost")
                && !status.equalsIgnoreCase("found")) {
            return "redirect:/";
        }

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Student student)) {
            return "redirect:/login";
        }

        item.setStatus(
                status.substring(0, 1).toUpperCase()
                + status.substring(1).toLowerCase()
        );

        item.setReference(
                "FN-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase()
        );

        item.setOwner(student);

        itemService.saveItem(item);

        return status.equalsIgnoreCase("lost")
                ? "redirect:/lost"
                : "redirect:/found";
    }

    @GetMapping("/matches/{id}")
    public String matches(@PathVariable Long id, Model model) {

        Item lostItem = itemService.getItemById(id);

        if (lostItem == null
                || !"Lost".equalsIgnoreCase(lostItem.getStatus())) {
            return "redirect:/lost";
        }

        List<ItemMatch> matches = itemService.findMatches(lostItem);

        model.addAttribute("lostItem", lostItem);
        model.addAttribute("matches", matches);

        return "matches";
    }

    @GetMapping("/claim/{itemId}")
    public String claimForm(@PathVariable Long itemId, Model model) {

        Item item = itemService.getItemById(itemId);

        if (item == null || !"Found".equalsIgnoreCase(item.getStatus())) {
            return "redirect:/found";
        }

        model.addAttribute("item", item);
        model.addAttribute("claim", new Claim());

        return "claim-form";
    }

    @PostMapping("/claim/{itemId}")
    public String submitClaim(
            @PathVariable Long itemId,
            @ModelAttribute Claim claim) {

        Item item = itemService.getItemById(itemId);

        if (item == null || !"Found".equalsIgnoreCase(item.getStatus())) {
            return "redirect:/found";
        }

        claim.setItemId(itemId);
        claimService.saveClaim(claim);

        return "redirect:/claim-success";
    }

    @GetMapping("/claim-success")
    public String claimSuccess() {
        return "claim-success";
    }

    @GetMapping("/admin/claims")
    public String adminClaims(Model model) {
        model.addAttribute("claims", claimService.getAllClaims());
        return "admin-claims";
    }

    @PostMapping("/admin/claims/{id}/{decision}")
    public String reviewClaim(
            @PathVariable Long id,
            @PathVariable String decision) {

        if (decision.equalsIgnoreCase("approve")) {
            claimService.updateClaimStatus(id, "Approved");
        } else if (decision.equalsIgnoreCase("reject")) {
            claimService.updateClaimStatus(id, "Rejected");
        }

        return "redirect:/admin/claims";
    }

    @GetMapping("/about")
    public String about() {
        return "redirect:/#how-it-works";
    }
}
