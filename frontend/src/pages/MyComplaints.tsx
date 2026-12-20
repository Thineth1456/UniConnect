
import { useState } from "react";
import "./MyComplaints.css";

type Complaint = {
  id: number;
  ticketNumber: string;
  subject: string;
  type: string;
  status: "PENDING" | "IN_PROGRESS" | "RESOLVED";
  date: string;
};

function MyComplaints() {
  const [showForm, setShowForm] = useState(false);
  const [complaintType, setComplaintType] = useState("SYSTEM");
  const [subject, setSubject] = useState("");
  const [description, setDescription] = useState("");
  const [reportedUserId, setReportedUserId] = useState("");

  const [complaints, setComplaints] = useState<Complaint[]>([
    {
      id: 1,
      ticketNumber: "UC-000001",
      subject: "Login Issue",
      type: "SYSTEM",
      status: "IN_PROGRESS",
      date: "Dec 02, 2026",
    },
    {
      id: 2,
      ticketNumber: "UC-000002",
      subject: "Inappropriate User Behaviour",
      type: "USER",
      status: "PENDING",
      date: "Dec 05, 2026",
    },
    {
      id: 3,
      ticketNumber: "UC-000003",
      subject: "Profile Update Issue",
      type: "SYSTEM",
      status: "RESOLVED",
      date: "Dec 08, 2026",
    },
  ]);

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const newComplaint: Complaint = {
      id: Date.now(),
      ticketNumber: `DEMO-${String(complaints.length + 1).padStart(4, "0")}`,
      subject,
      type: complaintType,
      status: "PENDING",
      date: new Date().toLocaleDateString(),
    };

    setComplaints((previous) => [newComplaint, ...previous]);

    setSubject("");
    setDescription("");
    setReportedUserId("");
    setComplaintType("SYSTEM");
    setShowForm(false);
  };

  const getStatusClass = (status: Complaint["status"]) => {
    return status.toLowerCase().replace("_", "-");
  };

  return (
    <div className="complaints-page">
      <div className="complaints-container">

        <div className="complaints-header">
          <div>
            <h1>My Complaints</h1>
            <p>Submit and track your complaints</p>
          </div>

          <button
            className="new-complaint-btn"
            onClick={() => setShowForm(!showForm)}
          >
            {showForm ? "Cancel" : "+ New Complaint"}
          </button>
        </div>

        {showForm && (
          <form className="complaint-form" onSubmit={handleSubmit}>
            <h2>Submit a Complaint</h2>

            <label>Complaint Type</label>
            <select
              value={complaintType}
              onChange={(e) => setComplaintType(e.target.value)}
            >
              <option value="SYSTEM">System Complaint</option>
              <option value="USER">User Complaint</option>
            </select>

            {complaintType === "USER" && (
              <>
                <label>Reported User ID</label>
                <input
                  type="text"
                  placeholder="Enter reported user's ID"
                  value={reportedUserId}
                  onChange={(e) => setReportedUserId(e.target.value)}
                  required
                />
              </>
            )}

            <label>Subject</label>
            <input
              type="text"
              placeholder="Enter complaint subject"
              value={subject}
              onChange={(e) => setSubject(e.target.value)}
              maxLength={150}
              required
            />

            <label>Description</label>
            <textarea
              placeholder="Describe your complaint..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              maxLength={1000}
              rows={5}
              required
            />

            <button type="submit" className="submit-complaint-btn">
              Submit Complaint
            </button>
          </form>
        )}

        <div className="complaints-section">
          <h2>My Tickets</h2>

          <div className="complaint-list">
            {complaints.map((complaint) => (
              <div className="complaint-card" key={complaint.id}>
                <div className="complaint-card-top">
                  <span className="ticket-number">
                    {complaint.ticketNumber}
                  </span>

                  <span className={`status-badge ${getStatusClass(complaint.status)}`}>
                    {complaint.status.replace("_", " ")}
                  </span>
                </div>

                <h3>{complaint.subject}</h3>

                <div className="complaint-card-bottom">
                  <span>{complaint.type} Complaint</span>
                  <span>{complaint.date}</span>
                </div>
              </div>
            ))}
          </div>

          {complaints.length === 0 && (
            <div className="no-complaints">
              You haven't submitted any complaints yet.
            </div>
          )}
        </div>

      </div>
    </div>
  );
}

export default MyComplaints;
