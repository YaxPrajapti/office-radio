function getYoutubeVideoId(youtubeUrl) {
  try {
    const url = new URL(youtubeUrl);
    let videoId = url.searchParams.get('v');

    if (url.hostname === 'youtu.be') {
      videoId = url.pathname.slice(1).split('/')[0];
    }

    if (!videoId && (url.pathname.startsWith('/shorts/') || url.pathname.startsWith('/embed/'))) {
      videoId = url.pathname.split('/')[2];
    }

    return videoId || null;
  } catch {
    return null;
  }
}

function getYoutubeThumbnailUrl(youtubeUrl) {
  const videoId = getYoutubeVideoId(youtubeUrl);
  return videoId
    ? `https://img.youtube.com/vi/${encodeURIComponent(videoId)}/hqdefault.jpg`
    : null;
}

function QueueItemRow({ item }) {
  const [title, setTitle] = useState('YouTube video');
  const thumbnailUrl = getYoutubeThumbnailUrl(item.youtubeUrl);

  useEffect(() => {
    const controller = new AbortController();

    fetch(`https://www.youtube.com/oembed?url=${encodeURIComponent(item.youtubeUrl)}&format=json`, {
      signal: controller.signal,
    })
      .then((response) => (response.ok ? response.json() : null))
      .then((metadata) => {
        if (metadata?.title) {
          setTitle(metadata.title);
        }
      })
      .catch(() => {
        // Keep the fallback title when YouTube metadata is unavailable.
      });

    return () => controller.abort();
  }, [item.youtubeUrl]);

  return (
    <li className={`queue-row ${item.isCurrent ? 'is-current' : ''}`}>
      <span className="queue-position">{item.position}</span>
      {thumbnailUrl && (
        <a
          className="queue-thumbnail"
          href={item.youtubeUrl}
          target="_blank"
          rel="noreferrer"
          aria-label={`Open ${title} on YouTube`}
        >
          <img src={thumbnailUrl} alt="" loading="lazy" />
          <span className="thumbnail-play" aria-hidden="true">▶</span>
        </a>
      )}
      <span className="queue-details">
        <a href={item.youtubeUrl} target="_blank" rel="noreferrer" title={title}>
          {title}
        </a>
        <small>Added by {item.addedBy.displayName}</small>
      </span>
      {item.isCurrent && <span className="playing-badge">Playing</span>}
    </li>
  );
}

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
          {queue.map((item) => <QueueItemRow item={item} key={item.id} />)}
        </ol>
      )}
    </section>
  );
}

export default QueueList;
import { useEffect, useState } from 'react';

