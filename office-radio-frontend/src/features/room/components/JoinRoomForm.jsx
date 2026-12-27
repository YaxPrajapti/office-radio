import { useState } from "react";

function JoinRoomForm({ onSubmit, disabled = false }) {
  const [displayName, setDisplayName] = useState("");
  const [roomId, setRoomId] = useState("");

  const handleDisplayNameChange = (event) => {
    setDisplayName(event.target.value);
  };

  const handleRoomIdChange = (event) => {
    setRoomId(event.target.value);
  };

  const handleFormSubmit = (event) => {
    event.preventDefault();
    onSubmit({ roomId, displayName });
  };

  return (
    <form onSubmit={handleFormSubmit}>
      <label htmlFor="join-room-room-id">Room id</label>
      <input
        id="join-room-room-id"
        value={roomId}
        onChange={handleRoomIdChange}
        placeholder="Enter room ID"
        required
        disabled={disabled}
      />
      <label htmlFor="join-room-display-name">Display name</label>
      <input
        id="join-room-display-name"
        value={displayName}
        onChange={handleDisplayNameChange}
        placeholder="Enter your name"
        required
        disabled={disabled}
      />
      <button type="submit" disabled={disabled}>
        {disabled ? 'Joining…' : 'Join room'}
      </button>
    </form>
  );
}

export default JoinRoomForm;
