import { BrowserRouter, Route, Routes } from "react-router-dom";
import RoomPage from "../features/room/pages/RoomPage";
import HomePage from "../features/room/pages/HomePage";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/room/:roomId" element={<RoomPage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
