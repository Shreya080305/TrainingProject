// Simple JavaScript file for inter-service communication using fetch()

// =========================================================================
// 1. BACKEND SERVICE BASE URL ENDPOINTS
// =========================================================================
const EMPLOYEE_SERVICE_URL = "http://localhost:8081/employees";
const ATTENDANCE_SERVICE_URL = "http://localhost:8082/attendance";
const PAYSLIP_SERVICE_URL = "http://localhost:8083/payslip";


// =========================================================================
// 2. DOM EVENT LISTENERS (ON PAGE LOAD)
// =========================================================================
document.addEventListener("DOMContentLoaded", () => {
    
    // Bind the Form Submission Event Listeners
    document.getElementById("employeeForm").addEventListener("submit", handleAddEmployee);
    document.getElementById("attendanceForm").addEventListener("submit", handleAddAttendance);
    document.getElementById("payslipForm").addEventListener("submit", handleGeneratePayslip);

    // Bind the Refresh button click listener
    document.getElementById("refreshBtn").addEventListener("click", fetchAndDisplayEmployees);

    // Fetch and list all employees automatically when the page first loads
    fetchAndDisplayEmployees();
});


// =========================================================================
// 3. ACTION EVENT HANDLERS
// =========================================================================

/**
 * Handles retrieving the list of all employees from the employee-service
 * and rendering them in the HTML Table body safely.
 */
async function fetchAndDisplayEmployees() {
    const tableBody = document.getElementById("employeeTableBody");
    let employees = [];

    // Block A: Safe Fetching from Network
    try {
        // Send a GET request to employee-service list endpoint
        const response = await fetch(EMPLOYEE_SERVICE_URL);

        if (!response.ok) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="4" class="text-center" style="color: #e74c3c;">
                        Failed to load: Service returned status ${response.status}
                    </td>
                </tr>
            `;
            return;
        }

        employees = await response.json();
    } catch (networkError) {
        // Triggers if Employee Service is offline or CORS is blocked
        console.error("Network connection failed:", networkError);
        tableBody.innerHTML = `
            <tr>
                <td colspan="4" class="text-center" style="color: #e74c3c; font-weight: bold;">
                    Cannot connect to Employee Service (Port 8081).<br>
                    <span style="font-size: 12px; font-weight: normal; color: #7f8c8d;">
                        Please make sure your Spring Boot EmployeeServiceApplication is running!
                    </span>
                </td>
            </tr>
        `;
        return;
    }

    // Block B: Safe Rendering to the DOM
    try {
        // Clear the existing rows in the table
        tableBody.innerHTML = "";

        // Check if there are no records returned
        if (employees.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="4" class="text-center">No employee records found. Add an employee above!</td>
                </tr>
            `;
            return;
        }

        // Loop through each employee and generate table rows dynamically
        employees.forEach(employee => {
            // Safe decimal formatting fallback if baseSalary is missing or null
            const salaryValue = typeof employee.baseSalary === "number"
                ? employee.baseSalary.toFixed(2)
                : parseFloat(employee.baseSalary || 0).toFixed(2);

            // Build row markup
            const row = document.createElement("tr");
            row.innerHTML = `
                <td><strong>${employee.id || "-"}</strong></td>
                <td>${employee.name || "N/A"}</td>
                <td>${employee.designation || "N/A"}</td>
                <td>$${salaryValue}</td>
            `;
            
            // Append row to the table body container
            tableBody.appendChild(row);
        });
    } catch (renderError) {
        // Triggers if a parsing issue occurs during iteration
        console.error("Data rendering failed:", renderError);
        tableBody.innerHTML = `
            <tr>
                <td colspan="4" class="text-center" style="color: #e74c3c;">
                    Data Rendering Error: ${renderError.message}
                </td>
            </tr>
        `;
    }
}


/**
 * Handles saving a new employee record by POSTing to the employee-service.
 */
