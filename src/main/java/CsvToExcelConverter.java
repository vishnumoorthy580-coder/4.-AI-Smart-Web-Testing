
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class CsvToExcelConverter {

    public static void main(String[] args) throws IOException {

        String csvPath = "src/main/reports/execution-report.csv";
        String excelPath = "src/main/reports/AI_Smart_Web_Testing_Report.xlsx";

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream output = new FileOutputStream(excelPath)) {

            Sheet sheet = workbook.createSheet("Test Report");

            try (java.io.BufferedReader reader =
                    new java.io.BufferedReader(
                    new java.io.FileReader(csvPath))) {

                String line;
                int rowNumber = 0;

                while ((line = reader.readLine()) != null) {
                    Row row = sheet.createRow(rowNumber++);
                    String[] values = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                    for (int i = 0; i < values.length; i++) {
                        String value = values[i].trim();

                        if (value.startsWith("\"") && value.endsWith("\"")
                                && value.length() >= 2) {
                            value = value.substring(1, value.length() - 1)
                                    .replace("\"\"", "\"");
                        }

                        row.createCell(i).setCellValue(value);
                    }
                }
            }

            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(output);
        }

        System.out.println("Excel report created successfully!");
        System.out.println(
                "src/main/reports/AI_Smart_Web_Testing_Report.xlsx");
    }
}
