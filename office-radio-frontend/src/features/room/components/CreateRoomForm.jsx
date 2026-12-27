import { useState } from "react";

function CreateRoomForm({ onSubmit, disabled = false }) {
  const [displayName, setDisplayName] = useState("");
  const handleDisplayNameChange = (event) => {
    setDisplayName(event.target.value);
  };

  const handleFormSubmit = (event) => {
    event.preventDefault();
    onSubmit({ displayName });
  };

  return (
    <form onSubmit={handleFormSubmit}>
      <label htmlFor="create-room-display-name">Display name</label>
      <input
        id="create-room-display-name"
        value={displayName}
        onChange={handleDisplayNameChange}
        placeholder="Enter your name"
        required
        disabled={disabled}
      />
      <button type="submit" disabled={disabled}>
        {disabled ? 'Creating…' : 'Create room'}
      </button>
    </form>
  );
}

export default CreateRoomForm;
