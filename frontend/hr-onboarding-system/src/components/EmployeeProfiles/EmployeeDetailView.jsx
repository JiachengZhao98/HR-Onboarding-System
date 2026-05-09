import React, { useContext, useState, useEffect } from "react";
import "./EmployeeDetailView.css";
import { useLocation } from "react-router-dom";
import AuthContext from "../../context/AuthContext";
import { updateEmployeeDocumentCommentHR } from "../../services/employeeService";

const EmployeeDetailView = ({ employee, onEmployeeUpdate }) => {
    const { token, role } = useContext(AuthContext);
    const [comments, setComments] = useState({});
    const location = useLocation();
    const isHirePage = location.pathname === "/hire";
    const [previewUrl, setPreviewUrl] = useState('');
    const [showPreview, setShowPreview] = useState(false);

    useEffect(() => {
        if (employee && Array.isArray(employee.personalDocuments)) {
            const initialComments = {};
            employee.personalDocuments.forEach((doc) => {
                initialComments[doc.id] = doc.comment || null;
            });
            setComments(initialComments);
        }
    }, [employee]);

    if (!employee) return null;

    const handleCommentChange = (docId, value) => {
        setComments((prev) => ({
            ...prev,
            [docId]: value,
        }));
    };

    const handleCommentSubmit = async (docId) => {
        try {
            // console.log(`Submitting comment for document ${docId}:`, comments[docId]);
            const updatedEmployee = await updateEmployeeDocumentCommentHR(employee.id, docId, comments[docId], token);

            onEmployeeUpdate(updatedEmployee.data);
            setComments((prev) => ({
                ...prev,
                [docId]: "",
            }));
        } catch (error) {
            console.error("Error updating document comment:", error);
        }
    };

    const handleDownload = (doc) => {
        const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
        const url = `http://localhost:9001/employees/${employee.id}/documents/download?documentId=${encodeURIComponent(doc.id)}`;
        fetch(url, { headers: { Authorization: authHeader } })
            .then((res) => res.blob())
            .then((blob) => {
                const blobUrl = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = blobUrl;
                a.download = doc.title || 'document';
                document.body.appendChild(a);
                a.click();
                a.remove();
            })
            .catch((err) => console.error(err));
    };

    const handlePreview = (doc) => {
        const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
        const url = `http://localhost:9001/employees/${employee.id}/documents/download?documentId=${encodeURIComponent(doc.id)}`;
        fetch(url, { headers: { Authorization: authHeader } })
            .then((res) => res.blob())
            .then((blob) => {
                const blobUrl = window.URL.createObjectURL(blob);
                setPreviewUrl(blobUrl);
                setShowPreview(true);
            })
            .catch((err) => console.error(err));
    };

    const closePreview = () => {
        setShowPreview(false);
        setPreviewUrl('');
    };

    return (
        <div className="employee-container">
            <h3>Employee Details</h3>
            <table>
                <tbody>
                    <tr>
                        <td><strong>Full Name:</strong></td>
                        <td>{employee.firstName} {employee.lastName}</td>
                    </tr>
                    <tr>
                        <td><strong>Preferred Name:</strong></td>
                        <td>{employee.preferredName}</td>
                    </tr>
                    <tr>
                        <td><strong>Gender:</strong></td>
                        <td>{employee.gender}</td>
                    </tr>
                    <tr>
                        <td><strong>SSN:</strong></td>
                        <td>{employee.ssn}</td>
                    </tr>
                    <tr>
                        <td><strong>Start Date:</strong></td>
                        <td>{employee.startDate?.slice(0, 10)}</td>
                    </tr>
                    <tr>
                        <td><strong>End Date:</strong></td>
                        <td>{employee.endDate?.slice(0, 10)}</td>
                    </tr>
                    <tr>
                        <td><strong>Personal Email:</strong></td>
                        <td>{employee.email}</td>
                    </tr>
                    <tr>
                        <td><strong>Work Email:</strong></td>
                        <td>{employee.workEmail}</td>
                    </tr>
                    <tr>
                        <td><strong>Cell Phone:</strong></td>
                        <td>{employee.cellPhone}</td>
                    </tr>
                    <tr>
                        <td><strong>Work Phone:</strong></td>
                        <td>{employee.workPhone}</td>
                    </tr>
                </tbody>
            </table>

            {employee.personalDocuments?.length > 0 && (
                <div>
                    <h4>Documents</h4>
                    <table>
                        <thead>
                            <tr>
                                <th>Title</th>
                                <th>Created Date</th>
                                <th>Comments</th>
                                <th>Actions</th>
                                {role === "HR" && isHirePage && <th>Add Comment</th>}
                            </tr>
                        </thead>
                        <tbody>
                            {employee.personalDocuments
                                .sort((a, b) => new Date(b.createDate) - new Date(a.createDate))
                                .map((doc) => (
                                    <tr key={doc.id}>
                                        <td>🗎 {doc.title}</td>
                                        <td>{doc.createDate}</td>
                                        <td>{doc.comment || "No comments yet"}</td>
                                        <td>
                                            <button onClick={() => handlePreview(doc)} >Preview</button>
                                            <button onClick={() => handleDownload(doc)}>Download</button>
                                        </td>
                                        {role === "HR" && isHirePage && (
                                            <td>
                                                <input
                                                    type="text"
                                                    placeholder="Add a comment..."
                                                    value={comments[doc.id] || ""}
                                                    onChange={(e) => handleCommentChange(doc.id, e.target.value)}
                                                />
                                                <button onClick={() => handleCommentSubmit(doc.id)}>Add</button>
                                            </td>
                                        )}
                                    </tr>
                                ))}
                        </tbody>
                    </table>
                </div>
            )}

            {showPreview && (
                <div className="modal-overlay" onClick={closePreview}>
                    <div className="modal-content" onClick={(e) => e.stopPropagation()}>
                        <button className="close-btn" onClick={closePreview}>✖</button>
                        <object data={previewUrl} type="application/pdf" width="100%" height="500px">
                            <p>Your browser does not support PDFs. <a href={previewUrl} download>Download the file</a> instead.</p>
                        </object>
                    </div>
                </div>
            )}
        </div>
    );
};

export default EmployeeDetailView;