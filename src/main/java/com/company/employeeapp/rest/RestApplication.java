package com.company.employeeapp.rest;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * Activates the JAX-RS runtime and maps it under /api/*.
 * This mock REST service stands in for the "real" external REST API
 * mentioned in the requirement doc, so the whole project runs
 * end-to-end without needing an external server.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
