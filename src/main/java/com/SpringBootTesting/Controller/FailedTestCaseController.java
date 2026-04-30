package com.SpringBootTesting.Controller;

import com.SpringBootTesting.entity.FailedTestCase;
import com.SpringBootTesting.service.FailedTestCaseService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/failed-tests")
public class FailedTestCaseController {

    @Autowired
    private FailedTestCaseService service;

    // ✅ Session check
    private boolean isNotLogged(HttpSession session) {
        return session.getAttribute("loggedUser") == null;
    }

    @GetMapping({"", "/"})
    public String root(HttpSession session) {
        if (isNotLogged(session)) return "redirect:/login";
        return "redirect:/failed-tests/list";
    }

    // ================= ADD PAGE =================
    @GetMapping("/add")
    public String addPage(HttpSession session, Model model) {

        if (isNotLogged(session)) return "redirect:/login";

        model.addAttribute("failedTest", new FailedTestCase());
        return "add-failed-test";
    }

    // ================= SAVE =================
    @PostMapping("/add")
    public String save(@ModelAttribute FailedTestCase failedTest,
                       HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        service.save(failedTest);
        return "redirect:/failed-tests/list";
    }

    // ================= LIST =================
    @GetMapping("/list")
    public String list(Model model, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        model.addAttribute("failedTests", service.getAll());
        return "failed-test-list";
    }

    // ================= VIEW =================
    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        FailedTestCase tc = service.getById(id);
        if (tc == null) return "redirect:/failed-tests/list";
        model.addAttribute("failedTest", tc);
        return "show-failed-test";
    }

    // ================= EDIT PAGE =================
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        FailedTestCase tc = service.getById(id);
        if (tc == null) return "redirect:/failed-tests/list";

        model.addAttribute("failedTest", tc);
        return "edit-failed-test-case";
    }

    // ================= UPDATE - FIX: Changed from /update/{id} to /{id}/update =================
    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("failedTest") FailedTestCase failedTest,
                         HttpSession session) {

        System.out.println("ID: " + id);
        System.out.println("TestCaseID: " + failedTest.getTestCaseId());

        if (isNotLogged(session)) return "redirect:/login";

        FailedTestCase updated = service.update(id, failedTest);
        if (updated == null) return "redirect:/failed-tests/list";

        return "redirect:/failed-tests/view/" + id;
    }

    // ================= DELETE =================
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        service.delete(id);
        return "redirect:/failed-tests/list";
    }

    // ================= DOWNLOAD EXCEL =================
    @GetMapping("/download-excel")
    public void downloadExcel(HttpServletResponse response,
                              HttpSession session) throws IOException {

        if (isNotLogged(session)) {
            response.sendRedirect("/login");
            return;
        }

        List<FailedTestCase> list = service.getAll();

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("FailedTestCases");

        // ✅ Headers
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Test Case ID");
        header.createCell(2).setCellValue("Feature");
        header.createCell(3).setCellValue("Scenario");
        header.createCell(4).setCellValue("Steps");
        header.createCell(5).setCellValue("Expected Result");
        header.createCell(6).setCellValue("Actual Result");
        header.createCell(7).setCellValue("Failure Reason");
        header.createCell(8).setCellValue("Status");

        int rowIdx = 1;

        for (FailedTestCase tc : list) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(tc.getId());
            row.createCell(1).setCellValue(tc.getTestCaseId());
            row.createCell(2).setCellValue(tc.getFeature());
            row.createCell(3).setCellValue(tc.getTestScenario());
            row.createCell(4).setCellValue(tc.getTestSteps());
            row.createCell(5).setCellValue(tc.getExpectedResult());
            row.createCell(6).setCellValue(tc.getActualResult());
            row.createCell(7).setCellValue(tc.getFailureReason());
            row.createCell(8).setCellValue(
                    tc.getStatus() != null ? tc.getStatus() : "OPEN"
            );
        }

        for (int i = 0; i <= 8; i++) {
            sheet.autoSizeColumn(i);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=failed_testcases.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }


}