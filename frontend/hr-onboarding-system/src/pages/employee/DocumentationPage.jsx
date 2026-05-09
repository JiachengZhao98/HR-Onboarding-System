import { useEffect, useState } from "react";
import { getApplicationDocuments } from "../../services/documentService";

const DocumentationPage = () => {
    const [documents, setDocuments] = useState([]);
    const [previewDoc, setPreviewDoc] = useState(null);
    const [uploadedFiles, setUploadedFiles] = useState({});
    const [error, setError] = useState("");

    useEffect(() => {
        getApplicationDocuments("onboarding")
            // getApplicationDocuments("opt") // this works, need to find a way to switch states
            .then(data => setDocuments(data))
            .catch(error => console.error("Error fetching documents:", error));
    }, []);

    const handlePreview = (fileUrl) => {
        setPreviewDoc(fileUrl);
    };

    const handleClosePreview = () => {
        setPreviewDoc(null);
    };

    const handleFileUpload = (docId, file) => {
        setUploadedFiles({ ...uploadedFiles, [docId]: file });
    };

    const handleSubmit = () => {
        const requiredDocs = documents.filter(doc => doc.isRequired);
        const missingDocs = requiredDocs.filter(doc => !uploadedFiles[doc.id]);

        if (missingDocs.length > 0) {
            setError("Please upload all required documents before submitting.");
            return;
        }

        alert("Application submitted successfully!"); // functionality for application submission
    };

    return (
        <div>
            <h2>Documentation Page</h2>
            {error && <p>{error}</p>}

            <ul>
                {documents.map(doc => (
                    <li key={doc.id}>
                        <h3>
                            {doc.title} {doc.isRequired && <span>*</span>}
                        </h3>
                        <p>{doc.description}</p>

                        <div>
                            <button onClick={() => handlePreview(doc.fileUrl)}>Preview</button>
                            <a href={doc.fileUrl} download>Download</a>
                        </div>

                        <div>
                            <input
                                type="file"
                                onChange={(e) => handleFileUpload(doc.id, e.target.files[0])}
                            />
                        </div>
                    </li>
                ))}
            </ul>

            <button onClick={handleSubmit}>Submit Application</button>

            {previewDoc && (
                <div>
                    <div>
                        <button onClick={handleClosePreview}>✕</button>
                        <h2>Document Preview</h2>
                        <object data={previewDoc} type="application/pdf" width="100%" height="500">
                            <p>Preview unavailable. <a href={previewDoc} target="_blank" rel="noopener noreferrer">Download instead</a></p>
                        </object>
                    </div>
                </div>
            )}
        </div>
    );
};

export default DocumentationPage;
