
import { useState } from "react";
import "./AdminComplaints.css";

type Complaint = {
  id: number;
  ticketNumber: string;
  complainant: string;
  subject: string;
  type: "SYSTEM" | "USER";
  description: string;
  status: "PENDING" | "IN_PROGRESS" | "RESOLVED";
  date: string;
  adminNote: string;
};

function AdminComplaints() {
  const [filter, setFilter] = useState("ALL");
  const [selectedComplaint, setSelectedComplaint] =
    useState<Complaint | null>(null);

  const [complaints, setComplaints] = useState<Complaint[]>([
    {
      id: 1,
      ticketNumber: "UC-000001",
      complainant: "Nimal Perera",
      subject: "Login Issue",
      type: "SYSTEM",
      description: "I cannot log into my account. The login page shows an error.",
      status: "PENDING",
      date: "Dec 02, 2026",
      adminNote: "",
    },
    {
      id: 2,
      ticketNumber: "UC-000002",
      complainant: "Kasun Silva",
      subject: "Inappropriate User Behaviour",
      type: "USER",
      description: "Another user is sending inappropriate messages.",
      status: "IN_PROGRESS",
      date: "Dec 05, 2026",
      adminNote: "Currently investigating this complaint.",
    },
    {
      id: 3,
      ticketNumber: "UC-000003",
      complainant: "Amali Fernando",
      subject: "Profile Update Issue",
      type: "SYSTEM",
      description: "I am unable to update my profile information.",
      status: "RESOLVED",
      date: "Dec 08, 2026",
      adminNote: "The issue has been fixed.",
    },
  ]);

  const filteredComplaints = complaints.filter((complaint) =>
    filter === "ALL" ? true : complaint.status === filter
  );

  const updateStatus = (
    id: number,
    status: Complaint["status"],
    adminNote: string
  ) => {
    setComplaints((previous) =>
      previous.map((complaint) =>
        complaint.id === id
          ? { ...complaint, status, adminNote }
          : complaint
      )
    );

    setSelectedComplaint(null);
  };

  const getStatusClass = (status: Complaint["status"]) =>
    status.toLowerCase().replace("_", "-");

  return (
    <div className="admin-complaints-page">
      <div className="admin-complaints-container">

        <div className="admin-complaints-header">
          <div>
            <h1>Complaint Management</h1>
            <p>Review and manage complaints submitted by users.</p>
          </div>
        </div>

        <div className="complaint-stats">
          <div className="stat-card">
            <span>Total Complaints</span>
            <h2>{complaints.length}</h2>
          </div>

          <div className="stat-card">
            <span>Pending</span>
            <h2>{complaints.filter(c => c.status === "PENDING").length}</h2>
          </div>

          <div className="stat-card">
            <span>In Progress</span>
            <h2>{complaints.filter(c => c.status === "IN_PROGRESS").length}</h2>
          </div>

          <div className="stat-card">
            <span>Resolved</span>
            <h2>{complaints.filter(c => c.status === "RESOLVED").length}</h2>
          </div>
        </div>

        <div className="admin-complaints-list-section">
          <div className="complaints-list-header">
            <h2>All Complaints</h2>

            <select
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
              className="complaint-filter-select"
            >
              <option value="ALL">All Complaints</option>
              <option value="PENDING">Pending</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="RESOLVED">Resolved</option>
            </select>
          </div>

          <div className="admin-complaint-list">
            {filteredComplaints.map((complaint) => (
              <div className="admin-complaint-card" key={complaint.id}>
                <div className="admin-complaint-top">
                  <span className="ticket-number">
                    {complaint.ticketNumber}
                  </span>

                  <span className={`status-badge ${getStatusClass(complaint.status)}`}>
                    {complaint.status.replace("_", " ")}
                  </span>
                </div>

                <h3>{complaint.subject}</h3>

                <div className="admin-complaint-details">
                  <span>Submitted by: {complaint.complainant}</span>
                  <span>Type: {complaint.type}</span>
                  <span>{complaint.date}</span>
                </div>

                <button
                  className="review-complaint-btn"
                  onClick={() => setSelectedComplaint(complaint)}
                >
                  Review Complaint
                </button>
              </div>
            ))}

            {filteredComplaints.length === 0 && (
              <div className="admin-empty-state">
                No complaints found.
              </div>
            )}
          </div>
        </div>

        {selectedComplaint && (
          <div className="complaint-modal-overlay">
            <div className="complaint-modal">
              <div className="modal-header">
                <h2>Review Complaint</h2>
                <button
                  className="modal-close"
                  onClick={() => setSelectedComplaint(null)}
                >
                  ×
                </button>
              </div>

              <div className="modal-details">
                <p><strong>Ticket:</strong> {selectedComplaint.ticketNumber}</p>
                <p><strong>Complainant:</strong> {selectedComplaint.complainant}</p>
                <p><strong>Subject:</strong> {selectedComplaint.subject}</p>
                <p><strong>Type:</strong> {selectedComplaint.type}</p>
                <p><strong>Description:</strong></p>
                <div className="complaint-description">
                  {selectedComplaint.description}
                </div>
              </div>

              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  const formData = new FormData(e.currentTarget);
                  const status = formData.get("status") as Complaint["status"];
                  const note = formData.get("adminNote") as string;

                  updateStatus(selectedComplaint.id, status, note);
                }}
              >
                <label>Update Status</label>
                <select
                  name="status"
                  defaultValue={selectedComplaint.status}
                  className="modal-input"
                  disabled={selectedComplaint.status === "RESOLVED"}
                >
                  <option value="PENDING">Pending</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="RESOLVED">Resolved</option>
                </select>

                <label>Admin Note</label>
                <textarea
                  name="adminNote"
                  defaultValue={selectedComplaint.adminNote}
                  placeholder="Enter a note about this complaint..."
                  rows={4}
                  className="modal-input"
                />

                {selectedComplaint.status === "RESOLVED" && (
                  <p className="resolved-message">
                    This complaint has already been resolved.
                  </p>
                )}

                <button
                  type="submit"
                  className="save-status-btn"
                  disabled={selectedComplaint.status === "RESOLVED"}
                >
                  Save Changes
                </button>
              </form>
            </div>
          </div>
        )}

      </div>
    </div>
  );
}

export default AdminComplaints;
