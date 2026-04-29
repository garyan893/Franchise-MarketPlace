// src/components/FranchiseDetail.jsx
import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate, useLocation } from 'react-router-dom';
import { franchiseAPI, applicationAPI, getAssetUrl } from '../services/apiClient';
import { useAuth } from '../context/AuthContext';
import Reviews from './Reviews';
import '../styles/FranchiseDetail.css';

const FranchiseDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const { user, isAuthenticated } = useAuth();
  const [franchise, setFranchise] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showApplyForm, setShowApplyForm] = useState(false);
  const [applicationData, setApplicationData] = useState({
    message: '',
    proposedInvestment: '',
  });

  const fetchFranchiseDetails = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await franchiseAPI.getFranchiseById(id);
      setFranchise(response.data.data);
    } catch (err) {
      setError('Failed to fetch franchise details');
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    fetchFranchiseDetails();
  }, [fetchFranchiseDetails]);

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    if (params.get('apply') === '1') {
      setShowApplyForm(true);
    }
  }, [location.search]);

  const handleApplySubmit = async (e) => {
    e.preventDefault();
    try {
      await applicationAPI.applyForFranchise(id, applicationData);
      alert('Application submitted successfully!');
      setShowApplyForm(false);
      navigate('/dashboard/applications');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit application');
    }
  };

  if (loading) {
    return <div className="loading">Loading franchise details...</div>;
  }

  if (error) {
    return <div className="alert alert-error">{error}</div>;
  }

  if (!franchise) {
    return <div className="alert alert-error">Franchise not found</div>;
  }

  return (
    <div className="franchise-detail-container">
      <div className="franchise-header">
        {franchise.images && franchise.images.length > 0 && (
          <div className="image-gallery">
            {franchise.images.map((image) => (
              <img
                key={image.id}
                src={getAssetUrl(image.imageUrl)}
                alt={franchise.title}
                className="franchise-image"
              />
            ))}
          </div>
        )}
      </div>

      <div className="franchise-content">
        <h1>{franchise.title}</h1>

        <div className="franchise-meta">
          <span className="category">{franchise.category}</span>
          <span className="rating">Rating: {(franchise.averageRating || franchise.rating || 0).toFixed(1)}/5</span>
        </div>

        <p className="description">{franchise.description}</p>

        <div className="details-grid">
          <div className="detail-item">
            <h3>Investment Range</h3>
            <p>${franchise.investmentMin.toLocaleString()} - ${franchise.investmentMax.toLocaleString()}</p>
          </div>

          <div className="detail-item">
            <h3>Expected ROI</h3>
            <p>{franchise.expectedROI}%</p>
          </div>

          <div className="detail-item">
            <h3>Location</h3>
            <p>
              {franchise.city}, {franchise.state}, {franchise.country}
            </p>
          </div>

          <div className="detail-item">
            <h3>Applications</h3>
            <p>{franchise.totalApplications}</p>
          </div>
        </div>

        {franchise.supportProvided && (
          <div className="section">
            <h2>Support Provided</h2>
            <p>{franchise.supportProvided}</p>
          </div>
        )}

        {franchise.requirements && (
          <div className="section">
            <h2>Requirements</h2>
            <p>{franchise.requirements}</p>
          </div>
        )}

        <div className="vendor-info">
          <h3>Vendor Information</h3>
          <p><strong>Name:</strong> {franchise.vendor.name}</p>
          <p><strong>Email:</strong> {franchise.vendor.email}</p>
          {franchise.vendor.phone && <p><strong>Phone:</strong> {franchise.vendor.phone}</p>}
        </div>

        {isAuthenticated && user?.role === 'ROLE_USER' && (
          <div className="action-section">
            {!showApplyForm ? (
              <button onClick={() => setShowApplyForm(true)} className="btn btn-primary btn-large">
                Apply for This Franchise
              </button>
            ) : (
              <form onSubmit={handleApplySubmit} className="apply-form">
                <h2>Apply for Franchise</h2>

                <div className="form-group">
                  <label>Message</label>
                  <textarea
                    value={applicationData.message}
                    onChange={(e) =>
                      setApplicationData({ ...applicationData, message: e.target.value })
                    }
                    placeholder="Tell us about yourself and why you're interested in this franchise"
                    rows="5"
                    required
                  />
                </div>

                <div className="form-group">
                  <label>Proposed Investment</label>
                  <input
                    type="number"
                    value={applicationData.proposedInvestment}
                    onChange={(e) =>
                      setApplicationData({
                        ...applicationData,
                        proposedInvestment: e.target.value,
                      })
                    }
                    placeholder="Amount you're willing to invest"
                    required
                  />
                </div>

                <div className="button-group">
                  <button type="submit" className="btn btn-primary">
                    Submit Application
                  </button>
                  <button
                    type="button"
                    onClick={() => setShowApplyForm(false)}
                    className="btn btn-secondary"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            )}
          </div>
        )}

        {!isAuthenticated && (
          <div className="alert alert-info">
            <p>Please <a href="/login">login</a> to apply for this franchise.</p>
          </div>
        )}

        <Reviews franchiseId={id} />
      </div>
    </div>
  );
};

export default FranchiseDetail;
