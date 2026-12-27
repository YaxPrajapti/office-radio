function App() {
  return (
    <main className="app-shell">
      <section className="welcome-card">
        <p className="eyebrow">Office Radio</p>
        <h1>Shared music for the room.</h1>
        <p className="description">
          Create a room or join one with an invite code. Room playback and
          participants will appear here.
        </p>
        <div className="actions">
          <button type="button">Create room</button>
          <button type="button" className="secondary">Join room</button>
        </div>
      </section>
    </main>
  );
}

export default App;
