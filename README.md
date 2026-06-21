# Employee Management JSF Application

A Java 8 / JSF web application built from the "Web Application Requirement Document"
(Task assignment – Subodh). It retrieves employee data from a REST service, converts
the JSON into Java VO objects, and displays it in a searchable, paginated JSF DataTable.

## What's included

- **Java 8**, Maven project (`pom.xml`) — imports directly into Eclipse as a Maven project.
- **JSF 2.3 (Mojarra)** for the UI, **PrimeFaces** dependency included if you want to swap
  in richer components later.
- **Service layer** (`EmployeeServiceImpl`) that calls a REST API over HTTP, using Apache
  HttpClient, and converts the JSON response into `List<EmployeeVO>` using Jackson.
- **JSF-native managed beans** (`javax.faces.bean.ManagedBean` / `ViewScoped`), not CDI
  (`@Named`/`@Inject`). This matters if you're deploying to **plain Apache Tomcat**: Tomcat
  is just a Servlet container and has no CDI implementation built in, so `@Inject`/`@Named`
  beans silently fail to register (you'd see "Target Unreachable, identifier resolved to
  null"). The JSF-native annotations are processed directly by Mojarra itself, so they work
  out of the box on plain Tomcat with zero extra setup.
- **Mock REST API** (`EmployeeRestResource`, JAX-RS/Jersey) bundled in the same WAR at
  `/api/employees`, which generates ~400 employee records. This stands in for the "real"
  external REST service mentioned in the requirements doc, so the whole project runs
  end-to-end without needing anything else stood up. **To point at a real external API**,
  just change `restApiUrl` in `EmployeeServiceImpl.init()` (or pass
  `-DemployeeApi.url=https://your-real-api/employees` as a JVM argument).
- **Exception handling**: `ApiFailureException`, `InvalidJsonException`, `EmptyDataException`
  — all caught in the bean and surfaced as a user-facing error banner + JSF FacesMessage.
- **Search screen** with all 5 fields from the spec: Employee ID (text), Department
  (dropdown), Designation (dropdown), Skills (checkboxes, multi-select), Status/Type
  (radio: Active/Inactive).
- **Custom pagination**: 400 records / 50 per page = 8 pages, page-number dropdown
  (1–8), changing the page re-renders the table with that page's 50 records. Within a
  page, only ~10 rows are visible in the viewport at once; the remaining rows of that
  page are reached via vertical scrolling inside the table panel (see `.table-scroll-wrapper`
  in `style.css`, capped at `max-height: 400px`).
- Search filters the in-memory data; if no criteria are selected, all records are shown;
  Reset clears all filters and reloads the default full data set.

## Project structure

```
employee-jsf-app/
├── pom.xml
└── src/main/
    ├── java/com/company/employeeapp/
    │   ├── vo/EmployeeVO.java                 (POJO/VO)
    │   ├── rest/RestApplication.java          (JAX-RS app config)
    │   ├── rest/EmployeeRestResource.java     (mock REST API, ~400 records)
    │   ├── service/EmployeeService.java       (service layer interface)
    │   ├── service/EmployeeServiceImpl.java   (REST call + JSON->VO + exception handling)
    │   ├── util/ApiFailureException.java
    │   ├── util/InvalidJsonException.java
    │   ├── util/EmptyDataException.java
    │   └── bean/EmployeeBean.java             (JSF @ViewScoped managed bean)
    ├── resources/
    └── webapp/
        ├── index.html
        ├── search.xhtml                       (search screen + DataTable)
        ├── resources/css/style.css
        └── WEB-INF/
            ├── web.xml
            └── beans.xml
```

## How to import into Eclipse

1. Make sure you have **Eclipse IDE for Enterprise Java and Web Developers** (so the
   "Maven" and "Dynamic Web Project" facets are available), and a JDK 8 configured under
   `Window > Preferences > Java > Installed JREs`.
2. `File > Import > Maven > Existing Maven Projects`.
3. Browse to the `employee-jsf-app` folder (the one containing `pom.xml`) and finish.
4. Eclipse will download dependencies via Maven automatically (right-click project >
   `Maven > Update Project` if anything looks unresolved).
5. Right-click the project > `Properties > Project Facets`, confirm **Java 1.8** and
   **Dynamic Web Module 3.1** are selected (Eclipse usually infers these from `pom.xml`,
   but if not, you can also run `mvn eclipse:eclipse` first or just add the facets manually).
6. Add a server runtime if you don't have one: `Window > Preferences > Server > Runtime
   Environments > Add` — Apache Tomcat 8.5/9 or any Java EE 7+ server works.
7. Right-click the project > `Run As > Run on Server`, choose your Tomcat server.
8. Once deployed, open: `http://localhost:8080/employee-jsf-app/faces/search.xhtml`
   (or just `http://localhost:8080/employee-jsf-app/`, which redirects there).

## How it works end-to-end

1. On page load, `EmployeeBean.init()` calls `EmployeeService.getAllEmployees()`.
2. `EmployeeServiceImpl` does an HTTP GET to `/api/employees` (the mock REST resource in
   this same WAR), gets back a JSON array of ~400 employees, and uses Jackson to convert
   it into `List<EmployeeVO>`.
3. The bean keeps the full list in memory, computes pagination (8 pages of 50), and
   slices out the current page's 50 records for the DataTable.
4. Search button re-filters the in-memory full list by whichever criteria are set, then
   recalculates pagination against the filtered result.
5. Reset clears all search fields and reloads the original full data set fresh from the
   REST API.
6. If the REST call fails, returns malformed JSON, or returns zero records, the bean
   catches the corresponding exception and shows a red error banner instead of throwing
   an unhandled exception to the user.

## Notes / things you may want to adjust

- The mock data is generated with a fixed random seed, so it's the same 400 records on
  every restart — handy for predictable testing/demoing.
- If your actual REST API has a different JSON shape than `EmployeeVO`, you'll only need
  to adjust the field names/types in `EmployeeVO.java` — everything else (service layer,
  bean, view) stays the same thanks to Jackson's reflection-based mapping.
- PrimeFaces is included as a dependency but the current view uses plain JSF (`h:dataTable`,
  `h:selectOneMenu`, etc.) for maximum compatibility. If you'd like, I can rebuild the view
  using PrimeFaces's `p:dataTable` for built-in AJAX pagination/sorting/filtering instead
  of the custom pagination logic — just ask.
