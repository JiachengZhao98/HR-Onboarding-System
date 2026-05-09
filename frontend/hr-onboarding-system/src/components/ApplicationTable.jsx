import React, { useContext } from "react";
import "./ApplicationTable.css";
import { useState } from "react";
import { getApplicationById, updateApplicationStatus } from "../services/applicationService";
import { getEmployeeByIdHR } from "../services/employeeService";
import { sendApplicationApproveEmail, sendApplicationRejectEmail } from "../services/emailService";
import { updateUserStatusToActive } from "../services/authService";
import AuthContext from "../context/AuthContext";
import EmployeeDetailView from "./employeeprofiles/EmployeeDetailView";

const ApplicationTable = ({ applications, applicationType, updateApplicationLocally }) => {
    const { token } = useContext(AuthContext); // should remove this and use axios client
    const [application, setApplication] = useState(null);
    const [comment, setComment] = useState("");
    const [employee, setEmployee] = useState(null);

    // filter by ONBOARDING or OPT_STEM
    const filteredApplications = applicationType
        ? applications.filter(workflow => workflow.applicationType === applicationType)
        : applications;

    const viewApplicationDetails = (appId) => {
        getApplicationById(appId)
            .then((data) => {
                setApplication(data);
                return getEmployeeByIdHR(data.employeeId, token);
            })
            .then((employeeData) => {
                // console.log("Employee Data:", employeeData.data); // Debug employee data
                setEmployee(employeeData.data);
            })
            .catch((error) => console.error("Error fetching data:", error));
    };

    const closeApplicationDetails = () => {
        setApplication(null);
    };

    const handleStatusChange = async (newStatus) => {
        if (!application) return;
    
        try {
            const updatedApp = await updateApplicationStatus(application.id, newStatus, comment || null);
            setApplication(updatedApp);
            updateApplicationLocally(updatedApp);
    
            alert(`Application ${newStatus.toLowerCase()}!`);
    
            if (newStatus === "APPROVED" && applicationType === "ONBOARDING") {
                let updateStatusResponse = "";
                try {
                    updateStatusResponse = await updateUserStatusToActive(employee.userId);
                    alert(updateStatusResponse);
                } catch (userStatusError) {
                    console.error("Failed to update user status:", userStatusError);
                    alert("Application approved, but failed to update user status.");
                }
            }
    
            try {
                let emailResponse = "";
                if (newStatus === "APPROVED") {
                    emailResponse = await sendApplicationApproveEmail(application.id);
                } else if (newStatus === "REJECTED") {
                    emailResponse = await sendApplicationRejectEmail(application.id);
                }
                alert(emailResponse);
            } catch (emailError) {
                console.error("Email sending failed:", emailError);
                alert("Application updated, but email notification failed.");
            }
    
        } catch (error) {
            console.error("Error updating status:", error);
            setMessage("Failed to update application status.");
        }
    };

    return (
        <div className="application-container">
            {!application && (
                <>
                    <h2>{applicationType} Applications</h2>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Employee ID</th>
                                <th>Created Date</th>
                                <th>Last Modified</th>
                                <th>Status</th>
                                <th>Comment</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filteredApplications.length > 0 ? (
                                filteredApplications.map((workflow) => (
                                    <tr key={workflow.id}>
                                        <td>{workflow.id}</td>
                                        <td>{workflow.employeeId}</td>
                                        <td>{new Date(workflow.createDate).toLocaleString()}</td>
                                        <td>
                                            {workflow.lastModificationDate
                                                ? new Date(workflow.lastModificationDate).toLocaleString()
                                                : "N/A"}
                                        </td>
                                        <td>{workflow.status}</td>
                                        <td>{workflow.comment || "No comments"}</td>
                                        <td>
                                            <button onClick={() => viewApplicationDetails(workflow.id)}>
                                                View
                                            </button>
                                        </td>
                                    </tr>
                                ))
                            ) : (
                                <tr>
                                    <td colSpan="8">No applications found.</td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </>
            )}

            {application && (
                <div>
                    <h3>Application Details</h3>
                    <p><strong>ID:</strong> {application.id}</p>
                    <p><strong>Employee ID:</strong> {application.employeeId}</p>
                    <p><strong>Status:</strong> {application.status}</p>
                    <p><strong>Comment:</strong> {application.comment || "No comments"}</p>
                    <p><strong>Application Type:</strong> {application.applicationType}</p>
                    <p><strong>Created Date:</strong> {new Date(application.createDate).toLocaleString()}</p>
                    <p><strong>Last Modified:</strong> {application.lastModificationDate
                        ? new Date(application.lastModificationDate).toLocaleString()
                        : "N/A"}
                    </p>

                    {employee && <EmployeeDetailView employee={employee} onEmployeeUpdate={setEmployee} />}

                    <div>
                        <label>Optional Comment:</label>
                        <textarea
                            value={comment}
                            onChange={(e) => setComment(e.target.value)}
                            placeholder="Add a comment (optional)"
                        />
                    </div>

                    <div>
                        <button onClick={() => handleStatusChange("APPROVED")}>Approve</button>
                        <button onClick={() => handleStatusChange("REJECTED")}>Reject</button>
                    </div>

                    <button onClick={closeApplicationDetails}>Back to Applications</button>
                </div>
            )}
        </div>
    );
};

export default ApplicationTable;
