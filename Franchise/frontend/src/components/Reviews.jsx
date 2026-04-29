import React, { useEffect, useState } from 'react';
import { reviewAPI } from '../services/apiClient';
import { useAuth } from '../context/AuthContext';

const Reviews = ({ franchiseId }) => {
  const { isAuthenticated, user } = useAuth();
  const [reviews, setReviews] = useState([]);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [error, setError] = useState('');

  const loadReviews = async () => {
    try {
      const response = await reviewAPI.getReviews(franchiseId, 0, 10);
      setReviews(response.data.data.content || []);
    } catch (err) {
      setError('Failed to load reviews');
    }
  };

  useEffect(() => {
    loadReviews();
  }, [franchiseId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await reviewAPI.createReview({ franchiseId: Number(franchiseId), rating: Number(rating), comment });
      setComment('');
      setRating(5);
      loadReviews();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add review');
    }
  };

  return (
    <section className="reviews-section">
      <h2>Reviews</h2>
      {error && <div className="alert alert-error">{error}</div>}
      {isAuthenticated && user?.role === 'ROLE_USER' && (
        <form className="review-form" onSubmit={handleSubmit}>
          <div className="star-picker">
            {[1, 2, 3, 4, 5].map((star) => (
              <button
                type="button"
                key={star}
                className={star <= rating ? 'active' : ''}
                onClick={() => setRating(star)}
              >
                ★
              </button>
            ))}
          </div>
          <textarea
            value={comment}
            onChange={(e) => setComment(e.target.value)}
            placeholder="Share your experience or opinion"
            rows="3"
          />
          <button type="submit" className="btn btn-primary">Post Review</button>
        </form>
      )}
      <div className="reviews-list">
        {reviews.length === 0 ? (
          <p>No reviews yet</p>
        ) : (
          reviews.map((review) => (
            <div key={review.id} className="review-item">
              <div>
                <strong>{review.user?.name || 'User'}</strong>
                <span>{'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}</span>
              </div>
              <p>{review.comment}</p>
            </div>
          ))
        )}
      </div>
    </section>
  );
};

export default Reviews;
