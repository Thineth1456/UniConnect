
import { useState } from "react";
import "./Notifications.css";

type Notification = {
  id: number;
  title: string;
  message: string;
  time: string;
  icon: string;
  isRead: boolean;
};

function Notifications() {
  const [filter, setFilter] = useState<"all" | "unread">("all");

  const [notifications, setNotifications] = useState<Notification[]>([
    {
      id: 1,
      title: "New match: Delivery Assistant (85%)",
      message: "A vacancy fits your timetable",
      time: "5 min ago",
      icon: "🌿",
      isRead: false,
    },
    {
      id: 2,
      title: "Referral received from an alumnus",
      message: "Review and accept or decline",
      time: "2 h ago",
      icon: "👤",
      isRead: false,
    },
    {
      id: 3,
      title: "Your application was shortlisted",
      message: "Barista at CafeLanka",
      time: "Yesterday",
      icon: "☕",
      isRead: true,
    },
    {
      id: 4,
      title: "Vacancy approved by admin",
      message: "Your vacancy is now visible",
      time: "2 days ago",
      icon: "👤",
      isRead: true,
    },
    {
      id: 5,
      title: "New applicant for Library Assistant",
      message: "Kasun Silva applied",
      time: "2 days ago",
      icon: "👤",
      isRead: true,
    },
    {
      id: 6,
      title: "Interview scheduled",
      message: "Check the vacancy for details",
      time: "4 days ago",
      icon: "〰",
      isRead: true,
    },
    {
      id: 7,
      title: "Account verified",
      message: "You can now publish vacancies",
      time: "1 week ago",
      icon: "👤",
      isRead: true,
    },
  ]);

  const filteredNotifications = notifications.filter((notification) => {
    if (filter === "unread") {
      return !notification.isRead;
    }
    return true;
  });

  const markAsRead = (id: number) => {
    setNotifications((previous) =>
      previous.map((notification) =>
        notification.id === id
          ? { ...notification, isRead: true }
          : notification
      )
    );
  };

  return (
    <div className="notifications-page">
      <div className="notifications-container">

        <div className="notifications-header">
          <h1>Notifications</h1>

          <div className="notification-filters">
            <button
              className={filter === "all" ? "filter-btn active" : "filter-btn"}
              onClick={() => setFilter("all")}
            >
              All
            </button>

            <button
              className={
                filter === "unread" ? "filter-btn active" : "filter-btn"
              }
              onClick={() => setFilter("unread")}
            >
              Unread
            </button>
          </div>
        </div>

        <div className="notification-list">
          {filteredNotifications.length > 0 ? (
            filteredNotifications.map((notification) => (
              <div
                className={
                  notification.isRead
                    ? "notification-card"
                    : "notification-card unread"
                }
                key={notification.id}
                onClick={() => markAsRead(notification.id)}
              >
                <div className="notification-icon">
                  {notification.icon}
                </div>

                <div className="notification-content">
                  <h3>{notification.title}</h3>
                  <p>{notification.message}</p>
                </div>

                <div className="notification-meta">
                  <span>{notification.time}</span>

                  {!notification.isRead && (
                    <span className="unread-dot"></span>
                  )}
                </div>
              </div>
            ))
          ) : (
            <div className="empty-notifications">
              No unread notifications
            </div>
          )}
        </div>

      </div>
    </div>
  );
}

export default Notifications;
