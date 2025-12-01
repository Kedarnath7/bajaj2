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

            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            
            JSONObject requestBody = new JSONObject();
            requestBody.put("name", "Pinjala Kedarnath");
            requestBody.put("regNo", "22BCE20529");
            requestBody.put("email", "kedarnathpinjala@gmail.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                generateUrl, HttpMethod.POST, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject responseJson = new JSONObject(response.getBody());
                String webhookUrl = responseJson.getString("webhook");
                String accessToken = responseJson.getString("accessToken");
                
                String finalQuery = getQuestion1SqlQuery();
                submitSolution(webhookUrl, accessToken, finalQuery);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getQuestion1SqlQuery() {
    return "SELECT " +
           "t.DEPARTMENT_NAME, " +
           "t.SALARY, " +
           "t.EMPLOYEE_NAME AS NAME, " +
           "t.AGE " +
           "FROM ( " +
           "    SELECT d.DEPARTMENT_NAME, " +
           "           SUM(p.AMOUNT) AS SALARY, " +
           "           CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
           "           TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
           "           e.EMP_ID, " +
           "           d.DEPARTMENT_ID " +
           "    FROM PAYMENTS p " +
           "    JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
           "    JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
           "    WHERE DAY(p.PAYMENT_TIME) != 1 " +
           "    GROUP BY d.DEPARTMENT_NAME, e.EMP_ID, d.DEPARTMENT_ID " +
           ") t " +
           "JOIN ( " +
           "    SELECT emp_total.DEPARTMENT_ID, " +
           "           MAX(emp_total.SALARY) AS MAX_SALARY " +
           "    FROM ( " +
           "        SELECT e.EMP_ID, d.DEPARTMENT_ID, SUM(p.AMOUNT) AS SALARY " +
           "        FROM PAYMENTS p " +
           "        JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
           "        JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
           "        WHERE DAY(p.PAYMENT_TIME) != 1 " +
           "        GROUP BY d.DEPARTMENT_ID, e.EMP_ID " +
           "    ) emp_total " +
           "    GROUP BY emp_total.DEPARTMENT_ID " +
           ") m ON t.DEPARTMENT_ID = m.DEPARTMENT_ID AND t.SALARY = m.MAX_SALARY " +
           "ORDER BY t.DEPARTMENT_NAME;";
    }


    private void submitSolution(String webhookUrl, String accessToken, String finalQuery) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("finalQuery", finalQuery);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl, HttpMethod.POST, entity, String.class);
            
            System.out.println("Submission Response: " + response.getBody());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}