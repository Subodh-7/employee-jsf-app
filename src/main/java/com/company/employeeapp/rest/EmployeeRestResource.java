package com.company.employeeapp.rest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import com.company.employeeapp.vo.EmployeeVO;

/**
 * Mock REST endpoint that simulates the external employee REST API
 * referenced in the requirement document. Returns ~400 employee
 * records as JSON. In a real deployment this class would not exist;
 * the EmployeeServiceImpl would instead call the real external URL.
 */
@Path("/employees")
public class EmployeeRestResource {

    private static final String[] DEPARTMENTS = {
            "Engineering", "Human Resources", "Finance", "Sales", "Marketing", "IT Support"
    };

    private static final String[] DESIGNATIONS = {
            "Software Engineer", "Senior Software Engineer", "Team Lead", "Manager", "Analyst", "Director"
    };

    private static final String[][] SKILL_POOL = {
            {"Java"}, {"JSF"}, {"Spring"}, {"REST"}, {"SQL"}, {"JavaScript"},
            {"Angular"}, {"Python"}, {"AWS"}, {"Docker"}, {"Kubernetes"}, {"PrimeFaces"}
    };

    private static final String[] FIRST_NAMES = {
            "Subodh", "Aarav", "Priya", "Rohan", "Sneha", "Karan", "Isha", "Vikram",
            "Neha", "Arjun", "Divya", "Aditya", "Pooja", "Rahul", "Anjali", "Suresh"
    };

    private static final String[] LAST_NAMES = {
            "Sharma", "Verma", "Patel", "Gupta", "Iyer", "Nair", "Reddy", "Singh",
            "Mehta", "Joshi", "Kapoor", "Chopra", "Bose", "Rao", "Pillai", "Desai"
    };

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<EmployeeVO> getAllEmployees() {
        List<EmployeeVO> employees = new ArrayList<>();
        Random random = new Random(42); // fixed seed -> stable demo data across restarts

        int totalRecords = 400;
        for (int i = 1; i <= totalRecords; i++) {
            String empId = "EMP" + String.format("%04d", i);
            String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            String department = DEPARTMENTS[random.nextInt(DEPARTMENTS.length)];
            String designation = DESIGNATIONS[random.nextInt(DESIGNATIONS.length)];

            List<String> skills = new ArrayList<>();
            int skillCount = 1 + random.nextInt(3);
            for (int s = 0; s < skillCount; s++) {
                String skill = SKILL_POOL[random.nextInt(SKILL_POOL.length)][0];
                if (!skills.contains(skill)) {
                    skills.add(skill);
                }
            }

            String status = random.nextInt(10) < 8 ? "Active" : "Inactive"; // ~80% active
            String email = (firstName + "." + lastName + i + "@company.com").toLowerCase();
            double salary = 30000 + random.nextInt(70000);

            employees.add(new EmployeeVO(empId, firstName, lastName, department, designation,
                    skills, status, email, salary));
        }

        return employees;
    }

    /** Convenience list of distinct skill values, used to populate the search-screen checkboxes. */
    public static List<String> getAllSkillNames() {
        List<String> names = new ArrayList<>();
        for (String[] pair : SKILL_POOL) {
            names.add(pair[0]);
        }
        return names;
    }

    public static List<String> getAllDepartments() {
        return Arrays.asList(DEPARTMENTS);
    }

    public static List<String> getAllDesignations() {
        return Arrays.asList(DESIGNATIONS);
    }
}
