package com.example.demo.service;

import com.example.demo.dto.FinalQueryRequest;
import com.example.demo.dto.GenerateWebhookRequest;
import com.example.demo.dto.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class BajajQualifierService {

    private static final Logger log = LoggerFactory.getLogger(BajajQualifierService.class);

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    // ⬇️ Put your FINAL SQL (Question 2) here as one string
    private static final String FINAL_QUERY_Q2 =
            "WITH emp_data AS ( " +
                    "SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, " +
                    "TIMESTAMPDIFF(YEAR, e.DOB, MAX(p.PAYMENT_TIME)) AS AGE " +
                    "FROM DEPARTMENT d " +
                    "JOIN EMPLOYEE e ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                    "JOIN PAYMENTS p ON p.EMP_ID = e.EMP_ID " +
                    "WHERE p.AMOUNT > 70000 " +
                    "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME, e.EMP_ID, e.FIRST_NAME, e.LAST_NAME " +
                    "), ranked AS ( " +
                    "SELECT DEPARTMENT_ID, DEPARTMENT_NAME, EMP_ID, FIRST_NAME, LAST_NAME, AGE, " +
                    "ROW_NUMBER() OVER (PARTITION BY DEPARTMENT_ID ORDER BY EMP_ID) AS rn " +
                    "FROM emp_data " +
                    ") " +
                    "SELECT DEPARTMENT_NAME, ROUND(AVG(AGE), 2) AS AVERAGE_AGE, " +
                    "GROUP_CONCAT(CONCAT(FIRST_NAME, ' ', LAST_NAME) ORDER BY rn SEPARATOR ', ') AS EMPLOYEE_LIST " +
                    "FROM ranked " +
                    "WHERE rn <= 10 " +
                    "GROUP BY DEPARTMENT_ID, DEPARTMENT_NAME " +
                    "ORDER BY DEPARTMENT_ID DESC;";

    private final RestTemplate restTemplate;

    public BajajQualifierService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /** Called from CommandLineRunner on app startup */
    public void execute() {

        // 1. Call generateWebhook
        GenerateWebhookResponse resp = callGenerateWebhook();

        if (resp == null || resp.getWebhook() == null || resp.getAccessToken() == null) {
            log.error("generateWebhook failed or missing fields, aborting.");
            return;
        }

        // 2. Send final SQL query to returned webhook URL
        sendFinalQuery(resp.getWebhook(), resp.getAccessToken(), FINAL_QUERY_Q2);
    }

    private GenerateWebhookResponse callGenerateWebhook() {
        try {
            GenerateWebhookRequest body =
                    new GenerateWebhookRequest(
                            "Vishal P",
                            "22BDS0184",
                            "vishal.p2022a@vitstudent.ac.in"
                    );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(body, headers);

            ResponseEntity<GenerateWebhookResponse> response =
                    restTemplate.postForEntity(
                            GENERATE_WEBHOOK_URL,
                            entity,
                            GenerateWebhookResponse.class
                    );

            log.info("generateWebhook status: {}", response.getStatusCode());
            return response.getBody();

        } catch (Exception ex) {
            log.error("Error calling generateWebhook", ex);
            return null;
        }
    }

    private void sendFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        try {
            FinalQueryRequest body = new FinalQueryRequest(finalQuery);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Spec says: "Use JWT in Authorization header"
            // First try plain token:
            headers.set("Authorization", accessToken);
            // If they require Bearer format you can change to:
            // headers.setBearerAuth(accessToken);

            HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            log.info("Webhook status: {}", response.getStatusCode());
            log.info("Webhook response body: {}", response.getBody());

        } catch (Exception ex) {
            log.error("Error sending final query to webhook", ex);
        }
    }
}
