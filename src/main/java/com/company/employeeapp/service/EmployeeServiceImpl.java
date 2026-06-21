package com.company.employeeapp.service;

import java.io.IOException;
import java.util.List;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.company.employeeapp.util.ApiFailureException;
import com.company.employeeapp.util.EmptyDataException;
import com.company.employeeapp.util.InvalidJsonException;
import com.company.employeeapp.vo.EmployeeVO;

/**
 * Service layer implementation responsible for:
 *  - Calling the REST API ({@link #REST_API_URL})
 *  - Converting the JSON response into a List of EmployeeVO objects
 *  - Handling API failure / invalid JSON / empty data scenarios
 *
 * NOTE: REST_API_URL currently points at the mock endpoint bundled in this
 * same WAR (com.company.employeeapp.rest.EmployeeRestResource), which
 * stands in for the real external REST service. To point this at a real
 * service, just change REST_API_URL below.
 */
public class EmployeeServiceImpl implements EmployeeService {

    // Built using the server's own context, set in the constructor via a system
    // property (works regardless of the host/port Eclipse/Tomcat assigns).
    private String restApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public EmployeeServiceImpl() {
        // Default: same app, same server, path /api/employees.
        // Overridable via -DemployeeApi.url=... JVM argument if pointed at a real external API.
        String override = System.getProperty("employeeApi.url");
        this.restApiUrl = (override != null && !override.trim().isEmpty())
                ? override
                : "http://localhost:8080/employee-jsf-app/api/employees";
    }

    @Override
    public List<EmployeeVO> getAllEmployees()
            throws ApiFailureException, InvalidJsonException, EmptyDataException {

        String jsonResponse = callRestApi();
        List<EmployeeVO> employees = parseJson(jsonResponse);

        if (employees == null || employees.isEmpty()) {
            throw new EmptyDataException("No employee records were returned by the REST API.");
        }

        return employees;
    }

    /**
     * Calls the REST API and returns the raw JSON body.
     * Wraps any connection/timeout/HTTP-status problem in ApiFailureException.
     */
    private String callRestApi() throws ApiFailureException {
        RequestConfig config = RequestConfig.custom()
                .setConnectTimeout(5000)
                .setSocketTimeout(5000)
                .build();

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultRequestConfig(config).build()) {

            HttpGet request = new HttpGet(restApiUrl);
            try (CloseableHttpResponse response = httpClient.execute(request)) {

                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new ApiFailureException(
                            "REST API call failed with HTTP status code: " + statusCode);
                }

                return EntityUtils.toString(response.getEntity(), "UTF-8");
            }

        } catch (IOException e) {
            throw new ApiFailureException(
                    "Unable to reach the employee REST API at " + restApiUrl, e);
        }
    }

    /**
     * Converts the JSON response into a List of EmployeeVO objects.
     * Any parsing problem (malformed JSON, unexpected structure) is
     * wrapped in InvalidJsonException.
     */
    private List<EmployeeVO> parseJson(String json) throws InvalidJsonException {
        if (json == null || json.trim().isEmpty()) {
            // Empty body is treated as empty data, not invalid JSON.
            return java.util.Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, EmployeeVO.class));
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("The REST API returned malformed or unexpected JSON.", e);
        } catch (IOException e) {
            throw new InvalidJsonException("Unable to read the JSON response from the REST API.", e);
        }
    }
}
