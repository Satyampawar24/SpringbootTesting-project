package com.SpringBootTesting.Controller;

import com.SpringBootTesting.entity.TestCase;
import com.SpringBootTesting.service.TestCaseService;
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
@RequestMapping("/testcase")
public class TestCaseController {

    @Autowired
    private TestCaseService service;

    // ✅ Session check
    private boolean isNotLogged(HttpSession session) {
        return session.getAttribute("loggedUser") == null;
    }

    // ================= ADD PAGE =================
    @GetMapping("/add")
    public String addPage(HttpSession session, Model model) {

        if (isNotLogged(session)) return "redirect:/login";

        model.addAttribute("testcase", new TestCase());
        return "add_testcase";
    }

    // ================= SAVE =================
    @PostMapping("/add")
    public String save(@ModelAttribute TestCase testCase, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        service.save(testCase);
        return "redirect:/testcase/list";
    }
    // ✅ VIEW TEST CASE
    @GetMapping("/view/{id}")
    public String viewTestCase(@PathVariable Long id, Model model) {
        TestCase tc = service.getById(id);
        model.addAttribute("testcase", tc);
        return "show_testcase";
    }
    // ================= LIST =================
    @GetMapping("/list")
    public String list(Model model, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        model.addAttribute("testcases", service.getAll());
        return "testcase_list";
    }

    // ================= EDIT =================
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        TestCase tc = service.getById(id);
        model.addAttribute("testcase", tc);

        return "edit_testcase";
    }

    // ================= UPDATE =================
    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute TestCase testCase,
                         HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        service.update(id, testCase);
        return "redirect:/testcase/list";
    }

    // ================= DELETE =================
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        service.delete(id);
        return "redirect:/testcase/list";
    }

    // ================= DOWNLOAD EXCEL =================
    @GetMapping("/download-excel")
    public void downloadExcel(HttpServletResponse response,
                              HttpSession session) throws IOException {

        if (isNotLogged(session)) {
            response.sendRedirect("/login");
            return;
        }

        List<TestCase> list = service.getAll();

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("TestCases");

        // ✅ Updated Headers
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Test Case ID");
        header.createCell(2).setCellValue("Feature");
        header.createCell(3).setCellValue("Scenario");
        header.createCell(4).setCellValue("Preconditions");
        header.createCell(5).setCellValue("Steps");
        header.createCell(6).setCellValue("Test Data");
        header.createCell(7).setCellValue("Expected Result");
        header.createCell(8).setCellValue("Actual Result");
        header.createCell(9).setCellValue("Status");

        int rowIdx = 1;

        for (TestCase tc : list) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(tc.getId());
            row.createCell(1).setCellValue(tc.getTestCaseId());
            row.createCell(2).setCellValue(tc.getFeature());
            row.createCell(3).setCellValue(tc.getTestScenario());
            row.createCell(4).setCellValue(tc.getPreconditions());
            row.createCell(5).setCellValue(tc.getTestSteps());
            row.createCell(6).setCellValue(tc.getTestData());
            row.createCell(7).setCellValue(tc.getExpectedResult());
            row.createCell(8).setCellValue(tc.getActualResult());

            // Null-safe status
            row.createCell(9).setCellValue(
                    tc.getStatus() != null ? tc.getStatus().name() : "NOT_EXECUTED"
            );
        }

        for (int i = 0; i <= 9; i++) {
            sheet.autoSizeColumn(i);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=testcases.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // ================= DETAILS =================
    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable Long id,
                              Model model,
                              HttpSession session) {

        if (isNotLogged(session)) return "redirect:/login";

        TestCase testcase = service.getById(id);
        model.addAttribute("testcase", testcase);

        return "show_testcase";
    }
}