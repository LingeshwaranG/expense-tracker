package com.expensetracker.controller;

import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private UserService userService;

    // ---------------------- MENU ----------------------
    @GetMapping("/menu")
    public String showMenuPage() {
        return "menu";
    }

    // ---------------------- HOME PAGE ----------------------
    @GetMapping("/")
    public String viewHomePage(Model model) {

        User current = userService.getLoggedUser();

        if (current.getRole().equals("ADMIN")) {
            model.addAttribute("listExpenses", expenseService.getAllExpenses());
        } else {
            model.addAttribute("listExpenses",
                    expenseService.getExpensesByUserId(current.getId()));
        }

        return "index";
    }

    // ---------------------- ADD EXPENSE FORM ----------------------
    @GetMapping("/showNewExpenseForm")
    public String showNewExpenseForm(Model model) {
        model.addAttribute("expense", new Expense());
        return "new_expense";
    }

    // ---------------------- SAVE EXPENSE ----------------------
    @PostMapping("/saveExpense")
    public String saveExpense(@ModelAttribute("expense") Expense expense) {

        User current = userService.getLoggedUser();
        expense.setUser(current);

        expenseService.saveExpense(expense);
        return "redirect:/";
    }

    // ---------------------- UPDATE EXPENSE ----------------------
    @GetMapping("/showFormForUpdate/{id}")
    public String showFormForUpdate(@PathVariable("id") long id, Model model) {

        User current = userService.getLoggedUser();
        Expense exp = expenseService.getExpenseById(id);

        if (exp == null) return "redirect:/?error=notFound";

        if (!current.getRole().equals("ADMIN") &&
                !exp.getUser().getId().equals(current.getId())) {
            return "redirect:/?error=noAccess";
        }

        model.addAttribute("expense", exp);
        return "update_expense";
    }

    // ---------------------- DELETE EXPENSE ----------------------
    @GetMapping("/deleteExpense/{id}")
    public String deleteExpense(@PathVariable("id") long id) {

        User current = userService.getLoggedUser();
        Expense exp = expenseService.getExpenseById(id);

        if (exp == null) return "redirect:/?error=notFound";

        if (!current.getRole().equals("ADMIN") &&
                !exp.getUser().getId().equals(current.getId())) {
            return "redirect:/?error=noAccess";
        }

        expenseService.deleteExpenseById(id);
        return "redirect:/";
    }

    // ==================================================================
    // 🔥  REGISTER PAGE — (Login page “Create New User” button hits this)
    // ==================================================================
    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("user", new User());
        return "register"; // you must create register.html
    }

    // ==================================================================
    // 🔥  REGISTER NEW USER (POST)
    // ==================================================================
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user,
                               RedirectAttributes redirectAttributes) {

        userService.save(user);
        redirectAttributes.addFlashAttribute("message", "User Registered Successfully!");

        return "redirect:/login";
    }

    // ==================================================================
    // OLD SETTINGS ENDPOINT (optional)
    // ==================================================================
    @GetMapping("/settings")
    public String showSettings(Model model) {
        model.addAttribute("user", new User());
        return "settings";
    }

    @PostMapping("/createUser")
    public String createUser(@ModelAttribute User user,
                             RedirectAttributes redirectAttributes) {

        userService.save(user);
        redirectAttributes.addFlashAttribute("message", "User Created Successfully!");

        return "redirect:/menu";
    }
}
