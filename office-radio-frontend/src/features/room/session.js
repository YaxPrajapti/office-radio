function participantKey(roomId) {
  return `office-radio:participant:${roomId}`;
}

export function saveCurrentParticipant(roomId, participant) {
  sessionStorage.setItem(participantKey(roomId), JSON.stringify(participant));
}

export function getCurrentParticipant(roomId) {
  const value = sessionStorage.getItem(participantKey(roomId));

  if (!value) {
    return null;
  }

  try {
    return JSON.parse(value);
  } catch {
    sessionStorage.removeItem(participantKey(roomId));
    return null;
  }
}
