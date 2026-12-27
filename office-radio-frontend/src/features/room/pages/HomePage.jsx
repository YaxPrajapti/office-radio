import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import CreateRoomForm from '../components/CreateRoomForm';
import JoinRoomForm from '../components/JoinRoomForm';
import { createRoom, joinRoom } from '../api/roomApi';
import { saveCurrentParticipant } from '../session';

function HomePage() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const navigate = useNavigate();

  async function handleCreateRoom({ displayName }) {
    setLoading(true);
    setError(null);
    try {
      const room = await createRoom({ displayName });
      saveCurrentParticipant(room.roomId, room.currentParticipant);
      navigate(`/room/${room.roomId}`);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleJoinRoom({ roomId, displayName }) {
    setLoading(true);
    setError(null);
    try {
      const room = await joinRoom(roomId, { displayName });
      saveCurrentParticipant(room.roomId, room.currentParticipant);
      navigate(`/room/${room.roomId}`);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="app-shell home-shell">
      <section className="home-layout">
        <div className="home-intro">
          <p className="eyebrow">Office Radio</p>
          <h1>One room.<br /><em>Everyone’s</em> soundtrack.</h1>
          <p className="description">
            Create a shared listening room, invite your team, and build the queue together in real time.
          </p>
          <div className="feature-note"><span>✦</span> Live queue updates for everyone</div>
        </div>

        <div className="entry-card">
          <div className="entry-card-header">
            <span className="live-dot" />
            <span>Start listening</span>
          </div>
          <div className="form-section">
            <p className="form-kicker">New room</p>
            <h2>Create a room</h2>
            <CreateRoomForm onSubmit={handleCreateRoom} disabled={loading} />
          </div>
          <div className="form-divider"><span>or</span></div>
          <div className="form-section">
            <p className="form-kicker">Have an invite?</p>
            <h2>Join a room</h2>
            <JoinRoomForm onSubmit={handleJoinRoom} disabled={loading} />
          </div>
          {loading && <p className="form-status">Connecting you to the room…</p>}
          {error && <p className="form-error" role="alert">{error}</p>}
        </div>
      </section>
    </main>
  );
}

export default HomePage;
