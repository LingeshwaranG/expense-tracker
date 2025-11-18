package com.expensetracker.controller;

import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
public class SummaryController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private UserService userService;


    @GetMapping("/summary")
    public String showSummaryPage() {
        return "summary";
    }


    @GetMapping("/viewSummary")
    public String viewSummary(
            @RequestParam("startDate") String startDateStr,
            @RequestParam("endDate") String endDateStr,
            @RequestParam("category") String category,
            Model model) {

        User user = userService.getLoggedUser();
        if (user == null) return "redirect:/login";

        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);

        List<Expense> filtered;

        // ADMIN → Show all users' data
        if (user.getRole().equals("ADMIN")) {
            filtered = expenseService.getExpensesByFilter(startDate, endDate, category);
        }
        // USER → Show only own data
        else {
            filtered = expenseService.getExpensesByUserAndFilter(
                    user.getId(),
                    startDate,
                    endDate,
                    category
            );
        }

        model.addAttribute("filteredExpenses", filtered);
        model.addAttribute("startDate", startDateStr);
        model.addAttribute("endDate", endDateStr);
        model.addAttribute("category", category);

        return "summary";
    }


    @GetMapping("/exportExcel")
    @ResponseBody
    public void exportToExcel(
            @RequestParam("startDate") String startDateStr,
            @RequestParam("endDate") String endDateStr,
            @RequestParam("category") String category,
            HttpServletResponse response) throws IOException {

        User user = userService.getLoggedUser();
        if (user == null) return;

        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);

        List<Expense> expenses;

        // ADMIN → All users export
        if (user.getRole().equals("ADMIN")) {
            expenses = expenseService.getExpensesByFilter(startDate, endDate, category);
        }
        // USER → Only own export
        else {
            expenses = expenseService.getExpensesByUserAndFilter(
                    user.getId(),
                    startDate,
                    endDate,
                    category
            );
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=expense_summary.xlsx");

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Expense Summary");

        String[] columns = {"ID", "Title", "Category", "Amount", "Date"};
        Row header = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            header.createCell(i).setCellValue(columns[i]);
        }

        int rowNum = 1;
        for (Expense e : expenses) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(e.getId());
            row.createCell(1).setCellValue(e.getTitle());
            row.createCell(2).setCellValue(e.getCategory());
            row.createCell(3).setCellValue(e.getAmount());
            row.createCell(4).setCellValue(e.getDate().toString());
        }

        for (int i = 0; i < columns.length; i++) sheet.autoSizeColumn(i);

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
