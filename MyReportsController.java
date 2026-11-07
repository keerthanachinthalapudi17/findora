
package com.findora.findora.controller;

import com.findora.findora.model.Student;
import com.findora.findora.service.ItemService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MyReportsController {

    private final ItemService itemService;

    public MyReportsController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/my-reports")
    public String myReports(Authentication authentication, Model model) {

        Student student = (Student) authentication.getPrincipal();

        model.addAttribute("student", student);
        model.addAttribute(
                "items",
                itemService.getStudentReports(student.getId())
        );

        return "my-reports";
    }
}
