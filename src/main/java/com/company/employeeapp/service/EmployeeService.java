package com.company.employeeapp.service;

import java.util.List;

import com.company.employeeapp.util.ApiFailureException;
import com.company.employeeapp.util.EmptyDataException;
import com.company.employeeapp.util.InvalidJsonException;
import com.company.employeeapp.vo.EmployeeVO;

/**
 * Service layer contract for retrieving employee data from the REST API.
 */
public interface EmployeeService {

    List<EmployeeVO> getAllEmployees()
            throws ApiFailureException, InvalidJsonException, EmptyDataException;
}
