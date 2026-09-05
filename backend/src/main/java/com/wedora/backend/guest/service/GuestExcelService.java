package com.wedora.backend.guest.service;

import com.wedora.backend.guest.dto.GuestImportDTO;
import com.wedora.backend.guest.entity.Guest;
import com.wedora.backend.guest.entity.GuestSide;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class GuestExcelService {
    private static final String[] HEADERS = {"Họ và Tên (*)", "Số điện thoại", "Phía (Nhà trai/Nhà gái/Chung)", "Nhóm", "Đã gửi thiệp (x)", "Ghi chú"};

    public byte[] generateTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Danh sách khách mời");
            Row headerRow = sheet.createRow(0);

            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 6000);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportGuests(List<Guest> guests) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Khách mời");
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                headerRow.createCell(i).setCellValue(HEADERS[i]);
            }

            int rowIdx = 1;
            for (Guest guest : guests) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(guest.getFullName());
                row.createCell(1).setCellValue(guest.getPhone() != null ? guest.getPhone() : "");
                row.createCell(2).setCellValue(guest.getSide().name());
                row.createCell(3).setCellValue(guest.getGroup() != null ? guest.getGroup().getName() : "");
                row.createCell(4).setCellValue(guest.isInvitationSent() ? "x" : "");
                row.createCell(5).setCellValue(guest.getNote() != null ? guest.getNote() : "");
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public List<GuestImportDTO> parseExcelFile(MultipartFile file) throws IOException {
        List<GuestImportDTO> guests = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                Cell nameCell = row.getCell(0);
                if (nameCell == null || nameCell.getStringCellValue().isBlank())
                    continue;

                String fullName = nameCell.getStringCellValue().trim();
                String phone = row.getCell(1) != null ? row.getCell(1).getStringCellValue().trim() : null;

                GuestSide side = GuestSide.COMMON;
                if (row.getCell(2) != null) {
                    String sideStr = row.getCell(2).getStringCellValue().trim();
                    if (sideStr.equalsIgnoreCase("Nhà trai")) side = GuestSide.GROOM;
                    else if (sideStr.equalsIgnoreCase("Nhà gái")) side = GuestSide.BRIDE;
                }

                String groupName = row.getCell(3) != null ? row.getCell(3).getStringCellValue().trim() : null;

                boolean isInvitationSent = false;
                if (row.getCell(4) != null) {
                    String sentStr = formatter.formatCellValue(row.getCell(4)).trim().toLowerCase();
                    isInvitationSent = sentStr.equals("x") || sentStr.equals("v") || sentStr.equals("1") || sentStr.equals("có") || sentStr.equals("yes");
                }

                String note = row.getCell(5) != null ? row.getCell(5).getStringCellValue().trim() : null;

                guests.add(new GuestImportDTO(fullName, phone, side, groupName, isInvitationSent, note));
            }
        }
        return guests;
    }
}