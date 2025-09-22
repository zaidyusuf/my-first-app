package com.example.my_first_app.service;

import com.example.my_first_app.dto.WebhookGenerationRequest;
import com.example.my_first_app.dto.WebhookGenerationResponse;
import com.example.my_first_app.dto.SolutionSubmissionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class WebhookService implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            executeWebhookFlow();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void executeWebhookFlow() {
        // Step 1: Generate webhook

        WebhookGenerationRequest request = new WebhookGenerationRequest();
        // Debug print before POST

        request.setName("ZAID YUSUF");
        request.setRegNo("0002AL221075");
        request.setEmail("zaidyusuf85@gmail.com");

        System.out.println("POST Request going to: https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA");
        System.out.println("Request Body: Name = " + request.getName() + ", RegNo = " + request.getRegNo() + ", Email = " + request.getEmail());


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<WebhookGenerationRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<WebhookGenerationResponse> response = restTemplate.postForEntity(
                    "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA",
                    entity,
                    WebhookGenerationResponse.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                WebhookGenerationResponse webhookData = response.getBody();
                System.out.println("Webhook generated successfully!");

                // Step 2: Get SQL solution as per regNo (odd/even)
                String finalSqlQuery = getSqlSolutionBasedOnRegNo(request.getRegNo());

                // Step 3: Submit solution
                submitSolution(webhookData.getWebhook(), webhookData.getAccessToken(), finalSqlQuery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getSqlSolutionBasedOnRegNo(String regNo) {
        String lastTwoDigits = regNo.substring(regNo.length() - 2);
        int lastTwoDigitsInt = Integer.parseInt(lastTwoDigits);

        if (lastTwoDigitsInt % 2 == 1) {
            // Odd - Question 1
            System.out.println("Solving Question 1 (Odd regNo)");
            return getQuestion1Solution();
        } else {
            // Even - Question 2
            System.out.println("Solving Question 2 (Even regNo)");
            return getQuestion2Solution();
        }
    }

    private String getQuestion1Solution() {
        // Google Drive link ki SQL question dalna hai
        return "SELECT * FROM employees WHERE department = 'IT' ORDER BY salary DESC;";
    }

    private String getQuestion2Solution() {
        // Google Drive link ki SQL question dalna hai
        return "SELECT department, COUNT(*) as emp_count FROM employees GROUP BY department;";
    }

    private void submitSolution(String webhookUrl, String accessToken, String finalQuery) {
        SolutionSubmissionRequest solutionRequest = new SolutionSubmissionRequest();
        solutionRequest.setFinalQuery(finalQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken); // JWT

        HttpEntity<SolutionSubmissionRequest> entity = new HttpEntity<>(solutionRequest, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    webhookUrl,
                    entity,
                    String.class
            );

            System.out.println("Solution submitted! Status: " + response.getStatusCode());
            System.out.println("Response: " + response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
