function ParticipantList({ participants, hostId }) {
  return (
    <section className="panel participants-panel">
      <div className="panel-heading">
        <div>
          <p className="section-kicker">The room</p>
          <h2>Participants</h2>
        </div>
        <span className="count-pill">{participants.length}</span>
      </div>

      <ul className="participant-list">
        {participants.map((participant) => (
          <li className="participant-row" key={participant.id}>
            <span className="avatar">{participant.displayName.charAt(0).toUpperCase()}</span>
            <span className="participant-name">{participant.displayName}</span>
            {participant.id === hostId && <span className="host-badge">Host</span>}
          </li>
        ))}
      </ul>
    </section>
  );
}

export default ParticipantList;
