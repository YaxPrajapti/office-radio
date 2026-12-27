export async function createRoom(request) {
    const response = await fetch("/api/rooms", {
        method: "POST", 
        headers: {
            'Content-Type': 'application/json', 
        }, 
        credentials: 'include',
        body: JSON.stringify(request),
    }); 

    if (!response.ok) {
        throw new Error(`Failed to create room: ${response.statusText}`);
    }

    return response.json();
}

export async function joinRoom(roomId, request) {
    const response = await fetch(`/api/rooms/${encodeURIComponent(roomId)}/join`, {
        method: "POST", 
        headers: {
            'Content-Type': 'application/json', 
        }, 
        credentials: 'include',
        body: JSON.stringify(request),
    });

    if (!response.ok) {
        throw new Error(`Failed to join room: ${response.statusText}`);
    }

    return response.json();
}

export async function addQueueItem(roomId, request) {
    const response = await fetch(`/api/rooms/${encodeURIComponent(roomId)}/queue`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify(request),
    });

    if (!response.ok) {
        throw new Error(`Failed to add song: ${response.statusText}`);
    }

    return response.json();
}
