export const WebSocketMessageType = Object.freeze({
  SUBSCRIBE_ROOM: 'SUBSCRIBE_ROOM',
  ROOM_SNAPSHOT: 'ROOM_SNAPSHOT',
  QUEUE_UPDATED: 'QUEUE_UPDATED',
});

export const ConnectionStatus = Object.freeze({
  DISCONNECTED: 'disconnected',
  CONNECTING: 'connecting',
  CONNECTED: 'connected',
  CLOSED: 'closed',
  ERROR: 'error',
});
