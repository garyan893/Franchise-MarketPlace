import React, { useEffect, useState } from 'react';
import { notificationAPI } from '../services/apiClient';

const NotificationBell = () => {
  const [open, setOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);

  const loadNotifications = async () => {
    try {
      const [listResponse, countResponse] = await Promise.all([
        notificationAPI.getNotifications(0, 8),
        notificationAPI.getUnreadCount(),
      ]);
      setNotifications(listResponse.data.data.content || []);
      setUnreadCount(countResponse.data.data.count || 0);
    } catch (err) {
      setNotifications([]);
    }
  };

  useEffect(() => {
    loadNotifications();
  }, []);

  const handleMarkRead = async (id) => {
    await notificationAPI.markAsRead(id);
    loadNotifications();
  };

  const handleReadAll = async () => {
    await notificationAPI.markAllAsRead();
    loadNotifications();
  };

  return (
    <div className="notification-wrap">
      <button type="button" className="notification-button" onClick={() => setOpen((value) => !value)}>
        <span>🔔</span>
        {unreadCount > 0 && <strong>{unreadCount}</strong>}
      </button>
      {open && (
        <div className="notification-menu">
          <div className="notification-menu-header">
            <span>Notifications</span>
            <button type="button" onClick={handleReadAll}>Read all</button>
          </div>
          {notifications.length === 0 ? (
            <p className="notification-empty">No notifications yet</p>
          ) : (
            notifications.map((notification) => (
              <button
                type="button"
                key={notification.id}
                className={`notification-item ${notification.isRead ? '' : 'unread'}`}
                onClick={() => handleMarkRead(notification.id)}
              >
                <span>{notification.message}</span>
                <small>{new Date(notification.createdAt).toLocaleString()}</small>
              </button>
            ))
          )}
        </div>
      )}
    </div>
  );
};

export default NotificationBell;
