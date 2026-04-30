package com.SpringBootTesting.Controller;

import com.SpringBootTesting.entity.User;
import com.SpringBootTesting.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService service;

    // ====================== LOGIN PAGE ======================
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ====================== LOGIN HANDLER ======================
    @PostMapping("/login")
    public String loginUser(@RequestParam String username,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {

        User user = service.login(username, password);

        if (user == null) {
            model.addAttribute("error", "Invalid Username or Password!");
            return "login";
        }

        session.setAttribute("loggedUser", user.getUsername());

        return "redirect:/add_testcase";
    }

    // ====================== TESTCASE PAGE (PROTECTED) ======================
    @GetMapping("/add_testcase")
    public String showTestcasePage(HttpSession session) {

        if (session.getAttribute("loggedUser") == null) {
            return "redirect:/login";  // user not logged in
        }

        return "add_testcase";  // allowed
    }

    // ====================== REGISTER PAGE ======================
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // ====================== REGISTER HANDLER ======================
    @PostMapping("/register")
    public String registerUser(User user, Model model) {

        User savedUser = service.register(user);

        if (savedUser == null) {
            model.addAttribute("error", "Username already exists or invalid data!");
            return "register";
        }

        model.addAttribute("success", "Registration Successful! Please login now.");
        return "login";
    }

    // ====================== LOGOUT ======================
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}