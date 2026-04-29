// src/components/Home.jsx
import React, { useState, useEffect } from 'react';
import { favoriteAPI, franchiseAPI, getAssetUrl } from '../services/apiClient';
import { useAuth } from '../context/AuthContext';
import { useFieldOptions } from '../hooks/useFieldOptions';
import { INDIA_STATES, getCitiesForState } from '../data/indiaLocations';
import '../styles/Home.css';

const Home = () => {
  const [franchises, setFranchises] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filters, setFilters] = useState({
    keyword: '',
    category: '',
    city: '',
    state: '',
    minInvestment: '',
    maxInvestment: '',
    sort: '',
  });
  const [savedIds, setSavedIds] = useState(new Set());
  const { isAuthenticated } = useAuth();
  const { options: categoryOptions = [] } = useFieldOptions('category');
  const cityOptions = getCitiesForState(filters.state);

  useEffect(() => {
    const loadFavorites = async () => {
      if (!isAuthenticated) {
        setSavedIds(new Set());
        return;
      }
      try {
        const response = await favoriteAPI.getFavorites(0, 100);
        setSavedIds(new Set((response.data.data.content || []).map((favorite) => favorite.franchise.id)));
      } catch (err) {
        setSavedIds(new Set());
      }
    };

    loadFavorites();
  }, [isAuthenticated]);

  useEffect(() => {
    const fetchFranchises = async () => {
      setLoading(true);
      setError('');
      try {
        const response = await franchiseAPI.getAllFranchises(page, 10);
        setFranchises(response.data.data.content);
        setTotalPages(response.data.data.totalPages);
      } catch (err) {
        setError('Failed to fetch franchises');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchFranchises();
  }, [page]);

  const handleSearch = async (e) => {
    e.preventDefault();
    setLoading(true);
    setPage(0);
    try {
      const response = await franchiseAPI.searchFranchises(filters, 0, 10);
      setFranchises(response.data.data.content);
      setTotalPages(response.data.data.totalPages);
    } catch (err) {
      setError('Search failed');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilters((prev) => ({
      ...prev,
      [name]: value,
      ...(name === 'state' ? { city: '' } : {}),
    }));
  };

  const handleToggleFavorite = async (franchiseId) => {
    if (savedIds.has(franchiseId)) {
      await favoriteAPI.removeFavorite(franchiseId);
      setSavedIds((prev) => {
        const next = new Set(prev);
        next.delete(franchiseId);
        return next;
      });
    } else {
      await favoriteAPI.addFavorite(franchiseId);
      setSavedIds((prev) => new Set(prev).add(franchiseId));
    }
  };

  return (
    <div className="home-container">
      <section className="hero">
        <h1>Discover Your Perfect Franchise Opportunity</h1>
        <p>Explore thousands of franchise opportunities and start your business journey today</p>
      </section>

      <section className="search-section">
        <form onSubmit={handleSearch} className="search-form">
          <div className="form-row">
            <div className="form-group">
              <input
                type="text"
                name="keyword"
                placeholder="Search by franchise name"
                value={filters.keyword}
                onChange={handleFilterChange}
              />
            </div>
            <div className="form-group">
              <select
                name="category"
                value={filters.category}
                onChange={handleFilterChange}
              >
                <option value="">All Categories</option>
                {categoryOptions.map((category) => (
                  <option key={category.id || category.value} value={category.value}>
                    {category.value}
                  </option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <select
                name="state"
                value={filters.state}
                onChange={handleFilterChange}
              >
                <option value="">All States</option>
                {INDIA_STATES.map((state) => (
                  <option key={state} value={state}>
                    {state}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <select
                name="city"
                value={filters.city}
                onChange={handleFilterChange}
              >
                <option value="">All Cities</option>
                {cityOptions.map((city) => (
                  <option key={city} value={city}>
                    {city}
                  </option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <input
                type="number"
                name="minInvestment"
                placeholder="Minimum Investment"
                value={filters.minInvestment}
                onChange={handleFilterChange}
              />
            </div>
            <div className="form-group">
              <input
                type="number"
                name="maxInvestment"
                placeholder="Maximum Investment"
                value={filters.maxInvestment}
                onChange={handleFilterChange}
              />
            </div>
            <button type="submit" className="btn btn-primary">
              Search
            </button>
          </div>
          <div className="form-row compact-row">
            <div className="form-group">
              <select name="sort" value={filters.sort} onChange={handleFilterChange}>
                <option value="">Newest First</option>
                <option value="investment_asc">Investment low to high</option>
                <option value="roi_desc">ROI high to low</option>
              </select>
            </div>
          </div>
        </form>
      </section>

      {error && <div className="alert alert-error">{error}</div>}

      <section className="franchises-section">
        {loading ? (
          <div className="loading">Loading franchises...</div>
        ) : franchises.length === 0 ? (
          <div className="no-data">No franchises found</div>
        ) : (
          <>
            <div className="franchises-grid">
              {franchises.map((franchise) => (
                <div key={franchise.id} className="franchise-card">
                  <div className="card-header">
                    {franchise.images && franchise.images.length > 0 && (
                      <img
                        src={getAssetUrl(franchise.images[0].imageUrl)}
                        alt={franchise.title}
                        className="card-image"
                      />
                    )}
                  </div>
                  <div className="card-body">
                    <h3>{franchise.title}</h3>
                    <p className="category">{franchise.category}</p>
                    <p className="rating-line">
                      ★ {(franchise.averageRating || franchise.rating || 0).toFixed(1)}
                      <span> ({franchise.reviewCount || 0} reviews)</span>
                    </p>
                    <p className="description">{franchise.description?.substring(0, 100)}...</p>
                    
                    <div className="franchise-details">
                      <div className="detail">
                        <span className="label">Investment:</span>
                        <span className="value">
                          ${franchise.investmentMin} - ${franchise.investmentMax}
                        </span>
                      </div>
                      <div className="detail">
                        <span className="label">ROI:</span>
                        <span className="value">{franchise.expectedROI}%</span>
                      </div>
                      <div className="detail">
                        <span className="label">Location:</span>
                        <span className="value">
                          {franchise.city}, {franchise.state}
                        </span>
                      </div>
                    </div>
                  </div>
                  <div className="card-footer">
                    <a href={`/franchise/${franchise.id}`} className="btn btn-secondary">
                      View Details
                    </a>
                    {isAuthenticated && (
                      <button
                        type="button"
                        className={`btn ${savedIds.has(franchise.id) ? 'btn-secondary' : 'btn-primary'}`}
                        onClick={() => handleToggleFavorite(franchise.id)}
                      >
                        {savedIds.has(franchise.id) ? '♥ Saved' : '♡ Save'}
                      </button>
                    )}
                    {isAuthenticated && (
                      <a href={`/franchise/${franchise.id}?apply=1`} className="btn btn-primary">
                        Apply Now
                      </a>
                    )}
                  </div>
                </div>
              ))}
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
      </section>
    </div>
  );
};

export default Home;
