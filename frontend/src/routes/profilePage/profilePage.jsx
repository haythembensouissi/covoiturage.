import { useState, useEffect } from "react";
import { useCookies } from "react-cookie";
import Chat from "../../components/chat/Chat";
import List from "../../components/list/List";
import "./profilePage.scss";
import { Link } from "react-router-dom";

const BACKEND = import.meta.env.VITE_API_URL ?? "http://localhost:9090";

function ProfilePage() {
const [cookies] = useCookies(["token"]);
const [activeRide, setActiveRide] = useState(null);
const [rideLoading, setRideLoading] = useState(true);

  useEffect(() => {
    fetch(`${BACKEND}/api/rides/activeRide`, {
      headers: { Authorization: `Bearer ${cookies.token}` },
      credentials: "include",
    })
      .then((r) => {
        if (r.status === 204) return null;
        if (!r.ok) throw new Error("Failed to fetch active ride");
        return r.json();
      })
      .then(setActiveRide)
      .catch(console.error)
      .finally(() => setRideLoading(false));
  }, [cookies.token]);


  return (
    <div className="profilePage">
      <div className="details">
        <div className="wrapper">

          <div className="title">
            <h1>User Information</h1>
            <Link to="/profileupdate">
              <button>Update Profile</button>
            </Link>
            {cookies.role === "PASSENGER" && (
              <Link to="/reservations">
                <button>View Reservations</button>
              </Link>
            )}
          </div>

          <div className="info">
            <span>
              Avatar: <img src={cookies.image} alt="" />
            </span>
            <span>Username: <b>{cookies.username}</b></span>
            <span>E-mail: <b>{cookies.email}</b></span>
          </div>

          <div className="title">
            <h1>My List</h1>
            {cookies.role === "RIDER" && (
              <Link to="/addpost">
                <button>Create New Post</button>
              </Link>
            )}
          </div>

          <List />
        </div>
      </div>

      <div className="chatContainer">
        <div className="wrapper">
          {rideLoading ? (
            <p>Loading chat...</p>
          ) : activeRide ? (
            <Chat
              rideId={activeRide.rideId}
              otherUsername={activeRide.otherUsername}
              otherUserImage={activeRide.otherUserImage}
            />
          ) : (
            <p>No active ride — chat will appear here once you have one.</p>
          )}
        </div>
      </div>

    </div>
  );
}

export default ProfilePage;