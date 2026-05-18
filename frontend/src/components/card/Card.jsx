import { useState } from "react";
import { Link } from "react-router-dom";
import "./card.scss";
import Review from "../Review/Review";
import { useCookies } from "react-cookie";
import DeleteIcon from '@mui/icons-material/Delete';

function Card({ item }) {
  const [showReviewBox, setShowReviewBox] = useState(false);
  const [cookies] = useCookies();

  const handleChatClick = () => {
    setShowReviewBox(!showReviewBox);
  };

  const handleDelete = (id) => {
    fetch(`http://localhost:9090/api/rides/deleteRide/${id}`, {
      method: "DELETE",
    });
  };

  return (
    <div>
      {item.availableSeats > 0 && (
        <div className="card">
          <Link to={`/singlepage/${item.idRide}`} className="imageContainer">
            <img
              src="https://agirpourlatransition.ademe.fr/particuliers/sites/default/files/styles/850x510/public/2023-02/covoiturage-bonnes-raisons.jpg?itok=k3o-2Kya"
              alt=""
            />
          </Link>
          <div className="textContainer">
            <h2 className="title">
              <Link to={`/${item.idRide}`}>{item.destination}</Link>
            </h2>
            <p className="address">
              <img src="/pin.png" alt="" />
              <span>{item.departureLocation}</span>
            </p>
            <p className="price">$ {item.pricePerSeat}</p>
            <div className="bottom">
              <div className="features">
                <div className="feature">
                  <span>{item.restrictions}</span>
                </div>
                <div className="feature">
                  <span>{item.availableSeats} seats available</span>
                </div>
                {cookies.role === "PASSENGER" && (
                  <Link to={`/reservation/${item.idRide}`} className="profile">
                    <span>Make a reservation</span>
                  </Link>
                )}
              </div>
              <div className="icons">
                {cookies.role === "RIDER" && (
                  <i onClick={() => handleDelete(item.idRide)}>
                    <DeleteIcon />
                  </i>
                )}
                <div className="icon" onClick={handleChatClick}>
                  <img src="/chat.png" alt="" />
                </div>
              </div>
            </div>
            {showReviewBox && <Review itemId={item.idRide} />}
          </div>
        </div>
      )}
    </div>
  );
}

export default Card;