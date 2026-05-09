import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { jwtDecode } from "jwt-decode";

import {
  getEmployeeByUserId,
  updateEmployee,
  uploadEmployeeDocuments,
  uploadAvatar,
} from "../services/employeeService";
import { getEmailByUserId } from "../services/authService";
import { getApplicationDocuments } from "../services/documentService";
import {
  getApplicationByEmployeeId,
  updateApplicationToPending,
} from "../services/applicationService";

const OnboardingPage = () => {
  const navigate = useNavigate();

  // ----------------------------------
  // JWT and Basic Employee Info
  // ----------------------------------
  const jwtToken = localStorage.getItem("token");
  const userId = jwtToken ? jwtDecode(jwtToken).uid : null;

  const [email, setEmail] = useState("");
  const [employeeId, setEmployeeId] = useState("");
  const [applicationId, setApplicationId] = useState("");

  // ----------------------------------
  // Document Data
  // ----------------------------------
  const [documents, setDocuments] = useState([]);
  const [previewDoc, setPreviewDoc] = useState(null); // for previewing
  const [uploadedFiles, setUploadedFiles] = useState({}); // { docId: File }
  const [docError, setDocError] = useState("");

  // ----------------------------------
  // Personal Info Form States
  // ----------------------------------
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [middleName, setMiddleName] = useState("");
  const [preferredName, setPreferredName] = useState("");
  const [dob, setDob] = useState("");

  const [avatarFile, setAvatarFile] = useState(null); // For separate avatar upload

  const [cellPhone, setCellPhone] = useState("");
  const [workPhone, setWorkPhone] = useState("");

  const [ssn, setSsn] = useState("");
  const [gender, setGender] = useState("");

  const [isCitizenOrPR, setIsCitizenOrPR] = useState(null);
  const [citizenStatus, setCitizenStatus] = useState(""); // "Green Card" or "Citizen"
  const [workAuth, setWorkAuth] = useState(""); // "H1-B", "L2", etc.
  const [otherWorkAuth, setOtherWorkAuth] = useState("");
  const [workAuthStart, setWorkAuthStart] = useState("");
  const [workAuthEnd, setWorkAuthEnd] = useState("");
  const [workAuthDocument, setWorkAuthDocument] = useState(null);

  const [hasDriverLicense, setHasDriverLicense] = useState(false);
  const [driverLicenseNumber, setDriverLicenseNumber] = useState("");
  const [driverLicenseExpiration, setDriverLicenseExpiration] = useState("");
  const [driverLicenseDocument, setDriverLicenseDocument] = useState(null);

  // ----------------------------------
  // Addresses
  // ----------------------------------
  const [currentAddressLine1, setCurrentAddressLine1] = useState("");
  const [currentAddressLine2, setCurrentAddressLine2] = useState("");
  const [currentCity, setCurrentCity] = useState("");
  const [currentState, setCurrentState] = useState("");
  const [currentZipCode, setCurrentZipCode] = useState("");

  // ----------------------------------
  // Reference
  // ----------------------------------
  const [referenceFirstName, setReferenceFirstName] = useState("");
  const [referenceLastName, setReferenceLastName] = useState("");
  const [referenceMiddleName, setReferenceMiddleName] = useState("");
  const [referencePhone, setReferencePhone] = useState("");
  const [referenceAddress, setReferenceAddress] = useState("");
  const [referenceEmail, setReferenceEmail] = useState("");
  const [referenceRelationship, setReferenceRelationship] = useState("");

  // ----------------------------------
  // Emergency Contacts
  // ----------------------------------
  const [emergencyContacts, setEmergencyContacts] = useState([
    {
      firstName: "",
      lastName: "",
      middleName: "",
      phone: "",
      email: "",
      relationship: "",
    },
  ]);

  const [personalDocs, setPersonalDocs] = useState([]);

  // ----------------------------------
  // Fetch Data on Mount
  // ----------------------------------
  useEffect(() => {
    if (!jwtToken || !userId) return;

    // 1) Fetch email
    const fetchEmail = async () => {
      try {
        const emailFromServer = await getEmailByUserId(userId);
        setEmail(emailFromServer);
      } catch (error) {
        console.error("Error fetching email:", error);
      }
    };

    // 2) Fetch employee object
    const fetchEmployee = async () => {
      try {
        const response = await getEmployeeByUserId(userId, jwtToken);
        const employee = response.data;
        setEmployeeId(employee.id || "");

        // NAME FIELDS
        if (employee.firstName) setFirstName(employee.firstName);
        if (employee.lastName) setLastName(employee.lastName);
        if (employee.middleName) setMiddleName(employee.middleName);
        if (employee.preferredName) setPreferredName(employee.preferredName);

        // DOB
        if (employee.dob) {
          const dobStr = new Date(employee.dob).toISOString().slice(0, 10);
          setDob(dobStr);
        }

        // GENDER
        if (employee.gender) {
          setGender(employee.gender);
        }

        // PHONES
        if (employee.cellPhone) setCellPhone(employee.cellPhone);
        if (employee.workPhone) setWorkPhone(employee.workPhone);

        // SSN
        if (employee.ssn) setSsn(employee.ssn);

        // DRIVER LICENSE
        if (employee.driverLicense) {
          setHasDriverLicense(true);
          setDriverLicenseNumber(employee.driverLicense);
        }
        if (employee.driverLicenseExpiration) {
          const dlExp = new Date(employee.driverLicenseExpiration)
            .toISOString()
            .slice(0, 10);
          setDriverLicenseExpiration(dlExp);
        }

        // ADDRESSES
        if (employee.addresses && employee.addresses.length > 0) {
          const addr = employee.addresses[0];
          setCurrentAddressLine1(addr.addressLine1 || "");
          setCurrentAddressLine2(addr.addressLine2 || "");
          setCurrentCity(addr.city || "");
          setCurrentState(addr.state || "");
          setCurrentZipCode(addr.zipCode || "");
        }

        // CONTACTS
        if (employee.contacts && employee.contacts.length > 0) {
          // REFERENCE
          const ref = employee.contacts.find((c) => c.type === "Reference");
          if (ref) {
            setReferenceFirstName(ref.firstName || "");
            setReferenceLastName(ref.lastName || "");
            setReferenceMiddleName(ref.middleName || "");
            setReferencePhone(ref.phone || "");
            setReferenceEmail(ref.email || "");
            setReferenceRelationship(ref.relationship || "");
            // if you store reference address in 'ref.address', setReferenceAddress(ref.address || "")
          }

          // EMERGENCY
          const emergList = employee.contacts.filter(
            (c) => c.type === "Emergency"
          );
          if (emergList.length > 0) {
            const newEmergContacts = emergList.map((ec) => ({
              firstName: ec.firstName || "",
              lastName: ec.lastName || "",
              middleName: ec.middleName || "",
              phone: ec.phone || "",
              email: ec.email || "",
              relationship: ec.relationship || "",
            }));
            setEmergencyContacts(newEmergContacts);
          }
        }

        // VISA STATUS
        if (employee.visaStatus && employee.visaStatus.length > 0) {
          const activeVisa =
            employee.visaStatus.find((vs) => vs.activeFlag) ||
            employee.visaStatus[0];
          if (activeVisa) {
            if (
              activeVisa.visaType === "Citizen" ||
              activeVisa.visaType === "Green Card"
            ) {
              setIsCitizenOrPR(true);
              setCitizenStatus(activeVisa.visaType);
            } else {
              setIsCitizenOrPR(false);
              setWorkAuth(activeVisa.visaType); // e.g. "H1-B", "F1", etc
              if (activeVisa.startDate) {
                setWorkAuthStart(
                  new Date(activeVisa.startDate).toISOString().slice(0, 10)
                );
              }
              if (activeVisa.endDate) {
                setWorkAuthEnd(
                  new Date(activeVisa.endDate).toISOString().slice(0, 10)
                );
              }
            }
          }
        }

        if (employee.personalDocuments) {
          setPersonalDocs(employee.personalDocuments);
        }
      } catch (error) {
        console.error("Error fetching employee:", error);
      }
    };

    // 3) Fetch docs
    const fetchDocs = async () => {
      try {
        const data = await getApplicationDocuments("onboarding");
        setDocuments(data);
      } catch (error) {
        console.error("Error fetching documents:", error);
      }
    };

    fetchEmail();
    fetchEmployee();
    fetchDocs();
  }, [jwtToken, userId]);

  // Once we have employeeId, fetch the application
  useEffect(() => {
    if (employeeId) {
      getApplicationByEmployeeId(employeeId)
        .then((data) => {
          setApplicationId(data.id || "");
        })
        .catch((err) => {
          console.error("Error fetching application:", err);
        });
    }
  }, [employeeId]);

  // ----------------------------------
  // Handlers - Form
  // ----------------------------------
  const handleAddEmergencyContact = () => {
    setEmergencyContacts((prev) => [
      ...prev,
      {
        firstName: "",
        lastName: "",
        middleName: "",
        phone: "",
        email: "",
        relationship: "",
      },
    ]);
  };

  const handleEmergencyContactChange = (idx, field, value) => {
    const updated = [...emergencyContacts];
    updated[idx][field] = value;
    setEmergencyContacts(updated);
  };

  const handleFileUpload = (event, setFileCallback) => {
    const file = event.target.files[0];
    setFileCallback(file);
  };

  // ----------------------------------
  // Handlers - Document Section
  // ----------------------------------
  const handlePreview = (fileUrl) => {
    setPreviewDoc(fileUrl);
  };

  const handleClosePreview = () => {
    setPreviewDoc(null);
  };

  const handleDocumentFileUpload = (docId, file) => {
    setUploadedFiles((prev) => ({
      ...prev,
      [docId]: file,
    }));
  };

  // ----------------------------------
  // Final Submit
  // ----------------------------------
  const handleSubmitAll = async (e) => {
    e.preventDefault();

    // 1) Validate personal info
    if (!firstName || !lastName || !ssn || !dob || !gender) {
      alert(
        "Please fill out all required fields: First, Last, SSN, DOB, Gender."
      );
      return;
    }
    if (isCitizenOrPR === null) {
      alert("Please indicate if you are a citizen or permanent resident.");
      return;
    }
    if (isCitizenOrPR === false && !workAuth) {
      alert("Please select your work authorization.");
      return;
    }

    // 2) Validate required docs
    const requiredDocs = documents.filter((doc) => doc.isRequired);
    const missingDocs = requiredDocs.filter((doc) => !uploadedFiles[doc.id]);
    if (missingDocs.length > 0) {
      setDocError("Please upload all required documents before submitting.");
      window.scrollTo({ top: 0, behavior: "smooth" });
      return;
    } else {
      setDocError("");
    }

    // 3) Construct the Employee DTO (minus avatar)
    const addressObj = {
      id: "",
      addressLine1: currentAddressLine1,
      addressLine2: currentAddressLine2,
      city: currentCity,
      state: currentState,
      zipCode: currentZipCode,
    };

    const referenceContact = {
      id: "",
      firstName: referenceFirstName,
      lastName: referenceLastName,
      middleName: referenceMiddleName,
      phone: referencePhone,
      alternatePhone: "",
      email: referenceEmail,
      relationship: referenceRelationship,
      type: "Reference",
    };

    const emergencyContactArray = emergencyContacts.map((ec) => ({
      id: "",
      firstName: ec.firstName,
      lastName: ec.lastName,
      middleName: ec.middleName,
      phone: ec.phone,
      alternatePhone: "",
      email: ec.email,
      relationship: ec.relationship,
      type: "Emergency",
    }));

    let visaArray = [];
    if (isCitizenOrPR === true) {
      visaArray = [
        {
          id: "",
          visaType: citizenStatus, // "Green Card" or "Citizen"
          activeFlag: true,
          startDate: null,
          endDate: null,
          lastModificationDate: new Date(),
        },
      ];
    } else {
      const actualType = workAuth === "Other" ? otherWorkAuth : workAuth;
      visaArray = [
        {
          id: "",
          visaType: actualType,
          activeFlag: true,
          startDate: workAuthStart ? new Date(workAuthStart) : null,
          endDate: workAuthEnd ? new Date(workAuthEnd) : null,
          lastModificationDate: new Date(),
        },
      ];
    }

    const driverLicenseVal = hasDriverLicense ? driverLicenseNumber : "";
    const driverLicenseExpVal =
      hasDriverLicense && driverLicenseExpiration
        ? new Date(driverLicenseExpiration)
        : null;

    // 4) Submit Employee Data
    await doUpdateEmployee(
      addressObj,
      referenceContact,
      emergencyContactArray,
      visaArray,
      driverLicenseVal,
      driverLicenseExpVal
    );
  };

  // -------------
  // doUpdateEmployee
  // -------------
  const doUpdateEmployee = async (
    addressObj,
    referenceContact,
    emergencyContactArray,
    visaArray,
    driverLicenseVal,
    driverLicenseExpVal
  ) => {
    const employeeDto = {
      id: employeeId,
      userId,
      firstName,
      lastName,
      middleName,
      preferredName,
      avatar: "",
      dob: dob ? new Date(dob) : null,
      email,
      cellPhone,
      workPhone,
      gender,
      ssn,
      startDate: null,
      endDate: null,
      driverLicense: driverLicenseVal,
      driverLicenseExpiration: driverLicenseExpVal,
      houseId: "",
      contacts: [referenceContact, ...emergencyContactArray],
      addresses: [addressObj],
      visaStatus: visaArray,
      personalDocuments: [],
    };

    try {
      // 1) Update employee data first
      await updateEmployee(employeeId, employeeDto, jwtToken);
      console.log("Employee data updated.");

      // 2) If user uploaded an avatar file, upload it
      if (avatarFile) {
        console.log("Uploading avatar...");
        await uploadAvatar(employeeId, avatarFile, jwtToken);
        console.log("Avatar uploaded successfully.");
      }

      // 3) Upload each doc from the user’s “Required & Supporting Documents” list
      for (const docId in uploadedFiles) {
        const file = uploadedFiles[docId];
        const doc = documents.find((d) => d.id === docId);
        const docTitle = doc?.title || "Document";

        if (file) {
          await uploadEmployeeDocuments(employeeId, file, docTitle, jwtToken);
          console.log(`Uploaded document: ${docTitle}`);
        }
      }

      // 4) If user has a driverLicenseDocument, upload it
      if (hasDriverLicense && driverLicenseDocument) {
        await uploadEmployeeDocuments(
          employeeId,
          driverLicenseDocument,
          "Driver License",
          jwtToken
        );
        console.log("Uploaded Driver License document.");
      }

      // 5) If user provided a workAuthDocument (and is NOT citizen/PR), upload it
      if (isCitizenOrPR === false && workAuthDocument) {
        await uploadEmployeeDocuments(
          employeeId,
          workAuthDocument,
          "Work Authorization",
          jwtToken
        );
        console.log("Uploaded Work Authorization document.");
      }

      // 6) Update the application’s status to "PENDING"
      if (applicationId) {
        await updateApplicationToPending(applicationId);
        console.log("Application status updated to PENDING.");
      } else {
        console.warn("No applicationId found to update status.");
      }

      alert(
        "Onboarding form & docs submitted successfully! Your application status is now PENDING."
      );
      // navigate("/somewhere") // if desired
    } catch (error) {
      console.error("Error submitting onboarding:", error);
      alert("Failed to submit onboarding application. Please try again.");
    }
  };

  // ----------------------------------
  // Render
  // ----------------------------------

  return (
    <div>
      <h2>Onboarding Application</h2>
      {docError && <p style={{ color: "red" }}>{docError}</p>}

      <form onSubmit={handleSubmitAll}>
        {/* Basic Info */}
        <div>
          <label>
            <strong>First Name</strong>
          </label>
          <input
            type="text"
            value={firstName}
            onChange={(e) => setFirstName(e.target.value)}
            required
          />
        </div>
        <div>
          <label>
            <strong>Last Name</strong>
          </label>
          <input
            type="text"
            value={lastName}
            onChange={(e) => setLastName(e.target.value)}
            required
          />
        </div>
        <div>
          <label>Middle Name</label>
          <input
            type="text"
            value={middleName}
            onChange={(e) => setMiddleName(e.target.value)}
          />
        </div>
        <div>
          <label>Preferred Name</label>
          <input
            type="text"
            value={preferredName}
            onChange={(e) => setPreferredName(e.target.value)}
          />
        </div>

        {/* Avatar Upload */}
        <div>
          <label>Avatar</label>
          <input
            type="file"
            accept="image/*"
            onChange={(e) => handleFileUpload(e, setAvatarFile)}
          />
          {avatarFile ? (
            <p>Avatar file selected: {avatarFile.name}</p>
          ) : (
            <p>No avatar uploaded</p>
          )}
        </div>

        {/* Address */}
        <h4>Current Address</h4>
        <div>
          <label>Address Line 1</label>
          <input
            type="text"
            value={currentAddressLine1}
            onChange={(e) => setCurrentAddressLine1(e.target.value)}
          />
        </div>
        <div>
          <label>Address Line 2</label>
          <input
            type="text"
            value={currentAddressLine2}
            onChange={(e) => setCurrentAddressLine2(e.target.value)}
          />
        </div>
        <div>
          <label>City</label>
          <input
            type="text"
            value={currentCity}
            onChange={(e) => setCurrentCity(e.target.value)}
          />
        </div>
        <div>
          <label>State</label>
          <input
            type="text"
            value={currentState}
            onChange={(e) => setCurrentState(e.target.value)}
          />
        </div>
        <div>
          <label>Zip Code</label>
          <input
            type="text"
            value={currentZipCode}
            onChange={(e) => setCurrentZipCode(e.target.value)}
          />
        </div>

        {/* Phones */}
        <div>
          <label>Cell Phone</label>
          <input
            type="text"
            value={cellPhone}
            onChange={(e) => setCellPhone(e.target.value)}
          />
        </div>
        <div>
          <label>Work Phone</label>
          <input
            type="text"
            value={workPhone}
            onChange={(e) => setWorkPhone(e.target.value)}
          />
        </div>

        {/* Email (read-only) */}
        <div>
          <label>
            <strong>Email (Not Editable)</strong>
          </label>
          <input type="email" value={email} disabled />
        </div>

        {/* SSN, DOB, Gender */}
        <div>
          <label>
            <strong>SSN</strong>
          </label>
          <input
            type="text"
            value={ssn}
            onChange={(e) => setSsn(e.target.value)}
            required
          />
        </div>
        <div>
          <label>
            <strong>Date of Birth</strong>
          </label>
          <input
            type="date"
            value={dob}
            onChange={(e) => setDob(e.target.value)}
            required
          />
        </div>
        <div>
          <label>
            <strong>Gender</strong>
          </label>
          <select
            value={gender}
            onChange={(e) => setGender(e.target.value)}
            required
          >
            <option value="">-- Please Select --</option>
            <option value="Male">Male</option>
            <option value="Female">Female</option>
            <option value="Other">Other</option>
            <option value="I Prefer Not to Say">I Prefer Not to Say</option>
          </select>
        </div>

        {/* Citizen or Permanent Resident */}
        <div>
          <p>
            <strong>
              Are you a citizen or permanent resident of the U.S.?
            </strong>
          </p>
          <label>
            <input
              type="radio"
              name="citizenOrPR"
              value="yes"
              checked={isCitizenOrPR === true}
              onChange={() => setIsCitizenOrPR(true)}
            />
            Yes
          </label>
          <label>
            <input
              type="radio"
              name="citizenOrPR"
              value="no"
              checked={isCitizenOrPR === false}
              onChange={() => setIsCitizenOrPR(false)}
            />
            No
          </label>
        </div>
        {isCitizenOrPR === true && (
          <div>
            <label>
              <strong>If yes</strong>, are you a Green Card holder or Citizen?
            </label>
            <select
              value={citizenStatus}
              onChange={(e) => setCitizenStatus(e.target.value)}
            >
              <option value="">-- Please Select --</option>
              <option value="Green Card">Green Card</option>
              <option value="Citizen">Citizen</option>
            </select>
          </div>
        )}
        {isCitizenOrPR === false && (
          <div>
            <label>
              <strong>What is your work authorization?</strong>
            </label>
            <select
              value={workAuth}
              onChange={(e) => setWorkAuth(e.target.value)}
            >
              <option value="">-- Please Select --</option>
              <option value="H1-B">H1-B</option>
              <option value="L2">L2</option>
              <option value="F1(CPT/OPT)">F1(CPT/OPT)</option>
              <option value="H4">H4</option>
              <option value="Other">Other</option>
            </select>
            {workAuth !== "" && (
              <div style={{ marginLeft: "20px" }}>
                {workAuth === "Other" && (
                  <div>
                    <label>Specify Other Authorization</label>
                    <input
                      type="text"
                      value={otherWorkAuth}
                      onChange={(e) => setOtherWorkAuth(e.target.value)}
                    />
                  </div>
                )}
                <div>
                  <label>Start Date</label>
                  <input
                    type="date"
                    value={workAuthStart}
                    onChange={(e) => setWorkAuthStart(e.target.value)}
                  />
                </div>
                <div>
                  <label>End Date</label>
                  <input
                    type="date"
                    value={workAuthEnd}
                    onChange={(e) => setWorkAuthEnd(e.target.value)}
                  />
                </div>
                <div>
                  <label>Upload Work Authorization Document</label>
                  <input
                    type="file"
                    onChange={(e) => handleFileUpload(e, setWorkAuthDocument)}
                  />
                  {workAuthDocument && (
                    <p>File selected: {workAuthDocument.name}</p>
                  )}
                </div>
              </div>
            )}
          </div>
        )}

        {/* Driver’s License */}
        <div>
          <p>
            <strong>Do you have a driver's license?</strong>
          </p>
          <label>
            <input
              type="radio"
              name="driverLicense"
              value="yes"
              checked={hasDriverLicense === true}
              onChange={() => setHasDriverLicense(true)}
            />
            Yes
          </label>
          <label>
            <input
              type="radio"
              name="driverLicense"
              value="no"
              checked={hasDriverLicense === false}
              onChange={() => setHasDriverLicense(false)}
            />
            No
          </label>
        </div>
        {hasDriverLicense && (
          <div style={{ marginLeft: "20px" }}>
            <div>
              <label>Driver License Number</label>
              <input
                type="text"
                value={driverLicenseNumber}
                onChange={(e) => setDriverLicenseNumber(e.target.value)}
              />
            </div>
            <div>
              <label>Expiration Date</label>
              <input
                type="date"
                value={driverLicenseExpiration}
                onChange={(e) => setDriverLicenseExpiration(e.target.value)}
              />
            </div>
            <div>
              <label>Upload Driver License Copy</label>
              <input
                type="file"
                onChange={(e) => handleFileUpload(e, setDriverLicenseDocument)}
              />
              {driverLicenseDocument && (
                <p>File selected: {driverLicenseDocument.name}</p>
              )}
            </div>
          </div>
        )}

        {/* Reference (only one) */}
        <h4>Reference</h4>
        <div>
          <label>First Name</label>
          <input
            type="text"
            value={referenceFirstName}
            onChange={(e) => setReferenceFirstName(e.target.value)}
          />
        </div>
        <div>
          <label>Last Name</label>
          <input
            type="text"
            value={referenceLastName}
            onChange={(e) => setReferenceLastName(e.target.value)}
          />
        </div>
        <div>
          <label>Middle Name</label>
          <input
            type="text"
            value={referenceMiddleName}
            onChange={(e) => setReferenceMiddleName(e.target.value)}
          />
        </div>
        <div>
          <label>Phone</label>
          <input
            type="text"
            value={referencePhone}
            onChange={(e) => setReferencePhone(e.target.value)}
          />
        </div>
        <div>
          <label>Address</label>
          <input
            type="text"
            value={referenceAddress}
            onChange={(e) => setReferenceAddress(e.target.value)}
          />
        </div>
        <div>
          <label>Email</label>
          <input
            type="email"
            value={referenceEmail}
            onChange={(e) => setReferenceEmail(e.target.value)}
          />
        </div>
        <div>
          <label>Relationship</label>
          <input
            type="text"
            value={referenceRelationship}
            onChange={(e) => setReferenceRelationship(e.target.value)}
          />
        </div>

        {/* Emergency Contacts */}
        <h4>Emergency Contacts</h4>
        {emergencyContacts.map((contact, idx) => (
          <div
            key={idx}
            style={{
              border: "1px solid #ccc",
              margin: "10px 0",
              padding: "10px",
            }}
          >
            <div>
              <label>
                <strong>First Name</strong>
              </label>
              <input
                type="text"
                value={contact.firstName}
                onChange={(e) =>
                  handleEmergencyContactChange(idx, "firstName", e.target.value)
                }
                required
              />
            </div>
            <div>
              <label>
                <strong>Last Name</strong>
              </label>
              <input
                type="text"
                value={contact.lastName}
                onChange={(e) =>
                  handleEmergencyContactChange(idx, "lastName", e.target.value)
                }
                required
              />
            </div>
            <div>
              <label>Middle Name</label>
              <input
                type="text"
                value={contact.middleName}
                onChange={(e) =>
                  handleEmergencyContactChange(
                    idx,
                    "middleName",
                    e.target.value
                  )
                }
              />
            </div>
            <div>
              <label>
                <strong>Phone</strong>
              </label>
              <input
                type="text"
                value={contact.phone}
                onChange={(e) =>
                  handleEmergencyContactChange(idx, "phone", e.target.value)
                }
                required
              />
            </div>
            <div>
              <label>
                <strong>Email</strong>
              </label>
              <input
                type="email"
                value={contact.email}
                onChange={(e) =>
                  handleEmergencyContactChange(idx, "email", e.target.value)
                }
                required
              />
            </div>
            <div>
              <label>
                <strong>Relationship</strong>
              </label>
              <input
                type="text"
                value={contact.relationship}
                onChange={(e) =>
                  handleEmergencyContactChange(
                    idx,
                    "relationship",
                    e.target.value
                  )
                }
                required
              />
            </div>
          </div>
        ))}
        <button type="button" onClick={handleAddEmergencyContact}>
          + Add Another Emergency Contact
        </button>

        {/* Documentation Section */}
        <h3>Required & Supporting Documents</h3>
        <ul style={{ listStyle: "none", padding: 0 }}>
          {documents.map((doc) => (
            <li
              key={doc.id}
              style={{
                border: "1px solid #ccc",
                margin: "10px 0",
                padding: "10px",
              }}
            >
              <h4>
                {doc.title}{" "}
                {doc.isRequired && <span style={{ color: "red" }}>*</span>}
              </h4>
              <p>{doc.description}</p>

              <div>
                <button
                  type="button"
                  onClick={() => handlePreview(doc.fileUrl)}
                  style={{ marginRight: "10px" }}
                >
                  Preview
                </button>
                <a href={doc.fileUrl} download>
                  Download
                </a>
              </div>

              <div style={{ marginTop: "10px" }}>
                <input
                  type="file"
                  onChange={(e) =>
                    handleDocumentFileUpload(doc.id, e.target.files[0])
                  }
                />
                {uploadedFiles[doc.id] && (
                  <p>File selected: {uploadedFiles[doc.id].name}</p>
                )}
              </div>
            </li>
          ))}
        </ul>

        <h3>Existing Personal Documents</h3>
        {personalDocs && personalDocs.length > 0 ? (
          <ul>
            {personalDocs.map((doc) => (
              <li key={doc.id} style={{ marginBottom: "8px" }}>
                <strong>Title:</strong> {doc.title}
                <br />
                <strong>Created:</strong>{" "}
                {new Date(doc.createDate).toLocaleString()}
                <br />
                <strong>Link:</strong>{" "}
                <a href={doc.path} target="_blank" rel="noreferrer">
                  View Document
                </a>
              </li>
            ))}
          </ul>
        ) : (
          <p>No personal documents yet.</p>
        )}

        <div style={{ marginTop: "20px" }}>
          <button type="submit">Submit Onboarding Application</button>
        </div>
      </form>

      {/* Preview Modal */}
      {previewDoc && (
        <div
          style={{
            position: "fixed",
            top: 0,
            left: 0,
            width: "100vw",
            height: "100vh",
            backgroundColor: "rgba(0, 0, 0, 0.5)",
            zIndex: 9999,
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
          }}
        >
          <div
            style={{
              backgroundColor: "#fff",
              padding: 20,
              borderRadius: 4,
              maxWidth: "80vw",
              position: "relative",
            }}
          >
            <button
              onClick={handleClosePreview}
              style={{
                position: "absolute",
                top: 10,
                right: 10,
                backgroundColor: "red",
                color: "#fff",
                border: "none",
                borderRadius: "50%",
                width: 30,
                height: 30,
                cursor: "pointer",
              }}
            >
              ✕
            </button>

            <h2>Document Preview</h2>
            <object
              data={previewDoc}
              type="application/pdf"
              width="100%"
              height="500"
            >
              <p>
                Preview unavailable.&nbsp;
                <a href={previewDoc} target="_blank" rel="noopener noreferrer">
                  Download instead
                </a>
              </p>
            </object>
          </div>
        </div>
      )}
    </div>
  );
};

export default OnboardingPage;
