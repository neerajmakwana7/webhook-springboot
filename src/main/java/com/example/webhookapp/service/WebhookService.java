package com.example.webhookapp.service;

import com.example.webhookapp.model.GenerateWebhookResponse;
import com.example.webhookapp.model.SubmitSolutionRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {
        try {
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            String requestBody = "{\n" +
                    "  \"name\": \"John Doe\",\n" +
                    "  \"regNo\": \"REG12347\",\n" +
                    "  \"email\": \"john@example.com\"\n" +
                    "}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<GenerateWebhookResponse> response =
                    restTemplate.postForEntity(generateUrl, entity, GenerateWebhookResponse.class);

            if (response.getBody() == null) {
                System.out.println("No response from generateWebhook API");
                return;
            }

            String webhookUrl = response.getBody().getWebhook();
            String accessToken = response.getBody().getAccessToken();
            String regNo = "REG12347";

            String finalQuery = solveSqlProblem(regNo);

            SubmitSolutionRequest submitRequest = new SubmitSolutionRequest(finalQuery);

            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.setBearerAuth(accessToken);

            HttpEntity<SubmitSolutionRequest> submitEntity = new HttpEntity<>(submitRequest, submitHeaders);

            ResponseEntity<String> submitResponse =
                    restTemplate.postForEntity(webhookUrl, submitEntity, String.class);

            System.out.println("✅ Submission response: " + submitResponse.getBody());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String solveSqlProblem(String regNo) {
        String digitsOnly = regNo.replaceAll("\\D", "");
        String lastTwoDigitsStr = digitsOnly.length() >= 2
                ? digitsOnly.substring(digitsOnly.length() - 2)
                : digitsOnly;
        int lastTwoDigits = Integer.parseInt(lastTwoDigitsStr);
        if (lastTwoDigits % 2 == 1) {
            return "SELECT * FROM employees WHERE salary > 50000;";
        } else {
            return "SELECT department, COUNT(*) FROM employees GROUP BY department;";
        }
    }
}
