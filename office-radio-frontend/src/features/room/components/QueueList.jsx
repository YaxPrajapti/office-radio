function QueueList({ queue }) {
  return (
    <section className="panel queue-panel">
      <div className="panel-heading">
        <div>
          <p className="section-kicker">Up next</p>
          <h2>Queue</h2>
        </div>
        <span className="count-pill">{queue.length}</span>
      </div>

      {queue.length === 0 ? (
        <div className="empty-state">
          <span className="empty-icon">♪</span>
          <p>No songs yet. Add the first one.</p>
        </div>
      ) : (
        <ol className="queue-list">
          {queue.map((item) => (
            <li className={`queue-row ${item.isCurrent ? 'is-current' : ''}`} key={item.id}>
              <span className="queue-position">{item.position}</span>
              <span className="queue-details">
                <a href={item.youtubeUrl} target="_blank" rel="noreferrer">
                  {item.youtubeUrl}
                </a>
                <small>Added by {item.addedBy.displayName}</small>
              </span>
              {item.isCurrent && <span className="playing-badge">Playing</span>}
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}

export default QueueList;