async function handleAddEmployee(event) {
    // Prevent the standard browser page reload action on form submit
    event.preventDefault();

    // Retrieve input values from DOM
    const name = document.getElementById("empName").value.trim();
    const designation = document.getElementById("empDesignation").value.trim();
    const baseSalary = parseFloat(document.getElementById("empSalary").value);

    // Create the standard Request JSON Payload
    const employeeData = {
        name: name,
        designation: designation,
        baseSalary: baseSalary
    };

    try {
        // Send a POST request to employee-service (Port 8081)
        const response = await fetch(EMPLOYEE_SERVICE_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(employeeData)
        });

        // Check if backend returned a success status code
        if (response.ok) {
            const data = await response.json();
            // Show alert box confirming success and the generated ID
            alert(`Employee Added Successfully!\nGenerated Employee ID is: ${data.id}`);
            
            // Reset form fields
            document.getElementById("employeeForm").reset();

            // Refresh the employee list table automatically so the new record shows up immediately!
            fetchAndDisplayEmployees();
        } else {
            // Attempt to capture validation or custom exceptions from backend
            const errorDetails = await response.json().catch(() => null);
            const msg = (errorDetails && errorDetails.message) ? errorDetails.message : "Error saving employee record.";
            alert(`Failed: ${msg}`);
        }
    } catch (error) {
        // Log browser connection error details
        console.error("Connection Error:", error);
        alert("Cannot connect to Employee Service. Please make sure Employee-Service is running on Port 8081!");
    }
}


/**
 * Handles saving/updating attendance records by POSTing to attendance-service.
 */
async function handleAddAttendance(event) {
    event.preventDefault();

    // Retrieve inputs
    const employeeId = parseInt(document.getElementById("attendanceEmpId").value);
    const daysPresent = parseInt(document.getElementById("daysPresent").value);

    const attendanceData = {
        employeeId: employeeId,
        daysPresent: daysPresent
    };

    try {
        // Send a POST request to attendance-service (Port 8082)
        const response = await fetch(ATTENDANCE_SERVICE_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(attendanceData)
        });

        if (response.ok) {
            alert("Attendance Added Successfully!");
            document.getElementById("attendanceForm").reset();
        } else {
            // Extract custom spring exceptions
            const errorDetails = await response.json().catch(() => null);
            const msg = (errorDetails && errorDetails.message) ? errorDetails.message : "Error saving attendance details.";
            alert(`Failed: ${msg}`);
        }
    } catch (error) {
        console.error("Connection Error:", error);
        alert("Cannot connect to Attendance Service. Please make sure Attendance-Service is running on Port 8082!");
    }
}


/**
 * Retrieves the compiled payslip details by sending GET to payslip-service (Orchestrator).
 */
async function handleGeneratePayslip(event) {
    event.preventDefault();

    const employeeId = parseInt(document.getElementById("payslipEmpId").value);
    const resultContainer = document.getElementById("payslipResult");

    try {
        // Send a GET request to payslip-service (Port 8083)
        const response = await fetch(`${PAYSLIP_SERVICE_URL}/${employeeId}`);

        if (response.ok) {
            const payslip = await response.json();

            // Safe formatting fallbacks for numerical fields
            const baseSalaryValue = typeof payslip.baseSalary === "number"
                ? payslip.baseSalary.toFixed(2)
                : parseFloat(payslip.baseSalary || 0).toFixed(2);

            const finalSalaryValue = typeof payslip.finalSalary === "number"
                ? payslip.finalSalary.toFixed(2)
                : parseFloat(payslip.finalSalary || 0).toFixed(2);

            // Populate the DOM HTML elements with retrieved data safely
            document.getElementById("resName").innerText = payslip.employeeName || "N/A";
            document.getElementById("resBaseSalary").innerText = baseSalaryValue;
            document.getElementById("resDaysPresent").innerText = payslip.daysPresent || 0;
            document.getElementById("resFinalSalary").innerText = finalSalaryValue;

            // Display the result box (unhide it)
            resultContainer.style.display = "block";
        } else {
            // Hide result container if failed
            resultContainer.style.display = "none";

            // Map custom backend error responses (e.g. Employee not found, Attendance not found)
            const errorDetails = await response.json().catch(() => null);
            const msg = (errorDetails && errorDetails.message) ? errorDetails.message : "Error generating payslip.";
            alert(`Failed: ${msg}`);
        }
    } catch (error) {
        resultContainer.style.display = "none";
        console.error("Connection Error:", error);
        alert("Cannot connect to Payslip Service. Please make sure Payslip-Service is running on Port 8083!");
    }
}
