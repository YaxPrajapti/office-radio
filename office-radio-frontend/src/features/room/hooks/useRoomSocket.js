import { useEffect, useState } from 'react';
import { ConnectionStatus, WebSocketMessageType } from '../roomTypes';

export function useRoomSocket(roomId) {
  const [snapshot, setSnapshot] = useState(null);
  const [status, setStatus] = useState(ConnectionStatus.DISCONNECTED);

  useEffect(() => {
    if (!roomId) {
      return;
    }

    let isCurrentConnection = true;

    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws';
    const socket = new WebSocket(
      `${protocol}://${window.location.host}/ws`,
    );

    setStatus(ConnectionStatus.CONNECTING);

    socket.addEventListener('open', () => {
      if (!isCurrentConnection) {
        return;
      }

      setStatus(ConnectionStatus.CONNECTED);

      socket.send(
        JSON.stringify({
          type: WebSocketMessageType.SUBSCRIBE_ROOM,
          roomId,
        }),
      );
    });

    socket.addEventListener('message', (event) => {
      if (!isCurrentConnection) {
        return;
      }

      const message = JSON.parse(event.data);

      if (message.type === WebSocketMessageType.ROOM_SNAPSHOT) {
        setSnapshot(message);
      }

      if (message.type === WebSocketMessageType.QUEUE_UPDATED) {
        setSnapshot((currentSnapshot) => {
          if (!currentSnapshot) {
            return currentSnapshot;
          }

          return {
            ...currentSnapshot,
            version: message.version,
            queue: message.queue,
          };
        });
      }
    });

    socket.addEventListener('close', (event) => {
      if (!isCurrentConnection) {
        return;
      }

      console.log('WebSocket closed:', event.code, event.reason);
      setStatus(ConnectionStatus.CLOSED);
    });

    socket.addEventListener('error', () => {
      if (!isCurrentConnection) {
        return;
      }

      setStatus(ConnectionStatus.ERROR);
    });

    return () => {
      isCurrentConnection = false;
      socket.close();
    };
  }, [roomId]);

  return {
    snapshot,
    status,
  };
}
