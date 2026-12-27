import { useState } from 'react';

function RoomIdentityForm({ onSubmit, disabled = false }) {
  const [displayName, setDisplayName] = useState('');

  function handleSubmit(event) {
    event.preventDefault();
    onSubmit({ displayName });
  }

  return (
    <form className="identity-form" onSubmit={handleSubmit}>
      <label htmlFor="room-display-name">How should we call you?</label>
      <input
        id="room-display-name"
        value={displayName}
        onChange={(event) => setDisplayName(event.target.value)}
        placeholder="Enter your display name"
        autoFocus
        required
        disabled={disabled}
      />
      <button type="submit" disabled={disabled}>
        {disabled ? 'Joining…' : 'Join room'}
      </button>
    </form>
  );
}

export default RoomIdentityForm;
