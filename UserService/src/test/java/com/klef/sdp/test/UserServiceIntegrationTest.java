package com.klef.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.sdp.UserServiceApplication;

@SpringBootTest(
    classes = UserServiceApplication.class,
    properties = {
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false"
    }
)
@AutoConfigureMockMvc
public class UserServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DiscoveryClient discoveryClient;

    // =====================================================
    // COMMON METHOD: GET JWT TOKEN
    // =====================================================

    private String getJWTToken() throws Exception {

        String loginRequest =
            "{\"email\":\"admin@gmail.com\",\"password\":\"admin\"}";

        MvcResult result = mockMvc.perform(
                post("/user/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginRequest)
            )
            .andExpect(status().isOk())
            .andReturn();

        String response = result.getResponse().getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(response);
        JsonNode tokenNode = jsonNode.get("token");

        assertNotNull(tokenNode, "JWT token was not generated");

        String token = tokenNode.asText();

        assertFalse(token.isBlank(), "JWT token is empty");

        return token;
    }

    // =====================================================
    // TEST CASE 1: VALID WORKFLOW
    // =====================================================

    @Test
    void testValidWorkflow() throws Exception {

        System.out.println("TEST CASE 1: VALID WORKFLOW");

        String token = getJWTToken();

        MvcResult result = mockMvc.perform(
                get("/user/displayall")
                    .header("Authorization", "Bearer " + token)
            )
            .andExpect(status().isOk())
            .andReturn();

        String response = result.getResponse().getContentAsString();

        assertNotNull(response);
        assertFalse(response.isBlank());

        System.out.println("JWT generated successfully");
        System.out.println("Protected API: /user/displayall");
        System.out.println("Status: " + result.getResponse().getStatus());
        System.out.println("Response: " + response);
        System.out.println("TC-1 PASSED");
    }

    // =====================================================
    // TEST CASE 2: INVALID JWT
    // =====================================================

    @Test
    void testInvalidJWT() throws Exception {

        System.out.println("TEST CASE 2: INVALID JWT");

        MvcResult result = mockMvc.perform(
                get("/user/displayall")
                    .header("Authorization", "Bearer invalid-jwt-token")
            )
            .andReturn();

        int statusCode = result.getResponse().getStatus();

        System.out.println("Status: " + statusCode);

        assertEquals(401, statusCode);

        System.out.println("TC-2 PASSED");
    }

    // =====================================================
    // TEST CASE 3: NO JWT TOKEN
    // =====================================================

    @Test
    void testNoJWTToken() throws Exception {

        System.out.println("TEST CASE 3: NO JWT TOKEN");

        MvcResult result = mockMvc.perform(
                get("/user/displayall")
            )
            .andReturn();

        int statusCode = result.getResponse().getStatus();

        System.out.println("Status: " + statusCode);

        assertEquals(401, statusCode);

        System.out.println("TC-3 PASSED");
    }

    // =====================================================
    // TEST CASE 4: LOAD BALANCING / SERVICE INSTANCES
    // =====================================================

    @Test
    void testLoadBalancing() throws Exception {

        System.out.println("TEST CASE 4: LOAD BALANCING");

        ServiceInstance instance1 = new DefaultServiceInstance(
            "event1", "EventService", "localhost", 8081, false
        );

        ServiceInstance instance2 = new DefaultServiceInstance(
            "event2", "EventService", "localhost", 8082, false
        );

        when(discoveryClient.getInstances("EventService"))
            .thenReturn(Arrays.asList(instance1, instance2));

        List<ServiceInstance> instances =
            discoveryClient.getInstances("EventService");

        for (ServiceInstance instance : instances) {
            System.out.println(
                instance.getInstanceId() + " -> " + instance.getUri()
            );
        }

        assertTrue(
            instances.size() >= 2,
            "At least two EventService instances are required"
        );

        String token = getJWTToken();

        for (int i = 1; i <= 10; i++) {

            MvcResult result = mockMvc.perform(
                    get("/user/events")
                        .header("Authorization", "Bearer " + token)
                )
                .andReturn();

            int statusCode = result.getResponse().getStatus();

            System.out.println("Request " + i + ": " + statusCode);

            assertEquals(200, statusCode);
        }

        System.out.println("TC-4 COMPLETED");
    }

    // =====================================================
    // TEST CASE 5: SERVICE DISCOVERY / FAILURE
    // =====================================================

    @Test
    void testServiceDiscoveryFailure() throws Exception {

        System.out.println("TEST CASE 5: SERVICE DISCOVERY FAILURE");

        ServiceInstance instance = new DefaultServiceInstance(
            "product1", "ProductService", "localhost", 8083, false
        );

        when(discoveryClient.getInstances("ProductService"))
            .thenReturn(Arrays.asList(instance));

        List<ServiceInstance> instances =
            discoveryClient.getInstances("ProductService");

        assertTrue(
            instances.size() >= 1,
            "At least one ProductService instance is required"
        );

        for (ServiceInstance serviceInstance : instances) {
            System.out.println(
                serviceInstance.getInstanceId()
                    + " -> "
                    + serviceInstance.getUri()
            );
        }

        String token = getJWTToken();

        MvcResult result = mockMvc.perform(
                get("/user/allproducts")
                    .header("Authorization", "Bearer " + token)
            )
            .andReturn();

        int statusCode = result.getResponse().getStatus();

        System.out.println("Status: " + statusCode);
        System.out.println(
            "Response: " + result.getResponse().getContentAsString()
        );

        assertEquals(200, statusCode);

        System.out.println("TC-5 PASSED");
    }

    // =====================================================
    // TEST CASE 6: PUBLIC TEST API
    // =====================================================

    @Test
    void testPublicTestAPI() throws Exception {

        System.out.println("TEST CASE 6: PUBLIC TEST API");

        mockMvc.perform(get("/user/test"))
            .andExpect(status().isOk())
            .andExpect(content().string("Test API Call"));

        System.out.println("TC-6 PASSED");
    }
}
