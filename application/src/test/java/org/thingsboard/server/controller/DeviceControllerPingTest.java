/**
 * Copyright © 2016-2025 The Thingsboard Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.thingsboard.server.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.thingsboard.common.util.JacksonUtil;
import org.thingsboard.server.common.data.Customer;
import org.thingsboard.server.common.data.Device;
import org.thingsboard.server.common.data.User;
import org.thingsboard.server.common.data.device.DevicePingResponse;
import org.thingsboard.server.common.data.security.Authority;

import java.util.concurrent.TimeUnit;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for device ping endpoint
 */
public class DeviceControllerPingTest extends AbstractControllerTest {

    private Device savedDevice;

    @Before
    public void beforeTest() throws Exception {
        loginTenantAdmin();
        
        // Create a test device
        Device device = new Device();
        device.setName("Test Ping Device");
        device.setType("default");
        savedDevice = doPost("/api/device", device, Device.class);
    }

    @After
    public void afterTest() throws Exception {
        if (savedDevice != null) {
            doDelete("/api/device/" + savedDevice.getId().getId().toString())
                    .andExpect(status().isOk());
        }
    }

    @Test
    public void testPingDevice_Reachable() throws Exception {
        // Simulate recent activity (2 minutes ago)
        long twoMinutesAgo = System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(2);
        
        // Save last activity attribute using JSON
        JsonNode content = JacksonUtil.toJsonNode("{\"lastActivityTime\": " + twoMinutesAgo + "}");
        
        doPost("/api/plugins/telemetry/DEVICE/" + savedDevice.getUuidId() + "/SERVER_SCOPE", content)
                .andExpect(status().isOk());
        
        // Wait for attribute to be saved
        Thread.sleep(500);
        
        // Call ping endpoint
        DevicePingResponse response = doGet(
                "/api/device/ping/" + savedDevice.getId().getId().toString(), 
                DevicePingResponse.class
        );
        
        // Assertions
        Assert.assertNotNull("Response should not be null", response);
        Assert.assertEquals("Device ID should match", 
                           savedDevice.getId().getId().toString(), 
                           response.getDeviceId());
        Assert.assertTrue("Device should be reachable", response.isReachable());
        Assert.assertNotNull("Last seen should not be null", response.getLastSeen());
        Assert.assertTrue("Last seen should be within 5 minutes", 
                         response.getLastSeen() > System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5));
        Assert.assertNotNull("Message should not be null", response.getMessage());
        Assert.assertTrue("Message should indicate online", 
                         response.getMessage().contains("online"));
    }

    @Test
    public void testPingDevice_NotReachable() throws Exception {
        // Simulate old activity (10 minutes ago)
        long tenMinutesAgo = System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(10);
        
        // Save last activity attribute using JSON
        JsonNode content = JacksonUtil.toJsonNode("{\"lastActivityTime\": " + tenMinutesAgo + "}");
        
        doPost("/api/plugins/telemetry/DEVICE/" + savedDevice.getUuidId() + "/SERVER_SCOPE", content)
                .andExpect(status().isOk());
        
        Thread.sleep(500);
        
        // Call ping endpoint
        DevicePingResponse response = doGet(
                "/api/device/ping/" + savedDevice.getId().getId().toString(), 
                DevicePingResponse.class
        );
        
        // Assertions
        Assert.assertNotNull("Response should not be null", response);
        Assert.assertFalse("Device should not be reachable", response.isReachable());
        Assert.assertNotNull("Last seen should not be null", response.getLastSeen());
        Assert.assertTrue("Last seen should be older than 5 minutes", 
                         response.getLastSeen() < System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5));
        Assert.assertTrue("Message should indicate offline", 
                         response.getMessage().contains("offline"));
    }

    @Test
    public void testPingDevice_NeverActive() throws Exception {
        // Don't set any activity - device has never been active
        
        // Call ping endpoint
        DevicePingResponse response = doGet(
                "/api/device/ping/" + savedDevice.getId().getId().toString(), 
                DevicePingResponse.class
        );
        
        // Assertions
        Assert.assertNotNull("Response should not be null", response);
        Assert.assertFalse("Device should not be reachable", response.isReachable());
        Assert.assertNull("Last seen should be null", response.getLastSeen());
        Assert.assertEquals("Formatted time should be 'Never'", 
                           "Never", 
                           response.getLastSeenFormatted());
        Assert.assertTrue("Message should indicate never active", 
                         response.getMessage().contains("never been active"));
    }

    @Test
    public void testPingDevice_InvalidDeviceId() throws Exception {
        // Try to ping with invalid UUID
        doGet("/api/device/ping/invalid-uuid")
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testPingDevice_NonExistentDevice() throws Exception {
        // Try to ping non-existent device
        String fakeDeviceId = "13814000-1dd2-11b2-8080-808080808080";
        
        doGet("/api/device/ping/" + fakeDeviceId)
                .andExpect(status().isNotFound());
    }

    @Test
    public void testPingDevice_UnauthorizedAccess() throws Exception {
        // Logout and try to ping without authentication
        logout();
        
        doGet("/api/device/ping/" + savedDevice.getId().getId().toString())
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testPingDevice_CustomerUserAccess() throws Exception {
        // Create customer and customer user
        loginTenantAdmin();
        
        // Create customer
        Customer customer = new Customer();
        customer.setTitle("Test Customer");
        Customer savedCustomer = doPost("/api/customer", customer, Customer.class);
        
        // Assign device to customer
        Device assignedDevice = doPost(
                "/api/customer/" + savedCustomer.getId().getId().toString() + 
                "/device/" + savedDevice.getId().getId().toString(), 
                Device.class
        );
        
        // Create customer user
        User customerUser = new User();
        customerUser.setAuthority(Authority.CUSTOMER_USER);
        customerUser.setCustomerId(savedCustomer.getId());
        customerUser.setEmail("pingtest_customeruser@test.com");
        customerUser.setFirstName("Customer");
        customerUser.setLastName("User");
        
        customerUser = createUserAndLogin(customerUser, "password");
        
        // Customer user should be able to ping their device
        DevicePingResponse response = doGet(
                "/api/device/ping/" + assignedDevice.getId().getId().toString(), 
                DevicePingResponse.class
        );
        
        Assert.assertNotNull("Customer user should be able to ping device", response);
        Assert.assertEquals("Device ID should match", 
                           assignedDevice.getId().getId().toString(), 
                           response.getDeviceId());
        
        // Cleanup
        loginTenantAdmin();
        doDelete("/api/user/" + customerUser.getId().getId().toString())
                .andExpect(status().isOk());
        doDelete("/api/customer/" + savedCustomer.getId().getId().toString())
                .andExpect(status().isOk());
    }
}
