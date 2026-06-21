package com.company.employeeapp.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import com.company.employeeapp.rest.EmployeeRestResource;
import com.company.employeeapp.service.EmployeeService;
import com.company.employeeapp.service.EmployeeServiceImpl;
import com.company.employeeapp.util.ApiFailureException;
import com.company.employeeapp.util.EmptyDataException;
import com.company.employeeapp.util.InvalidJsonException;
import com.company.employeeapp.vo.EmployeeVO;

/**
 * Backing bean for the employee search screen.
 *
 * Uses the JSF-native managed-bean model (javax.faces.bean.ManagedBean /
 * ViewScoped) rather than CDI (@Named/@Inject), because plain Apache Tomcat
 * has no CDI container built in. Mojarra (the JSF implementation) handles
 * @ManagedBean itself, with no extra server setup required.
 *
 * Handles:
 *  - Initial load of all ~400 records via the service layer
 *  - Search field state (employee id, department, designation, skills, status)
 *  - Filtering logic
 *  - Custom pagination: 50 records/page, 8 pages, page-number dropdown
 */
@ManagedBean(name = "employeeBean")
@ViewScoped
public class EmployeeBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 50;

    // Plain instantiation instead of CDI @Inject (no CDI container on plain Tomcat).
    private EmployeeService employeeService = new EmployeeServiceImpl();

    // ---- full master data set, loaded once on initial page load ----
    private List<EmployeeVO> allEmployees = new ArrayList<>();

    // ---- result of the last search/filter (or = allEmployees if no filter applied) ----
    private List<EmployeeVO> filteredEmployees = new ArrayList<>();

    // ---- records for the currently selected page (subset of filteredEmployees) ----
    private List<EmployeeVO> currentPageRecords = new ArrayList<>();

    // ---- search criteria bound to the search screen fields ----
    private String searchEmployeeId;
    private String searchDepartment;
    private String searchDesignation;
    private List<String> searchSkills = new ArrayList<>();
    private String searchStatus; // Active / Inactive / null(=any)

    // ---- pagination state ----
    private int currentPage = 1; // 1-based, matches dropdown 1-8
    private int totalPages = 1;

    // ---- dropdown / checkbox option lists for the UI ----
    private List<String> departmentOptions;
    private List<String> designationOptions;
    private List<String> skillOptions;
    private List<Integer> pageOptions = new ArrayList<>();

    private String errorMessage;

    @PostConstruct
    public void init() {
        departmentOptions = EmployeeRestResource.getAllDepartments();
        designationOptions = EmployeeRestResource.getAllDesignations();
        skillOptions = EmployeeRestResource.getAllSkillNames();
        loadAllEmployees();
    }

    /** Loads (or reloads) the full ~400-record data set from the REST API via the service layer. */
    private void loadAllEmployees() {
        errorMessage = null;
        try {
            allEmployees = employeeService.getAllEmployees();
            filteredEmployees = new ArrayList<>(allEmployees);
            recalculatePagination();
            currentPage = 1;
            refreshCurrentPageRecords();

        } catch (ApiFailureException e) {
            handleLoadError("Unable to retrieve employee data: the REST API call failed. "
                    + e.getMessage());
        } catch (InvalidJsonException e) {
            handleLoadError("Unable to process employee data: the API returned invalid JSON. "
                    + e.getMessage());
        } catch (EmptyDataException e) {
            handleLoadError("No employee records are currently available.");
        }
    }

    private void handleLoadError(String message) {
        this.errorMessage = message;
        this.allEmployees = new ArrayList<>();
        this.filteredEmployees = new ArrayList<>();
        this.currentPageRecords = new ArrayList<>();
        this.totalPages = 1;
        this.pageOptions = new ArrayList<>();

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error loading employees", message));
    }

    /** Invoked by the Search button. Filters allEmployees by whatever criteria are set. */
    public void search() {
        errorMessage = null;

        filteredEmployees = allEmployees.stream()
                .filter(emp -> matchesEmployeeId(emp))
                .filter(emp -> matchesDepartment(emp))
                .filter(emp -> matchesDesignation(emp))
                .filter(emp -> matchesSkills(emp))
                .filter(emp -> matchesStatus(emp))
                .collect(Collectors.toList());

        recalculatePagination();
        currentPage = 1;
        refreshCurrentPageRecords();
    }

    private boolean matchesEmployeeId(EmployeeVO emp) {
        if (searchEmployeeId == null || searchEmployeeId.trim().isEmpty()) {
            return true;
        }
        return emp.getEmployeeId() != null
                && emp.getEmployeeId().toLowerCase().contains(searchEmployeeId.trim().toLowerCase());
    }

    private boolean matchesDepartment(EmployeeVO emp) {
        if (searchDepartment == null || searchDepartment.trim().isEmpty()) {
            return true;
        }
        return searchDepartment.equals(emp.getDepartment());
    }

    private boolean matchesDesignation(EmployeeVO emp) {
        if (searchDesignation == null || searchDesignation.trim().isEmpty()) {
            return true;
        }
        return searchDesignation.equals(emp.getDesignation());
    }

    private boolean matchesSkills(EmployeeVO emp) {
        if (searchSkills == null || searchSkills.isEmpty()) {
            return true;
        }
        return emp.getSkills() != null && emp.getSkills().stream().anyMatch(searchSkills::contains);
    }

    private boolean matchesStatus(EmployeeVO emp) {
        if (searchStatus == null || searchStatus.trim().isEmpty()) {
            return true;
        }
        return searchStatus.equalsIgnoreCase(emp.getStatus());
    }

    /** Invoked by the Reset button. Clears all filters and reloads the default full data set. */
    public void reset() {
        searchEmployeeId = null;
        searchDepartment = null;
        searchDesignation = null;
        searchSkills = new ArrayList<>();
        searchStatus = null;
        loadAllEmployees();
    }

    /** Invoked when the page-number dropdown changes (onchange="submit" / ajax). */
    public void onPageChange() {
        refreshCurrentPageRecords();
    }

    private void recalculatePagination() {
        int size = filteredEmployees.size();
        totalPages = (size == 0) ? 1 : (int) Math.ceil(size / (double) PAGE_SIZE);
        pageOptions = new ArrayList<>();
        for (int i = 1; i <= totalPages; i++) {
            pageOptions.add(i);
        }
    }

    private void refreshCurrentPageRecords() {
        if (filteredEmployees.isEmpty()) {
            currentPageRecords = new ArrayList<>();
            return;
        }
        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, filteredEmployees.size());
        if (fromIndex >= filteredEmployees.size() || fromIndex < 0) {
            currentPageRecords = new ArrayList<>();
        } else {
            currentPageRecords = new ArrayList<>(filteredEmployees.subList(fromIndex, toIndex));
        }
    }

    // ---------------- getters / setters used by the JSF view ----------------

    public List<EmployeeVO> getCurrentPageRecords() {
        return currentPageRecords;
    }

    public int getTotalRecordCount() {
        return filteredEmployees.size();
    }

    public String getSearchEmployeeId() {
        return searchEmployeeId;
    }

    public void setSearchEmployeeId(String searchEmployeeId) {
        this.searchEmployeeId = searchEmployeeId;
    }

    public String getSearchDepartment() {
        return searchDepartment;
    }

    public void setSearchDepartment(String searchDepartment) {
        this.searchDepartment = searchDepartment;
    }

    public String getSearchDesignation() {
        return searchDesignation;
    }

    public void setSearchDesignation(String searchDesignation) {
        this.searchDesignation = searchDesignation;
    }

    public List<String> getSearchSkills() {
        return searchSkills;
    }

    public void setSearchSkills(List<String> searchSkills) {
        this.searchSkills = searchSkills;
    }

    public String getSearchStatus() {
        return searchStatus;
    }

    public void setSearchStatus(String searchStatus) {
        this.searchStatus = searchStatus;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public List<String> getDepartmentOptions() {
        return departmentOptions;
    }

    public List<String> getDesignationOptions() {
        return designationOptions;
    }

    public List<String> getSkillOptions() {
        return skillOptions;
    }

    public List<Integer> getPageOptions() {
        return pageOptions;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isHasError() {
        return errorMessage != null;
    }
}
