import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Splash from './pages/Splash';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import LiveVitals from './pages/LiveVitals';
import DigitalTwinScreen from './pages/DigitalTwinScreen';
import Alerts from './pages/Alerts';
import AIInsights from './pages/AIInsights';
import History from './pages/History';
import Settings from './pages/Settings';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Splash />} />
        <Route path="/login" element={<Login />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/vitals" element={<LiveVitals />} />
        <Route path="/twin" element={<DigitalTwinScreen />} />
        <Route path="/alerts" element={<Alerts />} />
        <Route path="/insights" element={<AIInsights />} />
        <Route path="/history" element={<History />} />
        <Route path="/settings" element={<Settings />} />
      </Routes>
    </Router>
  );
}

export default App;