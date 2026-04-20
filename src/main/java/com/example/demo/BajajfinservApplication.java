package com.example.demo;

import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class BajajfinservApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(BajajfinservApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		RestTemplate restTemplate = new RestTemplate();

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		String requestBody = "{\"name\":\"John Doe\",\"regNo\":\"REG12347\",\"email\":\"john@example.com\"}";

		HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

		ResponseEntity<Map> generateResponse = restTemplate.postForEntity(
				"https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA",
				request,
				Map.class
		);

		Map<String, Object> responseBody = generateResponse.getBody();
		System.out.println("Generate Webhook Response: " + responseBody);

		String webhookUrl = (String) responseBody.get("webhook");
		String accessToken = (String) responseBody.get("accessToken");

		String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) != 1 ORDER BY p.AMOUNT DESC LIMIT 1";

		HttpHeaders submitHeaders = new HttpHeaders();
		submitHeaders.setContentType(MediaType.APPLICATION_JSON);
		submitHeaders.set("Authorization", accessToken);

		String submitBody = "{\"finalQuery\":\"" + finalQuery + "\"}";

		HttpEntity<String> submitRequest = new HttpEntity<>(submitBody, submitHeaders);

		ResponseEntity<String> submitResponse = restTemplate.postForEntity(
				webhookUrl,
				submitRequest,
				String.class
		);

		System.out.println("Submit Response: " + submitResponse.getStatusCode());
		System.out.println("Submit Body: " + submitResponse.getBody());
	}
}
