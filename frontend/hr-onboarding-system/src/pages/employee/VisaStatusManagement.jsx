import React, { useContext, useState, useEffect } from "react";
import AuthContext from "../../context/AuthContext";
import { jwtDecode } from 'jwt-decode';
import { uploadEmployeeDocument, getEmployeeByUserId, getEmployeeDocuments } from "../../services/employeeService";
import { getApplicationDocuments } from "../../services/documentService";
import { createOptApplication, getOptApplicationByEmployeeId, updateApplicationToPending } from "../../services/applicationService";
import { sendI20ReceiptEmail, sendOptReceiptEmail, sendEadReceiptEmail } from "../../services/emailService";

const VisaStatusManagement = () => {
  const { token } = useContext(AuthContext);
  const [optId, setOptId] = useState(null);
  const [documents, setDocuments] = useState([]); // holds OPT onboarding documents
  const [employeeDocuments, setEmployeeDocuments] = useState([]);
  const [files, setFiles] = useState({});
  const [currentStep, setCurrentStep] = useState(1);
  const [uploadStatuses, setUploadStatuses] = useState({});
  const [employeeId, setEmployeeId] = useState(null);
  const [previewUrl, setPreviewUrl] = useState('');
  const [showPreview, setShowPreview] = useState(false);

  const userId = token ? jwtDecode(token).uid : null;

  const stepFileNames = {
    2: "I-20.pdf",
    3: "OPT_STEM_Receipt.pdf",
    4: "OPT_STEM_EAD.pdf"
  };

  useEffect(() => {
    const initializeApplication = async () => {
      try {
        // Fetch Employee ID
        const employeeResponse = await getEmployeeByUserId(userId, token);
        const fetchedEmployeeId = employeeResponse?.data?.id;
        if (!fetchedEmployeeId) {
          console.error("Failed to retrieve employee ID.");
          return;
        }
        setEmployeeId(fetchedEmployeeId);

        // Check for an existing OPT application
        let appResponse;
        try {
          appResponse = await getOptApplicationByEmployeeId(fetchedEmployeeId);
          setOptId(appResponse.id);
        } catch (error) {
          if (error.response && error.response.status === 404) {
            console.log("No existing OPT application found (404). Creating a new one...");
            await createOptApplication(fetchedEmployeeId);

            // Re-attempt fetching the newly created application
            appResponse = await getOptApplicationByEmployeeId(fetchedEmployeeId);
            setOptId(appResponse.id);
          } else {
            console.error("Error fetching OPT application:", error);
            return;
          }
        }

        // Fetch uploaded documents
        const uploadedDocsResponse = await getEmployeeDocuments(fetchedEmployeeId, token);
        const uploadedDocs = uploadedDocsResponse?.data || [];
        // console.log(uploadedDocs);
        setEmployeeDocuments(uploadedDocs); // Store all employee-uploaded docs

        // Set documents state to only hold I-983
        const optDocs = await getApplicationDocuments("OPT_STEM");
        setDocuments(optDocs);

        // Determine the last completed step based on uploaded documents
        let lastCompletedStep = 1;
        Object.entries(stepFileNames).forEach(([step, fileName]) => {
          if (uploadedDocs.some(doc => doc.title === (fileName))) {
            lastCompletedStep = Math.max(lastCompletedStep, parseInt(step) + 1);
          }
        });

        setCurrentStep(lastCompletedStep);
      } catch (error) {
        console.error("Error initializing application:", error);
      }
    };

    initializeApplication();
  }, [token]);

  const handleDownload = async () => {
    if (documents.length === 0) {
      console.error("No document found for download");
      return;
    }

    const i983Document = documents[0];
    if (i983Document?.fileUrl) {
      const link = document.createElement("a");
      link.href = i983Document.fileUrl;
      link.setAttribute("download", "I-983_Form.pdf");
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      setCurrentStep(2);
    } else {
      console.error("I-983 document URL not found");
    }
  };

  const handleUpload = (event, stepNumber) => {
    const file = event.target.files[0];
    if (file) {
      // Rename file by creating a new File object with the correct name
      const renamedFile = new File([file], stepFileNames[stepNumber], { type: file.type });

      setFiles(prev => ({ ...prev, [stepNumber]: renamedFile }));
    }
  };

  const handleFileSubmit = async (stepNumber) => {
    if (!files[stepNumber]) {
      setUploadStatuses(prev => ({ ...prev, [stepNumber]: "No file selected" }));
      return;
    }

    try {
      // Fetch employee ID
      let fetchedEmployeeId;
      try {
        const response = await getEmployeeByUserId(userId, token);
        fetchedEmployeeId = response?.data?.id;
        if (!fetchedEmployeeId) throw new Error("Failed to retrieve employee ID.");
      } catch (error) {
        console.error("Error fetching employee ID:", error);
        setUploadStatuses(prev => ({ ...prev, [stepNumber]: "Error retrieving employee ID." }));
        return;
      }

      // Upload the document
      try {
        await uploadEmployeeDocument(fetchedEmployeeId, files[stepNumber], stepFileNames[stepNumber], token);
      } catch (error) {
        console.error("Error uploading document:", error);
        setUploadStatuses(prev => ({ ...prev, [stepNumber]: "File upload failed. Please try again." }));
        return;
      }

      // Update application status to pending
      try {
        await updateApplicationToPending(optId);
      } catch (error) {
        console.error("Error updating application status:", error);
        setUploadStatuses(prev => ({ ...prev, [stepNumber]: "Upload successful, but application status update failed." }));
      }

      // Send email notification based on uploaded document
      let emailResponse = "Email notification not sent.";
      try {
        switch (stepNumber) {
          case 2:
            emailResponse = await sendI20ReceiptEmail(optId);
            break;
          case 3:
            emailResponse = await sendOptReceiptEmail(optId);
            break;
          case 4:
            emailResponse = await sendEadReceiptEmail(optId);
            break;
          default:
            console.warn("Unknown step for email notification:", stepNumber);
        }
      } catch (error) {
        console.error("Error sending email notification:", error);
        emailResponse = "File uploaded, but email notification failed.";
      }

      // Fetch updated employee documents
      let updatedDocs = [];
      try {
        const uploadedDocsResponse = await getEmployeeDocuments(fetchedEmployeeId, token);
        updatedDocs = uploadedDocsResponse?.data || [];
        setEmployeeDocuments(updatedDocs);
      } catch (error) {
        console.error("Error fetching updated documents:", error);
        setUploadStatuses(prev => ({ ...prev, [stepNumber]: "Upload successful, but failed to refresh document list." }));
      }

      // Determine the highest completed step
      let highestStep = 1;
      Object.entries(stepFileNames).forEach(([step, fileName]) => {
        if (updatedDocs.some(doc => doc.title === fileName)) {
          highestStep = Math.max(highestStep, parseInt(step) + 1);
        }
      });

      setCurrentStep(highestStep);
      setUploadStatuses(prev => ({
        ...prev,
        [stepNumber]: `Upload successful! Application has been updated! ${emailResponse}`
      }));
    } catch (error) {
      console.error("Unexpected error in handleFileSubmit:", error);
      setUploadStatuses(prev => ({ ...prev, [stepNumber]: "An unexpected error occurred. Please try again." }));
    }
  };

  const handleEmployeeDownload = (doc) => {
    const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
    const url = `http://localhost:9001/employees/${employeeId}/documents/download?documentId=${encodeURIComponent(doc.id)}`;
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

  const handleEmployeePreview = (doc) => {
    const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
    const url = `http://localhost:9001/employees/${employeeId}/documents/download?documentId=${encodeURIComponent(doc.id)}`;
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
    <div className="p-4 border rounded-lg shadow-md w-96 mx-auto mt-10">
      <h2 className="text-lg font-bold mb-4">OPT Onboarding Process</h2>
      <div className="mb-4">
        <p>Step 1: Download I-983</p>
        <button onClick={handleDownload} className="bg-blue-500 text-white px-4 py-2 rounded">
          Download I-983
        </button>
      </div>

      {currentStep >= 2 && (
        <div className="mb-4">
          <p>Step 2: Upload I-20</p>
          <input type="file" onChange={(e) => handleUpload(e, 2)} />
          <button onClick={() => handleFileSubmit(2)} className="bg-green-500 text-white px-4 py-2 rounded mt-2">
            Upload
          </button>
          {uploadStatuses[2] && <p className="mt-2 text-sm">{uploadStatuses[2]}</p>}
        </div>
      )}

      {currentStep >= 3 && (
        <div className="mb-4">
          <p>Step 3: Upload OPT STEM Receipt</p>
          <input type="file" onChange={(e) => handleUpload(e, 3)} />
          <button onClick={() => handleFileSubmit(3)} className="bg-green-500 text-white px-4 py-2 rounded mt-2">
            Upload
          </button>
          {uploadStatuses[3] && <p className="mt-2 text-sm">{uploadStatuses[3]}</p>}
        </div>
      )}

      {currentStep >= 4 && (
        <div className="mb-4">
          <p>Step 4: Upload OPT STEM EAD</p>
          <input type="file" onChange={(e) => handleUpload(e, 4)} />
          <button onClick={() => handleFileSubmit(4)} className="bg-green-500 text-white px-4 py-2 rounded mt-2">
            Upload
          </button>
          {uploadStatuses[4] && <p className="mt-2 text-sm">{uploadStatuses[4]}</p>}
        </div>
      )}

      {employeeDocuments.length > 0 && (
        <div className="mt-6">
          <h3 className="text-lg font-semibold mb-2">Uploaded Documents</h3>
          <table className="w-full border-collapse border border-gray-300">
            <thead>
              <tr className="bg-gray-100">
                <th className="border border-gray-300 px-4 py-2 text-left">Title</th>
                <th className="border border-gray-300 px-4 py-2 text-left">Upload Date</th>
                <th className="border border-gray-300 px-4 py-2 text-left">Comments</th>
                <th className="border border-gray-300 px-4 py-2 text-left">Actions</th>
              </tr>
            </thead>
            <tbody>
              {[...employeeDocuments]
                .sort((a, b) => new Date(b.createDate) - new Date(a.createDate)) // Sorting by latest upload date
                .map((doc, index) => (
                  <tr key={index} className="border border-gray-300">
                    <td className="border border-gray-300 px-4 py-2">{doc.title}</td>
                    <td className="border border-gray-300 px-4 py-2">{new Date(doc.createDate).toLocaleString()}</td>
                    <td className="border border-gray-300 px-4 py-2">{doc.comment || "No comments"}</td>
                    <td className="border border-gray-300 px-4 py-2">
                      <button onClick={() => handleEmployeePreview(doc)}>Preview</button>
                      <button onClick={() => handleEmployeeDownload(doc)}>Download</button>
                    </td>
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

export default VisaStatusManagement;
