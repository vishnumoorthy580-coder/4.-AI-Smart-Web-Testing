
package reports;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class ReportGenerator {

    private final String reportPath =
            "src/main/reports/execution-report.csv";

    public void generateReport(String reportContent)
            throws IOException {

        File reportFile = new File(reportPath);
        File parentFolder = reportFile.getParentFile();

        if (parentFolder != null) {
            parentFolder.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(
                new FileWriter(reportFile,
                        StandardCharsets.UTF_8))) {

            writer.println(
                    "Test Case ID,Test Name,Result");

            writer.print(reportContent);
        }

        System.out.println(
                "CSV report saved to: "
                        + reportFile.getAbsolutePath());
    }
}
