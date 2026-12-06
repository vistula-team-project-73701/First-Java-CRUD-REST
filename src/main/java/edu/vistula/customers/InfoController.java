package edu.vistula.customers;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController
public class InfoController {
    private final String studentId;
    public InfoController(@Value("${app.student-id}") String studentId) { this.studentId=studentId; }
    @GetMapping("/api/info") public Map<String,String> info() {
        return Map.of("studentId",studentId,"applicationName","Customer Manager REST","version","1.0.0");
    }
}
