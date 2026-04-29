import React, { useEffect, useState } from 'react';
import { favoriteAPI, getAssetUrl } from '../services/apiClient';
import '../styles/Home.css';

const MyFavorites = () => {
  const [favorites, setFavorites] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadFavorites = async () => {
    setLoading(true);
    try {
      const response = await favoriteAPI.getFavorites(0, 50);
      setFavorites(response.data.data.content || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadFavorites();
  }, []);

  const handleRemove = async (franchiseId) => {
    await favoriteAPI.removeFavorite(franchiseId);
    loadFavorites();
  };

  return (
    <div className="home-container">
      <section className="franchises-section">
        <h1>My Favorites</h1>
        {loading ? (
          <div className="loading">Loading favorites...</div>
        ) : favorites.length === 0 ? (
          <div className="no-data">No saved franchises yet</div>
        ) : (
          <div className="franchises-grid">
            {favorites.map(({ franchise }) => (
              <div key={franchise.id} className="franchise-card">
                <div className="card-header">
                  {franchise.images?.[0] && (
                    <img src={getAssetUrl(franchise.images[0].imageUrl)} alt={franchise.title} className="card-image" />
                  )}
                </div>
                <div className="card-body">
                  <h3>{franchise.title}</h3>
                  <p className="category">{franchise.category}</p>
                  <p className="description">{franchise.description?.substring(0, 120)}...</p>
                  <p className="rating-line">★ {(franchise.averageRating || franchise.rating || 0).toFixed(1)}</p>
                </div>
                <div className="card-footer">
                  <a href={`/franchise/${franchise.id}`} className="btn btn-secondary">View Details</a>
                  <button type="button" className="btn btn-danger" onClick={() => handleRemove(franchise.id)}>Remove</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
};

export default MyFavorites;
