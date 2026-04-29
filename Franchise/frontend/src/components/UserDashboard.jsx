// src/components/UserDashboard.jsx
import React, { useState, useEffect } from 'react';
import { applicationAPI } from '../services/apiClient';
import StatusTimeline from './StatusTimeline';
import '../styles/Dashboard.css';

const UserDashboard = () => {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filterStatus, setFilterStatus] = useState('');

  useEffect(() => {
    const fetchUserApplications = async () => {
      setLoading(true);
      setError('');
      try {
        const response = await applicationAPI.getMyApplications(page, 10);
        let applications = response.data.data.content;
        
        if (filterStatus) {
          applications = applications.filter((app) => app.status === filterStatus);
        }
        
        setApplications(applications);
        setTotalPages(response.data.data.totalPages);
      } catch (err) {
        setError('Failed to fetch applications');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchUserApplications();
  }, [page, filterStatus]);

  const getStatusBadgeClass = (status) => {
    switch (status) {
      case 'APPROVED':
        return 'badge badge-success';
      case 'REJECTED':
        return 'badge badge-danger';
      case 'UNDER_REVIEW':
        return 'badge badge-info';
      case 'APPLIED':
      case 'PENDING':
        return 'badge badge-warning';
      default:
        return 'badge';
    }
  };

  return (
    <div className="dashboard-container">
      <h1>My Franchise Applications</h1>

      <div className="dashboard-filters">
        <select
          value={filterStatus}
          onChange={(e) => {
            setFilterStatus(e.target.value);
            setPage(0);
          }}
          className="filter-select"
        >
          <option value="">All Applications</option>
          <option value="PENDING">Pending</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="loading">Loading applications...</div>
      ) : applications.length === 0 ? (
        <div className="no-data">No applications found</div>
      ) : (
        <>
          <div className="applications-table">
            <table>
              <thead>
                <tr>
                  <th>Franchise</th>
                  <th>Category</th>
                  <th>Investment</th>
                  <th>Applied Date</th>
                  <th>Status</th>
                  <th>Timeline</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((application) => (
                  <tr key={application.id}>
                    <td>
                      <strong>{application.franchise.title}</strong>
                    </td>
                    <td>{application.franchise.category}</td>
                    <td>${application.proposedInvestment}</td>
                    <td>{new Date(application.appliedAt).toLocaleDateString()}</td>
                    <td>
                      <span className={getStatusBadgeClass(application.status)}>
                        {application.status.replace('_', ' ')}
                      </span>
                    </td>
                    <td><StatusTimeline status={application.status} /></td>
                    <td>
                      <a href={`/franchise/${application.franchise.id}`} className="btn btn-sm">
                        View
                      </a>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="pagination">
            <button
              onClick={() => setPage(Math.max(0, page - 1))}
              disabled={page === 0}
              className="btn"
            >
              Previous
            </button>
            <span>
              Page {page + 1} of {totalPages}
            </span>
            <button
              onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
              disabled={page === totalPages - 1}
              className="btn"
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
};

export default UserDashboard;
