import { useState } from 'react';

function AddSongForm({ onSubmit, disabled = false }) {
  const [youtubeUrl, setYoutubeUrl] = useState('');

  function handleSubmit(event) {
    event.preventDefault();
    onSubmit({ youtubeUrl });
    setYoutubeUrl('');
  }

  return (
    <form className="add-song-form" onSubmit={handleSubmit}>
      <input
        aria-label="YouTube URL"
        type="url"
        value={youtubeUrl}
        onChange={(event) => setYoutubeUrl(event.target.value)}
        placeholder="Paste a YouTube link"
        required
        disabled={disabled}
      />
      <button type="submit" disabled={disabled}>
        Add song
      </button>
    </form>
  );
}

export default AddSongForm;
