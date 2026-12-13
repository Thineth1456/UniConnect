
import { useState } from "react";
import "./Reviews.css";

type Review = {
  id: number;
  reviewerName: string;
  rating: number;
  comment: string;
  date: string;
};

function Reviews() {
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState("");

  const [reviews, setReviews] = useState<Review[]>([
    {
      id: 1,
      reviewerName: "Kasun Silva",
      rating: 5,
      comment: "Very helpful and professional. Highly recommended!",
      date: "Dec 08, 2026",
    },
    {
      id: 2,
      reviewerName: "Amali Fernando",
      rating: 4,
      comment: "Good experience. Communication was clear.",
      date: "Dec 06, 2026",
    },
    {
      id: 3,
      reviewerName: "Ravindu Perera",
      rating: 5,
      comment: "Great experience working together.",
      date: "Dec 03, 2026",
    },
  ]);

  const averageRating =
    reviews.length > 0
      ? reviews.reduce((total, review) => total + review.rating, 0) /
        reviews.length
      : 0;

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    if (rating === 0) {
      alert("Please select a rating.");
      return;
    }

    if (!comment.trim()) {
      alert("Please write a comment.");
      return;
    }

    const newReview: Review = {
      id: Date.now(),
      reviewerName: "You",
      rating,
      comment: comment.trim(),
      date: new Date().toLocaleDateString(),
    };

    setReviews((previous) => [newReview, ...previous]);
    setRating(0);
    setComment("");
  };

  return (
    <div className="reviews-page">
      <div className="reviews-container">

        <div className="reviews-header">
          <h1>Reviews & Ratings</h1>
          <p>See what people say about this profile.</p>
        </div>

        <div className="rating-summary">
          <div className="average-rating">
            <h2>{averageRating.toFixed(1)}</h2>

            <div className="summary-stars">
              {"★".repeat(Math.round(averageRating))}
              {"☆".repeat(5 - Math.round(averageRating))}
            </div>

            <p>{reviews.length} reviews</p>
          </div>

          <div className="rating-description">
            <h3>Overall Rating</h3>
            <p>
              This rating is calculated from the reviews submitted
              by other users.
            </p>
          </div>
        </div>

        <form className="review-form" onSubmit={handleSubmit}>
          <h2>Write a Review</h2>
          <p>Share your experience with this user.</p>

          <label>Your Rating</label>

          <div className="rating-input">
            {[1, 2, 3, 4, 5].map((star) => (
              <button
                type="button"
                key={star}
                className={star <= rating ? "star selected" : "star"}
                onClick={() => setRating(star)}
                aria-label={`Rate ${star} out of 5`}
              >
                ★
              </button>
            ))}
          </div>

          <label>Your Comment</label>

          <textarea
            value={comment}
            onChange={(e) => setComment(e.target.value)}
            placeholder="Write your experience..."
            rows={4}
            maxLength={500}
            required
          />

          <button type="submit" className="submit-review-btn">
            Submit Review
          </button>
        </form>

        <div className="reviews-list-section">
          <h2>All Reviews</h2>

          <div className="reviews-list">
            {reviews.map((review) => (
              <div className="review-card" key={review.id}>
                <div className="review-card-header">
                  <div>
                    <h3>{review.reviewerName}</h3>
                    <span>{review.date}</span>
                  </div>

                  <div className="review-stars">
                    {"★".repeat(review.rating)}
                    {"☆".repeat(5 - review.rating)}
                  </div>
                </div>

                <p className="review-comment">{review.comment}</p>
              </div>
            ))}

            {reviews.length === 0 && (
              <div className="no-reviews">
                No reviews yet. Be the first to review!
              </div>
            )}
          </div>
        </div>

      </div>
    </div>
  );
}

export default Reviews;
