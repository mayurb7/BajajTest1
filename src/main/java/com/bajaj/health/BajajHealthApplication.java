package com.bajaj.health;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajHealthApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajHealthApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper objectMapper = new ObjectMapper();

        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Mayur Bharambe");
        requestBody.put("regNo", "22BCE10778");
        requestBody.put("email", "mayurbharambe2004@gmail.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        System.out.println("Step 1: Sending request to generate webhook...");
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(generateWebhookUrl, requestEntity, String.class);
            String responseBody = response.getBody();
            System.out.println("Response received: " + responseBody);

            JsonNode rootNode = objectMapper.readTree(responseBody);
            String webhookUrl = rootNode.path("webhook").asText();
            String accessToken = rootNode.path("accessToken").asText();

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);
            
            String sqlSolution = 
            "SELECT " +
            "d.DEPARTMENT_NAME, " +
            "AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())) AS AVERAGE_AGE, " +
            "SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST " +
            "FROM DEPARTMENT d " +
            "JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT " +
            "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
            "WHERE p.AMOUNT > 70000 " +
            "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
            "ORDER BY d.DEPARTMENT_ID DESC";

            System.out.println("SQL Solution defined: " + sqlSolution);


            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.set("Authorization", accessToken); 
            Map<String, String> submitBody = new HashMap<>();
            submitBody.put("finalQuery", sqlSolution);

            HttpEntity<Map<String, String>> submitEntity = new HttpEntity<>(submitBody, submitHeaders);

            System.out.println("Step 4: Submitting solution to " + webhookUrl + "...");
            ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, submitEntity, String.class);

            System.out.println("Submission Response Code: " + submitResponse.getStatusCode());
            System.out.println("Submission Response Body: " + submitResponse.getBody());

        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
