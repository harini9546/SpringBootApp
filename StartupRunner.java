package com.bajaj;

import com.bajaj.model.GenerateWebhookRequest;
import com.bajaj.model.GenerateWebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        RestTemplate restTemplate = new RestTemplate();

        System.out.println("=== Sending webhook generation request ===");

        // Build request body
        GenerateWebhookRequest request = new GenerateWebhookRequest(
                "John Doe",
                "REG12347",
                "john@example.com"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(request, headers);

        // Call API
        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.postForEntity(
                        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA",
                        entity,
                        GenerateWebhookResponse.class
                );

        GenerateWebhookResponse data = response.getBody();

        assert data != null;
        String webhookUrl = data.getWebhook();
        String accessToken = data.getAccessToken();

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("JWT Token  : " + accessToken);

        // --------------------------------------------------------------------
        // SELECT SQL BASED ON YOUR regNo
        // Replace "SQL_QUERY" below with your actual SQL answer
        // --------------------------------------------------------------------

        // Example (dummy) SQL – Replace with your correct SQL
        String finalSqlQuery = "SELECT * FROM employees;";
        String finalSqlQuery = "SELECT 
    d.DEPARTMENT_NAME,
    
    -- Average Age of employees earning > 70000
    ROUND(AVG(
        TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())
    ), 2) AS AVERAGE_AGE,
    
    -- Concatenated employee names (max 10)
    GROUP_CONCAT(
        CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME)
        ORDER BY e.FIRST_NAME, e.LAST_NAME
        SEPARATOR ', '
    ) AS EMPLOYEE_LIST

FROM DEPARTMENT d
JOIN EMPLOYEE e 
    ON d.DEPARTMENT_ID = e.DEPARTMENT
JOIN PAYMENTS p 
    ON e.EMP_ID = p.EMP_ID

WHERE p.AMOUNT > 70000

GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME

ORDER BY d.DEPARTMENT_ID DESC; ";




        // Prepare submission body
        String submitBody = "{ \"finalQuery\": \"" + finalSqlQuery.replace("\"", "\\\"") + "\" }";

        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.set("Authorization", accessToken);

        HttpEntity<String> submitEntity = new HttpEntity<>(submitBody, submitHeaders);

        System.out.println("=== Sending SQL answer to webhook ===");

        ResponseEntity<String> submitResponse =
                restTemplate.postForEntity(
                        webhookUrl,
                        submitEntity,
                        String.class
                );

        System.out.println("Server Response: " + submitResponse.getBody());
    }
}
