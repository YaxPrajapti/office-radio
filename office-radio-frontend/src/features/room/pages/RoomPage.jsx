import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useRoomSocket } from '../hooks/useRoomSocket';
import { addQueueItem } from '../api/roomApi';
import { ConnectionStatus } from '../roomTypes';
import ParticipantList from '../components/ParticipantList';
import QueueList from '../components/QueueList';
import AddSongForm from '../components/AddSongForm';

function RoomPage() {
  const { roomId } = useParams();
  const { snapshot, status } = useRoomSocket(roomId);
  const navigate = useNavigate();
  const [queueError, setQueueError] = useState('');
  const [addingSong, setAddingSong] = useState(false);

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

  return (
    <main className="app-shell room-shell">
      <div className="room-layout">
        <header className="room-header">
          <button className="brand-button" type="button" onClick={() => navigate('/')}>Office Radio</button>
          <div className="room-meta">
            <span className={`connection-pill ${status}`}><span className="status-dot" />{statusLabel}</span>
            <span className="room-code">Room <strong>{roomId}</strong></span>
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
