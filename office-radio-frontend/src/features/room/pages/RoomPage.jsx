import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useRoomSocket } from '../hooks/useRoomSocket';
import { addQueueItem, joinRoom } from '../api/roomApi';
import { ConnectionStatus } from '../roomTypes';
import ParticipantList from '../components/ParticipantList';
import QueueList from '../components/QueueList';
import AddSongForm from '../components/AddSongForm';
import RoomIdentityForm from '../components/RoomIdentityForm';
import { getCurrentParticipant, saveCurrentParticipant } from '../session';

function RoomPage() {
  const { roomId } = useParams();
  const navigate = useNavigate();
  const [currentParticipant, setCurrentParticipant] = useState(
    () => getCurrentParticipant(roomId),
  );
  const [identityError, setIdentityError] = useState('');
  const [joining, setJoining] = useState(false);
  const [queueError, setQueueError] = useState('');
  const [addingSong, setAddingSong] = useState(false);
  const { snapshot, status } = useRoomSocket(currentParticipant ? roomId : null);
  const participantName = currentParticipant?.displayName || 'Participant';

  async function handleRoomIdentitySubmit({ displayName }) {
    setJoining(true);
    setIdentityError('');

    try {
      const response = await joinRoom(roomId, { displayName });
      saveCurrentParticipant(roomId, response.currentParticipant);
      setCurrentParticipant(response.currentParticipant);
    } catch (error) {
      setIdentityError(error.message);
    } finally {
      setJoining(false);
    }
  }

  async function handleAddSong(request) {
    setAddingSong(true);
    setQueueError('');
    try {
      await addQueueItem(roomId, request);
    } catch (error) {
      setQueueError(error.message);
    } finally {
      setAddingSong(false);
    }
  }

  const statusLabel = status === ConnectionStatus.CONNECTED ? 'Live' : status;

  if (!currentParticipant) {
    return (
      <main className="app-shell room-shell identity-shell">
        <section className="identity-card">
          <p className="eyebrow">You’ve been invited</p>
          <h1>Join room <span>{roomId}</span></h1>
          <p className="description">Choose a display name to enter the shared queue.</p>
          <RoomIdentityForm onSubmit={handleRoomIdentitySubmit} disabled={joining} />
          {identityError && <p className="form-error" role="alert">{identityError}</p>}
          <button className="back-link" type="button" onClick={() => navigate('/')}>Back to home</button>
        </section>
      </main>
    );
  }

  return (
    <main className="app-shell room-shell">
      <div className="room-layout">
        <header className="room-header">
          <button className="brand-button" type="button" onClick={() => navigate('/')}>Office Radio</button>
          <div className="room-meta">
            <span className={`connection-pill ${status}`}><span className="status-dot" />{statusLabel}</span>
            <span className="room-code">Room <strong>{roomId}</strong></span>
            <div className="user-chip" title="Current participant">
              <span className="user-avatar">
                {participantName.charAt(0).toUpperCase()}
              </span>
              <span className="user-chip-copy">
                <strong>{participantName}</strong>
              </span>
            </div>
          </div>
        </header>

        {!snapshot && (
          <section className="room-loading panel">
            <span className="loading-spinner" />
            <h1>Joining the room…</h1>
            <p>Connecting everyone to the shared queue.</p>
          </section>
        )}

        {snapshot && (
          <>
            <section className="room-intro">
              <div>
                <p className="eyebrow">Shared session</p>
                <h1>What’s playing?</h1>
              </div>
              <span className="version-label">Sync v{snapshot.version}</span>
            </section>
            <div className="room-grid">
              <div className="main-column">
                <QueueList queue={snapshot.queue || []} />
                <div className="add-song-card">
                  <div><strong>Add to the queue</strong><span>Everyone in the room can contribute.</span></div>
                  <AddSongForm onSubmit={handleAddSong} disabled={addingSong || status !== ConnectionStatus.CONNECTED} />
                  {queueError && <p className="form-error" role="alert">{queueError}</p>}
                </div>
              </div>
              <aside><ParticipantList participants={snapshot.participants || []} hostId={snapshot.hostId} /></aside>
            </div>
          </>
        )}
      </div>
    </main>
  );
}

export default RoomPage;
