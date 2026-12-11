package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String query, Model model) {
        List<User> users = (query == null) ? userService.findAll() : userService.search(query);
        int activeCount = 0;
        for (User u : users) {
            if (u.isActive()) {
                activeCount++;
            }
        }
        model.addAttribute("users", users);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("pageTitle", "Users");
        return "users/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        model.addAttribute("user", user);
        return "users/details";            // template does not exist -> semantic error
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new User());
        return "users/form";
    }

    @PostMapping
    public String save(@ModelAttribute User user) {
        userService.save(user);
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("userId") Long userId) {   // {id} has no @PathVariable("id")
        userService.deleteById(userId);
        return "redirect:/users";
    }
}
