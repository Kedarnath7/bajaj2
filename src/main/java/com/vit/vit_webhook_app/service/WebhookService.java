package com.vit.vit_webhook_app.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeWebhookFlow() {
        try {
            // Step 1: Generate webhook
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            
            // Create request body - REPLACE WITH YOUR ACTUAL DETAILS
            JSONObject requestBody = new JSONObject();
            requestBody.put("name", "Pinjala Kedarnath");
            requestBody.put("regNo", "22BCE20529"); // e.g., "REG12345"
            requestBody.put("email", "kedarnathpinjala@gmail.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            
            // Send POST request
            ResponseEntity<String> response = restTemplate.exchange(
                generateUrl, HttpMethod.POST, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject responseJson = new JSONObject(response.getBody());
                String webhookUrl = responseJson.getString("webhook");
                String accessToken = responseJson.getString("accessToken");
                
                // Directly use Question 1 SQL query (since regNo is odd)
                String finalQuery = getQuestion1SqlQuery();
                
                // Submit solution
                submitSolution(webhookUrl, accessToken, finalQuery);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getQuestion1SqlQuery() {
        return "SELECT " +
               "    p.AMOUNT AS SALARY, " +
               "    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
               "    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
               "    d.DEPARTMENT_NAME " +
               "FROM " +
               "    PAYMENTS p " +
               "JOIN " +
               "    EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
               "JOIN " +
               "    DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
               "WHERE " +
               "    DAY(p.PAYMENT_TIME) != 1 " +
               "ORDER BY " +
               "    p.AMOUNT DESC " +
               "LIMIT 1";
    }

    private void submitSolution(String webhookUrl, String accessToken, String finalQuery) {
        try {
            // Create request body
            JSONObject requestBody = new JSONObject();
            requestBody.put("finalQuery", finalQuery);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            
            // Send POST request
            ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl, HttpMethod.POST, entity, String.class);
            
            System.out.println("Submission Response: " + response.getBody());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}