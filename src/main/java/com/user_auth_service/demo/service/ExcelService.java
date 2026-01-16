package com.user_auth_service.demo.service;

import com.user_auth_service.demo.model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

@Service
public class ExcelService {

    public ByteArrayInputStream userToExcel(User user) {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("User");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Email");
            header.createCell(1).setCellValue("Name");

            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue(user.getEmail());
            row.createCell(1).setCellValue(user.getName());

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Failed to create Excel file");
        }
    }
}
