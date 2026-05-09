import React, { useState, useEffect } from 'react';

const getFileIcon = (path) => {
    const ext = path.split('.').pop().toLowerCase();
    switch (ext) {
        case 'pdf':
            return '📄';
        case 'doc':
        case 'docx':
            return '📄';
        case 'jpg':
        case 'jpeg':
        case 'png':
        case 'gif':
            return '🖼️';
        default:
            return '📁';
    }
};

const DocumentSection = ({ employeeId, token }) => {
    const [documents, setDocuments] = useState([]);
    const [previewUrl, setPreviewUrl] = useState('');
    const [showPreview, setShowPreview] = useState(false);

    useEffect(() => {
        const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
        fetch(`http://localhost:9001/employees/${employeeId}/documents`, {
            headers: { Authorization: authHeader },
        })
            .then((res) => {
                if (!res.ok) throw new Error('Failed to fetch documents');
                return res.json();
            })
            .then((data) => {
                const sortedDocs = data.sort((a, b) => new Date(b.createDate) - new Date(a.createDate));
                setDocuments(sortedDocs);
            })
            .catch((err) => console.error(err));
    }, [employeeId, token]);

    const handleDownload = (doc) => {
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

    const handlePreview = (doc) => {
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
        <section style={{ border: '1px solid #ccc', padding: '1rem', marginBottom: '1rem' }}>
            <h3>Document Section</h3>
            <ul>
                {documents.map((doc) => (
                    <li key={doc.id} style={{ marginBottom: '0.5rem' }}>
                        {getFileIcon(doc.path)} {doc.title}{' '}
                        <button onClick={() => handlePreview(doc)}>Preview</button>{' '}
                        <button onClick={() => handleDownload(doc)}>Download</button>
                        <span style={{ marginLeft: '1rem', fontSize: '0.9rem', color: '#666' }}>
              {new Date(doc.createDate).toLocaleString()}
            </span>
                    </li>
                ))}
            </ul>
            {showPreview && (
                <div style={{
                    position: 'fixed', top: 0, left: 0, right: 0, bottom: 0,
                    backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex',
                    alignItems: 'center', justifyContent: 'center',
                }}>
                    <div style={{ backgroundColor: '#fff', padding: '1rem', maxWidth: '80%' }}>
                        <button style={{ float: 'right' }} onClick={closePreview}>Close</button>
                        <object data={previewUrl} type="application/pdf" width="600" height="800">
                            <p>Preview not available.</p>
                        </object>
                    </div>
                </div>
            )}
        </section>
    );
};

export default DocumentSection;