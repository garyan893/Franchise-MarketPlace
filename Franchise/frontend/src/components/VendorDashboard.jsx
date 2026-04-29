// src/components/VendorDashboard.jsx
import React, { useState, useEffect, useCallback } from 'react';
import { franchiseAPI, applicationAPI, getAssetUrl } from '../services/apiClient';
import { useFieldOptions } from '../hooks/useFieldOptions';
import { INDIA_STATES, getCitiesForState } from '../data/indiaLocations';
import '../styles/Dashboard.css';

const VendorDashboard = ({ initialShowCreateForm = false }) => {
  const [activeTab, setActiveTab] = useState('franchises');
  const [franchises, setFranchises] = useState([]);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showCreateForm, setShowCreateForm] = useState(initialShowCreateForm);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [uploadingImage, setUploadingImage] = useState(false);
  const [imageFiles, setImageFiles] = useState([]);
  const [editingFranchise, setEditingFranchise] = useState(null);

  const { options: categoryOptions = [] } = useFieldOptions('category');
  const getOptionValue = (option) => (typeof option === 'string' ? option : option.value);

  const emptyFranchise = {
    title: '',
    description: '',
    category: '',
    investmentMin: '',
    investmentMax: '',
    expectedROI: '',
    city: '',
    state: '',
    country: 'India',
    supportProvided: '',
    requirements: '',
  };

  const [newFranchise, setNewFranchise] = useState(emptyFranchise);
  const cityOptions = getCitiesForState(newFranchise.state);
  const existingImageCount = editingFranchise?.images?.length || 0;
  const remainingImageSlots = 10 - existingImageCount;

  const fetchVendorFranchises = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await franchiseAPI.getVendorFranchises(page, 10);
      setFranchises(response.data.data.content);
      setTotalPages(response.data.data.totalPages);
    } catch (err) {
      setError('Failed to fetch franchises');
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [page]);

  const fetchVendorApplications = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await applicationAPI.getVendorApplications(page, 10);
      setApplications(response.data.data.content);
      setTotalPages(response.data.data.totalPages);
    } catch (err) {
      setError('Failed to fetch applications');
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [page]);

  useEffect(() => {
    if (activeTab === 'franchises') {
      fetchVendorFranchises();
    } else {
      fetchVendorApplications();
    }
  }, [activeTab, fetchVendorApplications, fetchVendorFranchises]);

  const uploadImages = async (franchiseId, files) => {
    for (const file of files) {
      await franchiseAPI.uploadFranchiseImage(franchiseId, file);
    }
  };

  const handleSaveFranchise = async (e) => {
    e.preventDefault();
    setError('');

    if (!editingFranchise && imageFiles.length === 0) {
      setError('Please add at least one image for this franchise');
      return;
    }

    if (imageFiles.length > remainingImageSlots) {
      setError(`You can add only ${remainingImageSlots} more image${remainingImageSlots === 1 ? '' : 's'} to this franchise`);
      return;
    }

    setUploadingImage(true);
    try {
      if (editingFranchise) {
        await franchiseAPI.updateFranchise(editingFranchise.id, newFranchise);
        if (imageFiles.length > 0) {
          await uploadImages(editingFranchise.id, imageFiles);
        }
        alert('Franchise updated successfully!');
      } else {
        const response = await franchiseAPI.createFranchise(newFranchise);
        const franchiseId = response.data?.data?.id;
        await uploadImages(franchiseId, imageFiles);
        alert('Franchise created successfully!');
      }

      setShowCreateForm(false);
      resetForm();
      fetchVendorFranchises();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save franchise');
    } finally {
      setUploadingImage(false);
    }
  };

  const resetForm = () => {
    setNewFranchise(emptyFranchise);
    setImageFiles([]);
    setEditingFranchise(null);
  };

  const handleEditFranchise = (franchise) => {
    setEditingFranchise(franchise);
    setNewFranchise({
      title: franchise.title || '',
      description: franchise.description || '',
      category: franchise.category || '',
      investmentMin: franchise.investmentMin || '',
      investmentMax: franchise.investmentMax || '',
      expectedROI: franchise.expectedROI || '',
      city: franchise.city || '',
      state: franchise.state || '',
      country: franchise.country || 'India',
      supportProvided: franchise.supportProvided || '',
      requirements: franchise.requirements || '',
    });
    setImageFiles([]);
    setShowCreateForm(true);
    setActiveTab('franchises');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelForm = () => {
    setShowCreateForm(false);
    resetForm();
  };

  const handleImageSelection = (e) => {
    const files = Array.from(e.target.files || []);
    setImageFiles(files.slice(0, Math.max(0, remainingImageSlots)));
  };

  const handleDeleteFranchise = async (franchiseId) => {
    if (window.confirm('Are you sure you want to delete this franchise?')) {
      try {
        await franchiseAPI.deleteFranchise(franchiseId);
        alert('Franchise deleted successfully!');
        fetchVendorFranchises();
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to delete franchise');
      }
    }
  };

  const handleApproveApplication = async (applicationId) => {
    try {
      await applicationAPI.updateStatus(applicationId, 'APPROVED');
      alert('Application approved!');
      fetchVendorApplications();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to approve application');
    }
  };

  const handleRejectApplication = async (applicationId) => {
    const comment = prompt('Enter rejection reason:');
    if (comment !== null) {
      try {
        await applicationAPI.updateStatus(applicationId, 'REJECTED', comment);
        alert('Application rejected!');
        fetchVendorApplications();
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to reject application');
      }
    }
  };

  const handleMarkUnderReview = async (applicationId) => {
    try {
      await applicationAPI.updateStatus(applicationId, 'UNDER_REVIEW');
      fetchVendorApplications();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update application');
    }
  };

  return (
    <div className="dashboard-container">
      <h1>Vendor Dashboard</h1>

      <div className="tabs">
        <button
          className={`tab ${activeTab === 'franchises' ? 'active' : ''}`}
          onClick={() => {
            setActiveTab('franchises');
            setPage(0);
          }}
        >
          My Franchises
        </button>
        <button
          className={`tab ${activeTab === 'applications' ? 'active' : ''}`}
          onClick={() => {
            setActiveTab('applications');
            setPage(0);
          }}
        >
          Applications Received
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {activeTab === 'franchises' && (
        <>
          {!showCreateForm ? (
            <button onClick={() => setShowCreateForm(true)} className="btn btn-primary">
              Create New Franchise
            </button>
          ) : (
            <form onSubmit={handleSaveFranchise} className="create-form">
              <h2>{editingFranchise ? 'Edit Franchise' : 'Create New Franchise'}</h2>

              <div className="form-row">
                <div className="form-group">
                  <label>Title *</label>
                  <input
                    type="text"
                    value={newFranchise.title}
                    onChange={(e) => setNewFranchise({ ...newFranchise, title: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Category *</label>
                  <select
                    value={newFranchise.category}
                    onChange={(e) => setNewFranchise({ ...newFranchise, category: e.target.value })}
                    required
                  >
                    <option value="">Select a category</option>
                    {categoryOptions.map((option) => (
                      <option key={option.id || option.value || option} value={getOptionValue(option)}>
                        {getOptionValue(option)}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="form-group">
                <label>Description</label>
                <textarea
                  value={newFranchise.description}
                  onChange={(e) => setNewFranchise({ ...newFranchise, description: e.target.value })}
                  rows="4"
                />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Min Investment *</label>
                  <input
                    type="number"
                    value={newFranchise.investmentMin}
                    onChange={(e) => setNewFranchise({ ...newFranchise, investmentMin: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Max Investment *</label>
                  <input
                    type="number"
                    value={newFranchise.investmentMax}
                    onChange={(e) => setNewFranchise({ ...newFranchise, investmentMax: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Expected ROI (%)</label>
                  <input
                    type="number"
                    value={newFranchise.expectedROI}
                    onChange={(e) => setNewFranchise({ ...newFranchise, expectedROI: e.target.value })}
                  />
                </div>
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>City *</label>
                  <select
                    value={newFranchise.city}
                    onChange={(e) => setNewFranchise({ ...newFranchise, city: e.target.value })}
                    required
                  >
                    <option value="">Select a city</option>
                    {cityOptions.map((option) => (
                      <option key={option} value={option}>
                        {option}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="form-group">
                  <label>State *</label>
                  <select
                    value={newFranchise.state}
                    onChange={(e) => setNewFranchise({ ...newFranchise, state: e.target.value, city: '' })}
                    required
                  >
                    <option value="">Select a state</option>
                    {INDIA_STATES.map((option) => (
                      <option key={option} value={option}>
                        {option}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="form-group">
                  <label>Country *</label>
                  <input
                    type="text"
                    value={newFranchise.country}
                    onChange={(e) => setNewFranchise({ ...newFranchise, country: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div className="form-group">
                <label>Support Provided</label>
                <textarea
                  value={newFranchise.supportProvided}
                  onChange={(e) => setNewFranchise({ ...newFranchise, supportProvided: e.target.value })}
                  rows="3"
                />
              </div>

              <div className="form-group">
                <label>Requirements</label>
                <textarea
                  value={newFranchise.requirements}
                  onChange={(e) => setNewFranchise({ ...newFranchise, requirements: e.target.value })}
                  rows="3"
                />
              </div>

              <div className="form-group image-picker">
                <label>
                  Franchise Images {!editingFranchise && '*'}
                  <span>{editingFranchise ? ` ${existingImageCount}/10 uploaded` : ' 1 to 10 images required'}</span>
                </label>
                {editingFranchise?.images?.length > 0 && (
                  <div className="image-preview-grid">
                    {editingFranchise.images.map((image) => (
                      <img
                        key={image.id}
                        src={getAssetUrl(image.imageUrl)}
                        alt={editingFranchise.title}
                      />
                    ))}
                  </div>
                )}
                <input
                  type="file"
                  accept="image/*"
                  multiple
                  onChange={handleImageSelection}
                  disabled={uploadingImage || remainingImageSlots <= 0}
                  required={!editingFranchise}
                />
                <p className="field-hint">
                  {remainingImageSlots > 0
                    ? `${imageFiles.length} selected. You can add ${remainingImageSlots} more image${remainingImageSlots === 1 ? '' : 's'}.`
                    : 'This franchise already has the maximum of 10 images.'}
                </p>
              </div>

              <div className="button-group">
                <button type="submit" className="btn btn-primary" disabled={uploadingImage}>
                  {uploadingImage ? 'Saving...' : editingFranchise ? 'Save Changes' : 'Create Franchise'}
                </button>
                <button
                  type="button"
                  onClick={handleCancelForm}
                  className="btn btn-secondary"
                  disabled={uploadingImage}
                >
                  Cancel
                </button>
              </div>
            </form>
          )}

          {loading ? (
            <div className="loading">Loading franchises...</div>
          ) : franchises.length === 0 ? (
            <div className="no-data">No franchises found</div>
          ) : (
            <>
              <div className="franchises-table">
                <table>
                  <thead>
                    <tr>
                      <th>Title</th>
                      <th>Category</th>
                      <th>Investment Range</th>
                      <th>Images</th>
                      <th>Applications</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {franchises.map((franchise) => (
                      <tr key={franchise.id}>
                        <td>{franchise.title}</td>
                        <td>{franchise.category}</td>
                        <td>
                          ${franchise.investmentMin} - ${franchise.investmentMax}
                        </td>
                        <td>{franchise.images?.length || 0}/10</td>
                        <td>{franchise.totalApplications}</td>
                        <td>
                          <a href={`/franchise/${franchise.id}`} className="btn btn-sm">
                            View
                          </a>
                          <button
                            onClick={() => handleEditFranchise(franchise)}
                            className="btn btn-sm btn-edit"
                          >
                            Edit
                          </button>
                          <button
                            onClick={() => handleDeleteFranchise(franchise.id)}
                            className="btn btn-sm btn-danger"
                          >
                            Delete
                          </button>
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
                  Page {page + 1} of {totalPages || 1}
                </span>
                <button
                  onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
                  disabled={totalPages === 0 || page >= totalPages - 1}
                  className="btn"
                >
                  Next
                </button>
              </div>
            </>
          )}
        </>
      )}

      {activeTab === 'applications' && (
        <>
          {loading ? (
            <div className="loading">Loading applications...</div>
          ) : applications.length === 0 ? (
            <div className="no-data">No applications found</div>
          ) : (
            <>
              <div className="applications-detailed-table">
                <table>
                  <thead>
                    <tr>
                      <th>Applicant</th>
                      <th>Franchise</th>
                      <th>Investment</th>
                      <th>Status</th>
                      <th>Message</th>
                      <th>Applied Date</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {applications.map((application) => (
                      <tr key={application.id}>
                        <td>{application.applicant.name}</td>
                        <td>{application.franchise.title}</td>
                        <td>${application.proposedInvestment}</td>
                        <td>
                          <span className={`badge badge-${application.status.toLowerCase()}`}>
                            {application.status.replace('_', ' ')}
                          </span>
                        </td>
                        <td>{application.message?.substring(0, 50)}...</td>
                        <td>{new Date(application.appliedAt).toLocaleDateString()}</td>
                        <td>
                          {['PENDING', 'APPLIED', 'UNDER_REVIEW'].includes(application.status) && (
                            <>
                              {application.status !== 'UNDER_REVIEW' && (
                                <button
                                  onClick={() => handleMarkUnderReview(application.id)}
                                  className="btn btn-sm btn-edit"
                                >
                                  Review
                                </button>
                              )}
                              <button
                                onClick={() => handleApproveApplication(application.id)}
                                className="btn btn-sm btn-success"
                              >
                                Approve
                              </button>
                              <button
                                onClick={() => handleRejectApplication(application.id)}
                                className="btn btn-sm btn-danger"
                              >
                                Reject
                              </button>
                            </>
                          )}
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
                  Page {page + 1} of {totalPages || 1}
                </span>
                <button
                  onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
                  disabled={totalPages === 0 || page >= totalPages - 1}
                  className="btn"
                >
                  Next
                </button>
              </div>
            </>
          )}
        </>
      )}
    </div>
  );
};

export default VendorDashboard;
